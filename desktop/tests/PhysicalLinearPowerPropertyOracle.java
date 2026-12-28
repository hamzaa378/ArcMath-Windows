package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
/** Independent decimal arithmetic for atomic fixed-power key sequences.
 * This tests the LineIO encoding, not a second count of MathI examples. */
public final class PhysicalLinearPowerPropertyOracle{
 static int checks;
 static void compare(String input,BigDecimal expected,boolean es){
  Complex actual=Expression.evalPhysical(input,Expression.Angle.DEG,Map.of(),Map.of(),true,es,new DisplayFormat());
  BigDecimal a=actual.decimalValue()!=null?actual.decimalValue():BigDecimal.valueOf(actual.re);
  if(a.compareTo(expected)!=0)throw new AssertionError(EsScientificToken.display(input)+": expected "+expected+" got "+a);
  checks++;
 }
 public static void main(String[]args){
  Random rng=new Random(426231516L);
  for(boolean es:new boolean[]{false,true}){
   MathContext mc=new MathContext(es?15:23,RoundingMode.HALF_UP);
   for(int i=0;i<500;i++){
    BigDecimal value=BigDecimal.valueOf(rng.nextInt(999_999)+1,4),square=value.pow(2).round(mc);
    String n=value.toPlainString(),sq=PhysicalPowerToken.token(2),cube=PhysicalPowerToken.token(3),inverse=PhysicalPowerToken.token(-1);
    compare(n+sq+cube,square.pow(3).round(mc),es);
    compare(n+inverse+sq,BigDecimal.ONE.divide(value,mc).pow(2).round(mc),es);
    compare(n+sq+"%",square.multiply(new BigDecimal(".01"),mc),es);
    compare("(-"+n+")"+sq,square,es);
    if(!es)compare(n+sq+EngineeringSymbols.token(3),square.scaleByPowerOfTen(3).round(mc),false);
   }
   for(int i=1;i<=8;i++){
    BigInteger fact=BigInteger.ONE;for(int j=2;j<=i*i;j++)fact=fact.multiply(BigInteger.valueOf(j));
    compare(i+PhysicalPowerToken.token(2)+"!",new BigDecimal(fact).round(mc),es);
   }
  }
  System.out.println("LINEAR FIXED POWER ORACLE "+checks+" independent decimal comparisons PASS");
 }
}
