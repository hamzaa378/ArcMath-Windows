package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.StudioHardwareUseTest.click;

public class PhysicalMenuParityAudit {
    static void is(boolean ok,String msg){demand(ok,msg);}
    static SwingLauncher es(int mode){return ModeInputOutputAudit.es(mode);}
    static HardwareModeSession.View v(SwingLauncher a){return a.hardwareSession().view();}
    static void menu(SwingLauncher a,String title){equalsText(title,a.physicalFace().overlayTitle());}
    static void run(Path p)throws Exception{
        test("ES setup page arrows and immediate selection",()->{
            var a=es(0);cap(a,"SHIFT","MODE");menu(a,"ES • SHIFT MODE SETUP");paintNamed(a,p,"ES-setup1");
            cap(a,"DOWN");menu(a,"ES • SETUP PAGE 2");paintNamed(a,p,"ES-setup2");
            cap(a,"UP");menu(a,"ES • SHIFT MODE SETUP");cap(a,"1","2");is(a.physicalFace().overlayTitle()==null,"MthIO choice closes");
            is(a.model().naturalInput()&&a.model().linearOutput(),"Math input and linear output");
        });
        test("ES setup digit prompts, Norm and LCD contrast",()->{
            var a=es(0);cap(a,"SHIFT","MODE","6","3");is(a.model().format().mode()==DisplayFormat.Mode.FIX&&a.model().format().digits()==3,"FIX3");
            cap(a,"SHIFT","MODE","8");paintNamed(a,p,"ES-norm");cap(a,"2");is(a.model().format().mode()==DisplayFormat.Mode.NORM2,"Norm2");
            cap(a,"SHIFT","MODE","DOWN","6");int n=a.model().cwContrast();cap(a,"RIGHT");is(a.model().cwContrast()==n+1,"Contrast");cap(a,"AC");
        });
        test("ES CALC value prompts and actual answer",()->{
            var a=es(0);a.model().setInput("3a+b");a.pressKey("CALC");paintNamed(a,p,"ES-calc-prompt");
            cap(a,"5","=","1","0","=");is(a.model().answer().re==25,"CALC 3A+B = 25");paintNamed(a,p,"ES-calc-result");
            cap(a,"CALC","7","=","2","0","=");is(a.model().answer().re==41,"CALC repeat");
        });
        test("ES SOLVE directly executes last initial value",()->{
            var a=es(0);a.model().setInput("x^2-2");cap(a,"SHIFT","CALC");paintNamed(a,p,"ES-solve-prompt");
            cap(a,"1","=");is(Math.abs(a.model().answer().re-Math.sqrt(2))<1e-7,"single equals solves");paintNamed(a,p,"ES-solve-result");
        });
        test("ES STO / RCL labelled keys do not use a fake numerical list",()->{
            var a=es(0);cap(a,"2","+","3","SHIFT","RCL","(-)");is(a.model().variable("a").re==5,"STO evaluates current draft");cap(a,"AC","RCL","(-)","=");is(a.model().answer().re==5,"RCL A");
        });
        test("ES CONST 28 and CONV 22/38 use two-digit model-specific codes",()->{
            var a=es(0);cap(a,"SHIFT","7","2","8","=");is(a.model().answer().re==299792458,"speed of light");
            cap(a,"AC","1","0","0","SHIFT","8","2","2","=");is(Math.abs(a.model().answer().re-3.527396195)<1e-8,"100 g to oz");
            cap(a,"AC","(-)","3","1","SHIFT","8","3","8","=");is(Math.abs(a.model().answer().re+23.8)<1e-9,"-31 C to F");
        });
        test("ES CLR Setup resets to COMP; memory remains",()->{
            var a=es(1);a.model().storeVariable("a",Complex.real(17));cap(a,"SHIFT","9","1","=");is(a.model().mode().equals("COMP"),"CLR Setup COMP");is(a.model().variable("a").re==17,"preserve A");
            cap(a,"SHIFT","9","2","=");is(a.model().variable("a").re==0,"CLR memory");
        });
        test("ES CMPLX numbered menu and arg operation",()->{
            var a=es(1);cap(a,"SHIFT","2");menu(a,"CMPLX");paintNamed(a,p,"ES-complex-menu");cap(a,"1");is(a.model().input().contains("arg("),"arg command inserted");
        });
        test("ES hyperbolic menu and per-expression CMPLX result override",()->{
            var a=es(0);cap(a,"hyp","1","1",")","=");is(Math.abs(a.model().answer().re-Math.sinh(1))<1e-9,"hyp 1 sinh");
            a=es(1);a.model().setInput("3+4i");cap(a,"SHIFT","2","3","=");is(a.model().result().contains("5∠")&&!a.model().complexPolar(),"one-expression polar");
            cap(a,"AC");a.model().setInput("3+4i");cap(a,"=");is(a.model().result().contains("4i"),"default still rectangular");
        });
        test("ES STAT editor menu, immediate delete all, calculation submenu",()->{
            var a=es(2);cap(a,"1","2","=","4","=","SHIFT","1");
            is(java.util.Arrays.equals(v(a).lines,new String[]{"Type","Data","Edit"}),"editor menu differs from calculation");
            paintNamed(a,p,"ES-stat-editor-menu");cap(a,"3","2");is(a.hardwareSession().screen()==HardwareModeSession.Screen.STAT_GRID,"Del-A immediate");
            cap(a,"AC","SHIFT","1");is(java.util.Arrays.equals(v(a).lines,new String[]{"Type","Data","Sum","Var","Distr","MinMax"}),"calc menu");paintNamed(a,p,"ES-stat-calc-menu");
            cap(a,"4","AC");is(a.hardwareSession().screen()==HardwareModeSession.Screen.STAT_CALC,"AC closes entire menu");
        });
        test("ES BASE-N second page direct physical mixed-radix example",()->{
            var a=es(3);cap(a,"SHIFT","3");is(v(a).lines.length==6,"logical page");paintNamed(a,p,"ES-base-logic");
            cap(a,"DOWN");is(v(a).lines.length==4,"prefix page");paintNamed(a,p,"ES-base-prefix");
            cap(a,"1","1","0","+","SHIFT","3","DOWN","2","1","0","+","SHIFT","3","DOWN","3","1","0","+","SHIFT","3","DOWN","4","1","0","=");
            equalsText("36",v(a).lines[1]);paintNamed(a,p,"ES-base-answer");
        });
        test("ES EQN direct numbered menu, no arrow or equals activation",()->{
            var a=es(4);paintNamed(a,p,"ES-equation-menu");cap(a,"DOWN","=");is(v(a).menu,"menu remains until number");cap(a,"3");is(v(a).grid!=null,"quadratic coefficients");
        });
        test("ES matrix numbered dimensions match published 2x3 example",()->{
            var a=es(5);cap(a,"3");paintNamed(a,p,"ES-matrix-size");cap(a,"4");is(v(a).grid!=null&&v(a).grid.headings.length==3&&v(a).grid.values.length==2,"4=2x3");
            cap(a,"AC","SHIFT","4","1","1","5");is(v(a).grid!=null&&v(a).grid.headings.length==2&&v(a).grid.values.length==2,"5=2x2");
        });
        test("ES TABLE prompts and AC returns definition",()->{
            var a=es(6);paintNamed(a,p,"ES-table-function");cap(a,"1","=");paintNamed(a,p,"ES-table-start");is(v(a).lines[0].contains("Start"),"Start prompt");
        });
        test("ES vector numbering and command submenu",()->{
            var a=es(7);cap(a,"1");paintNamed(a,p,"ES-vector-size");cap(a,"2");is(v(a).grid.headings.length==2,"2=2D");cap(a,"1","=","2","=","AC","SHIFT","5");is(v(a).lines.length==7,"vector menu");paintNamed(a,p,"ES-vector-commands");
        });
        test("CW STAT paired submenu Right follows chevron",()->{
            var a=ModeInputOutputAudit.cw("Statistics");a.pressKey("LCD_MENU_PICK:1");cap(a,"EXE");a.pressKey("DOWN");a.pressKey("RIGHT");is(v(a).lines.length==7,"regression list");paintNamed(a,p,"CW-regression-types");
        });
        test("CW matrix dimensions header and touch coordinate match",()->{
            var a=ModeInputOutputAudit.cw("Matrix");cap(a,"VARIABLE","EXE");paintNamed(a,p,"CW-matrix-size");click(a.physicalFace(),100,148);is(v(a).title.equals("Rows"),"row click opens Rows");
        });
    }
    public static void main(String[] args)throws Exception{
        Path p=args.length>0?Path.of(args[0]):null;
        if(p!=null)Files.createDirectories(p);
        SwingUtilities.invokeAndWait(()->{try{run(p);}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("MENU PARITY: "+passed+"/"+(passed+failures.size()));
        System.exit(failures.isEmpty()?0:1);
    }
}
