import com.novacalc.app.math.*;
import java.util.*;
import java.util.Base64;

/** Contract and numeric accuracy checks for v4.21.6; no Android device claims. */
public final class V4216AdvancedRegionsGeometryTest {
    static int checks;
    static void ok(boolean cond,String msg){checks++;if(!cond)throw new AssertionError(msg);}
    static void close(double got,double target,double tol,String msg){ok(Double.isFinite(got)&&Math.abs(got-target)<=tol,msg+" actual="+got+" expected="+target);}
    static void rejects(Runnable fn,String msg){boolean rejected=false;try{fn.run();}catch(IllegalArgumentException ex){rejected=true;}ok(rejected,msg);}
    static EnhancedGraphWorkspace graph(){return new EnhancedGraphWorkspace(Expression.Angle.RAD,new HashMap<>());}
    static EnhancedGraphWorkspace.RegionRelation LE=EnhancedGraphWorkspace.RegionRelation.LE;
    static EnhancedGraphWorkspace.RegionRelation GE=EnhancedGraphWorkspace.RegionRelation.GE;
    static EnhancedGraphWorkspace.RegionJoin SINGLE=EnhancedGraphWorkspace.RegionJoin.SINGLE;
    static EnhancedGraphWorkspace.RegionJoin AND=EnhancedGraphWorkspace.RegionJoin.AND;
    static EnhancedGraphWorkspace.RegionJoin OR=EnhancedGraphWorkspace.RegionJoin.OR;
    static void region(){
        EnhancedGraphWorkspace g=graph();
        g.addRegion("x^2+y^2-25",LE,null,null,SINGLE);
        ok(g.plotCount()==0,"2D region does not consume f(x) plot capacity");
        ok(g.regionLabels().size()==1,"one 2D region added");
        EnhancedGraphWorkspace.Scene scene=g.scene();
        ok(scene.regions.size()==1&&scene.curves.isEmpty(),"region-only scene is renderable");
        EnhancedGraphWorkspace.RegionMask mask=scene.regions.get(0);
        ok(mask.width==48&&mask.height==48,"bounded 48x48 2D mask");
        ok(mask.inside(24,24),"circle interior colored");
        ok(!mask.inside(0,0)&&!mask.inside(47,47),"circle exterior not colored");
        ok(mask.insideCount>380&&mask.insideCount<560,"circle area ratio is sensible");
        int original=mask.insideCount;
        g.addRegion("x^2+y^2-25",LE,"y",GE,AND);
        ok(g.scene().regions.get(1).insideCount>original*.38&&g.scene().regions.get(1).insideCount<original*.62,
            "AND selects approximately half the circle");
        ok(g.regionLabels().get(1).contains("AND"),"AND operation visible in legend");
        String state=g.saveState();
        byte[] decoded=Base64.getUrlDecoder().decode(state);
        ok(decoded[3]==0x35,"new NCG5 snapshot emitted");
        EnhancedGraphWorkspace restored=EnhancedGraphWorkspace.restoreState(state,new HashMap<>());
        ok(restored.regionLabels().equals(g.regionLabels()),"NCG5 restores multiple comparator expressions");
        ok(restored.scene().regions.get(1).insideCount==g.scene().regions.get(1).insideCount,"NCG5 mask math identical");
        String valid=restored.saveState();
        rejects(()->restored.addRegion("x",LE,null,null,SINGLE),"two-region ceiling enforced");
        ok(restored.saveState().equals(valid),"limit rejection does not alter state");
        restored.removeRegion(0);restored.removeRegion(0);
        ok(restored.regionLabels().isEmpty(),"remove both 2D regions");
        rejects(()->restored.removeRegion(0),"remove out-of-range rejected");
        EnhancedGraphWorkspace bad=graph();
        rejects(()->bad.addRegion("1/(x-x)",LE,null,null,SINGLE),"no finite samples rejected");
        ok(bad.regionLabels().isEmpty(),"invalid sample rollbacks are atomic");
        rejects(()->bad.addRegion("x+y",null,null,null,SINGLE),"null comparison rejected");
        rejects(()->bad.addRegion("x+y",LE,"y",null,AND),"missing second comparison rejected");
        bad.addRegion("x",GE,"y",GE,OR);
        EnhancedGraphWorkspace.RegionMask quadrants=bad.scene().regions.get(0);
        ok(quadrants.insideCount>1400&&quadrants.insideCount<2000,"OR union covers three quadrants");
        ok(quadrants.inside(40,40)&&!quadrants.inside(6,6),"OR region exact quadrant membership");
        bad.window(-3,3);bad.yWindow(-3,3);
        ok(bad.scene().regions.size()==1,"region recalculates after pan/zoom window");
        EnhancedGraphWorkspace old=graph();old.add("x^2-4");
        String ncg2=old.saveState();
        ok(EnhancedGraphWorkspace.restoreState(ncg2,new HashMap<>()).regionLabels().isEmpty(),"NCG2 backward-compatible");
        old.addInequality("x",true,true);
        String ncg3=old.saveState();
        ok(EnhancedGraphWorkspace.restoreState(ncg3,new HashMap<>()).regionLabels().isEmpty(),"NCG3 backward-compatible");
        old.addImplicit("x^2+y^2-4");
        String ncg4=old.saveState();
        ok(EnhancedGraphWorkspace.restoreState(ncg4,new HashMap<>()).regionLabels().isEmpty(),"NCG4 backward-compatible");
        rejects(()->EnhancedGraphWorkspace.restoreState(state.substring(0,state.length()-4),new HashMap<>()),"truncated NCG5 rejected");
    }
    static void geometry(){
        EnhancedGraphWorkspace g=graph();
        g.addParametric("t","2*t",0,4);
        close(g.extraArcLength(0,0,4),4*Math.sqrt(5),1e-8,"parametric straight-line arc");
        EnhancedGraphWorkspace.CurveGeometry tangent=g.extraGeometry(0,2);
        close(tangent.x,2,1e-12,"curve x(t)");
        close(tangent.y,4,1e-12,"curve y(t)");
        close(tangent.dx,1,1e-8,"derivative x'(t)");
        close(tangent.dy,2,1e-8,"derivative y'(t)");
        close(tangent.slope,2,1e-8,"dy/dx=2");
        rejects(()->g.extraArcLength(0,-.1,3),"arc interval cannot exceed domain");
        rejects(()->g.extraGeometry(0,4.1),"out-of-range trace rejected");
        g.addPolar("2",0,Math.PI);
        close(g.extraArcLength(1,0,Math.PI),2*Math.PI,8e-6,"polar semicircle arc length");
        EnhancedGraphWorkspace.CurveGeometry polar=g.extraGeometry(1,Math.PI/4);
        close(polar.x,Math.sqrt(2),1e-8,"polar point X");
        close(polar.y,Math.sqrt(2),1e-8,"polar point Y");
        close(polar.slope,-1,1e-6,"polar tangent dy/dx");
        EnhancedGraphWorkspace vertical=graph();
        vertical.addParametric("1","t",0,4);
        ok(vertical.extraGeometry(0,2).verticalTangent(),"vertical parametric tangent identified");
        rejects(()->vertical.extraArcLength(0,2,2),"empty arc rejected");
        EnhancedGraphWorkspace discontinuous=graph();
        discontinuous.addParametric("1/(t-1)","t",0,2);
        rejects(()->discontinuous.extraArcLength(0,0,2),"undefined discontinuous arc rejected");
        EnhancedGraphWorkspace deg= new EnhancedGraphWorkspace(Expression.Angle.DEG,new HashMap<>());
        deg.addPolar("2",0,180);
        close(deg.extraArcLength(0,0,180),2*Math.PI,8e-6,"degree-mode polar arc length");
    }
    static void touchingRoots(){
        EnhancedGraphWorkspace g=graph();
        g.add("(x-0.317)^2");
        close(g.root(0),.317,3e-6,"non-bracketed tangent root found");
        g.add("0");
        close(g.intersection(0,1),.317,3e-6,"tangent intersection found");
        EnhancedGraphWorkspace no=graph();
        no.add("(x-0.317)^2+0.001");
        rejects(()->no.root(0),"positive minimum not mistaken for a root");
        EnhancedGraphWorkspace polynomial=graph();
        polynomial.add("x^2-4");
        polynomial.trace(-2.1);
        close(polynomial.root(0),-2,1e-6,"ordinary bracketed negative root still correct");
        polynomial.trace(2.1);
        close(polynomial.root(0),2,1e-6,"ordinary bracketed positive root still correct");
    }
    static void contour(){
        EnhancedImplicitContour.Result circle=EnhancedImplicitContour.sample((x,y)->x*x+y*y-4,-3,3,-3,3,60);
        ok(circle.segmentCount()>80,"implicit circle contour produced");
        for(int i=0;i<circle.x.length;i++){
            double radius=Math.hypot(circle.x[i],circle.y[i]);
            ok(Double.isFinite(radius)&&Math.abs(radius-2)<.01,"circle endpoints near correct contour radius");
        }
        EnhancedImplicitContour.Result plateau=EnhancedImplicitContour.sample((x,y)->0,-2,2,-2,2,30);
        ok(plateau.segmentCount()==0,"zero field never creates phantom contour lines");
        EnhancedImplicitContour.Result saddle=EnhancedImplicitContour.sample((x,y)->x*y,-1,1,-1,1,13);
        ok(saddle.segmentCount()>0,"saddle generates finite contours");
        for(int i=0;i<saddle.x.length;i+=2){
            ok(Math.hypot(saddle.x[i]-saddle.x[i+1],saddle.y[i]-saddle.y[i+1])>1e-13,
                "ambiguous-cell processing never emits degenerate segments");
        }
    }
    public static void main(String[]args){
        region();geometry();contour();touchingRoots();
        System.out.println("PASS: "+checks+" v4.21.6 advanced 2D region, NCG5, geometry and contour assertions");
    }
}
