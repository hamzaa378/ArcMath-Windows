package com.novacalc.app.math;

import java.util.Locale;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

/** Immutable complex number, independent of the Android framework. */
public final class Complex {
    public static final Complex ZERO = new Complex(0, 0);
    public static final Complex ONE = new Complex(1, 0);
    public static final Complex I = new Complex(0, 1);
    public final double re;
    public final double im;
    // Optional decimal provenance for real physical-calculator arithmetic.
    // Generic and complex operations retain the established binary64 path.
    private final BigDecimal decimal;
    private final BigDecimal imaginaryDecimal;
    private final MathContext precision;
    // Optional source-proven rational of a physical arithmetic operation.
    // Kept separate from the rounded numerical value; never changes generic
    // IEEE/complex behavior or the published numerical precision.
    private final ExactRational rational;
    record ExactRational(BigInteger numerator,BigInteger denominator){
        static ExactRational reduce(BigInteger n,BigInteger d){
            if(d.signum()==0)return null;
            if(d.signum()<0){n=n.negate();d=d.negate();}
            BigInteger gcd=n.abs().gcd(d);
            n=n.divide(gcd);d=d.divide(gcd);
            if(n.bitLength()>512||d.bitLength()>512)return null;
            return new ExactRational(n,d);
        }
        ExactRational negate(){return new ExactRational(numerator.negate(),denominator);}
        ExactRational combine(ExactRational b,char op){
            return switch(op){
                case '+'->reduce(numerator.multiply(b.denominator).add(b.numerator.multiply(denominator)),denominator.multiply(b.denominator));
                case '-'->reduce(numerator.multiply(b.denominator).subtract(b.numerator.multiply(denominator)),denominator.multiply(b.denominator));
                case '*'->reduce(numerator.multiply(b.numerator),denominator.multiply(b.denominator));
                case '/'->reduce(numerator.multiply(b.denominator),denominator.multiply(b.numerator));
                default->null;
            };
        }
        BigDecimal rounded(MathContext mc){return new BigDecimal(numerator).divide(new BigDecimal(denominator),mc);}
    }
    /** Exact decimal rational, not a best-fit guess to an irrational result. */
    static ExactRational decimalRational(BigDecimal value){
        BigDecimal x=value.stripTrailingZeros();
        if(Math.abs(x.scale())>150)return null;
        return x.scale()>=0?ExactRational.reduce(x.unscaledValue(),BigInteger.TEN.pow(x.scale())):
            ExactRational.reduce(x.unscaledValue().multiply(BigInteger.TEN.pow(-x.scale())),BigInteger.ONE);
    }
    ExactRational provenRational(){return rational;}
    private ExactRational rationalOperand(){
        if(rational!=null)return rational;
        return decimal==null?null:decimalRational(decimal);
    }
    private static final MathContext CW_CONTEXT=new MathContext(23,RoundingMode.HALF_UP);
    private static final MathContext ES_CONTEXT=new MathContext(15,RoundingMode.HALF_UP);
    public Complex(double re,double im){this(re,im,null,null);}
    private Complex(double re,double im,BigDecimal decimal,MathContext precision){this(re,im,decimal,decimal==null?null:BigDecimal.ZERO,precision,null);}
    private Complex(double re,double im,BigDecimal decimal,BigDecimal imaginaryDecimal,MathContext precision,ExactRational rational){
        this.re=re;this.im=im;this.decimal=decimal;this.imaginaryDecimal=imaginaryDecimal;this.precision=precision;this.rational=rational;
    }
    public static Complex real(double x){return new Complex(x,0);}
    public static Complex physicalDecimal(BigDecimal x,boolean es){
        return decimal(x,es?ES_CONTEXT:CW_CONTEXT);
    }
    private static Complex decimal(BigDecimal x,MathContext precision){return decimal(x,precision,null);}
    private static Complex decimal(BigDecimal x,MathContext precision,ExactRational candidate){
        BigDecimal rounded=x.round(precision);
        // A symbolic rational can survive only when it independently rounds
        // to the actual numerical result. Do not silently undo firmware-width
        // intermediate rounding or assume a rational for a transcendental.
        ExactRational valid=candidate!=null&&candidate.rounded(precision).compareTo(rounded)==0?candidate:null;
        return new Complex(rounded.doubleValue(),0,rounded,BigDecimal.ZERO,precision,valid);
    }
    private ExactRational combineRational(Complex b,char op){
        // Direct division of integral physical inputs establishes fraction
        // provenance. Other arithmetic extends only an existing proof.
        if(rational==null&&b.rational==null){
            if(op!='/'||decimal==null||b.decimal==null||
               decimal.stripTrailingZeros().scale()>0||b.decimal.stripTrailingZeros().scale()>0)return null;
        }
        ExactRational aRat=rationalOperand(),bRat=b.rationalOperand();
        return aRat==null||bRat==null?null:aRat.combine(bRat,op);
    }
    public static Complex physicalComplex(BigDecimal real,BigDecimal imaginary,boolean es){
        return decimalPair(real,imaginary,es?ES_CONTEXT:CW_CONTEXT);
    }
    private static Complex decimalPair(BigDecimal real,BigDecimal imaginary,MathContext mc){
        BigDecimal x=real.round(mc),y=imaginary.round(mc);
        if(y.signum()==0)return decimal(x,mc);
        return new Complex(x.doubleValue(),y.doubleValue(),x,y,mc,null);
    }
    /** Existing scalar provenance remains available only for real values. */
    public BigDecimal decimalValue(){return im==0?decimal:null;}
    public BigDecimal realDecimalValue(){return decimal;}
    public BigDecimal imaginaryDecimalValue(){return imaginaryDecimal;}
    public int decimalPrecision(){return precision==null?0:precision.getPrecision();}
    public Complex withoutDecimal(){return decimal==null?this:new Complex(re,im);}
    public Complex inPhysicalPrecision(boolean es){
        if(decimal==null)return this;
        MathContext target=es?ES_CONTEXT:CW_CONTEXT;
        return precision.equals(target)?this:im==0?decimal(decimal,target,rational):decimalPair(decimal,imaginaryDecimal,target);
    }
    private BigDecimal asDecimal(){return decimal!=null?decimal:BigDecimal.valueOf(re);}
    private BigDecimal asImaginaryDecimal(){return imaginaryDecimal!=null?imaginaryDecimal:BigDecimal.valueOf(im);}
    private MathContext sharedPrecision(Complex b){
        if(!finite()||!b.finite())return null;
        return precision!=null?precision:b.precision;
    }
    public Complex add(Complex b){
        MathContext mc=sharedPrecision(b);
        if(mc==null)return new Complex(re+b.re,im+b.im);
        if(im==0&&b.im==0)return decimal(asDecimal().add(b.asDecimal(),mc),mc,combineRational(b,'+'));
        return decimalPair(asDecimal().add(b.asDecimal()),asImaginaryDecimal().add(b.asImaginaryDecimal()),mc);
    }
    public Complex sub(Complex b){
        MathContext mc=sharedPrecision(b);
        if(mc==null)return new Complex(re-b.re,im-b.im);
        if(im==0&&b.im==0)return decimal(asDecimal().subtract(b.asDecimal(),mc),mc,combineRational(b,'-'));
        return decimalPair(asDecimal().subtract(b.asDecimal()),asImaginaryDecimal().subtract(b.asImaginaryDecimal()),mc);
    }
    public Complex neg(){return decimal==null?new Complex(-re,-im):im==0?decimal(decimal.negate(),precision,rational==null?null:rational.negate()):decimalPair(decimal.negate(),imaginaryDecimal.negate(),precision);}
    public Complex mul(Complex b){
        MathContext mc=sharedPrecision(b);
        if(mc==null)return new Complex(re*b.re-im*b.im,re*b.im+im*b.re);
        if(im==0&&b.im==0)return decimal(asDecimal().multiply(b.asDecimal(),mc),mc,combineRational(b,'*'));
        BigDecimal a=asDecimal(),x=asImaginaryDecimal(),c=b.asDecimal(),y=b.asImaginaryDecimal();
        return decimalPair(a.multiply(c).subtract(x.multiply(y)),a.multiply(y).add(x.multiply(c)),mc);
    }
    public Complex scale(double s){
        if(decimal==null||!Double.isFinite(s))return new Complex(re*s,im*s);
        BigDecimal factor=BigDecimal.valueOf(s);
        return im==0?decimal(decimal.multiply(factor,precision),precision):decimalPair(decimal.multiply(factor),imaginaryDecimal.multiply(factor),precision);
    }
    public Complex div(Complex b) {
        if (b.re == 0 && b.im == 0) throw new ArithmeticException("Division by zero");
        MathContext mc=sharedPrecision(b);
        if(mc!=null){
            if(im==0&&b.im==0)return decimal(asDecimal().divide(b.asDecimal(),mc),mc,combineRational(b,'/'));
            BigDecimal a=asDecimal(),x=asImaginaryDecimal(),c=b.asDecimal(),y=b.asImaginaryDecimal();
            BigDecimal den=c.multiply(c).add(y.multiply(y));
            return decimalPair(a.multiply(c).add(x.multiply(y)).divide(den,mc),x.multiply(c).subtract(a.multiply(y)).divide(den,mc),mc);
        }
        // Scaled division avoids overflow for many large inputs.
        if (Math.abs(b.re) >= Math.abs(b.im)) {
            double r = b.im / b.re, d = b.re + b.im * r;
            return new Complex((re + im * r) / d, (im - re * r) / d);
        }
        double r = b.re / b.im, d = b.im + b.re * r;
        return new Complex((re * r + im) / d, (im * r - re) / d);
    }
    public double abs() { return Math.hypot(re, im); }
    public double arg() { return Math.atan2(im, re); }
    public BigDecimal absDecimal(){
        if(decimal==null)return BigDecimal.valueOf(abs());
        MathContext guard=new MathContext(precision.getPrecision()+16,RoundingMode.HALF_EVEN);
        return decimal.multiply(decimal).add(imaginaryDecimal.multiply(imaginaryDecimal)).sqrt(guard);
    }
    public Complex conj() { return decimal==null?new Complex(re,-im):im==0?this:decimalPair(decimal,imaginaryDecimal.negate(),precision); }
    public Complex exp() { double e = Math.exp(re); return new Complex(e * Math.cos(im), e * Math.sin(im)); }
    public Complex log() { if (abs() == 0) throw new ArithmeticException("Log of zero"); return new Complex(Math.log(abs()), arg()); }
    public Complex pow(Complex p) {
        if (re == 0 && im == 0) {
            if (p.im == 0 && p.re > 0) return ZERO;
            throw new ArithmeticException("Undefined zero power");
        }
        if(im==0&&p.im==0&&(re>0||p.re==Math.rint(p.re))){
            MathContext mc=sharedPrecision(p);
            if(mc!=null&&p.re==Math.rint(p.re)&&Math.abs(p.re)<=10000)
                return decimal(asDecimal().pow((int)p.re,mc),mc);
            return real(Math.pow(re,p.re));
        }
        return log().mul(p).exp();
    }
    public Complex sqrt() {
        if(im==0)return re>=0?(decimal==null?real(Math.sqrt(re)):decimal(decimal.sqrt(precision),precision)):
            decimal==null?new Complex(0,Math.sqrt(-re)):decimalPair(BigDecimal.ZERO,decimal.negate().sqrt(precision),precision);
        if(decimal!=null){
            MathContext guard=new MathContext(precision.getPrecision()+16,RoundingMode.HALF_EVEN);
            BigDecimal two=BigDecimal.valueOf(2),magnitude=absDecimal();
            if(decimal.signum()>=0){
                BigDecimal t=magnitude.add(decimal,guard).divide(two,guard).sqrt(guard);
                return decimalPair(t,imaginaryDecimal.divide(two.multiply(t,guard),guard),precision);
            }
            BigDecimal t=magnitude.subtract(decimal,guard).divide(two,guard).sqrt(guard);
            if(imaginaryDecimal.signum()<0)t=t.negate();
            return decimalPair(imaginaryDecimal.divide(two.multiply(t,guard),guard),t,precision);
        }
        double a=abs();
        // Avoid cancellation in the small component of a complex square root.
        // Scale by half before adding to avoid an intermediate overflow.
        if(re>=0){double t=Math.sqrt(a*.5+re*.5);return new Complex(t,im/(2*t));}
        double t=Math.copySign(Math.sqrt(a*.5-re*.5),im);
        return new Complex(im/(2*t),t);
    }
    public Complex sin() { return new Complex(Math.sin(re) * Math.cosh(im), Math.cos(re) * Math.sinh(im)); }
    public Complex cos() { return new Complex(Math.cos(re) * Math.cosh(im), -Math.sin(re) * Math.sinh(im)); }
    public Complex tan() { return sin().div(cos()); }
    public Complex asin() {
        // -i log(iz + sqrt(1-z²))
        Complex x = I.mul(this).add(ONE.sub(mul(this)).sqrt()).log();
        return new Complex(x.im, -x.re);
    }
    public Complex acos() { return real(Math.PI / 2).sub(asin()); }
    public Complex atan() {
        // (i/2) [log(1-iz) - log(1+iz)]
        Complex z = I.mul(this);
        Complex d = ONE.sub(z).log().sub(ONE.add(z).log());
        return I.mul(d).scale(0.5);
    }
    public Complex sinh() { return exp().sub(neg().exp()).scale(0.5); }
    public Complex cosh() { return exp().add(neg().exp()).scale(0.5); }
    public Complex tanh() { return sinh().div(cosh()); }
    public boolean finite() { return Double.isFinite(re) && Double.isFinite(im); }
    private static String num(double d) {
        if (Math.abs(d) < 1e-12) d = 0;
        if (d == Math.rint(d) && Math.abs(d) < 1e13) return String.format(Locale.US, "%.0f", d);
        return String.format(Locale.US, "%.10g", d);
    }
    @Override public String toString() {
        double r = Math.abs(re) < 1e-11 ? 0 : re;
        double m = Math.abs(im) < 1e-11 ? 0 : im;
        if (m == 0) return num(r);
        if (r == 0) return num(m) + "i";
        return num(r) + (m < 0 ? " - " : " + ") + num(Math.abs(m)) + "i";
    }
}
