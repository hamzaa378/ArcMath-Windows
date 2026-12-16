package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

/** Real keyboard events only: no mouse, menu picks or direct key injection. */
public final class HF9NativeKeyboardOnlyTest {
    static int count;
    static void ok(boolean v,String msg){count++;System.out.println("CHECK "+count+" "+msg+" = "+v);if(!v)throw new AssertionError(msg);}
    static <T>T edt(Callable<T> c)throws Exception{FutureTask<T> task=new FutureTask<>(c);SwingUtilities.invokeAndWait(task);return task.get();}
    static void key(Robot r,int... codes)throws Exception{for(int c:codes){r.keyPress(c);r.keyRelease(c);r.delay(120);edt(()->null);} }
    static void chord(Robot r,int mod,int c){r.keyPress(mod);r.keyPress(c);r.keyRelease(c);r.keyRelease(mod);r.delay(150);}
    static void mainFlow(SwingLauncher g,Robot r)throws Exception{
        int F1=KeyEvent.VK_F1,F6=KeyEvent.VK_F6,F7=KeyEvent.VK_F7,F8=KeyEvent.VK_F8,F9=KeyEvent.VK_F9,E=KeyEvent.VK_ENTER,D=KeyEvent.VK_DOWN,R=KeyEvent.VK_RIGHT,L=KeyEvent.VK_LEFT;
        // App startup profile chooser is visible. Select CW solely via arrows.
        key(r,D,E);ok(edt(()->g.selectedProfile()==CalculatorProfile.CW&&!g.isProfileSelectorVisible()),"profile chooser arrow + Enter");
        key(r,F1,D,R,E);ok(edt(()->"Table".equals(g.model().mode())),"HOME grid keyboard only");
        key(r,KeyEvent.VK_2,E,F7);ok(edt(()->g.hardwareSession().view().title.equals("TABLE • TOOLS")),"F7 opens Table TOOLS");
        key(r,D,R);ok(edt(()->g.hardwareSession().view().title.equals("Define f(x)/g(x)")),"Right opens child");
        key(r,F6);ok(edt(()->g.hardwareSession().view().selected==1),"F6 retains parent selection");
        key(r,R,E,KeyEvent.VK_X);chord(r,KeyEvent.VK_SHIFT,KeyEvent.VK_6);key(r,KeyEvent.VK_2,L);
        ok(edt(()->g.hardwareSession().view().lines[0].contains("x^▏2")),"real Left moves equation caret");
        Path evidence=Path.of(System.getProperty("java.io.tmpdir"),"HF9-native-function-editor.png");
        BufferedImage image=r.createScreenCapture(edt(()->g.frame().getBounds()));ImageIO.write(image,"png",evidence.toFile());System.out.println("Function editor screenshot: "+evidence);
        key(r,R,E);ok(edt(()->g.hardwareSession().screen()==HardwareModeSession.Screen.ANDROID_TABLE),"Enter restores Table immediately");
        ok(edt(()->"4".equals(g.model().storedNumberTable.value(0,1))),"f(2)=4");
        key(r,F9,D,E,KeyEvent.VK_X,KeyEvent.VK_ADD,KeyEvent.VK_1,E);
        ok(edt(()->"x+1".equals(g.model().tableG)),"F9 g registration");
        ok(edt(()->g.hardwareSession().screen()==HardwareModeSession.Screen.ANDROID_TABLE),"FUNCTION route also restores Table");
        key(r,KeyEvent.VK_F10,D,R,E);ok(edt(()->g.model().variable("B").re==2&&g.hardwareSession().screen()==HardwareModeSession.Screen.ANDROID_TABLE),"F10 VAR stores selected Table value to B");
        key(r,F7,F6);ok(edt(()->g.hardwareSession().screen()==HardwareModeSession.Screen.ANDROID_TABLE),"reopened Tools back is not stale");
        key(r,KeyEvent.VK_F4,R);ok(edt(()->g.hardwareSession()!=null),"Settings retains Table session");
        key(r,F6,F6,F8,F6);ok(edt(()->g.hardwareSession().screen()==HardwareModeSession.Screen.ANDROID_TABLE),"CATALOG and BACK route");
        chord(r,KeyEvent.VK_CONTROL,KeyEvent.VK_1);ok(edt(()->g.selectedProfile()==CalculatorProfile.ES),"ES shortcut");
        key(r,F1,KeyEvent.VK_7);ok(edt(()->"TABLE".equals(g.model().mode())),"ES numbered mode selection");
        key(r,KeyEvent.VK_X,E,KeyEvent.VK_0,E,KeyEvent.VK_2,E,KeyEvent.VK_1,E);ok(edt(()->g.hardwareSession().screen()==HardwareModeSession.Screen.ANDROID_TABLE),"ES table keyboard-only creation");
        chord(r,KeyEvent.VK_CONTROL,KeyEvent.VK_4);ok(edt(()->g.selectedProfile()==CalculatorProfile.DJ_120D),"DJ keyboard shortcut");
        key(r,KeyEvent.VK_2,KeyEvent.VK_ADD,KeyEvent.VK_3,E);ok(edt(()->g.commercialFace().calculator().value().doubleValue()==5),"DJ native arithmetic");
        chord(r,KeyEvent.VK_CONTROL,KeyEvent.VK_5);ok(edt(()->g.selectedProfile()==CalculatorProfile.MJ_12D),"MJ keyboard shortcut");
        key(r,KeyEvent.VK_2,KeyEvent.VK_ADD,KeyEvent.VK_3,E);ok(edt(()->g.commercialFace().calculator().value().doubleValue()==5),"MJ native arithmetic");
    }
    public static void main(String[] args)throws Exception{
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("hf9-native-state").toString());
        SwingLauncher g=edt(()->{SwingLauncher x=new SwingLauncher(new DesktopModel());x.frame().setLocation(70,30);if(x.frame().isAlwaysOnTopSupported())x.frame().setAlwaysOnTop(true);x.show();x.frame().toFront();return x;});
        try{Robot r=new Robot();r.setAutoDelay(45);r.delay(800);ok(edt(()->g.frame().isActive()&&g.isProfileSelectorVisible()),"foreground and startup chooser");mainFlow(g,r);System.out.println("PASS: "+count+" HF9 native keyboard-only workflow assertions");}
        finally{edt(()->{g.frame().dispose();return null;});}
    }
}
