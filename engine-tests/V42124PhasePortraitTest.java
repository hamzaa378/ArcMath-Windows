import com.novacalc.app.math.*;
import java.util.*;

/** Deterministic phase-portrait numerical accuracy and rejection tests. */
public final class V42124PhasePortraitTest {
    static int checks;
    static void ok(boolean pass,String name){checks++;if(!pass)throw new AssertionError(name);}
    static void close(double actual,double expected,double tolerance,String name){
        ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,
            name+" expected="+expected+" actual="+actual);
    }
    static void fail(Runnable action,String label){
        boolean failed=false;try{action.run();}catch(IllegalArgumentException good){failed=true;}
        ok(failed,label);
    }
    static AdvancedPhasePortrait.Model m(String a,String b){return AdvancedPhasePortrait.create(
        a,b,-6,6,-6,6,Expression.Angle.RAD,Collections.emptyMap());}
    public static void main(String[] args){
        AdvancedPhasePortrait.Model uniform=m("1","0");
        List<AdvancedPhasePortrait.Vector> direction=uniform.field(17,17);
        ok(direction.size()==289,"full direction field");
        for(AdvancedPhasePortrait.Vector v:direction){close(v.dx,1,1e-12,"uniform dx");close(v.dy,0,1e-12,"uniform dy");}
        List<AdvancedPhasePortrait.Point> line=uniform.trajectory(0,0,2,160,true);
        ok(line.size()==321,"bidirectional full path");
        close(line.get(0).t,-2,1e-10,"negative final time");
        close(line.get(0).x,-2,1e-10,"negative final X");
        close(line.get(line.size()-1).x,2,1e-10,"positive final X");
        close(line.get(line.size()-1).y,0,1e-10,"Y remains constant");
        ok(uniform.trajectoryCsv(line).startsWith("t,x,y\n"),"CSV header");
        String sampled=uniform.trajectoryXYcsv(line,63);
        ok(sampled.trim().split("\\n").length==64,"worksheet XY count with header");
        AdvancedLinkedWorkbook book=new AdvancedLinkedWorkbook(null);
        ok(book.importXYcsv(sampled)==63,"phase trajectory imports into Notebook");
        close(book.evaluate("A2"),-2,1e-9,"notebook first x");
        close(book.evaluate("A64"),2,1e-9,"notebook last x");
        ok(book.canUndo(),"worksheet import is undoable");
        fail(()->uniform.trajectoryXYcsv(line,64),"worksheet import bound enforced");
        AdvancedPhasePortrait.Model oscillator=m("-y","x");
        List<AdvancedPhasePortrait.Point> circle=oscillator.trajectory(1,0,2*Math.PI,400,false);
        ok(circle.size()==401,"oscillator integration inside window");
        close(circle.get(circle.size()-1).x,1,1e-6,"closed orbit x");
        close(circle.get(circle.size()-1).y,0,1e-6,"closed orbit y");
        for(AdvancedPhasePortrait.Point p:circle)close(Math.hypot(p.x,p.y),1,1e-5,"orbit radius");
        AdvancedPhasePortrait.Equilibrium center=oscillator.equilibrium(.4,.8);
        close(center.x,0,1e-7,"center x");close(center.y,0,1e-7,"center y");
        ok(center.classification.contains("inconclusive"),"centers are nonhyperbolic in linear classification");
        AdvancedPhasePortrait.Equilibrium stable=m("-x-y","x-y").equilibrium(.3,-.1);
        ok(stable.classification.equals("Stable spiral"),"stable spiral");
        AdvancedPhasePortrait.Equilibrium saddle=m("x","-y").equilibrium(.3,-.1);
        ok(saddle.classification.startsWith("Saddle"),"saddle");
        AdvancedPhasePortrait.Equilibrium node=m("x","2*y").equilibrium(.2,.3);
        ok(node.classification.equals("Unstable node"),"unstable node");
        AdvancedPhasePortrait.Model singular=m("1/x","0");
        ok(singular.field(17,17).size()<289,"singular grid samples are skipped");
        fail(()->singular.trajectory(0,0,1,30,false),"undefined seed rejected");
        fail(()->uniform.trajectory(7,0,1,30,false),"out of window seed rejected");
        fail(()->uniform.trajectory(0,0,0,30,false),"zero integration span rejected");
        fail(()->uniform.trajectory(0,0,1,4000,false),"unbounded integration rejected");
        fail(()->uniform.field(42,42),"field sampling bounded");
        fail(()->AdvancedPhasePortrait.create("x","y",1,1,-5,5,Expression.Angle.RAD,null),"invalid X bounds");
        fail(()->AdvancedPhasePortrait.create("x","y",-2,2,Double.NaN,5,Expression.Angle.RAD,null),"invalid Y bounds");
        fail(()->AdvancedPhasePortrait.create("x+","y",-2,2,-2,2,Expression.Angle.RAD,null),"invalid AST rejected");
        fail(()->AdvancedPhasePortrait.create("random(1)","y",-2,2,-2,2,Expression.Angle.RAD,null),"random functions rejected");
        Map<String,Complex> vars=new HashMap<>();vars.put("x",Complex.real(91));vars.put("y",Complex.real(-7));
        AdvancedPhasePortrait.Model isolated=AdvancedPhasePortrait.create("x","y",-5,5,-5,5,Expression.Angle.RAD,vars);
        isolated.trajectory(1,1,1,40,false);isolated.equilibrium(.1,.1);
        close(vars.get("x").re,91,1e-12,"physical memory X untouched");
        close(vars.get("y").re,-7,1e-12,"physical memory Y untouched");
        System.out.println("PASS: "+checks+" v4.21.24 direction fields, RK4, phase equilibria, CSV and invalid input assertions");
    }
}
