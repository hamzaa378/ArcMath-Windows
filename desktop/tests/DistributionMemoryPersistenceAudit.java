package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.BigDecimal;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class DistributionMemoryPersistenceAudit {
 static void run(){
  test("CW last distribution parameters are retained across process restart and profile switch",()->{
   var a=cw("Distribution");row(a,0);row(a,1);
   sequence(a,"EXE","4","5","0.9999999999999999999999");cap(a,"EXE");
   var m=a.model();
   equalsText("0.9999999999999999999999",m.distributionParameterMemory.get("p"));
   m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
   m.distributionParameterMemory.put("p","0.25");
   m.switchCalculatorProfile(CalculatorProfile.ES);
   Path dir=Files.createTempDirectory("arcmath-dist-memory");
   try{
    var store=new DesktopStateStore(dir.resolve("state.properties"));store.save(m);
    var restored=new DesktopModel();demand(store.load(restored),"saved state load");
    restored.switchCalculatorProfile(CalculatorProfile.CW);
    equalsText("0.9999999999999999999999",restored.distributionParameterMemory.get("p"));
    equalsText("5",restored.distributionParameterMemory.get("N"));
    restored.selectMode("Distribution");var f=new HardwareModeSession(restored,new DesktopModeService(restored));
    f.press("MENU_PICK:1");f.press("MENU_PICK:1");f.press("EXE");f.press("EXE");f.press("EXE");f.press("EXE");
    demand(Math.abs(restored.answer().re-5e-22)<1e-30,"restored exact p lost in another distribution type");
    // Original Settings & Data reset clears distribution parameter memory.
    restored.reset(0);demand(restored.distributionParameterMemory.isEmpty(),"Settings & Data reset retains distribution parameter");
   }finally{Files.deleteIfExists(dir.resolve("state.properties"));Files.deleteIfExists(dir);}
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(DistributionMemoryPersistenceAudit::run);System.out.println("DIST MEMORY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
