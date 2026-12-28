package com.novacalc.app.math;
import java.math.*;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Original CW / ES documented numeric and function limits.
 * This is an explicit opt-in for device emulation, not the Advanced engine. */
public final class PhysicalRangePolicy {
    public static final double MAX=9.999999999e99,MIN=1e-99;
    private static final BigInteger INTEGER_LIMIT=BigInteger.TEN.pow(100);
    private static final java.math.BigDecimal MAX_DECIMAL=new java.math.BigDecimal("9.999999999E99");
    private static final java.math.BigDecimal MIN_DECIMAL=new java.math.BigDecimal("1E-99");
    private PhysicalRangePolicy(){}
    public static Complex checked(Complex value,int position){
        if(value.realDecimalValue()!=null){
            BigDecimal real=value.realDecimalValue(),imaginary=value.imaginaryDecimalValue();
            if(real.abs().compareTo(MAX_DECIMAL)>0||imaginary.abs().compareTo(MAX_DECIMAL)>0)
                throw new ExpressionFailureLocation.Math("Numeric overflow",position);
            boolean zeroReal=real.signum()!=0&&real.abs().compareTo(MIN_DECIMAL)<0;
            boolean zeroImaginary=imaginary.signum()!=0&&imaginary.abs().compareTo(MIN_DECIMAL)<0;
            if(zeroReal||zeroImaginary)return Complex.physicalComplex(zeroReal?BigDecimal.ZERO:real,zeroImaginary?BigDecimal.ZERO:imaginary,value.decimalPrecision()==15);
            return value;
        }
        if(!value.finite()||Math.abs(value.re)>MAX||Math.abs(value.im)>MAX)
            throw new ExpressionFailureLocation.Math("Numeric overflow",position);
        double r=Math.abs(value.re)<MIN?0:value.re,i=Math.abs(value.im)<MIN?0:value.im;
        return r==value.re&&i==value.im?value:new Complex(r,i);
    }
    /** Exact published internal constants of the two target models. */
    public static Complex pi(boolean es){return Complex.physicalDecimal(new java.math.BigDecimal(es?"3.14159265358980":"3.1415926535897932384626"),es);}
    public static Complex e(boolean es){return Complex.physicalDecimal(new java.math.BigDecimal(es?"2.71828182845904":"2.7182818284590452353602"),es);}
    public static double trigLimit(Expression.Angle angle){return switch(angle){case DEG->9e9;case RAD->157079632.7;case GRAD->1e10;};}
    public static void requireTrig(double value,Expression.Angle angle,int position){
        if(Math.abs(value)>=trigLimit(angle))throw new ExpressionFailureLocation.Math("Angle outside function range",position);
    }
    public static void requireTrig(Complex value,Expression.Angle angle,int position){
        bound(decimal(value).abs().compareTo(BigDecimal.valueOf(trigLimit(angle)))<0,"Angle outside function range",position);
    }
    private static void bound(boolean ok,String message,int position){if(!ok)throw new ExpressionFailureLocation.Math(message,position);}
    private static BigDecimal decimal(Complex v){return v.decimalValue()!=null?v.decimalValue():BigDecimal.valueOf(v.re);}
    private static MathContext context(boolean es){return new MathContext(es?15:23,RoundingMode.HALF_UP);}
    static boolean whole(Complex v){return v.im==0&&v.re==Math.rint(v.re)&&(v.decimalValue()==null||v.decimalValue().stripTrailingZeros().scale()<=0);}
    private static Complex transcendental(BigDecimal value,boolean es,int position){
        return checked(Complex.physicalDecimal(value,es),position);
    }
    private static Complex exponential(BigDecimal exponent,boolean es,int position){
        try{return transcendental(PhysicalDecimalTranscendentals.exp(exponent,PhysicalDecimalTranscendentals.guard(es)),es,position);}
        catch(ArithmeticException error){throw new ExpressionFailureLocation.Math(error.getMessage(),position);}
    }
    private static Complex positivePower(BigDecimal base,Complex exponent,boolean es,int position){
        if(base.compareTo(BigDecimal.ONE)==0)return Complex.physicalDecimal(BigDecimal.ONE,es);
        if(whole(exponent)&&decimal(exponent).abs().compareTo(BigDecimal.valueOf(10000))<=0){
            int n=decimal(exponent).intValueExact();
            // BigDecimal.pow with a negative integer can miss the correctly
            // rounded reciprocal by an ulp at the requested precision.
            // Use a wider guard context and round only the final value.
            MathContext target=context(es);
            BigDecimal value=n==-1?BigDecimal.ONE.divide(base,target):
                base.pow(n,new MathContext(target.getPrecision()+16,RoundingMode.HALF_UP));
            return checked(Complex.physicalDecimal(value,es),position);
        }
        MathContext mc=PhysicalDecimalTranscendentals.guard(es);
        BigDecimal magnitude=PhysicalDecimalTranscendentals.log(base,mc).multiply(decimal(exponent),mc);
        return exponential(magnitude,es,position);
    }
    /** Use a source-proven ratio first, then an exact terminating decimal,
     * then only the prior bounded reconstruction that independently agrees
     * with the active device's stored rounded value. */
    private static Complex.ExactRational oddDenominator(Complex v,boolean es){
        Complex.ExactRational known=v.provenRational();
        if(known!=null)return known.denominator().testBit(0)?known:null;
        Complex.ExactRational decimal=Complex.decimalRational(decimal(v));
        if(decimal!=null&&decimal.denominator().testBit(0))return decimal;
        FractionMath.Rational q=FractionMath.approximate(v.re);
        if(q==null||(q.denominator&1)==0)return null;
        boolean matches=((double)q.numerator/q.denominator)==v.re;
        if(v.decimalValue()!=null){
            BigDecimal rounded=BigDecimal.valueOf(q.numerator).divide(BigDecimal.valueOf(q.denominator),context(es));
            matches=rounded.compareTo(v.decimalValue())==0;
        }
        return matches?Complex.ExactRational.reduce(BigInteger.valueOf(q.numerator),BigInteger.valueOf(q.denominator)):null;
    }
    private static Complex.ExactRational oddNumerator(Complex v,boolean es){
        Complex.ExactRational known=v.provenRational();
        if(known!=null)return known.numerator().testBit(0)?known:null;
        Complex.ExactRational decimal=Complex.decimalRational(decimal(v));
        if(decimal!=null&&decimal.numerator().testBit(0))return decimal;
        FractionMath.Rational q=FractionMath.approximate(v.re);
        if(q==null||(q.numerator&1)==0)return null;
        boolean matches=((double)q.numerator/q.denominator)==v.re;
        if(v.decimalValue()!=null)
            matches=BigDecimal.valueOf(q.numerator).divide(BigDecimal.valueOf(q.denominator),context(es)).compareTo(v.decimalValue())==0;
        return matches?Complex.ExactRational.reduce(BigInteger.valueOf(q.numerator),BigInteger.valueOf(q.denominator)):null;
    }
    /** Exact signed-integer parity and bounded rational recognition prevent
     * a binary64-rounded decimal-neighbor exponent from masquerading as integer. */
    public static Complex power(Complex a,Complex b,boolean realOnly,int position){return power(a,b,realOnly,position,false);}
    public static Complex power(Complex a,Complex b,boolean realOnly,int position,boolean esPhysical){
        if(!realOnly&&(a.im!=0||b.im!=0)){
            if(esPhysical)bound(b.im==0&&whole(b)&&(b.re==2||b.re==3||b.re==-1),"Complex power not supported",position);
            if(b.im==0&&whole(b)){
                bound(Math.abs(b.re)<1e10,"Complex exponent outside range",position);
                long exponent=(long)b.re;
                Complex base=exponent<0?checked(Complex.ONE.div(a),position):a,result=Complex.ONE;
                long magnitude=Math.abs(exponent);
                while(magnitude>0){
                    if((magnitude&1L)!=0)result=checked(result.mul(base),position);
                    magnitude>>=1;
                    if(magnitude>0)base=checked(base.mul(base),position);
                }
                return result;
            }
            return checked(a.pow(b),position);
        }
        if(a.im==0&&b.im==0){
            BigDecimal base=decimal(a);
            if(base.signum()==0){bound(decimal(b).signum()>0,"Undefined zero power",position);return Complex.ZERO;}
            if(base.signum()>0)return positivePower(base,b,esPhysical,position);
            if(whole(b)){
                boolean odd=decimal(b).toBigIntegerExact().testBit(0);
                Complex magnitude=positivePower(base.abs(),b,esPhysical,position);
                return odd?magnitude.neg():magnitude;
            }
            if(realOnly){
                Complex.ExactRational q=oddDenominator(b,esPhysical);
                bound(q!=null,"Negative base requires odd rational denominator",position);
                Complex magnitude=positivePower(base.abs(),b,esPhysical,position);
                return q.numerator().testBit(0)?magnitude.neg():magnitude;
            }
            return checked(a.log().mul(b).exp(),position);
        }
        return checked(a.pow(b),position);
    }
    private static Complex quarterAngle(int halves,Expression.Angle angle,boolean es){
        BigDecimal quarter=angle==Expression.Angle.DEG?BigDecimal.valueOf(90):angle==Expression.Angle.GRAD?BigDecimal.valueOf(100):pi(es).decimalValue().divide(BigDecimal.valueOf(2));
        return Complex.physicalDecimal(quarter.multiply(BigDecimal.valueOf(halves)).divide(BigDecimal.valueOf(2)),es);
    }
    public static Complex convertAngle(Complex value,Expression.Angle from,Expression.Angle to,boolean es,int position){
        if(from==to)return checked(value,position);
        MathContext mc=new MathContext(context(es).getPrecision()+8,RoundingMode.HALF_UP);
        BigDecimal pi=pi(es).decimalValue(),x=decimal(value);
        BigDecimal fromTurn=from==Expression.Angle.DEG?BigDecimal.valueOf(360):from==Expression.Angle.GRAD?BigDecimal.valueOf(400):pi.multiply(BigDecimal.valueOf(2));
        BigDecimal toTurn=to==Expression.Angle.DEG?BigDecimal.valueOf(360):to==Expression.Angle.GRAD?BigDecimal.valueOf(400):pi.multiply(BigDecimal.valueOf(2));
        return checked(Complex.physicalDecimal(x.multiply(toTurn).divide(fromTurn,mc),es),position);
    }
    private static BigDecimal fromRadians(BigDecimal x,Expression.Angle angle,MathContext mc){
        if(angle==Expression.Angle.RAD)return x;
        return x.multiply(BigDecimal.valueOf(angle==Expression.Angle.DEG?180:200),mc).divide(PhysicalDecimalTranscendentals.pi(),mc);
    }
    private static BigDecimal specialSine(int step,MathContext guard){
        int s=Math.floorMod(step,24),sign=s>12?-1:1,ref=s%12;
        if(ref>6)ref=12-ref;
        BigDecimal sqrt2=BigDecimal.valueOf(2).sqrt(guard),sqrt3=BigDecimal.valueOf(3).sqrt(guard),sqrt6=BigDecimal.valueOf(6).sqrt(guard);
        BigDecimal v=switch(ref){
            case 0->BigDecimal.ZERO;
            case 1->sqrt6.subtract(sqrt2).divide(BigDecimal.valueOf(4),guard);
            case 2->new BigDecimal(".5");
            case 3->sqrt2.divide(BigDecimal.valueOf(2),guard);
            case 4->sqrt3.divide(BigDecimal.valueOf(2),guard);
            case 5->sqrt6.add(sqrt2).divide(BigDecimal.valueOf(4),guard);
            default->BigDecimal.ONE;
        };
        return sign<0?v.negate():v;
    }
    /** Exact common 15-degree multiples, including corresponding rounded
     * model-pi fractions. No tolerance is used to snap nearby arguments. */
    private static BigDecimal specialAngle(String name,Complex angle,BigDecimal quarter,boolean es,int position){
        BigDecimal input=decimal(angle),six=BigDecimal.valueOf(6);
        BigDecimal steps=input.multiply(six).divide(quarter,0,RoundingMode.HALF_UP);
        BigDecimal known=quarter.multiply(steps).divide(six,context(es));
        if(known.compareTo(input)!=0)return null;
        int step=steps.remainder(BigDecimal.valueOf(24)).intValueExact();
        MathContext guard=new MathContext(context(es).getPrecision()+12,RoundingMode.HALF_UP);
        BigDecimal sin=specialSine(step,guard),cos=specialSine(step+6,guard),value;
        if(name.equals("tan")){
            bound(cos.signum()!=0,"Undefined tangent",position);value=sin.divide(cos,guard);
        }else value=name.equals("sin")?sin:cos;
        return value;
    }
    /** Guarded trigonometric kernel shared with Rec. Range-check and round
     * the actual scalar/coordinate result at the call boundary, not an
     * intermediate tiny sine that a large radius can bring back into range. */
    static BigDecimal trigDecimal(String name,Complex a,Expression.Angle angle,boolean es,int position){
        requireTrig(a,angle,position);
        BigDecimal quarter=angle==Expression.Angle.DEG?BigDecimal.valueOf(90):
            angle==Expression.Angle.GRAD?BigDecimal.valueOf(100):pi(es).decimalValue().divide(BigDecimal.valueOf(2));
        BigDecimal special=specialAngle(name,a,quarter,es,position);
        if(special!=null)return special;
        BigDecimal remainder=decimal(a).remainder(quarter.multiply(BigDecimal.valueOf(4)));
        BigDecimal nearest=remainder.divide(quarter,0,RoundingMode.HALF_UP);
        int n=Math.floorMod(nearest.intValueExact(),4);
        BigDecimal distance=remainder.subtract(quarter.multiply(nearest));
        MathContext mc=PhysicalDecimalTranscendentals.guard(es);
        BigDecimal radians=angle==Expression.Angle.RAD?distance:
            distance.multiply(PhysicalDecimalTranscendentals.pi(),mc).divide(BigDecimal.valueOf(angle==Expression.Angle.DEG?180:200),mc);
        BigDecimal sn=PhysicalDecimalTranscendentals.sine(radians,mc),cs=PhysicalDecimalTranscendentals.cosine(radians,mc);
        if(name.equals("tan")){
            if((n&1)!=0){bound(sn.signum()!=0,"Undefined tangent",position);return cs.negate().divide(sn,mc);}
            return sn.divide(cs,mc);
        }
        return name.equals("sin")?switch(n){case 0->sn;case 1->cs;case 2->sn.negate();default->cs.negate();}:
            switch(n){case 0->cs;case 1->sn.negate();case 2->cs.negate();default->sn;};
    }
    private static Complex cubeRoot(BigDecimal x,boolean es,int position){
        if(x.signum()==0)return Complex.ZERO;
        MathContext guard=new MathContext(context(es).getPrecision()+12,RoundingMode.HALF_UP);
        BigDecimal a=x.abs(),root=BigDecimal.valueOf(Math.cbrt(a.doubleValue()));
        for(int i=0;i<5;i++)root=root.multiply(BigDecimal.valueOf(2),guard).add(a.divide(root.multiply(root,guard),guard),guard).divide(BigDecimal.valueOf(3),guard);
        return checked(Complex.physicalDecimal(x.signum()<0?root.negate():root,es),position);
    }
    public static Complex call(String raw,Complex a,Complex b,Expression.Angle angle,
            Map<String,Complex> variables,Map<String,String> definitions,boolean realOnly,int position){
        return call(raw,a,b,angle,variables,definitions,realOnly,position,false);
    }
    public static Complex call(String raw,Complex a,Complex b,Expression.Angle angle,
            Map<String,Complex> variables,Map<String,String> definitions,boolean realOnly,int position,boolean esPhysical){
        String name=raw.toLowerCase(Locale.ROOT);
        if(b==null){
            BigDecimal real=a.realDecimalValue()!=null?a.realDecimalValue():BigDecimal.valueOf(a.re);
            BigDecimal imaginary=a.imaginaryDecimalValue()!=null?a.imaginaryDecimalValue():BigDecimal.valueOf(a.im);
            switch(name){
                case "re":return transcendental(real,esPhysical,position);
                case "im":return transcendental(imaginary,esPhysical,position);
                case "conj":return checked(Complex.physicalComplex(real,imaginary.negate(),esPhysical),position);
                case "arg":return PhysicalCoordinateMath.argument(real,imaginary,angle,esPhysical,position);
                case "abs":if(a.im!=0)return transcendental(a.absDecimal(),esPhysical,position);break;
                default:break;
            }
        }
        if(b!=null&&a.im==0&&b.im==0){
            double x=a.re,y=b.re;
            if(name.equals("ranint")){
                bound(whole(a)&&whole(b)&&x<y&&Math.abs(x)<1e10&&Math.abs(y)<1e10&&y-x<1e10,"RanInt limits",position);
                return Complex.physicalDecimal(BigDecimal.valueOf(ThreadLocalRandom.current().nextLong((long)x,(long)y+1)),esPhysical);
            }
            if(name.equals("npr")||name.equals("ncr")){
                bound(whole(a)&&whole(b)&&x>=0&&x<1e10&&y>=0&&y<=x,"Permutation/combination limits",position);
                long n=(long)x,r=(long)y,k=name.equals("ncr")?Math.min(r,n-r):r;
                BigInteger product=BigInteger.ONE,answer=BigInteger.ONE;
                for(long j=1;j<=k;j++){
                    BigInteger term=BigInteger.valueOf(n-j+1);
                    product=product.multiply(term);
                    bound(product.compareTo(INTEGER_LIMIT)<0,"Permutation/combination overflow",position);
                    answer=answer.multiply(term);if(name.equals("ncr"))answer=answer.divide(BigInteger.valueOf(j));
                }
                return checked(Complex.physicalDecimal(new java.math.BigDecimal(answer),esPhysical),position);
            }
            if(name.equals("log")||name.equals("logab")||name.equals("logb")){
                BigDecimal base=decimal(name.equals("logb")?b:a),value=decimal(name.equals("logb")?a:b);
                bound(base.signum()>0&&base.compareTo(BigDecimal.ONE)!=0&&value.signum()>0,"Logarithm domain",position);
                MathContext mc=PhysicalDecimalTranscendentals.guard(esPhysical);
                return transcendental(PhysicalDecimalTranscendentals.log(value,mc).divide(PhysicalDecimalTranscendentals.log(base,mc),mc),esPhysical,position);
            }
            if(name.equals("pow"))return power(a,b,realOnly,position,esPhysical);
            if(name.equals("root")||name.equals("nroot")){
                Complex radicand=name.equals("root")?a:b,index=name.equals("root")?b:a;
                bound(decimal(index).signum()!=0,"Zero root index",position);
                if(whole(index)&&decimal(index).compareTo(BigDecimal.valueOf(3))==0)return cubeRoot(decimal(radicand),esPhysical,position);
                Complex exponent=Complex.physicalDecimal(BigDecimal.ONE.divide(decimal(index),context(esPhysical)),esPhysical);
                if(realOnly&&decimal(radicand).signum()<0){
                    Complex.ExactRational q=oddNumerator(index,esPhysical);
                    bound(q!=null,"Negative radicand requires odd rational numerator",position);
                    Complex magnitude=positivePower(decimal(radicand).abs(),exponent,esPhysical,position);
                    return q.denominator().testBit(0)?magnitude.neg():magnitude;
                }
                return power(radicand,exponent,realOnly,position,esPhysical);
            }
        }
        if(b==null&&a.im==0){
            double x=a.re,z=Math.abs(x);
            switch(name){
                case "sin","cos","tan":return transcendental(trigDecimal(name,a,angle,esPhysical,position),esPhysical,position);
                case "asin","acos":{
                    BigDecimal value=decimal(a),abs=value.abs();
                    if(realOnly||abs.compareTo(BigDecimal.ONE)<=0){
                        bound(abs.compareTo(BigDecimal.ONE)<=0,"Inverse trigonometric domain",position);
                        if(value.signum()==0)return name.equals("asin")?Complex.ZERO:quarterAngle(2,angle,esPhysical);
                        if(abs.compareTo(BigDecimal.ONE)==0){
                            if(name.equals("asin"))return quarterAngle(value.signum()*2,angle,esPhysical);
                            return value.signum()>0?Complex.ZERO:quarterAngle(4,angle,esPhysical);
                        }
                        MathContext mc=PhysicalDecimalTranscendentals.guard(esPhysical);
                        BigDecimal radians=name.equals("asin")?PhysicalDecimalTranscendentals.asin(value,mc):PhysicalDecimalTranscendentals.acos(value,mc);
                        return transcendental(fromRadians(radians,angle,mc),esPhysical,position);
                    }
                    break;
                }
                case "atan":
                    if(decimal(a).abs().compareTo(BigDecimal.ONE)==0)return quarterAngle(decimal(a).signum(),angle,esPhysical);
                    MathContext atanContext=PhysicalDecimalTranscendentals.guard(esPhysical);
                    return transcendental(fromRadians(PhysicalDecimalTranscendentals.atan(decimal(a),atanContext),angle,atanContext),esPhysical,position);
                case "ln","log","logtwo":{
                    if(realOnly||decimal(a).signum()>0){
                        bound(decimal(a).signum()>0,"Logarithm domain",position);
                        MathContext mc=PhysicalDecimalTranscendentals.guard(esPhysical);
                        BigDecimal log=PhysicalDecimalTranscendentals.log(decimal(a),mc);
                        if(name.equals("log"))log=log.divide(PhysicalDecimalTranscendentals.ln10(),mc);else if(name.equals("logtwo"))log=log.divide(PhysicalDecimalTranscendentals.ln2(),mc);
                        return transcendental(log,esPhysical,position);
                    }break;
                }
                case "cbrt":return cubeRoot(decimal(a),esPhysical,position);
                case "angledeg":return convertAngle(a,Expression.Angle.DEG,angle,esPhysical,position);
                case "anglerad":return convertAngle(a,Expression.Angle.RAD,angle,esPhysical,position);
                case "anglegrad":return convertAngle(a,Expression.Angle.GRAD,angle,esPhysical,position);
                case "sinh","cosh":{
                    bound(decimal(a).abs().compareTo(new BigDecimal("230.2585092"))<=0,"Hyperbolic function range",position);
                    MathContext mc=PhysicalDecimalTranscendentals.guard(esPhysical);
                    return transcendental(name.equals("sinh")?PhysicalDecimalTranscendentals.sinh(decimal(a),mc):PhysicalDecimalTranscendentals.cosh(decimal(a),mc),esPhysical,position);
                }
                case "tanh":return transcendental(PhysicalDecimalTranscendentals.tanh(decimal(a),PhysicalDecimalTranscendentals.guard(esPhysical)),esPhysical,position);
                case "asinh":{
                    bound(decimal(a).abs().compareTo(new BigDecimal("4.999999999E99"))<=0,"Inverse hyperbolic function range",position);
                    return transcendental(PhysicalDecimalTranscendentals.asinh(decimal(a),PhysicalDecimalTranscendentals.guard(esPhysical)),esPhysical,position);
                }
                case "acosh":
                    if(realOnly||decimal(a).compareTo(BigDecimal.ONE)>=0){
                        bound(decimal(a).compareTo(BigDecimal.ONE)>=0&&decimal(a).compareTo(new BigDecimal("4.999999999E99"))<=0,"Inverse hyperbolic function range",position);
                        return transcendental(PhysicalDecimalTranscendentals.acosh(decimal(a),PhysicalDecimalTranscendentals.guard(esPhysical)),esPhysical,position);
                    }
                    break;
                case "atanh":
                    if(realOnly||z<1){
                        bound(decimal(a).abs().compareTo(new BigDecimal(".9999999999"))<=0,"Inverse hyperbolic function range",position);
                        return transcendental(PhysicalDecimalTranscendentals.atanh(decimal(a),PhysicalDecimalTranscendentals.guard(esPhysical)),esPhysical,position);
                    }
                    break;
                case "pow10":
                    bound(decimal(a).compareTo(new BigDecimal("99.99999999"))<=0,"10^x function range",position);
                    return positivePower(BigDecimal.TEN,a,esPhysical,position);
                case "exp":bound(decimal(a).compareTo(new BigDecimal("230.2585092"))<=0,"Exponential function range",position);
                    if(x==1&&(a.decimalValue()==null||a.decimalValue().compareTo(java.math.BigDecimal.ONE)==0))return e(esPhysical);
                    return exponential(decimal(a),esPhysical,position);
                case "abs":if(a.decimalValue()!=null)return a.re<0?a.neg():a;break;
                case "fact":{
                    bound(x>=0&&x<=69&&x==Math.rint(x)&&
                        (a.decimalValue()==null||a.decimalValue().stripTrailingZeros().scale()<=0),"Factorial range",position);
                    BigInteger value=BigInteger.ONE;for(int i=2;i<=(int)x;i++)value=value.multiply(BigInteger.valueOf(i));
                    return checked(Complex.physicalDecimal(new java.math.BigDecimal(value),esPhysical),position);
                }
                default:break;
            }
        }
        return checked(Expression.evalCall(raw,a,b,angle,variables,definitions),position);
    }
}
