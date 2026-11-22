import com.novacalc.app.math.*;
import java.util.*;

/** Graph families, exact polynomial plots, source-state preservation. */
public final class V42123GraphMathTest {
  static int assertions;
  static void ok(boolean condition,String message){assertions++;if(!condition)throw new AssertionError(message);}
  public static void main(String[] args){
    Map<String,Complex> v=Collections.emptyMap();
    ok(AdvancedGraphGallery.catalog().size()==32,"all graph gallery items");
    for(AdvancedGraphGallery.Example r:AdvancedGraphGallery.Example.values()){
      for(Expression.Angle angle:new Expression.Angle[]{Expression.Angle.RAD,Expression.Angle.DEG}){
        try {
          EnhancedGraphWorkspace graph=AdvancedGraphGallery.apply(null,r,angle,v,true);
          ok(graph.plotCount()>0||!graph.regionLabels().isEmpty()||!graph.scene().shades.isEmpty(),r+" creates a plot/region");
          ok(graph.scene()!=null,r+" valid scene");
          ok(graph.saveState()!=null,r+" serializable scene");
        } catch(Exception ex){throw new AssertionError("Graph family failure: "+r+" in "+angle,ex);}
      }
    }
    EnhancedGraphWorkspace original=new EnhancedGraphWorkspace(Expression.Angle.RAD,v);
    original.add("x^2");original.scene();String before=original.saveState();
    EnhancedGraphWorkspace added=AdvancedGraphGallery.apply(original,
      AdvancedGraphGallery.Example.LOGISTIC,Expression.Angle.RAD,v,false);
    ok(original.saveState().equals(before),"Add does not mutate original");
    ok(added.formulas().size()==2,"Add preserves original function");
    EnhancedGraphWorkspace replaced=AdvancedGraphGallery.apply(original,
      AdvancedGraphGallery.Example.LOGISTIC,Expression.Angle.RAD,v,true);
    ok(replaced.formulas().size()==1,"Replace explicitly discards old functions");
    try {AdvancedGraphGallery.apply(original,null,Expression.Angle.RAD,v,false);throw new AssertionError("null recipe accepted");}
    catch(IllegalArgumentException expected){ok(original.saveState().equals(before),"invalid gallery input atomic");}
    for(int i=0;i<9;i++)original.add("x+"+(i+1));
    String full=original.saveState();
    try{AdvancedGraphGallery.apply(original,AdvancedGraphGallery.Example.CUBIC,Expression.Angle.RAD,v,false);
        throw new AssertionError("plot capacity ignored");}
    catch(IllegalArgumentException expected){ok(original.saveState().equals(full),"capacity failure atomic");}
    AdvancedSymbolicPlot.Result derivative=AdvancedSymbolicPlot.transform("x^3-3*x",
         AdvancedSymbolicPlot.Operation.DERIVATIVE);
    ok(derivative.exact.contains("3x^2"),"symbolic derivative is exact");
    EnhancedGraphWorkspace dx=AdvancedSymbolicPlot.plot(null,"x^3-3*x",
        AdvancedSymbolicPlot.Operation.DERIVATIVE,Expression.Angle.RAD,v,true);
    ok(Math.abs(dx.value(0,2)-9)<1e-9,"derivative 3x²-3 at x=2 is 9");
    AdvancedSymbolicPlot.Result integral=AdvancedSymbolicPlot.transform("2*x",
        AdvancedSymbolicPlot.Operation.ANTIDERIVATIVE);
    EnhancedGraphWorkspace antiderivative=AdvancedSymbolicPlot.plot(null,"2*x",
        AdvancedSymbolicPlot.Operation.ANTIDERIVATIVE,Expression.Angle.RAD,v,true);
    ok(integral.exact.contains("+ C"),"antiderivative constant shown");
    ok(Math.abs(antiderivative.value(0,3)-9)<1e-9,"integral 2x -> x², C=0");
    try{AdvancedSymbolicPlot.transform("sin(x)",AdvancedSymbolicPlot.Operation.DERIVATIVE);
        throw new AssertionError("unsupported CAS accepted");}
    catch(IllegalArgumentException expected){ok(true,"no invented general CAS");}
    ok(AdvancedSymbolicPlot.transform("7",AdvancedSymbolicPlot.Operation.DERIVATIVE)
      .plotExpression.equals("0"),"zero derivative plot safe");
    EnhancedGraphWorkspace trig=AdvancedSymbolicPlot.plotElementary(null,"sin(x)",
        Expression.Angle.RAD,v,true);
    ok(Math.abs(trig.value(0,0)-1)<1e-9,"elementary symbolic derivative sin(x) -> cos(x)");
    try{AdvancedSymbolicPlot.plotElementary(null,"sin(x)",Expression.Angle.DEG,v,true);
        throw new AssertionError("incorrect degree derivative accepted");}
    catch(IllegalArgumentException expected){ok(true,"no incorrect degree derivative");}
    EnhancedGraphWorkspace oldDegrees=new EnhancedGraphWorkspace(Expression.Angle.DEG,v);
    oldDegrees.add("x");
    EnhancedGraphWorkspace appended=AdvancedGraphGallery.apply(oldDegrees,
        AdvancedGraphGallery.Example.POLAR_CARDIOID,Expression.Angle.RAD,v,false);
    ok(appended.angleUnit()==Expression.Angle.DEG,"existing saved angle retained when appending plot");
    try{AdvancedSymbolicPlot.plotElementary(oldDegrees,"sin(x)",Expression.Angle.RAD,v,false);
        throw new AssertionError("RAD symbolic derivative added to DEG graph");}
    catch(IllegalArgumentException expected){ok(true,"cross-angle symbolic graph rejected");}
    System.out.println("PASS: "+assertions+" v4.21.23 graph families, symbolic curves, state integrity");
  }
}
