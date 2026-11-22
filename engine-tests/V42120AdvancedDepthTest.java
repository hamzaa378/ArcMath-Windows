import com.novacalc.app.math.*;
import java.util.*;

/** Source-level tests for Advanced-only v4.21.20 numerical and live-data features. */
public final class V42120AdvancedDepthTest {
  private static int checks;
  private static void ok(boolean value,String label){checks++;if(!value)throw new AssertionError(label);}
  private static void near(double value,double goal,double tolerance,String label){
    ok(Double.isFinite(value)&&Math.abs(value-goal)<=tolerance,label+": "+value+" wanted "+goal);
  }
  private static void rejects(Runnable code,String label){boolean yes=false;
    try{code.run();}catch(IllegalArgumentException expected){yes=true;}ok(yes,label);
  }
  public static void main(String[] args){
    String distinct=AdvancedCasExpansion.integrateTwoLinears("1","x+1","x+2");
    ok(distinct.contains("(1)*ln(abs(x + 1))") && distinct.contains("(-1)*ln(abs(x + 2))"),"exact distinct partial fractions: "+distinct);
    String cancellation=AdvancedCasExpansion.integrateTwoLinears("x+2","x+1","x+2");
    ok(cancellation.contains("(1)*ln(abs(x + 1))") && !cancellation.contains("ln(abs(x + 2))"),"factor cancellation: "+cancellation);
    String repeated=AdvancedCasExpansion.integrateTwoLinears("1","x+1","x+1");
    ok(repeated.contains("(-1)/(x + 1)"),"exact repeated factor primitive: "+repeated);
    String scaled=AdvancedCasExpansion.integrateTwoLinears("1","2*x+2","3*x+3");
    ok(scaled.contains("(-1/3)/(2x + 2)"),"scaled repeated factors: "+scaled);
    String quotient=AdvancedCasExpansion.integrateTwoLinears("(x+1)*(x+2)","x+1","x+2");
    ok(quotient.contains("x + C"),"polynomial quotient primitive: "+quotient);
    rejects(()->AdvancedCasExpansion.integrateTwoLinears("1","x^2+1","x+1"),"nonlinear factors rejected");
    rejects(()->AdvancedCasExpansion.integrateTwoLinears("1","0","x+1"),"constant denominator rejected");
    for(int a=-4;a<=4;a++)for(int b=-4;b<=4;b++)if(a!=b){
      String result=AdvancedCasExpansion.integrateTwoLinears("1","x+"+a,"x+"+b);
      ok(result.contains("ln(abs("),"bounded rational partial-fraction variations");
    }
    AdvancedGeometryScene geometry=new AdvancedGeometryScene();
    geometry.putPoint("A",0,0);geometry.putPoint("B",4,0);geometry.putPoint("M",2,1);
    AdvancedGeometryConstraints.Solution mid=AdvancedGeometryConstraints.solve(geometry,
        "FIX A 0 0\nFIX B 4 0\nMID M A B");
    near(mid.scene.point("M").x,2,2e-5,"midpoint x");near(mid.scene.point("M").y,0,2e-5,"midpoint y");
    AdvancedPersistentConstraints persisted=AdvancedPersistentConstraints.create(geometry,"MID M A B");
    AdvancedPersistentConstraints dragged=persisted.move("B",6,0);
    near(dragged.scene.point("M").x,(dragged.scene.point("A").x+dragged.scene.point("B").x)/2,2e-5,"persistent midpoint follows drag");
    String snapshot=dragged.save();AdvancedPersistentConstraints loaded=AdvancedPersistentConstraints.load(snapshot);
    near(loaded.scene.point("M").x,dragged.scene.point("M").x,2e-5,"midpoint survives AGCP1 snapshot");
    AdvancedGeometryScene circle=new AdvancedGeometryScene();circle.putPoint("O",0,0);circle.putPoint("P",4,1);
    AdvancedGeometryConstraints.Solution onCircle=AdvancedGeometryConstraints.solve(circle,"FIX O 0 0\nONCIRCLE P O 5");
    near(onCircle.scene.distance("O","P"),5,2e-5,"radius maintained");
    rejects(()->AdvancedGeometryConstraints.solve(circle,"ONCIRCLE P O -5"),"negative radius rejected");
    AdvancedGeometryScene equal=new AdvancedGeometryScene();equal.putPoint("A",0,0);equal.putPoint("B",4,0);
    equal.putPoint("C",0,3);equal.putPoint("D",0,6);
    AdvancedGeometryConstraints.Solution eq=AdvancedGeometryConstraints.solve(equal,"FIX A 0 0\nFIX B 4 0\nFIX C 0 3\nEQUAL A B C D");
    near(eq.scene.distance("C","D"),4,2e-5,"equal segment length");
    rejects(()->AdvancedGeometryConstraints.solve(equal,"MID A A"),"invalid midpoint signature rejected");
    AdvancedSurface3D surface=AdvancedSurface3D.sample("sin(x)*cos(y)",-3,3,-3,3,17,Expression.Angle.RAD,Collections.emptyMap());
    AdvancedAdaptiveSurface fast=AdvancedAdaptiveSurface.build(surface,.060,0);
    AdvancedAdaptiveSurface balanced=AdvancedAdaptiveSurface.build(surface,.030,1);
    AdvancedAdaptiveSurface fine=AdvancedAdaptiveSurface.build(surface,.015,3);
    ok(fast.refinementDepth()==0&&balanced.refinementDepth()==1&&fine.refinementDepth()==3,"quality levels recorded");
    System.out.println("Adaptive samples "+fast.sampledPoints()+"/"+balanced.sampledPoints()+"/"+fine.sampledPoints()+" triangles "+fast.triangles().size()+"/"+balanced.triangles().size()+"/"+fine.triangles().size());
    ok(fast.sampledPoints()<balanced.sampledPoints()&&balanced.sampledPoints()<=fine.sampledPoints(),"faster sampling budget at lower details");
    ok(fast.triangles().size()<=balanced.triangles().size()&&balanced.triangles().size()<=fine.triangles().size(),"mesh detail monotonic on smooth surface");
    rejects(()->AdvancedAdaptiveSurface.build(surface,.01,-1),"invalid adaptive quality -1 rejected");
    rejects(()->AdvancedAdaptiveSurface.build(surface,.01,4),"invalid adaptive quality 4 rejected");
    AdvancedSurface3D pole=AdvancedSurface3D.sample("1/x+y",-2,2,-2,2,17,Expression.Angle.RAD,Collections.emptyMap());
    for(int depth=1;depth<=3;depth++){
      AdvancedAdaptiveSurface mesh=AdvancedAdaptiveSurface.build(pole,.03,depth);
      for(AdvancedAdaptiveSurface.Triangle tri:mesh.triangles())
        ok(!(Math.min(tri.ax,Math.min(tri.bx,tri.cx))<0&&Math.max(tri.ax,Math.max(tri.bx,tri.cx))>0),"no cross-pole face at depth "+depth);
    }
    AdvancedLinkedWorkbook sheet=new AdvancedLinkedWorkbook(null);
    for(int i=0;i<8;i++){
      sheet.put("A"+(i+2),Double.toString(i+1));
      sheet.put("B"+(i+2),Double.toString(3*(i+1)+2));
    }
    sheet.put("A10","10");
    String xr="A2:A9",yr="B2:B9";
    sheet.put("F2","=statsum("+xr+")");near(sheet.evaluate("F2"),36,1e-9,"live sum");
    sheet.put("F3","=statmedian("+xr+")");near(sheet.evaluate("F3"),4.5,1e-9,"even median");
    sheet.put("F4","=statmin("+xr+")");near(sheet.evaluate("F4"),1,1e-9,"live minimum");
    sheet.put("F5","=statmax("+xr+")");near(sheet.evaluate("F5"),8,1e-9,"live maximum");
    sheet.put("F6","=statvar("+xr+")");near(sheet.evaluate("F6"),6,1e-9,"sample variance");
    sheet.put("F7","=statstderr("+xr+")");near(sheet.evaluate("F7"),Math.sqrt(6.0/8),1e-9,"standard error");
    sheet.put("F8","=covar("+xr+","+yr+")");near(sheet.evaluate("F8"),18,1e-9,"sample covariance");
    sheet.put("F9","=rsquared("+xr+","+yr+")");near(sheet.evaluate("F9"),1,1e-10,"R square");
    sheet.put("F10","=regpredict("+xr+","+yr+",A10)");near(sheet.evaluate("F10"),32,1e-9,"live predicted value");
    sheet.put("A10","12");near(sheet.evaluate("F10"),38,1e-9,"prediction updates after target changes");
    sheet.put("B9","100");ok(sheet.evaluate("F9")<.99,"R square changes after source change");
    String unchanged=sheet.raw("F10");
    rejects(()->sheet.put("F10","=regpredict(A2:A9,B2:B7,A10)"),"mismatched training ranges rejected atomically");
    ok(sheet.raw("F10").equals(unchanged),"failed live formula leaves prior cell untouched");
    rejects(()->sheet.put("A2","=F10"),"source loop through regression predicts circular reference");
    ok(sheet.raw("A2").equals("1.0"),"circular regression rollback");
    String saved=sheet.save();AdvancedLinkedWorkbook reloaded=AdvancedLinkedWorkbook.load(saved,null);
    near(reloaded.evaluate("F10"),sheet.evaluate("F10"),1e-9,"new formulas survive notebook save/load");
    ok(sheet.dependencies("F10").contains("live-statistical-range"),"dependency description includes live regression range");
    System.out.println("PASS: "+checks+" v4.21.20 exact rational CAS, constraints, adaptive-quality and live linked-regression assertions");
  }
}
