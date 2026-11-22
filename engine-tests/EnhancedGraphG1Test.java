import com.novacalc.app.math.*;
import java.util.*;

/** Distinct Enhanced G1/G2-smoke suite. Not physical hardware acceptance. */
public final class EnhancedGraphG1Test {
    private static int checks;
    private static void yes(boolean condition,String reason){checks++;if(!condition)throw new AssertionError(reason);}
    private static void eq(double actual,double expected,double tolerance,String reason){
        yes(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,
                reason+" expected "+expected+" observed "+actual);
    }
    private interface Operation {void call();}
    private static void invalid(Operation op,String why){
        boolean failed=false;
        try{op.call();}catch(IllegalArgumentException ex){failed=true;}
        yes(failed,why);
    }
    private static EnhancedGraphWorkspace workspace(){
        return new EnhancedGraphWorkspace(Expression.Angle.RAD,null);
    }
    public static void main(String[] args){
        HashMap<String,Complex> memory=new HashMap<>();
        memory.put("a",Complex.real(3));memory.put("x",Complex.real(85));
        memory.put("ans",Complex.real(9));
        EnhancedGraphWorkspace g=new EnhancedGraphWorkspace(Expression.Angle.RAD,memory);
        invalid(()->g.scene(),"empty graph cannot render");
        g.add("a*x+1");
        EnhancedGraphWorkspace.Scene base=g.scene();
        yes(base.curves.size()==1,"one series");
        yes(base.curves.get(0).y.length==EnhancedGraphWorkspace.POINTS,"bounded sampling");
        eq(g.value(0,2),7,1e-12,"variable binding");
        eq(memory.get("x").re,85,0,"graph does not mutate caller x");
        eq(memory.get("ans").re,9,0,"graph does not mutate Ans");
        invalid(()->g.add("a*x+1"),"duplicate rejected");
        g.add("sin(x)");
        eq(g.value(1,Math.PI/2),1,1e-12,"radian sine");
        g.add("cos(x)");g.add("x^2");
        invalid(()->g.add("x^3"),"four series maximum");
        yes(g.formulas().size()==4,"four graphs available");
        boolean readonly=false;try{g.formulas().add("x");}catch(UnsupportedOperationException expected){readonly=true;}yes(readonly,"external formula edit prohibited");
        g.replace(3,"x^3");
        eq(g.value(3,-2),-8,1e-12,"replace series");
        invalid(()->g.replace(3,"sin(x)"),"replace duplicate rejected");
        g.remove(2);
        yes(g.formulas().size()==3,"remove series");
        g.trace(2);g.zoom(.5);
        eq(g.minX(),-3,1e-12,"zoom centered on trace minimum");
        eq(g.maxX(),7,1e-12,"zoom centered on trace maximum");
        g.pan(.25);
        eq(g.minX(),-.5,1e-12,"pan increments coordinate window");
        eq(g.traceX(),4.5,1e-12,"pan preserves cursor relative location");
        g.trace(-100);eq(g.traceX(),g.minX(),1e-12,"trace clamps to low bound");
        g.trace(100);eq(g.traceX(),g.maxX(),1e-12,"trace clamps to upper bound");
        g.toggleGrid();yes(!g.scene().grid,"grid toggle");
        g.yWindow(-5,5);eq(g.scene().minY,-5,0,"manual ymin");
        eq(g.scene().maxY,5,0,"manual ymax");
        g.autoFit();yes(g.scene().maxY!=5,"auto fit resumes");
        g.reset();eq(g.minX(),-10,0,"reset xmin");eq(g.maxX(),10,0,"reset xmax");
        invalid(()->g.window(-10,-10),"equal bounds rejected");
        invalid(()->g.window(10,-10),"reversed bounds rejected");
        invalid(()->g.window(Double.NaN,1),"nan bounds rejected");
        invalid(()->g.window(0,1e13),"oversized span rejected");
        invalid(()->g.yWindow(5,5),"equal Y rejected");
        invalid(()->g.zoom(0),"zero zoom rejected");
        invalid(()->g.zoom(Double.POSITIVE_INFINITY),"infinite zoom rejected");
        invalid(()->g.pan(Double.NaN),"nan pan rejected");
        invalid(()->g.trace(Double.NaN),"nan trace rejected");
        invalid(()->g.add("ranint(1,10)"),"random function rejected");
        invalid(()->g.add("  "),"blank formula rejected");
        invalid(()->g.remove(8),"invalid remove index");
        EnhancedGraphWorkspace slope=workspace();slope.add("x^2-4");
        eq(slope.root(0),-2,1e-6,"bracketed quadratic root at default cursor");
        eq(slope.derivative(0,3),6,1e-3,"finite difference derivative");
        eq(slope.derivative(0,0),0,1e-3,"flat derivative");
        EnhancedGraphWorkspace x=workspace();x.add("x");x.add("2-x");
        eq(x.intersection(0,1),1,1e-7,"two function intersection");
        eq(x.value(1,1),1,1e-12,"intersection ordinate");
        EnhancedGraphWorkspace pole=workspace();pole.add("1/x");
        invalid(()->pole.root(0),"pole does not create false root");
        EnhancedGraphWorkspace.Scene discontinuous=pole.scene();
        int disconnected=0;
        for(int i=1;i<discontinuous.curves.get(0).connect.length;i++)
            if(!discontinuous.curves.get(0).connect[i])disconnected++;
        yes(disconnected>0,"pole samples do not join across discontinuity");
        EnhancedGraphWorkspace domain=workspace();domain.add("sqrt(x)");
        EnhancedGraphWorkspace.Scene d=domain.scene();
        yes(Double.isNaN(d.curves.get(0).y[0]),"complex domain omitted from real plot");
        eq(domain.value(0,4),2,1e-10,"sqrt positive domain");
        EnhancedGraphWorkspace none=workspace();none.add("sqrt(-x^2-1)");
        invalid(()->none.scene(),"no real samples reported");
        EnhancedGraphWorkspace constant=workspace();constant.add("5");
        yes(constant.scene().minY<5&&constant.scene().maxY>5,"constant padded");
        EnhancedGraphWorkspace deg=new EnhancedGraphWorkspace(Expression.Angle.DEG,null);
        deg.add("sin(x)");eq(deg.value(0,90),1,1e-10,"degree angle mode");
        System.out.println("PASS: "+checks+" Enhanced graph engine G1 and numerical G2-smoke assertions");
    }
}
