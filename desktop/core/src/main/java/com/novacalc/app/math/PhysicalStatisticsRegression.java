package com.novacalc.app.math;
import java.math.*;

/** Weighted physical STAT regression in anchored coordinates.  The displayed
 * coefficients are expanded from the fit, never reused as working estimates.
 * Transcendental transforms use binary64 log/exp, with decimal relative
 * arguments to retain variation that would be lost by converting raw data. */
final class PhysicalStatisticsRegression {
    private static final MathContext MC=new MathContext(48,RoundingMode.HALF_UP);
    private static final BigDecimal ZERO=BigDecimal.ZERO, ONE=BigDecimal.ONE, TWO=BigDecimal.valueOf(2), FOUR=BigDecimal.valueOf(4);
    final String type;
    final BigDecimal anchorX,anchorY,a,b,c;
    final double correlation;
    private boolean logX(){return type.equals("LOG")||type.equals("POWER");}
    private boolean logY(){return type.equals("EXP")||type.equals("ABX")||type.equals("POWER");}
    private boolean inverseX(){return type.equals("INVERSE");}
    private boolean quadratic(){return type.equals("QUADRATIC");}
    PhysicalStatisticsRegression(String type,BigDecimal[] x,BigDecimal[] y,double[] weights) {
        this.type=type;
        if(x.length<(quadratic()?3:2))throw new IllegalArgumentException("Insufficient independent data rows");
        anchorX=x[0];anchorY=y[0];
        BigDecimal[] sx={ZERO,ZERO,ZERO,ZERO,ZERO},sy={ZERO,ZERO,ZERO};
        BigDecimal yy=ZERO;
        for(int i=0;i<x.length;i++){
            BigDecimal w=BigDecimal.valueOf((long)weights[i]),u=transformX(x[i]),v=transformY(y[i]);
            BigDecimal power=w;
            for(int k=0;k<sx.length;k++){
                sx[k]=sx[k].add(power);
                if(k<sy.length)sy[k]=sy[k].add(power.multiply(v));
                power=power.multiply(u);
            }
            yy=yy.add(w.multiply(v).multiply(v));
        }
        BigDecimal n=sx[0],xx=n.multiply(sx[2]).subtract(sx[1].pow(2));
        BigDecimal cov=n.multiply(sy[1]).subtract(sx[1].multiply(sy[0]));
        BigDecimal vy=n.multiply(yy).subtract(sy[0].pow(2));
        if(xx.signum()<=0)throw new IllegalArgumentException("Regression coefficients are not unique");
        correlation=vy.signum()<=0?Double.NaN:Math.max(-1,Math.min(1,cov.divide(xx.multiply(vy).sqrt(MC),MC).doubleValue()));
        if(quadratic()){
            BigDecimal[][] normal={{sx[0],sx[1],sx[2]},{sx[1],sx[2],sx[3]},{sx[2],sx[3],sx[4]}};
            var fit=EquationMath.solveDecimal(normal,sy);
            if(fit.type()!=EquationMath.Solution.Type.UNIQUE)throw new IllegalArgumentException("Regression coefficients are not unique");
            a=fit.values()[0];b=fit.values()[1];c=fit.values()[2];
        }else{
            b=cov.divide(xx,MC);
            a=sy[0].multiply(xx).subtract(cov.multiply(sx[1])).divide(n.multiply(xx),MC);
            c=ZERO;
        }
    }
    private static BigDecimal relativeLog(BigDecimal x,BigDecimal anchor){
        if(x.signum()<=0||anchor.signum()<=0)throw new IllegalArgumentException("Logarithm data must be positive");
        BigDecimal d=x.subtract(anchor).divide(anchor,MC);
        double delta=d.doubleValue();
        double value=Math.abs(delta)<=.5?Math.log1p(delta):Math.log(x.doubleValue())-Math.log(anchor.doubleValue());
        return BigDecimal.valueOf(value);
    }
    private BigDecimal transformX(BigDecimal x){
        if(logX())return relativeLog(x,anchorX);
        if(inverseX()){
            if(x.signum()==0||anchorX.signum()==0)throw new IllegalArgumentException("Inverse x cannot be zero");
            return anchorX.subtract(x).divide(anchorX.multiply(x),MC);
        }
        return x.subtract(anchorX);
    }
    private BigDecimal transformY(BigDecimal y){return logY()?relativeLog(y,anchorY):y.subtract(anchorY);}
    private BigDecimal offsetX(){
        if(logX())return BigDecimal.valueOf(Math.log(anchorX.doubleValue()));
        if(inverseX())return ONE.divide(anchorX,MC);
        return anchorX;
    }
    private static BigDecimal scaledExp(BigDecimal anchor,BigDecimal exponent){
        double d=exponent.doubleValue();
        if(Math.abs(d)<=.5)return anchor.multiply(ONE.add(BigDecimal.valueOf(Math.expm1(d))),MC);
        double result=Math.exp(Math.log(anchor.doubleValue())+d);
        if(!Double.isFinite(result))throw new IllegalArgumentException("Regression estimate overflow");
        return BigDecimal.valueOf(result);
    }
    /** Exact decimal coefficients for algebraic fits. Exponential
     * coefficients are represented by their finite calculated approximation;
     * null means undefined correlation or unrepresentable exponential. */
    BigDecimal coefficientDecimal(int index){
        BigDecimal offset=offsetX();
        if(index==0){
            BigDecimal constant=a.subtract(b.multiply(offset)).add(c.multiply(offset.pow(2)));
            if(!logY())return anchorY.add(constant);
            double exponent=Math.log(anchorY.doubleValue())+constant.doubleValue();
            double value=Math.exp(exponent);
            return Double.isFinite(value)?BigDecimal.valueOf(value):null;
        }
        if(index==1){
            if(!type.equals("ABX"))return b.subtract(TWO.multiply(c).multiply(offset));
            double value=Math.exp(b.doubleValue());return Double.isFinite(value)?BigDecimal.valueOf(value):null;
        }
        return quadratic()?c:Double.isFinite(correlation)?BigDecimal.valueOf(correlation):null;
    }
    double[] coefficients(){
        double[] values=new double[3];
        for(int i=0;i<3;i++){BigDecimal value=coefficientDecimal(i);values[i]=value==null?(i==2?Double.NaN:Double.POSITIVE_INFINITY):value.doubleValue();}
        return values;
    }
    BigDecimal estimateY(BigDecimal x){
        BigDecimal u=transformX(x);
        BigDecimal v=a.add(b.multiply(u)).add(c.multiply(u.pow(2)));
        return logY()?scaledExp(anchorY,v):anchorY.add(v);
    }
    BigDecimal[] estimateX(BigDecimal y){
        BigDecimal v=transformY(y);
        if(quadratic()){
            if(c.signum()==0)throw new IllegalArgumentException("Quadratic estimate undefined for c=0");
            BigDecimal constant=a.subtract(v),disc=b.pow(2).subtract(FOUR.multiply(c).multiply(constant));
            if(disc.signum()<0)throw new IllegalArgumentException("No real estimated x for this y");
            if(disc.signum()==0){BigDecimal x=anchorX.add(b.negate().divide(TWO.multiply(c),MC));return new BigDecimal[]{x,x};}
            BigDecimal sqrt=disc.sqrt(MC),q=b.add(b.signum()<0?sqrt.negate():sqrt).negate().divide(TWO);
            BigDecimal u1=q.divide(c,MC),u2=constant.divide(q,MC);
            boolean firstPlus=c.signum()>0?u1.compareTo(u2)>=0:u1.compareTo(u2)<=0;
            return new BigDecimal[]{anchorX.add(firstPlus?u1:u2),anchorX.add(firstPlus?u2:u1)};
        }
        if(b.signum()==0)throw new IllegalArgumentException("Cannot invert constant fit");
        BigDecimal delta=v.subtract(a).divide(b,MC),x;
        if(logX())x=scaledExp(anchorX,delta);
        else if(inverseX()){
            BigDecimal denominator=ONE.add(delta.multiply(anchorX));
            if(denominator.signum()==0)throw new IllegalArgumentException("Cannot invert at asymptote");
            x=anchorX.divide(denominator,MC);
        }else x=anchorX.add(delta);
        return new BigDecimal[]{x};
    }
}
