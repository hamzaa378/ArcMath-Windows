import com.novacalc.app.math.*;

/** Focused v2.4 regression: CW spreadsheet settings and syntax-aware MathIO. */
public final class V24ParityRegressionTest {
    private static int checks;
    private static void yes(boolean condition,String name){checks++;if(!condition)throw new AssertionError(name);}
    private static void eq(double actual,double expected,String name){
        yes(Double.isFinite(actual)&&Math.abs(actual-expected)<1e-8,name+" expected "+expected+" got "+actual);
    }
    private static void problem(Runnable fn,String title){
        checks++;try{fn.run();throw new AssertionError(title+" should fail");}
        catch(IllegalArgumentException expected){}
    }
    private static void sheet(){
        SheetMath s=new SheetMath();
        yes(s.isAutoCalc(),"CW initial Auto Calc defaults On");
        yes(s.used()==0,"sheet initially empty");
        s.put("A1","10");s.put("B1","=A1*2");s.put("C1","=B1+1");
        eq(s.displayed("A1"),10,"displayed constant");
        eq(s.displayed("B1"),20,"live B1 formula");
        eq(s.displayed("C1"),21,"live chained formula");
        yes(s.recalculate()==3,"recalculate counts populated cells");
        s.setAutoCalc(false);
        yes(!s.isAutoCalc(),"Auto Calc Off");
        s.put("A1","30");
        eq(s.displayed("A1"),30,"edited cell immediately updated");
        eq(s.evaluate("B1"),60,"raw formula evaluation remains current");
        eq(s.displayed("B1"),20,"dependent cached while Auto Calc Off");
        eq(s.displayed("C1"),21,"transitive dependent cached while Auto Calc Off");
        yes(s.recalculate()==3,"explicit Recalculate traverses all active cells");
        eq(s.displayed("B1"),60,"dependent refreshed manually");
        eq(s.displayed("C1"),61,"chained dependent refreshed manually");
        s.put("A1","-4");
        eq(s.displayed("B1"),60,"manual mode retains prior formula result");
        s.setAutoCalc(true);
        yes(s.isAutoCalc(),"Auto Calc On");
        eq(s.displayed("B1"),-8,"auto re-evaluates dependent formula");
        eq(s.displayed("C1"),-7,"auto re-evaluates chain");
        // Copy and absolute references
        s.put("A2","=A1+1");s.copy("A2","B2");
        eq(s.evaluate("B2"),-7,"relative copy shifts A1 to B1");
        s.put("D1","=$A$1*2");s.copy("D1","E2");
        eq(s.evaluate("E2"),-8,"absolute reference is preserved");
        // Editing must not turn "12" into "1.02": constants remain numeric values.
        s.put("A3","12");eq(s.displayed("A3"),12,"two-digit constant");
        s.put("A4","12345678915");
        eq(s.displayed("A4"),12345678920d,"numeric constants are stored to ten significant digits");
        String commandHeavy="="+"sin(".repeat(20)+"1"+")".repeat(20);
        yes(commandHeavy.length()>49,"test formula exceeds 49 literal characters");
        s.put("E5",commandHeavy);
        yes(s.get("E5").equals(commandHeavy),"function tokens counted as single calculator input bytes");
        problem(()->s.put("E5","="+"x".repeat(49)),"49-byte command-input limit still enforced");
        problem(()->s.put("A1","not_a_number"),"reject invalid constant without changing previous");
        eq(s.displayed("A1"),-4,"invalid edit rollback");
        // Reset clears both data and stale calculated-value cache.
        s.setAutoCalc(false);s.clear();
        yes(s.used()==0,"clear empties grid");
        eq(s.displayed("B1"),0,"clear removes cached B1");
        s.put("A1","7");s.put("B1","=A1+2");
        eq(s.displayed("B1"),9,"new cell with Auto Calc Off is calculable");
        s.put("A1","9");eq(s.displayed("B1"),9,"new dependency stays stale");
        s.recalculate();eq(s.displayed("B1"),11,"manual recalculation after clear");
        problem(()->s.put("F1","2"),"reject invalid spreadsheet column");
        problem(()->s.put("A46","2"),"reject invalid row");
        problem(()->s.put("A1","="+"1".repeat(49)),"reject more than 49 chars");
        // When cyclic formulas are present, recalc must not crash the entire sheet.
        s.put("C3","=D3+1");s.put("D3","=C3+1");
        yes(s.recalculate()>=4,"recalculate is resilient to one bad cell");
        problem(()->s.displayed("C3"),"cyclic cell is an error rather than a number");
    }
    private static void mathIO(){
        String[] examples={"1+2^(3)","12-3^(4)","5×sqrt(9)^(2)","(1+2)^(3)","2+(3)/(4)",
            "sqrt((1)/(2)+3^(2))","mixed(2,3,4)^(2)","3+2^(3)+7^(2)","2÷(1+sqrt(9))"};
        for(String formula:examples){
            for(int cursor=0;cursor<=formula.length();cursor++){
                NaturalMathLayout.Plan plan=NaturalMathLayout.layout(formula,cursor,19);
                yes(plan.width>0&&Float.isFinite(plan.width),"finite MathIO layout: "+formula);
                yes(plan.containsCaret(),"visible caret in nested formula: "+formula);
            }
        }
        NaturalMathLayout.Plan p=NaturalMathLayout.layout("1+2^(3)",4,20);
        NaturalMathLayout.Glyph g1=null,plus=null,base=null,exponent=null;
        for(NaturalMathLayout.Glyph g:p.glyphs){
            if(g.text.replace("│","").equals("1"))g1=g;
            if(g.text.replace("│","").equals("+"))plus=g;
            if(g.text.replace("│","").equals("2"))base=g;
            if(g.text.replace("│","").equals("3"))exponent=g;
        }
        yes(g1!=null&&plus!=null&&base!=null&&exponent!=null,"infix expression separated into visible operands");
        yes(exponent.y<base.y,"superscript above only last operand");
        yes(Math.abs(g1.y-base.y)<.001,"left term remains on baseline");
        yes(plus.x<base.x&&base.x<exponent.x,"operators and exponent have proper order");
        yes(NaturalMathEditor.move("sqrt(16)",0,"RIGHT")==5,"right enters root directly");
        yes(NaturalMathEditor.move("sqrt(16)",5,"LEFT")==0,"left exits root prefix");
        yes(NaturalMathEditor.move("2^(3)",1,"RIGHT")==3,"right enters exponent directly");
        yes(NaturalMathEditor.move("2^(3)",3,"LEFT")==1,"left returns from exponent to base");
        yes(NaturalMathEditor.move("2^(3)",4,"RIGHT")==5,"right exits exponent at closing parenthesis");
        yes(NaturalMathEditor.move("sqrt(16)",7,"RIGHT")==8,"right exits root after radicand");
        yes(NaturalMathEditor.move("sqrt()",5,"RIGHT")==6,"right exits empty root");
        yes(NaturalMathEditor.move("2^()",3,"RIGHT")==4,"right exits empty power");
        NaturalMathEditor.Edit f=NaturalMathEditor.fraction("2+3",3);
        yes(f.text.equals("2+(3)/()"),"fraction converts trailing operand, not entire sum");
        yes(f.cursor==f.text.length()-1,"fraction cursor enters denominator");
    }
    public static void main(String[] args){sheet();mathIO();System.out.println("PASS: "+checks+" v2.4 spreadsheet and MathIO regression assertions");}
}
