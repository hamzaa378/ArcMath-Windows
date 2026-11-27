package com.novacalc.app.math;

import java.util.Locale;
import java.util.Map;

/** Evaluates a documented subset of CW Matrix-app expressions.
 * Values are either a scalar Double or a double[][] matrix; no Android dependency.
 */
public final class MatrixExpression {
    private MatrixExpression(){}
    public static Object evaluate(String expression, Map<String,double[][]> registers){
        Parser p=new Parser(expression,registers);
        Object result=p.expression();p.skip();
        if(p.pos!=p.s.length())throw new IllegalArgumentException("Unexpected matrix input at "+p.pos);
        return result;
    }
    private static final class Parser {
        final String s; final Map<String,double[][]> reg;int pos;
        Parser(String s,Map<String,double[][]> reg){this.s=s.replace('×','*').replace('÷','/').replace('−','-');this.reg=reg;}
        void skip(){while(pos<s.length()&&Character.isWhitespace(s.charAt(pos)))pos++;}
        boolean eat(char token){skip();if(pos<s.length()&&s.charAt(pos)==token){pos++;return true;}return false;}
        Object expression(){Object v=term();while(true){if(eat('+'))v=add(v,term());else if(eat('-'))v=sub(v,term());else return v;}}
        Object term(){Object v=power();while(true){if(eat('*'))v=multiply(v,power());else if(eat('/')){
            Object rhs=power();if(!(rhs instanceof Double))throw new IllegalArgumentException("Divide by scalar only");
            v=multiply(v,1.0/(Double)rhs);
        }else return v;}}
        Object power(){Object value=atom();if(eat('^')){
            if(!(value instanceof double[][]))throw new IllegalArgumentException("Matrix expected before power");
            int exponent;boolean grouped=eat('(');skip();boolean neg=eat('-');int begin=pos;
            while(pos<s.length()&&Character.isDigit(s.charAt(pos)))pos++;
            if(pos==begin)throw new IllegalArgumentException("Integer matrix power expected");
            exponent=Integer.parseInt(s.substring(begin,pos))*(neg?-1:1);
            if(grouped&&!eat(')'))throw new IllegalArgumentException("Missing closing bracket");
            if(exponent==-1)return MatrixMath.inverse((double[][])value);
            return MatrixMath.power((double[][])value,exponent);
        }return value;}
        Object atom(){
            skip();if(eat('-'))return multiply(-1.0,atom());
            if(eat('+'))return atom();
            if(eat('(')){Object v=expression();if(!eat(')'))throw new IllegalArgumentException("Missing )");return v;}
            if(pos<s.length()&&(Character.isDigit(s.charAt(pos))||s.charAt(pos)=='.')){
                int a=pos;while(pos<s.length()&&(Character.isDigit(s.charAt(pos))||s.charAt(pos)=='.'))pos++;
                if(pos<s.length()&&(s.charAt(pos)=='e'||s.charAt(pos)=='E')){
                    int e=pos++;if(pos<s.length()&&(s.charAt(pos)=='+'||s.charAt(pos)=='-'))pos++;
                    int start=pos;while(pos<s.length()&&Character.isDigit(s.charAt(pos)))pos++;
                    if(start==pos)pos=e;
                }
                return Double.parseDouble(s.substring(a,pos));
            }
            int a=pos;while(pos<s.length()&&Character.isLetter(s.charAt(pos)))pos++;
            if(a==pos)throw new IllegalArgumentException("Expected matrix or number at "+pos);
            String word=s.substring(a,pos);
            if(eat('(')){
                Object inner=expression();if(!eat(')'))throw new IllegalArgumentException("Missing )");
                switch(word.toLowerCase(Locale.ROOT)){
                    case "abs":return inner instanceof double[][]?
                        MatrixMath.elementAbs((double[][])inner):Math.abs((Double)inner);
                    case "det":return MatrixMath.det(matrix(inner));
                    case "trn":case "transpose":return MatrixMath.transpose(matrix(inner));
                    case "inv":return MatrixMath.inverse(matrix(inner));
                    case "rank":return (double)MatrixMath.rank(matrix(inner));
                    case "trace":return MatrixMath.trace(matrix(inner));
                    case "identity":{
                        if(!(inner instanceof Double))throw new IllegalArgumentException("Identity dimension required");
                        double dim=(Double)inner;if(dim!=Math.rint(dim)||dim<1||dim>4)throw new IllegalArgumentException("Identity dimension 1–4");
                        int n=(int)dim;double[][] result=new double[n][n];for(int j=0;j<n;j++)result[j][j]=1;return result;
                    }
                    default:throw new IllegalArgumentException("Unknown matrix function: "+word);
                }
            }
            for(String name:new String[]{"MatA","MatB","MatC","MatD","MatAns"}){
                if(name.equalsIgnoreCase(word)){
                    double[][] v=reg.get(name);
                    if(v==null)throw new IllegalArgumentException(name+" not defined");
                    return MatrixMath.copy(v);
                }
            }
            throw new IllegalArgumentException("Unknown register "+word);
        }
    }
    private static double[][] matrix(Object v){if(!(v instanceof double[][]))throw new IllegalArgumentException("Matrix expected");return (double[][])v;}
    private static Object add(Object a,Object b){if(a instanceof double[][]&&b instanceof double[][])return MatrixMath.add((double[][])a,(double[][])b);
        if(a instanceof Double&&b instanceof Double)return (Double)a+(Double)b;
        throw new IllegalArgumentException("Matrix addition needs matching operands");}
    private static Object sub(Object a,Object b){if(a instanceof double[][]&&b instanceof double[][])return MatrixMath.subtract((double[][])a,(double[][])b);
        if(a instanceof Double&&b instanceof Double)return (Double)a-(Double)b;
        throw new IllegalArgumentException("Matrix subtraction needs matching operands");}
    private static Object multiply(Object a,Object b){
        if(a instanceof double[][]&&b instanceof double[][])return MatrixMath.multiply((double[][])a,(double[][])b);
        if(a instanceof double[][]&&b instanceof Double)return MatrixMath.scale((double[][])a,(Double)b);
        if(a instanceof Double&&b instanceof double[][])return MatrixMath.scale((double[][])b,(Double)a);
        if(a instanceof Double&&b instanceof Double)return (Double)a*(Double)b;
        throw new IllegalArgumentException("Invalid matrix multiplication");
    }
}
