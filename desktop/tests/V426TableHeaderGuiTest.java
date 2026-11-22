package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import java.awt.image.BufferedImage;
import java.awt.event.MouseEvent;
import java.util.*;
/** End-to-end Java2D hitbox test for source Android f(x)/g(x) touches. */
public final class V426TableHeaderGuiTest {
    static int n;
    static void ok(boolean yes,String message){n++;if(!yes)throw new AssertionError(message);}
    static void tap(PhysicalFacePanel p,int x,int y){
        p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,x,y,1,false));
    }
    public static void main(String[] args)throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(()->{
            DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.CW);
            model.selectMode("Table");
            HardwareModeSession session=new HardwareModeSession(model,new DesktopModeService(model));
            List<String> actions=new ArrayList<>();
            PhysicalFacePanel panel=new PhysicalFacePanel(model,actions::add);
            panel.setSize(420,875);panel.setHardwareView(session.view());
            BufferedImage im=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);
            panel.paint(im.getGraphics());
            tap(panel,117,137);ok(actions.size()==1&&"LCD".equals(actions.get(0)),"x heading retains ordinary LCD tap");
            actions.clear();tap(panel,220,137);
            ok(actions.size()==1&&"TABLE_HEADER:1".equals(actions.get(0)),"f(x) direct tap hitbox");
            actions.clear();tap(panel,326,137);
            ok(actions.size()==1&&"TABLE_HEADER:2".equals(actions.get(0)),"g(x) direct tap hitbox");
            model.selectMode("Spreadsheet");
            HardwareModeSession sheet=new HardwareModeSession(model,new DesktopModeService(model));
            panel.setHardwareView(sheet.view());panel.paint(im.getGraphics());
            actions.clear();tap(panel,220,137);
            ok(actions.size()==1&&"LCD".equals(actions.get(0)),"Spreadsheet header must retain normal touch");
        });
        System.out.println("PASS: "+n+" Android Table heading Java2D physical hitbox checks");
    }
}
