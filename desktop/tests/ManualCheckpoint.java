package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import javax.swing.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.row;

public class ManualCheckpoint {
 static int bad;
 static void observed(String id,boolean yes,String details){if(!yes)bad++;System.out.println((yes?"PASS ":"GAP ")+id+" "+details);}
 static void settings(){
   SwingLauncher a=SwingLauncher.offscreen(new DesktopModel());
   size(a,1000,720);select(a,CalculatorProfile.CW);
   observed("CW-QR-DEFAULT",a.model().cwQrVersion()==11,"fresh QR version "+a.model().cwQrVersion());
   cap(a,"SETTINGS");row(a,1);row(a,1);row(a,1);cap(a,"AC");
   observed("CW-APO-SET",a.model().autoPowerOffMinutes()==60,"60 min via physical settings");
   cap(a,"SETTINGS");row(a,1);row(a,0);cap(a,"RIGHT","RIGHT","OK","AC");
   cap(a,"2","+","3","EXE");a.model().storeVariable("A",Complex.real(17));
   cap(a,"SETTINGS");row(a,2);row(a,0);row(a,1);
   observed("CW-APO-RESET",a.model().autoPowerOffMinutes()==60,"Settings & Data -> APO "+a.model().autoPowerOffMinutes());
   observed("CW-CONTRAST-RESET",a.model().cwContrast()==6,"Settings & Data -> contrast "+a.model().cwContrast());
   observed("CW-ANS-RESET",a.model().answer().re==5,"Settings & Data -> original Ans "+a.model().answer().re);
   observed("CW-VAR-RESET",a.model().variable("A").re==17,"Settings & Data -> original A "+a.model().variable("A").re);
 }
 static BufferedImage paint(SwingLauncher a){
   var im=new BufferedImage(1000,720,BufferedImage.TYPE_INT_ARGB);
   var g=im.createGraphics();a.studioRoot().paint(g);g.dispose();return im;
 }
 static void radio(Path output)throws Exception{
   var a=SwingLauncher.offscreen(new DesktopModel());size(a,1000,720);select(a,CalculatorProfile.CW);
   cap(a,"SETTINGS");row(a,1);row(a,2);
   var before=paint(a);
   cap(a,"BACK","AC","SETTINGS");row(a,1);row(a,2);row(a,1); // Small
   cap(a,"AC","SETTINGS");row(a,1);row(a,2);
   var after=paint(a);
   long delta=0;for(int y=0;y<720;y++)for(int x=0;x<1000;x++)if(before.getRGB(x,y)!=after.getRGB(x,y))delta++;
   observed("CW-ACTIVE-RADIO",a.model().smallLineFont()&&delta>0,"after changing Normal->Small, reopened LCD pixel delta "+delta);
   javax.imageio.ImageIO.write(before,"png",output.resolve("normal-option-reopened.png").toFile());
   javax.imageio.ImageIO.write(after,"png",output.resolve("small-option-reopened.png").toFile());
 }
 static void idle(){
   var a=SwingLauncher.offscreen(new DesktopModel());size(a,895,442);
   for(var p:new CalculatorProfile[]{CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D}){
     select(a,p);var q=a.commercialFace();q.press("8");q.press("M+");
     String before=q.lcdText();q.expireIdle();String after=q.lcdText();
     observed(p+"-APO",!before.isEmpty()&&after.isEmpty(),"before ["+before+"] after ["+after+"]");
     q.press("AC");q.press("MRC");
     observed(p+"-MEMORY-ON-WAKE",q.calculator().value().intValue()==8,"recall "+q.lcdText());
   }
 }
 static void stats(){
   for(boolean cw:new boolean[]{true,false}){
     var t=new StatisticsTable(cw,true,false);
     for(int i=0;i<5;i++){t.set(i,0,100000000+i);t.set(i,1,3+2*i+i*i);}
     for(int i=0;i<5;i++){
       double y=t.estimateY("QUADRATIC",100000000+i),ref=3+2*i+i*i;
       observed((cw?"CW":"ES")+"-SHIFTED-QUAD",Math.abs(y-ref)<1e-8,"x="+(100000000+i)+" expected="+ref+" observed="+y);
     }
     try{
       double[] roots=t.estimateX("QUADRATIC",11);
       observed((cw?"CW":"ES")+"-SHIFTED-INV",roots.length==2&&Math.abs(roots[0]-99999996)<1e-6&&Math.abs(roots[1]-100000002)<1e-6,"y=11 roots "+java.util.Arrays.toString(roots));
     }catch(RuntimeException e){observed((cw?"CW":"ES")+"-SHIFTED-INV",false,e.toString());}
   }
 }
 public static void main(String[] args)throws Exception{
   Path p=Files.createDirectories(Path.of(args[0]));
   System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-manual-check").toString());
   SwingUtilities.invokeAndWait(()->{try{settings();radio(p);idle();stats();}catch(Exception e){throw new RuntimeException(e);}});
   System.out.println("Gaps: "+bad);System.exit(bad==0?0:1);
 }
}
