import com.novacalc.app.math.*;
import java.util.*;
import java.io.*;
import java.util.Base64;

public final class V4213EnhancedScatterTest {
    static int checks;
    static void ok(boolean v,String what){checks++;if(!v)throw new AssertionError(what);}
    static void close(double actual,double expected,double eps,String what){ok(Double.isFinite(actual)&&Math.abs(actual-expected)<eps,what+" actual="+actual);}
    static void rejects(Runnable r,String what){boolean rejected=false;try{r.run();}catch(IllegalArgumentException e){rejected=true;}ok(rejected,what);}
    static EnhancedGraphWorkspace newGraph(){return new EnhancedGraphWorkspace(Expression.Angle.DEG,new HashMap<>());}
    public static void main(String[]args)throws Exception{
        EnhancedScatterSeries series=EnhancedScatterSeries.create(new double[]{0,1,2,3},new double[]{1,3,5,7},true);
        ok(series.size()==4,"four observations");close(series.slope,2,1e-12,"linear slope");
        close(series.intercept,1,1e-12,"linear intercept");close(series.rSquared,1,1e-12,"perfect fit R2");
        ok(series.xs()[0]==0,"array readback");double[] backup=series.xs();backup[0]=999;
        ok(series.x(0)==0,"defensive copy on get");
        double[] source={0,1,2};EnhancedScatterSeries defensive=EnhancedScatterSeries.create(source,new double[]{1,2,3},true);
        source[0]=8;ok(defensive.x(0)==0,"defensive copy on input");
        rejects(()->EnhancedScatterSeries.create(new double[]{1},new double[]{2},true),"one point rejected");
        rejects(()->EnhancedScatterSeries.create(new double[]{1,2},new double[]{3},true),"different lengths rejected");
        rejects(()->EnhancedScatterSeries.create(new double[]{Double.NaN,1},new double[]{1,2},true),"NaN rejected");
        rejects(()->EnhancedScatterSeries.create(new double[]{0,Double.POSITIVE_INFINITY},new double[]{1,2},false),"infinite rejected");
        rejects(()->EnhancedScatterSeries.create(new double[]{0,1},new double[]{1,1e10},true),"extreme rejected");
        rejects(()->EnhancedScatterSeries.create(new double[]{1,1},new double[]{2,4},true),"vertical regression rejected");
        EnhancedScatterSeries vertical=EnhancedScatterSeries.create(new double[]{1,1},new double[]{2,4},false);
        ok(!vertical.regression,"vertical scatter accepted without fit");
        rejects(()->vertical.withFit(true),"enabling invalid fit rejected");
        EnhancedScatterSeries flat=EnhancedScatterSeries.create(new double[]{0,1,2},new double[]{5,5,5},true);
        close(flat.slope,0,1e-12,"constant Y slope");close(flat.rSquared,1,1e-12,"constant Y fit");
        EnhancedGraphWorkspace g=newGraph();g.setScatter(new double[]{0,1,2},new double[]{1,3,5},true);
        ok(g.plotCount()==0,"scatter does not consume function slot");
        EnhancedGraphWorkspace.Scene scene=g.scene();ok(scene.scatter!=null,"scatter scene attached");
        ok(scene.curves.size()==1&&scene.curves.get(0).formula.equals("Linear fit"),"fit displayed as an overlay");
        close(scene.curves.get(0).y[0],-19,1e-9,"regression left end");
        close(scene.curves.get(0).y[1],21,1e-9,"regression right end");
        g.setScatterRegression(false);ok(g.scene().curves.isEmpty(),"fit removed, scatter retained");
        g.add("x^2");ok(g.scene().curves.size()==1,"original function can coexist with scatter");
        g.addScatterObservations(new double[]{3,4},new double[]{7,9});ok(g.scatter().size()==5,"appended observations");
        rejects(()->g.addScatterObservations(new double[]{Double.NaN},new double[]{0}),"failed append rejected");
        ok(g.scatter().size()==5,"failed append leaves state intact");
        double[] many=new double[65],ys=new double[65];
        rejects(()->g.setScatter(many,ys,true),"more than 64 observations rejected");
        ok(g.scatter().size()==5,"failed replacement leaves old data");
        rejects(()->g.setScatter(new double[]{100,101},new double[]{1,2},true),"off-screen points rejected");
        ok(g.scatter().size()==5,"off-screen replacement rollback");
        g.setScatterRegression(true);close(g.scatter().slope,2,1e-12,"regression toggled");
        String snapshot=g.saveState();EnhancedGraphWorkspace reread=EnhancedGraphWorkspace.restoreState(snapshot,new HashMap<>());
        ok(reread.scatter()!=null&&reread.scatter().size()==5,"scatter persisted");
        close(reread.scatter().slope,2,1e-12,"regression persisted");
        ok(reread.formulas().equals(g.formulas()),"existing formulas persisted");
        ok(reread.scene().curves.size()==2,"saved scatter fit and function render");
        // v4.21.2 NCG1 saves are restored without scatter. Reproduce exactly by trimming
        // the new trailing 'hasScatter' boolean and changing only the version marker.
        EnhancedGraphWorkspace legacyGraph=newGraph();legacyGraph.add("x^2-4");
        byte[] save=Base64.getUrlDecoder().decode(legacyGraph.saveState());
        ok(save[save.length-1]==0,"NCG2 empty-scatter sentinel");
        save=Arrays.copyOf(save,save.length-1);save[3]=0x31; // NCG1
        String legacy=Base64.getUrlEncoder().withoutPadding().encodeToString(save);
        EnhancedGraphWorkspace old=EnhancedGraphWorkspace.restoreState(legacy,new HashMap<>());
        ok(old.scatter()==null&&old.formulas().size()==1,"legacy NCG1 restored");
        rejects(()->EnhancedGraphWorkspace.restoreState(snapshot.substring(0,snapshot.length()-5),new HashMap<>()),"truncated save rejected");
        ok(g.scatter()!=null,"restore failure does not mutate original");
        g.clearScatter();ok(g.scatter()==null&&g.plotCount()==1,"clear preserves original function");
        Map<String,Complex> vars=new HashMap<>();vars.put("ans",Complex.real(44));vars.put("x",Complex.real(88));
        EnhancedGraphWorkspace isolated=new EnhancedGraphWorkspace(Expression.Angle.RAD,vars);
        isolated.setScatter(new double[]{0,1},new double[]{1,2},true);isolated.scene();
        close(vars.get("ans").re,44,1e-12,"Ans unchanged");close(vars.get("x").re,88,1e-12,"x variable unchanged");
        ok(isolated.saveState().equals(isolated.saveState()),"deterministic save");
        System.out.println("PASS: "+checks+" Enhanced scatter regression, persistence and integrity assertions");
    }
}
