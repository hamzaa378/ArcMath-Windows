import com.novacalc.app.math.*;
import java.util.*;
/** New C -> D -> B release tests; no physical hardware claims. */
public final class V42121ProgressiveTest {
  private static int assertions=0;
  private static void ok(boolean condition,String label){assertions++;if(!condition)throw new AssertionError(label);}
  private static void near(double actual,double expected,double tolerance,String label){
    ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,label+": expected "+expected+", actual "+actual);
  }
  private static void rejects(Runnable action,String message){boolean threw=false;
    try{action.run();}catch(IllegalArgumentException|IllegalStateException expected){threw=true;}ok(threw,message);
  }
  public static void main(String[] args){
    // C: multiple regression with known exact model and noisy independent predictors.
    int n=48;double[] x1=new double[n],x2=new double[n],y=new double[n];
    for(int i=0;i<n;i++){x1[i]=(i%11)-5;x2[i]=((i*i*7+3*i)%17)-8;
      y[i]=5+2*x1[i]-3*x2[i]+.1*Math.sin(i*7.0);}
    AdvancedMultipleRegression.Result fit=AdvancedMultipleRegression.fit(x1,x2,y);
    near(fit.intercept,5,.05,"multiple regression intercept");
    near(fit.slope1,2,.05,"multiple regression x1");near(fit.slope2,-3,.05,"multiple regression x2");
    ok(fit.rSquared>.9999&&fit.adjustedRSquared>.9998,"strong fit and adjusted R2");
    ok(fit.sigma>0&&fit.press>0&&fit.maximumLeverage>0,"positive diagnostics");
    for(double p:fit.twoSidedP)ok(p>=0&&p<=1,"valid t-test p-value");
    double[] mean=fit.interval95(3,2,false),individual=fit.interval95(3,2,true);
    near(fit.predict(3,2),5+6-6,.05,"out-of-sample prediction");
    ok(mean[0]<fit.predict(3,2)&&mean[1]>fit.predict(3,2),"mean CI surrounds prediction");
    ok(individual[0]<=mean[0]&&individual[1]>=mean[1],"prediction interval wider than mean CI");
    ok(fit.csv().split("\\R").length==n+1,"export rows");
    for(int i=0;i<70;i++){
      double[] yy=new double[n];for(int j=0;j<n;j++)yy[j]=3+1.5*x1[j]-2.25*x2[j]+0.005*Math.sin((i+1)*j);
      AdvancedMultipleRegression.Result candidate=AdvancedMultipleRegression.fit(x1,x2,yy);
      near(candidate.slope1,1.5,.002,"randomized multiple slope1");
      near(candidate.slope2,-2.25,.002,"randomized multiple slope2");
    }
    AdvancedMultipleRegression.Result fromCsv=AdvancedMultipleRegression.fitCsv(
        "0,0,1\n1,0,3\n0,1,4\n1,1,6\n2,0,5\n0,2,7\n2,2,11");
    near(fromCsv.intercept,1,1e-10,"CSV intercept");
    near(fromCsv.slope1,2,1e-10,"CSV x1");near(fromCsv.slope2,3,1e-10,"CSV x2");
    rejects(()->AdvancedMultipleRegression.fit(x1,x1,y),"collinear predictors refused");
    rejects(()->AdvancedMultipleRegression.fitCsv("1,2,3\n1,2,3"),"too few observations refused");
    rejects(()->AdvancedMultipleRegression.fitCsv("1,2,3\n1,2,3\n1,2,3\n1,2,3\nNaN,1,3"),"nonfinite input rejected");
    // Additional C: exact inverse CAS and local geometric degrees-of-freedom diagnostic.
    String inverse=AdvancedCasExpansion.exactMatrixInverse("2,1\n1,1");
    ok(inverse.contains("1,-1\n-1,2"),"exact matrix inverse agrees with analytic solution");
    ok(inverse.contains("determinant=1"),"exact determinant");
    rejects(()->AdvancedCasExpansion.exactMatrixInverse("1,2\n2,4"),"singular exact matrix refused");
    rejects(()->AdvancedCasExpansion.exactMatrixInverse("1,2,3\n4,5,6"),"non-square matrix refused");
    String inverse3=AdvancedCasExpansion.exactMatrixInverse("1,0,0\n0,2,0\n0,0,4");
    ok(inverse3.contains("1,0,0\n0,1/2,0\n0,0,1/4"),"exact 3x3 inverse with rational diagonal");
    AdvancedGeometryScene diagnostic=new AdvancedGeometryScene();
    diagnostic.putPoint("A",0,0);diagnostic.putPoint("B",4,0);
    String freedoms=AdvancedGeometryConstraints.diagnose(diagnostic,"FIX A 0 0\nHORIZ A B");
    ok(freedoms.contains("estimated DOF 1"),"local geometry correctly detects unconstrained horizontal motion");
    ok(AdvancedGeometryConstraints.diagnose(diagnostic,"FIX A 0 0\nFIX B 4 0").contains("estimated DOF 0"),
        "fixed points have no local degrees of freedom");
    // D: persistent history, deterministic CRC-checked Advanced archive, bounded timeline.
    AdvancedGeometryScene geo=new AdvancedGeometryScene();geo.putPoint("A",0,0);
    AdvancedLinkedWorkbook sheet=new AdvancedLinkedWorkbook(null);
    AdvancedWorkspaceHistory history=new AdvancedWorkspaceHistory();
    for(int i=0;i<18;i++){
      geo.putPoint("A",i,i*2);
      String snapshot=AdvancedWorkspaceArchive.pack("",geo.save(),sheet.save(),"","step"+i);
      ok(history.checkpoint(snapshot),"history accepts new snapshot");
      ok(history.count()<=12,"bounded checkpoint count");
    }
    ok(history.count()==12&&history.selectedIndex()==11,"oldest snapshots pruned");
    String historyBlob=history.save();AdvancedWorkspaceHistory restored=AdvancedWorkspaceHistory.load(historyBlob);
    ok(restored.count()==12&&restored.selectedIndex()==11,"history loads persisted cursor");
    String toUndo=restored.previewUndo();
    AdvancedWorkspaceArchive older=AdvancedWorkspaceArchive.unpack(toUndo);
    near(AdvancedGeometryScene.load(older.geometry).point("A").x,16,0,"undo target valid");
    ok(restored.selectedIndex()==11,"preview does not mutate history");
    restored.confirmUndo();ok(restored.canRedo(),"redo available after undo");
    String roundTrip=restored.save();AdvancedWorkspaceHistory reloaded=AdvancedWorkspaceHistory.load(roundTrip);
    ok(reloaded.selectedIndex()==10,"undo position survives restart");
    reloaded.confirmRedo();ok(reloaded.selectedIndex()==11,"redo cursor advancement");
    rejects(()->AdvancedWorkspaceHistory.load(historyBlob.substring(0,historyBlob.length()-8)+"deadbeef"),
        "tampering with history checksum rejected");
    String same=AdvancedWorkspaceArchive.pack("",geo.save(),sheet.save(),"","step17");
    ok(!reloaded.checkpoint(same),"duplicate checkpoint ignored");
    // Undo and create a new branch, redo must disappear.
    reloaded.confirmUndo();geo.putPoint("A",111,222);
    ok(reloaded.checkpoint(AdvancedWorkspaceArchive.pack("",geo.save(),sheet.save(),"","new branch")),
      "branch checkpoint accepted");
    ok(!reloaded.canRedo(),"redo branch cleared after new checkpoint");
    // B: 10 total functions, legacy save restore, rejected 11th, parameter-bound expression safety.
    EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
    for(int i=0;i<EnhancedGraphWorkspace.MAX_CURVES;i++){
      graph.add("x+"+i);ok(graph.plotCount()==i+1,"ten graph slots added");
    }
    ok(graph.scene().curves.size()==10,"all ten curves rendered");
    String saved=graph.saveState();
    EnhancedGraphWorkspace reread=EnhancedGraphWorkspace.restoreState(saved,Collections.emptyMap());
    ok(reread.plotCount()==10&&reread.scene().curves.size()==10,"ten-curve snapshot roundtrip");
    rejects(()->graph.add("x+12"),"eleventh plot refused");
    graph.remove(9);ok(graph.plotCount()==9,"remove frees a slot");
    graph.add("sin(x)");ok(graph.plotCount()==10,"slot reused");
    String bound=AdvancedParameterSweep.bind("sin(a*x)+a",1.25);
    ok(bound.contains("sin((1.25000000000)*x)"),"sin parameter substitution");
    ok(bound.endsWith("+(1.25000000000)"),"independent token substitution");
    for(int i=0;i<=100;i++){
      String expr=AdvancedParameterSweep.frame("a*x^2",-2,2,i,100);
      ok(expr.contains("x^2"),"valid slider sample");
    }
    rejects(()->AdvancedParameterSweep.bind("tan(x)",1),"parameter not replaced inside tan");
    rejects(()->AdvancedParameterSweep.frame("a*x",2,1,1,100),"invalid slider limits rejected");
    rejects(()->AdvancedParameterSweep.frame("a*x",0,1,101,100),"frame past limit rejected");
    System.out.println("PASS: "+assertions+" v4.21.21 sequential C/D/B numerical, persistence and graph assertions");
  }
}
