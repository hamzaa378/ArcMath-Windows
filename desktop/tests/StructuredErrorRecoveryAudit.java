package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.StudioHardwareUseTest.click;
import static com.novacalc.desktop.HF10RenderedGeometryTest.dark;
/** Original CW error dialog and transaction recovery in structured editors. */
public class StructuredErrorRecoveryAudit {
 static void error(SwingLauncher a,String label,Path shots)throws Exception{
  var v=hw(a).view();demand(a.hardwareSession().androidFlow().stage()==AndroidModeFlow.Stage.FORM_ERROR,"expected error dialog, got "+v.title+" "+v.footer);
  equalsText(label,v.lines[0]);var f=new PhysicalFacePanel(a.model(),k->{});f.setSize(420,875);f.setHardwareView(v);
  var b=HF10RenderedGeometryTest.render(f);demand(dark(b,40,219,332,26)>800,"missing selected Back bar");
  paintNamed(a,shots,"CW-"+label.replace(' ','-')+"-"+a.model().mode());
 }
 static void run(Path shots){
  test("CW Table invalid x shows Math ERROR and Back retains editable row",()->{
   var a=TableSheetEnterAudit.cwTable();cap(a,"2","EXE","UP","1","÷","0","EXE");error(a,"Math ERROR",shots);
   click(a.physicalFace(),100,232);TableSheetEnterAudit.at(a,0,0);
   equalsText("2",hw(a).androidFlow().numberTable().value(0,0));
   cap(a,"DEL","2","EXE");TableSheetEnterAudit.at(a,1,0);
   equalsText("0.5",hw(a).androidFlow().numberTable().value(0,0));
  });
  test("CW Spreadsheet circular formula has full Circular ERROR; Back preserves draft and old data",()->{
   var a=cw("Spreadsheet");var s=hw(a).androidFlow().sheet();s.put("A1","5");
   cap(a,"SHIFT","(","SHIFT","4","1","EXE");error(a,"Circular ERROR",shots);
   cap(a,"BACK");demand(hw(a).view().grid.selectedValue.contains("A1"),"draft lost after Back");
   demand(s.displayed("A1")==5,"old cell overwritten");
   cap(a,"DEL","1","RIGHT","+", "1","BACK");demand(s.displayed("A1")==5,"cancel changed cell");
  });
  test("CW Spreadsheet invalid fill range gives Range ERROR and retains sheet data",()->{
   var a=cw("Spreadsheet");var s=hw(a).androidFlow().sheet();s.put("A1","5");
   cap(a,"TOOLS");row(a,1);cap(a,"1","EXE","OK","AC","SHIFT","4","1","CATALOG");
   // Directly use the known cell range field via controller text, retaining original form actions.
   cap(a,"BACK");hw(a).androidFlow().insertCatalogText(":F1");
   cap(a,"EXE","EXE");error(a,"Range ERROR",shots);cap(a,"BACK");demand(s.displayed("A1")==5,"invalid fill modified cell");
  });
  test("CW Distribution error uses the actual Back artwork and can correct the same parameter",()->{
   var a=cw("Distribution");row(a,2);cap(a,"1","÷","0","EXE");error(a,"Math ERROR",shots);
   click(a.physicalFace(),100,232);cap(a,"DEL","2","EXE");demand(hw(a).view().selected==1,"correction didn't advance");
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));System.out.println("STRUCTURED ERRORS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
