import com.novacalc.app.math.*;
import java.util.*;

/** Extended Enhanced-only curve engine contract; no physical profile changes. */
public final class V4206CurveGeometryTest {
    private static int checks;
    static void ok(boolean a,String message){checks++;if(!a)throw new AssertionError(message);}
    static void close(double a,double b,double tolerance,String message){
        ok(Double.isFinite(a)&&Math.abs(a-b)<=tolerance,message+" expected="+b+" actual="+a);
    }
    static void invalid(Runnable r,String message){
        boolean failed=false;try{r.run();}catch(IllegalArgumentException expected){failed=true;}
        ok(failed,message);
    }
    public static void main(String[] args){
        HashMap<String,Complex> memory=new HashMap<>();
        memory.put("t",Complex.real(99));memory.put("theta",Complex.real(73));memory.put("ans",Complex.real(15));
        EnhancedGraphWorkspace g=new EnhancedGraphWorkspace(Expression.Angle.RAD,memory);
        g.add("x^2");
        g.addParametric("3*cos(t)","3*sin(t)",0,2*Math.PI);
        ok(g.plotCount()==2,"ordinary function and parametric curve coexist");
        ok(g.formulas().size()==1,"ordinary function index set unchanged");
        ok(g.extraPlotLabels().get(0).startsWith("Parametric"),"distinct parametric label");
        EnhancedGraphWorkspace.Scene scene=g.scene();
        ok(scene.curves.size()==2,"two graph curves rendered");
        EnhancedGraphWorkspace.Curve circle=scene.curves.get(1);
        close(circle.x[0],3,1e-10,"parametric circle start x");
        close(circle.y[0],0,1e-10,"parametric circle start y");
        close(circle.x[60],0,1e-8,"parametric circle quarter x");
        close(circle.y[60],3,1e-8,"parametric circle quarter y");
        close(circle.x[240],3,1e-8,"parametric full cycle x");
        close(circle.y[240],0,1e-8,"parametric full cycle y");
        ok(circle.connect[1]&&circle.connect[120],"smooth circle lines join");
        close(g.integral(0,0,3),9,1e-5,"ordinary function analysis still works");
        close(memory.get("t").re,99,0,"t stays isolated");
        close(memory.get("theta").re,73,0,"theta stays isolated");
        close(memory.get("ans").re,15,0,"Ans stays isolated");
        g.addPolar("2",0,2*Math.PI);
        EnhancedGraphWorkspace.Curve polar=g.scene().curves.get(2);
        close(polar.x[0],2,1e-12,"polar at zero x");
        close(polar.y[60],2,1e-10,"polar quarter y");
        ok(polar.formula.startsWith("Polar"),"polar label");
        g.addParametric("t","t^2",-1,1);
        ok(g.plotCount()==4,"all four slots used");
        invalid(()->g.addPolar("2",0,1),"maximum four total curves");
        invalid(()->g.add("x+1"),"ordinary function cannot exceed shared max");
        invalid(()->g.addPolar("1",5,5),"reject empty polar domain");
        invalid(()->g.addParametric("t","t",1,-1),"reject reversed param domain");
        invalid(()->g.addPolar("1",Double.NaN,1),"reject nonfinite domain");
        invalid(()->g.addParametric("t","t",0,Double.POSITIVE_INFINITY),"reject infinite param domain");
        invalid(()->g.removeExtraPlot(9),"bad extra index rejected");
        try{g.extraPlotLabels().clear();throw new AssertionError("mutable labels");}
        catch(UnsupportedOperationException expected){checks++;}
        g.removeExtraPlot(1);
        ok(g.plotCount()==3,"remove one extra curve");
        ok(g.scene().curves.size()==3,"updated scene reflects removal");
        EnhancedGraphWorkspace deg=new EnhancedGraphWorkspace(Expression.Angle.DEG,null);
        deg.addPolar("2",0,360);
        close(deg.scene().curves.get(0).y[60],2,1e-10,"polar degree unit 90 degrees");
        EnhancedGraphWorkspace grad=new EnhancedGraphWorkspace(Expression.Angle.GRAD,null);
        grad.addPolar("2",0,400);
        close(grad.scene().curves.get(0).y[60],2,1e-10,"polar grad unit 100 grad");
        EnhancedGraphWorkspace varTheta=new EnhancedGraphWorkspace(Expression.Angle.DEG,null);
        varTheta.addPolar("2+sin(theta)",0,360);
        close(varTheta.scene().curves.get(0).y[60],3,1e-9,"theta bound inside radius formula");
        EnhancedGraphWorkspace varGreek=new EnhancedGraphWorkspace(Expression.Angle.DEG,null);
        varGreek.addPolar("2+sin(θ)",0,360);
        close(varGreek.scene().curves.get(0).y[60],3,1e-9,"Greek theta bound");
        EnhancedGraphWorkspace undefined=new EnhancedGraphWorkspace(Expression.Angle.RAD,null);
        invalid(()->undefined.addPolar("sqrt(-1)",0,2*Math.PI),"all nonreal polar points rejected transactionally");
        ok(undefined.plotCount()==0,"failed polar add rolls back");
        invalid(()->undefined.addParametric("1/0","t",0,1),"undefined x param rejects");
        ok(undefined.plotCount()==0,"failed param add rolls back");
        EnhancedGraphWorkspace pole=new EnhancedGraphWorkspace(Expression.Angle.RAD,null);
        pole.addParametric("t","1/t",-1,1);
        EnhancedGraphWorkspace.Curve hyperbola=pole.scene().curves.get(0);
        ok(!hyperbola.connect[120]&&!hyperbola.connect[121],"param pole does not connect across undefined center");
        ok(pole.scene().curves.size()==1,"extra-only graph works");
        System.out.println("PASS: "+checks+" v4.20.6 Enhanced parametric/polar geometry assertions");
    }
}
