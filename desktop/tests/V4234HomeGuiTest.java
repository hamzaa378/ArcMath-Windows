package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.io.File;

/** Actual Swing HOME grid and ES Statistics flow, for Linux Xvfb and Windows GUI hosts. */
public final class V4234HomeGuiTest {
    private static int count;
    private static void check(boolean ok,String label){count++;if(!ok)throw new AssertionError(label);}
    private static void keys(SwingLauncher gui,String... sequence){for(String s:sequence)gui.pressKey(s);}
    public static void main(String[] args)throws Exception {
        final Throwable[] problem={null};
        SwingUtilities.invokeAndWait(()->{
            SwingLauncher gui=new SwingLauncher(new DesktopModel());
            try{
                gui.frame().setVisible(true);
                gui.selectProfile(CalculatorProfile.CW);
                gui.pressKey("HOME");
                check(gui.physicalFace().isHomeGrid(),"CW HOME draws app icon grid");
                keys(gui,"DOWN","DOWN","RIGHT");
                check(gui.physicalFace().isHomeGrid(),"Cross-page HOME stays in physical LCD");
                BufferedImage screenshot=new BufferedImage(460,940,BufferedImage.TYPE_INT_ARGB);
                gui.physicalFace().setSize(460,940);Graphics2D g=screenshot.createGraphics();
                gui.physicalFace().paint(g);g.dispose();
                File path=new File("desktop/build/v4234_cw_home_grid.png");path.getParentFile().mkdirs();
                ImageIO.write(screenshot,"png",path);
                gui.pressKey("EXE");
                check("Complex".equals(gui.model().mode()),"HOME icon 8 launches Complex");
                check(!gui.physicalFace().isHomeGrid(),"HOME grid closes when app launched");
                gui.pressKey("HOME");
                gui.pressKey("UP");gui.pressKey("EXE");
                check("Math Box".equals(gui.model().mode()),"UP from first icon wraps to final row");
                gui.pressKey("HOME");gui.pressKey("SETTINGS");
                check(gui.physicalFace().isHomeInfo(),"CW HOME SETTINGS opens Android Get Started LCD");
                gui.pressKey("BACK");
                check(!gui.physicalFace().isHomeInfo(),"BACK dismisses Get Started info");
                gui.pressKey("HOME");gui.pressKey("BACK");
                check(!gui.physicalFace().isHomeGrid(),"BACK closes HOME grid");
                gui.selectProfile(CalculatorProfile.ES);
                gui.pressKey("MODE");gui.pressKey("EXE");
                check("COMP".equals(gui.model().mode()),"ES MODE cannot select with EXE");
                gui.pressKey("3");check("STAT".equals(gui.model().mode()),"ES MODE numeric 3 is Statistics");
                check(gui.hardwareSession().screen()==HardwareModeSession.Screen.TYPE,"ES Statistics opens type selector");
                keys(gui,"1","1","EXE","AC");
                check(gui.hardwareSession().screen()==HardwareModeSession.Screen.STAT_CALC,"ES AC enters Stats Calc");
                keys(gui,"SHIFT","1");
                check(gui.hardwareSession().view().lines.length==6,"ES Calc menu has six categories");
            }catch(Throwable e){problem[0]=e;}finally{gui.frame().dispose();}
        });
        if(problem[0]!=null)throw new AssertionError("v4.23.4 physical GUI regression",problem[0]);
        System.out.println("PASS: "+count+" CW HOME grid/ES Statistics GUI checks");
    }
}
