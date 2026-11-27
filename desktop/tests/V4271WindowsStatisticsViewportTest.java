package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import java.nio.file.*;

/** Native-host-compatible visual/state regression without Android SDK or API stubs. */
public final class V4271WindowsStatisticsViewportTest {
  private static int checks;
  private static void check(boolean cond,String note){checks++;if(!cond)throw new AssertionError(note);}
  private static void snap(PhysicalFacePanel face,String file)throws Exception{
    BufferedImage image=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);
    face.paint(image.getGraphics());
    Path path=Path.of("desktop/build/"+file);
    Files.createDirectories(path.getParent());ImageIO.write(image,"png",path.toFile());
    check(Files.size(path)>3000,"Screen capture "+file);
  }
  private static void tap(PhysicalFacePanel face,int x,int y){
    face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,x,y,1,false));
  }
  public static void main(String[] argv)throws Exception{
    DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);m.selectMode("Statistics");
    HardwareModeSession s=new HardwareModeSession(m,new DesktopModeService(m));s.press("EXE");
    s.statisticsTable().set(0,0,1);s.statisticsTable().set(1,0,2);
    s.statisticsTable().set(2,0,3);s.statisticsTable().set(3,0,4);
    check(s.view().grid.values.length==7,"Seven Android-derived Statistics visible rows");
    s.statisticsTable().select(9,0);
    check(s.view().grid.firstRow==8,"Statistics selected row is kept near the second visible row");
    check(LcdTouchMap.cell(110,177,s.view().grid)[0]==10,"Visible touch hit uses correct row offset");
    List<String> taps=new ArrayList<>();PhysicalFacePanel panel=new PhysicalFacePanel(m,taps::add);
    panel.setSize(420,875);panel.setHardwareView(s.view());snap(panel,"v4271_statistics_grid.png");
    s.press("EXE");s.press("MENU_PICK:0");check(s.screen()==HardwareModeSession.Screen.STAT_RESULTS,"Result view open");
    for(int i=0;i<3;i++)s.press("DOWN");
    check(s.view().selected==3,"Statistics results are scrolled, not row-selected");
    panel.setHardwareView(s.view());snap(panel,"v4271_statistics_results.png");
    tap(panel,95,149);check(taps.equals(List.of("LCD_STAT_RESULT:4")),"Result tap maps to correct scrolled absolute row");
    taps.clear();tap(panel,94,246);check(taps.equals(List.of("STAT_RESULTS_NEXT")),"Tap outside value rows pages results forward");
    check(s.touchStatsResult(4),"Full-value result detail opens");
    panel.setHardwareView(s.view());snap(panel,"v4271_statistics_detail.png");
    s.press("BACK");check(s.view().selected==3,"Full-value BACK preserves scroll offset");
    System.out.println("PASS: "+checks+" Windows-host Statistics viewport, touch, result and rendering checks");
  }
}
