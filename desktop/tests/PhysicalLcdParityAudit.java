package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;

public final class PhysicalLcdParityAudit {
    static BufferedImage face(SwingLauncher a){
        var p=a.physicalFace();var b=new BufferedImage(p.getWidth(),p.getHeight(),BufferedImage.TYPE_INT_RGB);
        var g=b.createGraphics();p.paint(g);g.dispose();return b;
    }
    static boolean dark(BufferedImage b,int x,int y){
        if(x<0||y<0||x>=b.getWidth()||y>=b.getHeight())return false;
        return ((b.getRGB(x,y)>>>8)&255)<145;
    }
    static double rail(SwingLauncher a,int x,int y1,int y2){
        var p=a.physicalFace();var b=face(a);
        var f=p.faceTransform();var top=f.componentPoint(x,y1);var end=f.componentPoint(x,y2);
        int n=0,seen=0;
        for(int y=top.y;y<=end.y;y++){
            n++;
            for(int i=-1;i<=1;i++)if(dark(b,top.x+i,y)){seen++;break;}
        }
        return (double)seen/n;
    }
    static int ink(SwingLauncher a,int x1,int y1,int x2,int y2){
        var p=a.physicalFace();var b=face(a);
        var f=p.faceTransform();var top=f.componentPoint(x1,y1);var end=f.componentPoint(x2,y2);
        int n=0;for(int y=top.y;y<end.y;y++)for(int x=top.x;x<end.x;x++)if(dark(b,x,y))n++;
        return n;
    }
    static void cwTableFunctions(SwingLauncher a){
        a.model().defineFunction(true,"x^2+1/2");hw(a).synchronizeDefinedFunctions(true);
        a.model().defineFunction(false,"x^2-1/2");hw(a).synchronizeDefinedFunctions(false);
    }
    static void cwRange(SwingLauncher a,String start,String end,String step){
        cap(a,"TOOLS");row(a,0);sequence(a,"EXE",start,end,step);cap(a,"EXE");
    }
    static void officialStats(SwingLauncher a){
        cap(a,"OK","TOOLS");row(a,1);row(a,0);
        sequence(a,"EXE","1","2","3","4","5","6","7","8","9","10");
        keys(a,"UP","UP","UP","UP","UP","UP","UP","UP","UP","UP","RIGHT");
        sequence(a,"EXE","1","2","1","2","2","2","3","4","2","1");
    }
    static void checkAudit(Path shots)throws Exception {
        test("CW TABLE blank view: all four physical vertical rails, at two desktop sizes",()->{
            var a=cw("Table");
            paintNamed(a,shots,"CW-blank-table");
            for(int w:new int[]{540,1040}){
                size(a,w,w==540?590:720);
                for(int x:new int[]{74,146,218,290})
                    demand(rail(a,x,113,207)>.78,"missing rail x="+x+" at width "+w);
                demand(ink(a,295,135,353,204)==0,"data area wrongly fills right margin");
            }
            paintNamed(a,shots,"CW-blank-table");
        });
        test("CW TABLE generated view keeps rails and four data rows for all table types",()->{
            var a=cw("Table");cwTableFunctions(a);
            for(int type=0;type<3;type++){
                cap(a,"TOOLS");row(a,2);row(a,type);cwRange(a,"-1","1",".5");
                var g=hw(a).view().grid;
                demand(g.values.length==4,"CW view must have four rows");
                for(int c=0;c<=g.headings.length;c++)demand(rail(a,74+72*c,114,207)>.78,"rail disappeared for type "+type);
                equalsText("0",g.values[2][0]);
            }
            paintNamed(a,shots,"CW-one-function-table");
        });
        test("CW TABLE OK does not open a secondary x input at first row",()->{
            var a=cw("Table");cap(a,"OK");
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.TABLE,"OK opened an x form");
            demand(!hw(a).view().grid.selectedValue.contains("│"),"OK started an unnecessary draft");
        });
        test("CW TABLE x draft remains on the table; left/right edit; commit updates f and g",()->{
            var a=cw("Table");cwTableFunctions(a);
            cap(a,"1","3","LEFT","2");
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.TABLE,"draft opened another form");
            equalsText("12│3",hw(a).view().grid.selectedValue);
            paintNamed(a,shots,"CW-table-inline-draft");
            cap(a,"EXE");
            var g=hw(a).view().grid;
            equalsText("123",g.values[0][0]);equalsText("15129.5",g.values[0][1]);equalsText("15128.5",g.values[0][2]);
        });
        test("CW TABLE draft cancellation and rejected values preserve the existing row",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"1","5","1");
            cap(a,"9","AC");equalsText("1",hw(a).view().grid.values[0][0]);
            cap(a,"1","÷","0","EXE");
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR&&hw(a).view().lines[0].equals("Math ERROR"),"bad division was not rejected");
            equalsText("1",hw(a).androidFlow().numberTable().value(0,0));
            cap(a,"BACK","AC");equalsText("1",hw(a).view().grid.selectedValue);
        });
        test("CW TABLE previous row EXE/+ and minus use the configured step without a draft",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"1","3","1");
            cap(a,"DOWN","3","EXE","UP");keys(a,"−");
            equalsText("0",hw(a).view().grid.values[1][0]);
            cap(a,"EXE");equalsText("2",hw(a).view().grid.values[1][0]);
            demand(hw(a).view().grid.selectedRow==2,"EXE advances to next x row");
            cap(a,"+");equalsText("3",hw(a).view().grid.values[2][0]);
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.TABLE,"step triggered a form");
        });
        test("CW TABLE pointer selects x/result cells without a surprise editor; result cells stay read-only",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"1","5","1");
            click(a.physicalFace(),100,157);var g=hw(a).view().grid;
            demand(g.selectedRow==1&&g.selectedColumn==0,"pointer row mapping");
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.TABLE,"tap opened a form");
            click(a.physicalFace(),180,157);
            demand(hw(a).view().grid.selectedColumn==1,"f(x) cell tap missed");
            cap(a,"9","EXE");equalsText("4.5",hw(a).view().grid.values[1][1]);
        });
        test("CW TABLE repeat tap edits inline; AC cancels the draft without deleting the table",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"1","5","1");
            click(a.physicalFace(),100,139);
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.TABLE,"repeat tap opened a secondary form");
            equalsText("1│",hw(a).view().grid.selectedValue);
            cap(a,"AC");equalsText("1",hw(a).view().grid.selectedValue);
            equalsText("1.5",hw(a).view().grid.values[0][1]);
        });
        test("CW TABLE viewport stays put until selection crosses the visible edge",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"1","10","1");
            cap(a,"DOWN","DOWN","DOWN");demand(hw(a).view().grid.firstRow==0,"table scrolled early");
            cap(a,"DOWN");demand(hw(a).view().grid.firstRow==1,"table did not scroll at bottom");
            cap(a,"UP");demand(hw(a).view().grid.firstRow==1,"table jumped on an in-view selection");
        });
        test("CW TABLE stores a result without reusing FIX-rounded display text",()->{
            var a=cw("Table");cwTableFunctions(a);a.model().format().set(DisplayFormat.Mode.FIX,2);
            cwRange(a,".01",".03",".01");keys(a,"RIGHT");
            equalsText("0.50",hw(a).view().grid.values[0][1]);
            cap(a,"VARIABLE");row(a,0);row(a,0);
            near(.5001,a.model().variable("A").re);
        });
        test("CW TABLE variable x ends at the range end even when step does not divide it",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"1","4","2");
            near(4,a.model().variable("x").re);
            equalsText("3",hw(a).view().grid.values[1][0]);
        });
        test("CW TABLE function-key definition and Table Range return to existing result grid",()->{
            var a=cw("Table");cwTableFunctions(a);cwRange(a,"-1","1",".5");
            paintNamed(a,shots,"CW-two-function-table");
            cap(a,"TOOLS");row(a,1);row(a,0);
            demand(hw(a).view().title.equals("Define f(x)"),"definition route missed");
            keys(a,"x","x²","EXE");
            equalsText("1",hw(a).view().grid.values[0][1]);equalsText("0.5",hw(a).view().grid.values[0][2]);
        });
        test("ES TABLE opens blank, displays three rows and fixed vertical rails, is read-only",()->{
            var a=es(6);line(a,0,"f(X)=▏");
            cap(a,"ALPHA",")","x²","+","1","÷","2","=");
            sequence(a,"=","-1","1",".5");
            demand(hw(a).view().grid.values.length==3,"ES viewport must show three rows");
            for(int x:new int[]{82,175,268}) demand(rail(a,x,113,206)>.78,"missing ES rail");
            click(a.physicalFace(),190,171);demand(hw(a).view().grid.selectedColumn==1,"read-only table tap did not select");
            cap(a,"7","=");equalsText("0.75",hw(a).view().grid.values[1][1]);
            paintNamed(a,shots,"ES-table-three-rows");
            cap(a,"AC");line(a,0,"f(X)=x^(2)+1/2▏");
        });
        test("ES STAT two-column type and command menus map actual LCD tap positions",()->{
            var a=es(2);click(a.physicalFace(),272,132);
            demand(hw(a).statisticsTable()!=null&&hw(a).statisticsTable().paired,"type 2 is on the right of row one");
            cap(a,"1","=");equalsText("0",hw(a).view().grid.values[0][1]);
            cap(a,"AC","SHIFT","1");paintNamed(a,shots,"ES-stat-two-column-menu");
            click(a.physicalFace(),273,132);is(a,HardwareModeSession.Screen.STAT_GRID);
        });
        test("CW STAT editor four rows, aligned rails; frequency blank on unused rows",()->{
            var a=cw("Statistics");cap(a,"OK","TOOLS");row(a,1);row(a,0);
            var g=hw(a).view().grid;demand(g.values.length==4,"CW STAT row count");
            equalsText("",g.values[0][1]);cap(a,"8","EXE");
            g=hw(a).view().grid;equalsText("1",g.values[0][1]);equalsText("",g.values[1][1]);
            for(int x:new int[]{74,146,218})demand(rail(a,x,114,208)>.78,"missing STAT rail");
            paintNamed(a,shots,"CW-stat-frequency-editor");
        });
        test("CW paired STAT uses zero for missing partner in a populated observation",()->{
            var a=cw("Statistics");row(a,1);sequence(a,"EXE","3");
            var g=hw(a).view().grid;equalsText("0",g.values[0][1]);equalsText("",g.values[1][1]);
        });
        test("CW STAT VARIABLE stores the selected observation; CATALOG does not spoof VARIABLE",()->{
            var a=cw("Statistics");cap(a,"OK","8","EXE","UP","CATALOG");
            is(a,HardwareModeSession.Screen.STAT_GRID);
            cap(a,"VARIABLE");row(a,1);row(a,0);
            near(8,a.model().variable("B").re);
        });
        test("CW STAT manual weighted results and aligned first/last-page rendering",()->{
            var a=cw("Statistics");officialStats(a);cap(a,"OK");row(a,0);
            paintNamed(a,shots,"CW-stat-page-one");
            line(a,0,"x̄ = 5.95");line(a,1,"Σx = 119");line(a,2,"Σx² = 837");
            line(a,7,"n = 20");line(a,9,"Q1 = 4");line(a,10,"Med = 6.5");line(a,11,"Q3 = 8");
            demand(ink(a,182,111,240,129)>3,"numeric value not beside '='");
            demand(ink(a,310,112,371,131)==0,"numeric value in right margin instead of beside '='");
            paintNamed(a,shots,"CW-stat-page-one");
            cap(a,"DOWN");demand(hw(a).view().selected==6,"Down must advance six result lines");
            cap(a,"PAGE_DOWN");demand(hw(a).view().selected==12,"page-down must show final partial page");
            paintNamed(a,shots,"CW-stat-page-three");
            cap(a,"PAGE_UP");demand(hw(a).view().selected==6,"page up from tail");
            cap(a,"UP");demand(hw(a).view().selected==0,"up back to first result page");
        });
        test("CW STAT result surface no longer opens a fabricated secondary result screen",()->{
            var a=cw("Statistics");cap(a,"OK");sequence(a,"EXE","2","4");cap(a,"OK");row(a,0);
            click(a.physicalFace(),192,124);is(a,HardwareModeSession.Screen.STAT_RESULTS);
            cap(a,"BACK");is(a,HardwareModeSession.Screen.STAT_GRID);
        });
        test("CW STAT Catalog linear prediction is inline postfix, not a second dialog",()->{
            var a=cw("Statistics");row(a,1);sequence(a,"EXE","1","2","3");
            keys(a,"UP","UP","UP","RIGHT");sequence(a,"EXE","3","5","7");
            cap(a,"OK");row(a,2);row(a,0);
            paintNamed(a,shots,"CW-stat-idle");
            cap(a,"5",".","5","CATALOG");row(a,0);row(a,3);
            demand(java.util.Arrays.asList(hw(a).view().lines).contains("ŷ"),"menu missing direct ŷ command");
            row(a,4);is(a,HardwareModeSession.Screen.STAT_CALC);line(a,0,"5.5ŷ▏");
            cap(a,"EXE");line(a,1,"= 12");
            paintNamed(a,shots,"CW-stat-prediction");
        });
        test("CW STAT Catalog quadratic hides r and provides both estimated x tokens",()->{
            var a=cw("Statistics");row(a,1);
            sequence(a,"EXE","1","2","3");keys(a,"UP","UP","UP","RIGHT");sequence(a,"EXE","1","4","9");
            cap(a,"OK");row(a,2);row(a,1);cap(a,"4","CATALOG");row(a,0);row(a,3);
            demand(java.util.Arrays.equals(hw(a).view().lines,new String[]{"a","b","c","x̂₁","x̂₂","ŷ"}),"wrong quadratic catalog");
            row(a,4);cap(a,"EXE");line(a,1,"= -2"); // x-hat 2 is the documented minus-root branch.
        });
        test("CW STAT normal standardization is a postfix key command",()->{
            var a=cw("Statistics");cap(a,"OK");sequence(a,"EXE","1","3");cap(a,"OK");row(a,1);
            cap(a,"3","CATALOG");row(a,0);row(a,3);
            demand(java.util.Arrays.equals(hw(a).view().lines,new String[]{"P(","Q(","R(","→t"}),"normal catalog includes extra simulated forms");
            row(a,3);cap(a,"EXE");line(a,1,"= 1");
        });
        test("CW STAT Calc retains the preceding expression and answer without relocating the new answer onto it",()->{
            var a=cw("Statistics");officialStats(a);cap(a,"OK");row(a,1);
            cap(a,"CATALOG");row(a,0);row(a,0);row(a,0);cap(a,"EXE");line(a,1,"= 119");
            cap(a,"CATALOG");row(a,0);row(a,1);row(a,0);cap(a,"EXE");
            line(a,1,"= 5.95");line(a,2,"sumX");line(a,3,"119");
            paintNamed(a,shots,"CW-stat-two-answers");
        });
        test("CW Spreadsheet tape stays on grid and shifted equality starts a formula from a cell",()->{
            var a=cw("Spreadsheet");cap(a,"2","EXE","SHIFT","(","3","+","4");
            is(a,HardwareModeSession.Screen.ANDROID_SHEET);
            equalsText("=3+4│",hw(a).view().grid.selectedValue);
            paintNamed(a,shots,"CW-sheet-inline-draft");
            cap(a,"EXE");
            near(2,hw(a).androidFlow().sheet().displayed("A1"));near(7,hw(a).androidFlow().sheet().displayed("A2"));
        });
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-lcd-audit-").toString());
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->{try{checkAudit(shots);}catch(Exception ex){throw new RuntimeException(ex);}});
        System.out.println("RESULT | "+passed+" passed, "+failures.size()+" failed");
        if(!failures.isEmpty())System.exit(1);
    }
}
