import com.novacalc.app.math.*;
import java.util.*;

/** End-to-end pure Java checks for v4.21.13 integrated Advanced workspace.
 * Assertions are explicit, including atomic failure paths and live bindings. */
public final class V42113IntegratedAdvancedCoreTest {
    private static int tests;
    private static void yes(boolean condition,String message){tests++;if(!condition)throw new AssertionError(message);}
    private static void near(double a,double b,double eps,String message){yes(Math.abs(a-b)<=eps,message+": "+a+" expected "+b);}
    private static void fails(Runnable action,String message){boolean failed=false;
        try{action.run();}catch(RuntimeException expected){failed=true;}
        yes(failed,message);
    }
    public static void main(String[] args){
        yes(AdvancedPolynomialCas.solve("GCD","x^3-3*x^2+3*x-1","x^2-2*x+1")
            .contains("x^2 - 2x + 1"),"exact polynomial gcd");
        yes(AdvancedPolynomialCas.solve("DEFINITE_INTEGRAL","x^2","0,3").contains("= 9"),"exact integral x^2");
        yes(AdvancedPolynomialCas.solve("DEFINITE_INTEGRAL","3*x^2+1","-1,1").contains("= 4"),"rational integration");
        yes(AdvancedPolynomialCas.solve("DEFINITE_INTEGRAL","x","1.5,2.5").contains("= 2"),"decimal exact integration");
        fails(()->AdvancedPolynomialCas.solve("DEFINITE_INTEGRAL","x^2","garbage"),"invalid exact bounds");
        fails(()->AdvancedPolynomialCas.solve("GCD","0","0"),"undefined gcd");
        AdvancedGeometryScene geometry=new AdvancedGeometryScene();
        geometry.putPoint("A",0,0);geometry.putPoint("B",4,0);
        geometry.constructMidpoint("A","B","M");
        yes(!geometry.isEditablePoint("M"),"derived point is not draggable");
        yes(geometry.isEditablePoint("A"),"base point draggable");
        geometry.putPoint("B",6,0);near(geometry.point("M").x,3,1e-12,"dependent midpoint updates");
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,new HashMap<>());
        graph.add("x^2");
        AdvancedLinkedWorkbook book=new AdvancedLinkedWorkbook(graph);book.attachGeometry(geometry);
        book.put("A2","2");book.put("A3","3");book.put("A4","4");
        book.put("B2","=graphf(1,A2)");
        near(book.evaluate("B2"),4,1e-12,"initial graph link");
        yes(book.fillDown("B2",4)==2,"graph link fill count");
        yes(book.raw("B4").equals("=graphf(1,A4)"),"graph ref adjusted");
        near(book.evaluate("B4"),16,1e-12,"graph link final row");
        book.put("C2","=B2+$A$2");
        book.fillDown("C2",4);
        yes(book.raw("C4").equals("=B4+$A$2"),"absolute row and column anchors preserved");
        near(book.evaluate("C4"),18,1e-12,"absolute reference evaluates");
        book.put("D2","=geox(M)+geoy(M)");
        near(book.evaluate("D2"),3,1e-12,"geometry references evaluate");
        geometry.putPoint("B",10,0);
        near(book.evaluate("D2"),5,1e-12,"geometry reference changes live");
        graph.replace(0,"x^3");
        near(book.evaluate("B4"),64,1e-12,"graph replacement updates sheet formulas");
        String saved=book.save();
        AdvancedLinkedWorkbook loaded=AdvancedLinkedWorkbook.load(saved,graph);loaded.attachGeometry(geometry);
        near(loaded.evaluate("B4"),64,1e-12,"ALW1 state round trip");
        yes(book.dependencies("B2").contains("graph:1"),"graph dependency inspect");
        yes(book.dependencies("C4").contains("A2"),"absolute dependency inspect");
        yes(book.dependencies("D2").contains("geometry:M"),"geometry dependency inspect");
        String originalA2=book.raw("A2"),originalB2=book.raw("B2");
        long oldRevision=book.revision();
        fails(()->book.paste("A2","7\t=B2+1"),"circular pasted formula rejected");
        yes(book.revision()==oldRevision,"failed paste cannot advance worksheet revision");
        yes(book.raw("A2").equals(originalA2)&&book.raw("B2").equals(originalB2),"failed paste atomic rollback");
        fails(()->book.paste("L64","3\t4"),"off-sheet rectangle rejected");
        fails(()->book.paste("A2","3\t=1/0"),"invalid calculation rejected");
        yes(book.raw("A2").equals(originalA2),"invalid numeric paste preserved source");
        int count=book.paste("F2","1\t2\n3\t4");yes(count==4,"valid TSV pasted");
        near(book.evaluate("G3"),4,1e-12,"valid TSV calculation");
        yes(book.canUndo(),"undo history populated");book.undo();
        yes(book.raw("G3").isEmpty(),"undo paste restores all cells");
        book.redo();near(book.evaluate("G3"),4,1e-12,"redo restores block");
        book.put("H2","=G2*2");yes(book.fillDown("H2",3)==1,"fill relative formula");
        near(book.evaluate("H3"),8,1e-12,"shifted formula real result");
        fails(()->book.fillDown("H2",65),"fill off-sheet rejected");
        String beforeBadFill=book.raw("H3");
        book.put("I2","=A64");
        fails(()->book.fillDown("I2",3),"fill creates invalid reference");
        yes(book.raw("I3").isEmpty(),"invalid fill atomic rollback");
        yes(book.raw("H3").equals(beforeBadFill),"failed fill doesn't modify other cells");
        for(int i=0;i<60;i++){
            String cell="J"+(i%8+2);String previous=book.raw(cell);
            book.put(cell,Integer.toString(i+17));
            book.undo();yes(book.raw(cell).equals(previous),"undo after bounded history iteration "+i);
            book.redo();yes(book.raw(cell).equals(Integer.toString(i+17)),"redo after bounded history iteration "+i);
        }
        String script="def square(t) = t^2\ndef inc(z) = z+1\nprint square(5)\nprint inc(square(2))\nplot square(x)\ntable square(x) from 1 to 3 step 1";
        AdvancedMathScript.Result run=AdvancedMathScript.run(script,Expression.Angle.RAD,new HashMap<>());
        yes(run.text.contains("square(5) = 24.999"),"defined function evaluated");
        yes(run.text.contains("5.0"),"nested function call evaluated");
        yes(run.plots.size()==1&&!run.plots.get(0).contains("square("),"plot freezes defined functions");
        yes(run.tableCsv.contains("3.0,9.0"),"table uses defined function");
        fails(()->AdvancedMathScript.run("def f(t)=f(t)\nprint f(2)",Expression.Angle.RAD,new HashMap<>()),"recursive function prevented");
        fails(()->AdvancedMathScript.run("def sin(t)=t\nprint sin(2)",Expression.Angle.RAD,new HashMap<>()),"builtin function redefinition prevented");
        String archive=AdvancedWorkspaceArchive.pack(graph.saveState(),geometry.save(),book.save(),script,"last result");
        AdvancedWorkspaceArchive opened=AdvancedWorkspaceArchive.unpack(archive);
        EnhancedGraphWorkspace restored=EnhancedGraphWorkspace.restoreState(opened.graph,new HashMap<>());
        AdvancedGeometryScene recoveredGeo=AdvancedGeometryScene.load(opened.geometry);
        AdvancedLinkedWorkbook recovered=AdvancedLinkedWorkbook.load(opened.worksheet,restored);
        recovered.attachGeometry(recoveredGeo);
        near(recovered.evaluate("B4"),64,1e-12,"unified archive preserves live graph link");
        near(recovered.evaluate("D2"),5,1e-12,"unified archive preserves geometry link");
        yes(opened.script.equals(script)&&opened.lastResult.equals("last result"),"archive stores program and reusable result");
        String corrupted=archive.substring(0,archive.length()-2)+"xx";
        fails(()->AdvancedWorkspaceArchive.unpack(corrupted),"corrupted archive cannot overwrite state");
        fails(()->AdvancedWorkspaceArchive.unpack("AWS1:0:abcd"),"invalid CRC caught");
        fails(()->AdvancedWorkspaceArchive.pack("", "", "", "x".repeat(16001),""),"oversize program rejected");
        AdvancedResultShelf shelf=new AdvancedResultShelf();
        for(int i=0;i<30;i++)shelf.add("Result "+i,"value "+i);
        yes(shelf.size()==12,"result shelf bounded");
        yes(shelf.latest().contains("value 29"),"result shelf latest retained");
        yes(shelf.entries().get(0).contains("value 18"),"result shelf drops oldest");
        System.out.println("PASS: "+tests+" v4.21.13 integrated core, live synchronization, atomic editing, CAS, scripts and archive assertions");
    }
}
