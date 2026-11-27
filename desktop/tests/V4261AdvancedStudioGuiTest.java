package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import java.awt.*;
import java.util.*;
import javax.swing.*;

public final class V4261AdvancedStudioGuiTest {
  private static int count;
  private static void yes(boolean condition,String message){count++;if(!condition)throw new AssertionError(message);}
  private static JButton tile(Container container,String name){
    for(Component c:container.getComponents()){
      if(c instanceof JButton && name.equals(((JButton)c).getClientProperty("arcmath.advancedTile")))return (JButton)c;
      if(c instanceof Container){JButton b=tile((Container)c,name);if(b!=null)return b;}
    }
    return null;
  }
  public static void main(String[] args)throws Exception{
    SwingUtilities.invokeAndWait(()->{
      SwingLauncher launcher=new SwingLauncher(new DesktopModel());
      try{
        launcher.frame().setVisible(true);
        launcher.selectProfile(CalculatorProfile.ENHANCED);
        yes(launcher.isAdvancedStudioHomeVisible(),"Advanced home visible");
        JButton gallery=tile((Container)launcher.frame().getGlassPane(),"GALLERY");
        yes(gallery!=null,"Gallery tile present");gallery.doClick();
        yes(launcher.isStudioWorkflowOpen()&&"GALLERY".equals(launcher.studioWorkflowStage()),"Gallery LCD screen opens");
        launcher.pressKey("EXE");yes("GALLERY_CONFIRM".equals(launcher.studioWorkflowStage()),"Android add/replace choice");
        launcher.pressKey("EXE");yes("RESULT".equals(launcher.studioWorkflowStage()),"Android gallery Add completed");
        yes(launcher.advancedGraphSession().curveCount()==1,"graph is shared across tiles");
        yes(launcher.isGraphWorkbenchVisible(),"graph visible in main Windows window");
        launcher.pressKey("HOME");yes(launcher.isAdvancedStudioHomeVisible(),"HOME returns Studio");
        JButton symbolic=tile((Container)launcher.frame().getGlassPane(),"SYMBOLIC");yes(symbolic!=null,"Symbolic tile present");symbolic.doClick();
        yes("SYMBOLIC_MENU".equals(launcher.studioWorkflowStage()),"Symbolic operations menu");
        launcher.pressKey("EXE");yes("SYMBOLIC_INPUT".equals(launcher.studioWorkflowStage()),"Symbolic physical input");
        launcher.pressKey("EXE");yes("RESULT".equals(launcher.studioWorkflowStage()),"Exact derivative result");
        yes(launcher.advancedGraphSession().curveCount()==2,"symbolic plot reuses live graph");
        launcher.pressKey("HOME");
        JButton files=tile((Container)launcher.frame().getGlassPane(),"FILES");yes(files!=null,"Files tile present");files.doClick();
        yes("FILES_MENU".equals(launcher.studioWorkflowStage()),"Files actions in LCD");
        launcher.pressKey("EXE");yes("FILES_SLOTS".equals(launcher.studioWorkflowStage()),"Android three save slots");
        launcher.selectProfile(CalculatorProfile.ES);
        yes(!launcher.isStudioWorkflowOpen(),"ES never exposes Advanced workflow");
        launcher.selectProfile(CalculatorProfile.CW);
        yes(!launcher.isStudioWorkflowOpen(),"CW never exposes Advanced workflow");
        System.out.println("PASS: "+count+" ArcMath v4.26.1 Advanced Studio GUI workflow assertions");
      }finally{launcher.frame().dispose();}
    });
    System.exit(0);
  }
}
