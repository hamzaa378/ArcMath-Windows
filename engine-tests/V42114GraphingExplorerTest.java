import com.novacalc.app.math.*;
import java.util.*;

public final class V42114GraphingExplorerTest {
    private static int assertions;
    static void yes(boolean value,String message){assertions++;if(!value)throw new AssertionError(message);}
    static void near(double a,double b,double tolerance,String message){yes(Double.isFinite(a)&&Math.abs(a-b)<=tolerance,message+" actual="+a+" expected="+b);}
    static boolean has(AdvancedGraphExplorer.Report report,AdvancedGraphExplorer.Kind kind,double x,double tolerance){
        for(AdvancedGraphExplorer.Event event:report.events())
            if(event.kind==kind&&Math.abs(event.x-x)<tolerance)return true;
        return false;
    }
    static void rejected(Runnable action,String message){boolean thrown=false;try{action.run();}catch(RuntimeException expected){thrown=true;}yes(thrown,message);}
    public static void main(String[] args){
        Map<String,Complex> bindings=Collections.emptyMap();
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,bindings);
        graph.add("x^2-4");graph.add("x-1");
        AdvancedGraphExplorer.Report quadratic=AdvancedGraphExplorer.investigate(graph,0,-1,-5,5,640);
        yes(has(quadratic,AdvancedGraphExplorer.Kind.ROOT,-2,.002),"negative quadratic root");
        yes(has(quadratic,AdvancedGraphExplorer.Kind.ROOT,2,.002),"positive quadratic root");
        yes(has(quadratic,AdvancedGraphExplorer.Kind.MINIMUM,0,.002),"quadratic minimum");
        yes(!has(quadratic,AdvancedGraphExplorer.Kind.MAXIMUM,0,.1),"no fake quadratic maximum");
        yes(quadratic.csv().startsWith("kind,curve,x,y"),"machine readable event CSV");
        yes(quadratic.readable().contains("GRAPH EXPLORER"),"user readable event report");
        AdvancedGraphExplorer.Report crossings=AdvancedGraphExplorer.investigate(graph,0,1,-5,5,800);
        // x^2-4=x-1 => x=(1±sqrt(13))/2.
        near(crossings.events().stream().filter(e->e.kind==AdvancedGraphExplorer.Kind.INTERSECTION).count(),2,0,"two verified crossings");
        yes(has(crossings,AdvancedGraphExplorer.Kind.INTERSECTION,(1-Math.sqrt(13))/2,.002),"crossing one");
        yes(has(crossings,AdvancedGraphExplorer.Kind.INTERSECTION,(1+Math.sqrt(13))/2,.002),"crossing two");
        EnhancedGraphWorkspace touches=new EnhancedGraphWorkspace(Expression.Angle.RAD,bindings);
        touches.add("(x-0.713)^2");
        yes(has(AdvancedGraphExplorer.investigate(touches,0,-1,-2,2,400),
                AdvancedGraphExplorer.Kind.ROOT,.713,.002),"tangent root detected");
        EnhancedGraphWorkspace nearMiss=new EnhancedGraphWorkspace(Expression.Angle.RAD,bindings);
        nearMiss.add("x^2+0.001");
        yes(!has(AdvancedGraphExplorer.investigate(nearMiss,0,-1,-2,2,320),
                AdvancedGraphExplorer.Kind.ROOT,0,2),"positive minimum not root");
        EnhancedGraphWorkspace pole=new EnhancedGraphWorkspace(Expression.Angle.RAD,bindings);
        pole.add("1/x");
        AdvancedGraphExplorer.Report poles=AdvancedGraphExplorer.investigate(pole,0,-1,-1,1,400);
        yes(poles.events().stream().noneMatch(e->e.kind==AdvancedGraphExplorer.Kind.ROOT),"pole not reported as root");
        EnhancedGraphWorkspace cube=new EnhancedGraphWorkspace(Expression.Angle.RAD,bindings);
        cube.add("x^3");
        yes(has(AdvancedGraphExplorer.investigate(cube,0,-1,-2,2,600),
                AdvancedGraphExplorer.Kind.INFLECTION,0,.04),"cubic inflection");
        AdvancedGraphExplorer.FunctionTable table=AdvancedGraphExplorer.functionTable(graph,0,2,11);
        String[] lines=table.csv().trim().split("\\n");
        yes(lines.length==12,"function table header plus 11 rows");
        yes(lines[0].equals("x,f1,df1,area1,f2,df2,area2"),"per-curve slope and integral headers");
        String[] last=lines[11].split(",");
        near(Double.parseDouble(last[1]),0,1e-10,"table value at x=2");
        near(Double.parseDouble(last[2]),4,1e-3,"table derivative at x=2");
        near(Double.parseDouble(last[3]),-16.0/3,1e-6,"integral of x²-4 on 0..2");
        String before=graph.saveState();
        AdvancedGraphExplorer.functionTable(graph,0,2,32);
        AdvancedGraphExplorer.investigate(graph,0,-1,-5,5,600);
        yes(before.equals(graph.saveState()),"graph exploration is read-only");
        EnhancedGraphWorkspace param=new EnhancedGraphWorkspace(Expression.Angle.RAD,bindings);
        param.addParametric("t","t^2",-2,2);
        AdvancedGraphExplorer.FunctionTable paramTable=AdvancedGraphExplorer.curvedTable(param,0,9);
        yes(paramTable.csv().startsWith("t,x,y,dx_dt,dy_dt,slope,chord_length"),"parametric columns");
        String[] middle=paramTable.csv().split("\\n")[5].split(",");
        near(Double.parseDouble(middle[1]),0,1e-9,"parametric x at 0");
        near(Double.parseDouble(middle[2]),0,1e-9,"parametric y at 0");
        EnhancedGraphWorkspace polar=new EnhancedGraphWorkspace(Expression.Angle.RAD,bindings);
        polar.addPolar("1",0,2*Math.PI);
        near(polar.extraCoordinates(0,0)[0],1,1e-12,"polar coordinate x");
        near(polar.extraCoordinates(0,Math.PI/2)[1],1,1e-10,"polar coordinate y");
        yes(AdvancedGraphExplorer.curvedTable(polar,0,25).csv().split("\\n").length==26,"polar table rows");
        rejected(()->AdvancedGraphExplorer.curvedTable(polar,1,20),"invalid curve index");
        rejected(()->AdvancedGraphExplorer.functionTable(graph,1,1,20),"invalid range");
        rejected(()->AdvancedGraphExplorer.investigate(graph,0,0,0,2,120),"same curve invalid intersection");
        rejected(()->AdvancedGraphExplorer.investigate(graph,0,-1,0,2,5000),"bounded scanning effort");
        rejected(()->polar.extraCoordinates(0,-1),"out-of-domain parameter rejected");
        System.out.println("PASS: "+assertions+" v4.21.14 graph event detection, CSV, curved tables, safety and read-only assertions");
    }
}
