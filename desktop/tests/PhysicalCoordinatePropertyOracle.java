package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import java.util.*;
/** Reference computed outside Java with mpmath. One model ULP tolerance
 * for mathematical result vs documented internal 15/23 digit width. */
public final class PhysicalCoordinatePropertyOracle{
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args.length==0?"desktop/tests/fixtures/coordinate_reference.csv":args[0]);
  int total=0,exact=0,failed=0;Map<String,Integer> fails=new TreeMap<>();
  for(String line:Files.readAllLines(file)){
   if(line.startsWith("digits"))continue;String[] v=line.split(",");int p=Integer.parseInt(v[0]);
   Complex a=Complex.physicalDecimal(new BigDecimal(v[3]),p==15),b=Complex.physicalDecimal(new BigDecimal(v[4]),p==15);
   var pair=PhysicalCoordinateMath.convert(v[2].equals("Pol"),a,b,Expression.Angle.valueOf(v[1]),p==15,0);
   Complex[] actual={pair.first(),pair.second()};
   for(int i=0;i<2;i++){
    total++;BigDecimal got=actual[i].decimalValue()!=null?actual[i].decimalValue():BigDecimal.valueOf(actual[i].re),expected=new BigDecimal(v[5+i]),delta=got.subtract(expected).abs();
    if(delta.signum()==0){exact++;continue;}
    BigDecimal tol=expected.signum()==0?BigDecimal.ZERO:BigDecimal.ONE.scaleByPowerOfTen(expected.precision()-expected.scale()-p);
    if(delta.compareTo(tol)>0){failed++;fails.merge(p+" "+v[1]+" "+v[2]+"."+i,1,Integer::sum);if(failed<=18)System.out.println("FAIL "+p+" "+v[1]+" "+v[2]+"("+v[3]+","+v[4]+") component "+i+" expected "+expected+" got "+got);}
   }
  }
  System.out.println("COORDINATE "+(total-failed)+"/"+total+" within one model ULP; exact "+exact+" "+fails);
  if(failed!=0)System.exit(1);
 }
}
