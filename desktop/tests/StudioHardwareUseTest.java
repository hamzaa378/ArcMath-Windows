package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Uses the real Swing root, launcher routing, calculator faces and live mode views.
 * The events are dispatched to Swing components, not to an operating-system Robot. */
public final class StudioHardwareUseTest {
    static int checks;
    static void ok(boolean value,String label){checks++;if(!value)throw new AssertionError(label);}
    static void layout(Container root){
        root.doLayout();
        for(Component child:root.getComponents())if(child instanceof Container next)layout(next);
    }
    static void click(PhysicalFacePanel face,int x,int y){click(face,x,y,30);}
    static void click(PhysicalFacePanel face,int x,int y,int hold){
        Point at=face.faceTransform().componentPoint(x,y);
        long now=System.currentTimeMillis();
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_PRESSED,now,MouseEvent.BUTTON1_DOWN_MASK,at.x,at.y,1,false,MouseEvent.BUTTON1));
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_RELEASED,now+hold,0,at.x,at.y,1,false,MouseEvent.BUTTON1));
    }
    static void cap(SwingLauncher app,String... keys){
        var face=app.physicalFace();
        for(String key:keys){
            if("UP".equals(key)){click(face,216,283);continue;}
            if("DOWN".equals(key)){click(face,216,348);continue;}
            if("LEFT".equals(key)){click(face,177,317);continue;}
            if("RIGHT".equals(key)){click(face,254,317);continue;}
            if("OK".equals(key)){click(face,216,317);continue;}
            var cap=face.physicalKeys().stream().filter(k->k.action.equals(key)).findFirst().orElseThrow(()->new AssertionError("Missing "+key));
            click(face,cap.x+cap.w/2,cap.y+cap.h/2,"ON".equals(key)?300:30);
        }
    }
    static AbstractButton find(Component component,String name,String text){
        if(component instanceof AbstractButton b&&(name!=null?name.equals(b.getName()):text.equals(b.getText())))return b;
        if(component instanceof Container c)for(Component child:c.getComponents()){
            var result=find(child,name,text);if(result!=null)return result;
        }
        return null;
    }
    static void button(Component root,String name,String text){
        var b=find(root,name,text);ok(b!=null,"button "+(name==null?text:name));b.doClick(0);
    }
    static void select(SwingLauncher app,CalculatorProfile profile){
        button(app.studioRoot(),"arcmath.profile."+profile.name(),null);layout(app.studioRoot());
        ok(app.selectedProfile()==profile,"profile strip picks "+profile);
    }
    static void paint(SwingLauncher app,Path output,String key)throws Exception{
        JRootPane root=app.studioRoot();
        layout(root);var img=new BufferedImage(root.getWidth(),root.getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=img.createGraphics();root.paint(g);g.dispose();
        if(output!=null)ImageIO.write(img,"png",output.resolve(key+".png").toFile());
    }
    static void size(SwingLauncher app,int width,int height){
        app.studioRoot().setSize(width,height);layout(app.studioRoot());
    }
    static void modes(SwingLauncher app,CalculatorProfile profile,int width,int height){
        size(app,width,height);select(app,profile);
        boolean cw=profile==CalculatorProfile.CW;
        String[] all=app.model().modes();
        for(int i=0;i<all.length;i++){
            cap(app,cw?"HOME":"MODE");
            if(cw){
                for(int page=0;page<i/6;page++)cap(app,"PAGE_DOWN");
                click(app.physicalFace(),94+116*(i%3),147+64*(i%6/3));
            }else click(app.physicalFace(),(i%2==0?97:264),120+30*(i/2));
            ok(all[i].equals(app.model().mode()),"visible "+profile+" tile opens "+all[i]+" at "+width+"x"+height);
            if(app.hardwareSession()!=null){
                var view=app.hardwareSession().view();
                ok(view.title!=null&&!view.title.isBlank(),"mode renders visible LCD: "+all[i]);
            }
        }
    }
    static void workflow(Path output)throws Exception{
        SwingLauncher app=SwingLauncher.offscreen(new DesktopModel());
        for(int[] dims:new int[][]{{540,590},{920,720},{1450,900}}){
            modes(app,CalculatorProfile.CW,dims[0],dims[1]);
            modes(app,CalculatorProfile.ES,dims[0],dims[1]);
        }
        size(app,1100,790);select(app,CalculatorProfile.CW);
        cap(app,"AC","2","+","3","EXE","AC","8","×","2","EXE","UP");
        ok(app.model().fullResult().equals("5")&&app.model().answer().re==16,"CW previous result leaves Ans intact");
        cap(app,"DOWN");ok(app.model().fullResult().equals("16"),"CW replay newer");
        cap(app,"LEFT","PAGE_UP","4","EXE");
        ok(app.model().answer().re==96,"CW recalled expression editable through arrows");
        cap(app,"SHIFT","AC");ok(!app.model().isPowered(),"CW SHIFT AC switches off");
        var power=app.physicalFace().physicalKeys().stream().filter(k->k.action.equals("ON")).findFirst().orElseThrow();
        click(app.physicalFace(),power.x+power.w/2,power.y+power.h/2,30);
        ok(!app.model().isPowered(),"short CW tap does not wake the face");
        cap(app,"ON");ok(app.model().isPowered()&&!app.model().replayPrevious(),"held CW ON resets replay");
        cap(app,"1","2","+","3","EXE");
        ok(app.model().answer().re==15,"new calculation after turning on");
        paint(app,output,"01-scientific-menu");
        select(app,CalculatorProfile.ES);
        cap(app,"AC","4","x⁻¹","=");ok(Math.abs(app.model().answer().re-.25)<1e-12,"ES x inverse key");
        cap(app,"AC","5","SHIFT","x⁻¹","=");ok(app.model().answer().re==120,"ES factorial key");
        cap(app,"UP");ok(app.model().fullResult().contains("1/4")||app.model().fullResult().contains("0.25"),"ES prior result");
        cap(app,"AC","UP");ok(app.model().fullResult().contains("120"),"ES replay latest from clear");
        paint(app,output,"02-scientific-classic");
        for(CalculatorProfile type:new CalculatorProfile[]{CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D}){
            select(app,type);var commercial=app.commercialFace();
            double target=type==CalculatorProfile.DJ_120D?191.0/140:140.0/123;
            for(int[] dims:new int[][]{{540,590},{920,720},{1450,900}}){
                size(app,dims[0],dims[1]);
                var actual=commercial.caseSize();ok(Math.abs(actual.height/(double)actual.width-target)<.01,"business body ratio "+type);
                var c=(JButton)find(commercial,"arcmath.business.key.7",null);
                ok(c.isShowing()||c.isVisible()&&c.getWidth()>=33&&c.getHeight()>=20,"business digit is visibly sized "+type+" "+java.util.Arrays.toString(dims)+" cap="+c.getBounds()+" face="+commercial.getBounds()+" body="+actual);
            }
            for(String k:new String[]{"AC","1","2","÷","2","="})
                button(commercial,"arcmath.business.key."+k,null);
            ok(commercial.calculator().value().intValueExact()==6,type+" 12 ÷ 2 = 6");
            button(commercial,"arcmath.business.key.▲",null);
            ok(commercial.calculator().reviewIndex()>=0,type+" physical CHECK reaches live tape");
            size(app,1100,790);paint(app,output,type==CalculatorProfile.DJ_120D?"03-business-review":"04-business-compact");
        }
        select(app,CalculatorProfile.ENHANCED);
        ok(app.isGraphWorkbenchVisible(),"Advanced enters graph without modal shortcut");
        click(app.physicalFace(),97,136+17+8);
        ok(app.graphWorkbench().keypad().active()==1,"Advanced LCD tap selects actual function field");
        cap(app,"AC","x","x²");
        button(app.graphWorkbench(),null,"Plot curve");
        ok(app.graphWorkbench().workspace().plotCount()==1,"Advanced plots typed x squared");
        ok(app.graphWorkbench().graphValueTable(-2,2,5).get(0).value(0)==4,"Advanced samples real graph");
        for(int[] dims:new int[][]{{540,590},{920,720},{1450,900}}){
            size(app,dims[0],dims[1]);
            JButton plot=(JButton)find(app.graphWorkbench(),null,"Plot curve");
            ok(plot!=null&&plot.getWidth()>=45&&plot.getHeight()>=15,"Advanced main plot action fits "+dims[0]);
            ok(app.physicalFace().faceTransform().scale()>.40,"Advanced keypad remains readable "+dims[0]);
        }
        size(app,1100,790);paint(app,output,"05-advanced");
        button(app.graphWorkbench(),null,"MATRIX");
        ok("Matrix".equals(app.model().mode())&&app.hardwareSession()!=null,"Advanced route to usable matrix UI");
        button(app.studioRoot(),"arcmath.profile.ENHANCED",null);
        button(app.graphWorkbench(),null,"HOME");
        ok(app.isAdvancedStudioHomeVisible(),"Advanced home opens full tool dashboard");
        for(String tile:new String[]{"GRAPH","GALLERY","FUNCTIONS","SYMBOLIC","ANALYZE","3D SURFACE","DATA","NOTEBOOK","TOOLS","EXAMPLES","FILES","SCIENTIFIC","WORKSPACE","BATCH","STUDY","DATASETS","INTEGRITY"}){
            app.selectProfile(CalculatorProfile.ENHANCED);layout(app.studioRoot());
            AbstractButton b=findTile(app.studioRoot().getGlassPane(),tile);
            ok(b!=null,"Advanced tile visible: "+tile);
            b.doClick(0);layout(app.studioRoot());
            boolean routed=switch(tile){
                case "GRAPH" -> app.isGraphWorkbenchVisible();
                case "GALLERY","SYMBOLIC","FILES" -> app.isStudioWorkflowOpen();
                case "FUNCTIONS","ANALYZE","3D SURFACE","DATA","EXAMPLES" -> app.isExtendedWorkflowOpen();
                case "NOTEBOOK" -> app.isAdvancedNotebookVisible();
                case "TOOLS" -> app.isAdvancedWorkbenchOpen();
                case "SCIENTIFIC" -> "Calculate".equals(app.model().mode())&&!app.isAdvancedStudioHomeVisible();
                default -> app.isP0P1Visible();
            };
            ok(routed,"Advanced mode reaches its UI: "+tile);
        }
    }
    static AbstractButton findTile(Component component,String title){
        if(component instanceof AbstractButton b&&title.equals(b.getClientProperty("arcmath.advancedTile")))return b;
        if(component instanceof Container c)for(Component child:c.getComponents()){
            AbstractButton found=findTile(child,title);if(found!=null)return found;
        }
        return null;
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-studio-accept-").toString());
        Path out=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->{try{workflow(out);}catch(Exception ex){throw new RuntimeException(ex);}});
        System.out.println("PASS: "+checks+" live Swing usability, key routing and size assertions");
    }
}
