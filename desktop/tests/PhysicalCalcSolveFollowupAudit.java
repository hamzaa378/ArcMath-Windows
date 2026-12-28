package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class PhysicalCalcSolveFollowupAudit {
 static EquationSolver.Result physicalSolve(String equation,boolean es){
    try{
     var method=EquationSolver.class.getMethod("solvePhysical",String.class,String.class,double.class,Expression.Angle.class,java.util.Map.class,int.class,boolean.class,DisplayFormat.class);
     return (EquationSolver.Result)method.invoke(null,equation,"x",0d,Expression.Angle.DEG,java.util.Map.of(),100,es,new DisplayFormat());
    }catch(NoSuchMethodException old){return EquationSolver.solve(equation,"x",0,Expression.Angle.DEG,java.util.Map.of(),100);}
    catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
 }
 static void run(Path shots)throws Exception{
  test("ES CALC forced LINE fraction entry despite MathI setup",()->{
    var a=es(0);a.model().setInput("3A+B");cap(a,"CALC");
    cap(a,"1","a b/c","2","=","3","a b/c","1","a b/c","2","=");
    demand(a.model().answer().re==5,"CALC fraction result "+a.model().fullResult());
  });
  test("ES CALC untouched or merely navigated prompt retains hidden precision",()->{
    var a=es(0);a.model().setInput("1E14+1");a.model().evaluate();a.model().storeVariable("A",a.model().answer());
    a.model().setInput("A-1E14");cap(a,"CALC","LEFT","RIGHT","=");
    demand(a.model().answer().re==1,"CALC hidden memory discarded");
  });
  test("ES CALC RCL recalls variable into prompt without rounding",()->{
    var a=es(0);a.model().storeVariable("B",Complex.real(7));a.model().setInput("2A");cap(a,"CALC","RCL","°′″","=");
    demand(a.model().answer().re==14,"CALC recall "+a.model().fullResult());
  });
  test("CW Solve Target list excludes scientific exponent E and initial Execute requires explicit action",()->{
    var a=cw("Equation");row(a,2); // solver form owns own draft
    cap(a,"x","SHIFT","(","1","×10ˣ","−","3","EXE");
    var v=hw(a).view();demand(v.title.equals("Solve Target")&&v.lines.length==1&&v.lines[0].equals("x"),"target "+java.util.Arrays.toString(v.lines));
    row(a,0);cap(a,"1","EXE");demand(hw(a).view().selected==1,"must select Execute before solving");
    paintNamed(a,shots,"CW-solver-initial-execute");cap(a,"OK");demand(Math.abs(a.model().answer().re-.001)<1e-12,"solver root");
    cap(a,"BACK");demand(hw(a).view().title.equals("Solve Target"),"Back must return target screen");
    row(a,0);demand(hw(a).view().lines[0].contains("1"),"initial guess not retained");
  });
  test("Physical Newton does not accept tiny scaled residual as solution at zero",()->{
    for(boolean es:new boolean[]{false,true}){
     var r=physicalSolve("1E-20*x-1E-20",es);
     demand(r.converged&&Math.abs(r.root-1)<1e-9,"scaled solver returned "+r.root+" residual "+r.residual);
    }
  });
  test("CW Newton resolves an arithmetic cancellation equation within internal resolution",()->{
    var r=physicalSolve("x+1E18=1E18+1",false);
    demand(r.converged&&Math.abs(r.root-1)<.001&&r.residual==0,"cancellation solver returned "+r.root+" residual "+r.residual);
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
 SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});System.out.println("CALC SOLVE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
