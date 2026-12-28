package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
public class DistributionParameterManualAudit {
 static void run(Path shots)throws Exception{
  test("CW Normal PD numeric parameter confirmation stores numeric rather than live expression",()->{
   var a=cw("Distribution");row(a,2);a.model().storeVariable("A",Complex.real(36));
   cap(a,"SHIFT","4","EXE");a.model().storeVariable("A",Complex.real(100));cap(a,"3","5","EXE","2","EXE");
   demand(a.hardwareSession().view().selected==3,"Execute not selected");
   paintNamed(a,shots,"CW-normal-PD-original-parameters");cap(a,"OK");
   demand(Math.abs(a.model().answer().re-.17603266338214976)<1e-12,"input expression reevaluated after variable changed");
   cap(a,"OK");demand(a.hardwareSession().view().lines[0].startsWith("x: 36"),"stored parameter was not numeric");
  });
  test("CW Normal PD selects and scrolls exact touch row; header and scrollbar inert",()->{
   var a=cw("Distribution");row(a,2);
   for(int[] sz:new int[][]{{540,590},{1100,790},{1700,1100}}){
    size(a,sz[0],sz[1]);cap(a,"UP"); // initial x -> Execute; viewport μ,σ,Execute
    demand(a.hardwareSession().view().selected==3,"cyclic selector");
    click(a.physicalFace(),100,151);demand(a.hardwareSession().view().selected==1,"μ row touch");
    click(a.physicalFace(),100,115);demand(a.hardwareSession().view().selected==1,"title executed");
    click(a.physicalFace(),100,151);demand(a.hardwareSession().view().selected==1,"viewport scrolled too early");
    cap(a,"UP");click(a.physicalFace(),100,151);demand(a.hardwareSession().view().selected==0,"x row touch after viewport moved");
    click(a.physicalFace(),100,223);demand(a.hardwareSession().view().selected==2,"σ row touch");
    click(a.physicalFace(),383,224);demand(a.hardwareSession().view().selected==2,"scrollbar executed");
    cap(a,"UP","UP");
   }
  });
  test("CW invalid numeric field prevents advancing; Back returns same draft",()->{
   var a=cw("Distribution");row(a,2);cap(a,"1","÷","0","EXE");
   demand(a.hardwareSession().androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR,"invalid field accepted");
   cap(a,"BACK");demand(a.hardwareSession().view().selected==0&&a.hardwareSession().view().lines[0].contains("1/0"),"invalid source was lost");
   cap(a,"DEL","2","EXE");demand(a.hardwareSession().view().selected==1,"correction not accepted");
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
 SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception ex){throw new RuntimeException(ex);}});
 System.out.println("DIST PARAM "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
