import com.novacalc.app.math.*;
import java.util.*;
public final class V42126PhysicalParityMathTest {
 private static int checks;
 static void ok(boolean v,String m){checks++;if(!v)throw new AssertionError(m);}
 static void eq(Object x,Object y){ok(Objects.equals(x,y),"expected "+x+" actual "+y);}
 static boolean has(int[] aa,int x){for(int a:aa)if(a==x)return true;return false;}
 static void bad(Runnable r){checks++;try{r.run();throw new AssertionError("expected rejection");}catch(IllegalArgumentException expected){}}
 public static void main(String[] args){
   // Casio CW user guide: prime factorization Calculate only, 2..10 digits.
   for(long n:new long[]{2,3,60,1014,360,999983,1000000000L,9999999999L}){
      int[] a=CwFormatMenu.actions(Complex.real(n),"CALCULATE");
      ok(has(a,CwFormatMenu.PRIME_FACTOR),"prime available for "+n);
   }
   for(double n:new double[]{-3,0,1,1.5,10000000000d,1e15})
      ok(!has(CwFormatMenu.actions(Complex.real(n),"CALCULATE"),CwFormatMenu.PRIME_FACTOR),"invalid prime menu "+n);
   for(String app:new String[]{"EQUATION","STATISTICS","DISTRIBUTION","MATRIX","VECTOR","BASE-N","COMPLEX","TABLE","SPREADSHEET"})
      ok(!has(CwFormatMenu.actions(Complex.real(360),app),CwFormatMenu.PRIME_FACTOR),"prime restricted to Calculate "+app);
   eq("2^3 × 3^2 × 5",CWMath.primeFactorization(360));
   eq("2 × (1018081)",CWMath.primeFactorization(2036162));
   eq("999983",CWMath.primeFactorization(999983));
   bad(()->CWMath.primeFactorization(1));bad(()->CWMath.primeFactorization(10000000000L));
   // Physical result format must not claim tiny, non-zero answers are zero fractions.
   for(double x:new double[]{1e-12, 4e-12, -1e-13, 1e-9, -1e-10}){
      String formatted=FractionMath.format(x,false,"FALLBACK");
      ok(!formatted.equals("0")&&!formatted.equals("0/1"),"nonzero must not display as exact 0: "+x);
   }
   eq("1/2",FractionMath.format(0.5,false,"fallback"));
   eq("1 1/2",FractionMath.format(1.5,true,"fallback"));
   DisplayFormat disp=new DisplayFormat();
   eq("0.005",new DisplayFormat(DisplayFormat.Mode.NORM2,4).format(0.005));
   ok(disp.format(0.005).contains("E"),"Norm1 small value exponential");
   eq("0.005",new DisplayFormat(DisplayFormat.Mode.FIX,3).format(0.005));
   eq("1.23E+03",new DisplayFormat(DisplayFormat.Mode.SCI,3).format(1234.0));
   // DMS must never carry a displayed 60 seconds or 60 minutes.
   eq("0°0′0″",PhysicalSexagesimalDisplay.format(0));
   eq("1°30′0″",PhysicalSexagesimalDisplay.format(1.5));
   eq("−1°30′0″",PhysicalSexagesimalDisplay.format(-1.5));
   eq("1°0′0″",PhysicalSexagesimalDisplay.format(3599.9999999/3600.0));
   for(int i=0;i<200;i++){
      double x=(i-100)/7.31;
      String s=PhysicalSexagesimalDisplay.format(x);
      ok(!s.contains("′60")&&!s.contains("°60′"),"sexagesimal normalization");
   }
   bad(()->PhysicalSexagesimalDisplay.format(Double.POSITIVE_INFINITY));
   // Real commercial models must remain independent, with their distinct keys.
   CommercialCalculator dj=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
   CommercialCalculator mj=new CommercialCalculator(CommercialCalculator.Model.MJ_12D);
   for(CommercialCalculator c:new CommercialCalculator[]{dj,mj}){
      c.press("1");c.press("2");c.press("3");c.press("+");c.press("7");c.press("=");
      ok(c.display().contains("130"),"commercial arithmetic");
      ok(c.canReview(),"150-step review entry");
      c.press("AC");c.press("1");c.press("2");c.press("3");c.press("4");
      eq("1,234",c.display());
   }
   dj.press("AC");dj.press("1");dj.press("000");eq("1,000",dj.display());
   mj.press("AC");mj.press("1");mj.press("000");eq("1",mj.display());
   dj.setDecimals(2);dj.setRounding(CommercialCalculator.Round.NEAREST);
   dj.press("AC");dj.press("1");dj.press("÷");dj.press("8");dj.press("=");eq("0.13",dj.display());
   bad(()->mj.setDecimals(2));bad(()->mj.setRounding(CommercialCalculator.Round.CUT));
   System.out.println("PASS: "+checks+" v4.21.26 original-mode FORMAT, DMS, fraction, Prime Factor, commercial limits and display checks");
 }
}
