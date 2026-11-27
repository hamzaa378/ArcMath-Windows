package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;

/** Bounded exact univariate polynomial algebra for Advanced ONLY.
 * Not a general CAS: functions, trig, inequalities, transcendental integrals
 * and multivariate simplification are deliberately rejected, never guessed. */
public final class AdvancedPolynomialCas {
    private AdvancedPolynomialCas() {}
    public static final int MAX_DEGREE=12;
    public static final class Q {
        public final BigInteger n,d;
        public Q(long n){this(BigInteger.valueOf(n),BigInteger.ONE);}
        Q(BigInteger a,BigInteger b){
            if(b.signum()==0)throw new IllegalArgumentException("Division by zero");
            if(b.signum()<0){a=a.negate();b=b.negate();}
            BigInteger g=a.gcd(b);n=a.divide(g);d=b.divide(g);
            if(n.abs().toString().length()>80||d.toString().length()>80)
                throw new IllegalArgumentException("Exact coefficient size limit exceeded");
        }
        Q add(Q q){return new Q(n.multiply(q.d).add(q.n.multiply(d)),d.multiply(q.d));}
        Q sub(Q q){return add(q.neg());}
        Q neg(){return new Q(n.negate(),d);}
        Q mul(Q q){return new Q(n.multiply(q.n),d.multiply(q.d));}
        Q div(Q q){return new Q(n.multiply(q.d),d.multiply(q.n));}
        boolean zero(){return n.signum()==0;}
        public double value(){return n.doubleValue()/d.doubleValue();}
        @Override public String toString(){return d.equals(BigInteger.ONE)?n.toString():n+"/"+d;}
        static Q decimal(String value){
            BigDecimal d=new BigDecimal(value);
            if(d.precision()>36)throw new IllegalArgumentException("Decimal literal too precise");
            BigInteger num=d.unscaledValue();int scale=d.scale();
            return scale<0?new Q(num.multiply(BigInteger.TEN.pow(-scale)),BigInteger.ONE):
                   new Q(num,BigInteger.TEN.pow(scale));
        }
    }
    public static final class Poly {
        final Q[] c;
        Poly(Q[] coefficients){
            int degree=coefficients.length-1;
            while(degree>0&&coefficients[degree].zero())degree--;
            if(degree>MAX_DEGREE)throw new IllegalArgumentException("Degree exceeds "+MAX_DEGREE);
            c=Arrays.copyOf(coefficients,degree+1);
        }
        public int degree(){return c.length-1;}
        public Q coefficient(int i){return i>=0&&i<c.length?c[i]:new Q(0);}
        public boolean zero(){return degree()==0&&c[0].zero();}
        Poly add(Poly p){Q[] a=zeros(Math.max(c.length,p.c.length));for(int i=0;i<a.length;i++)a[i]=coefficient(i).add(p.coefficient(i));return new Poly(a);}
        Poly neg(){Q[] a=zeros(c.length);for(int i=0;i<a.length;i++)a[i]=c[i].neg();return new Poly(a);}
        Poly sub(Poly p){return add(p.neg());}
        Poly multiply(Poly p){
            if(degree()+p.degree()>MAX_DEGREE&&!zero()&&!p.zero())throw new IllegalArgumentException("Polynomial degree limit");
            Q[] a=zeros(Math.min(MAX_DEGREE,degree()+p.degree())+1);
            for(int i=0;i<c.length;i++)for(int j=0;j<p.c.length;j++){
                if(i+j>=a.length){if(!c[i].zero()&&!p.c[j].zero())throw new IllegalArgumentException("Polynomial degree limit");continue;}
                a[i+j]=a[i+j].add(c[i].mul(p.c[j]));
            }
            return new Poly(a);
        }
        Poly divideConstant(Q q){Q[] a=zeros(c.length);for(int i=0;i<c.length;i++)a[i]=c[i].div(q);return new Poly(a);}
        Poly power(int n){if(n<0||n>12)throw new IllegalArgumentException("Use nonnegative integer powers up to 12");Poly a=constant(new Q(1)),p=this;
            while(n>0){if((n&1)!=0)a=a.multiply(p);n>>=1;if(n>0)p=p.multiply(p);}return a;}
        public Poly derivative(){if(degree()==0)return constant(new Q(0));Q[] a=zeros(degree());for(int i=1;i<c.length;i++)a[i-1]=c[i].mul(new Q(i));return new Poly(a);}
        public Poly antiderivative(){if(degree()==MAX_DEGREE)throw new IllegalArgumentException("Integral exceeds degree limit");Q[] a=zeros(c.length+1);for(int i=0;i<c.length;i++)a[i+1]=c[i].div(new Q(i+1));return new Poly(a);}
        /** Exact rational Horner evaluation. */
        public Q evaluateExact(Q x){Q value=new Q(0);
            for(int i=degree();i>=0;i--)value=value.mul(x).add(c[i]);return value;}
        /** Monic polynomial gcd in Q[x]; zero-zero is undefined. */
        public Poly gcd(Poly other){
            if(zero()&&other.zero())throw new IllegalArgumentException("GCD(0,0) is undefined");
            Poly a=this,b=other;int steps=0;
            while(!b.zero()){
                if(++steps>MAX_DEGREE+2)throw new IllegalArgumentException("Polynomial GCD step limit");
                Poly remainder=a.divide(b).remainder;a=b;b=remainder;
            }
            return a.divideConstant(a.c[a.degree()]);
        }
        public Q definiteIntegral(Q lower,Q upper){
            if(lower==null||upper==null)throw new IllegalArgumentException("Two endpoints required");
            Poly anti=antiderivative();return anti.evaluateExact(upper).sub(anti.evaluateExact(lower));
        }
        public double evaluate(double x){double v=0;for(int i=degree();i>=0;i--)v=v*x+c[i].value();return v;}
        public Division divide(Poly divisor){
            if(divisor.zero())throw new IllegalArgumentException("Polynomial division by zero");
            Poly r=this;Q[] q=zeros(Math.max(1,degree()-divisor.degree()+1));int steps=0;
            while(!r.zero()&&r.degree()>=divisor.degree()){
                if(++steps>MAX_DEGREE+1)throw new IllegalArgumentException("Division did not converge");
                int shift=r.degree()-divisor.degree();Q ratio=r.c[r.degree()].div(divisor.c[divisor.degree()]);
                q[shift]=q[shift].add(ratio);
                Q[] monomial=zeros(shift+1);monomial[shift]=ratio;
                r=r.sub(divisor.multiply(new Poly(monomial)));
            }
            return new Division(new Poly(q),r);
        }
        public String format(){
            if(zero())return "0";
            StringBuilder b=new StringBuilder();
            for(int i=degree();i>=0;i--){Q q=c[i];if(q.zero())continue;
                boolean neg=q.n.signum()<0;Q magnitude=neg?q.neg():q;
                if(b.length()>0)b.append(neg?" - ":" + ");else if(neg)b.append('-');
                if(i==0||!magnitude.n.equals(magnitude.d))b.append(magnitude);
                if(i>0){if(i==0){}b.append('x');if(i>1)b.append('^').append(i);}
            }
            return b.toString();
        }
        @Override public String toString(){return format();}
    }
    public static final class Division {
        public final Poly quotient,remainder;
        Division(Poly a,Poly b){quotient=a;remainder=b;}
    }
    private static Q[] zeros(int n){Q[] a=new Q[n];Arrays.fill(a,new Q(0));return a;}
    private static Poly constant(Q n){return new Poly(new Q[]{n});}
    public static Poly parse(String expression){
        if(expression==null||expression.length()>5000)throw new IllegalArgumentException("Expression required (max 5000 characters)");
        Parser p=new Parser(expression);Poly r=p.sum();p.white();if(p.i!=p.s.length())throw new IllegalArgumentException("Unexpected token at position "+(p.i+1));return r;
    }
    private static final class Parser{
        final String s;int i,steps;
        Parser(String s){this.s=s;}
        void white(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}
        boolean eat(char c){white();if(i<s.length()&&s.charAt(i)==c){i++;return true;}return false;}
        Poly sum(){Poly r=product();while(true){if(eat('+'))r=r.add(product());else if(eat('-'))r=r.sub(product());else return r;}}
        Poly product(){Poly r=unary();while(true){if(eat('*'))r=r.multiply(unary());else if(eat('/')){Poly divisor=unary();if(divisor.degree()!=0)throw new IllegalArgumentException("Polynomial rational functions need a constant divisor");r=r.divideConstant(divisor.c[0]);}else return r;}}
        Poly unary(){if(++steps>250)throw new IllegalArgumentException("Expression complexity limit");if(eat('+'))return unary();if(eat('-'))return unary().neg();return power();}
        Poly power(){Poly r=atom();if(eat('^')){
            white();int start=i;while(i<s.length()&&Character.isDigit(s.charAt(i)))i++;
            if(start==i||i-start>2)throw new IllegalArgumentException("Exponent must be an integer 0..12");
            r=r.power(Integer.parseInt(s.substring(start,i)));}return r;}
        Poly atom(){white();if(eat('(')){Poly r=sum();if(!eat(')'))throw new IllegalArgumentException("Missing closing parenthesis");return r;}
            if(i<s.length()&&(s.charAt(i)=='x'||s.charAt(i)=='X')){i++;return new Poly(new Q[]{new Q(0),new Q(1)});}
            int start=i;boolean digits=false;
            while(i<s.length()&&Character.isDigit(s.charAt(i))){i++;digits=true;}
            if(i<s.length()&&s.charAt(i)=='.'){i++;while(i<s.length()&&Character.isDigit(s.charAt(i))){i++;digits=true;}}
            if(!digits)throw new IllegalArgumentException("Expected number, x, or '(' at position "+(i+1));
            return constant(Q.decimal(s.substring(start,i)));
        }
    }
    /** Factor out exact rational linear factors, without using floating point
     * root guesses. Coefficient and candidate limits are explicit: an incomplete
     * search fails instead of presenting an unfactored polynomial as irreducible. */
    public static String factorRational(Poly input){
        if(input.zero()||input.degree()==0)return input.format();
        Poly remaining=input;
        java.util.ArrayList<String> factors=new java.util.ArrayList<>();
        while(remaining.degree()>0){
            Q root=rationalRoot(remaining);
            if(root==null)break;
            Poly linear=new Poly(new Q[]{root.neg(),new Q(1)});
            Division division=remaining.divide(linear);
            if(!division.remainder.zero())throw new IllegalStateException("Invalid exact root factor");
            factors.add("("+linear.format()+")");
            remaining=division.quotient;
        }
        if(factors.isEmpty())return input.format()+"  [no rational linear factors]";
        if(!(remaining.coefficient(0).n.equals(BigInteger.ONE)&&remaining.coefficient(0).d.equals(BigInteger.ONE))||remaining.degree()>0)
            factors.add("("+remaining.format()+")");
        return String.join(" * ",factors);
    }
    private static java.util.List<Long> divisors(long n){
        if(n<=0||n>1000000)throw new IllegalArgumentException("Exact rational factoring supports primitive endpoint coefficients up to 1,000,000");
        java.util.TreeSet<Long> values=new java.util.TreeSet<>();
        for(long d=1;d*d<=n;d++)if(n%d==0){values.add(d);values.add(n/d);}
        return new java.util.ArrayList<>(values);
    }
    private static Q rationalRoot(Poly p){
        if(p.coefficient(0).zero())return new Q(0);
        BigInteger common=BigInteger.ONE;
        for(Q c:p.c)common=common.divide(common.gcd(c.d)).multiply(c.d);
        BigInteger[] integers=new BigInteger[p.c.length];
        BigInteger gcd=BigInteger.ZERO;
        for(int i=0;i<integers.length;i++){
            integers[i]=p.c[i].n.multiply(common.divide(p.c[i].d));
            gcd=gcd.gcd(integers[i].abs());
        }
        BigInteger first=integers[0].divide(gcd).abs();
        BigInteger last=integers[p.degree()].divide(gcd).abs();
        if(first.bitLength()>20||last.bitLength()>20)
            throw new IllegalArgumentException("Rational factor search exceeded supported coefficient bounds");
        java.util.List<Long> numerator=divisors(first.longValueExact());
        java.util.List<Long> denominator=divisors(last.longValueExact());
        if((long)numerator.size()*denominator.size()>30000)
            throw new IllegalArgumentException("Too many rational-root candidates");
        for(long n:numerator)for(long d:denominator){
            if(java.math.BigInteger.valueOf(n).gcd(java.math.BigInteger.valueOf(d)).longValue()!=1L)continue;
            for(int sign:new int[]{1,-1}){
                Q q=new Q(BigInteger.valueOf(sign*n),BigInteger.valueOf(d));
                if(p.evaluateExact(q).zero())return q;
            }
        }
        return null;
    }
    /** Exact operations; no false claim of universal symbolic capabilities. */
    public static String solve(String action,String expression,String other){
        Poly p=parse(expression);String command=action==null?"":action.trim().toUpperCase(java.util.Locale.ROOT);
        switch(command){
            case "SIMPLIFY":return p.format();
            case "FACTOR_RATIONAL":return "Exact rational factors: "+factorRational(p);
            case "DIFFERENTIATE":return "d/dx = "+p.derivative().format();
            case "INTEGRATE":return "∫ dx = "+p.antiderivative().format()+" + C";
            case "DIVIDE":{
                Division d=p.divide(parse(other));return "Quotient: "+d.quotient+"\nRemainder: "+d.remainder;}
            case "EVALUATE":{
                double x=Double.parseDouble(other);
                double y=p.evaluate(x);if(!Double.isFinite(y))throw new ArithmeticException("Result is not finite");
                return "p("+other+") = "+y;}
            case "GCD":return "Monic GCD = "+p.gcd(parse(other));
            case "DEFINITE_INTEGRAL":{
                if(other==null)throw new IllegalArgumentException("Use lower,upper bounds");
                String[] bounds=other.split(",",-1);
                if(bounds.length!=2)throw new IllegalArgumentException("Use lower,upper bounds");
                Q lower=Q.decimal(bounds[0].trim()),upper=Q.decimal(bounds[1].trim());
                return "Exact integral ["+lower+", "+upper+"] = "+p.definiteIntegral(lower,upper);
            }
            case "REAL_ROOTS":return AdvancedPolynomialRoots.report(expression);
            case "ROOTS":{
                if(p.degree()>2)throw new IllegalArgumentException("Exact roots currently support degrees 1–2 only");
                if(p.degree()==0)return p.zero()?"Every real x is a root":"No roots";
                if(p.degree()==1)return "x = "+p.c[0].neg().div(p.c[1]);
                Q a=p.c[2],b=p.c[1],c=p.c[0];Q discr=b.mul(b).sub(new Q(4).mul(a).mul(c));
                double d=discr.value();double av=a.value(),bv=b.value();
                if(d<0)return "No real roots; discriminant = "+discr;
                if(d==0)return "Double root x = "+b.neg().div(new Q(2).mul(a));
                double root=Math.sqrt(d);
                return "Discriminant = "+discr+"\nReal roots ≈ "+((-bv-root)/(2*av))+", "+((-bv+root)/(2*av))+"\n(Numeric approximations)";
            }
            default:throw new IllegalArgumentException("Choose SIMPLIFY, FACTOR_RATIONAL, DIFFERENTIATE, INTEGRATE, DIVIDE, ROOTS or EVALUATE");
        }
    }
}
