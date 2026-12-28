package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.AWTEventListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import java.nio.file.Path;
import javax.swing.*;
import java.nio.file.Files;
public final class V4276PhysicalInputParityTest {
    private static int checks;
    private static final AtomicInteger facePresses=new AtomicInteger(),faceReleases=new AtomicInteger();
    private static final AtomicReference<String> mouseTarget=new AtomicReference<>("");
    private static Path evidence;
    private static final AtomicInteger allMouseEvents=new AtomicInteger();
    private static final class NativeDeliveryBlocked extends RuntimeException {
        NativeDeliveryBlocked(String message){super(message);}
    }
    private static void capture(Robot robot,SwingLauncher g,String name)throws Exception{
        Rectangle bounds=edt(()->g.frame().getBounds()).intersection(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
        if(bounds.width>0&&bounds.height>0)ImageIO.write(robot.createScreenCapture(bounds),"png",evidence.resolve(name+".png").toFile());
    }
    private static synchronized void trace(String line){
        System.out.println(line);
        if(evidence!=null)try{Files.writeString(evidence.resolve("native-events.txt"),line+System.lineSeparator(),java.nio.file.StandardOpenOption.CREATE,java.nio.file.StandardOpenOption.APPEND);}catch(Exception ex){System.err.println("Trace write: "+ex);}
    }
    private static void geometryTest()throws Exception{
        edt(()->{
            for(var profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
                DesktopModel model=new DesktopModel();model.switchCalculatorProfile(profile);
                ArrayList<String> actions=new ArrayList<>();PhysicalFacePanel face=new PhysicalFacePanel(model,actions::add);
                face.setSize(420,875);BufferedImage im=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);var graphics=im.createGraphics();try{face.paint(graphics);}finally{graphics.dispose();}
                for(Dimension size:new Dimension[]{new Dimension(350,620),new Dimension(610,710),new Dimension(525,1094)}){
                    face.setSize(size);String key=profile==CalculatorProfile.CW?"HOME":"MODE";
                    var cap=face.physicalKeys().stream().filter(k->k.action.equals(key)).findFirst().orElseThrow();
                    double scale=Math.min(size.width/420.0,size.height/875.0);
                    int x=(int)Math.round((size.width-420*scale)/2+(cap.x+cap.w/2.0)*scale);
                    int y=(int)Math.round((size.height-875*scale)/2+(cap.y+cap.h/2.0)*scale);
                    actions.clear();long now=System.currentTimeMillis();
                    face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_PRESSED,now,InputEvent.BUTTON1_DOWN_MASK,x,y,1,false,MouseEvent.BUTTON1));
                    face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_RELEASED,now+1,0,x,y,1,false,MouseEvent.BUTTON1));
                    ok(actions.equals(java.util.List.of(key)),"Resize-before-paint hit target "+profile+" "+size+": "+actions);
                }
            }return null;
        });
    }
    private static void ok(boolean yes,String label){checks++;if(!yes)throw new AssertionError(label);}
    private static void keys(HardwareModeSession s,String... keys){for(String k:keys)s.press(k);}
    private static HardwareModeSession mode(DesktopModel m,String name){m.selectMode(name);return new HardwareModeSession(m,new DesktopModeService(m));}
    private static void answer(HardwareModeSession s,String want){ok(s.view().lines[1].equals(want),"Base answer: wanted "+want+" got "+s.view().lines[1]);}
    private static <T>T edt(Callable<T> work)throws Exception{
        FutureTask<T> task=new FutureTask<>(work);SwingUtilities.invokeAndWait(task);return task.get();
    }
    private static void idle(Robot robot)throws Exception{robot.delay(120);SwingUtilities.invokeAndWait(()->{});}
    private static String focus(SwingLauncher g){
        KeyboardFocusManager k=KeyboardFocusManager.getCurrentKeyboardFocusManager();Component owner=k.getFocusOwner();
        return "active="+g.frame().isActive()+" focused="+g.frame().isFocused()+" owner="+(owner==null?"null":owner.getClass().getName())+" focusedWindowMatches="+(k.getFocusedWindow()==g.frame());
    }
    private static String snapshot(SwingLauncher g)throws Exception{return edt(()->{
        var h=g.hardwareSession();var v=h==null?null:h.view();
        return focus(g)+" homeGrid="+g.physicalFace().isHomeGrid()+" overlay="+g.physicalFace().overlayTitle()+" mode="+g.model().mode()+" input="+g.model().input()+" answer="+g.model().answer()+
            (v==null?"":" screen="+h.screen()+" lines="+java.util.Arrays.toString(v.lines)+" grid="+(v.grid==null?"none":java.util.Arrays.deepToString(v.grid.values)));
    });}
    private static void waitActive(Robot r,SwingLauncher g,boolean requireFace)throws Exception{
        long deadline=System.nanoTime()+4_000_000_000L;
        while(System.nanoTime()<deadline){
            if(edt(()->g.frame().isActive()&&g.frame().isFocused()&&KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow()==g.frame()&&(!requireFace||g.physicalFace().isFocusOwner())))return;
            idle(r);
        }
        throw new NativeDeliveryBlocked("NATIVE_FOCUS_NOT_READY (not a functional pass): "+snapshot(g));
    }
    private static void click(Robot r,Point p)throws Exception{
        if(!new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()).contains(p))throw new IllegalStateException("Native click outside primary display: "+p);
        r.mouseMove(p.x,p.y);
        long deadline=System.nanoTime()+2_000_000_000L;
        while(!MouseInfo.getPointerInfo().getLocation().equals(p)&&System.nanoTime()<deadline)r.delay(30);
        Point actual=MouseInfo.getPointerInfo().getLocation();
        trace("POINTER requested="+p+" actual="+actual);
        if(actual.distance(p)>1)throw new IllegalStateException("NATIVE_POINTER_MISMATCH: "+p+" actual="+actual);
        // Let Windows finish pointer movement and queued activation events before pressing.
        idle(r);r.delay(200);
        r.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        try{r.delay(160);}finally{r.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);}
        idle(r);
    }
    private static void mouse(Robot r,SwingLauncher g,String key)throws Exception{
        waitActive(r,g,false);
        Point p=edt(()->{var face=g.physicalFace();double x=-1,y=-1;
            for(var k:face.physicalKeys())if(k.action.equals(key)){x=k.x+k.w/2.0;y=k.y+k.h/2.0;break;}
            if(x<0&&key.equals("RIGHT")){x=260;y=318;}
            if(x<0)throw new AssertionError("Physical key not found: "+key);
            Point pos=face.getLocationOnScreen();var transform=face.faceTransform();Point local=transform.componentPoint(x,y);
            trace("TARGET "+key+" faceOrigin="+pos+" faceSize="+face.getSize()+" local="+local+" transform="+transform+" device="+face.getGraphicsConfiguration().getDefaultTransform());
            return new Point(pos.x+local.x,pos.y+local.y);
        });
        int down=facePresses.get(),up=faceReleases.get(),all=allMouseEvents.get();
        String before=snapshot(g);mouseTarget.set(key);
        capture(r,g,"before-"+down+"-"+key.replaceAll("[^a-zA-Z0-9]","_"));
        click(r,p);
        long deliveredBy=System.nanoTime()+3_000_000_000L;
        while((facePresses.get()==down||faceReleases.get()==up)&&System.nanoTime()<deliveredBy)idle(r);
        idle(r);
        String after=snapshot(g);
        trace("AFTER_MOUSE "+key+" press="+(facePresses.get()-down)+" release="+(faceReleases.get()-up)+" allJvmMouseEvents="+(allMouseEvents.get()-all)+" "+after);
        if(facePresses.get()==down&&faceReleases.get()==up&&allMouseEvents.get()==all&&before.equals(after))
            throw new NativeDeliveryBlocked("NATIVE_MOUSE_NOT_DELIVERED: "+key+"; no JVM press/release and unchanged state. Not a functional pass.");
        ok(facePresses.get()==down+1&&faceReleases.get()==up+1,"Native mouse delivery to face for "+key+" expected 1 press/release, got "+(facePresses.get()-down)+"/"+(faceReleases.get()-up));
    }
    private static void selectCw(Robot r,SwingLauncher g,int index)throws Exception{
        mouse(r,g,"HOME");ok(edt(()->g.physicalFace().isHomeGrid()),"Real HOME opens app grid");
        for(int i=0;i<index;i++)mouse(r,g,"RIGHT");mouse(r,g,"EXE");
        ok(edt(()->g.model().mode().equals(DesktopModel.CW_APPS[index])),"Native mode selection "+DesktopModel.CW_APPS[index]+": "+snapshot(g));
    }
    private static void confirm(Robot r,SwingLauncher g,AtomicInteger seen,String context)throws Exception{
        waitActive(r,g,true);int before=seen.get();
        trace("BEFORE_ENTER "+context+" "+snapshot(g));
        r.keyPress(KeyEvent.VK_ENTER);try{r.delay(40);}finally{r.keyRelease(KeyEvent.VK_ENTER);}idle(r);
        long deliveredBy=System.nanoTime()+3_000_000_000L;
        while(seen.get()==before&&System.nanoTime()<deliveredBy)idle(r);
        idle(r);
        trace("AFTER_ENTER "+context+" "+snapshot(g));
        if(seen.get()==before)throw new NativeDeliveryBlocked("NATIVE_ENTER_NOT_DELIVERED: "+context+"; not a functional pass.");
        ok(seen.get()==before+1,"Native Enter delivery count expected one for "+context+", got "+(seen.get()-before));
    }
    public static void main(String[] args)throws Exception {
        geometryTest();
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
        HardwareModeSession b=mode(m,"Base-N");answer(b,"0");keys(b,"1","0","EXE");answer(b,"10");
        ok(b.screen()==HardwareModeSession.Screen.ANDROID_EXPRESSION,"EXE keeps original Base-N LCD");
        keys(b,"FORMAT");answer(b,BaseNPhysical.pad(10,BaseNMath.Base.HEX,true));
        keys(b,"FORMAT");answer(b,BaseNPhysical.pad(10,BaseNMath.Base.BIN,true));
        keys(b,"+","1","EXE");answer(b,BaseNPhysical.pad(11,BaseNMath.Base.BIN,true));
        keys(b,"FORMAT","FORMAT");answer(b,"11");keys(b,"AC","FORMAT","SHIFT","4","EXE");answer(b,BaseNPhysical.pad(10,BaseNMath.Base.HEX,true));
        keys(b,"FORMAT","2");answer(b,"Math ERROR");keys(b,"AC");answer(b,BaseNPhysical.pad(0,BaseNMath.Base.BIN,true));
        keys(b,"1","CATALOG","MENU_PICK:1","MENU_PICK:1","A",")"); // invalid implicit adjacency rejected only on execution
        keys(b,"AC","CATALOG","MENU_PICK:1","MENU_PICK:1","A","EXE");answer(b,BaseNPhysical.pad(10,BaseNMath.Base.BIN,true));
        keys(b,"ON");answer(b,BaseNPhysical.pad(0,BaseNMath.Base.BIN,true));
        HardwareModeSession t=mode(m,"Table");keys(t,"2","EXE","+");ok(m.storedNumberTable.value(1,0).equals("3"),"Table step up following EXE advance");keys(t,"DOWN","−");ok(m.storedNumberTable.value(2,0).equals("2"),"Table step down");keys(t,"RIGHT","EXE");ok(t.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"Result cell read only");
        HardwareModeSession st=mode(m,"Statistics");keys(st,"EXE");m.storeVariable("d",Complex.real(7));keys(st,"SHIFT","1","EXE");ok(st.statisticsTable().value(0,0)==7.0&&!m.shift(),"CW SHIFT 1 inserts D, not ES STAT menu");keys(st,"EXE");ok(st.screen()==HardwareModeSession.Screen.STAT_OPTIONS,"Blank EXE opens STAT options");
        m.switchCalculatorProfile(CalculatorProfile.ES);b=mode(m,"BASE-N");keys(b,"xʸ","(-)","=");answer(b,BaseNPhysical.pad(10,BaseNMath.Base.HEX,false));keys(b,"log");answer(b,BaseNPhysical.pad(10,BaseNMath.Base.BIN,false));keys(b,"x²");answer(b,"10");
        Path tmp=Files.createTempDirectory("arcmath-v4276-test");
        evidence=tmp;
        System.setProperty("arcmath.userDataDir",tmp.resolve("state").toString());
        System.out.println("Native input evidence: "+tmp);
        AtomicInteger received=new AtomicInteger();
        KeyboardFocusManager manager=KeyboardFocusManager.getCurrentKeyboardFocusManager();
        final SwingLauncher[] gui=new SwingLauncher[1];
        KeyEventDispatcher observer=e->{
            if(gui[0]!=null && e.getID()==KeyEvent.KEY_PRESSED && e.getKeyCode()==KeyEvent.VK_ENTER){
                Component target=e.getComponent();
                boolean own=target!=null && SwingUtilities.getWindowAncestor(target)==gui[0].frame();
                trace("ENTER_EVENT own="+own+" target="+(target==null?"null":target.getClass().getName())+" "+focus(gui[0]));
                if(own)received.incrementAndGet();
            }
            return false; // observe, never consume or inject the action
        };
        AWTEventListener mouseObserver=event->{
            if(!(event instanceof MouseEvent e)||gui[0]==null)return;
            if(e.getID()!=MouseEvent.MOUSE_PRESSED&&e.getID()!=MouseEvent.MOUSE_RELEASED)return;
            allMouseEvents.incrementAndGet();
            var face=gui[0].physicalFace();boolean own=e.getComponent()==face;
            if(own){if(e.getID()==MouseEvent.MOUSE_PRESSED)facePresses.incrementAndGet();else faceReleases.incrementAndGet();}
            var transform=face.faceTransform();
            trace("MOUSE_EVENT target="+mouseTarget.get()+" id="+e.getID()+" own="+own+" component="+e.getComponent().getClass().getName()+" local="+e.getPoint()+" screen="+e.getLocationOnScreen()+ (own?" logical="+transform.logicalX(e.getX())+","+transform.logicalY(e.getY()):""));
        };
        manager.addKeyEventDispatcher(observer);
        Toolkit.getDefaultToolkit().addAWTEventListener(mouseObserver,AWTEvent.MOUSE_EVENT_MASK);
        boolean blocked=false;
        try{
            SwingUtilities.invokeAndWait(()->{
                gui[0]=new SwingLauncher(new DesktopModel());
                gui[0].selectProfile(CalculatorProfile.CW);
                JFrame frame=gui[0].frame();
                Rectangle usable=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                frame.setLocation(usable.x+Math.max(0,(usable.width-frame.getWidth())/2),
                                  usable.y+Math.max(0,(usable.height-frame.getHeight())/2));
                // Foreground priority is confined to this temporary regression window.
                if(frame.isAlwaysOnTopSupported())frame.setAlwaysOnTop(true);
                frame.setVisible(true);frame.toFront();
                frame.requestFocus();
            });
            SwingLauncher g=gui[0];
            Robot robot=new Robot();robot.setAutoDelay(45);robot.setAutoWaitForIdle(false);
            idle(robot);robot.delay(600);
            trace("ENV java="+System.getProperty("java.version")+" os="+System.getProperty("os.name")+" screen="+Toolkit.getDefaultToolkit().getScreenSize()+" dpi="+Toolkit.getDefaultToolkit().getScreenResolution());
            trace("TEST_WINDOW "+edt(()->"bounds="+g.frame().getBounds()+" alwaysOnTop="+g.frame().isAlwaysOnTop()+" supported="+g.frame().isAlwaysOnTopSupported()));
            Point title=edt(()->{Point p=g.frame().getLocationOnScreen();return new Point(p.x+g.frame().getWidth()/2,p.y+Math.max(6,g.frame().getInsets().top/2));});
            if(!edt(()->g.frame().isActive()&&g.frame().isFocused())){
                if(edt(()->g.frame().getInsets().top)>=16){trace("ACTIVATION title click required");click(robot,title);}
                else {trace("ACTIVATION undecorated window; request focus without calculator click");edt(()->{g.frame().toFront();g.physicalFace().requestFocusInWindow();return null;});}
            }else trace("ACTIVATION already focused; title click skipped");
            waitActive(robot,g,false);idle(robot);robot.delay(500);
            trace("BEFORE_HOME "+snapshot(g));
            // Same physical HOME/arrow/EXE path used by the standalone native audit.
            selectCw(robot,g,4);mouse(robot,g,"8");
            ok(edt(()->g.hardwareSession().screen()==HardwareModeSession.Screen.ANDROID_TABLE&&g.hardwareSession().view().grid!=null&&g.hardwareSession().view().grid.selectedValue.contains("8")),"Native Table inline x editor before Enter");
            confirm(robot,g,received,"table-x");
            ok(edt(()->g.model().storedNumberTable.value(0,0).equals("8")),"Real keyboard Enter commits CW Table x, not literal equals: "+snapshot(g));
            selectCw(robot,g,1);
            confirm(robot,g,received,"statistics-type");
            ok(edt(()->g.hardwareSession().screen()==HardwareModeSession.Screen.STAT_GRID),"Real keyboard Enter chooses CW STAT type: "+snapshot(g));
            mouse(robot,g,"5");confirm(robot,g,received,"statistics-value");
            ok(edt(()->g.hardwareSession().statisticsTable().value(0,0)==5.0),"Real keyboard Enter commits STAT cell: "+snapshot(g));
            selectCw(robot,g,0);mouse(robot,g,"AC");mouse(robot,g,"2");mouse(robot,g,"+");mouse(robot,g,"3");
            confirm(robot,g,received,"calculate");
            ok(edt(()->g.model().answer().re==5.0&&!g.model().input().contains("=")),"Real keyboard Enter executes Calculate: "+snapshot(g));
        }catch(Throwable ex){
            if(gui[0]!=null){
                try{
                    String state=snapshot(gui[0]);
                    Files.writeString(tmp.resolve("failure-state.txt"),state+System.lineSeparator()+ex);
                    System.err.println("NATIVE_FAILURE_STATE "+state);
                    Rectangle bounds=edt(()->gui[0].frame().getBounds()).intersection(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
                    if(bounds.width>0&&bounds.height>0)ImageIO.write(new Robot().createScreenCapture(bounds),"png",tmp.resolve("failure.png").toFile());
                }catch(Exception evidence){System.err.println("Evidence capture failed: "+evidence);}
            }
            if(ex instanceof NativeDeliveryBlocked){
                trace("BLOCKED: "+ex.getMessage());
                // Preserve evidence; never substitute synthetic events or claim PASS.
                blocked=true;
            }else throw ex;
        }finally{
            manager.removeKeyEventDispatcher(observer);
            Toolkit.getDefaultToolkit().removeAWTEventListener(mouseObserver);
            if(gui[0]!=null)SwingUtilities.invokeAndWait(()->gui[0].frame().dispose());
        }
        if(blocked){System.exit(3);return;}
        System.out.println("PASS: "+checks+" Base-N, Table, Statistics and real keyboard EXE checks");System.exit(0);
    }
}
