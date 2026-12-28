package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
/** Original two-column variable grid, pointer transforms in landscape and
 * portrait, direct cell targets in scalar and data-mode menus. */
public class CwVariableGridGeometryAudit{
 static final String[] NAMES={"A","B","C","D","E","F","x","y","z"};
 static int targets;
 static void pick(SwingLauncher a,int i){click(a.physicalFace(),i%2==0?119:291,117+(i/2)*28);}
 static void run(Path shots){
  for(int[] size:new int[][]{{540,590},{590,540},{720,1080},{1080,720},{1280,800},{800,1280}}){
   test("CW variable grid nine targets at "+size[0]+"×"+size[1],()->{
    var a=fresh(CalculatorProfile.CW);size(a,size[0],size[1]);cap(a,"VARIABLE");
    for(int i=0;i<9;i++){
     pick(a,i);equalsText("VARIABLE • "+NAMES[i],CwVariableFunctionAudit.menus(a).view().title);targets++;cap(a,"BACK");
    }
    paintNamed(a,shots,"CW-variables-"+size[0]+"x"+size[1]);
   });
  }
  for(String mode:new String[]{"Statistics","Table","Spreadsheet","Base-N","Ratio","Distribution"}){
   test("CW "+mode+" scalar variable grid targets preserve the correct selected variable",()->{
    var a=cw(mode);
    switch(mode){
     case "Statistics":cap(a,"EXE","EXE");row(a,1);break;
     case "Table":a.model().defineFunction(true,"x");hw(a).synchronizeDefinedFunctions(true);cap(a,"1","EXE","UP");break;
     case "Spreadsheet":cap(a,"1","EXE","UP");break;
     case "Ratio":row(a,0);break;
     case "Distribution":row(a,2);cap(a,"EXE","EXE","EXE","EXE");break;
     default:break;
    }
    cap(a,"VARIABLE");demand(hw(a).view().title.equals("VARIABLE"),"not a variable grid: "+hw(a).view().title);
    for(int i=0;i<9;i++){
     pick(a,i);equalsText(NAMES[i]+"=",hw(a).view().title);targets++;cap(a,"BACK");
    }
    paintNamed(a,shots,"CW-"+mode+"-variables");
   });
  }
 }
 public static void main(String[] args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("VARIABLE GRID "+passed+"/"+(passed+failures.size())+" screens; "+targets+" actual click targets");System.exit(failures.isEmpty()?0:1);}
}
