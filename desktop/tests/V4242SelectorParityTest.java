package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

/** Android v4.21.1 source-derived selector layouts, mouse hitboxes and key behavior. */
public final class V4242SelectorParityTest {
    private static int count;
    private static void ok(boolean condition,String message){count++;if(!condition)throw new AssertionError(message);}
    private static void buttons(Container parent,List<JButton> result){
        for(Component c:parent.getComponents()){
            if(c instanceof JButton b && b.getClientProperty("novacalc.profile")!=null)result.add(b);
            if(c instanceof Container child)buttons(child,result);
        }
    }
    private static void layoutTree(Container root){
        root.doLayout();
        for(Component child:root.getComponents())if(child instanceof Container nested)layoutTree(nested);
    }
    private static void shot(SwingLauncher gui,String name)throws Exception{
        gui.physicalFace().setSize(420,875);
        BufferedImage im=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=im.createGraphics();gui.physicalFace().paint(g);g.dispose();
        File out=new File("desktop/build/"+name);out.getParentFile().mkdirs();
        ImageIO.write(im,"png",out);
    }
    public static void main(String[] args)throws Exception{
        final Throwable[] problem={null};
        SwingUtilities.invokeAndWait(()->{
            SwingLauncher gui=new SwingLauncher(new DesktopModel());
            try{
                gui.frame().setVisible(true);
                gui.frame().getJMenuBar().getMenu(0).getItem(0).doClick();
                ok(gui.isProfileSelectorVisible(),"Profile screen stays in same window");
                gui.frame().getGlassPane().setSize(gui.frame().getRootPane().getSize());
                layoutTree((Container)gui.frame().getGlassPane());
                Container glass=(Container)gui.frame().getGlassPane();
                BufferedImage chooser=new BufferedImage(Math.max(1,glass.getWidth()),Math.max(1,glass.getHeight()),BufferedImage.TYPE_INT_RGB);
                Graphics2D chooserGraphics=chooser.createGraphics();glass.paint(chooserGraphics);chooserGraphics.dispose();
                File chooserFile=new File("desktop/build/v4242_profile_selector.png");
                chooserFile.getParentFile().mkdirs();ImageIO.write(chooser,"png",chooserFile);
                List<JButton> cards=new ArrayList<>();
                buttons((Container)gui.frame().getGlassPane(),cards);
                ok(cards.size()==5,"Exactly five Android top-level modes");
                String[] names={"fx-991ES • CLASSIC","fx-991CW • CLASSWIZ","ARCMATH • ADVANCED",
                                "DJ-120D","MJ-12D"};
                String[] ids={"ES","CW","ENHANCED","DJ_120D","MJ_12D"};
                for(int i=0;i<5;i++){
                    ok(cards.get(i).getText().contains(names[i]),"Android selector title "+i);
                    ok(ids[i].equals(cards.get(i).getClientProperty("novacalc.profile")),"Profile index "+i);
                    if(i>0){
                        ok(cards.get(i).getX()==cards.get(i-1).getX(),"Cards in ONE column");
                        ok(cards.get(i).getY()>cards.get(i-1).getY(),"Cards stacked top to bottom");
                    }
                }
                cards.get(1).doClick();
                ok(!gui.isProfileSelectorVisible() && gui.selectedProfile()==CalculatorProfile.CW,
                    "CW card launches correct profile");
                gui.pressKey("HOME");
                ok(gui.physicalFace().isHomeGrid(),"CW HOME uses pictogram grid");
                ok(gui.model().modes().length==13,"13 CW apps remain available");
                shot(gui,"v4242_cw_home_page1.png");
                gui.physicalFace().setSize(420,875);
                gui.physicalFace().dispatchEvent(new java.awt.event.MouseEvent(gui.physicalFace(),
                    java.awt.event.MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,
                    39+116+55,117+25,1,false));
                ok("Statistics".equals(gui.model().mode()),"Android HOME icon touch chooses Statistics");
                gui.pressKey("HOME");
                gui.pressKey("UP");
                shot(gui,"v4242_cw_home_page3.png");
                gui.pressKey("EXE");
                ok("Math Box".equals(gui.model().mode()),"Android HOME UP wraps to Math Box");
                gui.selectProfile(CalculatorProfile.ENHANCED);
                ok(gui.isAdvancedStudioHomeVisible(),"Android v4.21.27 Advanced opens its Studio dashboard");
                gui.pressKey("HOME");
                ok(gui.isProfileSelectorVisible(),"Android Advanced HOME returns to calculator selection");
                gui.selectProfile(CalculatorProfile.ES);
                gui.pressKey("MODE");
                ok(gui.physicalFace().isEsModeGrid(),"ES uses 4x2 numbered mode menu");
                shot(gui,"v4242_es_mode_menu.png");
                gui.pressKey("EXE");
                ok("COMP".equals(gui.model().mode()),"ES EXE cannot choose a numbered mode");
                gui.pressKey("3");
                ok("STAT".equals(gui.model().mode()),"ES MODE 3 selects Statistics");
                ok(!gui.physicalFace().isEsModeGrid(),"ES MODE closes after choosing a mode");
                gui.selectProfile(CalculatorProfile.DJ_120D);
                ok(gui.isCommercialProfile() && gui.selectedProfile()==CalculatorProfile.DJ_120D,
                    "DJ-120D retains independent top-level mode");
                gui.selectProfile(CalculatorProfile.MJ_12D);
                ok(gui.isCommercialProfile() && gui.selectedProfile()==CalculatorProfile.MJ_12D,
                    "MJ-12D retains independent top-level mode");
                System.out.println("PASS: "+count+" Android-style profile/CW HOME/ES MODE assertions");
            }catch(Throwable t){problem[0]=t;}finally{gui.frame().dispose();}
        });
        if(problem[0]!=null)throw new AssertionError("v4.24.2 selector parity",problem[0]);
        System.exit(0);
    }
}
