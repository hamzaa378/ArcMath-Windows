import com.novacalc.app.math.*;
import java.util.*;
/** C->D->B increment tests: exact limits, named workspaces, linked graph/table. */
public final class V42122EngineeringTest {
    private static int checks=0;
    static void ok(boolean b,String message){checks++;if(!b)throw new AssertionError(message);}
    static void fail(Runnable code,String label){boolean thrown=false;
        try{code.run();}catch(IllegalArgumentException expected){thrown=true;}ok(thrown,label);
    }
    public static void main(String[] ignored){
        AdvancedRationalLimits.Result hole=AdvancedRationalLimits.evaluate("x^2-1","x-1","1");
        ok(hole.finite&&hole.twoSided.equals("2")&&hole.classification.contains("removable"),"exact removable hole");
        ok(AdvancedRationalLimits.evaluate("(x-2)^3","(x-2)^2","2").twoSided.equals("0"),"remaining zero after cancelling repeated factors");
        AdvancedRationalLimits.Result pole=AdvancedRationalLimits.evaluate("1","x-2","2");
        ok(!pole.finite&&pole.left.equals("-infinity")&&pole.right.equals("+infinity")&&
            pole.twoSided.contains("does not exist"),"opposite one-sided pole");
        AdvancedRationalLimits.Result even=AdvancedRationalLimits.evaluate("1","(x-2)^2","2");
        ok(even.left.equals("+infinity")&&even.right.equals("+infinity")&&
            even.twoSided.equals("+infinity"),"even pole both sides positive");
        ok(AdvancedRationalLimits.evaluate("1","x^2","0").twoSided.equals("+infinity"),"even order at zero");
        ok(AdvancedRationalLimits.evaluate("3*x^2","2*x^2","inf").twoSided.equals("3/2"),"exact infinity ratio");
        ok(AdvancedRationalLimits.evaluate("3*x^3","x^2","-inf").twoSided.equals("-infinity"),"negative infinity odd power");
        ok(AdvancedRationalLimits.evaluate("3*x^3","x^2","inf").twoSided.equals("+infinity"),"positive infinity odd power");
        ok(AdvancedRationalLimits.evaluate("x","x^3","-inf").twoSided.equals("0"),"zero at infinity");
        ok(AdvancedRationalLimits.evaluate("0","x-1","1").twoSided.equals("0"),"zero numerator near hole");
        fail(()->AdvancedRationalLimits.evaluate("x","0","0"),"identically zero denominator rejected");
        fail(()->AdvancedRationalLimits.evaluate("sin(x)","x","0"),"unsupported transcendental function rejected");
        fail(()->AdvancedRationalLimits.evaluate("x","x","NaN"),"non-rational point rejected");
        for(int n=1;n<=9;n++){
            AdvancedRationalLimits.Result r=AdvancedRationalLimits.evaluate("(x-3)^"+n,"x-3","3");
            ok((n==1?r.twoSided.equals("1"):r.twoSided.equals("0")),"power cancellation "+n);
        }
        java.util.Random rand=new java.util.Random(42122);
        for(int j=0;j<210;j++){
            int a=rand.nextInt(21)-10,b=rand.nextInt(19)-9,x=rand.nextInt(13)-6;
            // Exact ratio of p=(x-a)(x+b), q=x-a, at x=a.
            String p="(x-("+a+"))*(x+("+b+"))";
            // Parser does not implement unary subtraction with parentheses? It does.
            String q="x-("+a+")";
            AdvancedRationalLimits.Result result=AdvancedRationalLimits.evaluate(p,q,Integer.toString(a));
            ok(result.twoSided.equals(Integer.toString(a+b)),"exact randomized rational removable limit "+j);
        }
        // Named snapshots: validate all sections, do not lose old entries on failed mutation.
        AdvancedGeometryScene geo=new AdvancedGeometryScene();geo.putPoint("A",1,2);
        AdvancedLinkedWorkbook sheet=new AdvancedLinkedWorkbook(null);
        AdvancedProjectCatalog catalog=new AdvancedProjectCatalog();
        for(int i=0;i<6;i++){
            geo.putPoint("A",i,i*2);
            String snap=AdvancedWorkspaceArchive.pack("",geo.save(),sheet.save(),"","project "+i);
            catalog.put("Project "+i,snap);
            ok(AdvancedWorkspaceArchive.unpack(catalog.get("Project "+i)).lastResult.equals("project "+i),
                "named snapshot stored and validated");
        }
        ok(catalog.count()==6,"six bounded catalog slots");
        fail(()->catalog.put("Seventh",catalog.get("Project 0")),"seventh project refused");
        fail(()->catalog.put("Project 0","AWS1:corrupted"),"invalid overwrite refused");
        ok(AdvancedWorkspaceArchive.unpack(catalog.get("Project 0")).lastResult.equals("project 0"),
            "failed overwrite preserves original");
        catalog.rename("Project 0","Renamed 0");
        ok(catalog.names().get(0).equals("Renamed 0"),"rename preserves insertion order");
        fail(()->catalog.rename("Renamed 0","Project 1"),"duplicate name refused");
        String saved=catalog.save();
        AdvancedProjectCatalog recovered=AdvancedProjectCatalog.load(saved);
        ok(recovered.count()==6&&recovered.get("Renamed 0").equals(catalog.get("Renamed 0")),
            "catalog saved and restored");
        fail(()->AdvancedProjectCatalog.load(saved.substring(0,saved.length()-1)+"z"),"checksum tamper refused");
        recovered.remove("Project 5");ok(recovered.count()==5&&catalog.count()==6,"catalog copies independent");
        fail(()->catalog.remove("missing"),"missing name refused");
        fail(()->catalog.put("bad:name",catalog.get("Renamed 0")),"invalid project name refused");
        ok(AdvancedProjectCatalog.load(null).count()==0,"empty preferences backwards compatible");
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x^2");graph.add("1/x");graph.add("2*x+1");
        String graphBefore=graph.saveState();
        AdvancedGraphTableInspector.Snapshot sampled=AdvancedGraphTableInspector.sample(graph,-2,2,5);
        ok(sampled.rows.size()==5&&sampled.formulas.size()==3,"multi-curve linked table");
        ok(sampled.rows.get(2).x==0&&Double.isNaN(sampled.rows.get(2).y[1]),
            "undefined values are preserved as table gaps");
        ok(sampled.csv().contains("x,f1,f2,f3")&&sampled.csv().split("\\n").length==6,
            "full CSV from linked table");
        ok(sampled.nearestRow(0.1)==2,"nearest row to trace X");
        ok(sampled.nearestRow(-30)==0,"out-of-bounds trace selects first row");
        ok(graphBefore.equals(graph.saveState()),"table sampling never mutates graph state");
        fail(()->AdvancedGraphTableInspector.sample(graph,0,1,82),"too many rows refused");
        fail(()->AdvancedGraphTableInspector.sample(graph,1,-1,2),"reversed X range refused");
        fail(()->AdvancedGraphTableInspector.sample(graph,0,1,1),"single-row table refused");
        fail(()->AdvancedGraphTableInspector.sample(graph,Double.NaN,1,10),"NaN lower bound refused");
        for(int i=0;i<250;i++){
            double left=-10+rand.nextDouble()*8,right=left+.1+rand.nextDouble()*5;
            AdvancedGraphTableInspector.Snapshot t=AdvancedGraphTableInspector.sample(graph,left,right,10);
            ok(t.rows.size()==10,"randomized linked table row count");
            ok(Math.abs(t.rows.get(0).x-left)<1e-10,"randomized left endpoint");
            ok(Math.abs(t.rows.get(9).x-right)<1e-10,"randomized right endpoint");
            for(AdvancedGraphTableInspector.Row row:t.rows){
                ok(Math.abs(row.y[0]-row.x*row.x)<1e-9,"randomized graph-table match");
            }
        }
        System.out.println("PASS: "+checks+" v4.21.22 C-D-B exact rational limits, named projects and synchronized graph-table tests");
    }
}
