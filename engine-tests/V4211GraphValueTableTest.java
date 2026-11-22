import com.novacalc.app.math.*;
import java.util.*;

/** Pure JVM checks for Enhanced-only, side-effect-free graph sampling. */
public final class V4211GraphValueTableTest {
    static int checks;
    static void ok(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    static void near(double a,double b,String message){ok(Double.isFinite(a)&&Math.abs(a-b)<1e-8,message+" "+a+" expected "+b);}
    static void bad(Runnable action,String label){boolean failed=false;try{action.run();}catch(IllegalArgumentException ex){failed=true;}ok(failed,label);}
    public static void main(String[] args){
        Map<String,Complex> vars=new HashMap<>();vars.put("ans",Complex.real(77));vars.put("x",Complex.real(99));
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,vars);
        graph.add("x^2");graph.add("sin(x)");
        List<EnhancedGraphTable.Row> rows=EnhancedGraphTable.sample(graph,-1,1,3);
        ok(rows.size()==3,"three linked x rows");
        near(rows.get(0).x,-1,"start exact");near(rows.get(1).x,0,"center exact");near(rows.get(2).x,1,"last exact");
        near(rows.get(1).value(0),0,"quadratic center");near(rows.get(2).value(0),1,"quadratic end");
        near(rows.get(2).value(1),Math.sin(1),"trig value matches AST");
        ok(rows.get(0).columns()==2,"both ordinary curves included");
        ok(graph.formulas().size()==2,"functions preserved");
        near(graph.traceX(),0,"trace unchanged by sampling");
        near(vars.get("ans").re,77,"Ans memory untouched");
        near(vars.get("x").re,99,"x memory untouched");
        bad(()->EnhancedGraphTable.sample(graph,0,1,1),"too few rows rejected");
        bad(()->EnhancedGraphTable.sample(graph,0,1,22),"too many rows rejected");
        bad(()->EnhancedGraphTable.sample(graph,0,0,11),"zero width rejected");
        bad(()->EnhancedGraphTable.sample(graph,3,2,11),"reversed range rejected");
        bad(()->EnhancedGraphTable.sample(graph,Double.NaN,2,11),"nonfinite range rejected");
        bad(()->EnhancedGraphTable.sample(graph,0,1e100,11),"huge range rejected");
        try{rows.add(rows.get(0));throw new AssertionError("rows mutable");}catch(UnsupportedOperationException correct){checks++;}
        EnhancedGraphWorkspace holes=new EnhancedGraphWorkspace(Expression.Angle.RAD,null);
        holes.add("1/x");
        List<EnhancedGraphTable.Row> sampled=EnhancedGraphTable.sample(holes,-1,1,3);
        ok(Double.isNaN(sampled.get(1).value(0)),"undefined x=0 shown as missing value");
        near(sampled.get(0).value(0),-1,"valid left-hand value");
        EnhancedGraphWorkspace polar=new EnhancedGraphWorkspace(Expression.Angle.DEG,null);
        polar.addPolar("2",0,360);
        bad(()->EnhancedGraphTable.sample(polar,-5,5,11),"polar-only graph needs a y=f(x) function");
        System.out.println("PASS: "+checks+" v4.21.1 Enhanced graph-to-table engine assertions");
    }
}
