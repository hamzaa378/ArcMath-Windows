package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import static com.novacalc.desktop.ResolutionAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
/** A viewport must not let a face's LCD clipping override paint outside the
 * window's scroll region, even with the synthetic scale transform. */
public final class TouchPaintClipAudit {
 static int checks;
 static void verify(SwingLauncher a,int w,int h,double scale){
    size(a,w,h);var vp=a.touchViewport().scrollPane().getViewport();
    Point p=SwingUtilities.convertPoint(vp,0,0,a.studioRoot());
    Rectangle content=new Rectangle((int)Math.floor(p.x*scale),(int)Math.floor(p.y*scale),
        (int)Math.ceil(vp.getWidth()*scale),(int)Math.ceil(vp.getHeight()*scale));
    var viewSize=vp.getViewSize();var extent=vp.getExtentSize();
    vp.setViewPosition(new Point(0,0));BufferedImage first=render(a,new C("clip",w,h,scale,false));
    vp.setViewPosition(new Point(Math.max(0,viewSize.width-extent.width),Math.max(0,viewSize.height-extent.height)));
    BufferedImage last=render(a,new C("clip",w,h,scale,false));
    // Compare outside the viewport, allowing a few pixels for scroll thumb
    // painting. Toolbar and menu/status bands must never change with scrolling.
    int mismatch=0,pixels=0;
    for(int y=0;y<first.getHeight();y++)if(y<content.y-3||y>=content.y+content.height+(int)(32*scale)+3){
       for(int x=0;x<first.getWidth();x++){pixels++;if(first.getRGB(x,y)!=last.getRGB(x,y))mismatch++;}
    }
    if(mismatch!=0)throw new AssertionError("painting outside scroll region "+mismatch+"/"+pixels);
    checks++;System.out.printf("%dx%d %.2f %s: %d outside pixels identical%n",w,h,scale,a.selectedProfile(),pixels);
 }
 public static void main(String[]args)throws Exception{
   System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-paint-clip").toString());
   SwingUtilities.invokeAndWait(()->{
     for(CalculatorProfile p:StudioShell.PROFILES){
        var a=SwingLauncher.offscreen(new DesktopModel());size(a,764,379);select(a,p);a.setLargeKeys(true);
        verify(a,764,379,1.75);verify(a,379,764,1.75);
     }
   });System.out.println("TOUCH CLIP "+checks+"/10");System.exit(0);
 }
}
