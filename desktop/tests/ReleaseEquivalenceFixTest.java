package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.PhysicalLcdParityAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;

public final class ReleaseEquivalenceFixTest {
    static void stage(SwingLauncher a,AndroidModeFlow.Stage wanted){RegisterLcdAudit.stage(a,wanted);}
    static void storeA(SwingLauncher a){cap(a,"VARIABLE");row(a,0);row(a,0);}
    static void approx(double ref,double value){
        demand(Math.abs(ref-value)<=Math.abs(ref)*2e-10+1e-300,"expected "+ref+" got "+value);
    }
    static void run(Path shots)throws Exception{
        test("Stable Normal CD and inverse-normal tails independent of rounded LCD",()->{
            approx(6.219831985865787e-16,CWMath.normalCdf(8,9,0,1));
            approx(1.1285122074235907e-19,CWMath.normalCdf(-10,-9,0,1));
            approx(-9.262340089798408,CWMath.inverseNormal(1e-20,0,1));
            approx(.9544997361036416,CWMath.normalCdf(-2,2,0,1));
            approx(6.219831985865787e-16,CWMath.normalCdf(-9,-8,0,1));
        });
        test("Fast Binomial CD still matches an independent high-N probability",()->{
            approx(.6736437013,ProbabilityMath.binomialCdf(10000,5022,.5));
            near(.5,ProbabilityMath.binomialCdf(5,2,.5));
            near(1,ProbabilityMath.binomialCdf(10000,9999,0));
            near(0,ProbabilityMath.binomialCdf(10000,9999,1));
        });
        test("CW STAT fits closely spaced x values with large common offset",()->{
            var a=cw("Statistics");row(a,1);sequence(a,"EXE","100000","100001","100002","100003");
            keys(a,"UP","UP","UP","UP","RIGHT");sequence(a,"EXE","1","3","5","7");
            cap(a,"OK");row(a,1);row(a,0);
            line(a,0,"a = -199999");line(a,1,"b = 2");line(a,2,"r = 1");
        });
        test("CW Calculate VARIABLE stores 3+5, then Edit intentionally replaces it",()->{
            var a=cw("Calculate");cap(a,"3","+","5","EXE");storeA(a);near(8,a.model().variable("A").re);
            cap(a,"AC","VARIABLE");row(a,0);row(a,1);cap(a,"4","EXE");near(4,a.model().variable("A").re);
        });
        test("CW Normal PD VARIABLE stores unrounded displayed probability and returns to result",()->{
            var a=cw("Distribution");row(a,2);sequence(a,"EXE","36","35","2");cap(a,"EXE");
            storeA(a);approx(.17603266338214976,a.model().variable("A").re);stage(a,AndroidModeFlow.Stage.RESULT);
        });
        test("CW Binomial List VARIABLE stores selected P rather than Ans or x",()->{
            var a=cw("Distribution");row(a,1);row(a,0);sequence(a,"EXE","2","3");cap(a,"OK");
            sequence(a,"EXE","5",".5");cap(a,"EXE","UP","UP","RIGHT");
            storeA(a);near(.5,a.model().variable("A").re);stage(a,AndroidModeFlow.Stage.DIST_LIST);
        });
        test("CW Ratio VARIABLE stores the selected fraction",()->{
            var a=cw("Ratio");row(a,0);sequence(a,"EXE","3","8","12");cap(a,"OK");
            storeA(a);near(4.5,a.model().variable("A").re);stage(a,AndroidModeFlow.Stage.RESULT);
        });
        test("CW Matrix and Vector VARIABLE store scalar cells, not register copies",()->{
            var a=cw("Matrix");RegisterLcdAudit.cwMatrix(a);cap(a,"RIGHT");storeA(a);near(0,a.model().variable("A").re);
            cap(a,"LEFT");storeA(a);near(3,a.model().variable("A").re);stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);
            var b=cw("Vector");RegisterLcdAudit.cwVector(b);cap(b,"DOWN");storeA(b);near(6,b.model().variable("A").re);
            stage(b,AndroidModeFlow.Stage.MATRIX_RESULT);
        });
        test("CW Polynomial FORMAT round-trips original exact root and stores raw complex value",()->{
            var a=cw("Equation");row(a,1);row(a,0);sequence(a,"EXE","2","3","4");cap(a,"EXE");
            String exact=hw(a).view().lines[0];cap(a,"FORMAT");row(a,1);
            demand(hw(a).view().lines[0].contains("∠"),hw(a).view().lines[0]);
            cap(a,"FORMAT");row(a,0);line(a,0,exact);storeA(a);
            near(-.75,a.model().variable("A").re);near(Math.sqrt(23)/4,a.model().variable("A").im);
            cap(a,"EXE","EXE");line(a,1,"x = -3/4");cap(a,"EXE");line(a,1,"y = 23/8");
            paintNamed(a,shots,"CW-Polynomial-vertex");
        });
        test("CW Equation stores a coefficient and an already solved simultaneous result",()->{
            var a=cw("Equation");row(a,0);row(a,0);sequence(a,"EXE","1","2","3","2","3","4");
            storeA(a);near(4,a.model().variable("A").re);cap(a,"EXE");
            storeA(a);near(-1,a.model().variable("A").re);
        });
        test("CW Solver edits B from the equation screen and displays equation, root and residual together",()->{
            var a=cw("Equation");row(a,2);cap(a,"VARIABLE");row(a,1);row(a,0);
            cap(a,"4","EXE");near(4,a.model().variable("B").re);
            line(a,0,"Enter an equation: ▏");cap(a,"x","x²","−","SHIFT","5","÷","2","SHIFT","(","0","EXE");
            row(a,0);sequence(a,"EXE","1");cap(a,"EXE");
            demand(hw(a).view().lines.length==3&&hw(a).view().lines[2].startsWith("L-R = "),Arrays.toString(hw(a).view().lines));
            near(Math.sqrt(2),a.model().variable("x").re);paintNamed(a,shots,"CW-Solver-single-screen");
        });
        test("CW Math Box defaults, relative frequency Store and one-step Result Type return",()->{
            var a=cw("Math Box");row(a,0);line(a,0,"Dice  1");line(a,1,"Attempts  5");
            row(a,0);row(a,1);row(a,3);row(a,1);row(a,1);cap(a,"RIGHT","RIGHT");
            double value=Double.parseDouble(hw(a).view().grid.selectedValue);
            storeA(a);near(value,a.model().variable("A").re);cap(a,"BACK");line(a,0,"List");line(a,1,"Relative Freq");
        });
        test("Spreadsheet grid displays result, edit box preserves formula and VARIABLE stores value",()->{
            var a=cw("Spreadsheet");cap(a,"7","EXE","UP","RIGHT","SHIFT","(","SHIFT","4","1","+","3","EXE","UP");
            var g=hw(a).view().grid;equalsText("10",g.values[0][1]);equalsText("=A1+3",g.selectedValue);
            storeA(a);near(10,a.model().variable("A").re);
        });
        test("CW composite definitions refresh only on Recalculate",()->{
            var a=cw("Table");a.model().defineFunction(true,"x+1");hw(a).synchronizeDefinedFunctions(true);
            a.model().defineFunction(false,"f(x)*2");hw(a).synchronizeDefinedFunctions(false);cwRange(a,"1","3","1");
            equalsText("4",hw(a).view().grid.values[0][2]);a.model().defineFunction(false,"f(x)*3");hw(a).synchronizeDefinedFunctions(false);
            equalsText("4",hw(a).view().grid.values[0][2]);cap(a,"TOOLS");row(a,4);
            equalsText("6",hw(a).view().grid.values[0][2]);
        });
        test("Function registration does not require the definition to be finite at seven arbitrary samples",()->{
            var a=cw("Calculate");String fn="1/(x*(x-1)*(x+1)*(x-2)*(x+2)*(x-.5)*(x-10))";
            a.model().defineFunction(true,fn);equalsText(fn,a.model().tableF);
            a.model().setInput("f(3)");a.model().evaluate();approx(-1.0/2100,a.model().answer().re);
            a.model().defineFunction(false,"f(x)");a.model().defineFunction(true,"g(x)");
            a.model().setInput("f(3)");a.model().evaluate();
            equalsText("Circular ERROR",a.model().fullResult());
        });
        test("Table overflow has variant-specific LCD error labels",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"1","31","1");
            demand(Arrays.toString(hw(a).view().lines).contains("Range ERROR"),Arrays.toString(hw(a).view().lines));
            var b=es(6);cap(b,"ALPHA",")","x²","=");
            sequence(b,"=","1","31","1");
            demand(Arrays.toString(hw(b).view().lines).contains("Insufficient MEM Error"),Arrays.toString(hw(b).view().lines));
        });
        test("ES PLUS hardware input caps simple one-byte digits and operators at 99",()->{
            var a=es(0);for(int i=0;i<51;i++){if(i>0)cap(a,"+");cap(a,"1");}
            demand(a.model().input().length()==99,"input exceeded limit: "+a.model().input().length());
            cap(a,"=");near(50,a.model().answer().re);
        });
        test("CW engineering FORMAT enters exponent shifting and retains Ans",()->{
            var a=cw("Calculate");cap(a,"1","2","3","4","EXE","FORMAT");row(a,3);
            equalsText("1.234E3",a.model().fullResult());cap(a,"RIGHT");
            equalsText("1234E0",a.model().fullResult());cap(a,"LEFT","LEFT");
            equalsText("0.001234E6",a.model().fullResult());cap(a,"BACK");near(1234,a.model().answer().re);
            demand(!a.model().engineeringConversion(),"ENG did not exit");
        });
        test("CW complex polar exact radicals and distinct decimal component rows",()->{
            var a=cw("Complex");cap(a,"2","CATALOG");row(a,0);row(a,5);cap(a,"4","5","EXE");
            equalsText("√2 + √2i",a.model().fullResult());paintNamed(a,shots,"CW-Complex-exact");
            a.model().selectInputOutput(1);cap(a,"AC","1","+","SHIFT","9","EXE");
            equalsText("1\n1i",a.model().fullResult());
        });
        test("CW vector Unit outputs the manual decimal components",()->{
            var a=cw("Vector");RegisterLcdAudit.seed(a);cap(a,"CATALOG");row(a,0);row(a,5);row(a,3);
            RegisterLcdAudit.cwToken(a,1);cap(a,")","EXE");
            equalsText("0.6",hw(a).view().grid.values[0][0]);equalsText("0.8",hw(a).view().grid.values[1][0]);
        });
        test("DJ-120D floating and overflow displays retain separate numeric and E fields",()->{
            var a=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
            for(String k:new String[]{"5","÷","3","="})a.press(k);
            equalsText("1.66666666666",a.display());a.press("AC");
            for(int i=0;i<12;i++)a.press("9");for(String k:new String[]{"+","1","="})a.press(k);
            equalsText("1.",a.display());equalsText("E",a.indicator());
            var restored=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
            restored.restoreState(a.saveState());equalsText("1.",restored.display());
        });
        test("Idle power-off clears the LCD without clearing scientific variable and Ans memories",()->{
            for(var profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
                var a=fresh(profile);a.model().storeVariable("A",Complex.real(8));cap(a,"3",profile==CalculatorProfile.CW?"EXE":"=");
                a.expireIdle();demand(!a.model().isPowered(),"still on");
                cap(a,"ON");near(8,a.model().variable("A").re);near(3,a.model().answer().re);
            }
            var d=fresh(CalculatorProfile.DJ_120D).commercialFace();d.press("3");d.press("M+");
            d.expireIdle();equalsText("",d.lcdText());d.press("AC");near(3,d.calculator().memory().doubleValue());
        });
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-parity-release-").toString());
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("RESULT | "+passed+" passed, "+failures.size()+" failed");
        if(!failures.isEmpty())System.exit(1);
    }
}
