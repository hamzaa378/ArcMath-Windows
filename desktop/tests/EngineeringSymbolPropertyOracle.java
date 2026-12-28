package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
/** Exact decimal powers-of-ten reference, independent from calculator implementation. */
public final class EngineeringSymbolPropertyOracle {
 static final int[] EXPS={-3,-6,-9,-12,-15,3,6,9,12,15,18};
 static final String[] LABELS={"m","μ","n","p","f","k","M","G","T","P","E"};
 static int checks;
 static Complex eval(String s){return Expression.evalPhysical(s,Expression.Angle.DEG,Map.of(),Map.of(),true,false,new DisplayFormat());}
 static void eq(BigDecimal want,Complex value,String s){
  BigDecimal got=value.decimalValue();if(got==null)got=BigDecimal.valueOf(value.re);
  BigDecimal tol=want.abs().max(BigDecimal.ONE.scaleByPowerOfTen(-99)).scaleByPowerOfTen(-21);
  if(got.subtract(want).abs().compareTo(tol)>0)throw new AssertionError(s+" expected "+want+" got "+got);
  checks++;
 }
 static void text(String want,String got){if(!want.equals(got))throw new AssertionError("expected "+want+" got "+got);checks++;}
 public static void main(String[] args){
  MathContext mc=new MathContext(23,RoundingMode.HALF_UP);Random r=new Random(20261224);
  DisplayFormat fmt=new DisplayFormat();fmt.setPhysicalDigits(true);fmt.setEngineeringSymbols(true);
  for(int n=0;n<EXPS.length;n++){
   String suffix=EngineeringSymbols.token(EXPS[n]);
   text(LABELS[n],EsScientificToken.display(suffix));
   text("1",Integer.toString(SheetMath.inputBytes(suffix)));
   for(int i=0;i<200;i++){
    BigDecimal a=BigDecimal.valueOf(1000+r.nextInt(998000),3);
    BigDecimal b=BigDecimal.valueOf(1+r.nextInt(10000),2);
    BigDecimal scaled=a.scaleByPowerOfTen(EXPS[n]);
    String operand=a.toPlainString()+suffix;
    eq(scaled,eval(operand),"suffix");
    eq(b.divide(scaled,mc),eval(b.toPlainString()+"/"+operand),"postfix before division");
    eq(b.add(scaled),eval(b.toPlainString()+"+"+operand),"addition");
    text(a.stripTrailingZeros().toPlainString()+LABELS[n],fmt.format(Complex.physicalDecimal(scaled,false)));
   }
  }
  text("1M",fmt.format(999999.9999999));
  text("1k",fmt.format(999.9999999999));
  text("-1μ",fmt.format(-0.000001));
  text("0",fmt.format(0));
  text("1.2m",fmt.format(.0012));
  text("1.2E",fmt.format(1.2e18));
  text("1E+21",fmt.format(1e21));
  text("1.024M",fmt.engineeringConversion(BigDecimal.valueOf(1024000),6,true));
  text("1024k",fmt.engineeringConversion(BigDecimal.valueOf(1024000),3,true));
  text("1024000",fmt.engineeringConversion(BigDecimal.valueOf(1024000),0,true));
  fmt.setDecimalComma(true);text("1,2m",fmt.format(.0012));
  System.out.println("PASS "+checks+" engineering checks (6600 arithmetic + 2233 exact label, output, conversion and byte checks)");
 }
}
