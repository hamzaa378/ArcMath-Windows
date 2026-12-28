package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.math.*;
import java.util.*;
/** Independent high-precision mpmath reference; one documented-precision ULP
 * tolerance allows a non-firmware implementation's rounding differences. */
public final class PhysicalTranscendentalPropertyOracle{
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args.length==0?"desktop/tests/fixtures/transcendental_reference.csv":args[0]);
  int total=0,exact=0,failed=0;Map<String,Integer> failures=new TreeMap<>();
  for(String line:Files.readAllLines(file)){
   if(line.startsWith("digits"))continue;
   String[] v=line.split(",",-1);int digits=Integer.parseInt(v[0]);String src=v[1].equals("power")?"("+v[2].replace("|",")^(")+")":v[1]+"("+v[2]+")";BigDecimal expected=new BigDecimal(v[3]);total++;
   try{
    Complex got=MathIOEvaluator.calculate(MathIODocument.parse(src),Expression.Angle.DEG,Map.of(),Map.of(),true,true,digits==15).value;
    BigDecimal actual=got.decimalValue()!=null?got.decimalValue():BigDecimal.valueOf(got.re);
    BigDecimal delta=actual.subtract(expected).abs();
    if(delta.signum()==0){exact++;continue;}
    BigDecimal tolerance=expected.signum()==0?BigDecimal.ZERO:BigDecimal.ONE.scaleByPowerOfTen(expected.precision()-expected.scale()-digits);
    if(delta.compareTo(tolerance)>0)throw new ArithmeticException("expected "+expected+" got "+actual+" delta "+delta+" tolerance "+tolerance);
   }catch(RuntimeException e){failed++;failures.merge(digits+" "+v[1],1,Integer::sum);if(failed<=20)System.out.println("FAIL "+digits+" "+src+" "+e.getMessage());}
  }
  System.out.println("TRANSCENDENTAL "+(total-failed)+"/"+total+" within one model ULP; exact "+exact+" "+failures);
  if(failed!=0)System.exit(1);
 }
}
