import com.novacalc.app.math.StatisticsTable;
import java.util.Arrays;
public final class ScaledQuadraticProbe {
  static int fail, checks;
  static void compare(String label,double[] got,double... expected){
    boolean ok=got.length==expected.length;
    if(ok)for(int i=0;i<got.length;i++)ok&=Math.abs(got[i]-expected[i])<=1e-7+Math.abs(expected[i])*1e-12;
    checks++;if(!ok)fail++;
    System.out.println((ok?"PASS":"FAIL")+" "+label+" expected="+Arrays.toString(expected)+" actual="+Arrays.toString(got));
  }
  static void inverse(String label,StatisticsTable t,double y,double... expected){
    try {compare(label,t.estimateX("QUADRATIC",y),expected);}
    catch(RuntimeException e){checks++;fail++;System.out.println("FAIL "+label+" "+e);}
  }
  static void noReal(String label,StatisticsTable t,double y){
    checks++;
    try {System.out.println("FAIL "+label+" roots="+Arrays.toString(t.estimateX("QUADRATIC",y)));fail++;}
    catch(IllegalArgumentException e){
      if(e.getMessage()!=null&&e.getMessage().contains("No real"))System.out.println("PASS "+label+" "+e);
      else{fail++;System.out.println("FAIL "+label+" wrong error: "+e);}
    }
  }
  public static void main(String... args){
    for(boolean cw:new boolean[]{true,false}){
      String profile=cw?"CW":"ES";
      StatisticsTable t=new StatisticsTable(cw,true,true);
      for(int i=0;i<5;i++){int j=i-2;t.set(i,0,j*1e8);t.set(i,1,j*j);t.set(i,2,i+1);}
      t.set(5,0,-9e10);t.set(5,1,-9);t.set(5,2,0);
      compare(profile+" small physical c, forward",new double[]{t.estimateY("QUADRATIC",1.5e8)},2.25);
      inverse(profile+" small physical c, two roots",t,1,-1e8,1e8);
      inverse(profile+" repeated root",t,0,0);
      noReal(profile+" impossible y",t,-1);
      StatisticsTable u=new StatisticsTable(cw,true,false);
      for(int i=0;i<5;i++){u.set(i,0,i+1e8);u.set(i,1,3+2*i+i*i);}
      inverse(profile+" shifted quadratic vertex",u,2,99999999);
      noReal(profile+" below shifted vertex",u,1);
    }
    System.out.println("RESULT scaled-quadratic checks="+checks+" failed="+fail);
    if(fail!=0)System.exit(1);
  }
}
