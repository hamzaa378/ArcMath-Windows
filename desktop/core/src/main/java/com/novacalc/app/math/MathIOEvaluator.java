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
        public final Map<String,Complex> coordinateStores;
        public Result(Complex value,boolean direct){this(value,direct,Map.of());}
        private Result(Complex value,boolean direct,Map<String,Complex> stores){
            this.value=value;this.direct=direct;this.coordinateStores=Map.copyOf(stores);
        }
    }
    private static final class NotSupported extends RuntimeException {
        private static final long serialVersionUID=1L;
    }
    private static final class Token {
        final String symbol;
        final Complex value; final int start,end;
        Token(String symbol,Complex value,int start,int end){this.symbol=symbol;this.value=value;this.start=start;this.end=end;}
        boolean atom(){return symbol==null&&value!=null;}
    }
    private static Token atom(Complex value,int start,int end){return new Token(null,value,start,end);}
    private static Token operator(String text,int start,int end){return new Token(text,null,start,end);}

    public static Result calculate(MathIODocument doc,Expression.Angle angle,
                                   Map<String,Complex> vars,Map<String,String> definitions){return calculate(doc,angle,vars,definitions,false);}
    public static Result calculate(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly){
        return calculate(doc,angle,vars,definitions,realOnly,false);
    }
    public static Result calculate(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange){
        return calculate(doc,angle,vars,definitions,realOnly,physicalRange,false);
    }
    /** ES and CW differ in documented linear-calculus tolerance settings. */
    public static Result calculate(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange,boolean esPhysical){
        return calculate(doc,angle,vars,definitions,realOnly,physicalRange,esPhysical,null);
    }
    public static Result calculate(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange,boolean esPhysical,DisplayFormat display){
        return calculateInternal(doc,angle,vars,definitions,realOnly,physicalRange,esPhysical,display,false);
    }
    /** Pol/Rec are only enabled by physical calculation screens that accept
     * them. Coordinate variable assignments are returned for atomic commit
     * by that screen, not applied to a caller's map during a failed expression. */
    public static Result calculateWithCoordinates(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean esPhysical,DisplayFormat display){
        return calculateInternal(doc,angle,vars,definitions,true,true,esPhysical,display,true);
    }
    private static Result calculateInternal(MathIODocument doc,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange,boolean esPhysical,DisplayFormat display,boolean coordinates){
        if(doc==null||angle==null)throw new IllegalArgumentException("MathIO document/angle missing");
        LinearFractionInput.Normalized normalized=null;
        if(doc.sourceText().contains(LinearFractionInput.SEPARATOR)){
            normalized=LinearFractionInput.mapped(doc.sourceText());
            doc=MathIODocument.parse(normalized.text());
        }
        Map<String,Complex> state=vars==null?Collections.<String,Complex>emptyMap():vars;
        if(coordinates)state=new java.util.HashMap<>(state);
        Map<String,String> functions=definitions==null?Collections.<String,String>emptyMap():definitions;
        Map<String,Complex> stores=new java.util.LinkedHashMap<>();
        try{
            Evaluator evaluator=new Evaluator(angle,state,functions,0,new java.util.HashMap<String,MathIODocument>(),realOnly,physicalRange,esPhysical,
                display==null?new DisplayFormat():new DisplayFormat(display.mode(),display.digits()),coordinates,stores);
            Complex value=evaluator.eval(doc.root());
            if(!value.finite())throw new ArithmeticException("Result outside supported range");
            return new Result(value,true,stores);
        }catch(ExpressionFailureLocation.Math failure){
            if(normalized==null)throw failure;
            throw new ExpressionFailureLocation.Math(failure.getMessage(),normalized.originalOffset(failure.offset));
        }catch(ExpressionFailureLocation.Syntax failure){
            if(normalized==null)throw failure;
            throw new ExpressionFailureLocation.Syntax(failure.getMessage(),normalized.originalOffset(failure.offset));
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
        return evalStatements(source,angle,vars,definitions,realOnly,false);
    }
    public static Complex[] evalStatements(String source,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange){
        return evalStatements(source,angle,vars,definitions,realOnly,physicalRange,false);
    }
    public static Complex[] evalStatements(String source,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange,boolean esPhysical){
        return evalStatements(source,angle,vars,definitions,realOnly,physicalRange,esPhysical,null);
    }
    public static Complex[] evalStatements(String source,Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange,boolean esPhysical,DisplayFormat display){
        if(source==null||source.trim().isEmpty())
            throw new IllegalArgumentException("Expression incomplete");
        if(source.length()>MathIODocument.MAX_SOURCE_UNITS)
            throw new IllegalArgumentException("Expression length must be 1–4000 characters");
        // A single physical calculation accepts an unclosed trailing group:
        // MathIO owns a virtual closure without modifying the entered source.
        // Multi-statement input still requires balanced group separators.
        if(source.indexOf(':')<0)
            return new Complex[]{calculate(MathIODocument.parse(source),angle,vars,definitions,realOnly,physicalRange,esPhysical,display).value};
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
                Complex next=calculate(MathIODocument.parse(statement),angle,state,definitions,realOnly,physicalRange,esPhysical,display).value;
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
        final boolean realOnly,physicalRange,esPhysical;
        final DisplayFormat numberFormat;
        final Map<String,MathIODocument> registered;
        final boolean coordinates;
        final Map<String,Complex> coordinateStores;
        Evaluator(Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,boolean realOnly,boolean physicalRange,boolean esPhysical,DisplayFormat numberFormat){
            this(angle,vars,definitions,0,new java.util.HashMap<String,MathIODocument>(),realOnly,physicalRange,esPhysical,numberFormat);
        }
        Evaluator(Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,
                  int recursion,Map<String,MathIODocument> registered,boolean realOnly,boolean physicalRange,boolean esPhysical,DisplayFormat numberFormat){
            this(angle,vars,definitions,recursion,registered,realOnly,physicalRange,esPhysical,numberFormat,false,Map.of());
        }
        Evaluator(Expression.Angle angle,Map<String,Complex> vars,Map<String,String> definitions,
                  int recursion,Map<String,MathIODocument> registered,boolean realOnly,boolean physicalRange,boolean esPhysical,DisplayFormat numberFormat,
                  boolean coordinates,Map<String,Complex> coordinateStores){
            this.angle=angle;variables=vars;this.definitions=definitions;
            this.recursion=recursion;this.registered=registered;this.realOnly=realOnly;this.physicalRange=physicalRange;this.esPhysical=esPhysical;this.numberFormat=numberFormat;
            this.coordinates=coordinates;this.coordinateStores=coordinateStores;
        }
        private Complex checkedReal(Complex value,int position){
            if(realOnly&&value.im!=0)throw new ExpressionFailureLocation.Math("Complex value not supported in this app",position);
            return physicalRange?PhysicalRangePolicy.checked(value.inPhysicalPrecision(esPhysical),position):value.withoutDecimal();
        }
        private Complex callFunction(String name,Complex a,Complex b,int position){
            if(physicalRange&&(name.equalsIgnoreCase("Pol")||name.equalsIgnoreCase("Rec"))){
                if(!coordinates||b==null)throw new ExpressionFailureLocation.Math("Coordinate conversion unavailable in this context",position);
                PhysicalCoordinateMath.Pair pair=PhysicalCoordinateMath.convert(name.equalsIgnoreCase("Pol"),a,b,angle,esPhysical,position);
                variables.put("x",pair.first());variables.put("y",pair.second());
                coordinateStores.put("x",pair.first());coordinateStores.put("y",pair.second());
                return pair.first();
            }
            if(physicalRange&&name.equalsIgnoreCase("pow")&&b!=null)return PhysicalRangePolicy.power(a,b,realOnly,position,esPhysical);
            if(physicalRange&&name.equalsIgnoreCase("rnd")&&b==null){
                if(a.im!=0)throw new ExpressionFailureLocation.Math("Real rounding argument required",position);
                return PhysicalRangePolicy.checked(Complex.physicalDecimal(numberFormat.roundedDecimal(a.decimalValue()!=null?a.decimalValue():java.math.BigDecimal.valueOf(a.re)),esPhysical),position);
            }
            return physicalRange?PhysicalRangePolicy.call(name,a,b,angle,variables,definitions,realOnly,position,esPhysical):
                Expression.evalCall(name,a,b,angle,variables,definitions);
        }
        private Complex powerValue(Complex a,Complex b,int position){
            return physicalRange?PhysicalRangePolicy.power(a,b,realOnly,position,esPhysical):a.pow(b);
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
                        var power=child.children.get(0);
                        // An exponent box owns its contents. A suffix typed
                        // AFTER leaving the box must apply to the completed
                        // powered value, never be absorbed into its exponent.
                        if(physicalRange)all.add(new Token("owned-power",eval(power),child.start,child.end));
                        else {all.add(operator("^",child.start,child.start+1));all.add(atom(eval(power),power.start,power.end));}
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
                        require(node,2);return powerValue(eval(node.children.get(0)),eval(node.children.get(1)),node.start);
                    case MIXED:{
                        require(node,3);
                        Complex whole=eval(node.children.get(0)),mixedNumerator=eval(node.children.get(1)),mixedDenominator=eval(node.children.get(2));
                        double w=real(whole),n=real(mixedNumerator),d=real(mixedDenominator);
                        if(d==0)throw new ExpressionFailureLocation.Math("Division by zero",node.children.get(2).start);
                        if(d<0||n<0||Math.rint(w)!=w||Math.rint(n)!=n||Math.rint(d)!=d||physicalRange&&(!PhysicalRangePolicy.whole(whole)||!PhysicalRangePolicy.whole(mixedNumerator)||!PhysicalRangePolicy.whole(mixedDenominator)))
                            throw new IllegalArgumentException("Invalid mixed fraction");
                        return w<0?whole.sub(mixedNumerator.div(mixedDenominator)):whole.add(mixedNumerator.div(mixedDenominator));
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
                Complex whole=eval(node.children.get(0)),mixedNumerator=eval(node.children.get(1)),mixedDenominator=eval(node.children.get(2));
                        double w=real(whole),n=real(mixedNumerator),d=real(mixedDenominator);
                if(d==0)throw new ExpressionFailureLocation.Math("Division by zero",node.children.get(2).start);
                if(d<0||n<0||Math.rint(w)!=w||Math.rint(n)!=n||Math.rint(d)!=d||physicalRange&&(!PhysicalRangePolicy.whole(whole)||!PhysicalRangePolicy.whole(mixedNumerator)||!PhysicalRangePolicy.whole(mixedDenominator)))
                    throw new IllegalArgumentException("Invalid mixed fraction");
                return w<0?whole.sub(mixedNumerator.div(mixedDenominator)):whole.add(mixedNumerator.div(mixedDenominator));
            }
            if(node.children.size()<1||node.children.size()>2)throw new NotSupported();
            Complex first=eval(node.children.get(0));
            Complex second=node.children.size()==2?eval(node.children.get(1)):null;
            String registeredName=name.toLowerCase(Locale.ROOT);
            if(definitions.containsKey(registeredName)&&node.children.size()==1){
                if(recursion>=12)throw new IllegalArgumentException("Circular ERROR");
                MathIODocument definition=registered.get(registeredName);
                if(definition==null){
                    definition=MathIODocument.parse(LinearFractionInput.normalize(definitions.get(registeredName)));
                    registered.put(registeredName,definition);
                }
                Map<String,Complex> bound=new java.util.HashMap<>(variables);
                bound.put("x",first);
                try{return new Evaluator(angle,bound,definitions,recursion+1,registered,realOnly,physicalRange,esPhysical,numberFormat).eval(definition.root());}
                catch(ExpressionFailureLocation.Syntax e){throw new IllegalArgumentException(e.getMessage(),e);}
                catch(ExpressionFailureLocation.Math e){throw new ArithmeticException(e.getMessage());}
            }
            Complex result=callFunction(name,first,second,node.start);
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
                if(knownReal&&result.finite()&&result.im!=0)result=Complex.real(result.re);
            }
            return result;
        }
        /** Numerical calculus runs the exact same AST expression at each
         * sampling point. Neither the expression nor its substituted values
         * are turned into source strings during integration/differentiation. */
        private Complex calculus(MathIODocument.Node node){return calculus(node,node.templateKind);}
        private Complex calculus(MathIODocument.Node node,MathTemplateTree.Kind kind){
            int arity=kind==MathTemplateTree.Kind.DERIVATIVE?2:3;
            boolean physicalTol=physicalRange&&kind!=MathTemplateTree.Kind.SUMMATION&&node.children.size()==arity+1;
            if(!physicalTol)require(node,arity);
            if(physicalRange&&esPhysical)for(MathIODocument.Node arg:node.children)
                if(arg.serialize().matches("(?is).*(?:intg|diff|sigma|pol|rec)\\(.*"))
                    throw new IllegalArgumentException("Invalid nested calculus argument");
            final MathIODocument.Node function=node.children.get(0);
            double a=real(eval(node.children.get(1)));
            if(!Double.isFinite(a))throw new IllegalArgumentException("Finite bound required");
            if(kind==MathTemplateTree.Kind.DERIVATIVE){
                if(physicalRange){
                    double tol=physicalTol?real(eval(node.children.get(arity))):esPhysical?1e-10:1e-16;
                    requireTolerance(tol);
                    return Complex.real(PhysicalCalculus.derivative(x->sample(function,x),a,tol));
                }
                double h=1e-5*Math.max(1,Math.abs(a));
                double answer=(sample(function,a-2*h)-8*sample(function,a-h)+
                               8*sample(function,a+h)-sample(function,a+2*h))/(12*h);
                return Complex.real(answer);
            }
            double b=real(eval(node.children.get(2)));
            if(!Double.isFinite(b))throw new IllegalArgumentException("Finite bound required");
            if(kind==MathTemplateTree.Kind.SUMMATION){
                if(physicalRange){
                    if(a!=Math.rint(a)||b!=Math.rint(b)||Math.abs(a)>=1e10||Math.abs(b)>=1e10||b<a)
                        throw new IllegalArgumentException("Invalid summation argument");
                    if(b-a>100000)throw new ArithmeticException("Time Out");
                    double sum=0,carry=0;
                    for(long i=(long)a;i<=(long)b;i++){
                        double y=sample(function,i)-carry,next=sum+y;carry=(next-sum)-y;
                        sum=PhysicalRangePolicy.checked(Complex.real(next),node.start).re;
                    }
                    return Complex.real(sum);
                }
                if(a!=Math.rint(a)||b!=Math.rint(b)||a<Integer.MIN_VALUE||b>Integer.MAX_VALUE||
                   b<a||b-a>100000)throw new IllegalArgumentException("Summation requires 0–100000 terms in ascending order");
                double sum=0;
                for(int i=(int)a;i<=(int)b;i++)sum+=sample(function,i);
                return Complex.real(sum);
            }
            if(physicalRange){
                double tol=physicalTol?real(eval(node.children.get(arity))):esPhysical?1e-5:1e-10;
                requireTolerance(tol);
                return Complex.real(PhysicalCalculus.integrate(x->sample(function,x),a,b,tol));
            }
            if(a==b)return Complex.real(0);
            final int steps=2048;
            double h=(b-a)/steps;
            double total=sample(function,a)+sample(function,b);
            for(int i=1;i<steps;i++)total+=(i%2==0?2:4)*sample(function,a+i*h);
            return Complex.real(total*h/3);
        }
        private void requireTolerance(double tol){
            if(!Double.isFinite(tol)||tol<(esPhysical?1e-14:1e-22))
                throw new IllegalArgumentException("Invalid tolerance argument");
        }
        private double sample(MathIODocument.Node function,double x){
            Map<String,Complex> bound=new java.util.HashMap<>(variables);
            bound.put("x",Complex.real(x));
            Complex result=new Evaluator(angle,bound,definitions,recursion,registered,realOnly,physicalRange,esPhysical,numberFormat).eval(function);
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
                if(c==EsScientificToken.EULER){out.add(atom(physicalRange?PhysicalRangePolicy.e(esPhysical):Complex.real(Math.E),base+i,base+i+1));i++;continue;}
                if(EsScientificToken.isConstant(c)){
                    Complex n=physicalRange?Complex.physicalDecimal(java.math.BigDecimal.valueOf(EsScientificToken.value(c)),esPhysical):Complex.real(EsScientificToken.value(c));
                    out.add(atom(n,base+i,base+i+1));i++;continue;
                }
                if(CwScientificToken.isConstant(c)){
                    Complex v=physicalRange?Complex.physicalDecimal(CwScientificToken.value(c),esPhysical):Complex.real(CwScientificToken.value(c).doubleValue());
                    out.add(atom(v,base+i,base+i+1));i++;continue;
                }
                if(PhysicalRandomToken.isToken(c)){
                    int random=java.util.concurrent.ThreadLocalRandom.current().nextInt(1000);
                    Complex value=physicalRange?Complex.physicalDecimal(java.math.BigDecimal.valueOf(random,3),esPhysical):Complex.real(random/1000.0);
                    out.add(atom(value,base+i,base+i+1));i++;continue;
                }
                if(PhysicalPowerToken.isToken(c)){out.add(new Token("owned-power",Complex.real(PhysicalPowerToken.exponent(c)),base+i,base+i+1));i++;continue;}
                if(EsScientificToken.isConversion(c)||CwScientificToken.isConversion(c)||EngineeringSymbols.isToken(c)||c==SexagesimalMath.ENTRY){out.add(operator(String.valueOf(c),base+i,base+i+1));i++;continue;}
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
                    String literal=raw.substring(start,i);
                    try{
                        Complex number=physicalRange?Complex.physicalDecimal(new java.math.BigDecimal(literal),esPhysical):Complex.real(Double.parseDouble(literal));
                        out.add(atom(number,base+start,base+i));
                    }catch(NumberFormatException err){
                        // A very long exponent can exceed BigDecimal's scale
                        // field but still has a well-defined range outcome.
                        try{out.add(atom(Complex.real(Double.parseDouble(literal)),base+start,base+i));}
                        catch(NumberFormatException invalid){throw new ExpressionFailureLocation.Syntax("Invalid number",base+start);}
                    }
                    continue;
                }
                if(c=='π'){out.add(atom(physicalRange?PhysicalRangePolicy.pi(esPhysical):Complex.real(Math.PI),base+i,base+i+1));i++;continue;}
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
                        if(name.equals("p")||name.equals("pi"))v=physicalRange?PhysicalRangePolicy.pi(esPhysical):Complex.real(Math.PI);
                        else if(name.equals("e"))v=physicalRange?PhysicalRangePolicy.e(esPhysical):Complex.real(Math.E);
                        else if(name.equals("i"))v=physicalRange?Complex.physicalComplex(java.math.BigDecimal.ZERO,java.math.BigDecimal.ONE,esPhysical):Complex.I;
                        else if(name.equals("rand")){
                            int random=java.util.concurrent.ThreadLocalRandom.current().nextInt(1000);
                            v=physicalRange?Complex.physicalDecimal(java.math.BigDecimal.valueOf(random,3),esPhysical):Complex.real(random/1000.0);
                        }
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
                if(take("+")){int pos=tokens.get(at-1).start;left=checkedReal(left.add(term()),pos);}
                else if(take("-")||take("−")){int pos=tokens.get(at-1).start;left=checkedReal(left.sub(term()),pos);}
                else return left;
            }}
            // Reference order: implicit multiplication outranks nPr/nCr,
            // and these outrank explicit × and ÷. This is essential for
            // 6÷2(1+2) = 1 and 6÷2π = 3/π (CW manual examples).
            Complex term(){Complex left=permutation();for(;;){
                if(take("*")||take("×")){int pos=tokens.get(at-1).start;left=checkedReal(left.mul(permutation()),pos);}
                else if(take("/")||take("÷")){
                    int start=at<tokens.size()?tokens.get(at).start:end;
                    Complex divisor=permutation();
                    if(divisor.re==0&&divisor.im==0)throw new ExpressionFailureLocation.Math("Division by zero",start);
                    left=checkedReal(left.div(divisor),start);
                }
                else return left;
            }}
            Complex permutation(){Complex left=implicit();for(;;){
                if(take("npr")){int pos=tokens.get(at-1).start;left=checkedReal(callFunction("npr",left,implicit(),pos),pos);}
                else if(take("ncr")){int pos=tokens.get(at-1).start;left=checkedReal(callFunction("ncr",left,implicit(),pos),pos);}
                else if(take("∠")){
                    if(realOnly)throw new ExpressionFailureLocation.Math("Complex polar input not supported in this app",tokens.get(at-1).start);
                    Complex thetaValue=implicit();double r=real(left),theta=real(thetaValue);
                    if(r<0)throw new IllegalArgumentException("Polar magnitude must be nonnegative");
                    if(physicalRange){
                        int pos=tokens.get(Math.max(0,at-1)).start;
                        Complex th=thetaValue;
                        java.math.BigDecimal radius=left.decimalValue()!=null?left.decimalValue():java.math.BigDecimal.valueOf(r);
                        java.math.MathContext mc=PhysicalDecimalTranscendentals.guard(esPhysical);
                        java.math.BigDecimal cosine=PhysicalRangePolicy.trigDecimal("cos",th,angle,esPhysical,pos);
                        java.math.BigDecimal sine=PhysicalRangePolicy.trigDecimal("sin",th,angle,esPhysical,pos);
                        left=checkedReal(Complex.physicalComplex(radius.multiply(cosine,mc),radius.multiply(sine,mc),esPhysical),pos);
                    }else{
                        double rad=angle==Expression.Angle.DEG?Math.toRadians(theta):
                            angle==Expression.Angle.GRAD?theta*Math.PI/200:theta;
                        left=new Complex(r*Math.cos(rad),r*Math.sin(rad));
                    }
                }else return left;
            }}
            Complex implicit(){Complex left=convertedUnary();
                while(at<tokens.size()&&tokens.get(at).atom()){int pos=tokens.get(at).start;left=checkedReal(left.mul(convertedUnary()),pos);}
                return left;
            }
            // ES conversions have lower priority than signed/powered operands,
            // but higher than multiplication/addition (Casio priority table).
            boolean isScientificConversion(char c){return EsScientificToken.isConversion(c)||CwScientificToken.isConversion(c);}
            Complex convertedUnary(){
                Complex v;
                if(at<tokens.size()&&!tokens.get(at).atom()&&tokens.get(at).symbol.length()==1&&
                        isScientificConversion(tokens.get(at).symbol.charAt(0))){
                    v=checkedReal(variables.getOrDefault("ans",Complex.real(0)),tokens.get(at).start);
                }else v=unary();
                while(at<tokens.size()&&!tokens.get(at).atom()&&tokens.get(at).symbol.length()==1&&
                        isScientificConversion(tokens.get(at).symbol.charAt(0))){
                    Token command=tokens.get(at++);char token=command.symbol.charAt(0);
                    if(CwScientificToken.isConversion(token)){
                        if(v.im!=0)throw new ExpressionFailureLocation.Math("Real conversion input required",command.start);
                        java.math.BigDecimal prior=v.decimalValue()!=null?v.decimalValue():java.math.BigDecimal.valueOf(v.re);
                        java.math.BigDecimal converted=CwScientificToken.convert(token,prior);
                        v=checkedReal(physicalRange?Complex.physicalDecimal(converted,esPhysical):Complex.real(converted.doubleValue()),command.start);
                    }else {
                        int code=EsScientificToken.code(token);
                        if(physicalRange){
                            if(v.im!=0)throw new ExpressionFailureLocation.Math("Real conversion input required",command.start);
                            java.math.BigDecimal prior=v.decimalValue()!=null?v.decimalValue():java.math.BigDecimal.valueOf(v.re);
                            v=checkedReal(Complex.physicalDecimal(EsMetricConversions.convertDecimal(code,prior),esPhysical),command.start);
                        }else v=checkedReal(Complex.real(EsMetricConversions.convert(code,real(v))),command.start);
                    }
                }
                return v;
            }
            Complex unary(){if(take("+"))return unary();if(take("-")||take("−"))return unary().neg();return power();}
            Complex power(){Complex base=postfix();if(take("^")){int start=tokens.get(at-1).start;return checkedReal(powerValue(base,unary(),start),start);}return base;}
            Complex postfix(){Complex v=atomValue();for(;;){
                if(at<tokens.size()&&"owned-power".equals(tokens.get(at).symbol)){
                    Token power=tokens.get(at++);v=powerValue(v,power.value,power.start);
                }else if(take("!"))v=callFunction("fact",v,null,tokens.get(at-1).start);
                else if(take("%"))v=v.scale(.01);
                else if(at<tokens.size()&&!tokens.get(at).atom()&&tokens.get(at).symbol.length()==1&&EngineeringSymbols.isToken(tokens.get(at).symbol.charAt(0))){
                    Token suffix=tokens.get(at++);
                    int exponent=EngineeringSymbols.exponent(suffix.symbol.charAt(0));
                    if(physicalRange&&v.im==0){
                        java.math.BigDecimal exact=v.decimalValue()!=null?v.decimalValue():java.math.BigDecimal.valueOf(v.re);
                        v=Complex.physicalDecimal(exact.scaleByPowerOfTen(exponent),esPhysical);
                    }else v=v.scale(Math.pow(10,exponent));
                }
                else if(take("ʳ"))v=callFunction("anglerad",v,null,tokens.get(at-1).start);
                else if(take("ᵍ"))v=callFunction("anglegrad",v,null,tokens.get(at-1).start);
                else if(at<tokens.size()&&!tokens.get(at).atom()&&
                        ("°".equals(tokens.get(at).symbol)||SexagesimalMath.entry().equals(tokens.get(at).symbol))){
                    Token marker=tokens.get(at++);String separator=marker.symbol;
                    boolean physicalDms=SexagesimalMath.entry().equals(separator);
                    Complex degrees=v,minutes=Complex.ZERO,seconds=Complex.ZERO;
                    boolean hasMinutes=at+1<tokens.size()&&tokens.get(at).atom()&&
                        !tokens.get(at+1).atom()&&separator.equals(tokens.get(at+1).symbol);
                    if(hasMinutes){
                        minutes=tokens.get(at++).value;at++;
                        boolean hasSeconds=at+1<tokens.size()&&tokens.get(at).atom()&&
                            !tokens.get(at+1).atom()&&separator.equals(tokens.get(at+1).symbol);
                        if(hasSeconds){seconds=tokens.get(at++).value;at++;}
                    }
                    if(physicalRange&&(physicalDms||hasMinutes)){
                        if(!hasMinutes)throw new ExpressionFailureLocation.Syntax("Enter degrees and minutes",marker.start);
                        java.math.BigDecimal d=degrees.decimalValue()!=null?degrees.decimalValue():java.math.BigDecimal.valueOf(real(degrees));
                        java.math.BigDecimal m=minutes.decimalValue()!=null?minutes.decimalValue():java.math.BigDecimal.valueOf(real(minutes));
                        java.math.BigDecimal s=seconds.decimalValue()!=null?seconds.decimalValue():java.math.BigDecimal.valueOf(real(seconds));
                        if(m.signum()<0||s.signum()<0)throw new ExpressionFailureLocation.Math("Negative DMS component",marker.start);
                        java.math.BigDecimal fraction=m.multiply(java.math.BigDecimal.valueOf(60)).add(s)
                            .divide(java.math.BigDecimal.valueOf(3600),java.math.MathContext.DECIMAL128);
                        v=checkedReal(Complex.physicalDecimal(d.signum()<0?d.subtract(fraction):d.add(fraction),esPhysical),marker.start);
                    }else if(physicalRange){
                        v=PhysicalRangePolicy.convertAngle(v,Expression.Angle.DEG,angle,esPhysical,marker.start);
                    }else{
                        double d=real(degrees),m=real(minutes),s=real(seconds);
                        if(hasMinutes&&(d<0||m<0||m>=60||s<0||s>=60))throw new IllegalArgumentException("DMS components out of range");
                        double decimal=d+m/60+s/3600;
                        v=Complex.real(decimal*(angle==Expression.Angle.DEG?1:angle==Expression.Angle.GRAD?10d/9d:Math.PI/180));
                    }
                }
                else return v;
                v=checkedReal(v,tokens.get(Math.max(0,at-1)).start);
            }}
            Complex atomValue(){if(at>=tokens.size()||!tokens.get(at).atom())throw new ExpressionFailureLocation.Syntax("Expression incomplete",at<tokens.size()?tokens.get(at).start:end);
                Token token=tokens.get(at++);return checkedReal(token.value,token.start);}
        }
    }
}
