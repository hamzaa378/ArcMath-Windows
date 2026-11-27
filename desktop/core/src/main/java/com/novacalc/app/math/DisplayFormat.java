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
    public String format(double x){
        if(!Double.isFinite(x))return String.valueOf(x);
        if(x==0)x=0;
        switch(mode){
            case FIX:return decorated(String.format(Locale.US,"%."+digits+"f",x));
            case SCI:return decorated(String.format(Locale.US,"%."+(digits-1)+"E",x));
            default:
                // Decide Norm 1/2 exponent notation AFTER rounding to the
                // physical ten-significant-digit LCD precision. Otherwise a
                // value such as 9999999999.5 can display as eleven digits,
                // despite the ten-digit screen limit.
                BigDecimal rounded=BigDecimal.valueOf(x)
                    .round(new MathContext(10,RoundingMode.HALF_UP))
                    .stripTrailingZeros();
                if(rounded.signum()==0)return decorated("0");
                BigDecimal abs=rounded.abs();
                BigDecimal threshold=new BigDecimal(mode==Mode.NORM1?"0.01":"0.000000001");
                if(abs.compareTo(new BigDecimal("10000000000"))>=0 || abs.compareTo(threshold)<0){
                    int exponent=rounded.precision()-rounded.scale()-1;
                    String mantissa=rounded.movePointLeft(exponent).stripTrailingZeros().toPlainString();
                    String exponentText=String.format(Locale.US,"E%+03d",exponent);
                    return decorated(mantissa+exponentText);
                }
                return decorated(rounded.toPlainString());
        }
    }
    public String complex(Complex x){
        if(Math.abs(x.im)<1e-12)return format(x.re);
        if(Math.abs(x.re)<1e-12)return format(x.im)+"i";
        return format(x.re)+(x.im<0?" − ":" + ")+format(Math.abs(x.im))+"i";
    }
}
