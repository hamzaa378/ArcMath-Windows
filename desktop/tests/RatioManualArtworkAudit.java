package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.StudioHardwareUseTest.click;
import static com.novacalc.desktop.HF10RenderedGeometryTest.dark;
/** Original Ratio guide using_calc11_disp01 and disp02. */
public class RatioManualArtworkAudit {
 static BufferedImage render(SwingLauncher a){
   var p=new PhysicalFacePanel(a.model(),key->{});p.setSize(420,875);p.setHardwareView(hw(a).view());return HF10RenderedGeometryTest.render(p);
 }
 static void run(Path shots){
  test("CW manual Ratio inline underlined fields, reverse selection, separate bottom detail",()->{
   var a=cw("Ratio");row(a,0);sequence(a,"EXE","3","8","12");
   var v=hw(a).view();demand(v.grid.selectedColumn==2&&v.grid.selectedValue.equals("12"),"selected coefficient");
   BufferedImage b=render(a);
   for(int c=0;c<3;c++){
    int x=37+Math.round(347*CwCoefficientScreen.ratioCenter(c,true));
    demand(dark(b,x-25,178,50,4)>=35,"missing coefficient underline "+c);
   }
   demand(dark(b,294,159,50,19)>200,"reverse selection");
   demand(dark(b,315,220,60,28)>20,"bottom selected value");
   demand(dark(b,74,86,34,16)>4,"MathI indicator");
   demand(dark(b,290,160,14,22)>4,"second colon not covered");
   demand(dark(b,158,120,85,23)<35,"invented centered Ratio title");
   paintNamed(a,shots,"CW-ratio-manual-editor");
   click(a.physicalFace(),89,176);demand(hw(a).view().grid.selectedColumn==0,"pointer follows coefficient art");
   cap(a,"RIGHT","RIGHT","EXE");demand(hw(a).view().lines[0].equals("X = 9/2"),"manual result "+java.util.Arrays.toString(hw(a).view().lines));
   paintNamed(a,shots,"CW-ratio-manual-result");
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));
  System.out.println("RATIO ART "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
