import com.novacalc.app.math.*;
/** Pure Java regression. The numerical evaluator is not modified by this release. */
public final class V42132GroupingAndStatsMathTest {
    private static int tests;
    private static void ok(boolean yes,String reason){tests++;if(!yes)throw new AssertionError(reason);}
    private static void close(double actual,double expected,String reason){ok(Math.abs(actual-expected)<1e-10,reason+": "+actual);}
    private static double eval(String s){return Expression.eval(s,Expression.Angle.DEG).re;}
    private static void grouping(){
        MathIOEditingSession e=new MathIOEditingSession();
        e.loadLegacy("2+3",0);e.insert("(");
        ok(e.source().equals("(2+3"),"opening group incorporates existing suffix");
        ok(e.caret()==1,"caret starts in group");
        for(int i=2;i<=4;i++){ok(e.navigate("RIGHT"),"RIGHT can traverse suffix character "+i);ok(e.caret()==i,"caret at "+i);}
        e.closeTemplate();ok(e.source().equals("(2+3)"),"close completes left-inserted group");
        close(eval(e.source()),5,"group evaluates correctly");
        e.insert("×");e.insert("2");
        ok(e.source().equals("(2+3)×2"),"append outside closed group");
        close(eval(e.source()),10,"grouped multiplication");
        ok(e.undo(),"undo last typed character");ok(e.source().equals("(2+3)×"),"undo retains grouped tree");
        ok(e.redo(),"redo last typed character");ok(e.source().equals("(2+3)×2"),"redo restores correctly");
        e.loadLegacy("(2+3)",0);e.insert("(");
        ok(e.source().equals("((2+3)"),"outer nested bracket");
        e.placeCaret(e.source().length());e.closeTemplate();
        ok(e.source().equals("((2+3))"),"nested closing bracket");
        close(eval(e.source()),5,"nested evaluation");
        e.loadLegacy("2+3",1);e.insert("(");
        ok(e.source().equals("2(+3"),"opening a group midway preserves source suffix");
        e.placeCaret(e.source().length());e.closeTemplate();
        ok(e.source().equals("2(+3)"),"middle group closes without shifting text");
        close(eval(e.source()),6,"implicit multiplication with group");
        e.loadLegacy("4×5",0);e.insert("(");e.placeCaret(e.source().length());e.closeTemplate();
        ok(e.source().equals("(4×5)"),"multiplicative brackets");close(eval(e.source()),20,"mul evaluation");
        e.loadLegacy("(2+3)",e.source().length());
        e.insert("(");e.insert("4");e.closeTemplate();
        ok(e.source().equals("(2+3)(4)"),"adjacent closed groups");
        close(eval(e.source()),20,"implicit group multiplication");
        e.loadLegacy("1E-3+2",0);e.insert("(");e.placeCaret(e.source().length());e.closeTemplate();
        close(eval(e.source()),2.001,"scientific exponent sign remains part of number");
        e.loadLegacy("sin(30)+2",0);e.insert("(");e.placeCaret(e.source().length());e.closeTemplate();
        close(eval(e.source()),2.5,"nested function within group");
        e.loadLegacy("2+3",0);e.insert("(");e.placeCaret(2);e.closeTemplate();
        ok(e.source().equals("(2)+3"),"closing group before existing suffix");
        close(eval(e.source()),5,"mid-expression closing correct");
    }
    private static void stats(){
        StatisticsTable t=new StatisticsTable(false,false,false);
        t.set(0,0,2);t.set(1,0,4);t.set(2,0,6);
        StatisticsTable.Summary summary=t.summary();
        ok(Math.abs(summary.meanX-4)<1e-12,"mean unchanged");
        java.util.List<StatisticsResultLayout.Row> rows=StatisticsResultLayout.cw(summary,false);
        ok(rows.get(0).label.equals("x̄"),"first statistical label retained");
        ok(rows.stream().anyMatch(r->r.label.equals("σx")),"sigma label retained");
        ok(rows.stream().anyMatch(r->r.label.equals("n")&&r.value==3),"count unchanged");
    }
    public static void main(String[]args){grouping();stats();System.out.println("PASS: "+tests+" v4.21.32 grouping, evaluation and statistics assertions");}
}
