package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class PhysicalFollowupAudit {
 static void run(){
  test("ES BASE-N mixed radix hexadecimal letter keys while display is DEC",()->{
   var a=ModeInputOutputAudit.es(3);cap(a,"SHIFT","3","DOWN","2","tan","tan","=");
   equalsText("255",a.hardwareSession().view().lines[1]);cap(a,"AC","2","=");equalsText("2",a.hardwareSession().view().lines[1]);
  });
  test("ES DRG menu postfix grad conversion",()->{
   var a=ModeInputOutputAudit.es(0);cap(a,"5","0","SHIFT","Ans","3","=");demand(Math.abs(a.model().answer().re-45)<1e-10,"50 grad = 45 degrees");
  });
  test("ES rad postfix in trig with natural and linear inputs",()->{
   for(int io:new int[]{0,2}){
    var a=ModeInputOutputAudit.es(0);a.model().selectInputOutput(io);
    a.model().setInput("cos("+Math.PI);cap(a,"SHIFT","Ans","2",")","=");
    demand(Math.abs(a.model().answer().re+1)<1e-9,"cos pi radians = -1");
   }
  });
  test("ES conversion command is atomic, signed, and follows operator priority",()->{
   var a=ModeInputOutputAudit.es(0);
   cap(a,"2","+","3","SHIFT","8","0","1","=");
   demand(Math.abs(a.model().answer().re-9.62)<1e-9,"2 + 3in>cm = 9.62");
   cap(a,"AC","(-)","3","1","SHIFT","8","3","8","=");
   demand(Math.abs(a.model().answer().re+23.8)<1e-9,"signed temperature");
   cap(a,"AC","5","SHIFT","8","0","1");
   equalsText("5in→cm",a.model().lcdInput());
   cap(a,"DEL");equalsText("5",a.model().input());
  });
  test("ES CONST symbolic operand, implicit multiplication and atomic delete",()->{
   var a=ModeInputOutputAudit.es(0);
   cap(a,"2","SHIFT","7","2","8");
   equalsText("2c₀",a.model().lcdInput());cap(a,"=");
   demand(a.model().answer().re==599584916,"2c0 = 599584916");
   cap(a,"AC","SHIFT","7","2","8","DEL");equalsText("",a.model().input());
  });
  test("ES STAT conversion in active calculation and observation draft",()->{
   var a=ModeInputOutputAudit.es(2);
   cap(a,"1","5","SHIFT","8","0","1","=");
   demand(Math.abs(a.hardwareSession().statisticsTable().value(0,0)-12.7)<1e-9,"5in in stat grid");
   cap(a,"AC","2","+","3","SHIFT","8","0","1","=");
   demand(a.hardwareSession().view().lines[1].contains("9.62"),"calculation 9.62");
   demand(a.model().input().isEmpty(),"scalar model not modified");
  });
  test("ES EQN grid supports CONV; TABLE and BASE-N reject CONV",()->{
   var a=ModeInputOutputAudit.es(4);
   cap(a,"1","5","SHIFT","8","0","1","=");
   String cell=a.hardwareSession().androidFlow().grid().text(0,0);
   demand(Math.abs(Expression.eval(cell,Expression.Angle.DEG).re-12.7)<1e-9,"converted coefficient");
   for(int m:new int[]{3,6}){a=ModeInputOutputAudit.es(m);cap(a,"SHIFT","8");
     demand(a.physicalFace().overlayTitle()==null,"mode "+m+" must not open CONV");}
  });
  test("ES constants match vintage 2014 values, not current SI",()->{
    demand(EsScientificToken.value(EsScientificToken.constant(6).charAt(0))==6.626070040e-34,"2014 Planck constant");
    demand(EsScientificToken.value(EsScientificToken.constant(39).charAt(0))==6.67408e-11,"2014 gravitational constant");
    demand(EsScientificToken.value(EsScientificToken.constant(26).charAt(0))==0.022710947,"273.15K 100kPa molar volume");
  });
  test("CW Spreadsheet catalog RIGHT, absolute reference, and BACK preserve inline draft",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");
   cap(a,"2","+","CATALOG","RIGHT");
   demand(a.hardwareSession().view().lines.length==7,"Spreadsheet special functions and absolute reference");
   cap(a,"BACK","BACK","3","EXE");
   demand(a.hardwareSession().androidFlow().sheet().displayed("A1")==5,"CATALOG cancel preserves 2+ draft");
   cap(a,"SHIFT","(","CATALOG","RIGHT");ModeInputOutputAudit.row(a,6);
   demand(a.hardwareSession().fullText().contains("$"),"absolute reference symbol in draft");
   cap(a,"AC");
  });
  test("CW spreadsheet formulas require explicit Recalculate after external variable and f/g changes",()->{
   var a=ModeInputOutputAudit.cw("Spreadsheet");
   a.model().defineFunction(true,"x^2");a.model().storeVariable("A",Complex.real(2));
   var sheet=a.hardwareSession().androidFlow().sheet();sheet.put("A1","=f(3)+A");
   demand(sheet.displayed("A1")==11,"f(3)+A = 11");
   a.model().defineFunction(true,"x+1");a.model().storeVariable("A",Complex.real(5));
   demand(sheet.displayed("A1")==11,"external change requires Recalculate in original CW");
   sheet.recalculate();
   demand(sheet.displayed("A1")==9,"explicit Recalculate uses live functions/variables");
  });
  test("CW Solver Equation CATALOG equals path works and menu cancel preserves draft",()->{
   var a=ModeInputOutputAudit.cw("Equation");ModeInputOutputAudit.row(a,2);
   cap(a,"x","+","2","CATALOG","RIGHT","EXE","5","EXE");
   demand(a.hardwareSession().view().title.equals("Solve Target"),"solver registered x+2=5");
   cap(a,"EXE","1","EXE","EXE");
   demand(a.hardwareSession().fullText().contains("3"),"solved to 3");
  });
  test("ES DRG not opened over non-expression type selection menus",()->{
   for(int mode:new int[]{2,4,5,7}){
     var a=ModeInputOutputAudit.es(mode);cap(a,"SHIFT","Ans");
     demand(a.physicalFace().overlayTitle()==null,"DRG on type menu "+mode);
   }
  });
  test("ES manual M+/M− evaluates typed operands; RCL shows immediate value",()->{
   var a=ModeInputOutputAudit.es(0);
   cap(a,"0","SHIFT","RCL","M+","1","0","×","5","M+");
   demand(a.model().answer().re==50&&a.model().variable("m").re==50,"50 saved immediately");
   cap(a,"1","0","+","5","SHIFT","M+");
   demand(a.model().answer().re==15&&a.model().variable("m").re==35,"15 subtracted");
   cap(a,"RCL","M+");demand(a.model().answer().re==35&&a.model().showingResult(),"recall = 35 without equals");
   cap(a,"AC","1","÷","0","M+");demand(a.model().variable("m").re==35,"failed calculation must not affect M");
  });
  test("ES STAT Calc memory works; editor correctly rejects STO/M+",()->{
   var a=ModeInputOutputAudit.es(2);
   cap(a,"1","4","=","SHIFT","RCL");
   demand(a.physicalFace().overlayTitle()==null,"STO disabled in editor");
   cap(a,"AC","7","SHIFT","RCL","(-)");
   demand(a.model().variable("a").re==7,"STAT Calc STO A");
   cap(a,"AC","2","+","3","M+","RCL","M+");
   demand(a.model().variable("m").re==5,"STAT Calc M = 5");
   demand(a.hardwareSession().view().lines[1].contains("5"),"STAT Calc recall M");
  });
  test("DRG postfix affects preceding atom, not entire expression",()->{
   demand(Math.abs(Expression.eval("2+50ᵍ",Expression.Angle.DEG).re-47)<1e-9,"2+45=47");
   demand(Math.abs(Expression.eval("(π/2)ʳ",Expression.Angle.DEG).re-90)<1e-9,"pi/2 radians");
  });
 }
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(PhysicalFollowupAudit::run);
  System.out.println("FOLLOWUP "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
