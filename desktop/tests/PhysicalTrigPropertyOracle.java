package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.math.*;
import java.util.*;
/** Mathematical reference for documented input ranges, not physical firmware capture. */
public final class PhysicalTrigPropertyOracle {
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args.length==0?"desktop/tests/fixtures/trig_reference.csv":args[0]);
  int total=0,exact=0,failed=0;Map<String,Integer> failures=new TreeMap<>();
  for(String line:Files.readAllLines(file)){
   if(line.startsWith("digits"))continue;String[] v=line.split(",",-1);int digits=Integer.parseInt(v[0]);String src=v[2]+"("+v[3]+")";BigDecimal expected=new BigDecimal(v[4]);total++;
   try{
    Complex got=MathIOEvaluator.calculate(MathIODocument.parse(src),Expression.Angle.valueOf(v[1]),Map.of(),Map.of(),true,true,digits==15).value;
    BigDecimal actual=got.decimalValue()!=null?got.decimalValue():BigDecimal.valueOf(got.re),delta=actual.subtract(expected).abs();
    if(delta.signum()==0){exact++;continue;}
    BigDecimal tolerance=expected.signum()==0?BigDecimal.ZERO:BigDecimal.ONE.scaleByPowerOfTen(expected.precision()-expected.scale()-digits);
    if(delta.compareTo(tolerance)>0)throw new ArithmeticException("expected "+expected+" got "+actual+" delta "+delta+" tolerance "+tolerance);
   }catch(RuntimeException e){failed++;failures.merge(digits+" "+v[1]+" "+v[2],1,Integer::sum);if(failed<=18)System.out.println("FAIL "+digits+" "+v[1]+" "+src+" "+e.getMessage());}
  }
  System.out.println("TRIG "+(total-failed)+"/"+total+" within one model ULP; exact "+exact+" "+failures);if(failed!=0)System.exit(1);
 }
}
