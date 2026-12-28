package com.novacalc.desktop;

import com.novacalc.app.math.MatrixMath;
import com.novacalc.app.math.EsScientificToken;
import com.novacalc.app.math.EngineeringSymbols;
import com.novacalc.app.math.CwScientificToken;
import com.novacalc.app.math.PhysicalPowerToken;
import com.novacalc.app.math.VectorMath;
import com.novacalc.app.math.PhysicalLinearAlgebra;
import com.novacalc.app.math.PhysicalRangePolicy;
import com.novacalc.app.math.Complex;
import com.novacalc.app.math.DecimalLinearAlgebra;
import java.math.*;
import java.util.function.Function;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/** Bounded parser for the physical ES Matrix/Vector expression language.
 * Reuses the shared numerical operations. No Advanced-only commands. */
final class PhysicalRegisterExpression {
    private final String text;
    private final boolean matrix,cw,precise;
    private final Map<String,?> matrices;
    private final Map<String,?> vectors;
    private final Function<String,? extends Number> scalar;
    private int pos,depth;
    private PhysicalRegisterExpression(String text,boolean matrix,Map<String,?> matrices,
            Map<String,?> vectors,Function<String,? extends Number> scalar,boolean cw,boolean precise){
        if(text.length()>1024)throw new IllegalArgumentException("Expression too long");
        this.text=text;this.matrix=matrix;this.cw=cw;this.matrices=matrices;this.vectors=vectors;this.scalar=scalar;this.precise=precise;
    }
    static Object evaluate(String text,boolean matrix,Map<String,double[][]> matrices,
            Map<String,double[]> vectors,ToDoubleFunction<String> scalar){
        return evaluate(text,matrix,matrices,vectors,scalar,false);
    }
    static Object evaluate(String text,boolean matrix,Map<String,double[][]> matrices,
            Map<String,double[]> vectors,ToDoubleFunction<String> scalar,boolean cw){
        PhysicalRegisterExpression p=new PhysicalRegisterExpression(text,matrix,matrices,vectors,scalar::applyAsDouble,cw,false);
        return p.finish();
    }
    static Object evaluatePrecise(String text,boolean matrix,Map<String,BigDecimal[][]> matrices,
            Map<String,BigDecimal[]> vectors,Function<String,BigDecimal> scalar,boolean cw){
        return new PhysicalRegisterExpression(text,matrix,matrices,vectors,scalar,cw,true).finish();
    }
    private Object finish(){
        Object result=sum();space();
        if(pos!=text.length())throw new IllegalArgumentException("Syntax ERROR");
        return checked(result);
    }
    private BigDecimal checkedDecimal(BigDecimal x){
        Complex c=PhysicalRangePolicy.checked(Complex.physicalDecimal(x,!cw),0);
        return c.decimalValue()!=null?c.decimalValue():BigDecimal.valueOf(c.re);
    }
    /** Apply physical numeric limits to results at every expression-level
     * operation, before a later operation can conceal overflow or underflow. */
    private Object checked(Object x){
        if(precise){
            if(x instanceof BigDecimal a)return checkedDecimal(a);
            if(x instanceof BigDecimal[] a){for(int i=0;i<a.length;i++)a[i]=checkedDecimal(a[i]);return a;}
            if(x instanceof BigDecimal[][] a){for(BigDecimal[] row:a)checked(row);return a;}
            throw new IllegalArgumentException("Dimension ERROR");
        }
        if(x instanceof Number)return PhysicalRangePolicy.checked(Complex.real(((Number)x).doubleValue()),0).re;
        if(x instanceof double[] a){
            for(int i=0;i<a.length;i++)a[i]=PhysicalRangePolicy.checked(Complex.real(a[i]),0).re;
        }else if(x instanceof double[][] a){
            for(double[] row:a)checked(row);
        }else throw new IllegalArgumentException("Dimension ERROR");
        return x;
    }
    private void space(){while(pos<text.length()&&Character.isWhitespace(text.charAt(pos)))pos++;}
    private boolean take(String s){space();if(text.startsWith(s,pos)){pos+=s.length();return true;}return false;}
    private Object sum(){
        Object v=product();
        for(;;){if(take("+"))v=checked(combine(v,product(),'+'));else if(take("-"))v=checked(combine(v,product(),'-'));else return v;}
    }
    private Object product(){
        Object v=dot();
        for(;;){
            if(take("*"))v=checked(combine(v,dot(),'*'));
            else if(take("/"))v=checked(combine(v,dot(),'/'));
            else return v;
        }
    }
    private Object dot(){
        Object v=implicit();for(;;){if(take("·"))v=checked(combine(v,implicit(),'·'));else if(cw&&take("×"))v=checked(combine(v,implicit(),'×'));else return v;}
    }
    private Object implicit(){
        Object v=converted();
        for(;;){space();if(pos>=text.length())return v;
            char c=text.charAt(pos);
            if(c=='('||c=='π'||Character.isLetter(c)||Character.isDigit(c)||c=='.'||EsScientificToken.isConstant(c)||CwScientificToken.isConstant(c)||c==EsScientificToken.EULER||com.novacalc.app.math.PhysicalRandomToken.isToken(c))v=checked(combine(v,converted(),'*'));
            else return v;
        }
    }
    private Object converted(){
        Object v=unary();
        while(pos<text.length()&&(EsScientificToken.isConversion(text.charAt(pos))||CwScientificToken.isConversion(text.charAt(pos)))){
            if(!(v instanceof Number))throw new IllegalArgumentException("Dimension ERROR");
            char t=text.charAt(pos++);
            v=scalar.apply(v.toString()+t);
        }
        return v;
    }
    private Object unary(){
        if(++depth>48)throw new IllegalArgumentException("Expression nested too deeply");
        try{
            if(precise)return preciseUnary();
            if(take("-"))return checked(scale(unary(),-1));
            if(take("+"))return unary();
            Object v=checked(atom());
            if(take("^")){
                int power;boolean grouped=take("(");
                if(take("-1"))power=-1;else if(take("2"))power=2;else if(take("3"))power=3;
                else throw new IllegalArgumentException("Syntax ERROR");
                if(grouped&&!take(")"))throw new IllegalArgumentException("Syntax ERROR");
                if(v instanceof double[][] a){
                    if(power==-1)v=PhysicalLinearAlgebra.inverse(a);
                    else {
                        double[][] square=(double[][])checked(PhysicalLinearAlgebra.multiply(a,a));
                        v=power==2?square:PhysicalLinearAlgebra.multiply(square,a);
                    }
                }
                else if(v instanceof Number)v=Math.pow(((Number)v).doubleValue(),power);
                else throw new IllegalArgumentException("Dimension ERROR");
            }
            while(pos<text.length()&&("°ʳᵍ!".indexOf(text.charAt(pos))>=0||EngineeringSymbols.isToken(text.charAt(pos)))){
                if(!(v instanceof Number))throw new IllegalArgumentException("Dimension ERROR");
                char t=text.charAt(pos++);
                v=scalar.apply(v.toString()+t);
            }
            return checked(v);
        }finally{depth--;}
    }
    /** Physical scalar powers use the shared mathematical engine; matrix
     * powers remain restricted to the three published register operations. */
    private Object preciseUnary(){
        if(take("-"))return checked(scaleDecimal(unary(),BigDecimal.ONE.negate()));
        if(take("+"))return unary();
        Object v=checked(atom());
        for(;;){
            space();
            if(pos<text.length()&&("°ʳᵍ!%".indexOf(text.charAt(pos))>=0||EngineeringSymbols.isToken(text.charAt(pos)))){
                if(!(v instanceof BigDecimal number))throw new IllegalArgumentException("Dimension ERROR");
                char suffix=text.charAt(pos++);v=checked(scalar.apply(number.toString()+suffix));continue;
            }
            Object power;
            if(pos<text.length()&&PhysicalPowerToken.isToken(text.charAt(pos)))power=BigDecimal.valueOf(PhysicalPowerToken.exponent(text.charAt(pos++)));
            else if(take("^")){
                if(take("(")){power=sum();closeFunction();}
                else power=unary();
            }else return checked(v);
            if(!(power instanceof BigDecimal exponent))throw new IllegalArgumentException("Dimension ERROR");
            if(v instanceof BigDecimal[][] a){
                if(exponent.stripTrailingZeros().scale()>0)throw new IllegalArgumentException("Matrix power requires -1, 2, or 3");
                int n;try{n=exponent.intValueExact();}catch(ArithmeticException e){throw new IllegalArgumentException("Matrix power requires -1, 2, or 3");}
                if(n==-1)v=DecimalLinearAlgebra.inverse(a);
                else if(n==2||n==3){
                    BigDecimal[][] square=(BigDecimal[][])checked(DecimalLinearAlgebra.multiply(a,a));
                    v=n==2?square:DecimalLinearAlgebra.multiply(square,a);
                }else throw new IllegalArgumentException("Matrix power requires -1, 2, or 3");
            }else if(v instanceof BigDecimal a){
                Complex result=PhysicalRangePolicy.power(Complex.physicalDecimal(a,!cw),Complex.physicalDecimal(exponent,!cw),true,0,!cw);
                v=result.decimalValue()!=null?result.decimalValue():BigDecimal.valueOf(result.re);
            }else throw new IllegalArgumentException("Dimension ERROR");
            v=checked(v);
        }
    }
    /** A fully scalar parenthesized expression or function call is evaluated
     * as one AST subtree, avoiding a second restricted scientific parser. */
    private Number scalarSubtree(){
        space();int start=pos,open=pos;
        if(pos>=text.length())return null;
        char first=text.charAt(pos);
        if(first!='('){
            if(!Character.isLetter(first))return null;
            while(open<text.length()&&(Character.isLetterOrDigit(text.charAt(open))||text.charAt(open)=='_'))open++;
            if(open>=text.length()||text.charAt(open)!='(')return null;
        }
        int depth=1,end=open+1;
        for(;end<text.length();end++){
            char ch=text.charAt(end);if(ch=='(')depth++;else if(ch==')'){if(--depth==0){end++;break;}}
        }
        String fragment=text.substring(start,end);
        if(fragment.matches("(?s).*(?:Mat|Vct)(?:Ans|[ABCD]).*")||fragment.contains("Identity("))return null;
        if(depth>1)return null;
        if(depth==1)fragment+=")";
        Number value=scalar.apply(fragment);pos=end;return value;
    }
    private Object atom(){
        if(precise){Number delegated=scalarSubtree();if(delegated!=null)return delegated;}
        if(take("(")){Object v=sum();if(!take(")"))throw new IllegalArgumentException("Syntax ERROR");return v;}
        if(cw&&matrix&&take("Identity(")){
            Object size=sum();closeFunction();
            if(!(size instanceof Number))throw new IllegalArgumentException("Dimension ERROR");
            double n=((Number)size).doubleValue();
            if(n<1||n>4||n!=Math.rint(n)||size instanceof BigDecimal d&&d.stripTrailingZeros().scale()>0)throw new IllegalArgumentException("Dimension ERROR");
            if(precise){BigDecimal[][] result=new BigDecimal[(int)n][(int)n];for(int i=0;i<n;i++)for(int j=0;j<n;j++)result[i][j]=i==j?BigDecimal.ONE:BigDecimal.ZERO;return result;}
            double[][] result=new double[(int)n][(int)n];for(int i=0;i<n;i++)result[i][i]=1;
            return result;
        }
        if(cw&&!matrix&&take("Angle(")){
            Object a=sum();if(!take(","))throw new IllegalArgumentException("Syntax ERROR");
            Object b=sum();closeFunction();
            if(precise){
                if(!(a instanceof BigDecimal[] x)||!(b instanceof BigDecimal[] y))throw new IllegalArgumentException("Dimension ERROR");
                return BigDecimal.valueOf(DecimalLinearAlgebra.angle(x,y)/Math.PI*2).multiply((BigDecimal)scalar.apply("acos(0)"));
            }
            if(!(a instanceof double[])||!(b instanceof double[]))throw new IllegalArgumentException("Dimension ERROR");
            double[] x=(double[])a,y=(double[])b;
            if(x.length!=y.length)throw new IllegalArgumentException("Dimension ERROR");
            double rad=PhysicalLinearAlgebra.angle(x,y);
            // Use the active scalar evaluator to convert radians to the configured angle unit.
            return rad/Math.PI*2*scalar.apply("acos(0)").doubleValue();
        }
        if(cw&&!matrix&&take("UnitV(")){
            Object v=sum();closeFunction();
            if(precise&&v instanceof BigDecimal[] a)return DecimalLinearAlgebra.unit(a);
            if(!(v instanceof double[]))throw new IllegalArgumentException("Dimension ERROR");
            return PhysicalLinearAlgebra.unit((double[])v);
        }
        for(String name:new String[]{"det(","Det(","Trn(","Abs(","sqrt(","sin(","cos(","tan(","asin(","acos(","atan(","ln(","log("}){
            if(!take(name))continue;
            Object v=sum();closeFunction();
            if(precise&&v instanceof BigDecimal[][] a&&matrix){
                if(name.equals("det(")||name.equals("Det("))return DecimalLinearAlgebra.determinant(a);
                if(name.equals("Trn("))return DecimalLinearAlgebra.transpose(a);
                if(name.equals("Abs("))return DecimalLinearAlgebra.abs(a);
                throw new IllegalArgumentException("Dimension ERROR");
            }
            if(precise&&v instanceof BigDecimal[] a&&!matrix&&name.equals("Abs("))return DecimalLinearAlgebra.magnitude(a);
            if(v instanceof BigDecimal a){
                if(name.equals("Abs("))return a.abs();
                if(!name.equals("det(")&&!name.equals("Det(")&&!name.equals("Trn("))return scalar.apply(name+a.toString()+")");
            }
            if(v instanceof double[][]&&matrix){
                double[][] a=(double[][])v;
                if(name.equals("det(")||name.equals("Det("))return PhysicalLinearAlgebra.determinant(a);
                if(name.equals("Trn("))return MatrixMath.transpose(a);
                if(name.equals("Abs("))return MatrixMath.elementAbs(a);
                throw new IllegalArgumentException("Dimension ERROR");
            }
            if(v instanceof double[]&&!matrix&&name.equals("Abs("))return PhysicalLinearAlgebra.magnitude((double[])v);
            if(v instanceof Number){
                double x=((Number)v).doubleValue();
                if(name.equals("Abs("))return Math.abs(x);
                if(!name.equals("det(")&&!name.equals("Det(")&&!name.equals("Trn("))return scalar.apply(name+Double.toString(x)+")");
            }
            throw new IllegalArgumentException("Dimension ERROR");
        }
        String prefix=matrix?"Mat":"Vct";
        for(String suffix:cw?new String[]{"Ans","A","B","C","D"}:new String[]{"Ans","A","B","C"}){
            String name=prefix+suffix;
            if(take(name)){
                Object register=matrix?matrices.get(name):vectors.get(name);
                if(register==null)throw new IllegalArgumentException("Dimension ERROR: undefined register "+name);
                if(precise)return matrix?DecimalLinearAlgebra.copy((BigDecimal[][])register):DecimalLinearAlgebra.copy((BigDecimal[])register);
                return matrix?MatrixMath.copy((double[][])register):((double[])register).clone();
            }
        }
        space();int start=pos;
        if(take("ans")||take("Ans"))return scalar.apply("ans");
        if(take("π"))return precise?scalar.apply("π"):Math.PI;
        if(pos<text.length()&&text.charAt(pos)==EsScientificToken.EULER){pos++;return scalar.apply(EsScientificToken.euler());}
        if(pos<text.length()&&com.novacalc.app.math.PhysicalRandomToken.isToken(text.charAt(pos))){char t=text.charAt(pos++);return scalar.apply(String.valueOf(t));}
        if(pos<text.length()&&CwScientificToken.isConstant(text.charAt(pos))){char t=text.charAt(pos++);return scalar.apply(String.valueOf(t));}
        if(pos<text.length()&&EsScientificToken.isConstant(text.charAt(pos))){char t=text.charAt(pos++);return precise?scalar.apply(String.valueOf(t)):EsScientificToken.value(t);}
        if(pos<text.length()&&(cw?"abcdefxyzABCDEFXYZ":"abcdefxymABCDEFXYM").indexOf(text.charAt(pos))>=0){pos++;return scalar.apply(text.substring(start,pos));}
        while(pos<text.length()&&("0123456789.".indexOf(text.charAt(pos))>=0))pos++;
        if(pos==start)throw new IllegalArgumentException("Syntax ERROR");
        if(pos<text.length()&&(text.charAt(pos)=='E'||text.charAt(pos)=='e')){
            pos++;if(pos<text.length()&&(text.charAt(pos)=='+'||text.charAt(pos)=='-'))pos++;
            while(pos<text.length()&&Character.isDigit(text.charAt(pos)))pos++;
        }
        return scalar.apply(text.substring(start,pos));
    }
    private void closeFunction(){if(!take(")")&&pos!=text.length())throw new IllegalArgumentException("Syntax ERROR");}
    private static Object scale(Object v,double factor){
        if(v instanceof Number)return ((Number)v).doubleValue()*factor;
        if(v instanceof double[][])return MatrixMath.scale((double[][])v,factor);
        if(v instanceof double[])return VectorMath.scale((double[])v,factor);
        throw new IllegalArgumentException("Dimension ERROR");
    }
    private static double[] cross(double[] x,double[] y){return PhysicalLinearAlgebra.cross(x,y);}
    private static Object scaleDecimal(Object v,BigDecimal factor){
        if(v instanceof BigDecimal a)return a.multiply(factor);
        if(v instanceof BigDecimal[][] a)return DecimalLinearAlgebra.scale(a,factor);
        if(v instanceof BigDecimal[] a)return DecimalLinearAlgebra.scale(a,factor);
        throw new IllegalArgumentException("Dimension ERROR");
    }
    private static Object combineDecimal(Object a,Object b,char op){
        MathContext guard=new MathContext(48,RoundingMode.HALF_UP);
        if(a instanceof BigDecimal x&&b instanceof BigDecimal y)return switch(op){
            case '+'->x.add(y);case '-'->x.subtract(y);case '*'->x.multiply(y);case '/'->x.divide(y,guard);default->throw new IllegalArgumentException("Dimension ERROR");};
        if(op=='*'&&a instanceof BigDecimal x)return scaleDecimal(b,x);
        if(op=='*'&&b instanceof BigDecimal x)return scaleDecimal(a,x);
        if(op=='/'&&b instanceof BigDecimal x){
            if(x.signum()==0)throw new ArithmeticException("Division by zero");
            if(a instanceof BigDecimal[][] m)return DecimalLinearAlgebra.divide(m,x);
            if(a instanceof BigDecimal[] v)return DecimalLinearAlgebra.divide(v,x);
        }
        if(a instanceof BigDecimal[][] x&&b instanceof BigDecimal[][] y)return switch(op){
            case '+'->DecimalLinearAlgebra.add(x,y,false);case '-'->DecimalLinearAlgebra.add(x,y,true);case '*'->DecimalLinearAlgebra.multiply(x,y);
            default->throw new IllegalArgumentException("Dimension ERROR");};
        if(a instanceof BigDecimal[] x&&b instanceof BigDecimal[] y)return switch(op){
            case '+'->DecimalLinearAlgebra.add(x,y,false);case '-'->DecimalLinearAlgebra.add(x,y,true);
            case '*','×'->DecimalLinearAlgebra.cross(x,y);case '·'->DecimalLinearAlgebra.dot(x,y);
            default->throw new IllegalArgumentException("Dimension ERROR");};
        throw new IllegalArgumentException("Dimension ERROR");
    }
    private Object combine(Object a,Object b,char op){
        if(precise)return combineDecimal(a,b,op);
        if(a instanceof Number&&b instanceof Number){
            double x=((Number)a).doubleValue(),y=((Number)b).doubleValue();
            return switch(op){case '+'->x+y;case '-'->x-y;case '*'->x*y;case '/'->{if(y==0)throw new ArithmeticException("Division by zero");yield x/y;}default->throw new IllegalArgumentException("Syntax ERROR");};
        }
        if(op=='*'&&a instanceof Number)return scale(b,((Number)a).doubleValue());
        if(op=='*'&&b instanceof Number)return scale(a,((Number)b).doubleValue());
        if(op=='/'&&b instanceof Number){double y=((Number)b).doubleValue();if(y==0)throw new ArithmeticException("Division by zero");return scale(a,1/y);}
        if(a instanceof double[][]&&b instanceof double[][]){
            double[][] x=(double[][])a,y=(double[][])b;
            if((op=='+'||op=='-')&&(x.length!=y.length||x[0].length!=y[0].length)||op=='*'&&x[0].length!=y.length)throw new IllegalArgumentException("Dimension ERROR");
            return switch(op){case '+'->MatrixMath.add(x,y);case '-'->MatrixMath.subtract(x,y);case '*'->PhysicalLinearAlgebra.multiply(x,y);default->throw new IllegalArgumentException("Dimension ERROR");};
        }
        if(a instanceof double[]&&b instanceof double[]){
            double[] x=(double[])a,y=(double[])b;
            if(x.length!=y.length)throw new IllegalArgumentException("Dimension ERROR");
            return switch(op){case '+'->VectorMath.add(x,y);case '-'->VectorMath.subtract(x,y);case '*','×'->cross(x,y);case '·'->PhysicalLinearAlgebra.dot(x,y);default->throw new IllegalArgumentException("Dimension ERROR");};
        }
        throw new IllegalArgumentException("Dimension ERROR");
    }
}
