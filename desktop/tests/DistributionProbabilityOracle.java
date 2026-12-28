package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
/** Independent checked-in SciPy results including tails and expanded software
 * input horizon. Does not certify an undocumented Casio parameter limit. */
public class DistributionProbabilityOracle {
 static int checks,passed,skipped;static double worstRelative;
 static void check(double expected,double got,String label){
  checks++;
  if(!Double.isFinite(got)||got<0||got>1)throw new AssertionError(label+" nonprobability "+got);
  // Compare all representable probabilities, with absolute tolerance only
  // for near-binary64 underflow. Hardware itself clamps below 1E-99.
  double tol=expected>1e-280?Math.max(1e-300,2e-7*expected):1e-287;
  if(expected>1e-280)worstRelative=Math.max(worstRelative,Math.abs(got-expected)/expected);
  if(Math.abs(got-expected)>tol)throw new AssertionError(label+" expected "+expected+" got "+got+" tolerance "+tol);
  passed++;
 }
 public static void main(String[] args)throws Exception{
  Path file=Path.of(args.length==0?"desktop/tests/fixtures/distribution_reference.csv":args[0]);
  int rows=0;
  for(String line:Files.readAllLines(file)){
   if(line.startsWith("family"))continue;
   String[] v=line.split(",");int n=Integer.parseInt(v[1]),k=Integer.parseInt(v[2]);double p=Double.parseDouble(v[3]);
   double pmf=Double.parseDouble(v[4]),cdf=Double.parseDouble(v[5]);
   boolean bin=v[0].equals("B");
   String what=(bin?"Binomial":"Poisson")+" n="+n+" k="+k+" parameter="+p;
   check(pmf,bin?ProbabilityMath.binomial(n,k,p):ProbabilityMath.poisson(k,p),what+" PMF");
   check(cdf,bin?ProbabilityMath.binomialCdf(n,k,p):ProbabilityMath.poissonCdf(k,p),what+" CDF");
   rows++;
  }
  System.out.println("PASS: "+checks+" independent SciPy probability checks, "+rows+" rows, max relative discrepancy "+worstRelative);
 }
}
