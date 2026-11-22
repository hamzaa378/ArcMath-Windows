import com.novacalc.app.math.*;
import java.util.*;

/** Versioned graph save/restore and pixel-accurate 1:1 axes. */
public final class V4212GraphPersistenceAspectTest {
    static int checks=0;
    static void ok(boolean yes,String message){checks++;if(!yes)throw new AssertionError(message);}
    static void approx(double actual,double expected,String message){
        ok(Double.isFinite(actual)&&Math.abs(actual-expected)<1e-7,message+": "+actual+" vs "+expected);
    }
    static void rejects(Runnable r,String message){
        boolean rejected=false;try{r.run();}catch(IllegalArgumentException valid){rejected=true;}
        ok(rejected,message);
    }
    public static void main(String[] args){
        Map<String,Complex> memory=new HashMap<>();
        memory.put("ans",Complex.real(123));memory.put("x",Complex.real(88));
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.DEG,memory);
        graph.add("x^2-4");graph.addPolar("3",0,360);
        graph.window(-6,6);graph.yWindow(-3,5);graph.trace(1.25);
        graph.toggleGrid();graph.setEqualAxes(true);
        EnhancedGraphWorkspace.Scene before=graph.scene();
        String saved=graph.saveState();
        ok(saved.length()>10,"saved payload exists");
        ok(saved.equals(graph.saveState()),"saving deterministic");
        EnhancedGraphWorkspace loaded=EnhancedGraphWorkspace.restoreState(saved,memory);
        EnhancedGraphWorkspace.Scene scene=loaded.scene();
        ok(loaded.plotCount()==2&&loaded.formulas().size()==1,"all curve kinds restored");
        ok(loaded.extraPlotLabels().get(0).startsWith("Polar"),"polar curve restored");
        ok(!scene.grid,"grid toggle restored");
        ok(scene.equalAxes,"equal scale flag restored");
        approx(scene.minX,-6,"x minimum");approx(scene.maxX,6,"x maximum");
        approx(scene.minY,-3,"manual y minimum");approx(scene.maxY,5,"manual y maximum");
        approx(scene.traceX,1.25,"trace saved");
        approx(scene.curves.get(0).y[120],-4,"function recomputed from AST");
        approx(memory.get("ans").re,123,"Ans unchanged");
        approx(memory.get("x").re,88,"user x unchanged");
        EnhancedGraphViewport viewport=EnhancedGraphViewport.of(scene,360,180);
        approx(viewport.xPixelsPerUnit(360),viewport.yPixelsPerUnit(180),"one unit occupies equal pixel distance");
        approx(viewport.maxY-viewport.minY,6,"aspect Y span");
        approx((viewport.minY+viewport.maxY)/2,1,"aspect retains y midpoint");
        loaded.setEqualAxes(false);
        EnhancedGraphViewport ordinary=EnhancedGraphViewport.of(loaded.scene(),360,180);
        approx(ordinary.minY,-3,"normal manual Y range intact");
        approx(ordinary.maxY,5,"normal manual Y max intact");
        rejects(()->EnhancedGraphViewport.of(scene,0,180),"zero-width viewport rejected");
        rejects(()->EnhancedGraphViewport.of(scene,360,Double.NaN),"NaN height rejected");
        rejects(()->EnhancedGraphWorkspace.restoreState("garbage",memory),"bad save rejected");
        rejects(()->EnhancedGraphWorkspace.restoreState(saved.substring(0,saved.length()-4),memory),"truncated data rejected");
        rejects(()->EnhancedGraphWorkspace.restoreState("X".repeat(24001),memory),"oversize save rejected");
        EnhancedGraphWorkspace param=new EnhancedGraphWorkspace(Expression.Angle.RAD,memory);
        param.addParametric("2*cos(t)","2*sin(t)",0,2*Math.PI);
        param.traceExtraMiddle(0);
        String paramSave=param.saveState();
        EnhancedGraphWorkspace paramLoad=EnhancedGraphWorkspace.restoreState(paramSave,memory);
        ok(paramLoad.plotCount()==1&&paramLoad.formulas().isEmpty(),"parametric-only session restored");
        ok(paramLoad.scene().curves.size()==1,"parametric curve rendered after restore");
        ok(paramLoad.selectedExtraTrace()!=null,"valid parameter trace restored");
        approx(paramLoad.selectedExtraTrace().parameter,param.selectedExtraTrace().parameter,
                "parameter trace position restored");
        EnhancedGraphWorkspace graph2=new EnhancedGraphWorkspace(Expression.Angle.RAD,memory);
        graph2.add("x^2");graph2.setEqualAxes(true);
        EnhancedGraphViewport portrait=EnhancedGraphViewport.of(graph2.scene(),180,360);
        approx(portrait.xPixelsPerUnit(180),portrait.yPixelsPerUnit(360),"portrait unit match");
        System.out.println("PASS: "+checks+" Enhanced graph persistence and aspect-ratio engine assertions");
    }
}
