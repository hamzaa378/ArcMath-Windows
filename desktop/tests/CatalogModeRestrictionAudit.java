package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class CatalogModeRestrictionAudit {
 static int index(String[] labels,String label){int i=Arrays.asList(labels).indexOf(label);demand(i>=0,"missing "+label+" from "+Arrays.toString(labels));return i;}
 static void run(){
  test("CW LineI hides logab template, but keeps linear logarithm",()->{
   DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);m.selectInputOutput(2);
   DeviceMenuController menu=new DeviceMenuController(m,k->{});menu.catalog(false);menu.choose(index(menu.view().entries,"Func Analysis"));
   demand(!Arrays.asList(menu.view().entries).contains("Logarithm(logab)"),"Natural-only template exposed");
   demand(Arrays.asList(menu.view().entries).contains("Logarithm(log)"),"linear log unavailable");
  });
  test("CW spreadsheet and coefficient CATALOG omit Pol/Rec but calculation screen retains them",()->{
   var a=cw("Spreadsheet");cap(a,"1","CATALOG");row(a,index(hw(a).view().lines,"Angle/Coord/Sexa"));
   demand(!Arrays.asList(hw(a).view().lines).contains("Rect to Polar")&&!Arrays.asList(hw(a).view().lines).contains("Polar to Rect"),"coordinate output command exposed in Spreadsheet");
   a=cw("Equation");row(a,0);row(a,0);cap(a,"CATALOG");row(a,index(hw(a).view().lines,"Angle/Coord/Sexa"));
   demand(!Arrays.asList(hw(a).view().lines).contains("Rect to Polar"),"coordinate output in scalar coefficient");
   DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
   DeviceMenuController menu=new DeviceMenuController(m,k->{});menu.catalog(false);menu.choose(index(menu.view().entries,"Angle/Coord/Sexa"));
   demand(Arrays.asList(menu.view().entries).contains("Rect to Polar"),"coordinate command missing Calculate");
  });
  test("CW Complex CATALOG uses actual angle command, absolute value belongs Numeric Calc",()->{
   DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);m.selectMode("Complex");
   DeviceMenuController menu=new DeviceMenuController(m,k->{});menu.catalog(false);menu.choose(index(menu.view().entries,"Complex"));
   demand(Arrays.asList(menu.view().entries).contains("∠")&&!Arrays.asList(menu.view().entries).contains("Absolute Value"),"wrong Complex entries");
  });
  test("Both physical linear modes ignore Natural-only log template key; actual log base works",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(p);a.model().selectInputOutput(2);cap(a,"log□");demand(a.model().input().isBlank(),"Natural-only log key inserted in LineI");
    if(p==CalculatorProfile.CW)cap(a,"SHIFT","x²");else cap(a,"log");
    cap(a,"2","SHIFT",")","1","6",")",p==CalculatorProfile.CW?"EXE":"=");
    demand(a.model().answer().re==4,"linear log2 16");
   }
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(CatalogModeRestrictionAudit::run);System.out.println("CATALOG MODE RESTRICTIONS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
