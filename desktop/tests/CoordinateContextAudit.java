package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import java.nio.file.*;
public class CoordinateContextAudit {
 static void near(double a,double b){demand(Math.abs(a-b)<1e-9,"expected "+a+" actual "+b);}
 static void row(SwingLauncher a,int r){ModeInputOutputAudit.row(a,r);}
 static void run(Path shots){
  test("CW Calculate inline Pol output and both variable memories",()->{
    var a=ModeInputOutputAudit.cw("Calculate");
    cap(a,"CATALOG");row(a,3);row(a,3);
    demand(a.model().input().startsWith("Pol("),"inline Pol, not second form: "+a.model().input());
    cap(a,"3","SHIFT",")","4",")","EXE");
    near(5,a.model().variable("x").re);near(Math.toDegrees(Math.atan2(4,3)),a.model().variable("y").re);
    demand(a.model().result().startsWith("r=5, θ="),"pair output: "+a.model().result());
    paintNamed(a,shots,"CW-coordinate-inline");
    cap(a,"AC","CATALOG");row(a,3);row(a,4);cap(a,"2","SHIFT",")","9","0",")","EXE");
    near(0,a.model().variable("x").re);near(2,a.model().variable("y").re);
    demand(a.model().result().equals("x=0, y=2"),"rect pair layout");
  });
  test("ES PLUS correct SHIFT Pol/Rec comma paths, X/Y and ENG",()->{
    var a=ModeInputOutputAudit.es(0);
    cap(a,"SHIFT","+","3","SHIFT",")","4",")","=");
    near(5,a.model().variable("x").re);near(Math.toDegrees(Math.atan2(4,3)),a.model().variable("y").re);
    demand(a.model().result().startsWith("r=5, θ="),"ES pair: "+a.model().result());
    paintNamed(a,shots,"ES-coordinate-inline");
    cap(a,"AC","SHIFT","−","2","SHIFT",")","9","0",")","=");
    demand(a.model().result().equals("X=0, Y=2"),"ES rect pair output "+a.model().result());
    cap(a,"AC","1","2","3","4","=","ENG");
    demand(a.model().result().equals("1.234E3"),"initial ENG: "+a.model().result());
    cap(a,"ENG");demand(a.model().result().equals("1234E0"),"ENG repeat");
    cap(a,"SHIFT","ENG");demand(a.model().result().equals("1.234E3"),"ENG reverse");
  });
  test("CW Matrix CATALOG common calculation groups use live register expression",()->{
    var a=ModeInputOutputAudit.cw("Matrix");
    cap(a,"CATALOG");
    demand(a.hardwareSession().view().lines[0].equals("Matrix")&&a.hardwareSession().view().lines[1].equals("Func Analysis"),"correct groups");
    row(a,1);row(a,0);cap(a,"x","x²","SHIFT",")","3",")","EXE");
    near(6,a.model().answer().re);
    cap(a,"AC","CATALOG");row(a,4);row(a,4);cap(a,"2","SHIFT",")","9","0",")","EXE");
    near(0,a.model().variable("x").re);near(2,a.model().variable("y").re);
  });
  test("CW Ratio coefficient catalog insertion/cancel and variable recall while typing",()->{
    var a=ModeInputOutputAudit.cw("Ratio");row(a,0);a.model().storeVariable("A",Complex.real(7));
    cap(a,"2","+","CATALOG","RIGHT","BACK","BACK","VARIABLE","RIGHT","EXE","EXE");
    var g=a.hardwareSession().androidFlow().grid();
    demand(g!=null,"coefficient grid retained");
    near(9,Expression.eval(g.text(0,0),a.model().angle(),a.model().variables()).re);
    near(7,a.model().variable("a").re);
    cap(a,"CATALOG");row(a,2);row(a,0);cap(a,"SHIFT","−","3",")","EXE");
    near(3,Expression.eval(g.text(0,1),a.model().angle(),a.model().variables()).re);
  });
  test("CW Distribution parameter CATALOG scalar function is usable",()->{
    var a=ModeInputOutputAudit.cw("Distribution");row(a,2);
    cap(a,"CATALOG");row(a,2);row(a,0);cap(a,"SHIFT","−","1",")");
    demand(a.hardwareSession().fullText().contains("abs("),"function inline in normal PD parameter "+a.hardwareSession().fullText());
  });
 }
 public static void main(String[] args)throws Exception{
   Path p=args.length>0?Path.of(args[0]):null;if(p!=null)Files.createDirectories(p);
   SwingUtilities.invokeAndWait(()->run(p));
   System.out.println("CONTEXT "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
