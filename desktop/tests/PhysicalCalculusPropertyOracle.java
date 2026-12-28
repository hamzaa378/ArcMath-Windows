package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.*;
/** Deterministic analytic reference comparisons, not physical hardware values. */
public class PhysicalCalculusPropertyOracle {
 static int checks;
 static double calc(String s,boolean es){
  try{return MathIOEvaluator.calculate(MathIODocument.parse(s),Expression.Angle.RAD,Map.of(),Map.of(),true,true,es).value.re;}catch(RuntimeException ex){throw new AssertionError(s+" ES="+es,ex);}
 }
 static void near(double expected,double actual,double tol,String what){
  checks++;if(!Double.isFinite(actual)||Math.abs(expected-actual)>tol*Math.max(1,Math.abs(expected)))
   throw new AssertionError(what+" expected="+expected+" actual="+actual);
 }
 public static void main(String[] args){
  Random rng=new Random(42623083);
  for(boolean es:new boolean[]{false,true}){
   for(int i=0;i<300;i++){
    int a=rng.nextInt(13)-6,b=rng.nextInt(13)-6,c=rng.nextInt(13)-6,d=rng.nextInt(13)-6;
    int lo=rng.nextInt(11)-5,hi=rng.nextInt(11)-5,point=rng.nextInt(11)-5;
    String poly="("+a+")*x^3+("+b+")*x^2+("+c+")*x+("+d+")";
    double integral=a*(Math.pow(hi,4)-Math.pow(lo,4))/4+b*(Math.pow(hi,3)-Math.pow(lo,3))/3+c*(hi*hi-lo*lo)/2.0+d*(hi-lo);
    near(integral,calc("intg("+poly+","+lo+","+hi+",1E-10)",es),2e-10,"cubic integral");
    double derivative=3*a*point*point+2*b*point+c;
    near(derivative,calc("diff("+poly+","+point+",1E-12)",es),2e-8,"cubic derivative");
    int start=rng.nextInt(200)-100,end=start+rng.nextInt(100),m=rng.nextInt(10)-5;
    long expected=0;for(int j=start;j<=end;j++)expected+=((long)j)*m+d;
    near(expected,calc("sigma(("+m+")*x+("+d+"),"+start+","+end+")",es),1e-12,"sigma");
   }
   for(int k=1;k<=50;k++){
    double z=k/10.0;
    near((1-Math.cos(z))/z,calc("intg(sin("+z+"*x),0,1,1E-10)",es),2e-10,"sine integral");
    near(z*Math.cos(z*.7),calc("diff(sin("+z+"*x),0.7,1E-12)",es),3e-9,"sine derivative");
   }
  }
  System.out.println("PASS: "+checks+" independent calculus reference checks, seed 42623083");
 }
}
