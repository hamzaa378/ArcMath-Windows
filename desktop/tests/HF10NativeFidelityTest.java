package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static java.awt.event.KeyEvent.*;
/** Genuine OS keyboard/mouse input via Robot. Model is inspected only for assertions. */
public final class HF10NativeFidelityTest {
    static int n; static Path evidence;
    static void ok(boolean b,String label){n++;System.out.println("CHECK "+n+" "+label+" = "+b);if(!b)throw new AssertionError(label);}
    static <T>T edt(Callable<T> f)throws Exception{FutureTask<T> t=new FutureTask<>(f);SwingUtilities.invokeAndWait(t);return t.get();}
    static void key(Robot r,int... codes)throws Exception{for(int c:codes){r.keyPress(c);r.keyRelease(c);r.delay(90);edt(()->null);}}
    static void chord(Robot r,int modifier,int key)throws Exception{r.keyPress(modifier);r.keyPress(key);r.keyRelease(key);r.keyRelease(modifier);r.delay(100);edt(()->null);}
    static void shot(SwingLauncher g,Robot r,String name)throws Exception{r.delay(120);Rectangle rect=edt(()->{var f=g.physicalFace();Point p=f.getLocationOnScreen();return new Rectangle(p,f.getSize());});ImageIO.write(r.createScreenCapture(rect),"PNG",evidence.resolve(name+".png").toFile());}
    static void click(SwingLauncher g,Robot r,int x,int y)throws Exception{Point p=edt(()->{var face=g.physicalFace();Point at=face.faceTransform().componentPoint(x,y);Point origin=face.getLocationOnScreen();return new Point(origin.x+at.x,origin.y+at.y);});r.mouseMove(p.x,p.y);r.mousePress(InputEvent.BUTTON1_DOWN_MASK);r.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);r.delay(120);edt(()->null);}
    static void mathError(Robot r)throws Exception{key(r,VK_ESCAPE,VK_1,VK_4,VK_DIVIDE,VK_0,VK_MULTIPLY,VK_2,VK_ENTER);}
    public static void main(String[] args)throws Exception{
        evidence=Path.of(args.length==0?System.getProperty("java.io.tmpdir")+"/HF10-native":args[0]);Files.createDirectories(evidence);
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("hf10-native-state").toString());
        AtomicInteger mouse=new AtomicInteger();AWTEventListener listener=event->{if(event instanceof MouseEvent e&&e.getID()==MouseEvent.MOUSE_PRESSED)mouse.incrementAndGet();};Toolkit.getDefaultToolkit().addAWTEventListener(listener,AWTEvent.MOUSE_EVENT_MASK);
        SwingLauncher g=edt(()->{SwingLauncher x=new SwingLauncher(new DesktopModel());x.frame().setLocation(70,30);if(x.frame().isAlwaysOnTopSupported())x.frame().setAlwaysOnTop(true);x.show();x.frame().toFront();return x;});
        try{Robot r=new Robot();r.setAutoDelay(30);r.delay(700);ok(edt(()->g.frame().isActive()&&g.isProfileSelectorVisible()),"foreground profile chooser");key(r,VK_DOWN,VK_ENTER);ok(edt(()->g.selectedProfile()==CalculatorProfile.CW),"native CW selection");shot(g,r,"01-idle");
            key(r,VK_7,VK_ENTER);ok(edt(()->g.model().answer().re==7),"seed Ans");
            // Store A via the actual memory menu, using shifted VARIABLE path if available only through model? No direct state mutation here.
            mathError(r);ok(edt(()->g.model().errorState()!=null&&g.model().errorState().caret()==3&&g.model().answer().re==7),"native Math ERROR preserves Ans");shot(g,r,"02-math-error");
            key(r,VK_F6);ok(edt(()->g.model().cursor()==3&&!g.model().showingResult()),"native F6 returns to zero");shot(g,r,"03-caret");key(r,VK_1,VK_ENTER);ok(edt(()->Math.abs(g.model().answer().re-2.8)<1e-12),"native corrected 2.8");shot(g,r,"04-corrected");
            for(int recovery:new int[]{VK_LEFT,VK_RIGHT,VK_ENTER}){mathError(r);key(r,recovery);ok(edt(()->g.model().cursor()==3&&g.model().errorState()==null),"native recovery "+KeyEvent.getKeyText(recovery));}
            mathError(r);chord(r,VK_ALT,VK_LEFT);ok(edt(()->g.model().cursor()==3&&g.model().errorState()==null),"Alt+Left error recovery");
            key(r,VK_ESCAPE,VK_2,VK_ADD,VK_MULTIPLY,VK_3,VK_ENTER);ok(edt(()->g.model().errorState()!=null&&g.model().errorState().label().equals("Syntax ERROR")&&g.model().errorState().caret()==2),"native interior Syntax ERROR");shot(g,r,"05-syntax-error");key(r,VK_F6,VK_RIGHT,VK_DELETE,VK_ENTER);ok(edt(()->g.model().answer().re==5),"native syntax correction");
            key(r,VK_ESCAPE,VK_2,VK_ADD,VK_3,VK_ENTER);ok(edt(()->g.model().answer().re==5),"native scalar 5");shot(g,r,"06-scalar-right");
            key(r,VK_F8,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_RIGHT);ok(edt(()->"Hyperbolic/Trig".equals(g.physicalFace().overlayTitle())),"keyboard opens scrolled submenu");key(r,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN);shot(g,r,"07-scrolled-menu");
            key(r,VK_F6,VK_RIGHT);ok(edt(()->"Hyperbolic/Trig".equals(g.physicalFace().overlayTitle())),"BACK restores parent selection");key(r,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN,VK_DOWN);ok(mouse.get()==0,"keyboard-only phase no mouse events");
            // Row 0 after selection 8 is item 5, tanh inverse. The mouse must activate the painted row.
            click(g,r,100,CwLcdPolicy.MENU_TOP+10);ok(edt(()->g.model().input().contains("atanh(")),"native mouse activates first painted scrolled row");ok(mouse.get()==1,"exactly one mouse press");
            key(r,VK_ESCAPE,VK_F1,VK_DOWN,VK_DOWN,VK_RIGHT,VK_RIGHT,VK_ENTER);ok(edt(()->"Base-N".equals(g.model().mode())),"native HOME to Base-N");shot(g,r,"08-base-idle");key(r,VK_1,VK_0,VK_ENTER,VK_F12,VK_F12);ok(edt(()->g.hardwareSession().view().lines[1].equals("00000000000000000000000000001010")),"native full 32-bit conversion");shot(g,r,"09-base-binary");key(r,VK_2);ok(edt(()->"base-error".equals(g.hardwareSession().view().footer)),"native Base-N invalid digit");shot(g,r,"10-base-error");key(r,VK_F6);ok(edt(()->"Base-N".equals(g.model().mode())&&g.hardwareSession().view().lines[1].endsWith("1010")),"native Base-N Back stays in mode");
            key(r,VK_F1,VK_DOWN,VK_DOWN,VK_DOWN,VK_ENTER);ok(edt(()->"Matrix".equals(g.model().mode())),"native Matrix entry");shot(g,r,"11-matrix-entry");key(r,VK_F10,VK_ENTER);ok(edt(()->g.hardwareSession().view().lines[0].equals("Rows :2")),"native default matrix size");shot(g,r,"12-matrix-size");
            key(r,VK_F1,VK_DOWN,VK_DOWN,VK_DOWN,VK_RIGHT,VK_ENTER);ok(edt(()->"Vector".equals(g.model().mode())),"native Vector entry");shot(g,r,"13-vector-entry");key(r,VK_F10,VK_ENTER);ok(edt(()->g.hardwareSession().view().lines[0].equals("Dimensions :2")),"native visible vector dimension");shot(g,r,"14-vector-size");
            System.out.println("PASS: "+n+" HF10 native GUI assertions");
        }finally{Toolkit.getDefaultToolkit().removeAWTEventListener(listener);edt(()->{g.frame().dispose();return null;});}
    }
}
