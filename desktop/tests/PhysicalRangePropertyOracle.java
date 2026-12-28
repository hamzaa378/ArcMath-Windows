package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.BigInteger;
import java.util.*;
/** Manual-boundary numeric property oracle with independent integer arithmetic
 * and periodicity reference; does not emulate the actual Casio firmware. */
public final class PhysicalRangePropertyOracle {
 static long checks;
 static void ok(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
 static double eval(String expr,Expression.Angle a){return Expression.evalPhysical(expr,a,Map.of(),Map.of(),true).re;}
 static void eq(double want,double got,String label){ok(Math.abs(want-got)<=1e-11*Math.max(1,Math.abs(want)),label+" expected "+want+" got "+got);}
 static void invalid(String expr,Expression.Angle a){try{eval(expr,a);throw new AssertionError("accepted "+expr);}catch(ArithmeticException e){checks++;}}
 public static void main(String[] args){
  Random r=new Random(42623041L);
  for(int i=0;i<3000;i++){
   int base=r.nextInt(360)-180;long cycles=r.nextInt(23_000_000)-11_500_000L;
   double a=base+360d*cycles; // strictly below the documented 9e9 bound
   eq(eval("sin("+base+")",Expression.Angle.DEG),eval("sin("+a+")",Expression.Angle.DEG),"degree periodicity");
   eq(eval("cos("+base+")",Expression.Angle.DEG),eval("cos("+a+")",Expression.Angle.DEG),"degree periodicity");
   int grad=r.nextInt(400)-200;double g=grad+400d*cycles;
   eq(eval("sin("+grad+")",Expression.Angle.GRAD),eval("sin("+g+")",Expression.Angle.GRAD),"grad periodicity");
   if(i<1000){
    long n=1+r.nextInt(999_999_999);int k=r.nextInt(7);
    BigInteger p=BigInteger.ONE,f=BigInteger.ONE;
    for(int j=0;j<k;j++){p=p.multiply(BigInteger.valueOf(n-j));f=f.multiply(BigInteger.valueOf(j+1));}
    if(k<=n){eq(p.doubleValue(),eval("nPr("+n+","+k+")",Expression.Angle.DEG),"nPr exact independent");
      eq(p.divide(f).doubleValue(),eval("nCr("+n+","+k+")",Expression.Angle.DEG),"nCr exact independent");}
   }
  }
  for(int i=0;i<1000;i++){
   long lower=-9_999_999_999L+r.nextInt(1000000),upper=lower+1+r.nextInt(200);
   double got=eval("ranint("+lower+","+upper+")",Expression.Angle.DEG);ok(got>=lower&&got<=upper&&got==Math.rint(got),"random range");
  }
  for(double x:new double[]{1e-10,1,20,1e8,1e50,4.9e99}){
   eq(-eval("asinh("+x+")",Expression.Angle.DEG),eval("asinh(-"+x+")",Expression.Angle.DEG),"asinh odd symmetry");
   eq(Math.tanh(x),eval("tanh("+x+")",Expression.Angle.DEG),"tanh saturation");
  }
  for(int i=0;i<200;i++){
   int e=1+r.nextInt(12);
   invalid("1E99*1E"+e+"/1E"+e,Expression.Angle.DEG);
   invalid("sin("+(9_000_000_000L+i)+")",Expression.Angle.DEG);
  }
  System.out.println("PHYSICAL RANGE PROPERTY seed=42623041 checks="+checks+" PASS");
 }
}
