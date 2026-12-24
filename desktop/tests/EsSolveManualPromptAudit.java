package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import java.nio.file.*;
public class EsSolveManualPromptAudit {
 static void run(Path shots){
  test("ES original multi-variable SOLVE prompt order and one equals final solve",()->{
    var a=ModeInputOutputAudit.es(0);
    a.model().setInput("Y=AX^2+B");cap(a,"SHIFT","CALC");
    // Exact manual example: Y=0, A=1, B=-2, then starting X=1.
    paintNamed(a,shots,"ES-solve-Y-prompt");
    cap(a,"0","=","1","=","(-)","2","=");
    paintNamed(a,shots,"ES-solve-X-start");
    cap(a,"1","=");
    demand(Math.abs(a.model().answer().re-Math.sqrt(2))<1e-8,"single equals solves official example");
    demand(Math.abs(a.model().variable("x").re-Math.sqrt(2))<1e-8,"X updated");
    paintNamed(a,shots,"ES-solve-manual-answer");
  });
  test("ES original repeated SOLVE prompts accept remembered initial guess",()->{
    var a=ModeInputOutputAudit.es(0);a.model().setInput("Y=X^2-X+1");cap(a,"SHIFT","CALC","3","=","1","=");
    demand(Math.abs(a.model().answer().re-2)<1e-8,"first root");
    cap(a,"=","7","=","=");demand(Math.abs(a.model().answer().re-3)<1e-8,"second root");
    cap(a,"=","1","3","=","=");demand(Math.abs(a.model().answer().re-4)<1e-8,"third root");
  });
  test("ES explicit target Y and continuation preserves input until AC",()->{
    var a=ModeInputOutputAudit.es(0);a.model().setInput("Y=X+5,Y");cap(a,"SHIFT","CALC","2","=","0","=");
    demand(a.model().answer().re==7&&a.model().variable("y").re==7,"explicit target Y");
    cap(a,"AC");a.model().setInput("X^2+1");cap(a,"SHIFT","CALC","1","=");
    demand(!a.model().showingResult()||a.model().answer().re==7,"impossible real root must not overwrite Ans");
    paintNamed(a,shots,"ES-solve-continue");
    cap(a,"AC");demand(a.hardwareSession()==null,"cancel");
  });
 }
 public static void main(String[] args)throws Exception{
   Path out=args.length>0?Files.createDirectories(Path.of(args[0])):null;
   SwingUtilities.invokeAndWait(()->run(out));
   System.out.println("ES SOLVE MANUAL "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
