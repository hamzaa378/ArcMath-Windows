package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Calculates supported MathIO documents from their semantic AST.  In contrast
 * to the former string parser, no input is serialized and reparsed for
 * computation. This is the authoritative evaluator for MathIO AND LineIO.
 * Derivatives, integrals and summations sample the same expression tree.
 * Unsupported syntax fails explicitly rather than silently changing engines.
 */
public final class MathIOEvaluator {
    private MathIOEvaluator() {}
    public static final class Result {
        public final Complex value;
        public final boolean direct;
        public Result(Complex value,boolean direct){this.value=value;this.direct=direct;}
    }
    private static final class NotSupported extends RuntimeException {
        private static final long serialVersionUID=1L;
    }
    private static final class Token {
        final String symbol;
        final Complex value; final int start,end;
        Token(String symbol,Complex value,int start,int end){this.symbol=symbol;this.value=value;this.start=start;this.end=end;}
        boolean atom(){return value!=null;}
    }
    private static Token atom(Complex value,int start,int end){return new Token(null,value,start,end);}
    private static Token operator(String text,int start,int end){return new Token(text,null,start,end);}

    public static Result calculate(MathIODocument doc,Expression.Angle angle,
                                   Map<String,Complex> vars,Map<String,String> definitions){return calculate(doc,angle,vars,definitions,false);}
    public static Result calculate(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly){
        if(doc==null||angle==null)throw new IllegalArgumentException("MathIO document/angle missing");
        Map<String,Complex> state=vars==null?Collections.<String,Complex>emptyMap():vars;
        Map<String,String> functions=definitions==null?Collections.<String,String>emptyMap():definitions;
        try{
            Complex value=new Evaluator(angle,state,functions,realOnly).eval(doc.root());
            if(!value.finite())throw new ArithmeticException("Result outside supported range");
            return new Result(value,true);
        }catch(NotSupported unsupported){
            throw new IllegalArgumentException("Unsupported expression syntax");
        }
    }
    public static Complex eval(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,
                               Map<String,String> definitions){
        return calculate(doc,angle,vars,definitions).value;
    }
    public static Complex evalReal(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions){return calculate(doc,angle,vars,definitions,true).value;}
    /** Ordered, colon-separated calculations use one AST per statement.
     * The scanner only identifies top-level separators; it never evaluates
     * or rewrites arithmetic source. ANS is scoped to the statement chain.
     */
    public static Complex[] evalStatements(String source,Expression.Angle angle,
                                           Map<String,Complex> vars,Map<String,String> definitions){return evalStatements(source,angle,vars,definitions,false);}
    public static Complex[] evalStatements(String source,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly){
        if(source==null||source.trim().isEmpty())
            throw new IllegalArgumentException("Expression incomplete");
        if(source.length()>MathIODocument.MAX_SOURCE_UNITS)
            throw new IllegalArgumentException("Expression length must be 1–4000 characters");
        // A single physical calculation accepts an unclosed trailing group:
        // MathIO owns a virtual closure without modifying the entered source.
        // Multi-statement input still requires balanced group separators.
        if(source.indexOf(':')<0)
            return new Complex[]{calculate(MathIODocument.parse(source),angle,vars,definitions,realOnly).value};
        Map<String,Complex> state=new java.util.HashMap<>();
        if(vars!=null)state.putAll(vars);
        ArrayList<Complex> values=new ArrayList<>();
        int depth=0,start=0;
        for(int i=0;i<=source.length();i++){
            char ch=i==source.length()?':':source.charAt(i);
            if(ch=='(')depth++;
            if(ch==')'&&--depth<0)throw new IllegalArgumentException("Unbalanced parentheses");
            if(ch==':'&&depth==0){
                String statement=source.substring(start,i).trim();
                if(statement.isEmpty())throw new IllegalArgumentException("Empty statement");
                Complex next=calculate(MathIODocument.parse(statement),angle,state,definitions,realOnly).value;
                values.add(next);
                state.put("ans",next);
                if(values.size()>20)throw new IllegalArgumentException("Maximum 20 statements");
                start=i+1;
            }
        }
        if(depth!=0)throw new IllegalArgumentException("Unbalanced parentheses");
        return values.toArray(new Complex[0]);
    }
    private static final class Evaluator {
        final Expression.Angle angle;
        final Map<String,Complex> variables;
        final Map<String,String> definitions;
        final int recursion;
        final boolean realOnly;
        final Map<String,MathIODocument> registered;
        Evaluator(Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly){
            this(angle,vars,definitions,0,new java.util.HashMap<String,MathIODocument>(),realOnly);
        }
        Evaluator(Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,
                  int recursion,Map<String,MathIODocument> registered,boolean realOnly){
            this.angle=angle;variables=vars;this.definitions=definitions;
            this.recursion=recursion;this.registered=registered;this.realOnly=realOnly;
        }
        private Complex checkedReal(Complex value,int position){
            if(realOnly&&value.im!=0)throw new ExpressionFailureLocation.Math("Complex value not supported in this app",position);
            return value;
        }
        Complex eval(MathIODocument.Node node){return checkedReal(evalUnchecked(node),node.start);}
        private Complex evalUnchecked(MathIODocument.Node node){
            if(node.type==MathIODocument.Type.GROUP){
                if(node.children.size()!=1)throw new NotSupported();
                return eval(node.children.get(0));
            }
            if(node.type==MathIODocument.Type.TEMPLATE||node.type==MathIODocument.Type.FUNCTION)
                return call(node);
            if(node.type==MathIODocument.Type.TEXT){
                List<Token> lex=new ArrayList<>();textTokens(node.literal,lex,node.start);
                return new Infix(lex,node.end).evaluate();
            }
            if(node.type==MathIODocument.Type.SEQUENCE){
                ArrayList<Token> all=new ArrayList<>();
                for(MathIODocument.Node child:node.children){
                    if(child.type==MathIODocument.Type.TEXT)textTokens(child.literal,all,child.start);
                    else if(child.type==MathIODocument.Type.OPERATOR)all.add(operator(child.literal,child.start,child.end));
                    else if(child.type==MathIODocument.Type.TEMPLATE&&
                             child.templateKind==MathTemplateTree.Kind.POWER&&child.children.size()==1){
                        all.add(operator("^",child.start,child.start+1));var power=child.children.get(0);all.add(atom(eval(power),power.start,power.end));
                    }else all.add(atom(eval(child),child.type==MathIODocument.Type.GROUP?child.start+1:child.start,child.end));
                }
                return new Infix(all,node.end).evaluate();
            }
            throw new NotSupported();
        }
        Complex call(MathIODocument.Node node){
            String heading=node.punctuation.length==0?"":node.punctuation[0];
            if(node.type==MathIODocument.Type.TEMPLATE){
                switch(node.templateKind){
                    case FRACTION:
                        require(node,2);Complex numerator=eval(node.children.get(0)), denominator=eval(node.children.get(1));
                        if(denominator.re==0&&denominator.im==0)throw new ExpressionFailureLocation.Math("Division by zero",node.children.get(1).start);
                        return numerator.div(denominator);
                    case POWER:
                        require(node,2);return eval(node.children.get(0)).pow(eval(node.children.get(1)));
                    case MIXED:{
                        require(node,3);
                        double w=real(eval(node.children.get(0))),n=real(eval(node.children.get(1))),d=real(eval(node.children.get(2)));
                        if(d<=0||n<0||n>=d||Math.rint(w)!=w||Math.rint(n)!=n||Math.rint(d)!=d)
                            throw new IllegalArgumentException("Invalid mixed fraction");
                        return Complex.real(w<0?w-n/d:w+n/d);
                    }
                    case INTEGRAL:case DERIVATIVE:case SUMMATION:return calculus(node);
                    default:break;
                }
            }
            String name=heading.endsWith("(")?heading.substring(0,heading.length()-1):heading;
            if(name.isEmpty())throw new NotSupported();
            String lower=name.toLowerCase(Locale.ROOT);
            if(lower.equals("intg")||lower.equals("diff")||lower.equals("sigma"))
                return calculus(node,lower.equals("diff")?MathTemplateTree.Kind.DERIVATIVE:
                    lower.equals("intg")?MathTemplateTree.Kind.INTEGRAL:MathTemplateTree.Kind.SUMMATION);
            if(lower.equals("mixed")){
                require(node,3);
                double w=real(eval(node.children.get(0))),n=real(eval(node.children.get(1))),d=real(eval(node.children.get(2)));
                if(d<=0||n<0||n>=d||Math.rint(w)!=w||Math.rint(n)!=n||Math.rint(d)!=d)
                    throw new IllegalArgumentException("Invalid mixed fraction");
                return Complex.real(w<0?w-n/d:w+n/d);
            }
            if(node.children.size()<1||node.children.size()>2)throw new NotSupported();
            Complex first=eval(node.children.get(0));
            Complex second=node.children.size()==2?eval(node.children.get(1)):null;
            String registeredName=name.toLowerCase(Locale.ROOT);
            if(definitions.containsKey(registeredName)&&node.children.size()==1){
                if(recursion>=12)throw new IllegalArgumentException("Circular ERROR");
                MathIODocument definition=registered.get(registeredName);
                if(definition==null){
                    definition=MathIODocument.parse(definitions.get(registeredName));
                    registered.put(registeredName,definition);
                }
                Map<String,Complex> bound=new java.util.HashMap<>(variables);
                bound.put("x",first);
                try{return new Evaluator(angle,bound,definitions,recursion+1,registered,realOnly).eval(definition.root());}
                catch(ExpressionFailureLocation.Syntax e){throw new IllegalArgumentException(e.getMessage(),e);}
                catch(ExpressionFailureLocation.Math e){throw new ArithmeticException(e.getMessage());}
            }
            Complex result=Expression.evalCall(name,first,second,angle,variables,definitions);
            // Complex-based elementary routines can leave an imaginary
            // floating-point residual even for a mathematically real result.
            // Normalize only known real domains, not arbitrary small complex values.
            if(realOnly&&second==null&&first.im==0){
                double x=first.re;
                boolean knownReal=switch(lower){
                    case "asin","acos" -> Math.abs(x)<=1;
                    case "atan","asinh" -> true;
                    case "acosh" -> x>=1;
                    case "atanh" -> Math.abs(x)<1;
                    default -> false;
                };
                if(knownReal&&result.finite())result=Complex.real(result.re);
            }
            return result;
        }
        /** Numerical calculus runs the exact same AST expression at each
         * sampling point. Neither the expression nor its substituted values
         * are turned into source strings during integration/differentiation. */
        private Complex calculus(MathIODocument.Node node){return calculus(node,node.templateKind);}
        private Complex calculus(MathIODocument.Node node,MathTemplateTree.Kind kind){
            int arity=kind==MathTemplateTree.Kind.DERIVATIVE?2:3;
            require(node,arity);
            final MathIODocument.Node function=node.children.get(0);
            double a=real(eval(node.children.get(1)));
            if(!Double.isFinite(a))throw new IllegalArgumentException("Finite bound required");
            if(kind==MathTemplateTree.Kind.DERIVATIVE){
                double h=1e-5*Math.max(1,Math.abs(a));
                double answer=(sample(function,a-2*h)-8*sample(function,a-h)+
                               8*sample(function,a+h)-sample(function,a+2*h))/(12*h);
                return Complex.real(answer);
            }
            double b=real(eval(node.children.get(2)));
            if(!Double.isFinite(b))throw new IllegalArgumentException("Finite bound required");
            if(kind==MathTemplateTree.Kind.SUMMATION){
                if(a!=Math.rint(a)||b!=Math.rint(b)||a<Integer.MIN_VALUE||b>Integer.MAX_VALUE||
                   b<a||b-a>100000)throw new IllegalArgumentException("Summation requires 0–100000 terms in ascending order");
                double sum=0;
                for(int i=(int)a;i<=(int)b;i++)sum+=sample(function,i);
                return Complex.real(sum);
            }
            if(a==b)return Complex.real(0);
            final int steps=2048;
            double h=(b-a)/steps;
            double total=sample(function,a)+sample(function,b);
            for(int i=1;i<steps;i++)total+=(i%2==0?2:4)*sample(function,a+i*h);
            return Complex.real(total*h/3);
        }
        private double sample(MathIODocument.Node function,double x){
            Map<String,Complex> bound=new java.util.HashMap<>(variables);
            bound.put("x",Complex.real(x));
            Complex result=new Evaluator(angle,bound,definitions,recursion,registered,realOnly).eval(function);
            double realResult=real(result);
            if(!Double.isFinite(realResult))throw new ArithmeticException("Result outside supported range");
            return realResult;
        }
        private void require(MathIODocument.Node n,int size){if(n.children.size()!=size)throw new NotSupported();}
        private double real(Complex n){if(Math.abs(n.im)>1e-10)throw new IllegalArgumentException("Real number expected");return n.re;}
        private void textTokens(String raw,List<Token> out,int base){
            int i=0;
            while(i<raw.length()){
                char c=raw.charAt(i);
                if(Character.isWhitespace(c)){i++;continue;}
                if(EsScientificToken.isConstant(c)){out.add(atom(Complex.real(EsScientificToken.value(c)),base+i,base+i+1));i++;continue;}
                if(EsScientificToken.isConversion(c)){out.add(operator(String.valueOf(c),base+i,base+i+1));i++;continue;}
                if(Character.isDigit(c)||c=='.'){
                    int start=i;boolean dot=c=='.',digits=Character.isDigit(c);i++;
                    while(i<raw.length()&&(Character.isDigit(raw.charAt(i))||raw.charAt(i)=='.')){
                        if(raw.charAt(i)=='.'){if(dot)throw new ExpressionFailureLocation.Syntax("Invalid number",base+i);dot=true;}
                        else digits=true;
                        i++;
                    }
                    if(!digits)throw new ExpressionFailureLocation.Syntax("Invalid number",base+start);
                    if(i<raw.length()&&(raw.charAt(i)=='E'||raw.charAt(i)=='e')){
                        int old=i,j=i+1;
                        if(j<raw.length()&&(raw.charAt(j)=='+'||raw.charAt(j)=='-'))j++;
                        int expStart=j;
                        while(j<raw.length()&&Character.isDigit(raw.charAt(j)))j++;
                        if(j>expStart)i=j;else i=old;
                    }
                    try{out.add(atom(Complex.real(Double.parseDouble(raw.substring(start,i))),base+start,base+i));}
                    catch(NumberFormatException err){throw new ExpressionFailureLocation.Syntax("Invalid number",base+start);}
                    continue;
                }
                if(c=='π'){out.add(atom(Complex.real(Math.PI),base+i,base+i+1));i++;continue;}
                if(c=='('||c==')'||c==','||c==':'||c==';')throw new ExpressionFailureLocation.Syntax("Unexpected character: "+c,base+i);
                if("+-−*/×÷^!%°∠ʳᵍ".indexOf(c)>=0){out.add(operator(String.valueOf(c),base+i,base+i+1));i++;continue;}
                if(Character.isLetter(c)||c=='_'){
                    if(raw.regionMatches(true,i,"nPr",0,3)){
                        out.add(operator("npr",base+i,base+i+3));i+=3;continue;
                    }
                    if(raw.regionMatches(true,i,"nCr",0,3)){
                        out.add(operator("ncr",base+i,base+i+3));i+=3;continue;
                    }
                    int start=i++;
                    while(i<raw.length()&&"ʳᵍ".indexOf(raw.charAt(i))<0&&(Character.isLetterOrDigit(raw.charAt(i))||raw.charAt(i)=='_'))i++;
                    String name=raw.substring(start,i).toLowerCase(Locale.ROOT);
                    Complex v=variables.get(name);
                    if(v==null)v=variables.get(name.toUpperCase(Locale.ROOT));
                    if(v==null){
                        if(name.equals("p")||name.equals("pi"))v=Complex.real(Math.PI);
                        else if(name.equals("e"))v=Complex.real(Math.E);
                        else if(name.equals("i"))v=Complex.I;
                        else if(name.equals("rand"))v=Complex.real(new java.util.Random().nextInt(1000)/1000.0);
                        else throw new ExpressionFailureLocation.Syntax("Unknown symbol: "+name,base+start);
                    }
                    out.add(atom(checkedReal(v,base+start),base+start,base+i));continue;
                }
                throw new NotSupported();
            }
        }
        private final class Infix {
            final List<Token> tokens;int at; final int end;
            Infix(List<Token> tokens,int end){this.tokens=tokens;this.end=end;}
            boolean take(String symbol){
                if(at<tokens.size()&&!tokens.get(at).atom()&&tokens.get(at).symbol.equals(symbol)){
                    at++;return true;
                }return false;
            }
            Complex evaluate(){
                if(tokens.isEmpty())throw new ExpressionFailureLocation.Syntax("Expression incomplete",end);
                Complex value=sum();if(at!=tokens.size())throw new ExpressionFailureLocation.Syntax("Unsupported expression syntax",tokens.get(at).start);return value;
            }
            Complex sum(){Complex left=term();for(;;){
                if(take("+"))left=left.add(term());
                else if(take("-")||take("−"))left=left.sub(term());
                else return left;
            }}
            // Reference order: implicit multiplication outranks nPr/nCr,
            // and these outrank explicit × and ÷. This is essential for
            // 6÷2(1+2) = 1 and 6÷2π = 3/π (CW manual examples).
            Complex term(){Complex left=permutation();for(;;){
                if(take("*")||take("×"))left=left.mul(permutation());
                else if(take("/")||take("÷")){
                    int start=at<tokens.size()?tokens.get(at).start:end;
                    Complex divisor=permutation();
                    if(divisor.re==0&&divisor.im==0)throw new ExpressionFailureLocation.Math("Division by zero",start);
                    left=left.div(divisor);
                }
                else return left;
            }}
            Complex permutation(){Complex left=implicit();for(;;){
                if(take("npr"))left=Expression.evalCall("npr",left,implicit(),angle,variables,definitions);
                else if(take("ncr"))left=Expression.evalCall("ncr",left,implicit(),angle,variables,definitions);
                else if(take("∠")){
                    if(realOnly)throw new ExpressionFailureLocation.Math("Complex polar input not supported in this app",tokens.get(at-1).start);
                    double r=real(left),theta=real(implicit());
                    if(r<0)throw new IllegalArgumentException("Polar magnitude must be nonnegative");
                    double rad=angle==Expression.Angle.DEG?Math.toRadians(theta):
                        angle==Expression.Angle.GRAD?theta*Math.PI/200:theta;
                    left=new Complex(r*Math.cos(rad),r*Math.sin(rad));
                }else return left;
            }}
            Complex implicit(){Complex left=convertedUnary();
                while(at<tokens.size()&&tokens.get(at).atom())left=left.mul(convertedUnary());
                return left;
            }
            // ES conversions have lower priority than signed/powered operands,
            // but higher than multiplication/addition (Casio priority table).
            Complex convertedUnary(){
                Complex v;
                if(at<tokens.size()&&!tokens.get(at).atom()&&tokens.get(at).symbol.length()==1&&
                        EsScientificToken.isConversion(tokens.get(at).symbol.charAt(0))){
                    v=checkedReal(variables.getOrDefault("ans",Complex.real(0)),tokens.get(at).start);
                }else v=unary();
                while(at<tokens.size()&&!tokens.get(at).atom()&&tokens.get(at).symbol.length()==1&&
                        EsScientificToken.isConversion(tokens.get(at).symbol.charAt(0))){
                    int code=EsScientificToken.code(tokens.get(at++).symbol.charAt(0));
                    v=Complex.real(EsMetricConversions.convert(code,real(v)));
                }
                return v;
            }
            Complex unary(){if(take("+"))return unary();if(take("-")||take("−"))return unary().neg();return power();}
            Complex power(){Complex base=postfix();if(take("^")){int start=tokens.get(at-1).start;return checkedReal(base.pow(unary()),start);}return base;}
            Complex postfix(){Complex v=atomValue();for(;;){
                if(take("!"))v=Expression.evalCall("fact",v,null,angle,variables,definitions);
                else if(take("%"))v=v.scale(.01);
                else if(take("ʳ"))v=Expression.evalCall("anglerad",v,null,angle,variables,definitions);
                else if(take("ᵍ"))v=Expression.evalCall("anglegrad",v,null,angle,variables,definitions);
                else if(take("°")){
                    // A single ° marks a degree-valued angle. Adjacent
                    // numerical components terminated by ° are DMS input:
                    // 2°20°30° means 2 degrees, 20 minutes, 30 seconds.
                    // This is parsed from AST lexical atoms, not by invoking
                    // a second string expression parser.
                    double degrees=real(v),minutes=0,seconds=0;
                    boolean hasMinutes=at+1<tokens.size()&&tokens.get(at).atom()&&
                        !tokens.get(at+1).atom()&&"°".equals(tokens.get(at+1).symbol);
                    if(hasMinutes){
                        minutes=real(tokens.get(at++).value);at++;
                        boolean hasSeconds=at+1<tokens.size()&&tokens.get(at).atom()&&
                            !tokens.get(at+1).atom()&&"°".equals(tokens.get(at+1).symbol);
                        if(hasSeconds){seconds=real(tokens.get(at++).value);at++;}
                        if(degrees<0||minutes<0||minutes>=60||seconds<0||seconds>=60)
                            throw new IllegalArgumentException("DMS components out of range");
                    }
                    double decimal=degrees+minutes/60+seconds/3600;
                    v=Complex.real(decimal*(angle==Expression.Angle.DEG?1:
                        angle==Expression.Angle.GRAD?10d/9d:Math.PI/180));
                }
                else return v;
            }}
            Complex atomValue(){if(at>=tokens.size()||!tokens.get(at).atom())throw new ExpressionFailureLocation.Syntax("Expression incomplete",at<tokens.size()?tokens.get(at).start:end);
                return tokens.get(at++).value;}
        }
    }
}
