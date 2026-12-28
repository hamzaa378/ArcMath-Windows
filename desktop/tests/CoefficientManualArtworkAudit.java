package com.novacalc.desktop;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.StudioHardwareUseTest.click;
import static com.novacalc.desktop.HF10RenderedGeometryTest.dark;
public class CoefficientManualArtworkAudit {
 static BufferedImage render(SwingLauncher a){var p=new PhysicalFacePanel(a.model(),k->{});p.setSize(420,875);p.setHardwareView(hw(a).view());return HF10RenderedGeometryTest.render(p);}
 static void run(Path shots){
  test("CW manual simultaneous editor scrolls coefficients, reverse selection, lower-right detail",()->{
   var a=cw("Equation");row(a,0);row(a,1);
   sequence(a,"EXE","1","-1","1","2","1","1","-1","0","-1","1","1","4");
   var t=hw(a).view().grid;demand(t.selectedColumn==3&&t.selectedRow==2,"last coefficient");
   var b=render(a);demand(dark(b,266,174,68,21)>200,"reverse final coefficient");
   demand(dark(b,326,223,45,26)>20,"selected detail lower right");
   demand(dark(b,74,86,34,16)>4,"MathI indicator");
   paintNamed(a,shots,"CW-simul-coefficient-right-scroll");
   click(a.physicalFace(),96,139);demand(hw(a).view().grid.selectedColumn==1&&hw(a).view().grid.selectedRow==0,"tap maps to scrolled y field");
   cap(a,"LEFT");demand(hw(a).view().grid.selectedColumn==0,"left returns x field");
   paintNamed(a,shots,"CW-simul-coefficient-left-scroll");
  });
  test("CW polynomial and inequality equation heading and selected bottom detail",()->{
   for(String mode:new String[]{"Equation","Inequality"}){
    var a=cw(mode);
    if(mode.equals("Equation")){row(a,1);row(a,0);}else{row(a,0);row(a,2);}
    sequence(a,"EXE","1","2","-3");var b=render(a);
    demand(dark(b,265,146,67,20)>120,"reverse selected coefficient");
    demand(dark(b,326,223,45,26)>20,"selected coefficient bottom right");
    demand(dark(b,74,86,34,16)>4,"MathI indicator");
    paintNamed(a,shots,"CW-"+mode+"-coefficient-manual");
   }
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));System.out.println("COEFFICIENT ART "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
