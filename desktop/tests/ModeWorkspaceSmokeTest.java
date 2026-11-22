import com.novacalc.desktop.*;
import com.novacalc.app.math.CalculatorProfile;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Screens all stay inside the physical LCD; no automatic dock or dialog. */
public final class ModeWorkspaceSmokeTest {
    private static void ok(boolean check,String note){if(!check)throw new AssertionError(note);}
    private static HardwareModeSession select(SwingLauncher ui,int index){
        ui.pressKey(ui.model().cwLayout()?"HOME":"MODE");
        if(ui.model().cwLayout()){
            for(int i=0;i<index;i++)ui.pressKey("RIGHT");
            ui.pressKey("EXE");
        }else ui.pressKey(Integer.toString(index+1));
        ok(ui.model().mode().equals(ui.model().modes()[index]),"Hardware mode selection "+index);
        ok(ui.frame().getOwnedWindows().length==0,"Unexpected window for mode "+index);
        ok(!ui.isWorkspaceVisible(),"No side editor should appear automatically");
        return ui.hardwareSession();
    }
    public static void main(String[] args)throws Exception{
        AtomicReference<Throwable> failure=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{
            // Avoid loading a previously selected CW/Advanced profile from the user's disk.
            SwingLauncher ui=new SwingLauncher(new DesktopModel());ui.frame().setVisible(true);
            try{
                for(int index=0;index<ui.model().modes().length;index++){
                    HardwareModeSession s=select(ui,index);
                    ok((s==null)==(index<2),"ES LCD state for "+index);
                }
                HardwareModeSession es=select(ui,2);
                ok(es.screen()==HardwareModeSession.Screen.TYPE,"ES Statistics must show type menu");
                ui.pressKey("1");ui.pressKey("2");ui.pressKey("=");ui.pressKey("4");ui.pressKey("=");
                ui.pressKey("AC");ok(ui.hardwareSession().screen()==HardwareModeSession.Screen.STAT_CALC,"ES AC enters STAT Calc");
                ui.pressKey("SHIFT");ui.pressKey("1");ui.pressKey("4");ui.pressKey("2");
                ok(ui.hardwareSession().screen()==HardwareModeSession.Screen.STAT_CALC,"ES Mean token returns to STAT Calc");
                ui.pressKey("EXE");ok(ui.hardwareSession().view().lines.length==2,"ES mean result on LCD");
                BufferedImage preview=new BufferedImage(ui.frame().getWidth(),ui.frame().getHeight(),BufferedImage.TYPE_INT_ARGB);
                Graphics2D g=preview.createGraphics();ui.frame().paint(g);g.dispose();
                File f=new File("desktop/build/v4212_statistics_in_lcd.png");f.getParentFile().mkdirs();ImageIO.write(preview,"png",f);
                ui.selectProfile(CalculatorProfile.CW);
                for(int index=0;index<ui.model().modes().length;index++){
                    HardwareModeSession s=select(ui,index);
                    ok((s==null)==(index==0||index==7),"CW LCD mode "+index);
                }
                HardwareModeSession stat=select(ui,1);ui.pressKey("EXE");
                ok(stat.screen()==HardwareModeSession.Screen.STAT_GRID,"CW physical STAT data grid");
                ui.pressKey("3");ui.pressKey("EXE");ui.pressKey("5");ui.pressKey("EXE");ui.pressKey("EXE");ui.pressKey("EXE");
                ok(stat.screen()==HardwareModeSession.Screen.STAT_RESULTS,"CW result screen");
                ok(ui.model().input().isEmpty(),"Statistics physical input leaked into calculator AST");
                ok(ui.frame().getOwnedWindows().length==0,"No mode dialogs opened");
                System.out.println("PASS: all ES/CW mode routes remain in physical LCD; STAT table/results and GUI preview");
            }catch(Throwable error){failure.set(error);}finally{ui.frame().dispose();}
        });
        if(failure.get()!=null)throw new AssertionError("Hardware LCD GUI regression",failure.get());
        System.exit(0);
    }
}
