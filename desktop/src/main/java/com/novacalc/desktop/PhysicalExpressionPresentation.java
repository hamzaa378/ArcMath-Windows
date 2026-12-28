package com.novacalc.desktop;
import java.util.Locale;
import java.util.regex.Pattern;
/** Physical LCD variable case differs from the lower-case engine names.
 * Preserve string length and atomic constant tokens so caret coordinates and
 * the distinction between c (speed of light) and C (variable) survive. */
final class PhysicalExpressionPresentation {
    private static final Pattern IDENTIFIER=Pattern.compile("[A-Za-z]+");
    private PhysicalExpressionPresentation(){}
    static String source(String input,boolean cw){
        var ids=IDENTIFIER.matcher(input);StringBuffer out=new StringBuffer();
        while(ids.find()){
            String word=ids.group(),lower=word.toLowerCase(Locale.ROOT);
            boolean call=ids.end()<input.length()&&input.charAt(ids.end())=='(';
            if(lower.matches(cw?"[abcdefxyz]+":"[abcdefxym]+")&&!(call&&lower.equals("f"))){
                StringBuilder shown=new StringBuilder();
                for(char c:lower.toCharArray())shown.append(cw&&"xyz".indexOf(c)>=0?c:Character.toUpperCase(c));
                word=shown.toString();
            }
            ids.appendReplacement(out,java.util.regex.Matcher.quoteReplacement(word));
        }
        ids.appendTail(out);return out.toString();
    }
}
