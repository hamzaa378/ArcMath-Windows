package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import java.nio.file.Files;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class CwErrorManualProbe {
 public static void main(String[] args)throws Exception{
  System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-error-audit").toString());
  SwingUtilities.invokeAndWait(()->{
   var a=SwingLauncher.offscreen(new DesktopModel());size(a,1000,720);select(a,CalculatorProfile.CW);
   for(String key:new String[]{"LEFT","RIGHT","BACK"}){
    cap(a,"AC","1","4","÷","0","×","2","EXE");
    String err=a.model().fullResult();
    cap(a,key);
    String input=a.model().input();int cursor=a.model().cursor();
    cap(a,"1","EXE");
    System.out.println(key+" error="+err+" input="+input+" cursor="+cursor+" value="+a.model().fullResult()+" raw="+a.model().answer().re);
    ok("Math ERROR".equals(err)&&"14/0*2".equals(input)&&cursor==3&&Math.abs(a.model().answer().re-2.8)<1e-12,
       "manual error recovery "+key);
   }
  });System.exit(0);
 }
}
