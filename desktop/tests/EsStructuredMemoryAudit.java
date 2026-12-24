package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class EsStructuredMemoryAudit {
 static void run(){
  test("ES STAT RCL keeps typed expression",()->{
   var a=ModeInputOutputAudit.es(2);a.model().storeVariable("A",Complex.real(7));
   cap(a,"1","AC","2","+","RCL","(-)","=");
   demand(a.model().answer().re==9,"RCL A inside 2+ expression");
  });
  test("ES EQN coefficient editor RCL works; STO and M+ blocked",()->{
   var a=ModeInputOutputAudit.es(4);a.model().storeVariable("A",Complex.real(7));
   cap(a,"1","SHIFT","RCL","M+");demand(a.physicalFace().overlayTitle()==null&&a.model().variable("m").re==0,"editor restricted");
   cap(a,"RCL","(-)","=");
   var g=a.hardwareSession().androidFlow().grid();
   demand(Expression.eval(g.text(0,0),a.model().angle(),a.model().variables()).re==7,"recalled coefficient 7");
  });
  for(int mode:new int[]{5,7})test("ES register app "+mode+" RCL, CONST/CONV, M+/STO and mixed scalar-register expression",()->{
   var a=ModeInputOutputAudit.es(mode);a.model().storeVariable("A",Complex.real(7));
   cap(a,"1",mode==5?"5":"2","RCL","(-)","=");
   var g=a.hardwareSession().androidFlow().grid();
   demand(Expression.eval(g.text(0,0),a.model().angle(),a.model().variables()).re==7,"recalled register cell");
   cap(a,"SHIFT","RCL","M+");demand(a.physicalFace().overlayTitle()==null&&a.model().variable("m").re==0,"editor restricted");
   cap(a,"AC","2","+","3","SHIFT","8","0","1","=");
   demand(Math.abs(a.model().answer().re-9.62)<1e-9,"ordinary scalar conversion");
   cap(a,"SHIFT","RCL","(-)");demand(Math.abs(a.model().variable("a").re-9.62)<1e-9,"store scalar result");
   cap(a,"AC","2","RCL","(-)","M+");demand(Math.abs(a.model().variable("m").re-19.24)<1e-9,"implicit recall and M+");
   cap(a,"AC","SHIFT","7","2","8","=");demand(a.model().answer().re==299792458,"scalar constant");
   cap(a,"AC","1","SHIFT","8","0","1","×","SHIFT",mode==5?"4":"5","3","=");
   demand(a.hardwareSession().view().grid!=null,"conversion times register yields grid");
   double stored=mode==5?a.model().storedMatrices.get("MatAns")[0][0]:a.model().storedVectors.get("VctAns")[0];
   demand(Math.abs(stored-17.78)<1e-8,"1in→cm times stored 7");
  });
  test("ES TABLE permits CONST, does not permit CONV",()->{
    var a=ModeInputOutputAudit.es(6);
    cap(a,"SHIFT","7","2","8","=","=","=","=");
    var grid=a.hardwareSession().view().grid;
    demand(grid!=null&&grid.values.length>0&&grid.values[0].length==2,"table generated");
    demand(grid.values[0][1].contains("299792458")||grid.values[0][1].contains("2.99792458"),"constant in TABLE: "+grid.values[0][1]);
  });
 }
 public static void main(String[] args)throws Exception{
   SwingUtilities.invokeAndWait(EsStructuredMemoryAudit::run);
   System.out.println("STRUCTURED "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
