package com.novacalc.app.math;

import java.util.Locale;

/** Signed 32-bit base arithmetic. Inputs are interpreted as 32-bit bit patterns in BIN/OCT/HEX. */
public final class BaseNMath {
    private BaseNMath(){}
    public enum Base { DEC(10), BIN(2), OCT(8), HEX(16);
        public final int radix; Base(int n){radix=n;}
    }
    public static int parseWord(String digits,Base base){
        if(base==null || digits==null || digits.trim().isEmpty())throw new IllegalArgumentException("Missing integer");
        String s=digits.trim();
        if(base==Base.DEC)return Integer.parseInt(s);
        long value=Long.parseLong(s,base.radix);
        if(value<0 || value>0xffffffffL)throw new IllegalArgumentException("Exceeds 32 bits");
        return (int)value;
    }
    public static String display(int v,Base base){
        switch(base){case BIN:return Integer.toBinaryString(v).toUpperCase(Locale.US);
            case OCT:return Integer.toOctalString(v).toUpperCase(Locale.US);
            case HEX:return Integer.toHexString(v).toUpperCase(Locale.US);
            default:return Integer.toString(v);}
    }
    public static int eval(String expression,Base base){
        if(base==null || expression==null || expression.length()>500)throw new IllegalArgumentException("Invalid base expression");
        Parser p=new Parser(expression.toUpperCase(Locale.US),base);
        int v=p.or();p.spaces();if(p.i<p.s.length())throw new IllegalArgumentException("Unexpected input at "+(p.i+1));return v;
    }
    private static final class Parser{
        final String s; final Base base;int i;
        Parser(String s,Base base){this.s=s;this.base=base;}
        void spaces(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}
        boolean eat(String token){spaces();if(!s.startsWith(token,i))return false;
            // Words must not eat a prefix of an identifier.
            if(Character.isLetter(token.charAt(0))&&i+token.length()<s.length()&&Character.isLetterOrDigit(s.charAt(i+token.length())))return false;
            i+=token.length();return true;}
        int or(){int v=xor();while(eat("OR")||eat("|"))v|=xor();return v;}
        int xor(){int v=and();while(eat("XOR")||eat("^"))v^=and();return v;}
        int and(){int v=shift();while(eat("AND")||eat("&"))v&=shift();return v;}
        int shift(){int v=sum();while(true){if(eat("<<"))v<<=sum();else if(eat(">>"))v>>=sum();else return v;}}
        int sum(){int v=term();while(true){if(eat("+"))v+=term();else if(eat("-"))v-=term();else return v;}}
        int term(){int v=unary();while(true){if(eat("*"))v*=unary();else if(eat("/")){int d=unary();if(d==0)throw new ArithmeticException("Division by zero");v/=d;}
            else if(eat("%")){int d=unary();if(d==0)throw new ArithmeticException("Division by zero");v%=d;}else return v;}}
        int unary(){if(eat("~"))return ~unary();if(eat("-"))return -unary();if(eat("+"))return unary();if(eat("NOT"))return ~unary();return atom();}
        int atom(){if(eat("(")){int v=or();if(!eat(")"))throw new IllegalArgumentException("Missing )");return v;}
            spaces();int first=i;while(i<s.length()&&Character.digit(s.charAt(i),base.radix)>=0)i++;
            if(first==i)throw new IllegalArgumentException("Expected base-"+base.radix+" integer at "+(i+1));
            return parseWord(s.substring(first,i),base);
        }
    }
}
