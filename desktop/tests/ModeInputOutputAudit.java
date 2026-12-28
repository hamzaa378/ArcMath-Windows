package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.StudioHardwareUseTest.click;

/** Manual-derived key sequences exercised through the real offscreen Swing launcher. */
public final class ModeInputOutputAudit {
    static HardwareModeSession hw(SwingLauncher app){return app.hardwareSession();}
    static void mode(SwingLauncher app,int i){
        if(app.model().cwLayout()){
            cap(app,"HOME");for(int page=0;page<i/6;page++)cap(app,"PAGE_DOWN");
            click(app.physicalFace(),94+116*(i%3),147+64*(i%6/3));
        }else{cap(app,"MODE",Integer.toString(i+1));}
    }
    static SwingLauncher cw(String mode){
        SwingLauncher a=fresh(CalculatorProfile.CW); mode(a,java.util.Arrays.asList(a.model().modes()).indexOf(mode));return a;
    }
    static SwingLauncher es(int i){SwingLauncher a=fresh(CalculatorProfile.ES);mode(a,i);return a;}
    static void sequence(SwingLauncher a,String k,String... input){
        for(String value:input){for(char c:value.toCharArray())a.pressKey(c=='-'?"(-)":String.valueOf(c));a.pressKey(k);}
    }
    static void row(SwingLauncher a,int row){selectMenuRow(a,row);}
    static void is(SwingLauncher a,HardwareModeSession.Screen screen){
        demand(hw(a).screen()==screen, "expected "+screen+", got "+hw(a).screen()+" "+hw(a).view().footer);
    }
    static void near(double exp,double actual){
        demand(Math.abs(exp-actual)<1e-8*Math.max(1,Math.abs(exp)),"expected "+exp+" got "+actual);
    }
    static void line(SwingLauncher a,int i,String expected){
        var view=hw(a).view();
        demand(i<view.lines.length,"missing line: "+expected+" in "+String.join(" | ",view.lines));
        equalsText(expected,view.lines[i]);
    }
    static void run(Path shots)throws Exception{
        test("CW weighted STAT: frequency and row counts, weighted mean/SD/quartiles",()->{
            var a=cw("Statistics");cap(a,"EXE","TOOLS");row(a,1);row(a,0);
            demand(hw(a).statisticsTable().rows()==80,"CW X/Freq limit");
            sequence(a,"EXE","1","2","5");keys(a,"UP","UP","UP","RIGHT");
            sequence(a,"EXE","1","2","1");cap(a,"EXE");row(a,0);
            is(a,HardwareModeSession.Screen.STAT_RESULTS);
            line(a,0,"x̄ = 2.5");line(a,3,"σ²x = 2.25");line(a,4,"σx = 1.5");line(a,7,"n = 4");
            line(a,9,"Q1 = 1.5");line(a,10,"Med = 2");line(a,11,"Q3 = 3.5");
            paintNamed(a,shots,"CW-weighted-statistics");
            click(a.physicalFace(),315,139);is(a,HardwareModeSession.Screen.STAT_RESULTS);
        });
        test("CW STAT Calc Tools: Results return to the calculation with draft unchanged",()->{
            var a=cw("Statistics");cap(a,"EXE");sequence(a,"EXE","1","3");cap(a,"EXE");row(a,1);
            cap(a,"2","+","TOOLS");row(a,0);is(a,HardwareModeSession.Screen.STAT_RESULTS);line(a,0,"x̄ = 2");
            cap(a,"BACK");is(a,HardwareModeSession.Screen.STAT_CALC);line(a,0,"2+▏");
            cap(a,"3","EXE");line(a,1,"= 5");paintNamed(a,shots,"CW-stat-calc-answer");
        });
        test("CW paired STAT: all seven regression families reachable; coefficients checked for linear data",()->{
            var a=cw("Statistics");row(a,1);
            sequence(a,"EXE","1","2","3");keys(a,"UP","UP","UP","RIGHT");
            sequence(a,"EXE","3","5","7");cap(a,"EXE");row(a,1);
            demand(hw(a).view().lines.length==7,"regression menu count");
            row(a,0);line(a,0,"a = 1");line(a,1,"b = 2");line(a,2,"r = 1");
            paintNamed(a,shots,"CW-regression");
        });
        test("ES STAT Shift 1 inserts x-bar after existing expression; ordinary arithmetic needs no samples",()->{
            var a=es(2);cap(a,"1","AC","2","+","3","=");line(a,1,"= 5");cap(a,"AC","SHIFT","1","2");
            is(a,HardwareModeSession.Screen.STAT_GRID);sequence(a,"=","2","4");cap(a,"AC","2","+","SHIFT","1","4","2","=");
            line(a,1,"= 5");paintNamed(a,shots,"ES-stat-calc-answer");
        });
        test("ES STAT SETUP changes active frequency and clears old observations",()->{
            var a=es(2);cap(a,"1");sequence(a,"=","8");
            cap(a,"SHIFT","MODE");
            keys(a,"DOWN","DOWN","DOWN","DOWN","DOWN","DOWN","DOWN","DOWN","4","1");
            var t=hw(a).statisticsTable();
            demand(t.frequency&&t.rows()==40&&t.value(0,0)==null,"SETUP did not rebuild the active editor");
        });
        test("ES paired STAT changes regression type without dropping X/Y; switching to 1-VAR clears",()->{
            var a=es(2);cap(a,"2");sequence(a,"=","1","2","3");keys(a,"UP","UP","UP","RIGHT");
            sequence(a,"=","3","5","7");
            cap(a,"AC","SHIFT","1","1","3");
            near(7,hw(a).statisticsTable().value(2,1));cap(a,"AC","SHIFT","1","1","1");
            demand(hw(a).statisticsTable().value(0,0)==null,"paired data leaked into single variable");
        });
        test("ES EQN separate coefficient commit, next solution, then return to same coefficients",()->{
            var a=es(4);cap(a,"1");sequence(a,"=","1","2","3","2","3","4");
            is(a,HardwareModeSession.Screen.ANDROID_GRID);
            cap(a,"=");line(a,0,"X = -1");paintNamed(a,shots,"ES-simultaneous-x");cap(a,"=");line(a,0,"Y = 2");
            cap(a,"=");is(a,HardwareModeSession.Screen.ANDROID_GRID);
            demand(hw(a).androidFlow().grid().text(1,2).equals("4"),"coefficient lost");
        });
        test("CW polynomial: exact surd result and one solution per LCD page",()->{
            var a=cw("Equation");row(a,1);row(a,0);
            sequence(a,"EXE","1","0","-2");cap(a,"EXE");
            demand(hw(a).view().lines[0].contains("√2"),"quadratic exact surd not shown: "+hw(a).view().lines[0]);
            paintNamed(a,shots,"CW-polynomial-surd");cap(a,"EXE");
            demand(hw(a).view().lines[0].contains("₂"),"missing second root page");
        });
        test("ES EQN manual complex quadratic uses exact fractional roots, positive imaginary first",()->{
            var a=es(4);cap(a,"3");sequence(a,"=","1","1");
            cap(a,"3","÷","4","=","=");
            line(a,0,"X₁ = -1/2 + √2/2i");cap(a,"=");
            line(a,0,"X₂ = -1/2 − √2/2i");
        });
        test("CW Polynomial Tools can exclude complex roots",()->{
            var a=cw("Equation");row(a,1);
            cap(a,"TOOLS");line(a,0,"On");line(a,1,"Off");row(a,1);
            row(a,0);sequence(a,"EXE","1","0","1");cap(a,"EXE");
            line(a,0,"No Real Roots");
        });
        test("CW Distribution normal density result and three-parameter Execute screen",()->{
            var a=cw("Distribution");row(a,2);
            line(a,0,"x: 0");demand(hw(a).view().selected==0,"first parameter selected");line(a,1,"μ: 0");line(a,2,"σ: 1");
            paintNamed(a,shots,"CW-normal-parameters");
            cap(a,"EXE","EXE","EXE","EXE");
            line(a,0,"P = 0.3989422804");
            paintNamed(a,shots,"CW-normal-result");
        });
        test("ES Table manual example X²+1/2 and read-only output; AC goes to f(x)",()->{
            var a=es(6);cap(a,"ALPHA",")","x²","+","1","÷","2","=");
            sequence(a,"=","-1","1",".5");
            var g=hw(a).view().grid; demand(g!=null,"table not generated: "+hw(a).view().footer);
            equalsText("1.5",g.values[0][1]);equalsText("0.5",g.values[2][1]);
            keys(a,"9");equalsText("1.5",hw(a).view().grid.values[0][1]);
            paintNamed(a,shots,"ES-number-table");
            cap(a,"AC");is(a,HardwareModeSession.Screen.ANDROID_FORM);paintNamed(a,shots,"ES-function-prompt");
        });
        test("CW Table: FIX does not round the working x, even after function redefinition",()->{
            var a=cw("Table");a.model().format().set(DisplayFormat.Mode.FIX,2);
            a.model().defineFunction(true,"1000*x");hw(a).synchronizeDefinedFunctions(true);
            cap(a,"TOOLS");row(a,0);keys(a,"AC");sequence(a,"EXE",".001");keys(a,"AC");
            sequence(a,"EXE",".003");keys(a,"AC");sequence(a,"EXE",".001");cap(a,"EXE");
            var g=hw(a).view().grid;demand(g!=null,"range not generated");
            equalsText("0.00",g.values[0][0]);equalsText("1.00",g.values[0][1]);
            a.model().defineFunction(true,"2000*x");hw(a).synchronizeDefinedFunctions(true);
            equalsText("2.00",hw(a).view().grid.values[0][1]);
            paintNamed(a,shots,"CW-table-fix");
        });
        test("CW Table nonreal row is Math ERROR without losing valid neighboring rows",()->{
            var a=cw("Table");
            a.model().defineFunction(true,"sqrt(x)");hw(a).synchronizeDefinedFunctions(true);
            cap(a,"TOOLS");row(a,0);keys(a,"AC");sequence(a,"EXE","-1");keys(a,"AC");sequence(a,"EXE","1");cap(a,"EXE","EXE");
            var g=hw(a).view().grid;demand(g!=null,"range not generated");
            equalsText("Math ERROR",g.values[0][1]);equalsText("0",g.values[1][1]);equalsText("1",g.values[2][1]);
        });
        test("CW function registration accepts an isolated singularity and previews valid rows",()->{
            var a=cw("Table");
            cap(a,"TOOLS");row(a,1);row(a,0);
            keys(a,"1","÷","(","x","−","1",")","EXE");
            equalsText("1/(x-1)",a.model().tableF);
            cap(a,"TOOLS");row(a,0);cap(a,"EXE","EXE","EXE","EXE");
            var g=hw(a).view().grid;demand(g!=null,"no table");
            equalsText("Math ERROR",g.values[0][1]);equalsText("1",g.values[1][1]);
        });
        test("CW and ES use physical exponent overflow and preserve prior Ans",()->{
            for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
                var a=fresh(p);String exec=p==CalculatorProfile.CW?"EXE":"=";
                cap(a,"7",exec,"AC","1","×10ˣ","9","9",exec);near(1e99,a.model().answer().re);
                cap(a,"AC","1","×10ˣ","9","9","×","1","0",exec);
                demand(a.model().fullResult().contains("Math"),"numeric overflow not shown on "+p);
                near(1e99,a.model().answer().re);
            }
        });
        test("Documented STAT and Table capacity boundaries, both scientific profiles",()->{
            int[] expected={80,40,40,26,160,80,80,53};
            int i=0;for(boolean cw:new boolean[]{false,true})for(boolean paired:new boolean[]{false,true})for(boolean freq:new boolean[]{false,true})
                demand(StatisticsTable.maxRows(cw,paired,freq)==expected[i++],"wrong STAT capacity");
            for(boolean cw:new boolean[]{false,true})for(int type:new int[]{NumberTable.F_ONLY,NumberTable.BOTH}){
                int cap=TableRange.maxRows(cw,type);demand(cap==(cw&&type==NumberTable.F_ONLY?45:30),"wrong Table maximum");
                demand(TableRange.values(1,cap,1,cw,type).length==cap,"maximum rejected");
                try{TableRange.values(1,cap+1,1,cw,type);throw new AssertionError("overflow accepted");}catch(IllegalArgumentException expectedError){}
            }
        });
        test("CW variable memory survives app change without changing Ans",()->{
            var a=fresh(CalculatorProfile.CW);cap(a,"7","EXE");a.model().storeVariable("A",Complex.real(2.5));
            mode(a,java.util.Arrays.asList(a.model().modes()).indexOf("Statistics"));
            near(2.5,a.model().variable("A").re);near(7,a.model().answer().re);
            mode(a,0);near(2.5,a.model().variable("A").re);
        });
        test("Business calculator models enforce 12 digits and 150 review steps",()->{
            demand(CommercialCalculator.MAX_REVIEW_STEPS==150,"review capacity");
            for(var p:new CalculatorProfile[]{CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D}){
                var a=fresh(p);var bus=a.commercialFace();
                business(bus,"9","9","9","9","9","9","9","9","9","9","9","9","+","1","=");
                var c=bus.calculator();
                demand(c.error(),"13-digit result did not overflow");
                c.press("AC");
                c.press("1");
                for(int i=0;i<155;i++){c.press("+");c.press("1");}
                c.press("=");
                demand(c.totalRecordedSteps()>150,"review count exceeds capacity");
                demand(p==CalculatorProfile.DJ_120D?c.reviewableSteps().size()==150&&c.canReview():c.reviewableSteps().isEmpty()&&!c.canReview(),
                    "DJ retains first 150; MJ cannot review beyond 150");
                near(156,c.value().doubleValue());
            }
        });
        test("Business independent memory and Grand Total do not share the review ledger",()->{
            for(var p:new CalculatorProfile[]{CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D}){
                var a=fresh(p);var bus=a.commercialFace();var c=bus.calculator();
                c.resetRearMemoryButton();
                c.press("5");c.press("M+");near(5,c.memory().doubleValue());
                c.press("AC");near(5,c.memory().doubleValue());
                c.press("3");c.press("+");c.press("4");c.press("=");
                near(7,c.grandTotal().doubleValue());near(5,c.memory().doubleValue());
                c.resetRearMemoryButton();near(0,c.memory().doubleValue());near(0,c.grandTotal().doubleValue());
            }
        });
        test("Spreadsheet memory limit rejects an extra constant without dropping saved cells",()->{
            var app=cw("Spreadsheet");cap(app,"TOOLS");row(app,3);
            line(app,0,"1700 bytes");paintNamed(app,shots,"CW-spreadsheet-memory");
            var sheet=new SheetMath();
            for(int i=0;i<121;i++)sheet.put(Character.toString((char)('A'+i/45))+(i%45+1),"1");
            near(1,sheet.displayed("A1"));near(1,sheet.displayed("C31"));
            demand(sheet.availableMemory()==6,"121 constants must use 1694 bytes");
            try{sheet.put("C32","2");throw new AssertionError("122nd constant accepted");}
            catch(IllegalArgumentException expected){}
            equalsText("",sheet.get("C32"));near(1,sheet.displayed("C31"));
        });
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-mode-audit-").toString());
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("RESULT | "+passed+" passed, "+failures.size()+" failed");
        if(!failures.isEmpty())System.exit(1);
    }
}
