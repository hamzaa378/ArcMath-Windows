package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
/** Independent high-precision decimal references from checked-in generator.
 * Mathematical checks; not hardware equivalence or exact firmware precision. */
public class PhysicalDistributionPropertyOracle {
 static int comparisons;static double worstRelative;
 static void check(double want,double got,String label){
  comparisons++;double tolerance=Math.max(1e-290,Math.abs(want)*2e-8);
  if(!Double.isFinite(got)||Math.abs(got-want)>tolerance)throw new AssertionError(label+" expected "+want+" actual "+got+" tol "+tolerance);
  if(Math.abs(want)>1e-270)worstRelative=Math.max(worstRelative,Math.abs(got-want)/Math.abs(want));
 }
 static void inverse(BigDecimal expected,BigDecimal mean,Complex actual,String label){
  comparisons++;BigDecimal got=actual.decimalValue();if(got==null)throw new AssertionError("lost decimal provenance "+label);
  BigDecimal movement=expected.subtract(mean).abs();
  BigDecimal rounded=expected.round(new MathContext(23,RoundingMode.HALF_UP));
  BigDecimal ulp=rounded.signum()==0?BigDecimal.ZERO:BigDecimal.ONE.scaleByPowerOfTen(rounded.precision()-rounded.scale()-23);
  BigDecimal tolerance=movement.multiply(new BigDecimal("2e-8")).add(ulp.multiply(new BigDecimal("1.1"))).max(new BigDecimal("1e-99"));
  if(got.subtract(expected).abs().compareTo(tolerance)>0)throw new AssertionError(label+" expected "+expected+" got "+got+" tol "+tolerance);
 }
 public static void main(String[] args)throws Exception{
  var path=Path.of(args.length==0?"desktop/tests/fixtures/physical_distribution_decimal_reference.csv":args[0]);int rows=0;
  for(String line:Files.readAllLines(path)){
   if(line.startsWith("family"))continue;rows++;String[] v=line.split(",");
   BigDecimal a=new BigDecimal(v[1]),b=new BigDecimal(v[2]),c=new BigDecimal(v[3]),d=new BigDecimal(v[4]),e=new BigDecimal(v[5]);
   String label="row "+rows+" "+v[0];
   switch(v[0]){
    case "PD":check(e.doubleValue(),PhysicalDistributionMath.normalPdf(a,b,c),label);break;
    case "CD":check(e.doubleValue(),PhysicalDistributionMath.normalCdf(a,d,b,c),label);break;
    case "INV":inverse(e,b,PhysicalDistributionMath.inverseNormal(a,b,c),label);break;
    case "BIN":check(e.doubleValue(),PhysicalDistributionMath.binomial(a.intValueExact(),b.intValueExact(),c,false),label+" PD");check(Double.parseDouble(v[6]),PhysicalDistributionMath.binomial(a.intValueExact(),b.intValueExact(),c,true),label+" CD");break;
    case "UPPER":check(e.doubleValue(),ProbabilityMath.binomialUpperTail(a.intValueExact(),b.intValueExact(),c.doubleValue()),label);break;
    default:throw new AssertionError("unknown family");
   }
  }
  System.out.println("DECIMAL DISTRIBUTION "+comparisons+" independent comparisons from "+rows+" rows PASS; max relative "+worstRelative);
 }
}
