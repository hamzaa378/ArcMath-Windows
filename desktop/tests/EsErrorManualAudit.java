package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import java.nio.file.*;
public class EsErrorManualAudit {
 static void run(Path shots){
  for(String arrow:new String[]{"LEFT","RIGHT"}) test("ES official 14÷0×2 recovery using "+arrow,()->{
   var a=ModeInputOutputAudit.es(0);
   cap(a,"7","=","AC","1","4","÷","0","×","2","=");
   demand(a.model().errorState()!=null&&a.model().answer().re==7,"Math ERROR does not mutate Ans");
   demand(a.model().errorState().caret()==4,"ES cursor after zero");
   paintNamed(a,shots,"ES-math-error");
   cap(a,arrow);demand(a.model().errorState()==null&&a.model().cursor()==4&&!a.model().showingResult(),"editable error location");
   cap(a,"LEFT","1","=");demand(Math.abs(a.model().answer().re-2.8)<1e-10,"manual corrected answer");
   cap(a,"AC","9","÷","0","=","AC");demand(a.model().errorState()==null&&a.model().input().isEmpty()&&Math.abs(a.model().answer().re-2.8)<1e-10,"AC cancels failed calculation");
  });
 }
 public static void main(String[] args)throws Exception{
   Path out=args.length>0?Files.createDirectories(Path.of(args[0])):null;
   SwingUtilities.invokeAndWait(()->run(out));
   System.out.println("ES ERROR "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
