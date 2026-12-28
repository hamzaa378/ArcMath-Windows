package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** CW published Variable List illustration includes B=√(2). Exact symbolic
 * storage must not be replaced by a reconstructed approximation or lost on
 * profile switch. Numerical memory still retains hidden digits. */
public class PhysicalVariableExactMemoryAudit{
 static SwingLauncher storeRoot() {
  var a=fresh(CalculatorProfile.CW);cap(a,"√","2","EXE");equalsText("√2",a.model().fullResult());
  cap(a,"VARIABLE");row(a,1);row(a,0);return a;
 }
 static void run(Path shots){
  test("CW original variable list retains B=√2 from a stored natural result",()->{
   var a=storeRoot();cap(a,"VARIABLE");
   String label=CwVariableFunctionAudit.menus(a).view().entries[1];
   demand(label.contains("√2"),"lost exact symbolic memory: "+label);paintNamed(a,shots,"CW-variable-exact-root");
  });
  test("CW directly recalling a stored exact radical restores MathO result",()->{
   var a=storeRoot();cap(a,"AC","VARIABLE");row(a,1);row(a,0);cap(a,"EXE");equalsText("√2",a.model().fullResult());
   cap(a,"FORMAT");row(a,1);equalsText("1.414213562",a.model().fullResult());
  });
  test("CW variable Edit fraction retains 1/3, later numeric edit removes exact provenance",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"VARIABLE");row(a,0);row(a,1);cap(a,"1","÷","3","EXE","VARIABLE");
   String old=CwVariableFunctionAudit.menus(a).view().entries[0];demand(old.contains("1/3"),"fraction memory lost: "+old);
   cap(a,"5","EXE","VARIABLE");equalsText("A= 5",CwVariableFunctionAudit.menus(a).view().entries[0]);
  });
  test("CW exact variable survives profile switch and user-state round trip, reset clears it",()->{
   var a=storeRoot();a.model().switchCalculatorProfile(CalculatorProfile.ES);a.model().switchCalculatorProfile(CalculatorProfile.CW);
   Path root=Files.createTempDirectory("exact-var");try{
    var store=new DesktopStateStore(root.resolve("state.properties"));store.save(a.model());DesktopModel loaded=new DesktopModel();demand(store.load(loaded),"state reload");
    var menu=new DeviceMenuController(loaded,x->{});menu.variables();demand(menu.view().entries[1].contains("√2"),"symbolic state not restored");
    loaded.reset(1);menu.variables();equalsText("B= 0",menu.view().entries[1]);
   }finally{try(var list=Files.list(root)){for(Path p:list.toList())Files.delete(p);}Files.delete(root);}
  });
 }
 public static void main(String[] args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("EXACT VARIABLE MEMORY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
