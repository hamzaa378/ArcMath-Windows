package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;

public final class RegisterLcdAudit {
    static AndroidModeFlow flow(SwingLauncher a){return hw(a).androidFlow();}
    static void stage(SwingLauncher a,AndroidModeFlow.Stage expected){
        demand(flow(a).stage()==expected,"expected "+expected+" but got "+flow(a).stage()+": "+hw(a).view().title);
    }
    static void seed(SwingLauncher a){
        a.model().storedMatrices.put("MatA",new double[][]{{2,1},{1,1}});
        a.model().storedMatrices.put("MatB",new double[][]{{2,-1},{-1,2}});
        a.model().storedVectors.put("VctA",new double[]{1,2});
        a.model().storedVectors.put("VctB",new double[]{3,4});
    }
    static void cwToken(SwingLauncher a,int n){cap(a,"CATALOG");row(a,0);row(a,n);}
    static void esToken(SwingLauncher a,String mode,int n){cap(a,"SHIFT",mode,Integer.toString(n));}
    static void cwMatrix(SwingLauncher a){
        seed(a);cwToken(a,0);cap(a,"×");cwToken(a,1);cap(a,"EXE");
    }
    static void cwVector(SwingLauncher a){
        seed(a);cwToken(a,0);cap(a,"+");cwToken(a,1);cap(a,"EXE");
    }
    static void run(Path shots)throws Exception{
        test("CW Matrix TOOLS opens register list, without a substitute operation form",()->{
            var a=cw("Matrix");cap(a,"TOOLS");line(a,0,"MatA:None");
            demand(hw(a).view().lines.length==4,"expected four matrix registers");
            paintNamed(a,shots,"CW-Matrix-registers");
        });
        test("CW Matrix Edit and Define New, no invented View item",()->{
            var a=cw("Matrix");seed(a);cap(a,"TOOLS");row(a,0);
            demand(Arrays.equals(hw(a).view().lines,new String[]{"Edit","Define New"}),"incorrect stored register menu");
            // Physical Norm display omits a binary64 storage-only trailing .0.
            row(a,0);equalsText("2",hw(a).view().grid.values[0][0]);
        });
        test("CW Matrix last EXE commits but stays in bracket editor",()->{
            var a=cw("Matrix");cap(a,"VARIABLE");row(a,0);row(a,2);
            sequence(a,"EXE","2","1","1","1");
            paintNamed(a,shots,"CW-Matrix-editor");
            stage(a,AndroidModeFlow.Stage.GRID);
            demand(Arrays.deepEquals(a.model().storedMatrices.get("MatA"),new double[][]{{2,1},{1,1}}),"MatA was not committed");
            cap(a,"OK");stage(a,AndroidModeFlow.Stage.EXPRESSION);
        });
        test("CW Matrix bracket rails and pointer stay aligned at compact and normal sizes",()->{
            var a=cw("Matrix");cap(a,"VARIABLE");row(a,0);row(a,2);
            for(int w:new int[]{540,1040}){
                size(a,w,w==540?590:720);
                demand(PhysicalLcdParityAudit.rail(a,73,130,175)>.72,"missing bracket at "+w);
                click(a.physicalFace(),194,166);
                var g=hw(a).view().grid;demand(g.selectedRow==1&&g.selectedColumn==1,"tap did not select bottom right");
            }
        });
        test("CW Matrix manual product shows MatAns, selected cell and read-only contents",()->{
            var a=cw("Matrix");cwMatrix(a);stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);
            paintNamed(a,shots,"CW-Matrix-answer");
            var g=hw(a).view().grid;equalsText("MatAns",g.context);equalsText("3",g.selectedValue);
            cap(a,"RIGHT");equalsText("0",hw(a).view().grid.selectedValue);
            cap(a,"8");equalsText("0",hw(a).view().grid.selectedValue);
            demand(Arrays.deepEquals(a.model().storedMatrices.get("MatAns"),new double[][]{{3,0},{1,1}}),"wrong product");
        });
        test("CW MatAns TOOLS Store makes an independent editable MatD copy",()->{
            var a=cw("Matrix");cwMatrix(a);cap(a,"TOOLS");line(a,1,"Store");row(a,1);row(a,3);
            stage(a,AndroidModeFlow.Stage.GRID);demand(hw(a).view().grid.context.startsWith("MatD"),"did not open MatD");
            cap(a,"9","EXE");near(9,a.model().storedMatrices.get("MatD")[0][0]);near(3,a.model().storedMatrices.get("MatAns")[0][0]);
        });
        test("CW MatAns TOOLS back restores selected answer, not a stale expression",()->{
            var a=cw("Matrix");cwMatrix(a);cap(a,"RIGHT","TOOLS","BACK");
            stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);equalsText("0",hw(a).view().grid.selectedValue);
        });
        test("CW Matrix editor Store copies a register without requiring a calculation first",()->{
            var a=cw("Matrix");seed(a);cap(a,"VARIABLE");row(a,0);row(a,0);
            cap(a,"TOOLS");row(a,1);row(a,2);stage(a,AndroidModeFlow.Stage.GRID);
            demand(Arrays.deepEquals(a.model().storedMatrices.get("MatA"),a.model().storedMatrices.get("MatC")),"did not copy matrix");
            demand(!a.model().storedMatrices.containsKey("MatAns"),"copy created invented answer");
        });
        test("CW bad cell entry leaves register untouched and remains correctable",()->{
            var a=cw("Matrix");seed(a);cap(a,"VARIABLE");row(a,0);row(a,0);
            cap(a,"1","÷","0","EXE");stage(a,AndroidModeFlow.Stage.GRID);
            demand(flow(a).notice().contains("ERROR"),"no error in current screen");
            near(2,a.model().storedMatrices.get("MatA")[0][0]);
            cap(a,"DEL","2","EXE");near(.5,a.model().storedMatrices.get("MatA")[0][0]);
        });
        test("CW Matrix BACK discards an unconfirmed draft, not a stored number",()->{
            var a=cw("Matrix");seed(a);cap(a,"VARIABLE");row(a,0);row(a,0);
            cap(a,"1","÷","0","BACK");stage(a,AndroidModeFlow.Stage.EXPRESSION);
            near(2,a.model().storedMatrices.get("MatA")[0][0]);
        });
        test("CW Matrix exact inverse shows fraction cells and singular inverse preserves answer",()->{
            var a=cw("Matrix");
            a.model().storedMatrices.put("MatA",new double[][]{{2,0},{0,2}});
            a.model().storedMatrices.put("MatB",new double[][]{{1,1},{1,1}});
            cwToken(a,0);cap(a,"CATALOG");row(a,0);row(a,5);row(a,2);cap(a,"EXE");
            stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);
            equalsText("1/2",hw(a).view().grid.selectedValue);
            paintNamed(a,shots,"CW-Matrix-Fraction");
            cap(a,"AC");cwToken(a,1);cap(a,"CATALOG");row(a,0);row(a,5);row(a,2);cap(a,"EXE");
            stage(a,AndroidModeFlow.Stage.EXPRESSION);
            demand(!flow(a).notice().isBlank(),"singular error not shown");
            near(.5,a.model().storedMatrices.get("MatAns")[0][0]);
        });
        test("CW Vector digits commit on same column editor; TOOLS goes directly to registers",()->{
            var a=cw("Vector");cap(a,"TOOLS");line(a,0,"VctA:None");row(a,0);row(a,1);
            sequence(a,"EXE","1","2");stage(a,AndroidModeFlow.Stage.GRID);
            demand(Arrays.equals(a.model().storedVectors.get("VctA"),new double[]{1,2}),"VctA not committed");
            paintNamed(a,shots,"CW-Vector-editor");
        });
        test("CW Vector manual sum shows vertical VctAns, then continues with answer",()->{
            var a=cw("Vector");cwVector(a);
            var g=hw(a).view().grid;demand(g!=null,"VctAns lacks bracket cells");
            demand(g.values.length==2&&g.headings.length==1,"CW vector must be vertical");
            equalsText("4",g.selectedValue);paintNamed(a,shots,"CW-Vector-answer");
            cap(a,"DOWN");equalsText("6",hw(a).view().grid.selectedValue);
            cap(a,"−");cwToken(a,0);cap(a,"EXE");
            demand(Arrays.equals(a.model().storedVectors.get("VctAns"),new double[]{3,4}),"answer continuation calculation incorrect");
        });
        test("CW VctAns Store copies to VctD and opens destination",()->{
            var a=cw("Vector");cwVector(a);cap(a,"TOOLS");row(a,1);row(a,3);stage(a,AndroidModeFlow.Stage.GRID);
            demand(hw(a).view().grid.context.startsWith("VctD"),"wrong copy destination");
            cap(a,"7","EXE");near(7,a.model().storedVectors.get("VctD")[0]);near(4,a.model().storedVectors.get("VctAns")[0]);
        });
        test("ES Matrix SHIFT 4 Data can define MatB directly from MatA editor",()->{
            var a=es(5);cap(a,"1","5");sequence(a,"=","2","1","1","1");
            stage(a,AndroidModeFlow.Stage.GRID);
            cap(a,"SHIFT","4","2","2","5");sequence(a,"=","2","-1","-1","2");
            stage(a,AndroidModeFlow.Stage.GRID);cap(a,"AC");
            esToken(a,"4",3);cap(a,"×");esToken(a,"4",4);cap(a,"=");
            stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);paintNamed(a,shots,"ES-Matrix-answer");
            demand(Arrays.deepEquals(a.model().storedMatrices.get("MatAns"),new double[][]{{3,0},{1,1}}),"wrong classic product");
        });
        test("ES Matrix result = does not open a fabricated MatAns cell popup",()->{
            var a=es(5);seed(a);cap(a,"AC");esToken(a,"4",3);cap(a,"=");
            stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);cap(a,"=");stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);
        });
        test("ES Vector Data, row storage and horizontal VctAns",()->{
            var a=es(7);cap(a,"1","2");sequence(a,"=","1","2");
            var g=hw(a).view().grid;demand(g!=null&&g.values.length==1&&g.headings.length==2,"classic vector editor not horizontal");
            cap(a,"SHIFT","5","2","2","2");sequence(a,"=","3","4");cap(a,"AC");
            esToken(a,"5",3);cap(a,"+");esToken(a,"5",4);cap(a,"=");
            g=hw(a).view().grid;demand(g!=null&&g.values.length==1&&g.headings.length==2,"classic VctAns not horizontal");
            equalsText("4",g.values[0][0]);equalsText("6",g.values[0][1]);
            paintNamed(a,shots,"ES-Vector-answer");
        });
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-register-").toString());
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception ex){throw new RuntimeException(ex);}});
        System.out.println("RESULT | "+passed+" passed, "+failures.size()+" failed");
        if(!failures.isEmpty())System.exit(1);
    }
}
