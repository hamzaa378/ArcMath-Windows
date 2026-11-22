import com.novacalc.app.math.*;
import java.util.*;

/** Bounded numerical workbook, invalid-domain and graph immutability tests. */
public final class V42110AdvancedAnalysisLabTest {
    private static int n;
    private static void ok(boolean condition,String description){n++;if(!condition)throw new AssertionError(description);}
    private static void near(double expected,double actual,double tol,String description){
        ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=tol,description+" got "+actual);
    }
    private static void fails(Runnable action,String description){
        try{action.run();throw new AssertionError("Expected failure: "+description);}
        catch(IllegalArgumentException expected){n++;}
    }
    private static EnhancedGraphWorkspace graph(String formula){
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add(formula);return graph;
    }
    public static void main(String[]args){
        EnhancedGraphWorkspace squared=graph("x^2");
        String before=squared.saveState();
        AdvancedAnalysisLab.Report report=AdvancedAnalysisLab.analyze(squared,0,0,2,21);
        ok(report.rows().size()==21,"21 rows");
        near(8./3,report.netArea(),1e-5,"quadratic integral");
        near(1,report.rows().get(10).y,1e-12,"quadratic midpoint");
        near(2,report.rows().get(10).slope,1e-5,"quadratic derivative");
        near(0,report.rows().get(0).signedArea,1e-12,"zero initial area");
        ok(report.csv().startsWith("x,f(x),slope_estimate,signed_area_from_start\n"),"CSV columns");
        ok(report.csv().split("\n").length==22,"21 CSV data rows");
        ok(report.readable().contains("Signed area"),"readable summary");
        ok(squared.saveState().equals(before),"analysis never modifies graph persistence");
        for(int k=2;k<=81;k++){
            AdvancedAnalysisLab.Report r=AdvancedAnalysisLab.analyze(squared,0,-2,2,k);
            ok(r.rows().size()==k,"count "+k);
            near(16./3,r.netArea(),1e-4,"symmetric quadratic area" );
        }
        EnhancedGraphWorkspace sine=graph("sin(x)");
        AdvancedAnalysisLab.Report integral=AdvancedAnalysisLab.analyze(sine,0,0,Math.PI,31);
        near(2,integral.netArea(),2e-6,"sine integral");
        near(1,integral.rows().get(0).slope,1e-5,"sine slope at zero");
        AdvancedAnalysisLab.Report backwards=AdvancedAnalysisLab.analyze(sine,0,-Math.PI,0,31);
        near(-2,backwards.netArea(),2e-6,"negative sine area");
        EnhancedGraphWorkspace linear=graph("3*x+2");
        AdvancedAnalysisLab.Report tiny=AdvancedAnalysisLab.analyze(linear,0,0,10,2);
        near(3,tiny.rows().get(0).slope,1e-5,"linear start slope");
        near(3,tiny.rows().get(1).slope,1e-5,"linear end slope");
        near(170,tiny.netArea(),1e-7,"linear exact trapezoid area");
        EnhancedGraphWorkspace cusp=graph("abs(x)");
        AdvancedAnalysisLab.Report c=AdvancedAnalysisLab.analyze(cusp,0,-1,1,11);
        ok(Double.isNaN(c.rows().get(5).slope),"cusp slope undefined");
        near(1,c.netArea(),1e-6,"absolute area");
        EnhancedGraphWorkspace pole=graph("1/x");
        fails(()->AdvancedAnalysisLab.analyze(pole,0,-1,1,11),"pole rejected");
        fails(()->AdvancedAnalysisLab.analyze(squared,0,0,1,1),"too few rows");
        fails(()->AdvancedAnalysisLab.analyze(squared,0,0,1,82),"too many rows");
        fails(()->AdvancedAnalysisLab.analyze(squared,0,1,0,11),"reverse range");
        fails(()->AdvancedAnalysisLab.analyze(squared,0,0,0,11),"zero range");
        fails(()->AdvancedAnalysisLab.analyze(squared,0,0,Double.NaN,11),"invalid end");
        fails(()->AdvancedAnalysisLab.analyze(squared,1,0,1,11),"missing plot");
        fails(()->AdvancedAnalysisLab.analyze(null,0,0,1,11),"missing graph");
        fails(()->AdvancedAnalysisLab.analyze(graph("sqrt(x)"),0,-1,1,11),"invalid domain");
        for(int k=0;k<20;k++){
            double from=-3+k*.08,to=from+1.2;
            AdvancedAnalysisLab.Report r=AdvancedAnalysisLab.analyze(linear,0,from,to,17);
            near(3,r.rows().get(6).slope,1e-5,"translated linear slope "+k);
            near(1.5*(to*to-from*from)+2*(to-from),r.netArea(),1e-6,"linear integral "+k);
        }
        System.out.println("PASS: "+n+" v4.21.10 Advanced Analysis Lab numerical, export, validation and isolation assertions");
    }
}
