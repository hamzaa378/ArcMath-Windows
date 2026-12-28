package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.BigDecimal;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
/** Nonlinear fits reproduce the documented regression families and estimation signs.
 * Accurate constructed data are reference oracles, not physical firmware measurements. */
public class PhysicalNonlinearRegressionAudit {
 static void close(double actual,double expected,String label){
  demand(Double.isFinite(actual)&&Math.abs(actual-expected)<=2e-9*Math.max(1e-98,Math.abs(expected)),label+" expected "+expected+" got "+actual);
 }
 static StatisticsTable table(boolean cw,String[] x,String[] y){
  var t=new StatisticsTable(cw,true,true,true);
  for(int i=0;i<x.length;i++){
   t.setDecimal(i,0,new BigDecimal(x[i]));t.setDecimal(i,1,new BigDecimal(y[i]));t.set(i,2,i+1);
  }
  return t;
 }
 static void run(){
  String[] high={"100000000000000000000","100000000000000000001","100000000000000000002","100000000000000000003"};
  test("CW quadratic preserves distinct 23-digit x values and centered predictions",()->{
   var t=table(true,high,new String[]{"1","6","17","34"});
   close(t.regression("QUADRATIC")[2],3,"quadratic coefficient");
   close(t.estimateY("QUADRATIC",1e20),1,"prediction at offset");
  });
  test("CW logarithmic and inverse fits preserve close decimal x",()->{
   var t=table(true,high,new String[]{"1","2","3","4"});
   close(t.regression("LOG")[1],1e20,"log slope");
   close(t.estimateY("LOG",1e20),1,"log prediction");
   close(t.regression("INVERSE")[1],-1e40,"inverse slope");
   close(t.estimateY("INVERSE",1e20),1,"inverse prediction");
  });
  test("CW EXP, ABX and POWER preserve distinguished decimal data",()->{
   var t=table(true,high,new String[]{"1","2","4","8"});
   close(t.regression("EXP")[1],Math.log(2),"exp slope");
   close(t.estimateY("EXP",1e20),1,"exp prediction");
   close(t.regression("ABX")[1],2,"abx base");
   close(t.estimateY("ABX",1e20),1,"abx prediction");
   close(t.regression("POWER")[1],Math.log(2)*1e20,"power slope");
   close(t.estimateY("POWER",1e20),1,"power prediction");
  });
  test("CW/ES regression x-hat labels follow documented plus and minus roots, including repeated",()->{
   for(boolean cw:new boolean[]{true,false}){
    var t=table(cw,new String[]{"-2","-1","0","1","2"},new String[]{"4","1","0","1","4"});
    double[] root=t.estimateX("QUADRATIC",1);
    close(root[0],1,"x-hat 1");close(root[1],-1,"x-hat 2");
    root=t.estimateX("QUADRATIC",0);demand(root.length==2,"both estimates exist");close(root[0],0,"repeated plus");close(root[1],0,"repeated minus");
    var n=table(cw,new String[]{"-2","-1","0","1","2"},new String[]{"-4","-1","0","-1","-4"});
    root=n.estimateX("QUADRATIC",-1);close(root[0],-1,"negative c plus");close(root[1],1,"negative c minus");
   }
  });
  test("Large RHS still permits uniquely defined quadratic",()->{
   var t=table(true,new String[]{"1","2","3","4"},new String[]{"1e90","4e90","9e90","16e90"});
   close(t.regression("QUADRATIC")[2],1e90,"large curvature");close(t.estimateY("QUADRATIC",2),4e90,"prediction");
  });
  test("Exponential evaluation avoids false intermediate binary overflow",()->{
   var t=table(true,new String[]{"700","701","702","703"},new String[]{"1","2.718281828459045","7.38905609893065","20.085536923187668"});
   close(t.estimateY("EXP",710),Math.exp(10),"anchored prediction");
  });
 }
 static void input(SwingLauncher a,String text){for(char k:text.toCharArray())cap(a,Character.toString(k));}
 static void statFunction(SwingLauncher a,int item){cap(a,"CATALOG");row(a,0);row(a,3);row(a,item);cap(a,"EXE");}
 static void ui(){
  test("CW actual Statistics Calc catalog uses decimal argument and correct x-hat branch",()->{
   var a=cw("Statistics");row(a,1);var t=a.hardwareSession().statisticsTable();
   for(int i=0;i<4;i++){t.setDecimal(i,0,new BigDecimal("100000000000000000000").add(BigDecimal.valueOf(i)));t.set(i,1,1+2*i+3*i*i);}
   cap(a,"EXE");row(a,2);row(a,1);input(a,"100000000000000000001");statFunction(a,5);
   close(a.model().answer().re,6,"actual decimal y-hat");
   cap(a,"AC","6");statFunction(a,3);
   demand(a.model().answer().decimalValue().compareTo(new BigDecimal("100000000000000000001"))==0,"actual plus x-hat stores hidden digits");
  });
  test("CW normalized variate uses exact decimal distance from mean",()->{
   var a=cw("Statistics");row(a,0);var t=a.hardwareSession().statisticsTable();
   for(int i=0;i<3;i++)t.setDecimal(i,0,new BigDecimal("100000000000000000000").add(BigDecimal.valueOf(i)));
   cap(a,"EXE");row(a,1);input(a,"100000000000000000002");statFunction(a,3);
   close(a.model().answer().re,Math.sqrt(1.5),"normalized variate");
  });
 }
 public static void main(String[] args)throws Exception{run();SwingUtilities.invokeAndWait(PhysicalNonlinearRegressionAudit::ui);System.out.println("NONLINEAR STAT "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
