package com.novacalc.app.math;

/** Restricts Base-N to the documented Casio four bases and available bit widths.
 * A separate parser avoids changing the legacy extended BaseNMath evaluator.
 */
public final class BaseNPhysical {
    private BaseNPhysical(){}
    public static int bits(BaseNMath.Base base,boolean cw){return !cw&&base==BaseNMath.Base.BIN?16:32;}
    public static String pad(int result,BaseNMath.Base base,boolean cw){
        if(base==BaseNMath.Base.DEC)return Integer.toString(result);
        int bits=bits(base,cw),width=base==BaseNMath.Base.BIN?bits:
                base==BaseNMath.Base.HEX?8:11;
        long word=bits==16?result&0xffffL:result&0xffffffffL;
        String s=Long.toString(word,base.radix).toUpperCase(java.util.Locale.ROOT);
        if(s.length()>width)throw new IllegalArgumentException("Number exceeds display width");
        StringBuilder out=new StringBuilder();for(int i=s.length();i<width;i++)out.append('0');
        return out.append(s).toString();
    }
    public static int word(String digits,BaseNMath.Base base,boolean cw){
        if(digits==null||digits.isEmpty())throw new IllegalArgumentException("Value required");
        if(base==BaseNMath.Base.DEC){
            long x=Long.parseLong(digits);if(x<Integer.MIN_VALUE||x>Integer.MAX_VALUE)throw new ArithmeticException("Math ERROR: 32-bit range");
            return (int)x;
        }
        long x=Long.parseLong(digits,base.radix);
        int width=bits(base,cw);long max=width==16?0xffffL:0xffffffffL;
        if(x<0||x>max)throw new ArithmeticException("Math ERROR: "+width+"-bit range");
        if(width==16)return (short)(int)x;
        return (int)x;
    }
    public static int checked(long n,BaseNMath.Base base,boolean cw){
        long min=bits(base,cw)==16?Short.MIN_VALUE:Integer.MIN_VALUE;
        long max=bits(base,cw)==16?Short.MAX_VALUE:Integer.MAX_VALUE;
        if(n<min||n>max)throw new ArithmeticException("Math ERROR: calculation exceeds "+bits(base,cw)+"-bit signed range");
        return (int)n;
    }
    public static int signExtend(long n,BaseNMath.Base base,boolean cw){
        return bits(base,cw)==16?(short)(int)n:(int)n;
    }
    public static int evaluate(String expr,BaseNMath.Base base,boolean cw){return evaluate(expr,base,cw,null);}
    public static int evaluate(String expr,BaseNMath.Base base,boolean cw,Integer rememberedAnswer){
        return evaluate(expr,base,cw,rememberedAnswer,java.util.Map.of());
    }
    public static Integer integer(Complex value){
        if(value==null||value.im!=0||!Double.isFinite(value.re))return null;
        try{return (value.decimalValue()!=null?value.decimalValue():java.math.BigDecimal.valueOf(value.re)).intValueExact();}
        catch(ArithmeticException ex){return null;}
    }
    public static int evaluate(String expr,BaseNMath.Base base,boolean cw,Integer rememberedAnswer,java.util.Map<String,Complex> variables){
        if(expr==null||expr.length()>500)throw new IllegalArgumentException("Invalid Base-N expression");
        Parser p=new Parser(expr,base,cw,rememberedAnswer,variables);int value=p.or();p.ws();
        if(p.at!=p.s.length())throw new IllegalArgumentException("Syntax ERROR at "+(p.at+1));
        return checked(value,base,cw);
    }
    private static final class Parser {
        final String s;final BaseNMath.Base base;final boolean cw;final Integer rememberedAnswer;final java.util.Map<String,Complex> variables;int at=0;
        Parser(String input,BaseNMath.Base b,boolean cw,Integer rememberedAnswer,java.util.Map<String,Complex> variables){this.variables=variables;s=input.toUpperCase(java.util.Locale.ROOT);base=b;this.cw=cw;this.rememberedAnswer=rememberedAnswer;}
        void ws(){while(at<s.length()&&Character.isWhitespace(s.charAt(at)))at++;}
        boolean take(String word){ws();if(!s.startsWith(word,at))return false;
            int end=at+word.length();
            if(Character.isLetter(word.charAt(0))&&end<s.length()&&Character.isLetterOrDigit(s.charAt(end)))return false;
            at=end;return true;
        }
        // Original CW and ES priority tables: AND outranks the shared,
        // left-to-right OR/XOR/XNOR group (not Java's XOR-before-OR rule).
        int or(){int v=and();while(true){if(take("XNOR"))v=BaseNPhysical.signExtend(~(v^and()),base,cw);
                else if(take("XOR"))v=BaseNPhysical.signExtend(v^and(),base,cw);
                else if(take("OR"))v=BaseNPhysical.signExtend(v|and(),base,cw);else return v;}}
        int and(){int v=sum();while(take("AND"))v=BaseNPhysical.signExtend(v&sum(),base,cw);return v;}
        int sum(){int v=product();while(true){if(take("+"))v=checked((long)v+product(),base,cw);
            else if(take("-"))v=checked((long)v-product(),base,cw);else return v;}}
        int product(){int v=unary();while(true){if(take("*"))v=checked((long)v*unary(),base,cw);
            else if(take("/")){int n=unary();if(n==0)throw new ArithmeticException("Math ERROR: division by zero");
                v=checked((long)v/n,base,cw);}else return v;}}
        int unary(){if(take("NOT")){if(!take("("))throw new IllegalArgumentException("Not( required");int v=or();
                if(!take(")"))throw new IllegalArgumentException("Missing )");return signExtend(~v,base,cw);}
            if(take("NEG")){if(!take("("))throw new IllegalArgumentException("Neg( required");int v=or();
                if(!take(")"))throw new IllegalArgumentException("Missing )");return signExtend(-((long)v),base,cw);}
            if(take("-")){
                // -2147483648 is valid decimal input even though its unsigned
                // magnitude cannot fit in an int. Keep other unary expressions checked.
                if(base==BaseNMath.Base.DEC){
                    int start=at;
                    while(at<s.length()&&s.charAt(at)>='0'&&s.charAt(at)<='9')at++;
                    if(at>start){
                        long magnitude=Long.parseLong(s.substring(start,at));
                        if(magnitude>2147483648L)
                            throw new ArithmeticException("Math ERROR: 32-bit range");
                        return (int)-magnitude;
                    }
                }
                return checked(-(long)unary(),base,cw);
            }
            if(take("+"))return unary();return atom();}
        int atom(){
            if(take("@")){
                if(at>=s.length()||"ABCDEFXYZM".indexOf(s.charAt(at))<0)throw new IllegalArgumentException("Invalid variable");
                String name=String.valueOf(s.charAt(at++));
                Complex variable=variables.getOrDefault(name.toLowerCase(java.util.Locale.ROOT),variables.getOrDefault(name,Complex.ZERO));
                Integer n=integer(variable);
                if(n==null)throw new ArithmeticException("Math ERROR: memory is not a signed integer");
                return checked(n,base,cw);
            }
            if(take("ANS")){if(rememberedAnswer==null)throw new ArithmeticException("Math ERROR: Ans is not an integer");return checked(rememberedAnswer,base,cw);}
            if(take("(")){int v=or();if(!take(")"))throw new IllegalArgumentException("Missing )");return v;}
            ws();BaseNMath.Base b=base;
            if(at+1<s.length()&&s.charAt(at+1)==':'){
                b=switch(s.charAt(at)){case 'D'->BaseNMath.Base.DEC;case 'H'->BaseNMath.Base.HEX;case 'B'->BaseNMath.Base.BIN;case 'O'->BaseNMath.Base.OCT;default->throw new IllegalArgumentException("Invalid base prefix");};
                at+=2;int first=at;while(at<s.length()&&Character.digit(s.charAt(at),b.radix)>=0)at++;
                return word(s.substring(first,at),b,cw);
            }
            if(at+1<s.length()&&s.charAt(at+1)=='('){
                switch(s.charAt(at)){case 'D':b=BaseNMath.Base.DEC;break;
                    case 'H':b=BaseNMath.Base.HEX;break;case 'B':b=BaseNMath.Base.BIN;break;
                    case 'O':b=BaseNMath.Base.OCT;break;default:break;}
                if(b!=base||(s.charAt(at)=='D'&&base==BaseNMath.Base.DEC)||
                        (s.charAt(at)=='H'&&base==BaseNMath.Base.HEX)||
                        (s.charAt(at)=='B'&&base==BaseNMath.Base.BIN)||
                        (s.charAt(at)=='O'&&base==BaseNMath.Base.OCT)){
                    at+=2;int first=at;
                    while(at<s.length()&&Character.digit(s.charAt(at),b.radix)>=0)at++;
                    if(first==at||!take(")"))throw new IllegalArgumentException("Base prefix requires digits and )");
                    return word(s.substring(first,at-1),b,cw);
                }
            }
            int start=at;while(at<s.length()&&Character.digit(s.charAt(at),base.radix)>=0)at++;
            if(start==at)throw new IllegalArgumentException("Invalid digit or missing number at "+(at+1));
            return word(s.substring(start,at),base,cw);
        }
    }
}
