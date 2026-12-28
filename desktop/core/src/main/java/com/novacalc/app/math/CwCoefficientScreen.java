package com.novacalc.app.math;

import java.math.BigDecimal;
import java.math.BigInteger;

/** Screen coordinates and exact ratio output for the original CW coefficient editors.
 * Geometry is independent of Android, so touch targets and rendered fields agree.
 */
public final class CwCoefficientScreen {
    private CwCoefficientScreen(){}
    public static boolean ratio(String title){return title!=null&&title.startsWith("RATIO");}
    public static boolean simultaneous(String title){return title!=null&&title.contains("UNKNOWNS");}
    public static boolean polynomial(String title){return title!=null&&title.startsWith("POLYNOMIAL");}
    public static String polynomialHeading(String title){
        if(!polynomial(title))return "";
        if(title.contains("DEGREE 2"))return "ax²+bx+c=0";
        if(title.contains("DEGREE 3"))return "ax³+bx²+cx+d=0";
        if(title.contains("DEGREE 4"))return "ax⁴+bx³+cx²+dx+e=0";
        return "";
    }
    public static boolean inequality(String title){return title!=null&&title.startsWith("INEQUALITY • COEFFICIENT");}
    public static boolean expressionGrid(String title){return simultaneous(title)||polynomial(title)||inequality(title);}
    /** The active inequality orientation is displayed beside the actual
     * coefficient expression; it must not be replaced by a generic table. */
    public static String inequalitySuffix(String title){
        if(!inequality(title))return "=0";
        if(title.contains("≥0"))return "≥0";
        if(title.contains("≤0"))return "≤0";
        if(title.contains(">0"))return ">0";
        if(title.contains("<0"))return "<0";
        return "=0";
    }
    /** Ratio expression is A:B=X:D or A:B=C:X; never a generic 3-column table. */
    public static float ratioCenter(int column,boolean unknownNumerator){
        if(column<0||column>2)throw new IllegalArgumentException("Ratio coefficient");
        return column==0?.15f:column==1?.38f:unknownNumerator?.86f:.64f;
    }
    public static int ratioHit(float normalizedX,boolean unknownNumerator){
        int best=0;float distance=Float.POSITIVE_INFINITY;
        for(int c=0;c<3;c++){
            float d=Math.abs(normalizedX-ratioCenter(c,unknownNumerator));
            if(d<distance){distance=d;best=c;}
        }return best;
    }
    /** Tap only the values that are actually editable. Ratio punctuation and X
     * are fixed mathematical symbols, not hidden input cells. */
    public static int ratioHitValue(float normalizedX,boolean unknownNumerator){
        int nearest=ratioHit(normalizedX,unknownNumerator);
        return Math.abs(normalizedX-ratioCenter(nearest,unknownNumerator))<=.09f?nearest:-1;
    }
    /** The simultaneous equation editor draws columns as 0x+0y+...=0. */
    public static float expressionCenter(int column,int columns){
        if(column<0||column>=columns||columns<2||columns>9)throw new IllegalArgumentException("Coefficient");
        return (column+.5f)/columns;
    }
    public static int expressionHit(float normalizedX,int columns){
        if(columns<2||columns>9)throw new IllegalArgumentException("Columns");
        return Math.max(0,Math.min(columns-1,(int)(normalizedX*columns)));
    }
    private static BigDecimal decimal(String s){
        if(s==null||!s.trim().matches("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[Ee][+-]?[0-9]{1,3})?"))
            throw new IllegalArgumentException("Not a decimal literal");
        BigDecimal value=new BigDecimal(s.trim());
        if(value.precision()>15||Math.abs(value.scale())>18)throw new IllegalArgumentException("Out of exact display range");
        return value;
    }
    /** Exact rational Gaussian elimination is intentionally display-only.
     * Each source coefficient must be a literal decimal value; variable and
     * calculated coefficients retain the legacy numeric result, rather than
     * guessing a rational from a floating-point approximation. */
    public static String[] exactLinear(CalculatorGrid grid,double[] numeric,boolean mixed){
        if(grid==null||numeric==null||grid.rows<2||grid.rows>4||
                grid.columns!=grid.rows+1||numeric.length!=grid.rows)return null;
        try{
            int n=grid.rows;
            Fraction[][] a=new Fraction[n][n+1];
            for(int row=0;row<n;row++)for(int col=0;col<=n;col++)
                a[row][col]=Fraction.of(decimal(grid.text(row,col)));
            for(int pivot=0;pivot<n;pivot++){
                int chosen=pivot;
                while(chosen<n&&a[chosen][pivot].n.signum()==0)chosen++;
                if(chosen==n)return null;
                if(chosen!=pivot){Fraction[] tmp=a[pivot];a[pivot]=a[chosen];a[chosen]=tmp;}
                Fraction factor=a[pivot][pivot];
                for(int col=pivot;col<=n;col++)a[pivot][col]=a[pivot][col].div(factor);
                for(int row=0;row<n;row++)if(row!=pivot){
                    factor=a[row][pivot];
                    for(int col=pivot;col<=n;col++)
                        a[row][col]=a[row][col].minus(factor.mul(a[pivot][col]));
                }
            }
            String[] out=new String[n];
            for(int row=0;row<n;row++){
                Fraction answer=a[row][n];
                // An explicit magnitude check prevents a display-only exact
                // result from contradicting the working numerical engine.
                if(Math.abs(answer.number()-numeric[row])>1e-8*Math.max(1,Math.abs(numeric[row])))return null;
                String value=answer.format(mixed);
                if(value.replace(" ","").length()>12)return null;
                out[row]=value;
            }
            return out;
        }catch(RuntimeException unsupported){return null;}
    }
    private static final class Fraction {
        final BigInteger n,d;
        Fraction(BigInteger numerator,BigInteger denominator){
            if(denominator.signum()==0)throw new ArithmeticException("zero denominator");
            if(denominator.signum()<0){numerator=numerator.negate();denominator=denominator.negate();}
            BigInteger gcd=numerator.gcd(denominator);
            n=numerator.divide(gcd);d=denominator.divide(gcd);
            if(n.abs().toString().length()>48||d.toString().length()>48)throw new ArithmeticException("too large");
        }
        static Fraction of(BigDecimal number){
            BigInteger n=number.unscaledValue(),d=BigInteger.ONE;
            if(number.scale()>0)d=BigInteger.TEN.pow(number.scale());
            if(number.scale()<0)n=n.multiply(BigInteger.TEN.pow(-number.scale()));
            return new Fraction(n,d);
        }
        Fraction mul(Fraction x){return new Fraction(n.multiply(x.n),d.multiply(x.d));}
        Fraction div(Fraction x){return new Fraction(n.multiply(x.d),d.multiply(x.n));}
        Fraction minus(Fraction x){return new Fraction(n.multiply(x.d).subtract(x.n.multiply(d)),d.multiply(x.d));}
        double number(){return n.doubleValue()/d.doubleValue();}
        String format(boolean mixed){
            if(d.equals(BigInteger.ONE))return n.toString();
            if(mixed&&n.abs().compareTo(d)>0){
                BigInteger[] qr=n.abs().divideAndRemainder(d);
                if(qr[1].signum()!=0)return (n.signum()<0?"−":"")+qr[0]+" "+qr[1]+"/"+d;
            }
            return n+"/"+d;
        }
    }
    /** Exact output only for literal decimal coefficients. Expression inputs use numeric fallback. */
    public static String exactRatio(String a,String b,String other,boolean unknownNumerator,boolean mixed,String fallback){
        try{
            BigDecimal x=decimal(a),y=decimal(b),z=decimal(other);
            if(x.signum()==0||y.signum()==0||z.signum()==0)throw new IllegalArgumentException("Math ERROR");
            // A/B * D  OR  B/A * C. All decimal literals are exact rationals.
            BigDecimal n=(unknownNumerator?x:y).multiply(z);
            BigDecimal d=(unknownNumerator?y:x);
            int scale=Math.max(0,Math.max(n.scale(),d.scale()));
            BigInteger nn=n.movePointRight(scale).toBigIntegerExact();
            BigInteger dd=d.movePointRight(scale).toBigIntegerExact();
            if(dd.signum()<0){nn=nn.negate();dd=dd.negate();}
            BigInteger gcd=nn.gcd(dd);nn=nn.divide(gcd);dd=dd.divide(gcd);
            String result;
            if(dd.equals(BigInteger.ONE))result=nn.toString();
            else if(mixed&&nn.abs().compareTo(dd)>0){
                BigInteger[] qr=nn.abs().divideAndRemainder(dd);
                result=(nn.signum()<0?"−":"")+qr[0]+" "+qr[1]+"/"+dd;
            }else result=nn+"/"+dd;
            return result.replace(" ","").length()<=10?result:fallback;
        }catch(RuntimeException ex){return fallback;}
    }
}
