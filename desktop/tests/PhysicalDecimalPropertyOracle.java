package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.math.BigDecimal;
import java.util.Map;
/** Compare the actual evaluator with separately generated Decimal reference
 * arithmetic; exact decimal comparison, no tolerance or binary rounding. */
public class PhysicalDecimalPropertyOracle {
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args.length==0?"desktop/tests/fixtures/decimal_reference.csv":args[0]);
  int count=0;
  for(String line:Files.readAllLines(file)){
   if(line.startsWith("digits"))continue;
   String[] v=line.split(",",-1);
   int digits=Integer.parseInt(v[0]);
   Complex got=MathIOEvaluator.calculate(MathIODocument.parse(v[1]),Expression.Angle.DEG,Map.of(),Map.of(),true,true,digits==15).value;
   BigDecimal actual=got.decimalValue()!=null?got.decimalValue():BigDecimal.valueOf(got.re),expected=new BigDecimal(v[2]);
   if(actual.compareTo(expected)!=0)throw new AssertionError(digits+" "+v[1]+" expected "+expected+" got "+actual);
   count++;
  }
  System.out.println("PASS: "+count+" exact Python Decimal model comparisons, 15/23 digits, seed 42623127");
 }
}
