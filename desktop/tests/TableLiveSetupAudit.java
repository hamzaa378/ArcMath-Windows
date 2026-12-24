package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class TableLiveSetupAudit {
 static void run(){
  test("ES TABLE switching Math to Line clears active function as guide states",()->{
    var a=ModeInputOutputAudit.es(6);cap(a,"2","=","=","=","=");
    demand(a.hardwareSession().view().grid!=null,"original numerical table");
    demand(a.model().variable("x").re==5,"last table x held in X");
    cap(a,"SHIFT","MODE","2");
    demand(!a.model().naturalInput(),"Linear input selected");
    demand(a.hardwareSession().view().grid==null&&a.hardwareSession().view().lines[0].equals("f(X)=▏"),"active function prompt after setup: "+a.hardwareSession().view().title+" "+java.util.Arrays.toString(a.hardwareSession().view().lines)+" grid="+a.hardwareSession().view().grid);
    demand(a.hardwareSession().fullText().toLowerCase(java.util.Locale.ROOT).contains("f(x)")&&!a.hardwareSession().fullText().contains("f(x) : 2"),"cleared f");
    demand(a.model().tableF.isBlank(),"model f cleared");
    cap(a,"3","=","=","=","=");demand(a.hardwareSession().view().grid.values[0][1].equals("3"),"fresh table");
  });
  test("CW TABLE actual settings change synchronizes live table, not only saved metadata",()->{
    var a=ModeInputOutputAudit.cw("Table");
    a.model().defineFunction(true,"x+1");a.hardwareSession().synchronizeDefinedFunctions(true);
    cap(a,"TOOLS","EXE","EXE","EXE","EXE","EXE");
    demand(a.hardwareSession().view().grid!=null,"table exists before setup");
    cap(a,"SETTINGS","EXE","EXE","DOWN","EXE","BACK","BACK");
    demand(a.model().inputOutputChoice()==1,"MathI DecimalO setting");
    var g=a.hardwareSession().view().grid;demand(g!=null&&g.values[0][0].isEmpty(),"live table cleared");
    demand(a.model().tableF.isBlank()&&a.model().tableG.isBlank(),"definitions cleared");
  });
 }
 public static void main(String[] args)throws Exception{
   SwingUtilities.invokeAndWait(TableLiveSetupAudit::run);
   System.out.println("TABLE LIVE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
