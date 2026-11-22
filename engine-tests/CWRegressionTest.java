import com.novacalc.app.math.CWMath;
import com.novacalc.app.math.SheetMath;
import com.novacalc.app.math.ViewportMath;
import java.util.Random;

public final class CWRegressionTest {
    private static int count=0;
    private static void near(double actual,double expected,double tolerance){
        count++;if(!Double.isFinite(actual)||Math.abs(actual-expected)>tolerance)throw new AssertionError("Expected "+expected+" got "+actual);
    }
    private static void is(boolean cond,String message){count++;if(!cond)throw new AssertionError(message);}
    private static void eq(String actual,String expected){count++;if(!actual.equals(expected))throw new AssertionError("Expected ["+expected+"] but ["+actual+"]");}
    private static void throwsBad(Runnable task){count++;try{task.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError("Missing invalid input error");}
    private static void distribution(){
        near(CWMath.normalPdf(0,0,1),0.3989422804,1e-8);
        near(CWMath.normalPdf(2,2,4),0.3989422804/4,1e-8);
        near(CWMath.normalCdf(-1.96,1.96,0,1),0.9500042097,5e-7);
        near(CWMath.normalCdf(2,2,0,1),0,1e-12);
        near(CWMath.normalCdf(Double.NEGATIVE_INFINITY,0,0,1),0.5,1e-8);
        near(CWMath.normalCdf(0,Double.POSITIVE_INFINITY,0,1),0.5,1e-8);
        near(CWMath.inverseNormal(.975,0,1),1.95996398454,1e-6);
        near(CWMath.inverseNormal(.025,0,1),-1.95996398454,1e-6);
        near(CWMath.inverseNormal(.5,100,30),100,1e-6);
        near(CWMath.inverseNormal(.90,50,2),52.5631031311,1e-6);
        is(CWMath.inverseNormal(0,0,1)==Double.NEGATIVE_INFINITY,"inverse normal left endpoint");
        is(CWMath.inverseNormal(1,0,1)==Double.POSITIVE_INFINITY,"inverse normal right endpoint");
    }
    private static void inequalities(){
        eq(CWMath.inequality(new double[]{1,0,-1},">"),"(-∞, -1.00000000) ∪ (1.00000000, ∞)");
        eq(CWMath.inequality(new double[]{1,0,-1},">="),"(-∞, -1.00000000] ∪ [1.00000000, ∞)");
        eq(CWMath.inequality(new double[]{1,0,-1},"<"),"(-1.00000000, 1.00000000)");
        eq(CWMath.inequality(new double[]{1,0,-1},"<="),"[-1.00000000, 1.00000000]");
        eq(CWMath.inequality(new double[]{1,0,0},">"),"(-∞, 0.00000000) ∪ (0.00000000, ∞)");
        eq(CWMath.inequality(new double[]{1,0,0},">="),"All Real Numbers");
        eq(CWMath.inequality(new double[]{1,0,0},"<="),"{0.00000000}");
        eq(CWMath.inequality(new double[]{1,0,0},"<"),"No Solution");
        eq(CWMath.inequality(new double[]{1,0,1},"<"),"No Solution");
        eq(CWMath.inequality(new double[]{1,0,1},">"),"All Real Numbers");
        eq(CWMath.inequality(new double[]{1,-2},">="),"[2.00000000, ∞)");
        eq(CWMath.inequality(new double[]{-1,2},">="),"(-∞, 2.00000000]");
        throwsBad(()->CWMath.inequality(new double[]{1,2},"="));
        throwsBad(()->CWMath.inequality(new double[]{1,2,3,4,5,6},">"));
    }
    private static void extras(){
        near(CWMath.ratio(2,3,9,true),6,1e-9);
        near(CWMath.ratio(2,3,9,false),13.5,1e-9);
        near(CWMath.ratio(3,2,5,false),10.0/3,1e-9);
        throwsBad(()->CWMath.ratio(1,0,2,true));
        throwsBad(()->CWMath.ratio(0,2,3,false));
        eq(CWMath.primeFactorization(360),"2^3 × 3^2 × 5");
        eq(CWMath.primeFactorization(97),"97");
        eq(CWMath.primeFactorization(2),"2");
        eq(CWMath.primeFactorization(999_983),"999983");
        throwsBad(()->CWMath.primeFactorization(1));
        throwsBad(()->CWMath.primeFactorization(-30));
        CWMath.Simulation s=CWMath.simulate(true,2,250,new Random(42));
        int total=0;for(int n:s.counts)total+=n;
        is(total==250,"every dice sample counted");is(s.sample.length==12,"sample capped");
        for(int item:s.sample)is(item>=2&&item<=12,"dice outcome range");
        CWMath.Simulation coins=CWMath.simulate(false,3,250,new Random(8));
        total=0;for(int n:coins.counts)total+=n;
        is(total==250,"every coin toss counted");
        for(int i:coins.sample)is(i>=0&&i<=3,"coin outcome range");
        throwsBad(()->CWMath.simulate(true,0,20,new Random(1)));
        throwsBad(()->CWMath.simulate(true,2,251,new Random(1)));
    }
    private static void spreadsheet(){
        SheetMath s=new SheetMath();
        s.put("A1","3");s.put("A2","=A1*2");s.put("A3","=SUM(A1:A2)");
        near(s.evaluate("A1"),3,1e-9);
        near(s.evaluate("A2"),6,1e-9);
        near(s.evaluate("A3"),9,1e-9);
        s.put("B1","=MEAN(A1:A3)");near(s.evaluate("B1"),6,1e-9);
        s.put("B2","=MIN(A1:A3)");near(s.evaluate("B2"),3,1e-9);
        s.put("B3","=MAX(A1:A3)");near(s.evaluate("B3"),9,1e-9);
        s.put("C1","=B1+B2*2");near(s.evaluate("C1"),12,1e-9);
        s.put("D1","=sin(30)");near(s.evaluate("D1"),0.5,1e-9);
        is(s.used()==8,"populated count");
        near(s.evaluate("E45"),0,1e-9);
        throwsBad(()->s.put("F1","1"));
        throwsBad(()->s.put("E46","1"));
        throwsBad(()->s.put("A1","x".repeat(50)));
        s.put("B4","=B5");s.put("B5","=B4");throwsBad(()->s.evaluate("B4"));
        s.clear();is(s.used()==0,"sheet clear");
        s.put("A1","2");s.put("B1","=A1*3");
        s.copy("B1","B2");eq(s.get("B2"),"=A2*3");
        s.put("A2","4");near(s.evaluate("B2"),12,1e-9);
        s.fill("B1","B4");eq(s.get("B3"),"=A3*3");
        near(s.evaluate("B2"),12,1e-9);
        eq(s.get("B4"),"=A4*3");
        s.copy("B1","A1");eq(s.get("A1"),"=?1*3");
        throwsBad(()->s.evaluate("A1")); // original CW displays ERROR for invalid copied reference
        throwsBad(()->s.fill("B2","A5"));
        s.clear();is(s.used()==0,"sheet clear after fill");
        // The original 991CW has a separate 1700-byte memory limit (not the
        // later CW+ 2380-byte allowance), alongside its 170-cell ceiling.
        for(int r=1;r<=24;r++)for(int c=0;c<5;c++)s.put(""+(char)('A'+c)+r,"1");
        s.put("A25","1");
        is(s.used()==121,"original CW 1700-byte limit after 121 constants");
        throwsBad(()->s.put("B25","1"));
        s.put("A1","");is(s.used()==120,"removing cell frees capacity");
        s.put("B25","1");is(s.used()==121,"capacity reused");
        is(s.render(1,3).contains("03"),"page table output");
    }
    private static void viewports(){
        float[][] screens={{320,480},{360,640},{412,915},{768,1024},{800,400},{1024,768},{1920,1080},{280,540},{1400,900}};
        for(float[] size:screens){
            ViewportMath.Fit f=ViewportMath.fit(size[0],size[1]);
            is(f.scale>0,"positive UI scale");
            is(f.left>=-0.0001&&f.top>=-0.0001,"no negative UI offset");
            is(f.left+f.width<=size[0]+0.0001,"full UI width fits viewport");
            is(f.top+f.height<=size[1]+0.0001,"full UI height fits viewport");
        }
        is(ViewportMath.fit(900,400).landscape,"wide layout chosen");
        is(!ViewportMath.fit(360,700).landscape,"portrait layout chosen");
        throwsBad(()->ViewportMath.fit(0,100));
        throwsBad(()->ViewportMath.fit(Float.NaN,100));
    }
    public static void main(String[] args){distribution();inequalities();extras();spreadsheet();viewports();System.out.println("PASS: "+count+" CW app regression checks");}
}
