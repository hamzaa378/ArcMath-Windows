import com.novacalc.app.math.*;
import java.util.*;
public final class V42116AdvancedIntegrationTest {
    private static int checks;
    static void yes(boolean b,String label){checks++;if(!b)throw new AssertionError(label);}
    static void near(double actual,double wanted,double tolerance,String label){yes(Double.isFinite(actual)&&Math.abs(actual-wanted)<=tolerance,label+": got "+actual+" expected "+wanted);}
    static void rejects(Runnable task,String label){boolean failed=false;try{task.run();}catch(RuntimeException bad){failed=true;}yes(failed,label);}
    static void roots(String expression,double...expected){
        AdvancedPolynomialCas.Poly p=AdvancedPolynomialCas.parse(expression);
        List<Double> actual=AdvancedPolynomialRoots.realRoots(p);
        yes(actual.size()==expected.length,expression+" expected "+Arrays.toString(expected)+" got "+actual);
        for(int k=0;k<actual.size();k++){
            near(actual.get(k),expected[k],2e-5,"root "+k+" of "+expression);
            near(p.evaluate(actual.get(k)),0,2e-4,"root residual "+expression);
        }
    }
    public static void main(String[] args){
        roots("x^2-4",-2,2);roots("x^2+1");roots("(x-2)^2",2);
        roots("(x+3)*(x-1)^2",-3,1);roots("x^3-x",-1,0,1);
        roots("(x-1)^4*(x+2)^2",-2,1);
        roots("(x-1)^2*(x+2)^2*(x-3)",-2,1,3);
        yes(AdvancedPolynomialCas.solve("REAL_ROOTS","(x-1)^2","").contains("Numerical real polynomial"),"CAS dispatch added");
        rejects(()->AdvancedPolynomialRoots.realRoots(AdvancedPolynomialCas.parse("0")),"zero polynomial no isolated roots");
        Random rng=new Random(42116);
        for(int k=0;k<200;k++){
            int a=rng.nextInt(19)-9,b=rng.nextInt(19)-9;
            String expression="(x-("+a+"))*(x-("+b+"))";
            double low=Math.min(a,b),high=Math.max(a,b);
            if(a==b)roots(expression,low);else roots(expression,low,high);
        }
        AdvancedGeometryScene scene=new AdvancedGeometryScene();
        scene.putPoint("A",0,0);scene.putPoint("B",3,4);scene.putPoint("C",7,1);
        scene.constructOnCircle("A","B",0,"U");near(scene.point("U").x,5,1e-10,"on circle live radius");
        scene.constructVectorConstraint("C","A","B",2,false,"V");
        near(scene.point("V").x,13,1e-10,"parallel x");near(scene.point("V").y,9,1e-10,"parallel y");
        scene.constructVectorConstraint("C","A","B",1,true,"W");
        near(scene.point("W").x,3,1e-10,"perp x");near(scene.point("W").y,4,1e-10,"perp y");
        yes(!scene.isEditablePoint("U")&&!scene.isEditablePoint("V"),"constrained points locked");
        String snapshot=scene.save();yes(snapshot.startsWith("AGG4"),"geometry version bumped");
        scene.putPoint("B",6,8);near(scene.point("U").x,10,1e-10,"circle radius updates");
        near(scene.point("V").x,19,1e-10,"parallel vector updates");
        scene=AdvancedGeometryScene.load(snapshot);yes(scene.save().equals(snapshot),"new geometry format roundtrip");
        final AdvancedGeometryScene finalScene=scene;
        rejects(()->finalScene.putPoint("B",0,0),"invalid reference segment rejects");
        yes(finalScene.save().equals(snapshot),"invalid dependent geometry movement atomic");
        AdvancedSurface3D surface=AdvancedSurface3D.sample("x^2+y^2",-3,3,-2,2,21,Expression.Angle.RAD,Collections.emptyMap());
        AdvancedSurface3D.Probe probe=surface.probe(1,1);
        near(probe.z,2,1e-10,"probe real value");near(probe.dzdx,2,1e-5,"probe dx");
        near(probe.dzdy,2,1e-5,"probe dy");yes(probe.report().contains("Tangent plane"),"tangent plane report");
        rejects(()->surface.probe(100,0),"outside surface blocked");
        AdvancedSurface3D pole=AdvancedSurface3D.sample("1/x",-1,1,-1,1,20,Expression.Angle.RAD,Collections.emptyMap());
        rejects(()->pole.probe(0,0),"undefined probe blocked");
        AdvancedSurfaceProject project=new AdvancedSurfaceProject(surface,40,30,1.4,true,12,9);
        String saved=project.save();AdvancedSurfaceProject recovered=AdvancedSurfaceProject.load(saved);
        yes(recovered.surface.expression.equals(surface.expression),"3D expression saved");
        near(recovered.yaw,40,1e-10,"camera yaw saved");near(recovered.zoom,1.4,1e-10,"camera zoom saved");
        yes(recovered.altitudeColors&&recovered.probeRow==12&&recovered.probeCol==9,"camera style and probe saved");
        near(recovered.surface.probe(1,1).z,2,1e-10,"sampled surface restored");
        rejects(()->AdvancedSurfaceProject.load(saved.substring(0,saved.length()-2)+"zz"),"corrupt 3D snapshot rejected");
        rejects(()->new AdvancedSurfaceProject(surface,40,30,0,true,-1,-1),"invalid zoom rejected");
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x^2");AdvancedLinkedWorkbook sheet=new AdvancedLinkedWorkbook(graph);
        AdvancedGraphTableBridge bridge=new AdvancedGraphTableBridge(graph,sheet);
        bridge.resample(0,2,9);yes(sheet.raw("B2").equals("=graphf(1,A2)"),"live formula populated");
        near(sheet.evaluate("B10"),4,1e-8,"linked function before edit");
        bridge.editAndResample(0,"x^3",0,2,9);
        near(sheet.evaluate("B10"),8,1e-8,"linked function updates");
        sheet.put("A2","1.5");near(bridge.traceAtCell("A2"),1.5,1e-9,"cell positions trace");
        String oldFormula=graph.formulas().get(0),oldSheet=sheet.save();
        rejects(()->bridge.editAndResample(0,"1/(",0,2,9),"bad formula rejected");
        yes(graph.formulas().get(0).equals(oldFormula)&&sheet.save().equals(oldSheet),"syntax rollback graph and sheet");
        rejects(()->bridge.editAndResample(0,"sin(x)",3,3,9),"bad sample range rejected");
        yes(graph.formulas().get(0).equals(oldFormula)&&sheet.save().equals(oldSheet),"range failure rollback");
        yes(bridge.status("A2").contains("sheet revision"),"synchronized status");
        System.out.println("PASS: "+checks+" v4.21.16 real roots, constrained geometry, 3D project/probing, graph-sheet synchronization assertions");
    }
}
