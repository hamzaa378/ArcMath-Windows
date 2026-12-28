package com.novacalc.app.math;
import java.math.*;
/** Pure physical coordinate conversion. Both components are validated
 * before a screen/controller commits either variable. */
public final class PhysicalCoordinateMath {
    private PhysicalCoordinateMath(){}
    public record Pair(Complex first,Complex second){}
    private static BigDecimal d(Complex v){return v.decimalValue()!=null?v.decimalValue():BigDecimal.valueOf(v.re);}
    public static Pair convert(boolean polar,Complex a,Complex b,Expression.Angle angle,boolean es,int position){
        if(a.im!=0||b.im!=0||!a.finite()||!b.finite())throw new ExpressionFailureLocation.Math("Real coordinates required",position);
        Complex first,second;
        if(polar){
            BigDecimal x=d(a),y=d(b);
            if(x.signum()==0&&y.signum()==0)throw new ExpressionFailureLocation.Math("Pol domain",position);
            first=Complex.physicalDecimal(x.pow(2).add(y.pow(2)).sqrt(MathContext.DECIMAL128),es);
            second=argument(x,y,angle,es,position);
        }else{
            if(d(a).signum()<0)throw new ExpressionFailureLocation.Math("Rec domain",position);
            MathContext mc=PhysicalDecimalTranscendentals.guard(es);
            BigDecimal cos=PhysicalRangePolicy.trigDecimal("cos",b,angle,es,position);
            BigDecimal sin=PhysicalRangePolicy.trigDecimal("sin",b,angle,es,position);
            first=Complex.physicalDecimal(d(a).multiply(cos,mc),es);
            second=Complex.physicalDecimal(d(a).multiply(sin,mc),es);
        }
        return new Pair(PhysicalRangePolicy.checked(first,position),PhysicalRangePolicy.checked(second,position));
    }
    static Complex argument(BigDecimal x,BigDecimal y,Expression.Angle angle,boolean es,int position){
        if(x.signum()==0&&y.signum()==0)return Complex.ZERO;
        Integer degrees=null;
        if(y.signum()==0)degrees=x.signum()>0?0:180;
        else if(x.signum()==0)degrees=y.signum()>0?90:-90;
        else if(x.abs().compareTo(y.abs())==0)degrees=x.signum()>0?(y.signum()>0?45:-45):(y.signum()>0?135:-135);
        if(degrees!=null)return PhysicalRangePolicy.convertAngle(Complex.physicalDecimal(BigDecimal.valueOf(degrees),es),Expression.Angle.DEG,angle,es,position);
        MathContext mc=PhysicalDecimalTranscendentals.guard(es);
        BigDecimal theta=PhysicalDecimalTranscendentals.atan(y.divide(x,mc),mc);
        if(x.signum()<0)theta=y.signum()>0?theta.add(PhysicalDecimalTranscendentals.pi(),mc):theta.subtract(PhysicalDecimalTranscendentals.pi(),mc);
        if(angle!=Expression.Angle.RAD)theta=theta.multiply(BigDecimal.valueOf(angle==Expression.Angle.DEG?180:200),mc).divide(PhysicalDecimalTranscendentals.pi(),mc);
        return PhysicalRangePolicy.checked(Complex.physicalDecimal(theta,es),position);
    }
}
