package com.novacalc.app.math;

/** Error-caret lookup only; does not rewrite or evaluate the expression. */
public final class ExpressionErrorNavigator {
    private ExpressionErrorNavigator() {}
    /** Returns a zero-based character offset, never outside the original input. */
    public static int caret(String expression,String message,int fallback) {
        if(expression==null||expression.isEmpty())return 0;
        int size=expression.length();
        int bounded=Math.max(0,Math.min(size,fallback));
        java.util.regex.Matcher location=java.util.regex.Pattern
            .compile("(?i)(?:at )?position\\s+(\\d+)").matcher(message==null?"":message);
        if(location.find()){
            try{return Math.max(0,Math.min(size,Integer.parseInt(location.group(1))-1));}
            catch(NumberFormatException ignored){}
        }
        // Prefer the actual zero divisor over a generic parser location.
        if(message!=null&&message.toLowerCase(java.util.Locale.ROOT).contains("zero")){
            java.util.regex.Matcher zero=java.util.regex.Pattern
                .compile("[÷/]\\s*(?:0(?:\\.0*)?)(?![0-9.])").matcher(expression);
            if(zero.find())return zero.start()+1;
        }
        int[] stack=new int[size];int depth=0;
        for(int i=0;i<size;i++){
            char c=expression.charAt(i);
            if(c=='(')stack[depth++]=i;
            else if(c==')'){
                if(depth==0)return i;
                depth--;
            }
        }
        // A trailing operator is an actionable edit location, including an
        // unfinished E exponent whose sign belongs to its mantissa.
        int last=size-1;
        while(last>=0&&Character.isWhitespace(expression.charAt(last)))last--;
        if(last>=0){
            char c=expression.charAt(last);
            if("+−-×÷*/^,:Eｅ".indexOf(c)>=0)return last;
            if((c=='+'||c=='-')&&last>0&&(expression.charAt(last-1)=='E'||expression.charAt(last-1)=='e'))return last;
        }
        if(depth>0)return stack[depth-1];
        return bounded;
    }
}
