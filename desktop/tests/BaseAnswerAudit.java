package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class BaseAnswerAudit {
 static void run(){
  for(boolean cw:new boolean[]{false,true})test((cw?"CW":"ES")+" Base-N numerical Ans survives AC and valid result updates shared memory",()->{
   var a=cw?ModeInputOutputAudit.cw("Base-N"):ModeInputOutputAudit.es(3);
   a.model().restoreAnswer(Complex.real(12));
   cap(a,"Ans","+","3",cw?"EXE":"=");
   demand(a.model().answer().re==15,"decimal remembered answer");
   cap(a,"AC",cw?"FORMAT":"xʸ","Ans","+","1",cw?"EXE":"=");
   demand(a.model().answer().re==16,"Ans interpreted as number not hex text");
   cap(a,"AC","Ans","÷","0",cw?"EXE":"=");
   demand(a.model().answer().re==16,"failed division leaves Ans");
   if(cw)ModeInputOutputAudit.mode(a,0);else cap(a,"MODE","1");
   cap(a,"AC","Ans","+","2",cw?"EXE":"=");
   demand(a.model().answer().re==18,"answer crosses app boundary");
  });
 }
 public static void main(String[] args)throws Exception{
   SwingUtilities.invokeAndWait(BaseAnswerAudit::run);
   System.out.println("BASE ANS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
