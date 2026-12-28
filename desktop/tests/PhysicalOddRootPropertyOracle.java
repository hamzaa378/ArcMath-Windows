package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.math.*;
import java.util.*;
/** Independent Python Fraction + mpmath oracle for domain parity and
 * rounded physical positive magnitude. */
public class PhysicalOddRootPropertyOracle{
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args.length==0?"desktop/tests/fixtures/odd_root_reference.csv":args[0]);
  int total=0,exact=0,domain=0,failed=0;
  for(String line:Files.readAllLines(file)){
    if(line.startsWith("digits"))continue;String[] v=line.split(";",-1);int p=Integer.parseInt(v[0]);total++;
    try{
     Complex x=MathIOEvaluator.calculate(MathIODocument.parse(v[2]),Expression.Angle.DEG,Map.of(),Map.of(),true,true,p==15).value;
     if(v[3].equals("ERROR"))throw new AssertionError("even denominator was accepted");
     BigDecimal expected=new BigDecimal(v[3]),actual=x.decimalValue()!=null?x.decimalValue():BigDecimal.valueOf(x.re);
     BigDecimal delta=actual.subtract(expected).abs();
     if(delta.signum()==0){exact++;continue;}
     BigDecimal tolerance=expected.signum()==0?BigDecimal.ZERO:BigDecimal.ONE.scaleByPowerOfTen(expected.precision()-expected.scale()-p);
     if(delta.compareTo(tolerance)>0)throw new AssertionError("expected "+expected+" got "+actual);
    }catch(ExpressionFailureLocation.Math e){if(v[3].equals("ERROR")){domain++;continue;}failed++;if(failed<15)System.out.println("FAIL "+p+" "+v[2]+" "+e);}
    catch(RuntimeException|AssertionError e){failed++;if(failed<15)System.out.println("FAIL "+p+" "+v[2]+" "+e);}
  }
  System.out.println("ODD ROOT ORACLE "+(total-failed)+"/"+total+" exact "+exact+" domain rejects "+domain);
  if(failed!=0)System.exit(1);
 }
}
