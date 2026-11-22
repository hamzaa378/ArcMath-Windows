import com.novacalc.app.math.*;
import java.util.*;

/** v1.9: cross-mode statistical expressions, natural templates and CW sheet parity. */
public final class ParityExpansionTest {
    static int count=0;
    static void yes(boolean result,String label){count++;if(!result)throw new AssertionError(label);}
    static void close(double actual,double expected,String label){
        yes(Double.isFinite(actual)&&Math.abs(actual-expected)<1e-8*Math.max(1,Math.abs(expected)),label+" expected="+expected+" actual="+actual);
    }
    static void error(Runnable operation,String label){boolean failed=false;try{operation.run();}catch(RuntimeException ex){failed=true;}yes(failed,label);}
    static double eval(String expression,Map<String,Complex> vars){
        return Expression.eval(expression,Expression.Angle.DEG,vars).re;
    }
    static void statistics(){
        StatisticsTable cw=new StatisticsTable(true,false,false);
        for(int i=0;i<5;i++)cw.set(i,0,i+1);
        Map<String,Complex> ctx=StatisticsExpressions.variables(cw,"LINEAR");
        close(eval("Q1",ctx),1.5,"first quartile input token");
        close(eval("Med",ctx),3,"median input token");
        close(eval("Q3",ctx),4.5,"third quartile token");
        close(eval("Q1+Med+Q3",ctx),9,"sum of quartile values");
        close(eval("(Q1+Q3)/2",ctx),3,"quartiles inside expression");
        close(eval("sumX2",ctx),55,"square sums with digit-suffixed identifier");
        close(eval("sumX3",ctx),225,"cubic sum");
        close(eval("meanX*2",ctx),6,"mean inside expression");
        close(eval("sigma2X",ctx),2,"population variance");
        close(eval("s2X",ctx),2.5,"sample variance");
        close(eval("sigmaX^2",ctx),2,"population sd squared");
        close(eval("n+maxX-minX",ctx),9,"n, min and max");
        close(eval("P(-2.4)",ctx),0.0081975359,"normal P in expression");
        close(eval("Q(0)",ctx),0,"normal Q in expression");
        close(eval("R(0)",ctx),0.5,"normal R in expression");
        close(eval("statT(5)",ctx),Math.sqrt(2),"standardization inside expression");
        close(eval("P(statT(3))",ctx),0.5,"nested normal CDF and standardization");
        yes(StatisticsExpressions.token("popSdX").equals("sigmaX"),"catalog labels map to evaluator names");
        yes(StatisticsExpressions.token("median").equals("Med"),"median catalog entry");
        StatisticsTable es=new StatisticsTable(false,false,false);
        for(int i=0;i<5;i++)es.set(i,0,i+1);
        Map<String,Complex> em=StatisticsExpressions.variables(es,"LINEAR");
        yes(!em.containsKey("q1"),"ES does not silently gain CW quartiles");
        error(()->eval("Q1",em),"ES Q1 unavailable");
        StatisticsTable paired=new StatisticsTable(true,true,false);
        paired.set(0,0,1);paired.set(0,1,3);
        paired.set(1,0,2);paired.set(1,1,5);
        paired.set(2,0,3);paired.set(2,1,7);
        Map<String,Complex> pm=StatisticsExpressions.variables(paired,"LINEAR");
        close(eval("regA",pm),1,"regression intercept");
        close(eval("regB",pm),2,"regression slope");
        close(eval("regR",pm),1,"regression correlation");
        close(eval("meanY",pm),5,"paired mean y");
        yes(!pm.containsKey("q1"),"paired CW omits quartiles");
        paired.set(0,0,1);paired.set(1,0,1);paired.set(2,0,1);
        pm=StatisticsExpressions.variables(paired,"LINEAR");
        yes(!pm.containsKey("rega"),"undefined regression does not become zero");
    }
    static void mathIO(){
        NaturalMathEditor.Edit f=NaturalMathEditor.fraction("",0);
        yes(f.text.equals("()/()")&&f.cursor==1,"empty fraction enters numerator");
        yes(NaturalMathEditor.move(f.text,1,"RIGHT")==4,"right moves to denominator");
        f=NaturalMathEditor.fraction("3",1);
        yes(f.text.equals("(3)/()")&&f.cursor==5,"existing number promoted to numerator");
        NaturalMathEditor.Edit with4=new NaturalMathEditor.Edit(f.text.substring(0,f.cursor)+"4"+f.text.substring(f.cursor),f.cursor+1);
        close(Expression.eval(with4.text,true).re,0.75,"fraction evaluated through parser");
        yes(NaturalMathEditor.move(with4.text,with4.cursor,"UP")==2,"up selects numerator");
        yes(NaturalMathEditor.move(with4.text,2,"DOWN")==6,"down selects denominator");
        f=NaturalMathEditor.fraction("1+2",3);
        yes(f.text.equals("1+(2)/()"),"fraction wraps only last term");
        f=NaturalMathEditor.fraction("sqrt(9)",7);
        yes(f.text.equals("(sqrt(9))/()"),"fraction wraps complete function");
        NaturalMathEditor.Edit root=NaturalMathEditor.squareRoot("",0);
        yes(root.text.equals("sqrt()")&&root.cursor==5,"square-root template");
        root=NaturalMathEditor.cubeRoot("",0);
        yes(root.text.equals("cbrt()"),"cube-root template");
        NaturalMathEditor.Edit pow=NaturalMathEditor.power("2",1);
        yes(pow.text.equals("2^()")&&pow.cursor==3,"power template slot");
        yes(NaturalMathEditor.backspace("()/()",4).text.isEmpty(),"empty fraction delete");
        yes(NaturalMathEditor.backspace("sqrt()",5).text.isEmpty(),"empty square root delete");
        yes(NaturalMathEditor.backspace("2^()",3).text.equals("2"),"empty exponent delete");
    }
    static void spreadsheet(){
        SheetMath sheet=new SheetMath();
        sheet.put("A1","2");sheet.put("A2","4");sheet.put("B1","=A1*2+$A$1+A$1+$A1");
        close(sheet.evaluate("B1"),10,"absolute and mixed reference evaluation");
        sheet.copy("B1","C2");
        yes(sheet.get("C2").equals("=B2*2+$A$1+B$1+$A2"),"mixed absolute reference copy");
        sheet.put("B2","7");close(sheet.evaluate("C2"),30,"relative + absolute numeric result");
        sheet.put("D1","A1*3");close(sheet.evaluate("D1"),6,"constant accepts reference expression");
        sheet.put("A1","10");close(sheet.evaluate("D1"),6,"constant frozen at entry");
        sheet.put("D2","=A1*3");close(sheet.evaluate("D2"),30,"formula remains live");
        sheet.put("B4","=A1+3");sheet.cut("B4","C4");
        yes(sheet.get("B4").isEmpty(),"cut clears origin");
        yes(sheet.get("C4").equals("=A1+3"),"cut preserves formula references");
        sheet.fillFormula("=A1*2","B5","B7");
        yes(sheet.get("B5").equals("=A1*2"),"fill formula origin");
        yes(sheet.get("B6").equals("=A2*2"),"fill formula relative row");
        sheet.fillValue("A1*3","C5","C6");
        close(sheet.evaluate("C5"),30,"fill value evaluated current row");
        close(sheet.evaluate("C6"),12,"fill value evaluated next row");
        sheet.put("A2","8");close(sheet.evaluate("C6"),12,"filled constants remain fixed");
        yes(sheet.availableMemory()==1700-sheet.memoryUsed(),"memory limit exposed");
        int before=sheet.used();
        sheet.fillFormula("=E45+1","C30","D40");
        yes(sheet.used()==before+22,"out-of-range references now retain all filled cells");
        yes(sheet.get("D40").indexOf('?')>=0,"invalid relative reference becomes '?' as on CW");
        error(()->sheet.evaluate("D40"),"out-of-range copied reference shows ERROR");
        sheet.clear();yes(sheet.memoryUsed()==0,"clear frees memory");
        for(int i=1;i<=24;i++)for(char col='A';col<='E';col++)sheet.put(""+col+i,"1");
        sheet.put("A25","1");
        yes(sheet.used()==121&&sheet.availableMemory()==6,"original CW 1700-byte memory capacity");
        error(()->sheet.put("B25","1"),"enforce original CW 1700-byte limit");
        sheet.put("A1","");yes(sheet.availableMemory()==20,"clearing constant restores 14 bytes");
        error(()->sheet.put("A1","=123456"),"formula memory charge larger than constant");
    }
    static void undo(){
        ExpressionUndo h=new ExpressionUndo();
        h.record("",0);h.record("2",1);h.record("2+",2);
        ExpressionUndo.State state=h.undo("2+3",3);
        yes(state.expression.equals("2+")&&state.cursor==2,"undo one edit");
        state=h.undo(state.expression,state.cursor);
        yes(state.expression.equals("2"),"undo previous edit");
        state=h.redo(state.expression,state.cursor);
        yes(state.expression.equals("2+"),"redo restores edit");
        h.record("2+4",3);
        yes(!h.canRedo(),"new edit invalidates redo");
        h.clear();yes(!h.canUndo(),"HOME resets undo history");
        error(()->h.undo("",0),"undo on empty history fails safely");
    }
    public static void main(String[] args){
        statistics();mathIO();spreadsheet();undo();
        System.out.println("PASS: "+count+" v1.9 statistical expression, MathIO and spreadsheet parity checks");
    }
}
