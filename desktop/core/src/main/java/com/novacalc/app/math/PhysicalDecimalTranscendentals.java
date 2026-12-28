package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Guarded, real-decimal elementary functions for the physical 15/23 digit
 * arithmetic model. A single rounding occurs on return to Complex. These
 * are mathematical approximations, not a claim to reproduce a proprietary
 * calculator's transcendental algorithms or particular last-digit errors.
 */
final class PhysicalDecimalTranscendentals {
    private static final BigDecimal ONE=BigDecimal.ONE,TWO=BigDecimal.valueOf(2);
    private static final BigDecimal HALF=new BigDecimal(".5");
    private static final BigDecimal PI=new BigDecimal("3.141592653589793238462643383279502884197169399375105820974944592307816406286");
    private static final BigDecimal LN10=new BigDecimal("2.302585092994045684017991454684364207601101488628772976033327900967572609677");
    private static final BigDecimal LN2=new BigDecimal("0.6931471805599453094172321214581765680755001343602552541206800094933936219697");
    private PhysicalDecimalTranscendentals(){}
    static MathContext guard(boolean es){return new MathContext((es?15:23)+16,RoundingMode.HALF_EVEN);}
    static BigDecimal ln2(){return LN2;}
    static BigDecimal ln10(){return LN10;}

    /** Logarithm of (1+delta), with no loss of small nonzero delta. */
    static BigDecimal log1p(BigDecimal delta,MathContext mc){
        if(delta.compareTo(ONE.negate())<=0)throw new ArithmeticException("Logarithm domain");
        if(delta.signum()==0)return BigDecimal.ZERO;
        if(delta.abs().compareTo(HALF)<=0){
            BigDecimal z=delta.divide(TWO.add(delta,mc),mc);
            return logFromRatio(z,mc);
        }
        return log(ONE.add(delta,mc),mc);
    }
    private static BigDecimal logFromRatio(BigDecimal z,MathContext mc){
        if(z.signum()==0)return BigDecimal.ZERO;
        BigDecimal square=z.multiply(z,mc),term=z,sum=z;
        for(int k=3;k<=4095;k+=2){
            term=term.multiply(square,mc);
            BigDecimal next=sum.add(term.divide(BigDecimal.valueOf(k),mc),mc);
            if(next.compareTo(sum)==0)return next.multiply(TWO,mc);
            sum=next;
        }
        throw new ArithmeticException("Log series did not converge");
    }
    static BigDecimal log(BigDecimal x,MathContext mc){
        if(x.signum()<=0)throw new ArithmeticException("Logarithm domain");
        if(x.compareTo(ONE)==0)return BigDecimal.ZERO;
        BigDecimal delta=x.subtract(ONE);
        if(delta.abs().compareTo(HALF)<=0)return log1p(delta,mc);
        int exponent=x.precision()-x.scale()-1;
        BigDecimal mantissa=x.scaleByPowerOfTen(-exponent);
        // Four square roots map [1,10) to [1,1.155); the atanh series
        // then converges rapidly with ample digits for 15/23-digit rounding.
        for(int i=0;i<4;i++)mantissa=mantissa.sqrt(mc);
        BigDecimal logMantissa=log1p(mantissa.subtract(ONE),mc).multiply(BigDecimal.valueOf(16),mc);
        return logMantissa.add(LN10.multiply(BigDecimal.valueOf(exponent),mc),mc);
    }

    /** Standalone expm1 captures tiny values even below the ULP of unity. */
    static BigDecimal expm1Small(BigDecimal x,MathContext mc){
        if(x.signum()==0)return BigDecimal.ZERO;
        BigDecimal term=x,sum=x;
        for(int n=2;n<=4096;n++){
            term=term.multiply(x,mc).divide(BigDecimal.valueOf(n),mc);
            BigDecimal next=sum.add(term,mc);
            if(next.compareTo(sum)==0)return next;
            sum=next;
        }
        throw new ArithmeticException("Exponential series did not converge");
    }
    static BigDecimal exp(BigDecimal exponent,MathContext mc){
        if(exponent.signum()==0)return ONE;
        // Outside the displayed physical range: short-circuit instead of
        // converting a huge exponent to an int or allocating an enormous number.
        if(exponent.compareTo(BigDecimal.valueOf(250))>0)throw new ArithmeticException("Numeric overflow");
        if(exponent.compareTo(BigDecimal.valueOf(-250))<0)return BigDecimal.ZERO;
        if(exponent.abs().compareTo(HALF)<=0)return ONE.add(expm1Small(exponent,mc),mc);
        int decade=exponent.divide(LN10,0,RoundingMode.FLOOR).intValueExact();
        BigDecimal remainder=exponent.subtract(LN10.multiply(BigDecimal.valueOf(decade),mc),mc);
        BigDecimal y=remainder.divide(BigDecimal.valueOf(16),mc);
        BigDecimal e=ONE.add(expm1Small(y,mc),mc);
        for(int i=0;i<4;i++)e=e.multiply(e,mc);
        return e.scaleByPowerOfTen(decade);
    }

    /** Small-argument series avoid a false zero in sinh and a lost
     * cosh increment from subtracting two rounded exponentials. */
    private static BigDecimal hyperbolicSmall(BigDecimal x,boolean cosine,MathContext mc){
        BigDecimal square=x.multiply(x,mc);
        BigDecimal term=cosine?ONE:x,sum=term;
        int k=cosine?0:1;
        for(int i=0;i<2048;i++){
            term=term.multiply(square,mc).divide(BigDecimal.valueOf((long)(k+1)*(k+2)),mc);
            BigDecimal next=sum.add(term,mc);
            if(next.compareTo(sum)==0)return next;
            sum=next;k+=2;
        }
        throw new ArithmeticException("Hyperbolic series did not converge");
    }
    static BigDecimal sinh(BigDecimal x,MathContext mc){
        if(x.abs().compareTo(HALF)<=0)return hyperbolicSmall(x,false,mc);
        BigDecimal p=exp(x.abs(),mc),q=ONE.divide(p,mc);
        BigDecimal value=p.subtract(q,mc).divide(TWO,mc);
        return x.signum()<0?value.negate():value;
    }
    static BigDecimal cosh(BigDecimal x,MathContext mc){
        if(x.abs().compareTo(HALF)<=0)return hyperbolicSmall(x,true,mc);
        BigDecimal p=exp(x.abs(),mc);
        return p.add(ONE.divide(p,mc),mc).divide(TWO,mc);
    }
    static BigDecimal tanh(BigDecimal x,MathContext mc){
        if(x.abs().compareTo(HALF)<=0)return sinh(x,mc).divide(cosh(x,mc),mc);
        // exp(-2|x|) only approaches zero: no unnecessary finite-range error
        // for a valid very large tanh operand.
        BigDecimal p=exp(x.abs().multiply(TWO,mc).negate(),mc);
        BigDecimal value=ONE.subtract(p,mc).divide(ONE.add(p,mc),mc);
        return x.signum()<0?value.negate():value;
    }
    static BigDecimal asinh(BigDecimal x,MathContext mc){
        BigDecimal z=x.abs(),square=z.multiply(z,mc);
        BigDecimal delta=z.add(square.divide(ONE.add(ONE.add(square,mc).sqrt(mc),mc),mc),mc);
        BigDecimal value=log1p(delta,mc);
        return x.signum()<0?value.negate():value;
    }
    static BigDecimal acosh(BigDecimal x,MathContext mc){
        BigDecimal delta=x.subtract(ONE);
        if(delta.signum()<0)throw new ArithmeticException("Inverse hyperbolic domain");
        return log1p(delta.add(delta.multiply(TWO.add(delta,mc),mc).sqrt(mc),mc),mc);
    }
    static BigDecimal atanh(BigDecimal x,MathContext mc){
        BigDecimal z=x.abs();
        if(z.compareTo(ONE)>=0)throw new ArithmeticException("Inverse hyperbolic domain");
        BigDecimal value=log1p(TWO.multiply(z,mc).divide(ONE.subtract(z),mc),mc).divide(TWO,mc);
        return x.signum()<0?value.negate():value;
    }

    static BigDecimal pi(){return PI;}
    static BigDecimal halfPi(){return PI.divide(TWO);}
    /** Argument already reduced to the nearest quadrant's [-pi/4,pi/4]. */
    static BigDecimal sine(BigDecimal x,MathContext mc){return trigSmall(x,false,mc);}
    static BigDecimal cosine(BigDecimal x,MathContext mc){return trigSmall(x,true,mc);}
    private static BigDecimal trigSmall(BigDecimal x,boolean cosine,MathContext mc){
        BigDecimal square=x.multiply(x,mc).negate(),term=cosine?ONE:x,sum=term;
        int k=cosine?0:1;
        for(int i=0;i<2048;i++){
            term=term.multiply(square,mc).divide(BigDecimal.valueOf((long)(k+1)*(k+2)),mc);
            BigDecimal next=sum.add(term,mc);
            if(next.compareTo(sum)==0)return next;
            sum=next;k+=2;
        }
        throw new ArithmeticException("Trigonometric series did not converge");
    }
    static BigDecimal atan(BigDecimal x,MathContext mc){
        if(x.signum()==0)return BigDecimal.ZERO;
        BigDecimal z=x.abs();boolean reciprocal=z.compareTo(ONE)>0;
        if(reciprocal)z=ONE.divide(z,mc);
        // atan(z)=2*atan(z/(1+sqrt(1+z*z))). Four half-angle
        // reductions make the alternating power series rapidly convergent.
        for(int i=0;i<4;i++)z=z.divide(ONE.add(ONE.add(z.multiply(z,mc),mc).sqrt(mc),mc),mc);
        BigDecimal square=z.multiply(z,mc).negate(),term=z,sum=z;
        for(int k=3;k<=4095;k+=2){
            term=term.multiply(square,mc);
            BigDecimal next=sum.add(term.divide(BigDecimal.valueOf(k),mc),mc);
            if(next.compareTo(sum)==0){
                BigDecimal value=next.multiply(BigDecimal.valueOf(16),mc);
                if(reciprocal)value=halfPi().subtract(value,mc);
                return x.signum()<0?value.negate():value;
            }
            sum=next;
        }
        throw new ArithmeticException("Inverse trigonometric series did not converge");
    }
    static BigDecimal asin(BigDecimal x,MathContext mc){
        BigDecimal a=x.abs();
        if(a.compareTo(ONE)>0)throw new ArithmeticException("Inverse trigonometric domain");
        if(a.compareTo(ONE)==0)return x.signum()<0?halfPi().negate():halfPi();
        BigDecimal orthogonal=ONE.subtract(a).multiply(ONE.add(a),mc).sqrt(mc);
        BigDecimal value=atan(a.divide(orthogonal,mc),mc);
        return x.signum()<0?value.negate():value;
    }
    static BigDecimal acos(BigDecimal x,MathContext mc){
        BigDecimal a=x.abs();
        if(a.compareTo(ONE)>0)throw new ArithmeticException("Inverse trigonometric domain");
        if(a.signum()==0)return halfPi();
        BigDecimal orthogonal=ONE.subtract(a).multiply(ONE.add(a),mc).sqrt(mc);
        BigDecimal value=atan(orthogonal.divide(a,mc),mc);
        return x.signum()<0?PI.subtract(value,mc):value;
    }
}
