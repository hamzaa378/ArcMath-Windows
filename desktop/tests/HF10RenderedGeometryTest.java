package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.swing.SwingUtilities;
/** Uses real production Java2D rendering and component-local hit dispatch.
 * Synthetic component MouseEvents are geometry tests, NOT native input. */
public final class HF10RenderedGeometryTest {
    static int n;
    static void ok(boolean b,String label){n++;if(!b)throw new AssertionError(label);}
    static BufferedImage render(PhysicalFacePanel p){BufferedImage b=new BufferedImage(p.getWidth(),p.getHeight(),BufferedImage.TYPE_INT_RGB);Graphics2D g=b.createGraphics();p.paint(g);g.dispose();return b;}
    static int dark(BufferedImage b,int x,int y,int w,int h){int count=0;for(int i=x;i<x+w;i++)for(int j=y;j<y+h;j++){int c=b.getRGB(i,j);if(((c>>16)&255)<95&&((c>>8)&255)<110&&(c&255)<95)count++;}return count;}
    static void click(PhysicalFacePanel p,int x,int y){Point at=p.faceTransform().componentPoint(x,y);p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_PRESSED,1,0,at.x,at.y,1,false,MouseEvent.BUTTON1));}
    static void run(){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);ArrayList<String> actions=new ArrayList<>();PhysicalFacePanel p=new PhysicalFacePanel(m,actions::add);p.setSize(420,875);
        BufferedImage blank=render(p);ok(dark(blank,40,118,5,23)>=18,"vertical initial caret");ok(dark(blank,40,162,40,18)==0,"no underscore");
        m.setInput("2+3");m.evaluate();BufferedImage scalar=render(p);ok(dark(scalar,340,208,38,31)>20,"scalar painted at right");ok(dark(scalar,38,175,120,62)==0,"no left scalar result");
        m.press("+");m.press("2");m.press("EXE");ok(dark(render(p),340,208,38,31)>20,"Ans result stays right");
        m.setInput("14/0*2");m.evaluate();BufferedImage err=render(p);ok(dark(err,38,218,340,30)>6000,"dedicated selected Back region");click(p,100,232);ok(actions.remove(0).equals("BACK"),"painted error Back click dispatch");m.press("BACK");ok(m.cursor()==3,"back recovers source offset");
        m.clearEntry();String[] labels=new String[13];for(int i=0;i<labels.length;i++)labels[i]="Item "+i;
        for(int size:new int[]{420,525,630}){p.setSize(size,Math.round(size*875f/420));for(int selected:new int[]{0,3,4,8,12}){
            p.setOverlay("CATALOG",labels,selected);BufferedImage img=render(p);int first=CwLcdPolicy.firstRow(selected,13);int row=selected-first;
            Point center=p.faceTransform().componentPoint(350,CwLcdPolicy.MENU_TOP+row*CwLcdPolicy.MENU_STEP+10);int color=img.getRGB(center.x,center.y);ok(((color>>16)&255)<95,"selected row painted at geometry "+size+":"+selected);
            for(int j=0;j<4;j++){click(p,100,CwLcdPolicy.MENU_TOP+j*CwLcdPolicy.MENU_STEP+10);ok(actions.remove(0).equals("LCD_MENU_PICK:"+(first+j)),"painted overlay row hit");}
            click(p,100,CwLcdPolicy.MENU_TOP-3);ok(actions.isEmpty(),"non-row header no action");
            p.clearOverlay();p.setHardwareView(new HardwareModeSession.View("CATALOG",labels,selected,0,"",null,true,new boolean[13],false));render(p);
            for(int j=0;j<4;j++){click(p,100,CwLcdPolicy.MENU_TOP+j*CwLcdPolicy.MENU_STEP+10);ok(actions.remove(0).equals("LCD_MENU_PICK:"+(first+j)),"hardware same row geometry");}p.clearHardwareView();
        }}
        p.setSize(420,875);m.selectMode("Base-N");HardwareModeSession b=new HardwareModeSession(m,new DesktopModeService(m));for(String k:new String[]{"1","0","EXE","FORMAT","FORMAT"})b.press(k);p.setHardwareView(b.view());
        for(float scale:new float[]{1f,1.25f,1.4f}){p.setTypeScale(scale);BufferedImage image=render(p);ok(dark(image,345,172,31,30)>20&&dark(image,345,210,31,30)>20,"both binary rows painted at type scale "+scale);}
        p.setTypeScale(1);p.clearHardwareView();m.switchCalculatorProfile(CalculatorProfile.ES);p.refreshProfile();m.setInput("2+3");m.evaluate();ok(dark(render(p),340,208,38,31)>10,"ES original result right-aligned");
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);p.refreshProfile();m.setInput("2+3");m.evaluate();ok(dark(render(p),38,165,35,35)>10,"Advanced result policy unchanged");
        System.out.println("PASS: "+n+" HF10 rendered geometry assertions");
    }
    public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(HF10RenderedGeometryTest::run);}
}
