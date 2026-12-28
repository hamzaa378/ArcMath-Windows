package com.novacalc.app.math;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Compatibility API for calculator arithmetic, NOT an expression parser.
 * Both the physical LineIO and two-dimensional MathIO interfaces use the
 * single MathIODocument syntax tree and MathIOEvaluator implementation.
 * Function implementations remain here to preserve numerical semantics.
 */
public final class Expression {
    public enum Angle { DEG, RAD, GRAD }
    private static final Random RNG=new Random();
    private final Angle angle;
    private final Map<String,Complex> vars;
    private final Map<String,String> definitions;
    private Expression(Angle angle,Map<String,Complex> vars,Map<String,String> definitions){
        this.angle=angle;
        this.vars=vars==null?Collections.<String,Complex>emptyMap():vars;
        this.definitions=definitions==null?Collections.<String,String>emptyMap():definitions;
    }
    public static Complex eval(String source,boolean degrees){
        return eval(source,degrees?Angle.DEG:Angle.RAD);
    }
    public static Complex eval(String source,boolean degrees,Map<String,Complex> variables){
        return eval(source,degrees?Angle.DEG:Angle.RAD,variables);
    }
    public static Complex eval(String source,Angle angle){
        return eval(source,angle,Collections.<String,Complex>emptyMap());
    }
    public static Complex eval(String source,Angle angle,Map<String,Complex> variables){
        return eval(source,angle,variables,Collections.<String,String>emptyMap());
    }
    public static Complex eval(String source,Angle angle,Map<String,Complex> variables,
                               Map<String,String> definitions){return eval(source,angle,variables,definitions,false);}
    public static Complex evalReal(String source,Angle angle,Map<String,Complex> variables,Map<String,String> definitions){return eval(source,angle,variables,definitions,true);}
    public static Complex evalPhysical(String source,Angle angle,Map<String,Complex> variables,Map<String,String> definitions,boolean realOnly){
        return eval(source,angle,variables,definitions,realOnly,true);
    }
    public static Complex evalPhysical(String source,Angle angle,Map<String,Complex> variables,Map<String,String> definitions,boolean realOnly,boolean esPhysical,DisplayFormat display){
        return eval(source,angle,variables,definitions,realOnly,true,esPhysical,display);
    }
    private static Complex eval(String source,Angle angle,Map<String,Complex> variables,Map<String,String> definitions,boolean realOnly){
        return eval(source,angle,variables,definitions,realOnly,false);
    }
    private static Complex eval(String source,Angle angle,Map<String,Complex> variables,Map<String,String> definitions,boolean realOnly,boolean physicalRange){
        return eval(source,angle,variables,definitions,realOnly,physicalRange,false,null);
    }
    private static Complex eval(String source,Angle angle,Map<String,Complex> variables,Map<String,String> definitions,boolean realOnly,boolean physicalRange,boolean esPhysical,DisplayFormat display){
        // The public string-entry API represents LineIO: unmatched grouping
        // delimiters are a syntax error. The MathIO AST editor may separately
        // evaluate an intentionally unfinished group with a virtual closure.
        if(source==null)throw new IllegalArgumentException("Expression incomplete");
        int depth=0;
        for(int i=0;i<source.length();i++){
            char c=source.charAt(i);
            if(c=='(')depth++;
            else if(c==')'&&--depth<0)throw new IllegalArgumentException("Unbalanced parentheses");
        }
        if(depth!=0)throw new IllegalArgumentException("Missing closing parenthesis");
        return MathIOEvaluator.calculate(MathIODocument.parse(source),angle,variables,definitions,realOnly,physicalRange,esPhysical,display).value;
    }
    public static Complex[] evalStatements(String source,Angle angle,Map<String,Complex> vars){
        return evalStatements(source,angle,vars,Collections.<String,String>emptyMap());
    }
    public static Complex[] evalStatements(String source,Angle angle,Map<String,Complex> vars,
                                            Map<String,String> definitions){
        return MathIOEvaluator.evalStatements(source,angle,vars,definitions);
    }
    /** Numeric elementary functions operate on already evaluated AST nodes. */
    public static Complex evalCall(String name,Complex a,Complex b,Angle angle,
                                   Map<String,Complex> variables,Map<String,String> definitions){
        if(name==null||a==null)throw new IllegalArgumentException("Missing function argument");
        return new Expression(angle,variables,definitions).func(name.toLowerCase(Locale.ROOT),a,b);
    }
    private Complex func(String n, Complex a, Complex b) {
        // CW Statistics Calc's P(t), Q(t), R(t) normal-distribution tokens.
        if(n.equals("statt")&&b==null){
            Complex mean=vars.get("meanx"),std=vars.get("sigmax");
            if(mean==null||std==null||Math.abs(std.re)<1e-15)
                throw new IllegalArgumentException("Standardize requires valid 1-variable STAT observations");
            return Complex.real((real(a)-mean.re)/std.re);
        }
        if((n.equals("p")||n.equals("q")||n.equals("r"))&&b==null){
            double t=real(a);
            return Complex.real(n.equals("p")?ProbabilityMath.p(t):
                    n.equals("q")?ProbabilityMath.q(t):ProbabilityMath.r(t));
        }
        if(n.equals("f")||n.equals("g")){
            if(b!=null)throw new IllegalArgumentException("Function takes one argument");
            String defining=definitions.get(n);
            if(defining==null)throw new IllegalArgumentException("Define "+n+"(x) with FUNCTION first");
            Map<String,Complex> local=new HashMap<>(vars);local.put("x",a);
            // Registered functions are evaluated by the same AST evaluator.
            return MathIOEvaluator.eval(MathIODocument.parse(defining),angle,local,definitions);
        }
        if (b != null) {
            double x, y;
            switch (n) {
                case "ranint": {
                    int lo=whole(a),hi=whole(b);
                    if(hi<lo||((long)hi-lo)>2_147_483_646L)
                        throw new IllegalArgumentException("RanInt# requires ordered integer limits");
                    long range=(long)hi-lo+1;
                    return Complex.real(lo+(long)(RNG.nextDouble()*range));
                }
                case "ncr": case "npr":
                    int count = whole(a), chosen = whole(b);
                    if (count < 0 || count > 170 || chosen < 0 || chosen > count) throw new IllegalArgumentException("Use integers 0 ≤ r ≤ n ≤ 170");
                    int k = n.equals("ncr") ? Math.min(chosen, count - chosen) : chosen;
                    double v = 1;
                    for (int j = 1; j <= k; j++) {
                        v *= count - j + 1;
                        if (n.equals("ncr")) v /= j;
                    }
                    return Complex.real(v);
                case "logb": return a.log().div(b.log()); // legacy NovaCalc logb(value,base)
                case "log": case "logab": return b.log().div(a.log()); // CW CATALOG: logab(base,value)
                case "root": return realNthRoot(a,b);
                case "nroot": return realNthRoot(b,a);
                case "pow": return a.pow(b);
                case "min": return Complex.real(Math.min(real(a), real(b)));
                case "max": return Complex.real(Math.max(real(a), real(b)));
                case "mod": x=real(a); y=real(b); if (y==0) throw new ArithmeticException("Division by zero"); return Complex.real(x % y);
                case "gcd": return Complex.real(gcd(whole(a),whole(b)));
                case "lcm": x=whole(a);y=whole(b);return Complex.real(x == 0 || y == 0 ? 0 : Math.abs(x / gcd((int)x,(int)y) * y));
                case "atanxy": return Complex.real(fromRadians(Math.atan2(real(a),real(b))));
                case "polar": case "pol": {
                    double r=real(a),theta=toRadians(real(b));
                    if(r<0)throw new IllegalArgumentException("Polar magnitude must be nonnegative");
                    return new Complex(r*Math.cos(theta),r*Math.sin(theta));
                }
                case "rect": return new Complex(real(a),real(b));
                default: throw new IllegalArgumentException("Unknown two-argument function: " + n);
            }
        }
        Complex trigArg = a.scale(toRadians(1));
        switch (n) {
            case "sin": return trigArg.sin();
            case "cos": return trigArg.cos();
            case "tan": return trigArg.tan();
            case "asin": return a.asin().scale(fromRadians(1));
            case "acos": return a.acos().scale(fromRadians(1));
            case "atan": return a.atan().scale(fromRadians(1));
            case "sinh": return a.sinh();
            case "cosh": return a.cosh();
            case "tanh": return a.tanh();
            case "asinh": return a.add(a.mul(a).add(Complex.ONE).sqrt()).log();
            case "acosh": return a.add(a.add(Complex.ONE).sqrt().mul(a.sub(Complex.ONE).sqrt())).log();
            case "atanh": return Complex.ONE.add(a).div(Complex.ONE.sub(a)).log().scale(0.5);
            case "sqrt": case "s": return a.sqrt();
            case "cbrt": return a.im == 0 ? Complex.real(Math.cbrt(a.re)) : a.pow(Complex.real(1.0 / 3));
            case "ln": return a.log();
            case "log": return a.log().scale(1.0 / Math.log(10));
            case "logtwo": return a.log().scale(1.0 / Math.log(2));
            case "exp": return a.exp();
            case "pow10": return Complex.real(10).pow(a);
            case "abs": return Complex.real(a.abs());
            case "arg": return Complex.real(fromRadians(a.arg()));
            case "conj": return a.conj();
            case "re": return Complex.real(a.re);
            case "im": return Complex.real(a.im);
            case "floor": return Complex.real(Math.floor(real(a)));
            case "ceil": return Complex.real(Math.ceil(real(a)));
            case "trunc": return Complex.real((long) real(a));
            case "round": return Complex.real(Math.floor(real(a) + 0.5));
            case "rnd": { // Norm uses ten significant digits; display-aware entry points may override.
                double x=real(a);if(x==0)return Complex.ZERO;
                double magnitude=Math.pow(10,9-Math.floor(Math.log10(Math.abs(x))));
                return Complex.real(Math.floor(x*magnitude+0.5)/magnitude);
            }
            case "frac": return Complex.real(real(a) - Math.floor(real(a)));
            case "sign": return Complex.real(Math.signum(real(a)));
            case "fact": return Complex.real(factorial(whole(a)));
            case "deg": return Complex.real(real(a) * 180 / Math.PI);
            case "rad": return Complex.real(real(a) * Math.PI / 180);
            case "angledeg": return Complex.real(fromRadians(Math.toRadians(real(a))));
            case "anglerad": return Complex.real(fromRadians(real(a)));
            case "anglegrad": return Complex.real(fromRadians(real(a)*Math.PI/200));
            default: throw new IllegalArgumentException("Unknown function: " + n);
        }
    }
    /** Real odd indexed roots must remain real for negative radicands.
     * Complex and nonintegral degrees retain the existing principal branch. */
    private static Complex realNthRoot(Complex radicand,Complex index){
        if(index.im==0&&index.re==Math.rint(index.re)&&index.re>0&&index.re<=999&&
           radicand.im==0&&radicand.re<0&&((long)index.re)%2==1)
            return Complex.real(-Math.pow(-radicand.re,1d/index.re));
        return radicand.pow(Complex.ONE.div(index));
    }
    private double toRadians(double value) { return angle == Angle.DEG ? Math.toRadians(value) : angle == Angle.GRAD ? value * Math.PI / 200 : value; }
    private double fromRadians(double value) { return angle == Angle.DEG ? Math.toDegrees(value) : angle == Angle.GRAD ? value * 200 / Math.PI : value; }
    private static double real(Complex a) {
        if (Math.abs(a.im) > 1e-9) throw new IllegalArgumentException("Real value required");
        return a.re;
    }
    private static int whole(Complex a) {
        double x = real(a);
        if (!Double.isFinite(x) || Math.rint(x) != x || x < Integer.MIN_VALUE || x > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Integer required");
        return (int) x;
    }
    private static int gcd(int a, int b) {
        long x=Math.abs((long)a), y=Math.abs((long)b);
        while (y!=0) { long t=x%y; x=y;y=t; }
        if (x>Integer.MAX_VALUE) throw new IllegalArgumentException("Integer too large");
        return (int)x;
    }
    private static double factorial(int n) {
        if (n < 0 || n > 170) throw new IllegalArgumentException("Factorial requires an integer 0–170");
        double f=1; for (int k=2;k<=n;k++) f*=k; return f;
    }
}
