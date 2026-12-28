package com.novacalc.app.math;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Numeric one-variable Newton solver for the fx-991ES SOLVE and fx-991CW Solver
 * workflows.  UI owns the equation, solve-target and initial-value screens.
 * A failed iteration returns an explicit unconverged state so the UI can offer
 * Continue / Exit rather than pretending it found a solution.
 */
public final class EquationSolver {
    private EquationSolver() {}
    private static final Pattern NAME=Pattern.compile("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[Ee][+-]?[0-9]+)?|[A-Za-z_][A-Za-z_0-9]*");
    public static final class Result {
        public final String variable;
        public final double root,residual;
        public final int iterations;
        public final boolean converged;
        public Result(String variable,double root,double residual,int iterations,boolean converged){
            this.variable=variable;this.root=root;this.residual=residual;
            this.iterations=iterations;this.converged=converged;
        }
    }
    /** The CW manual permits adjacent single-letter variables, e.g. xy+C.
     * Normalize only that unambiguous adjacency into explicit AST products;
     * numeric expressions continue through MathIODocument, never a legacy parser. */
    public static String normalizeImplicitVariables(String source){
        if(source==null)throw new IllegalArgumentException("Missing equation");
        StringBuilder out=new StringBuilder(source.length()+4);
        for(int i=0;i<source.length();){
            if(!Character.isLetter(source.charAt(i))){out.append(source.charAt(i++));continue;}
            int end=i+1;
            while(end<source.length()&&Character.isLetter(source.charAt(end)))end++;
            String word=source.substring(i,end);
            String lower=word.toLowerCase(Locale.ROOT);
            // Distinguish true function names (asin, acos, abs, etc.) from
            // adjacent CASIO variable glyphs. A naive letter-by-letter split
            // would silently turn asin(A) into A*sin(A).
            if(isSolverFunction(lower))out.append(word);
            else {
                // Casio's implicit products can precede a function:
                // xsin(A) and ABcos(60) mean x*sin(A), A*B*cos(60).
                int prefix=0;
                for(int split=word.length();split>=1;split--){
                    boolean allRegisters=true;
                    for(int k=0;k<split;k++)if(!isSolverRegister(word.charAt(k))){allRegisters=false;break;}
                    if(allRegisters&&(split==word.length()||isSolverFunction(lower.substring(split)))){
                        prefix=split;break;
                    }
                }
                if(prefix>0){
                    for(int j=0;j<prefix;j++){
                        if(j>0)out.append('*');
                        out.append(word.charAt(j));
                    }
                    if(prefix<word.length())out.append('*').append(word.substring(prefix));
                }else out.append(word);
            }
            i=end;
        }
        return out.toString();
    }
    private static boolean isSolverRegister(char c){
        switch(Character.toLowerCase(c)){
            case 'a':case 'b':case 'c':case 'd':case 'e':case 'f':
            case 'x':case 'y':case 'z':return true;
            default:return false;
        }
    }
    private static boolean isSolverFunction(String name){
        switch(name){
            case "sin":case "cos":case "tan":case "asin":case "acos":case "atan":
            case "sinh":case "cosh":case "tanh":case "asinh":case "acosh":case "atanh":
            case "sqrt":case "cbrt":case "ln":case "log":case "logb":case "logab":case "nroot":case "intg":case "diff":case "mixed":case "rnd":case "ranint":case "logtwo":case "fact":case "arg":case "conj":case "re":case "im":case "angledeg":case "anglegrad":case "anglerad":
            case "abs":case "exp":case "floor":case "ceil":case "round":
            case "trunc":case "frac":case "sign":case "ncr":case "npr":
            case "ans":case "pi":case "root":case "pow":return true;
            default:return false;
        }
    }
    public static String[] variables(String equation){
        if(equation==null)throw new IllegalArgumentException("Missing equation");
        Set<String> seen=new LinkedHashSet<>();Matcher names=NAME.matcher(normalizeImplicitVariables(equation));
        while(names.find()){String name=names.group();if(name.length()==1&&isSolverRegister(name.charAt(0)))seen.add(name.toLowerCase(Locale.ROOT));}
        return seen.toArray(new String[0]);
    }
    public static Result solve(String equation,String variable,double initial,
                               Expression.Angle angle,Map<String,Complex> registers,int limit){
        return solve(equation,variable,initial,angle,registers,limit,false,false,null);
    }
    public static Result solvePhysical(String equation,String variable,double initial,
                               Expression.Angle angle,Map<String,Complex> registers,int limit,boolean es,DisplayFormat format){
        Result result=solve(equation,variable,initial,angle,registers,limit,true,es,format);
        if(!result.converged)return result;
        // Each residual was evaluated with the physical internal context.
        // Store that same rounded root, not a binary64 value a few ulps away.
        double root=Complex.physicalDecimal(java.math.BigDecimal.valueOf(result.root),es).re;
        return new Result(result.variable,root,result.residual,result.iterations,true);
    }
    private static Result solve(String equation,String variable,double initial,
                               Expression.Angle angle,Map<String,Complex> registers,int limit,boolean physical,boolean es,DisplayFormat format){
        if(equation==null||equation.trim().isEmpty())throw new IllegalArgumentException("Enter equation");
        if(variable==null||!variable.toLowerCase(Locale.ROOT).matches("[abcdefxyz]"))
            throw new IllegalArgumentException("Invalid solution variable");
        if(!Double.isFinite(initial)||limit<1||limit>1000)
            throw new IllegalArgumentException("Invalid initial value or iteration count");
        // Rewrite only adjacent CW variable glyphs before AST parse.
        equation=normalizeImplicitVariables(equation);
        String selected=variable.toLowerCase(Locale.ROOT);
        boolean present=false;
        for(String name:variables(equation))if(name.equals(selected))present=true;
        if(!present)throw new IllegalArgumentException("Variable ERROR");
        String lower=equation.toLowerCase(Locale.ROOT);
        if(lower.contains("integral(")||lower.contains("intg(")||lower.contains("derivative(")||lower.contains("diff(")||lower.contains("sigma(")||
           lower.contains("pol(")||lower.contains("rec(")||equation.indexOf(':')>=0)
            throw new IllegalArgumentException("Syntax ERROR: unsupported SOLVE function");
        int pos=equation.indexOf('=');
        if(pos>=0&&(pos==0||pos==equation.length()-1||equation.indexOf('=',pos+1)>=0))
            throw new IllegalArgumentException("Syntax ERROR: expected one equality");
        String lhs=pos<0?equation:equation.substring(0,pos);
        String rhs=pos<0?"0":equation.substring(pos+1);
        Map<String,Complex> args=new HashMap<>();
        if(registers!=null)args.putAll(registers);
        double x=initial;
        double fx=realDifference(lhs,rhs,selected,x,angle,args,physical,es,format);
        int n=0;
        for(;n<limit;n++){
            if(physical?fx==0:Math.abs(fx)<=1e-12*Math.max(1,Math.abs(x)))
                return new Result(selected,x,fx,n,true);
            double h=1e-5*Math.max(1,Math.abs(x)),slope=Double.NaN;
            if(physical){
                // A fixed absolute derivative threshold falsely rejects
                // scaled equations. Expand the finite-difference step if
                // the device arithmetic resolution makes both samples equal.
                for(int attempt=0;attempt<8;attempt++){
                    double forward=Double.NaN,backward=Double.NaN;
                    try{forward=realDifference(lhs,rhs,selected,x+h,angle,args,true,es,format);}catch(RuntimeException ignored){}
                    try{backward=realDifference(lhs,rhs,selected,x-h,angle,args,true,es,format);}catch(RuntimeException ignored){}
                    if(Double.isFinite(forward)&&Double.isFinite(backward))slope=(forward-backward)/(2*h);
                    else if(Double.isFinite(forward))slope=(forward-fx)/h;
                    else if(Double.isFinite(backward))slope=(fx-backward)/h;
                    if(Double.isFinite(slope)&&slope!=0)break;
                    h*=10;
                }
                if(!Double.isFinite(slope)||slope==0)break;
            }else{
                double forward=realDifference(lhs,rhs,selected,x+h,angle,args,false,es,format);
                double backward=realDifference(lhs,rhs,selected,x-h,angle,args,false,es,format);
                slope=(forward-backward)/(2*h);
                if(!Double.isFinite(slope)||Math.abs(slope)<1e-14)break;
            }
            double step=fx/slope;
            if(!Double.isFinite(step))break;
            // At an already converged binary64 root a proposed correction
            // can round back to the same representable x. Accept the
            // normalized Newton correction, not an absolute residual alone.
            if(physical&&Math.abs(step)<=1e-12*Math.max(1,Math.abs(x)))
                return new Result(selected,x,fx,n,true);
            // Damping prevents a huge Newton step from leaving the valid domain.
            boolean improved=false;
            for(int j=0;j<20;j++){
                double trial=x-step*Math.scalb(1.,-j);
                if(!Double.isFinite(trial))continue;
                try{
                    double next=realDifference(lhs,rhs,selected,trial,angle,args,physical,es,format);
                    if(Math.abs(next)<Math.abs(fx)||!physical&&Math.abs(next)<=1e-12){
                        double displacement=Math.abs(trial-x);
                        x=trial;fx=next;improved=true;
                        if(physical&&(fx==0||displacement<=1e-12*Math.max(1,Math.abs(x))&&Math.abs(fx/slope)<=1e-12*Math.max(1,Math.abs(x))))
                            return new Result(selected,x,fx,n+1,true);
                        break;
                    }
                }catch(RuntimeException ignored){/* search smaller Newton step */}
            }
            if(!improved)break;
        }
        return new Result(selected,x,fx,n,false);
    }
    private static double realDifference(String lhs,String rhs,String selected,double x,
                                         Expression.Angle angle,Map<String,Complex> args,boolean physical,boolean es,DisplayFormat format){
        if(physical)PhysicalRangePolicy.checked(Complex.real(x),0);
        Complex trial=physical?Complex.physicalDecimal(java.math.BigDecimal.valueOf(x),es):Complex.real(x);
        args.put(selected,trial);args.put(selected.toUpperCase(Locale.ROOT),trial);
        Complex l=physical?Expression.evalPhysical(lhs,angle,args,java.util.Map.of(),true,es,format):Expression.evalReal(lhs,angle,args,java.util.Map.of());
        Complex r=physical?Expression.evalPhysical(rhs,angle,args,java.util.Map.of(),true,es,format):Expression.evalReal(rhs,angle,args,java.util.Map.of());
        if(!l.finite()||!r.finite()||Math.abs(l.im)>1e-9||Math.abs(r.im)>1e-9)
            throw new ArithmeticException("Math ERROR: real finite values required");
        double value=physical?PhysicalRangePolicy.checked(l.sub(r),0).re:l.re-r.re;
        if(!Double.isFinite(value))throw new ArithmeticException("Math ERROR: result outside range");
        return value;
    }
}
