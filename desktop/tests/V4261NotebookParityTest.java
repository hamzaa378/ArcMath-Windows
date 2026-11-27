package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import java.nio.file.*;
import java.awt.*;
import javax.swing.*;

public final class V4261NotebookParityTest {
    private static int n;
    private static void yes(boolean b,String why){n++;if(!b)throw new AssertionError(why);}
    private static JButton tile(Container c,String title){
        for(Component part:c.getComponents()){
            if(part instanceof JButton button && title.equals(button.getClientProperty("arcmath.advancedTile")))return button;
            if(part instanceof Container nested){JButton found=tile(nested,title);if(found!=null)return found;}
        }
        return null;
    }
    public static void main(String[] args)throws Exception {
        Path folder=Files.createTempDirectory("arcmath-notebook-test-");
        try{
            DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
            AdvancedStudioGraphSession s=new AdvancedStudioGraphSession(m,folder.resolve("slots.properties"));
            AdvancedNotebookPanel panel=new AdvancedNotebookPanel(s,()->{});
            yes(panel.table().getRowCount()==64,"Android 64 worksheet rows");
            yes(panel.table().getColumnCount()==12,"Android 12 worksheet columns");
            yes(panel.edit("A1","2"),"A1 set");yes(panel.edit("B1","=A1*3"),"Android linked formula");
            yes(panel.read("B1").equals("6.0"),"live calculated result");
            yes(panel.edit("A1","4"),"source changed");
            yes(panel.read("B1").equals("12.0"),"dependent cell recalculates");
            panel.undo();yes(panel.read("B1").equals("6.0"),"Android undo restores dependent values");
            panel.redo();yes(panel.read("B1").equals("12.0"),"Android redo restores dependent values");
            yes(!panel.edit("A1","=B1"),"Android cyclical cells are rejected");
            yes(panel.raw("A1").equals("4"),"cycle error does not overwrite old cell");
            yes(panel.paste("D2","10\t20\n30\t40"),"Android rectangular TSV paste");
            yes(panel.raw("E3").equals("40"),"paste offsets correct");
            yes(!panel.paste("L64","1\t2"),"bounds checked before paste");
            yes(panel.raw("L64").isEmpty(),"bad paste leaves sheet intact");
            AdvancedStudioGraphSession recovered=new AdvancedStudioGraphSession(m,folder.resolve("slots.properties"));
            yes(recovered.notebook().raw("B1").equals("=A1*3"),"notebook persisted across sessions");
            yes(Math.abs(recovered.notebook().evaluate("B1")-12)<1e-12,"restored workbook reevaluates");
            s.gallery(0,true);panel.edit("A2","1");
            yes(panel.edit("B2","=graphf(1,A2)"),"Android live graph binding");
            yes(Math.abs(s.notebook().evaluate("B2")-(-2))<1e-12,"linked graph sampling uses Android AST");
            System.out.println("PASS: "+n+" ArcMath v4.26.1 linked notebook/edit/undo/persistence assertions");
        }finally{
            try(var paths=Files.list(folder)){paths.forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}});}
            Files.deleteIfExists(folder);
        }
        SwingUtilities.invokeAndWait(()->{
            SwingLauncher gui=new SwingLauncher(new DesktopModel());
            try{
                gui.frame().setVisible(true);gui.selectProfile(CalculatorProfile.ENHANCED);
                JButton notebook=tile((Container)gui.frame().getGlassPane(),"NOTEBOOK");
                yes(notebook!=null,"Advanced Notebook tile exists");notebook.doClick();
                yes(gui.isAdvancedNotebookVisible(),"Notebook table opens inside same window");
                yes(gui.advancedNotebook().table().getRowCount()==64,"GUI shows 64 Android rows");
                gui.advancedNotebook().edit("A1","5");
                gui.pressKey("HOME");yes(gui.isAdvancedStudioHomeVisible(),"Notebook HOME returns Studio");
                gui.selectProfile(CalculatorProfile.CW);yes(!gui.isAdvancedNotebookVisible(),"CW cannot open Advanced notebook");
                System.out.println("PASS: "+n+" ArcMath v4.26.1 linked Notebook combined GUI assertions");
            }finally{gui.frame().dispose();}
        });
        System.exit(0);
    }
}
