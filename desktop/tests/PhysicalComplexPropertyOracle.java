package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import java.lang.reflect.Method;
import java.util.*;
/** Independent Decimal complex arithmetic and component range oracle. */
public final class PhysicalComplexPropertyOracle{
 static BigDecimal component(Complex z,boolean imag){
  try{
   Method m=Complex.class.getMethod(imag?"imaginaryDecimalValue":"realDecimalValue");
   BigDecimal value=(BigDecimal)m.invoke(z);if(value!=null)return value;
  }catch(ReflectiveOperationException ignored){/* paired historical JAR lacks these getters */}
  if(!imag&&z.decimalValue()!=null)return z.decimalValue();
  return BigDecimal.valueOf(imag?z.im:z.re);
 }
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args.length==0?"desktop/tests/fixtures/complex_decimal_reference.csv":args[0]);
  int assertions=0,passed=0,exact=0,domain=0,failed=0; Map<String,Integer> fails=new TreeMap<>();
  for(String line:Files.readAllLines(file)){
    if(line.startsWith("digits"))continue;String[] v=line.split(";",-1);int p=Integer.parseInt(v[0]);boolean error=v[3].equals("ERROR");
    try{
      Complex z=MathIOEvaluator.calculate(MathIODocument.parse(v[2]),Expression.Angle.DEG,Map.of(),Map.of(),false,true,p==15).value;
      if(error)throw new ArithmeticException("overflow accepted");
      for(int i=0;i<2;i++){
       assertions++;BigDecimal expected=new BigDecimal(v[3+i]),actual=component(z,i==1);
       if(expected.compareTo(actual)==0){passed++;exact++;continue;}
       BigDecimal tol=expected.signum()==0?BigDecimal.ZERO:BigDecimal.ONE.scaleByPowerOfTen(expected.precision()-expected.scale()-p);
       if(actual.subtract(expected).abs().compareTo(tol)<=0){passed++;continue;}
       failed++;fails.merge(p+" "+v[1]+" component "+i,1,Integer::sum);if(failed<=15)System.out.println("FAIL "+p+" "+v[2]+" component "+i+" expected "+expected+" got "+actual);
      }
    }catch(ExpressionFailureLocation.Math e){
      if(error){assertions++;passed++;domain++;continue;}
      assertions+=2;failed+=2;if(failed<15)System.out.println("FAIL "+p+" "+v[2]+" unexpected "+e);
    }catch(RuntimeException e){
      assertions+=error?1:2;failed+=error?1:2;if(failed<15)System.out.println("FAIL "+p+" "+v[2]+" "+e);
    }
  }
  System.out.println("COMPLEX ORACLE "+passed+"/"+assertions+" exact components "+exact+" domain errors "+domain+" "+fails);
  if(failed!=0)System.exit(1);
 }
}
