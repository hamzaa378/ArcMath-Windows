package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.*;
import java.util.regex.*;

/** ES register discovery and statement framing. Numeric work remains with the shared AST. */
final class PhysicalScalarExpression {
    private static final Pattern TOKENS=Pattern.compile("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[Ee][+-]?[0-9]+)?|[A-Za-z_][A-Za-z_0-9]*");
    private static final String REG="abcdefxym";
    private static final Set<String> FUNCTIONS=Set.of("sin","cos","tan","asin","acos","atan","sinh","cosh","tanh","asinh","acosh","atanh","sqrt","cbrt","ln","log","logb","abs","exp","floor","ceil","round","trunc","frac","sign","ncr","npr","ans","pi","root","pow","integral","derivative","sigma","pol","rec","rand","rnd","ranint","intg","diff","logab","logtwo","nroot","mixed","fact","arg","conj","re","im","angledeg","anglegrad","anglerad");
    private PhysicalScalarExpression(){}
    static boolean register(String s){return s.length()==1&&REG.contains(s.toLowerCase(Locale.ROOT));}
    static String normalize(String source){
        if(source.length()>4000)throw new IllegalArgumentException("Expression too long");
        Matcher m=TOKENS.matcher(source);StringBuffer out=new StringBuffer();
        while(m.find()){
            String word=m.group(),lower=word.toLowerCase(Locale.ROOT),replacement=word;
            if(Character.isLetter(word.charAt(0))&&!FUNCTIONS.contains(lower)){
                int prefix=0;
                while(prefix<lower.length()&& (REG+"i").indexOf(lower.charAt(prefix))>=0)prefix++;
                if(prefix>0&&(prefix==lower.length()||FUNCTIONS.contains(lower.substring(prefix)))){
                    StringJoiner parts=new StringJoiner("*");
                    for(int j=0;j<prefix;j++)parts.add(lower.substring(j,j+1));
                    if(prefix<lower.length())parts.add(lower.substring(prefix));
                    replacement=parts.toString();
                    if(prefix==lower.length()&&m.end()<source.length()&&source.charAt(m.end())=='(')replacement+="*";
                }
            }
            m.appendReplacement(out,Matcher.quoteReplacement(replacement));
        }
        m.appendTail(out);return EquationSolver.normalizeImplicitVariables(out.toString());
    }
    static List<String> split(String source,char delimiter){
        List<String> out=new ArrayList<>();int start=0,depth=0;
        for(int i=0;i<source.length();i++){
            char c=source.charAt(i);if(c=='(')depth++;else if(c==')'){if(--depth<0)throw new IllegalArgumentException("Syntax ERROR");}
            else if(c==delimiter&&depth==0){out.add(source.substring(start,i).trim());start=i+1;}
        }
        out.add(source.substring(start).trim());return out;
    }
    static List<String> variables(String source){
        Set<String> result=new LinkedHashSet<>();Matcher m=TOKENS.matcher(normalize(source));
        while(m.find()){String n=m.group().toLowerCase(Locale.ROOT);if(register(n))result.add(n);}
        return new ArrayList<>(result);
    }
    static String assignment(String statement){
        List<String> parts=split(statement,'=');
        if(parts.size()==1)return null;
        if(parts.size()!=2||!register(parts.get(0))||parts.get(1).isBlank())throw new IllegalArgumentException("Syntax ERROR");
        return parts.get(0).toLowerCase(Locale.ROOT);
    }
    static String rhs(String statement){return assignment(statement)==null?statement:split(statement,'=').get(1);}
}
