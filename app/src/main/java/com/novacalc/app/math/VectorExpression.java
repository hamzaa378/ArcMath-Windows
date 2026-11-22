package com.novacalc.app.math;

import java.util.Locale;
import java.util.Map;

/** Subset of the physical Vector-app expression language: VctA–D and VctAns,
 * vector +/−, scalar products, dot, cross, magnitude, unit vector and angle.
 * No Android dependency; all operations require matching vector dimensions.
 */
public final class VectorExpression {
    private VectorExpression(){}
    public static Object evaluate(String expression,Map<String,double[]> registers,Expression.Angle unit){
        Parser parser=new Parser(expression,registers,unit);
        Object value=parser.expr();parser.skip();
        if(parser.pos!=parser.src.length())throw new IllegalArgumentException("Invalid vector expression at "+parser.pos);
        return value;
    }
    private static class Parser {
        final String src;final Map<String,double[]> vectors;final Expression.Angle angle;
        int pos=0;
        Parser(String text,Map<String,double[]> vectors,Expression.Angle angle){
            if(text==null||text.isEmpty())throw new IllegalArgumentException("Empty vector expression");
            src=text.replace('×','*').replace('−','-');this.vectors=vectors;this.angle=angle;
        }
        void skip(){while(pos<src.length()&&Character.isWhitespace(src.charAt(pos)))pos++;}
        boolean eat(char c){skip();if(pos<src.length()&&src.charAt(pos)==c){pos++;return true;}return false;}
        void need(char c){if(!eat(c))throw new IllegalArgumentException("Missing "+c+" at "+pos);}
        Object expr(){Object v=term();while(true){if(eat('+'))v=add(v,term());else if(eat('-'))v=sub(v,term());else return v;}}
        Object term(){Object v=atom();while(true){if(eat('*'))v=mul(v,atom());else if(eat('/')){
            Object b=atom();if(!(b instanceof Double))throw new IllegalArgumentException("Scalar divisor required");
            double d=(Double)b;if(d==0)throw new ArithmeticException("Division by zero");v=mul(v,1.0/d);
        }else return v;}}
        Object atom(){
            skip();if(eat('-'))return mul(-1.0,atom());if(eat('+'))return atom();
            if(eat('(')){Object v=expr();need(')');return v;}
            if(pos<src.length()&&(Character.isDigit(src.charAt(pos))||src.charAt(pos)=='.')){
                int start=pos;while(pos<src.length()&&(Character.isDigit(src.charAt(pos))||src.charAt(pos)=='.'))pos++;
                if(pos<src.length()&&(src.charAt(pos)=='e'||src.charAt(pos)=='E')){
                    int old=pos++;if(pos<src.length()&&(src.charAt(pos)=='+'||src.charAt(pos)=='-'))pos++;
                    int first=pos;while(pos<src.length()&&Character.isDigit(src.charAt(pos)))pos++;
                    if(first==pos)pos=old;
                }
                return Double.valueOf(src.substring(start,pos));
            }
            int start=pos;while(pos<src.length()&&Character.isLetter(src.charAt(pos)))pos++;
            if(start==pos)throw new IllegalArgumentException("Expected a vector, scalar or function at "+pos);
            String name=src.substring(start,pos);
            if(eat('(')){
                Object a=expr();Object b=null;if(eat(','))b=expr();need(')');
                switch(name.toLowerCase(Locale.ROOT)){
                    case "dot":if(b==null)throw new IllegalArgumentException("dot needs two vectors");return VectorMath.dot(vector(a),vector(b));
                    case "cross":if(b==null)throw new IllegalArgumentException("cross needs two vectors");return VectorMath.cross(vector(a),vector(b));
                    case "norm":case "abs":if(b!=null)throw new IllegalArgumentException("norm takes one vector");return VectorMath.magnitude(vector(a));
                    case "unit":if(b!=null)throw new IllegalArgumentException("unit takes one vector");return VectorMath.unit(vector(a));
                    case "angle":if(b==null)throw new IllegalArgumentException("angle needs two vectors");
                        double radians=VectorMath.angle(vector(a),vector(b));
                        return angle==Expression.Angle.DEG?Math.toDegrees(radians):
                            angle==Expression.Angle.GRAD?Math.toDegrees(radians)*10/9:radians;
                    default:throw new IllegalArgumentException("Unknown vector function: "+name);
                }
            }
            for(String key:new String[]{"VctA","VctB","VctC","VctD","VctAns"})if(key.equalsIgnoreCase(name)){
                double[] value=vectors.get(key);
                if(value==null)throw new IllegalArgumentException(key+" undefined");
                return value.clone();
            }
            throw new IllegalArgumentException("Unknown vector: "+name);
        }
    }
    private static double[] vector(Object v){if(!(v instanceof double[]))throw new IllegalArgumentException("Vector needed");return (double[])v;}
    private static Object add(Object a,Object b){
        if(a instanceof double[]&&b instanceof double[])return VectorMath.add((double[])a,(double[])b);
        if(a instanceof Double&&b instanceof Double)return (Double)a+(Double)b;
        throw new IllegalArgumentException("Mismatched vector addition");
    }
    private static Object sub(Object a,Object b){
        if(a instanceof double[]&&b instanceof double[])return VectorMath.subtract((double[])a,(double[])b);
        if(a instanceof Double&&b instanceof Double)return (Double)a-(Double)b;
        throw new IllegalArgumentException("Mismatched vector subtraction");
    }
    private static Object mul(Object a,Object b){
        if(a instanceof double[]&&b instanceof Double)return VectorMath.scale((double[])a,(Double)b);
        if(a instanceof Double&&b instanceof double[])return VectorMath.scale((double[])b,(Double)a);
        if(a instanceof Double&&b instanceof Double)return (Double)a*(Double)b;
        throw new IllegalArgumentException("Use dot(A,B) for dot product");
    }
}
