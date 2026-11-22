import com.novacalc.app.math.*;
import java.util.*;

public final class V42114LinkedCalculusTest {
    private static int assertions;
    static void check(boolean value,String message){assertions++;if(!value)throw new AssertionError(message);}
    static void near(double actual,double expected,double tolerance,String message){check(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,message+" actual="+actual);}
    static void bad(Runnable r,String message){boolean fails=false;try{r.run();}catch(RuntimeException expected){fails=true;}check(fails,message);}
    public static void main(String[] args){
        EnhancedGraphWorkspace graph=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        graph.add("x^2");AdvancedLinkedWorkbook sheet=new AdvancedLinkedWorkbook(graph);
        sheet.put("A2","2");sheet.put("B2","=graphf(1,A2)");
        sheet.put("C2","=graphd(1,A2)");sheet.put("D2","=graphi(1,$A$3,A2)");
        sheet.put("A3","0");
        near(sheet.evaluate("B2"),4,1e-12,"live graph value");
        near(sheet.evaluate("C2"),4,1e-4,"live derivative");
        near(sheet.evaluate("D2"),8.0/3,1e-5,"live integral");
        check(sheet.dependencies("C2").contains("graph-derivative"),"derivative dependency visible");
        check(sheet.dependencies("D2").contains("graph-integral"),"integral dependency visible");
        graph.replace(0,"x^3");
        near(sheet.evaluate("B2"),8,1e-12,"graph replacement updates f");
        near(sheet.evaluate("C2"),12,1e-3,"graph replacement updates derivative");
        near(sheet.evaluate("D2"),4,1e-5,"graph replacement updates integral");
        String previous=sheet.save();
        bad(()->sheet.put("C2","=graphd(1,A99)"),"invalid address rejected atomically");
        check(sheet.save().equals(previous),"invalid edit does not corrupt worksheet snapshot");
        sheet.sampleGraphCalculus(0,2,6);
        check(sheet.raw("B2").equals("=graphf(1,A2)"),"live sampled value formula");
        check(sheet.raw("C2").equals("=graphd(1,A2)"),"live sampled slope formula");
        check(sheet.raw("D2").equals("0"),"zero initial area literal");
        check(sheet.raw("D3").equals("=graphi(1,$A$2,A3)"),"live cumulative area formula");
        near(sheet.evaluate("B7"),8,1e-12,"last sampled y value");
        near(sheet.evaluate("D7"),4,1e-5,"last integrated cubic area");
        check(sheet.canUndo(),"worksheet history retained");
        sheet.undo();check(sheet.raw("A2").equals("2"),"undo new table");
        sheet.redo();check(sheet.raw("A2").equals("0.0"),"redo new table");
        String saved=sheet.save();
        AdvancedLinkedWorkbook loaded=AdvancedLinkedWorkbook.load(saved,graph);
        near(loaded.evaluate("D7"),4,1e-5,"live calculus persists through save/load");
        String stable=loaded.save();
        bad(()->loaded.sampleGraphCalculus(-1,1,80),"bounded rows");
        check(loaded.save().equals(stable),"invalid large table does not mutate saved data");
        bad(()->loaded.put("E2","=graphi(1,A2,A2)"),"zero integration interval rejected");
        check(loaded.raw("E2").isEmpty(),"failed integral edit rolled back");
        System.out.println("PASS: "+assertions+" v4.21.14 live graph calculus, atomic workbook and undo/persistence assertions");
    }
}
