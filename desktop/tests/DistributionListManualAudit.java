package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
public class DistributionListManualAudit {
 static SwingLauncher list(){var a=cw("Distribution");row(a,1);row(a,0);return a;}
 static DistributionList data(SwingLauncher a){return a.hardwareSession().androidFlow().distributionList();}
 static HardwareModeSession.GridData grid(SwingLauncher a){return a.hardwareSession().view().grid;}
 static void run(Path shots)throws Exception{
  test("CW original list workflow x={2,3,4,5}, first result selected",()->{
   var a=list();sequence(a,"EXE","2","3","4","5");demand(data(a).firstVisibleRow()==1&&data(a).row()==4,"input row or viewport");paintNamed(a,shots,"CW-distribution-original-input");
   cap(a,"OK");sequence(a,"EXE","5",".5");cap(a,"OK");
   demand(data(a).row()==0&&data(a).firstVisibleRow()==0&&data(a).column()==0,"result selection differs from manual");
   equalsText("0.5",data(a).probabilityAt(0));equalsText("0.8125",data(a).probabilityAt(1));equalsText("0.96875",data(a).probabilityAt(2));equalsText("1",data(a).probabilityAt(3));
   paintNamed(a,shots,"CW-distribution-original-result");
   var metrics=LcdTouchMap.dataGrid(grid(a),true);demand(metrics.x(2)<230,"P column must not occupy right context panel");
   for(int[] sz:new int[][]{{540,590},{1100,790},{1800,1000}}){
    size(a,sz[0],sz[1]);for(int c=0;c<2;c++)for(int r=0;r<4;r++){
     click(a.physicalFace(),metrics.x(c)+metrics.column()/2,metrics.y(r)+metrics.row()/2);
     demand(data(a).row()==r&&data(a).column()==c,"pointer must select painted cell");
    }
    click(a.physicalFace(),305,140);demand(data(a).row()==3&&data(a).column()==1,"right detail panel treated as cell");
   }
  });
  test("CW list natural fraction and live variables evaluated at EXE and numeric retained",()->{
   var a=list();a.model().storeVariable("A",Complex.real(2));cap(a,"SHIFT","4","a b/c","2","RIGHT","EXE");
   demand(data(a).row()==1&&Double.parseDouble(data(a).inputAt(0))==1,"A/2 input not committed");
   cap(a,"SHIFT","a b/c","1","RIGHT","2","DOWN","1","RIGHT","EXE");
   demand(data(a).row()==2&&Double.parseDouble(data(a).inputAt(1))==3,"mixed fraction not evaluated");
   a.model().storeVariable("A",Complex.real(10));demand(Double.parseDouble(data(a).inputAt(0))==1,"cell was live formula");
   cap(a,"4","a b/c","2");paintNamed(a,shots,"CW-distribution-fraction-draft");cap(a,"RIGHT","EXE");
   demand(Double.parseDouble(data(a).inputAt(2))==2,"fraction commit");
  });
  test("CW List non-integer/out-of-range x produces row ERROR but valid neighboring result",()->{
   var a=list();sequence(a,"EXE","2","1.5","8","3");cap(a,"OK");sequence(a,"EXE","5",".5");cap(a,"OK");
   equalsText("0.5",data(a).probabilityAt(0));equalsText("ERROR",data(a).probabilityAt(1));equalsText("ERROR",data(a).probabilityAt(2));equalsText("0.8125",data(a).probabilityAt(3));
   demand(a.model().answer().re==0,"List result overwrote Ans");
  });
  test("CW list invalid math draft retained for correction, no row loss",()->{
   var a=list();cap(a,"2","÷","0","EXE");demand(data(a).row()==0&&data(a).typing(),"invalid value advanced");
   cap(a,"DEL","1","EXE");demand(data(a).row()==1&&Double.parseDouble(data(a).inputAt(0))==2,"correction not accepted");
  });
  test("CW list CATALOG scalar insertion and numeric recall while drafting",()->{
   var a=list();a.model().storeVariable("A",Complex.real(3));
   cap(a,"2","+","VARIABLE","EXE","EXE","EXE");demand(Double.parseDouble(data(a).inputAt(0))==5,"variable recall in draft");
   cap(a,"CATALOG");row(a,2);row(a,0);cap(a,"SHIFT","−","3",")","EXE");demand(Double.parseDouble(data(a).inputAt(1))==3,"catalog ABS in list");
  });
  test("CW list edit invalidates all P cells and retains source x values",()->{
   var a=list();sequence(a,"EXE","2","3");cap(a,"OK");sequence(a,"EXE","5",".5");cap(a,"OK","4","EXE");
   demand(!data(a).calculated()&&data(a).probabilityAt(1).isEmpty(),"stale P");
   equalsText("4",data(a).inputAt(0));equalsText("3",data(a).inputAt(1));
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
 SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception ex){throw new RuntimeException(ex);}});
 System.out.println("DIST LIST "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
