package com.novacalc.desktop;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.ReleaseEquivalenceFixTest.stage;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class EquationPageArtworkAudit {
 static void run(Path shots){
  test("ES official quadratic examples end after the distinct roots",()->{
   var a=es(4);cap(a,"3");sequence(a,"=","1","1",".75");cap(a,"=");
   var v=hw(a).view();demand(v.pageCount==2&&v.pageIndex==0,"ES root pages: "+v.footer);
   cap(a,"=");v=hw(a).view();demand(v.pageCount==2&&v.pageIndex==1,"ES second root");
   paintNamed(a,shots,"ES-EQN-last-root");
   cap(a,"=");stage(a,AndroidModeFlow.Stage.GRID);
   var b=es(4);cap(b,"3");sequence(b,"=","1","-2","1");cap(b,"=");
   demand(hw(b).view().pageCount==1,"ES repeated root only");cap(b,"=");stage(b,AndroidModeFlow.Stage.GRID);
  });
  test("CW polynomial title, i flag and page state for documented quadratics",()->{
   var a=cw("Equation");row(a,1);row(a,0);sequence(a,"EXE","1","2","-2");cap(a,"EXE");
   var v=hw(a).view();demand(v.pageIndex==0&&v.pageCount==4&&v.polynomialComplex,"CW page metadata");
   equalsText("ax²+bx+c=0",com.novacalc.app.math.CwCoefficientScreen.polynomialHeading(v.title));
   paintNamed(a,shots,"CW-EQN-first-root");
   cap(a,"EXE","EXE");demand(hw(a).view().pageIndex==2,"CW vertex page");paintNamed(a,shots,"CW-EQN-vertex-x");
   cap(a,"EXE");paintNamed(a,shots,"CW-EQN-vertex-y");cap(a,"EXE");stage(a,AndroidModeFlow.Stage.GRID);
  });
  test("CW manual complex common denominator rendering",()->{
   var a=cw("Equation");row(a,1);row(a,0);sequence(a,"EXE","2","3","4");cap(a,"EXE");
   paintNamed(a,shots,"CW-EQN-common-denominator");
   cap(a,"FORMAT");row(a,1);paintNamed(a,shots,"CW-EQN-polar");
  });
  test("CW simultaneous state uses two directions, no invented pages",()->{
   var a=cw("Equation");row(a,0);row(a,0);sequence(a,"EXE","1","2","3","2","3","4");cap(a,"EXE");
   demand(hw(a).view().pageCount==2&&hw(a).view().pageIndex==0,"simul pages");
   paintNamed(a,shots,"CW-simul-first-root");cap(a,"EXE");paintNamed(a,shots,"CW-simul-last-root");
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));
  System.out.println("EQUATION PAGE ART "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
