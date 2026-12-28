package com.novacalc.app.math;

import java.util.Locale;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** Mutable calculator display setting; calculations retain full double precision. */
public final class DisplayFormat {
    public enum Mode { NORM1, NORM2, FIX, SCI }
    private Mode mode=Mode.NORM1;
    private int digits=4;
    private boolean decimalComma=false,digitSeparator=false;
    private boolean physicalDigits=false,engineeringSymbols=false;
    public void setEngineeringSymbols(boolean enabled){engineeringSymbols=enabled;}
    public boolean engineeringSymbols(){return engineeringSymbols;}
    public void setPhysicalDigits(boolean physical){physicalDigits=physical;}
    public DisplayFormat() {}
    public DisplayFormat(Mode mode,int digits){set(mode,digits);}
    public void set(Mode mode,int digits){
        if(mode==null || digits<0 || digits>10 || (mode==Mode.SCI && digits==0) ||
                (mode==Mode.FIX && digits>9))
            throw new IllegalArgumentException("FIX requires 0–9 places; SCI requires 1–10 significant digits");
        this.mode=mode;this.digits=digits;
    }
    public Mode mode(){return mode;}
    public boolean decimalComma(){return decimalComma;}
    public boolean digitSeparator(){return digitSeparator;}
    public void setDecimalComma(boolean enabled){decimalComma=enabled;}
    public void setDigitSeparator(boolean enabled){digitSeparator=enabled;}
    private String decorated(String value){
        if(!decimalComma&&!digitSeparator)return value;
        int exp=value.indexOf('E');
        String suffix=exp<0?"":value.substring(exp);
        String mantissa=exp<0?value:value.substring(0,exp);
        int point=mantissa.indexOf('.');
        String before=point<0?mantissa:mantissa.substring(0,point);
        String after=point<0?"":mantissa.substring(point+1);
        if(digitSeparator){
            boolean negative=before.startsWith("-");
            String digits=negative?before.substring(1):before;
            StringBuilder grouped=new StringBuilder();
            for(int i=0;i<digits.length();i++){
                if(i>0&&(digits.length()-i)%3==0)grouped.append(decimalComma?'.':',');
                grouped.append(digits.charAt(i));
            }
            before=(negative?"-":"")+grouped;
        }
        return before+(point<0?"":decimalComma?",":".")+after+suffix;
    }
    public int digits(){return digits;}
    /** Rnd changes the calculation value, unlike ordinary LCD formatting.
     * Use decimal rounding independent from digit separators/decimal mark. */
    public double roundedValue(double value){
        if(!Double.isFinite(value))throw new ArithmeticException("Non-finite rounding argument");
        if(value==0)return 0;
        return roundedDecimal(BigDecimal.valueOf(value)).doubleValue();
    }
    public BigDecimal roundedDecimal(BigDecimal value){
        return mode==Mode.FIX?value.setScale(digits,RoundingMode.HALF_UP):
            value.round(new MathContext(mode==Mode.SCI?digits:10,RoundingMode.HALF_UP));
    }
    public String format(Complex value){
        if(value.decimalValue()==null)return format(value.re);
        BigDecimal decimal=value.decimalValue();
        String engineering=engineeringDisplay(decimal);if(engineering!=null)return engineering;
        if(mode==Mode.FIX)return physicalDigits?physicalFix(decimal):decorated(roundedDecimal(decimal).toPlainString());
        if(mode==Mode.SCI){
            BigDecimal rounded=roundedDecimal(decimal);
            int exponent=rounded.signum()==0?0:rounded.precision()-rounded.scale()-1;
            BigDecimal mantissa=rounded.movePointLeft(exponent).setScale(digits-1,RoundingMode.HALF_UP);
            return decorated(mantissa.toPlainString()+String.format(Locale.US,"E%+03d",exponent));
        }
        return normDecimal(decimal);
    }
    /** Physical complex mode must not discard a legitimate small component.
     * Render exact zero only; the Advanced numerical convention is separate. */
    public String complexPhysical(Complex x){
        if(x.im==0)return format(x);
        BigDecimal im=x.imaginaryDecimalValue();
        boolean unit=(im==null?Math.abs(x.im)==1:im.abs().compareTo(BigDecimal.ONE)==0)&&(mode==Mode.NORM1||mode==Mode.NORM2);
        String imaginary=unit?"i":(im==null?format(Math.abs(x.im)):format(Complex.physicalDecimal(im.abs(),x.decimalPrecision()==15)))+"i";
        if(x.re==0)return (x.im<0?"-":"")+imaginary;
        return formatRealComponent(x)+(x.im<0?" − ":" + ")+imaginary;
    }
    public String formatRealComponent(Complex x){return x.realDecimalValue()==null?format(x.re):format(Complex.physicalDecimal(x.realDecimalValue(),x.decimalPrecision()==15));}
    public String formatImaginaryComponent(Complex x){return x.imaginaryDecimalValue()==null?format(x.im):format(Complex.physicalDecimal(x.imaginaryDecimalValue(),x.decimalPrecision()==15));}
    public String format(double x){
        if(!Double.isFinite(x))return String.valueOf(x);
        if(x==0)x=0;
        String engineering=engineeringDisplay(BigDecimal.valueOf(x));if(engineering!=null)return engineering;
        switch(mode){
            case FIX:return physicalDigits?physicalFix(BigDecimal.valueOf(x)):decorated(String.format(Locale.US,"%."+digits+"f",x));
            case SCI:return decorated(String.format(Locale.US,"%."+(digits-1)+"E",x));
            default:
                // Decide Norm 1/2 exponent notation AFTER rounding to the
                // physical ten-significant-digit LCD precision. Otherwise a
                // value such as 9999999999.5 can display as eleven digits,
                // despite the ten-digit screen limit.
                return normDecimal(BigDecimal.valueOf(x));
        }
    }
    /** Use a decimal exponent decision after rounding to the LCD mantissa.
     * The published example establishes Norm + SI symbols; Fix/Sci combinations
     * retain their precision as a conservative display approximation. */
    private String engineeringDisplay(BigDecimal value){
        if(!engineeringSymbols||value.signum()==0)return null;
        int exponent=EngineeringSymbols.standardExponent(value);
        String suffix=EngineeringSymbols.suffix(exponent);
        if(suffix==null)return null;
        BigDecimal scaled=value.scaleByPowerOfTen(-exponent);
        if(mode==Mode.FIX){
            BigDecimal rounded=scaled.setScale(digits,RoundingMode.HALF_UP);
            if(rounded.abs().compareTo(BigDecimal.valueOf(1000))>=0&&EngineeringSymbols.suffix(exponent+3)!=null){
                exponent+=3;suffix=EngineeringSymbols.suffix(exponent);scaled=value.scaleByPowerOfTen(-exponent);
            }
            return physicalFix(scaled)+suffix;
        }
        if(mode==Mode.SCI){
            BigDecimal rounded=scaled.round(new MathContext(digits,RoundingMode.HALF_UP));
            if(rounded.abs().compareTo(BigDecimal.valueOf(1000))>=0&&EngineeringSymbols.suffix(exponent+3)!=null){
                exponent+=3;suffix=EngineeringSymbols.suffix(exponent);rounded=value.scaleByPowerOfTen(-exponent).round(new MathContext(digits,RoundingMode.HALF_UP));
            }
            return decorated(rounded.setScale(Math.max(0,digits-(rounded.precision()-rounded.scale())),RoundingMode.HALF_UP).toPlainString())+suffix;
        }
        return decorated(EngineeringSymbols.roundedMantissa(value,exponent).toPlainString())+suffix;
    }
    public String engineeringConversion(BigDecimal value,int exponent,boolean suffixes){
        String suffix=suffixes?EngineeringSymbols.suffix(exponent):null;
        String digits=decorated(EngineeringSymbols.roundedMantissa(value,exponent).toPlainString());
        return digits+(suffix!=null?suffix:"E"+exponent);
    }
    /** The physical LCD has ten mantissa digits. A published CW Fix4
     * example displays 2^30 as 1073741824. and 5^40 in 10-digit exponent
     * notation, rather than squeezing unlimited decimal digits on-screen. */
    private String physicalFix(BigDecimal decimal){
        BigDecimal rounded=decimal.setScale(digits,RoundingMode.HALF_UP);
        int integer=Math.max(1,rounded.precision()-rounded.scale());
        if(integer>10)return exponentTen(decimal);
        int places=Math.min(digits,10-integer);
        rounded=decimal.setScale(places,RoundingMode.HALF_UP);
        integer=Math.max(1,rounded.precision()-rounded.scale());
        if(integer>10)return exponentTen(decimal);
        if(integer+places>10){places=10-integer;rounded=decimal.setScale(places,RoundingMode.HALF_UP);}
        return decorated(rounded.toPlainString()+(digits>0&&places==0?".":""));
    }
    private String exponentTen(BigDecimal decimal){
        BigDecimal rounded=decimal.round(new MathContext(10,RoundingMode.HALF_UP)).stripTrailingZeros();
        int exponent=rounded.precision()-rounded.scale()-1;
        return decorated(rounded.movePointLeft(exponent).stripTrailingZeros().toPlainString()+String.format(Locale.US,"E%+03d",exponent));
    }
    private String normDecimal(BigDecimal decimal){
        BigDecimal rounded=decimal.round(new MathContext(10,RoundingMode.HALF_UP)).stripTrailingZeros();
        if(rounded.signum()==0)return decorated("0");
        BigDecimal abs=rounded.abs();
        BigDecimal threshold=new BigDecimal(mode==Mode.NORM1?"0.01":"0.000000001");
        if(abs.compareTo(new BigDecimal("10000000000"))>=0 || abs.compareTo(threshold)<0){
            int exponent=rounded.precision()-rounded.scale()-1;
            String mantissa=rounded.movePointLeft(exponent).stripTrailingZeros().toPlainString();
            return decorated(mantissa+String.format(Locale.US,"E%+03d",exponent));
        }
        return decorated(rounded.toPlainString());
    }
    public String complex(Complex x){
        if(Math.abs(x.im)<1e-12)return format(x.re);
        if(Math.abs(x.re)<1e-12)return format(x.im)+"i";
        return format(x.re)+(x.im<0?" − ":" + ")+format(Math.abs(x.im))+"i";
    }
}
