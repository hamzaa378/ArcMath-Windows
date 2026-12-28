package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.StudioHardwareUseTest.size;
import static com.novacalc.desktop.StudioHardwareUseTest.click;
import static com.novacalc.desktop.ModeInputOutputAudit.hw;
import static com.novacalc.desktop.ModeInputOutputAudit.row;
import static com.novacalc.desktop.ModeInputOutputAudit.sequence;
/** Active menus, fractional input, cell drafts and result pages survive
 * resizing the same Swing instance. Synthetic mouse/Java2D, not touch hardware. */
public class StatefulModeRotationAudit {
 static String snapshot(SwingLauncher a){
  var m=a.model();
  String base=m.mode()+"|"+m.input()+"|"+m.cursor()+"|"+m.fullResult()+"|"+m.exactAnswer();
  if(a.hardwareSession()==null)return base;
  var v=hw(a).view();base+="|"+v.title+"|"+v.selected+"|"+Arrays.toString(v.lines)+"|"+v.footer;
  if(v.grid!=null){var g=v.grid;base+="|"+g.context+"|"+Arrays.deepToString(g.values)+"|"+g.selectedRow+","+g.selectedColumn+"|"+g.selectedValue;}
  return base;
 }
 static void sameAfterRotate(SwingLauncher a,int w,int h,double dpi,Path shots,String name)throws Exception{
  String before=snapshot(a);size(a,h,w);
  for(var k:a.physicalFace().physicalKeys())demand(ResolutionAudit.keyFits(a.physicalFace(),k.action),"clipped "+k.action);
  if(shots!=null)RotationPointerAudit.shotIf(a,shots,name,h,w,dpi);
  else ResolutionAudit.render(a,new ResolutionAudit.C(name,h,w,dpi,false));
  equalsText(before,snapshot(a));
 }
 static void near(SwingLauncher a,double value){demand(Math.abs(a.model().answer().re-value)<1e-9,"expected "+value+" got "+a.model().answer().re);}
 static void rotate(SwingLauncher a,int w,int h,double dpi,Path shots,String name)throws Exception{
  size(a,w,h);sameAfterRotate(a,w,h,dpi,shots,name);
 }
 static void workflow(CalculatorProfile profile,int index,int w,int h,double dpi,Path shots)throws Exception{
  var a=fresh(profile);size(a,w,h);ModeInputOutputAudit.mode(a,index);String name=a.model().mode();
  String shot=profile+"-"+name.replace(' ','-')+"-"+w;
  String exe=profile==CalculatorProfile.CW?"EXE":"=";
  switch(name){
   case "Calculate":case "COMP":
    cap(a,"a b/c","2","DOWN");rotate(a,w,h,dpi,shots,shot);cap(a,"3",exe);near(a,2.0/3);break;
   case "Complex":case "CMPLX":
    cap(a,"1","+","2");rotate(a,w,h,dpi,shots,shot);
    if(profile==CalculatorProfile.CW)cap(a,"SHIFT","9",exe);else cap(a,"ENG",exe);
    near(a,1);demand(a.model().answer().im==2,"complex imaginary component");break;
   case "Statistics":case "STAT":
    cap(a,profile==CalculatorProfile.CW?"EXE":"1","1");rotate(a,w,h,dpi,shots,shot);cap(a,exe,"3",exe);
    demand(hw(a).statisticsTable().value(0,0)==1&&hw(a).statisticsTable().value(1,0)==3,"statistic grid values");break;
   case "Distribution":
    row(a,2);cap(a,"1");rotate(a,w,h,dpi,shots,shot);cap(a,"EXE","EXE","EXE","EXE");
    demand(hw(a).view().lines[0].contains("0.241970724"),"distribution output "+Arrays.toString(hw(a).view().lines));break;
   case "Spreadsheet":
    cap(a,"7","×");rotate(a,w,h,dpi,shots,shot);cap(a,"5","EXE");TableSheetEnterAudit.at(a,1,0);
    size(a,w,h);cap(a,"8","EXE");TableSheetEnterAudit.at(a,2,0);
    demand(hw(a).androidFlow().sheet().displayed("A1")==35&&hw(a).androidFlow().sheet().displayed("A2")==8,"sheet commits");break;
   case "Table":
    a.model().defineFunction(true,"x^2");hw(a).synchronizeDefinedFunctions(true);cap(a,"2","+");
    rotate(a,w,h,dpi,shots,shot);cap(a,"1","EXE");TableSheetEnterAudit.at(a,1,0);
    demand(hw(a).androidFlow().numberTable().value(0,1).equals("9"),"table computed row");
    size(a,w,h);cap(a,"4","EXE");TableSheetEnterAudit.at(a,2,0);break;
   case "TABLE":
    cap(a,"ALPHA",")","x²");rotate(a,w,h,dpi,shots,shot);cap(a,"=");
    sequence(a,"=","-1","1","1");demand(hw(a).view().grid!=null&&hw(a).view().grid.values[0][1].equals("1"),"ES table output");break;
   case "Equation":
    row(a,1);row(a,0);sequence(a,exe,"1","0");cap(a,"SHIFT","−");rotate(a,w,h,dpi,shots,shot);
    cap(a,"2",exe,exe);demand(hw(a).view().lines[0].contains("√2"),"CW quadratic root");break;
   case "EQN":
    cap(a,"3");sequence(a,exe,"1","0");cap(a,"(-)");rotate(a,w,h,dpi,shots,shot);
    cap(a,"2",exe,exe);demand(hw(a).view().lines[0].contains("√2"),"ES quadratic root");break;
   case "Inequality":
    row(a,0);row(a,2);sequence(a,exe,"1","2");cap(a,"SHIFT","−");rotate(a,w,h,dpi,shots,shot);
    cap(a,"3",exe,exe);demand(hw(a).view().lines[1].contains("-3"),"inequality root");break;
   case "Base-N":case "BASE-N":
    cap(a,"1","2","+");rotate(a,w,h,dpi,shots,shot);cap(a,"3",exe);near(a,15);
    cap(a,profile==CalculatorProfile.CW?"FORMAT":"xʸ");demand(hw(a).view().lines[1].equals("0000000F"),"hex conversion");break;
   case "Matrix":
    cap(a,"VARIABLE");row(a,0);row(a,2);cap(a,"2");rotate(a,w,h,dpi,shots,shot);
    cap(a,exe);demand(a.model().matrixDecimal("MatA")[0][0].doubleValue()==2,"CW matrix cell");break;
   case "MATRIX":
    cap(a,"1","5","2");rotate(a,w,h,dpi,shots,shot);cap(a,exe);
    demand(a.model().matrixDecimal("MatA")[0][0].doubleValue()==2,"ES matrix cell");break;
   case "Vector":
    cap(a,"TOOLS");row(a,0);row(a,1);cap(a,"3");rotate(a,w,h,dpi,shots,shot);cap(a,exe);
    demand(a.model().vectorDecimal("VctA")[0].doubleValue()==3,"CW vector cell");break;
   case "VECTOR":
    cap(a,"1","2","3");rotate(a,w,h,dpi,shots,shot);cap(a,exe);
    demand(a.model().vectorDecimal("VctA")[0].doubleValue()==3,"ES vector cell");break;
   case "Ratio":
    row(a,1);sequence(a,exe,"2","3");cap(a,"4");rotate(a,w,h,dpi,shots,shot);cap(a,exe,exe);
    equalsText("X = 6",hw(a).view().lines[0]);break;
   case "Math Box":
    row(a,0);row(a,1);cap(a,"3");rotate(a,w,h,dpi,shots,shot);cap(a,"EXE");
    row(a,0);row(a,2);row(a,1);row(a,3);row(a,0);
    demand(hw(a).view().grid!=null&&hw(a).view().grid.values.length==3,"dice list 3 trials");break;
   default:throw new AssertionError("uncovered mode "+name);
  }
  // Rotate again on the completed result or committed editor.
  sameAfterRotate(a,h,w,dpi,null,shot+"-result");
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
  SwingUtilities.invokeAndWait(()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var modes=p==CalculatorProfile.CW?DesktopModel.CW_APPS:DesktopModel.ES_MODES;
    for(int i=0;i<modes.length;i++){final int index=i;
     for(int j=0;j<2;j++){final int w=j==0?895:1264,h=j==0?442:644;final double dpi=j==0?1.5:2;
      test(p+" "+modes[i]+" active draft + result rotation "+w+"x"+h,()->workflow(p,index,w,h,dpi,w==895?shots:null));
     }
    }
   }
  });
  System.out.println("STATEFUL ROTATION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
