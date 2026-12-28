package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalStatisticsMemoryAudit {
 static void eq(Complex v,String want,String message){demand(v!=null&&v.decimalValue()!=null&&v.decimalValue().compareTo(new BigDecimal(want))==0,message+" expected "+want+" got "+(v==null?"null":v.decimalValue()));}
 static void core(){
  test("Exact mean, sum, quartile tokens and independent frequency ranks",()->{
   for(boolean cw:new boolean[]{true,false}){
    var t=new StatisticsTable(cw,false,true,true);BigDecimal o=new BigDecimal(cw?"1e20":"1e13");
    for(int i=0;i<3;i++){t.setDecimal(i,0,o.add(BigDecimal.valueOf(i)));t.set(i,1,i==1?2:1);}
    var v=StatisticsExpressions.variables(t,"LINEAR");
    eq(v.get("meanx"),o.add(BigDecimal.ONE).toString(),"mean");
    eq(v.get("sumx"),o.multiply(BigDecimal.valueOf(4)).add(BigDecimal.valueOf(4)).toString(),"sum");
    eq(v.get("sigma2x"),".5","variance");
    if(cw){eq(v.get("q1"),o.add(new BigDecimal(".5")).toString(),"Q1");
       eq(v.get("q3"),o.add(new BigDecimal("1.5")).toString(),"Q3");}
   }
  });
  test("Exact linear coefficient survives hidden digits",()->{
   var t=new StatisticsTable(true,true,false,true);
   for(int i=0;i<4;i++){t.set(i,0,i);t.setDecimal(i,1,new BigDecimal("100000000000000000001").add(BigDecimal.valueOf(2*i)));}
   var v=StatisticsExpressions.variables(t,"LINEAR");
   eq(v.get("rega"),"100000000000000000001","intercept");
   eq(v.get("regb"),"2","slope");
  });
  test("Overflowing unrelated high moments do not erase valid stat tokens",()->{
   var t=new StatisticsTable(true,true,false,true);
   t.setDecimal(0,0,new BigDecimal("1e90"));t.setDecimal(1,0,new BigDecimal("2e90"));
   t.set(0,1,1);t.set(1,1,2);
   var v=StatisticsExpressions.variables(t,"LINEAR");
   eq(v.get("meanx"),"1.5e90","mean");
   try{PhysicalRangePolicy.checked(v.get("sumx4"),0);throw new AssertionError("overflow accepted");}catch(ExpressionFailureLocation.Math expected){}
  });
 }
 static void ui(){
  test("CW actual Statistics Calc mean token retains 23-digit answer memory",()->{
   var a=cw("Statistics");row(a,0);var t=a.hardwareSession().statisticsTable();
   for(int i=0;i<3;i++)t.setDecimal(i,0,new BigDecimal("100000000000000000000").add(BigDecimal.valueOf(i)));
   cap(a,"EXE");row(a,1);
   cap(a,"CATALOG");row(a,0);row(a,1);row(a,0);
   cap(a,"EXE");eq(a.model().answer(),"100000000000000000001","stored mean");
   cap(a,"VARIABLE","EXE","EXE");eq(a.model().variable("A"),"100000000000000000001","stored A");
  });
  test("CW reg coefficient recall retains exact decimal rather than displayed digits",()->{
   var a=cw("Statistics");row(a,1);var t=a.hardwareSession().statisticsTable();
   for(int i=0;i<4;i++){t.set(i,0,i);t.setDecimal(i,1,new BigDecimal("100000000000000000001").add(BigDecimal.valueOf(2*i)));}
   cap(a,"EXE");row(a,2);row(a,0);cap(a,"CATALOG");row(a,0);row(a,3);row(a,0);
   cap(a,"EXE");eq(a.model().answer(),"100000000000000000001","regA");
  });
 }
 public static void main(String[] args)throws Exception{
  core();SwingUtilities.invokeAndWait(PhysicalStatisticsMemoryAudit::ui);
  System.out.println("STAT MEMORY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
