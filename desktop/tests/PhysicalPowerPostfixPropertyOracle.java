package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
public class PhysicalPowerPostfixPropertyOracle {
 static int count;
 static void expect(BigDecimal expected,Complex value,String s){
  BigDecimal actual=value.decimalValue()!=null?value.decimalValue():BigDecimal.valueOf(value.re);
  if(expected.compareTo(actual)!=0)throw new AssertionError(s+" expected "+expected+" got "+actual);count++;
 }
 static Complex eval(String s,boolean es){return Expression.evalPhysical(s,Expression.Angle.DEG,Map.of(),Map.of(),true,es,new DisplayFormat());}
 static BigDecimal fac(int x){BigDecimal n=BigDecimal.ONE;for(int i=2;i<=x;i++)n=n.multiply(BigDecimal.valueOf(i));return n;}
 public static void main(String[] args){
  for(boolean es:new boolean[]{true,false}){
   MathContext mc=new MathContext(es?15:23,RoundingMode.HALF_UP);
   for(int b=1;b<=9;b++)for(int e=1;e<=5;e++){
    BigDecimal p=BigDecimal.valueOf(b).pow(e,mc);
    String expr=b+"^("+e+")";
    expect(p,eval(expr,es),expr);
    expect(p.negate(),eval("-"+expr,es),expr);
    expect(p.pow(2,mc),eval(expr+"^(2)",es),expr+"^(2)");
    expect(BigDecimal.valueOf(b).pow(e*e,mc),eval(b+"^("+e+"^(2))",es),expr+" nested");
    // Exact factorial values below the display precision limit.
    if(p.compareTo(BigDecimal.valueOf(15))<=0)expect(fac(p.intValueExact()),eval(expr+"!",es),expr+"!");
    if(!es)for(int exponent:new int[]{-15,-12,-9,-6,-3,3,6,9,12,15,18})
     expect(p.scaleByPowerOfTen(exponent),eval(expr+EngineeringSymbols.token(exponent),false),expr+" SI exponent "+exponent);
   }
  }
  System.out.println("PASS "+count+" exact arithmetic comparisons (owned exponent boundary, negative sign, nested and successive powers, factorial and SI suffix)");
 }
}
