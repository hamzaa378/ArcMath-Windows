import com.novacalc.app.math.*;
import java.util.*;
import java.math.*;
public class OracleSweep {
 static int checks, failures;
 static void ck(boolean ok,String tag,String detail){
   checks++; if(!ok&&++failures<=24)System.out.println("FAIL "+tag+" "+detail);
 }
 static boolean near(double x,double y,double tol){return Double.isFinite(y)&&Math.abs(x-y)<=tol*Math.max(1,Math.abs(x));}
 static void base(Random r){
   for(boolean cw:new boolean[]{true,false}) for(BaseNMath.Base radix:BaseNMath.Base.values()){
     boolean narrow=!cw&&radix==BaseNMath.Base.BIN;
     for(int i=0;i<1500;i++){
       int a=r.nextInt(), b=r.nextInt();
       if(narrow){a=(short)a;b=(short)b;}
       String x=radix==BaseNMath.Base.DEC?Integer.toString(a):Integer.toUnsignedString(narrow?a&65535:a,radix.radix);
       String y=radix==BaseNMath.Base.DEC?Integer.toString(b):Integer.toUnsignedString(narrow?b&65535:b,radix.radix);
       int want=a^b;
       try{int got=BaseNPhysical.evaluate("("+x+") XOR ("+y+")",radix,cw);ck(got==want,"BASE-XOR",cw+" "+radix+" "+x+" "+y+" want="+want+" got="+got);}
       catch(RuntimeException ex){ck(false,"BASE-XOR",cw+" "+radix+" "+x+" "+y+" "+ex);}
       long sum=(long)a+b;
       boolean valid=sum>=(narrow?Short.MIN_VALUE:Integer.MIN_VALUE)&&sum<=(narrow?Short.MAX_VALUE:Integer.MAX_VALUE);
       try{int got=BaseNPhysical.evaluate("("+x+")+("+y+")",radix,cw);ck(valid&&got==sum,"BASE-SUM",cw+" "+radix+" "+x+" "+y+" sum="+sum+" got="+got);}
       catch(ArithmeticException ex){ck(!valid,"BASE-SUM",cw+" "+radix+" "+x+" "+y+" "+ex);}
       catch(RuntimeException ex){ck(false,"BASE-SUM",cw+" "+radix+" "+x+" "+y+" "+ex);}
     }
   }
 }
 static void dist(Random r){
   for(int j=0;j<190;j++){
     int n=r.nextInt(400)+1;double p=(j%11==0)?0:(j%13==0)?1:r.nextDouble();
     double[] dp=new double[n+1];dp[0]=1;
     for(int i=1;i<=n;i++)for(int k=i;k>=0;k--)dp[k]=(1-p)*dp[k]+(k==0?0:p*dp[k-1]);
     double cdf=0;
     for(int k=0;k<=n;k++){
       cdf+=dp[k];
       double m=ProbabilityMath.binomial(n,k,p), c=ProbabilityMath.binomialCdf(n,k,p);
       ck(Math.abs(dp[k]-m)<=1e-11*Math.max(1e-280,dp[k]),"BINOM-PD",n+","+k+","+p+" vs "+dp[k]+" got "+m);
       ck(Math.abs(cdf-c)<=1e-11*Math.max(1e-280,cdf),"BINOM-CD",n+","+k+","+p+" vs "+cdf+" got "+c);
     }
   }
 }
 static void range(Random r){
   for(int t=0;t<6000;t++){
     boolean cw=r.nextBoolean();int type=cw?r.nextInt(3):NumberTable.F_ONLY;
     int max=(!cw||type==NumberTable.BOTH)?30:45;
     int count=1+r.nextInt(max+2);int base=r.nextInt(10001)-5000;
     int step=1+r.nextInt(137);int end=base+step*(count-1);
     if(count==1){end=base+step/2;}
     String detail="cw="+cw+" type="+type+" count="+count+" start="+base+" step="+step+" end="+end;
     try{
       double[] got=TableRange.values(base/1000.0,end/1000.0,step/1000.0,cw,type);
       ck(got.length==count&&count<=max,"TABLE-LENGTH",detail+" got "+got.length);
       for(int i=0;i<got.length;i++)ck(near(got[i],(base+step*i)/1000.0,1e-12),"TABLE-X",detail+" row "+i+" got "+got[i]);
     }catch(RuntimeException e){ck(count>max,"TABLE-VALID",detail+" error "+e);}
   }
 }
 static void stat(Random r) {
   for(int j=0;j<6000;j++){
     int n=3+r.nextInt(18), step=r.nextInt(8)+1, slope=r.nextInt(25)-12, offset=r.nextInt(81)-40;
     int base=(r.nextInt(9)+1)*100000000;
     double[] x=new double[n],y=new double[n];
     for(int i=0;i<n;i++){x[i]=base+i*step;y[i]=offset+slope*i*step;}
     if(slope==0)continue; // r for a constant response is undefined.
     double[] a=StatisticsMath.fit("Linear",x,y);
     ck(a.length>=3&&near(a[0],offset-(double)base*slope,1e-11)&&near(a[1],slope,1e-11)&&near(a[2],Math.signum(slope),1e-11),
        "LIN-REG",base+","+step+","+slope+","+offset+" got "+Arrays.toString(a));
   }
 }
 public static void main(String[] args){
   long seed=Long.parseLong(args[1]); Random r=new Random(seed);
   switch(args[0]){case "base"->base(r);case "dist"->dist(r);case "range"->range(r);case "stat"->stat(r);default->throw new IllegalArgumentException(args[0]);}
   System.out.println("RESULT "+args[0]+" seed="+seed+" checks="+checks+" failures="+failures);
   System.exit(failures==0?0:1);
 }
}
