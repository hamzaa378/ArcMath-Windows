package com.novacalc.app.math;

import java.util.HashMap;
import java.util.Locale;

/** Advanced-only symbolic differentiation for elementary real functions.
 * Uses expression trees and exact differentiation rules; this is explicitly
 * not a complete CAS or a general symbolic integration system. */
public final class AdvancedSymbolicDerivative {
    private AdvancedSymbolicDerivative(){}
    private static final class N {
        final String op;final N a,b;final String value;
        N(String op,N a,N b,String v){this.op=op;this.a=a;this.b=b;value=v;}
        boolean is(String v){return op.equals("NUM")&&value.equals(v);}
        boolean number(){return op.equals("NUM");}
        double numberValue(){return Double.parseDouble(value);}
        String text(){
            switch(op){
                case "NUM":case "VAR":return value;
                case "NEG":return "(-"+a.text()+")";
                case "FN":return value+"("+a.text()+")";
                default:return "("+a.text()+op+b.text()+")";
            }
        }
        N diff(){
            switch(op){
                case "NUM":return num(0);
                case "VAR":return num(value.equals("x")?1:0);
                case "NEG":return neg(a.diff());
                case "+":return add(a.diff(),b.diff());
                case "-":return sub(a.diff(),b.diff());
                case "*":return add(mul(a.diff(),b),mul(a,b.diff()));
                case "/":return div(sub(mul(a.diff(),b),mul(a,b.diff())),pow(b,num(2)));
                case "^":
                    if(b.number())return mul(mul(b,pow(a,num(b.numberValue()-1))),a.diff());
                    // d(u^v) = u^v (v' ln u + v u'/u), real u>0.
                    return mul(this,add(mul(b.diff(),fn("ln",a)),div(mul(b,a.diff()),a)));
                case "FN":{
                    N d=a.diff();switch(value){
                        case "sin":return mul(fn("cos",a),d);
                        case "cos":return mul(neg(fn("sin",a)),d);
                        case "tan":return div(d,pow(fn("cos",a),num(2)));
                        case "exp":return mul(fn("exp",a),d);
                        case "ln":return div(d,a);
                        case "log":return div(d,mul(a,fn("ln",num(10))));
                        case "sqrt":return div(d,mul(num(2),fn("sqrt",a)));
                        case "asin":return div(d,fn("sqrt",sub(num(1),pow(a,num(2)))));
                        case "acos":return neg(div(d,fn("sqrt",sub(num(1),pow(a,num(2))))));
                        case "atan":return div(d,add(num(1),pow(a,num(2))));
                        default:throw new IllegalArgumentException("Unsupported derivative function: "+value);
                    }
                }
                default:throw new IllegalArgumentException("Unsupported symbolic operator: "+op);
            }
        }
    }
    private static N num(double value){
        if(!Double.isFinite(value)||Math.abs(value)>1e120)throw new IllegalArgumentException("Coefficient overflow");
        String text=value==0?"0":value==Math.rint(value)&&Math.abs(value)<1e15?
            Long.toString((long)value):Double.toString(value);
        return new N("NUM",null,null,text);
    }
    private static N var(String s){return new N("VAR",null,null,s);}
    private static N fn(String fn,N a){
        if(a.number()&&fn.equals("sqrt")&&a.numberValue()>=0)
            return num(Math.sqrt(a.numberValue()));
        if(a.number()&&fn.equals("ln")&&a.is("1"))return num(0);
        return new N("FN",a,null,fn);
    }
    private static N neg(N a){if(a.is("0"))return a;if(a.number())return num(-a.numberValue());
        if(a.op.equals("NEG"))return a.a;return new N("NEG",a,null,null);}
    private static N add(N a,N b){
        if(a.is("0"))return b;if(b.is("0"))return a;
        if(a.number()&&b.number())return num(a.numberValue()+b.numberValue());
        return new N("+",a,b,null);
    }
    private static N sub(N a,N b){if(b.is("0"))return a;
        if(a.is("0"))return neg(b);
        if(a.number()&&b.number())return num(a.numberValue()-b.numberValue());
        return new N("-",a,b,null);}
    private static N mul(N a,N b){
        if(a.is("0")||b.is("0"))return num(0);
        if(a.is("1"))return b;if(b.is("1"))return a;
        if(a.number()&&b.number())return num(a.numberValue()*b.numberValue());
        return new N("*",a,b,null);
    }
    private static N div(N a,N b){
        if(b.is("0"))throw new IllegalArgumentException("Division by zero");
        if(a.is("0"))return a;if(b.is("1"))return a;
        if(a.number()&&b.number())return num(a.numberValue()/b.numberValue());
        return new N("/",a,b,null);
    }
    private static N pow(N a,N b){
        if(b.is("0"))return num(1);if(b.is("1"))return a;
        if(a.is("1"))return a;
        if(a.number()&&b.number()){
            double answer=Math.pow(a.numberValue(),b.numberValue());
            if(Double.isFinite(answer)&&Math.abs(answer)<1e120)return num(answer);
        }
        return new N("^",a,b,null);
    }
    private static final class Parser {
        final String s;int i,tokens;
        Parser(String text){s=text;}
        void ws(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}
        boolean eat(char ch){ws();if(i<s.length()&&s.charAt(i)==ch){i++;return true;}return false;}
        N sum(){N r=product();while(true){if(eat('+'))r=add(r,product());else if(eat('-'))r=sub(r,product());else return r;}}
        N product(){N r=unary();while(true){if(eat('*'))r=mul(r,unary());else if(eat('/'))r=div(r,unary());else return r;}}
        N unary(){if(++tokens>250)throw new IllegalArgumentException("Expression exceeds symbolic complexity limit");
            if(eat('+'))return unary();if(eat('-'))return neg(unary());return power();}
        N power(){N r=atom();if(eat('^'))r=pow(r,unary());return r;}
        N atom(){ws();if(eat('(')){N r=sum();if(!eat(')'))throw new IllegalArgumentException("Missing ')'");return r;}
            if(i>=s.length())throw new IllegalArgumentException("Incomplete expression");
            if(Character.isDigit(s.charAt(i))||s.charAt(i)=='.'){
                int start=i;while(i<s.length()&&(Character.isDigit(s.charAt(i))||s.charAt(i)=='.'))i++;
                return num(Double.parseDouble(s.substring(start,i)));
            }
            if(Character.isLetter(s.charAt(i))){
                int start=i;while(i<s.length()&&Character.isLetter(s.charAt(i)))i++;
                String name=s.substring(start,i).toLowerCase(Locale.ROOT);
                if(eat('(')){
                    N argument=sum();if(!eat(')'))throw new IllegalArgumentException("Missing function ')'");
                    if(!java.util.Arrays.asList("sin","cos","tan","exp","ln","log","sqrt","asin","acos","atan").contains(name))
                        throw new IllegalArgumentException("Unsupported symbolic function: "+name);
                    return fn(name,argument);
                }
                if(name.equals("x")||name.equals("pi")||name.equals("e"))return var(name);
                throw new IllegalArgumentException("Unknown symbol: "+name);
            }
            throw new IllegalArgumentException("Unexpected token at position "+(i+1));
        }
    }
    public static String derivative(String expression){
        if(expression==null||expression.length()>2000)throw new IllegalArgumentException("Expression too long");
        Parser parser=new Parser(expression);N root=parser.sum();parser.ws();
        if(parser.i!=expression.length())throw new IllegalArgumentException("Unexpected text at position "+(parser.i+1));
        String result=root.diff().text();if(result.length()>12000)throw new IllegalArgumentException("Derivative too complex");
        return result;
    }
    /** All trig derivatives are RADIAN derivatives. */
    public static double at(String expression,double x){
        if(!Double.isFinite(x))throw new IllegalArgumentException("Finite x required");
        String d=derivative(expression);
        HashMap<String,Complex> vars=new HashMap<>();vars.put("x",Complex.real(x));
        Complex value=Expression.eval(d,Expression.Angle.RAD,vars);
        if(!value.finite()||Math.abs(value.im)>1e-10)throw new IllegalArgumentException("Derivative not finite and real at x="+x);
        return value.re;
    }
}
