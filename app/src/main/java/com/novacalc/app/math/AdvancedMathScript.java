package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Non-Turing-complete offline mathematical scripting for Advanced mode.
 * Supported commands: let, print, assert, plot, table, bounded for/end and if/else/end.
 * No filesystem, network, Java reflection or arbitrary code execution.
 * Entire program returns an isolated result; caller chooses what to commit. */
public final class AdvancedMathScript {
    private AdvancedMathScript(){}
    private static final int MAX_LINES=200,MAX_OPERATIONS=8000,MAX_OUTPUT=24000,MAX_LOOP=500;
    public static final class Result {
        public final String text,tableCsv;
        public final List<String> plots;
        public final Map<String,Double> variables;
        Result(String output,String csv,List<String> plots,Map<String,Double> vars){
            text=output;tableCsv=csv;this.plots=Collections.unmodifiableList(new ArrayList<>(plots));
            variables=Collections.unmodifiableMap(new HashMap<>(vars));
        }
    }
    private static final class Definition {
        final String[] parameters;
        final String expression;
        Definition(String[] parameters,String expression){this.parameters=parameters.clone();this.expression=expression;}
    }
    private static final java.util.regex.Pattern CALL=java.util.regex.Pattern.compile(
        "(?i)(?<![A-Za-z0-9_])([A-Za-z][A-Za-z0-9_]*)\\(([^()]*)\\)");
    private static final class Frame{
        final String[] lines;final Map<String,Complex> vars=new HashMap<>();
        final List<String> plots=new ArrayList<>();final StringBuilder output=new StringBuilder(),csv=new StringBuilder();
        final Map<String,Definition> definitions=new HashMap<>();
        String expandNamedFunctions(String expression){
            String expanded=expression;
            java.util.regex.Pattern callStart=java.util.regex.Pattern.compile(
                "(?i)(?<![A-Za-z0-9_])([A-Za-z][A-Za-z0-9_]*)\\(");
            for(int depth=0;depth<8;depth++){
                java.util.regex.Matcher matcher=callStart.matcher(expanded);
                StringBuilder out=new StringBuilder();int cursor=0,emitted=0;boolean replaced=false;
                while(matcher.find(cursor)){
                    Definition def=definitions.get(matcher.group(1).toLowerCase(Locale.ROOT));
                    int opening=matcher.end()-1,level=1,closing=opening+1;
                    for(;closing<expanded.length()&&level>0;closing++){
                        if(expanded.charAt(closing)=='(')level++;
                        else if(expanded.charAt(closing)==')')level--;
                    }
                    if(level!=0)throw new IllegalArgumentException("Unclosed user function call");
                    if(def==null){cursor=matcher.end();continue;}
                    String argument=expanded.substring(opening+1,closing-1);
                    String[] arguments=splitArguments(argument);
                    if(arguments.length!=def.parameters.length)
                        throw new IllegalArgumentException("Function "+matcher.group(1)+" needs "+
                            def.parameters.length+" arguments");
                    // Single-pass replacement prevents substitutions within
                    // already substituted argument expressions.
                    java.util.Map<String,String> replacements=new HashMap<>();
                    for(int a=0;a<arguments.length;a++)replacements.put(def.parameters[a],"("+arguments[a]+")");
                    java.util.regex.Matcher params=java.util.regex.Pattern.compile(
                        "(?i)(?<![A-Za-z0-9_])([A-Za-z][A-Za-z0-9_]*)(?![A-Za-z0-9_])")
                        .matcher(def.expression);
                    StringBuffer rewritten=new StringBuffer();
                    while(params.find()){
                        String replacement=replacements.get(params.group(1).toLowerCase(Locale.ROOT));
                        params.appendReplacement(rewritten,java.util.regex.Matcher.quoteReplacement(
                            replacement==null?params.group():replacement));
                    }
                    params.appendTail(rewritten);String body=rewritten.toString();
                    out.append(expanded,emitted,matcher.start()).append('(').append(body).append(')');
                    cursor=closing;emitted=closing;replaced=true;
                }
                if(!replaced)return expanded;
                out.append(expanded,emitted,expanded.length());expanded=out.toString();
                if(expanded.length()>3000)throw new IllegalArgumentException("Function expansion too large");
            }
            java.util.regex.Matcher remaining=callStart.matcher(expanded);
            while(remaining.find())if(definitions.containsKey(remaining.group(1).toLowerCase(Locale.ROOT)))
                throw new IllegalArgumentException("Recursive or deeply nested function");
            return expanded;
        }
        private String[] splitArguments(String source){
            java.util.List<String> values=new ArrayList<>();int nesting=0,start=0;
            for(int i=0;i<source.length();i++){
                char ch=source.charAt(i);
                if(ch=='(')nesting++;
                else if(ch==')')nesting--;
                else if(ch==','&&nesting==0){values.add(source.substring(start,i).trim());start=i+1;}
                if(nesting<0)throw new IllegalArgumentException("Invalid function arguments");
            }
            if(nesting!=0)throw new IllegalArgumentException("Unbalanced function arguments");
            values.add(source.substring(start).trim());
            if(values.size()>4||values.isEmpty())throw new IllegalArgumentException("Use 1–4 function arguments");
            for(String value:values)if(value.isEmpty())throw new IllegalArgumentException("Empty function argument");
            return values.toArray(new String[0]);
        }
        final Expression.Angle angle;int count;
        Frame(String[] lines,Expression.Angle a,Map<String,Complex> memory){this.lines=lines;angle=a;
            if(memory!=null)for(Map.Entry<String,Complex> e:memory.entrySet())if(e.getValue()!=null&&e.getValue().finite())
                vars.put(e.getKey(),e.getValue());}
        double eval(String expr){
            if(++count>MAX_OPERATIONS)throw new IllegalArgumentException("Script operation budget exceeded");
            if(expr.length()>500)throw new IllegalArgumentException("Expression too long");
            Complex z=Expression.eval(expandNamedFunctions(expr),angle,vars);
            if(z==null||!z.finite()||Math.abs(z.im)>1e-10*Math.max(1,Math.abs(z.re)))
                throw new IllegalArgumentException("A finite real result is required: "+expr);
            return z.re;
        }
        void append(String value){if(output.length()+value.length()>MAX_OUTPUT)throw new IllegalArgumentException("Script output limit exceeded");output.append(value).append('\n');}
    }
    private static final class Loop{
        final String variable,startExpr,endExpr,stepExpr;
        Loop(String variable,String a,String b,String c){this.variable=variable;startExpr=a;endExpr=b;stepExpr=c;}
    }
    private static Loop loop(String line){
        // for i from 1 to 5 step 1; spaces inside bound expressions are allowed.
        java.util.regex.Matcher m=java.util.regex.Pattern.compile(
            "(?i)^for\\s+([a-z][a-z0-9_]*)\\s+from\\s+(.+?)\\s+to\\s+(.+?)\\s+step\\s+(.+)$").matcher(line);
        if(!m.matches())throw new IllegalArgumentException("Use: for i from 1 to 10 step 1");
        return new Loop(m.group(1),m.group(2),m.group(3),m.group(4));
    }
    private static void symbol(String name){
        if(!name.matches("[a-zA-Z][a-zA-Z0-9_]{0,15}")||name.equalsIgnoreCase("pi")||name.equalsIgnoreCase("e"))
            throw new IllegalArgumentException("Invalid or reserved variable: "+name);
    }
    public static Result run(String source,Expression.Angle angle,Map<String,Complex> seed){
        if(source==null||source.length()>16000)throw new IllegalArgumentException("Script is empty or too long");
        String[] lines=source.replace("\r","").split("\n",-1);
        if(lines.length>MAX_LINES)throw new IllegalArgumentException("Maximum 200 script lines");
        Frame f=new Frame(lines,angle==null?Expression.Angle.RAD:angle,seed);
        exec(f,0,lines.length,0);
        Map<String,Double> variables=new HashMap<>();for(Map.Entry<String,Complex> e:f.vars.entrySet())
            if(e.getValue().finite()&&e.getValue().im==0)variables.put(e.getKey(),e.getValue().re);
        return new Result(f.output.toString(),f.csv.toString(),f.plots,variables);
    }
    private static boolean truth(Frame f,String condition){
        java.util.regex.Matcher compare=java.util.regex.Pattern.compile(
            "^(.+?)\\s*(<=|>=|==|!=|<|>)\\s*(.+)$").matcher(condition);
        if(compare.matches()){
            double left=f.eval(compare.group(1)),right=f.eval(compare.group(3));
            switch(compare.group(2)){
                case "<":return left<right;case "<=":return left<=right;
                case ">":return left>right;case ">=":return left>=right;
                case "==":return left==right;case "!=":return left!=right;
            }
        }
        return f.eval(condition)!=0;
    }
    private static void exec(Frame f,int start,int end,int depth){
        if(depth>4)throw new IllegalArgumentException("Maximum four nested loops");
        for(int index=start;index<end;index++){
            String line=f.lines[index].trim();
            if(line.isEmpty()||line.startsWith("#"))continue;
            if(line.equalsIgnoreCase("end")||line.equalsIgnoreCase("else"))
                throw new IllegalArgumentException("Unexpected "+line+" at line "+(index+1));
            if(line.toLowerCase(Locale.ROOT).startsWith("if ")){
                int close=index+1,nesting=1,otherwise=-1;
                for(;close<end;close++){
                    String current=f.lines[close].trim().toLowerCase(Locale.ROOT);
                    if(current.startsWith("for ")||current.startsWith("if "))nesting++;
                    else if(current.equals("end")&&--nesting==0)break;
                    else if(current.equals("else")&&nesting==1){
                        if(otherwise!=-1)throw new IllegalArgumentException("Duplicate else on line "+(close+1));
                        otherwise=close;
                    }
                }
                if(close>=end)throw new IllegalArgumentException("Unclosed if at line "+(index+1));
                if(truth(f,line.substring(3).trim()))exec(f,index+1,otherwise<0?close:otherwise,depth+1);
                else if(otherwise>=0)exec(f,otherwise+1,close,depth+1);
                index=close;continue;
            }
            if(line.toLowerCase(Locale.ROOT).startsWith("for ")){
                Loop loop=loop(line);symbol(loop.variable);
                int close=index+1,nesting=1;
                for(;close<end;close++){
                    String candidate=f.lines[close].trim().toLowerCase(Locale.ROOT);
                    if(candidate.startsWith("for ")||candidate.startsWith("if "))nesting++;
                    else if(candidate.equals("end")&&--nesting==0)break;
                }
                if(close>=end)throw new IllegalArgumentException("Missing 'end' for loop on line "+(index+1));
                double initial=f.eval(loop.startExpr),last=f.eval(loop.endExpr),step=f.eval(loop.stepExpr);
                if(step==0||!Double.isFinite((last-initial)/step))throw new IllegalArgumentException("Finite nonzero step required");
                double quotient=(last-initial)/step;
                int cycles=quotient<0?0:(int)Math.min(MAX_LOOP+1,Math.floor(quotient+1e-10)+1);
                if(cycles>MAX_LOOP)throw new IllegalArgumentException("Loop exceeds 500 iterations");
                Complex old=f.vars.get(loop.variable);
                for(int k=0;k<cycles;k++){
                    double value=initial+k*step;if(!Double.isFinite(value))throw new IllegalArgumentException("Loop value overflow");
                    f.vars.put(loop.variable,Complex.real(value));exec(f,index+1,close,depth+1);
                }
                if(old==null)f.vars.remove(loop.variable);else f.vars.put(loop.variable,old);
                index=close;continue;
            }
            if(++f.count>MAX_OPERATIONS)throw new IllegalArgumentException("Script operation budget exceeded");
            if(line.toLowerCase(Locale.ROOT).startsWith("def ")){
                java.util.regex.Matcher m=java.util.regex.Pattern.compile(
                    "(?i)^def\\s+([a-z][a-z0-9_]*)\\(\\s*([a-z][a-z0-9_]*(?:\\s*,\\s*[a-z][a-z0-9_]*){0,3})\\s*\\)\\s*=\\s*(.+)$")
                    .matcher(line);
                if(!m.matches())throw new IllegalArgumentException("Use: def f(x,y) = x^2+y^2 (1–4 args)");
                String name=m.group(1).toLowerCase(Locale.ROOT);
                String[] parameters=m.group(2).toLowerCase(Locale.ROOT).replace(" ","").split(",");
                symbol(name);java.util.HashSet<String> used=new java.util.HashSet<>();
                for(String parameter:parameters){symbol(parameter);
                    if(!used.add(parameter))throw new IllegalArgumentException("Duplicate function parameter: "+parameter);
                }
                if(java.util.Arrays.asList("sin","cos","tan","exp","ln","log","sqrt","asin","acos",
                    "atan","sinh","cosh","tanh","abs","min","max","floor","ceil","round").contains(name))
                    throw new IllegalArgumentException("Function name reserved: "+name);
                if(m.group(3).length()>400||f.definitions.size()>=12&&!f.definitions.containsKey(name))
                    throw new IllegalArgumentException("Maximum 12 functions with bodies <=400 characters");
                f.definitions.put(name,new Definition(parameters,m.group(3)));
                continue;
            }
            if(line.toLowerCase(Locale.ROOT).startsWith("let ")){
                int equals=line.indexOf('=');if(equals<0)throw new IllegalArgumentException("Use: let a = 2");
                String name=line.substring(4,equals).trim();symbol(name);
                double value=f.eval(line.substring(equals+1).trim());
                f.vars.put(name,Complex.real(value));continue;
            }
            if(line.toLowerCase(Locale.ROOT).startsWith("print ")){
                String expr=line.substring(6).trim();f.append(expr+" = "+f.eval(expr));continue;
            }
            if(line.toLowerCase(Locale.ROOT).startsWith("assert ")){
                if(!truth(f,line.substring(7).trim()))throw new IllegalArgumentException("Assertion failed on line "+(index+1));continue;
            }
            if(line.toLowerCase(Locale.ROOT).startsWith("plot ")){
                String expr=line.substring(5).trim();if(expr.length()>300||f.plots.size()>=4)
                    throw new IllegalArgumentException("Up to four plots, 300 characters each");
                // Graphs may have holes or restricted domains (e.g. 1/x,
                // sqrt(x)). Reject malformed/nowhere-evaluable formulas, but
                // do not reject a graph merely for being undefined at x=0.
                int validSamples=0;
                for(double x:new double[]{-4,-2,-1,-0.5,0,0.5,1,2,4}){
                    Complex before=f.vars.put("x",Complex.real(x));
                    try{f.eval(expr);validSamples++;}
                    catch(ArithmeticException|IllegalArgumentException outsideDomain){
                        // Other sample points can still be valid.
                    }finally{if(before==null)f.vars.remove("x");else f.vars.put("x",before);}
                }
                if(validSamples==0)throw new IllegalArgumentException("Plot has no valid sampled coordinates");
                // Freeze local script variables into the plotted expression so
                // graph save/restore never depends on ephemeral script memory.
                String frozen=f.expandNamedFunctions(expr);
                for(Map.Entry<String,Complex> entry:f.vars.entrySet()){
                    String key=entry.getKey();
                    if(key.equalsIgnoreCase("x")||key.equalsIgnoreCase("pi")||key.equalsIgnoreCase("e"))continue;
                    Complex value=entry.getValue();
                    if(value!=null&&value.finite()&&Math.abs(value.im)<1e-12)
                        frozen=frozen.replaceAll("(?<![A-Za-z0-9_])"+
                            java.util.regex.Pattern.quote(key)+"(?![A-Za-z0-9_])",
                            java.util.regex.Matcher.quoteReplacement("("+value.re+")"));
                }
                f.plots.add(frozen);continue;
            }
            if(line.toLowerCase(Locale.ROOT).startsWith("table ")){
                java.util.regex.Matcher m=java.util.regex.Pattern.compile(
                    "(?i)^table\\s+(.+?)\\s+from\\s+(.+?)\\s+to\\s+(.+?)\\s+step\\s+(.+)$").matcher(line);
                if(!m.matches())throw new IllegalArgumentException("Use: table x^2 from 0 to 5 step 1");
                double startX=f.eval(m.group(2)),endX=f.eval(m.group(3)),step=f.eval(m.group(4));
                double ratio=(endX-startX)/step;
                if(step==0||!Double.isFinite(ratio)||ratio<0)throw new IllegalArgumentException("Invalid table interval or step");
                int rows=(int)Math.min(501,Math.floor(ratio+1e-10)+1);
                if(rows>500)throw new IllegalArgumentException("Maximum 500 table rows");
                if(f.csv.length()==0)f.csv.append("x,y\n");
                Complex before=f.vars.get("x");
                try{
                    for(int j=0;j<rows;j++){
                        double x=startX+j*step;f.vars.put("x",Complex.real(x));
                        double y=f.eval(m.group(1));
                        if(f.csv.length()>MAX_OUTPUT)throw new IllegalArgumentException("CSV output limit exceeded");
                        f.csv.append(x).append(',').append(y).append('\n');
                    }
                }finally{if(before==null)f.vars.remove("x");else f.vars.put("x",before);}
                f.append("Created "+rows+" table rows for "+m.group(1));continue;
            }
            throw new IllegalArgumentException("Unknown command at line "+(index+1)+": "+line);
        }
    }
    public static String example(){return "# Bounded offline math program\ndef sq(t) = t^2\nlet a = 2\nfor i from 1 to 5 step 1\n  if i > 2\n    print a*i\n  end\nend\nplot x^2 + a\ntable x^2 from -2 to 2 step 1";}
}
