package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.RegisterLcdAudit.cwToken;

public final class PhysicalLinearAlgebraAudit {
    static void close(double e,double v,String label){demand(Math.abs(v-e)<=Math.abs(e)*3e-13+1e-280,label+" expected "+e+" got "+v);}
    static void run(Path shots){
        test("CW determinant and inverse no longer reject invertible disparate-scale matrix",()->{
            var a=cw("Matrix");a.model().storedMatrices.put("MatA",new double[][]{{1e90,0},{0,1e-90}});
            hw(a).insertCatalogText("det(MatA)");cap(a,"EXE");close(1,a.model().answer().re,"determinant");
            cap(a,"AC");cwToken(a,0);cap(a,"SHIFT","xʸ","EXE");
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.MATRIX_RESULT,"expected matrix answer");
            double[][] ans=a.model().storedMatrices.get("MatAns");
            close(1e-90,ans[0][0],"inverse 0");close(1e90,ans[1][1],"inverse 1");
            paintNamed(a,shots,"CW-scaled-matrix-inverse");
            cap(a,"SHIFT","xʸ","EXE");
            demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.MATRIX_RESULT,"inverse continued from MatAns");
            close(1e90,a.model().storedMatrices.get("MatAns")[0][0],"inverse of inverse");
        });
        test("CW matrix multiplication keeps cancellation residue and z recall works",()->{
            var a=cw("Matrix");
            a.model().storedMatrices.put("MatA",new double[][]{{1e80,1,-1e80}});
            a.model().storedMatrices.put("MatB",new double[][]{{1e10},{1},{1e10}});
            a.model().storeVariable("z",Complex.real(2));
            cap(a,"SHIFT","×10ˣ");cwToken(a,0);cap(a,"×");cwToken(a,1);cap(a,"EXE");
            close(2,a.model().storedMatrices.get("MatAns")[0][0],"scaled cancellation residue");
        });
        test("CW matrix range underflow is retained as zero in MatAns, overflow cannot be hidden",()->{
            var a=cw("Matrix");a.model().storedMatrices.put("MatA",new double[][]{{1e-99,0},{0,1e-99}});
            cap(a,".","1");cwToken(a,0);cap(a,"EXE");
            close(0,a.model().storedMatrices.get("MatAns")[0][0],"underflow stored");
            cap(a,"AC");a.model().storedMatrices.put("MatA",new double[][]{{1e99,0},{0,1e99}});
            hw(a).insertCatalogText("MatA*100/100");cap(a,"EXE");
            demand(hw(a).view().title.equals("Math ERROR")&&hw(a).view().footer.equals("register-error"),"intermediate overflow page: "+hw(a).view().title);
            close(0,a.model().storedMatrices.get("MatAns")[0][0],"old MatAns retained");
            paintNamed(a,shots,"CW-matrix-range-error");cap(a,"BACK");
            demand(hw(a).view().title.equals("MATRIX")&&hw(a).view().lines[0].contains("MatA"),"Back returns to existing expression");
        });
        test("CW register scalar evaluation retains full physical Ans precision",()->{
            var a=cw("Matrix");
            sequence(a,"EXE","100000000000000000001");
            demand(a.model().answer().decimalValue()!=null&&a.model().answer().decimalValue().toPlainString().equals("100000000000000000001"),"full decimal Ans");
        });
        test("CW vector dot, angle, magnitude and unit handle extreme scales",()->{
            var a=cw("Vector");a.model().storedVectors.put("VctA",new double[]{1e80,1,-1e80});a.model().storedVectors.put("VctB",new double[]{1e10,1,1e10});
            cwToken(a,0);hw(a).insertCatalogText("·");cwToken(a,1);cap(a,"EXE");close(1,a.model().answer().re,"dot cancellation");
            cap(a,"AC");a.model().storedVectors.put("VctA",new double[]{1,0});a.model().storedVectors.put("VctB",new double[]{1,1e-30});
            hw(a).insertCatalogText("Angle(VctA,VctB)");cap(a,"EXE");close(Math.toDegrees(1e-30),a.model().answer().re,"tiny angle");
            cap(a,"AC");a.model().storedVectors.put("VctA",new double[]{1e-99,1e-99});
            hw(a).insertCatalogText("UnitV(VctA)");cap(a,"EXE");
            double[] v=a.model().storedVectors.get("VctAns");close(Math.sqrt(.5),v[0],"unit tiny vector");close(Math.sqrt(.5),v[1],"unit 2");
        });
        test("ES matrix physical error screen cancels without overwriting prior result",()->{
            var a=es(5);cap(a,"AC");
            a.model().storedMatrices.put("MatA",new double[][]{{1,1},{1,1}});a.model().storedMatrices.put("MatAns",new double[][]{{2,0},{0,2}});
            hw(a).insertCatalogText("MatA^-1");cap(a,"=");
            demand(hw(a).view().title.equals("Math ERROR")&&hw(a).view().footer.equals("register-error"),"ES Math ERROR");
            close(2,a.model().storedMatrices.get("MatAns")[0][0],"prior answer");
            paintNamed(a,shots,"ES-matrix-error");cap(a,"AC");demand(hw(a).view().title.equals("MATRIX"),"ES cancel returns");
        });
    }
    static void properties(){
        Random r=new Random(426231238);int checks=0;
        for(int t=0;t<300;t++){
            int n=2+r.nextInt(3);double[][] a=new double[n][n];
            int[] exponent=new int[n];int combined=0;
            for(int i=0;i<n;i++){exponent[i]=i==n-1?-combined:r.nextInt(81)-40;combined+=exponent[i];a[i][i]=Math.pow(10,exponent[i]);}
            close(1,PhysicalLinearAlgebra.determinant(a),"diagonal det");checks++;
            double[][] inv=PhysicalLinearAlgebra.inverse(a);
            for(int i=0;i<n;i++){close(Math.pow(10,-exponent[i]),inv[i][i],"diagonal inverse");checks++;}
        }
        for(int t=0;t<600;t++){
            double huge=Math.pow(10,30+r.nextInt(57)),small=1+r.nextInt(1000);
            close(small,PhysicalLinearAlgebra.dot(new double[]{huge,small,-huge},new double[]{1,1,1}),"dot exact residual");checks++;
            double[][] p=PhysicalLinearAlgebra.multiply(new double[][]{{huge,small,-huge}},new double[][]{{1},{1},{1}});
            close(small,p[0][0],"matrix exact residual");checks++;
        }
        System.out.println("PASS independent diagonal and exact cancellation results: "+checks);
    }
    public static void main(String[] args)throws Exception{
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->run(shots));properties();
        System.out.println("Physical linear algebra "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
    }
}
