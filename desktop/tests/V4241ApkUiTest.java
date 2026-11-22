import com.novacalc.desktop.SwingLauncher;
import com.novacalc.desktop.DesktopModel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Visual/UI parity smoke test. Rendering and selection stay inside the application's main window. */
public final class V4241ApkUiTest {
  private static int checks;
  private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
  private static JButton findButton(Container c,String token){
    for(Component child:c.getComponents()){
      if(child instanceof JButton b && b.getText().contains(token))return b;
      if(child instanceof Container nested){JButton found=findButton(nested,token);if(found!=null)return found;}
    }
    return null;
  }
  public static void main(String[] args)throws Exception{
    SwingUtilities.invokeAndWait(()->{
      SwingLauncher launcher=new SwingLauncher(new DesktopModel());
      JFrame window=launcher.frame();
      try{
        window.setVisible(true);
        check(!launcher.isProfileSelectorVisible(),"selector should initially be closed");
        window.getJMenuBar().getMenu(0).getItem(0).doClick();
        check(launcher.isProfileSelectorVisible(),"selector should be visible in main window");
        check(window.getGlassPane().isVisible(),"glass pane should own selector");
        JButton cw=findButton((Container)window.getGlassPane(),"fx-991CW");
        check(cw!=null,"CW model card missing");
        cw.doClick();
        check(!launcher.isProfileSelectorVisible(),"selected profile should close overlay");
        check(launcher.model().profile()==DesktopModel.Profile.CW,"CW profile not selected");
        launcher.physicalFace().setSize(420,875);
        BufferedImage image=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();launcher.physicalFace().paint(g);g.dispose();
        check(image.getRGB(200,120)!=image.getRGB(200,600),"LCD and keycaps should render differently");
        launcher.setApkView(true);
        check(launcher.isApkView(),"APK view did not enable");
        check(window.getJMenuBar()==null,"desktop menu should be hidden in APK view");
        launcher.setApkView(false);
        check(window.getJMenuBar()!=null,"desktop menu should be restored");
        window.getJMenuBar().getMenu(0).getItem(0).doClick();
        JButton enhanced=findButton((Container)window.getGlassPane(),"ARCMATH • ADVANCED");
        check(enhanced!=null,"Enhanced selector card missing");
        enhanced.doClick();
        check(launcher.model().enhanced(),"Enhanced selection failed");
        check(launcher.isAdvancedStudioHomeVisible(),"Android v4.21.27 Advanced Studio dashboard missing");
        System.out.println("PASS: "+checks+" in-window APK-like profile/face tests");
      } finally {window.dispose();}
    });
    System.exit(0);
  }
}
