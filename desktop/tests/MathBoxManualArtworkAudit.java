package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
public class MathBoxManualArtworkAudit {
 static SwingLauncher configure(boolean dice,int units){
  var a=cw("Math Box");row(a,dice?0:1);row(a,0);row(a,units-1);row(a,1);
  cap(a,"1","0","0","EXE");demand(hw(a).view().title.equals("Attempts"),"Confirm before commit "+hw(a).view().title);
  row(a,0);demand(hw(a).view().lines[1].contains("100"),"attempt input not replaced "+hw(a).view().lines[1]);
  row(a,2);row(a,1);row(a,3);return a;
 }
 static void run(Path shots)throws Exception{
  test("CW original Math Box 100 attempts replace default; list shows all two-dice columns",()->{
   var a=configure(true,2);row(a,0);var t=hw(a).view().grid;
   demand(t.headings.length==5&&t.headings[4].equals("Diff"),"missing Diff column "+java.util.Arrays.toString(t.headings));
   demand(t.values.length==4&&t.values[0][0].equals("1"),"list rows");
   paintNamed(a,shots,"CW-mathbox-dice-list");
   cap(a,"DOWN","DOWN","DOWN");demand(hw(a).view().grid.firstRow==0,"viewport moved early");
   cap(a,"DOWN");demand(hw(a).view().grid.firstRow==1,"scroll follows row");
   cap(a,"BACK");demand(hw(a).view().title.equals("CW • RESULT TYPE"),"Back result type");
   row(a,1);row(a,1);t=hw(a).view().grid;
   demand(t.selectedColumn==2&&t.selectedRow==0,"relative frequency initial selection");
   paintNamed(a,shots,"CW-mathbox-relative-frequency");
   cap(a,"VARIABLE");row(a,0);row(a,0);
   double expected=Double.parseDouble(t.values[0][1])/100;
   demand(Math.abs(a.model().variable("a").re-expected)<1e-12,"relative frequency Store");
   cap(a,"BACK","BACK");demand(hw(a).view().title.equals("Dice Roll"),"Back discards result and returns settings");
   cap(a,"BACK");demand(hw(a).view().title.equals("CW • MATH BOX"),"Back returns Math Box root");
  });
  test("CW three coins list has full A/B/C/head-count columns and relative frequency side",()->{
   var a=configure(false,3);row(a,0);var t=hw(a).view().grid;
   demand(t.headings.length==5&&t.headings[4].equals("Heads"),"coin heads column missing");
   paintNamed(a,shots,"CW-mathbox-coin-list");
   cap(a,"BACK");row(a,1);t=hw(a).view().grid;
   demand(t.selectedColumn==2,"coin frequency initial Rel Fr");paintNamed(a,shots,"CW-mathbox-coin-relative");
   int[] cell=LcdTouchMap.cell(38+61*2+20,130+20*2+8,t,true);demand(cell!=null&&cell[0]==2&&cell[1]==2,"frequency cell hit");
   demand(LcdTouchMap.cell(300,142,t,true)==null,"Attempts detail is not selectable");
  });
  test("CW relative frequency Store uses unrounded ratio, not cell text",()->{
   var a=cw("Math Box");row(a,0);row(a,1);cap(a,"3","EXE");row(a,0);row(a,2);row(a,1);row(a,3);row(a,1);
   var t=hw(a).view().grid;demand(t.selectedColumn==2,"frequency selection");
   int count=Integer.parseInt(t.values[0][1]);double expected=count/3.0;
   cap(a,"VARIABLE");row(a,0);row(a,0);demand(Math.abs(a.model().variable("A").re-expected)<1e-14,"rounded frequency stored");
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
 SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception ex){throw new RuntimeException(ex);}});System.out.println("MATH BOX "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
