package com.novacalc.desktop;

import com.novacalc.app.math.MatrixMath;
import com.novacalc.app.math.EsScientificToken;
import com.novacalc.app.math.VectorMath;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/** Bounded parser for the physical ES Matrix/Vector expression language.
 * Reuses the shared numerical operations. No Advanced-only commands. */
final class PhysicalRegisterExpression {
    private final String text;
    private final boolean matrix,cw;
    private final Map<String,double[][]> matrices;
    private final Map<String,double[]> vectors;
    private final ToDoubleFunction<String> scalar;
    private int pos,depth;
    private PhysicalRegisterExpression(String text,boolean matrix,Map<String,double[][]> matrices,
            Map<String,double[]> vectors,ToDoubleFunction<String> scalar,boolean cw){
        if(text.length()>1024)throw new IllegalArgumentException("Expression too long");
        this.text=text;this.matrix=matrix;this.cw=cw;this.matrices=matrices;this.vectors=vectors;this.scalar=scalar;
    }
    static Object evaluate(String text,boolean matrix,Map<String,double[][]> matrices,
            Map<String,double[]> vectors,ToDoubleFunction<String> scalar){
        return evaluate(text,matrix,matrices,vectors,scalar,false);
    }
    static Object evaluate(String text,boolean matrix,Map<String,double[][]> matrices,
            Map<String,double[]> vectors,ToDoubleFunction<String> scalar,boolean cw){
        PhysicalRegisterExpression p=new PhysicalRegisterExpression(text,matrix,matrices,vectors,scalar,cw);
        Object result=p.sum();p.space();
        if(p.pos!=p.text.length())throw new IllegalArgumentException("Syntax ERROR");
        finite(result);return result;
    }
    private static void finite(Object x){
        if(x instanceof Number){if(!Double.isFinite(((Number)x).doubleValue()))throw new ArithmeticException("Math ERROR");}
        else if(x instanceof double[])for(double n:(double[])x)finite(n);
        else for(double[] row:(double[][])x)finite(row);
    }
    private void space(){while(pos<text.length()&&Character.isWhitespace(text.charAt(pos)))pos++;}
    private boolean take(String s){space();if(text.startsWith(s,pos)){pos+=s.length();return true;}return false;}
    private Object sum(){
        Object v=product();
        for(;;){if(take("+"))v=combine(v,product(),'+');else if(take("-"))v=combine(v,product(),'-');else return v;}
    }
    private Object product(){
        Object v=dot();
        for(;;){
            if(take("*"))v=combine(v,dot(),'*');
            else if(take("/"))v=combine(v,dot(),'/');
            else return v;
        }
    }
    private Object dot(){
        Object v=implicit();for(;;){if(take("·"))v=combine(v,implicit(),'·');else if(cw&&take("×"))v=combine(v,implicit(),'×');else return v;}
    }
    private Object implicit(){
        Object v=converted();
        for(;;){space();if(pos>=text.length())return v;
            char c=text.charAt(pos);
            if(c=='('||c=='π'||Character.isLetter(c)||Character.isDigit(c)||c=='.'||EsScientificToken.isConstant(c))v=combine(v,converted(),'*');
            else return v;
        }
    }
    private Object converted(){
        Object v=unary();
        while(pos<text.length()&&EsScientificToken.isConversion(text.charAt(pos))){
            if(!(v instanceof Number))throw new IllegalArgumentException("Dimension ERROR");
            char t=text.charAt(pos++);
            v=scalar.applyAsDouble(Double.toString(((Number)v).doubleValue())+t);
        }
        return v;
    }
    private Object unary(){
        if(++depth>48)throw new IllegalArgumentException("Expression nested too deeply");
        try{
            if(take("-"))return scale(unary(),-1);
            if(take("+"))return unary();
            Object v=atom();
            if(take("^")){
                int power;
                if(take("-1"))power=-1;else if(take("2"))power=2;else if(take("3"))power=3;
                else throw new IllegalArgumentException("Syntax ERROR");
                if(v instanceof double[][])v=power==-1?MatrixMath.inverse((double[][])v):MatrixMath.power((double[][])v,power);
                else if(v instanceof Number)v=Math.pow(((Number)v).doubleValue(),power);
                else throw new IllegalArgumentException("Dimension ERROR");
            }
            while(pos<text.length()&&"°ʳᵍ!".indexOf(text.charAt(pos))>=0){
                if(!(v instanceof Number))throw new IllegalArgumentException("Dimension ERROR");
                char t=text.charAt(pos++);
                v=scalar.applyAsDouble(Double.toString(((Number)v).doubleValue())+t);
            }
            return v;
        }finally{depth--;}
    }
    private Object atom(){
        if(take("(")){Object v=sum();if(!take(")"))throw new IllegalArgumentException("Syntax ERROR");return v;}
        if(cw&&matrix&&take("Identity(")){
            Object size=sum();closeFunction();
            if(!(size instanceof Number))throw new IllegalArgumentException("Dimension ERROR");
            double n=((Number)size).doubleValue();
            if(n<1||n>4||n!=Math.rint(n))throw new IllegalArgumentException("Dimension ERROR");
            double[][] result=new double[(int)n][(int)n];for(int i=0;i<n;i++)result[i][i]=1;
            return result;
        }
        if(cw&&!matrix&&take("Angle(")){
            Object a=sum();if(!take(","))throw new IllegalArgumentException("Syntax ERROR");
            Object b=sum();closeFunction();
            if(!(a instanceof double[])||!(b instanceof double[]))throw new IllegalArgumentException("Dimension ERROR");
            double[] x=(double[])a,y=(double[])b;
            if(x.length!=y.length)throw new IllegalArgumentException("Dimension ERROR");
            double rad=VectorMath.angle(x,y);
            // Use the active scalar evaluator to convert radians to the configured angle unit.
            return rad/Math.PI*2*scalar.applyAsDouble("acos(0)");
        }
        if(cw&&!matrix&&take("UnitV(")){
            Object v=sum();closeFunction();if(!(v instanceof double[]))throw new IllegalArgumentException("Dimension ERROR");
            return VectorMath.unit((double[])v);
        }
        for(String name:new String[]{"det(","Det(","Trn(","Abs(","sqrt(","sin(","cos(","tan(","asin(","acos(","atan(","ln(","log("}){
            if(!take(name))continue;
            Object v=sum();closeFunction();
            if(v instanceof double[][]&&matrix){
                double[][] a=(double[][])v;
                if(name.equals("det(")||name.equals("Det("))return MatrixMath.det(a);
                if(name.equals("Trn("))return MatrixMath.transpose(a);
                if(name.equals("Abs("))return MatrixMath.elementAbs(a);
                throw new IllegalArgumentException("Dimension ERROR");
            }
            if(v instanceof double[]&&!matrix&&name.equals("Abs("))return VectorMath.magnitude((double[])v);
            if(v instanceof Number){
                double x=((Number)v).doubleValue();
                if(name.equals("Abs("))return Math.abs(x);
                if(!name.equals("det(")&&!name.equals("Det(")&&!name.equals("Trn("))return scalar.applyAsDouble(name+Double.toString(x)+")");
            }
            throw new IllegalArgumentException("Dimension ERROR");
        }
        String prefix=matrix?"Mat":"Vct";
        for(String suffix:cw?new String[]{"Ans","A","B","C","D"}:new String[]{"Ans","A","B","C"}){
            String name=prefix+suffix;
            if(take(name)){
                if(matrix){double[][] a=matrices.get(name);if(a==null)throw new IllegalArgumentException("Dimension ERROR: undefined matrix "+name);return MatrixMath.copy(a);}
                double[] v=vectors.get(name);if(v==null)throw new IllegalArgumentException("Dimension ERROR: undefined vector "+name);return v.clone();
            }
        }
        space();int start=pos;
        if(take("ans")||take("Ans"))return scalar.applyAsDouble("ans");
        if(take("π"))return Math.PI;
        if(pos<text.length()&&EsScientificToken.isConstant(text.charAt(pos)))return EsScientificToken.value(text.charAt(pos++));
        if(pos<text.length()&&"abcdefxymABCDEFXYM".indexOf(text.charAt(pos))>=0){pos++;return scalar.applyAsDouble(text.substring(start,pos));}
        while(pos<text.length()&&("0123456789.".indexOf(text.charAt(pos))>=0))pos++;
        if(pos==start)throw new IllegalArgumentException("Syntax ERROR");
        if(pos<text.length()&&(text.charAt(pos)=='E'||text.charAt(pos)=='e')){
            pos++;if(pos<text.length()&&(text.charAt(pos)=='+'||text.charAt(pos)=='-'))pos++;
            while(pos<text.length()&&Character.isDigit(text.charAt(pos)))pos++;
        }
        return scalar.applyAsDouble(text.substring(start,pos));
    }
    private void closeFunction(){if(!take(")")&&pos!=text.length())throw new IllegalArgumentException("Syntax ERROR");}
    private static Object scale(Object v,double factor){
        if(v instanceof Number)return ((Number)v).doubleValue()*factor;
        if(v instanceof double[][])return MatrixMath.scale((double[][])v,factor);
        if(v instanceof double[])return VectorMath.scale((double[])v,factor);
        throw new IllegalArgumentException("Dimension ERROR");
    }
    private static double[] cross(double[] x,double[] y){
        if(x.length==2&&y.length==2)return new double[]{0,0,x[0]*y[1]-x[1]*y[0]};
        if(x.length!=y.length)throw new IllegalArgumentException("Dimension ERROR");
        return VectorMath.cross(x,y);
    }
    private static Object combine(Object a,Object b,char op){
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
            return switch(op){case '+'->MatrixMath.add(x,y);case '-'->MatrixMath.subtract(x,y);case '*'->MatrixMath.multiply(x,y);default->throw new IllegalArgumentException("Dimension ERROR");};
        }
        if(a instanceof double[]&&b instanceof double[]){
            double[] x=(double[])a,y=(double[])b;
            if(x.length!=y.length)throw new IllegalArgumentException("Dimension ERROR");
            return switch(op){case '+'->VectorMath.add(x,y);case '-'->VectorMath.subtract(x,y);case '*','×'->cross(x,y);case '·'->VectorMath.dot(x,y);default->throw new IllegalArgumentException("Dimension ERROR");};
        }
        throw new IllegalArgumentException("Dimension ERROR");
    }
}
