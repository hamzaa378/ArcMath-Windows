import com.novacalc.desktop.DesktopModel;
import com.novacalc.desktop.PhysicalFacePanel;
import com.novacalc.desktop.SwingLauncher;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Real Java2D face rendering and hitbox interaction on a Linux X virtual display. */
public final class SwingUiSmokeTest {
    private static void yes(boolean test,String message){if(!test)throw new AssertionError(message);}
    private static void render(PhysicalFacePanel panel,String name) throws Exception {
        BufferedImage img=new BufferedImage(460,940,BufferedImage.TYPE_INT_ARGB);
        panel.setSize(460,940);
        Graphics2D g=img.createGraphics();panel.paint(g);g.dispose();
        File path=new File("desktop/build/"+name+".png");path.getParentFile().mkdirs();
        ImageIO.write(img,"png",path);
        int pixel=img.getRGB(160,140);
        yes((pixel>>>24)!=0,"Rendered image transparent");
    }
    private static void click(PhysicalFacePanel face,String action){
        PhysicalFacePanel.PhysicalKey found=null;
        for(PhysicalFacePanel.PhysicalKey key:face.physicalKeys())if(action.equals(key.action)){found=key;break;}
        if(found==null)throw new AssertionError("Missing hardware key: "+action);
        double s=Math.min(face.getWidth()/420.0,face.getHeight()/875.0);
        double ox=(face.getWidth()-420*s)/2,oy=(face.getHeight()-875*s)/2;
        int x=(int)Math.round(ox+(found.x+found.w*.5)*s);
        int y=(int)Math.round(oy+(found.y+found.h*.5)*s);
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,x,y,1,false));
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_RELEASED,System.currentTimeMillis(),0,x,y,1,false));
    }
    private static void pad(PhysicalFacePanel face,String direction){
        double s=Math.min(face.getWidth()/420.0,face.getHeight()/875.0);
        double ox=(face.getWidth()-420*s)/2,oy=(face.getHeight()-875*s)/2;
        int logicalX=216,logicalY=320;
        if(direction.equals("DOWN"))logicalY=351;
        else if(direction.equals("UP"))logicalY=288;
        else if(direction.equals("LEFT"))logicalX=170;
        else if(direction.equals("RIGHT"))logicalX=260;
        int x=(int)Math.round(ox+logicalX*s),y=(int)Math.round(oy+logicalY*s);
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,x,y,1,false));
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_RELEASED,System.currentTimeMillis(),0,x,y,1,false));
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            // GUI regressions must not depend on a user's persisted profile.
            // The real app restores ES, CW, Advanced, or commercial state at startup.
            // Start from an isolated, explicit ES model before asserting ES geometry.
            DesktopModel freshModel=new DesktopModel();
            SwingLauncher ui=new SwingLauncher(freshModel);
            JFrame frame=ui.frame();frame.setVisible(true);
            PhysicalFacePanel face=ui.physicalFace();
            try{
                render(face,"v421_es_face");
                yes(ui.model().profile()==DesktopModel.Profile.ES,"Isolated test starts in ES");
                yes(face.physicalKeys().size()==46,"ES key count / geometry: expected 46, got "+face.physicalKeys().size());
                click(face,"7");click(face,"+");click(face,"2");click(face,"=");
                yes(ui.model().answer().re==9,"ES actual mouse key arithmetic");
                frame.getJMenuBar().getMenu(0).getItem(2).doClick();
                render(face,"v421_cw_face");
                yes(ui.model().profile()==DesktopModel.Profile.CW,"CW profile changed using visible menu");
                yes(face.physicalKeys().size()==41,"CW key count / geometry: expected 41, got "+face.physicalKeys().size());
                click(face,"HOME");
                yes("HOME  •  Apps".equals(face.overlayTitle()),"CW hardware HOME overlay");
                pad(face,"DOWN");pad(face,"DOWN");pad(face,"RIGHT"); // Android icon grid: 0 -> 3 -> 6 -> 7
                pad(face,"OK");
                yes(ui.model().mode().equals("Complex"),"CW HOME and cursor pad select eighth app");
                click(face,"3");click(face,"+");click(face,"4");click(face,"SHIFT");click(face,"9");click(face,"EXE");
                yes(ui.model().answer().re==3&&ui.model().answer().im==4,"CW hardware Complex and SHIFT+9=i");
                frame.getJMenuBar().getMenu(0).getItem(3).doClick();
                yes(ui.model().enhanced(),"Enhanced profile selection");
                ui.model().setInput("4+5");ui.model().evaluate();
                ui.model().home();yes(ui.model().history().size()==1,"Enhanced history survives HOME");
                frame.getJMenuBar().getMenu(0).getItem(1).doClick();
                yes(ui.model().history().isEmpty(),"Profile switch clears Enhanced history");
                System.out.println("PASS: Java2D ES/CW face render, mouse arithmetic, profile menu, Enhanced history");
            }catch(Exception ex){throw new IllegalStateException(ex);}finally{frame.dispose();}
        });
        System.exit(0);
    }
}
