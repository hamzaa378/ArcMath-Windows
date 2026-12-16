package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import javax.swing.*;
import java.nio.file.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class AdditionalFindings {
 public static void main(String[] args)throws Exception{
  System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-extra-issues").toString());
  SwingUtilities.invokeAndWait(()->{try{
   var a=SwingLauncher.offscreen(new DesktopModel());
   size(a,764,379);select(a,CalculatorProfile.ENHANCED);button(a.graphWorkbench(),null,"HOME");layout(a.studioRoot());
   var tile=findTile(a.studioRoot().getGlassPane(),"DIAGNOSTIC");
   System.out.println("Advanced Diagnostic tile logical height at 764x379 = "+tile.getHeight());
   a.studioRoot().getGlassPane().setVisible(false);
   size(a,895,442);select(a,CalculatorProfile.DJ_120D);var q=a.commercialFace();
   for(int i=0;i<12;i++)button(q,"arcmath.business.key.9",null);
   layout(a.studioRoot());var fld=CommercialDesktopPanel.class.getDeclaredField("lcd");fld.setAccessible(true);
   var lcd=(JLabel)fld.get(q);System.out.println("Business 12-digit display area="+lcd.getWidth()+", text width="+lcd.getFontMetrics(lcd.getFont()).stringWidth(lcd.getText())+", value="+lcd.getText());
   select(a,CalculatorProfile.CW);a.model().setAutoPowerOffMinutes(60);a.model().reset(0);
   System.out.println("CW Auto Power Off after Settings & Data reset = "+a.model().autoPowerOffMinutes());
   System.out.println("CW QR version after Settings & Data reset = "+a.model().cwQrVersion());
  }catch(Exception e){throw new RuntimeException(e);}});
  System.exit(0);
 }
}
