import com.novacalc.app.math.*;
import java.util.*;

/** Enhanced-only curve tracing and transactional failure tests. */
public final class V4210ExtraCurveTraceTest {
    private static int checks;
    static void ok(boolean value,String reason){checks++;if(!value)throw new AssertionError(reason);}
    static void close(double value,double expected,double tolerance,String reason){
        ok(Double.isFinite(value)&&Math.abs(value-expected)<=tolerance,
                reason+" expected "+expected+" but got "+value);
    }
    static void invalid(Runnable r,String reason){
        boolean failed=false;try{r.run();}catch(IllegalArgumentException expected){failed=true;}
        ok(failed,reason);
    }
    public static void main(String[] args){
        Map<String,Complex> memory=new HashMap<>();
        memory.put("t",Complex.real(999));memory.put("theta",Complex.real(777));
        memory.put("ans",Complex.real(12345));
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,memory);
        graph.add("x^2-1");
        graph.addParametric("3*cos(t)","3*sin(t)",0,2*Math.PI);
        graph.addPolar("2",0,2*Math.PI);
        ok(graph.selectedExtraTrace()==null,"no extra trace before selecting a curve");
        EnhancedGraphWorkspace.ExtraTrace p=graph.traceExtra(0,Math.PI/2);
        ok(!p.polar&&p.plotIndex==0,"parametric trace metadata");
        close(p.parameter,Math.PI/2,1e-12,"parametric t");
        close(p.x,0,1e-9,"parametric x");
        close(p.y,3,1e-9,"parametric y");
        ok(graph.scene().extraTrace==p,"scene carries immutable trace snapshot");
        double old=p.parameter;
        graph.stepExtraTrace(1);
        ok(graph.selectedExtraTrace().parameter>old,"right moves along increasing t");
        graph.stepExtraTrace(-1);
        close(graph.selectedExtraTrace().parameter,old,1e-9,"left returns to previous t");
        p=graph.traceExtra(1,Math.PI/2);
        ok(p.polar,"polar metadata");
        close(p.x,0,1e-9,"polar x");
        close(p.y,2,1e-9,"polar y");
        invalid(()->graph.traceExtra(1,-1),"negative parameter outside domain rejected");
        invalid(()->graph.traceExtra(10,0),"invalid curve index rejected");
        invalid(()->graph.traceExtra(0,Double.NaN),"nonfinite parameter rejected");
        ok(graph.selectedExtraTrace()==p,"invalid request keeps last valid trace");
        graph.trace(1.25);
        ok(graph.selectedExtraTrace()==null,"normal x trace exits extra-curve trace mode");
        graph.traceExtraMiddle(0);
        ok(graph.selectedExtraTrace()!=null,"middle trace selects real visible point");
        graph.removeExtraPlot(0);
        ok(graph.selectedExtraTrace()==null,"deleting curve invalidates indexed trace");
        graph.traceExtraMiddle(0);
        graph.reset();
        ok(graph.selectedExtraTrace()==null,"reset clears trace point");
        close(graph.value(0,2),3,1e-12,"normal function evaluation unchanged");
        close(memory.get("t").re,999,0,"user t memory untouched");
        close(memory.get("theta").re,777,0,"user theta memory untouched");
        close(memory.get("ans").re,12345,0,"Ans memory untouched");
        EnhancedGraphWorkspace deg=new EnhancedGraphWorkspace(Expression.Angle.DEG,null);
        deg.addPolar("2",0,360);
        EnhancedGraphWorkspace.ExtraTrace d=deg.traceExtra(0,90);
        close(d.x,0,1e-9,"degree polar x");
        close(d.y,2,1e-9,"degree polar y");
        EnhancedGraphWorkspace hole=new EnhancedGraphWorkspace(Expression.Angle.RAD,null);
        hole.addParametric("t","1/t",-1,1);
        invalid(()->hole.traceExtra(0,0),"undefined point rejected");
        ok(hole.selectedExtraTrace()==null,"failed pole trace does not alter session");
        EnhancedGraphWorkspace.ExtraTrace near=hole.traceExtraMiddle(0);
        ok(Double.isFinite(near.x)&&Double.isFinite(near.y),"middle search skips invalid center");
        EnhancedGraphWorkspace bounded=new EnhancedGraphWorkspace(Expression.Angle.RAD,null);
        bounded.addPolar("1",0,1);
        bounded.traceExtra(0,1);
        ok(bounded.stepExtraTrace(1).parameter==1,"right at boundary remains in domain");
        bounded.traceExtra(0,0);
        ok(bounded.stepExtraTrace(-1).parameter==0,"left at boundary remains in domain");
        System.out.println("PASS: "+checks+" v4.21 Enhanced extra-curve trace assertions");
    }
}
