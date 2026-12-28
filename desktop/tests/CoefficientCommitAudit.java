package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class CoefficientCommitAudit {
 static void run(){
  test("CW coefficients register numeric value at EXE, not live variable references",()->{
   var a=ModeInputOutputAudit.cw("Equation");ModeInputOutputAudit.row(a,1);ModeInputOutputAudit.row(a,0);
   a.model().storeVariable("A",Complex.real(2));cap(a,"SHIFT","4","EXE");
   var g=a.hardwareSession().androidFlow().grid();equalsText("2",g.text(0,0));
   a.model().storeVariable("A",Complex.real(8));equalsText("2",g.text(0,0));
   demand(g.column()==1,"advance");
  });
  test("CW invalid numeric coefficient does not advance or overwrite prior value",()->{
   var a=ModeInputOutputAudit.cw("Equation");ModeInputOutputAudit.row(a,1);ModeInputOutputAudit.row(a,0);
   cap(a,"1","÷","0","EXE");var g=a.hardwareSession().androidFlow().grid();
   demand(g.column()==0&&g.editing(),"invalid coefficient moved or lost draft");
   demand(a.hardwareSession().view().footer.contains("ERROR"),"error not shown");
   cap(a,"DEL","2","EXE");equalsText("0.5",g.text(0,0));demand(g.column()==1,"corrected value not advanced");
  });
  test("ES mixed fraction coefficient registers numeric value on each equals",()->{
   var a=ModeInputOutputAudit.es(4);cap(a,"1");cap(a,"SHIFT","a b/c","1","RIGHT","1","DOWN","2","=");
   var g=a.hardwareSession().androidFlow().grid();equalsText("1.5",g.text(0,0));demand(g.column()==1,"advance");
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(CoefficientCommitAudit::run);System.out.println("COEFF COMMIT "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
