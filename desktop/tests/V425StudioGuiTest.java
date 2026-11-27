package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

/** Real Swing event and in-window Studio/Advanced editor smoke test. */
public final class V425StudioGuiTest {
    private static int count;
    private static void ok(boolean condition,String message){count++;if(!condition)throw new AssertionError(message);}
    private static void tiles(Container c,List<JButton> out){
        for(Component ch:c.getComponents()){
            if(ch instanceof JButton b && b.getClientProperty("arcmath.advancedTile")!=null)out.add(b);
            if(ch instanceof Container nested)tiles(nested,out);
        }
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            SwingLauncher gui=new SwingLauncher(new DesktopModel());
            try{
                gui.frame().setVisible(true);
                gui.selectProfile(CalculatorProfile.ENHANCED);
                ok(gui.isAdvancedStudioHomeVisible(),"Advanced mode opens Studio dashboard");
                List<JButton> btns=new ArrayList<>();tiles((Container)gui.frame().getGlassPane(),btns);
                ok(btns.size()==18,"Android v4.21.44 Advanced has 18 tiles including P0/P1 modules");
                ok(btns.get(8).getClientProperty("arcmath.advancedTile").equals("TOOLS"),"TOOLS tile at Android position");
                btns.get(8).doClick();
                ok(!gui.isAdvancedStudioHomeVisible(),"Tools closes Studio overlay");
                ok(gui.isAdvancedWorkbenchOpen(),"Android shared math workbench opened in LCD");
                gui.pressKey("EXE");ok(gui.advancedWorkbenchStage().equals("OPERATIONS"),"group navigation");
                gui.pressKey("EXE");ok(gui.advancedWorkbenchStage().equals("FIELDS"),"operation navigation");
                gui.pressKey("EXE");ok(gui.advancedWorkbenchStage().equals("RESULT"),"Android AST Advanced evaluation");
                gui.pressKey("HOME");ok(gui.isAdvancedStudioHomeVisible(),"HOME returns to Advanced Studio dashboard");
                gui.pressKey("BACK");ok(gui.isProfileSelectorVisible(),"Studio BACK returns profile chooser");
                gui.selectProfile(CalculatorProfile.CW);
                ok(!gui.isAdvancedStudioHomeVisible()&&!gui.isAdvancedWorkbenchOpen(),"CW profile excludes Advanced");
                gui.pressKey("HOME");ok(gui.physicalFace().isHomeGrid(),"CW has original 13-app HOME grid");
                gui.selectProfile(CalculatorProfile.ES);
                gui.pressKey("SHIFT");gui.pressKey("MODE");
                gui.pressKey("DOWN");gui.pressKey("DOWN");gui.pressKey("DOWN");gui.pressKey("DOWN");
                gui.pressKey("DOWN");gui.pressKey("DOWN");gui.pressKey("DOWN");gui.pressKey("DOWN");
                ok(gui.physicalFace()!=null,"ES setup navigation rendered");
                System.out.println("PASS: "+count+" ArcMath v4.25 real GUI Studio and hardware-isolation checks");
            }finally{gui.frame().dispose();}
        });
        System.exit(0);
    }
}
