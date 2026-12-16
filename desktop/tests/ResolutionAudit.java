package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;

public class ResolutionAudit {
 record C(String name,int w,int h,double dpi,boolean save){}
 static C[] cases={
  new C("min",520,590,1,true),new C("compact",540,590,1,false),new C("narrow-tall",610,860,1,true),new C("short-wide",1200,510,1,true),
  new C("laptop-720p-100",1264,642,1,false),new C("laptop-768p-125",1077,537,1.25,true),new C("laptop-768p-150",895,442,1.5,true),new C("laptop-768p-175",764,379,1.75,true),
  new C("fullhd-100",1888,1002,1,false),new C("fullhd-125",1510,786,1.25,false),new C("fullhd-150",1264,644,1.5,true),
  new C("fullhd-175",1081,541,1.75,false),new C("fullhd-200",944,462,2,true),
  new C("qhd-150",1680,884,1.5,false),new C("4k-200",1904,1002,2,true),new C("4k-250",1518,786,2.5,false)};
 static Path shots;
 static Method profileChooser;
 static String[] tabs={"CW","ES","DJ_120D","MJ_12D","ENHANCED"};
 static Rectangle visible(Component b){
  if(b==null||!b.isVisible())return new Rectangle();
  Rectangle q=new Rectangle(0,0,b.getWidth(),b.getHeight());
  Component node=b;
  while(node.getParent()!=null){
    q.translate(node.getX(),node.getY());node=node.getParent();
    if(!node.isVisible())return new Rectangle();
    q=q.intersection(new Rectangle(0,0,node.getWidth(),node.getHeight()));
    if(q.isEmpty())return new Rectangle();
  } return q;
 }
 static double frac(Component b){if(b==null||b.getWidth()<=0||b.getHeight()<=0)return 0;Rectangle v=visible(b);return v.width*(double)v.height/(b.getWidth()*(double)b.getHeight());}
 static boolean keyFits(PhysicalFacePanel f,String key){
  var k=f.physicalKeys().stream().filter(z->z.action.equals(key)).findFirst().orElseThrow();var z=f.faceTransform();
  Point a=z.componentPoint(k.x,k.y),b=z.componentPoint(k.x+k.w,k.y+k.h);
  return a.x>=0&&a.y>=0&&b.x<=f.getWidth()&&b.y<=f.getHeight();
 }
 static double keySize(PhysicalFacePanel f,String key){
  var k=f.physicalKeys().stream().filter(z->z.action.equals(key)).findFirst().orElseThrow();
  return Math.min(k.w*f.faceTransform().scale(),k.h*f.faceTransform().scaleY());
 }
 static void clickButton(AbstractButton b){
  if(b==null||frac(b)<.95)throw new IllegalArgumentException("clipped or missing control");
  int x=b.getWidth()/2,y=b.getHeight()/2;
  long t=System.currentTimeMillis();
  b.dispatchEvent(new MouseEvent(b,MouseEvent.MOUSE_PRESSED,t,MouseEvent.BUTTON1_DOWN_MASK,x,y,1,false,MouseEvent.BUTTON1));
  b.dispatchEvent(new MouseEvent(b,MouseEvent.MOUSE_RELEASED,t+30,0,x,y,1,false,MouseEvent.BUTTON1));
 }
 static BufferedImage render(SwingLauncher a,C c){
  layout(a.studioRoot());
  var im=new BufferedImage((int)Math.ceil(c.w*c.dpi),(int)Math.ceil(c.h*c.dpi),BufferedImage.TYPE_INT_RGB);
  var g=im.createGraphics();g.scale(c.dpi,c.dpi);a.studioRoot().paint(g);g.dispose();return im;
 }
 static void shot(SwingLauncher a,C c,String suffix)throws Exception{ImageIO.write(render(a,c),"png",shots.resolve(c.name+"-"+suffix+".png").toFile());}
 static String readableTabs(SwingLauncher a){
  StringBuilder b=new StringBuilder();
  for(String p:tabs){
    var t=find(a.studioRoot(),"arcmath.profile."+p,null);
    if(t==null||!t.isVisible())continue;
    int text=t.getFontMetrics(t.getFont()).stringWidth(t.getText());
    if(text+6>t.getWidth())b.append(p).append(';');
  }return b.toString();
 }
 static void chooser(SwingLauncher a,C c)throws Exception{
  profileChooser.invoke(a);layout(a.studioRoot());
  var overlay=a.studioRoot().getGlassPane();
  StringBuilder cards=new StringBuilder();int visibleCards=0,full=0;
  for(var p:CalculatorProfile.values()){
    var b=lookup(overlay,p.name());
    if(b!=null){double f=frac(b);if(f>.05)visibleCards++;if(f>=.95)full++;cards.append(p).append('=').append(String.format(Locale.ROOT,"%.2f",f)).append(';');}
  }
  System.out.println("CHOOSER,"+c.name+","+visibleCards+","+full+","+cards);
  if(c.save&&(c.h<=590||c.name.equals("narrow-tall")))shot(a,c,"startup");
  overlay.setVisible(false);
 }
 static AbstractButton lookup(Component c,String p){
  if(c instanceof AbstractButton b&&p.equals(b.getClientProperty("novacalc.profile")))return b;
  if(c instanceof Container root)for(Component child:root.getComponents()){var b=lookup(child,p);if(b!=null)return b;}
  return null;
 }
 static void scenario(C c)throws Exception {
  var a=SwingLauncher.offscreen(new DesktopModel());size(a,c.w,c.h);
  chooser(a,c);
  for(var p:StudioShell.PROFILES){
   try {
    select(a,p);size(a,c.w,c.h);boolean key=true,workflow=false;double logical,physical,majorVis=1.0,caseRatio=0;int modeRoutes=0,modeExpected=0;
    String counters=readableTabs(a);
    if(p==CalculatorProfile.CW||p==CalculatorProfile.ES){
     var f=a.physicalFace();boolean cw=p==CalculatorProfile.CW;
     for(var k:f.physicalKeys())if(!keyFits(f,k.action))key=false;
     logical=keySize(f,"7");physical=logical*c.dpi;
     caseRatio=859.0/408;
     String[] all=a.model().modes();modeExpected=all.length;
     for(int i=0;i<all.length;i++){
        cap(a,cw?"HOME":"MODE");
        if(cw){for(int n=0;n<i/6;n++)cap(a,"PAGE_DOWN");click(f,94+116*(i%3),147+64*(i%6/3));}
        else click(f,(i%2==0?97:264),120+30*(i/2));
        if(all[i].equals(a.model().mode()))modeRoutes++;
     }
     mode(a,0);cap(a,"AC","1","2","×","3",cw?"EXE":"=");
     workflow=Math.abs(a.model().answer().re-36)<1e-10;
     if(c.save&&cw){shot(a,c,"cw-default");f.setTypeScale(1.4f);shot(a,c,"cw-large-lcd");f.setTypeScale(1f);}
    }else if(p==CalculatorProfile.DJ_120D||p==CalculatorProfile.MJ_12D){
      var q=a.commercialFace();var digit=find(q,"arcmath.business.key.7",null);
      logical=Math.min(digit.getWidth(),digit.getHeight());physical=logical*c.dpi;
      caseRatio=q.caseSize().height/(double)q.caseSize().width;
      for(String k:new String[]{"AC","1","2","÷","2","=","▲"}){
        var b=find(q,"arcmath.business.key."+k,null);
        majorVis=Math.min(majorVis,frac(b));if(frac(b)<.95){key=false;continue;}clickButton(b);
      }
      workflow=q.calculator().value().intValue()==6&&q.calculator().reviewIndex()>=0;
      if(c.save&&p==CalculatorProfile.DJ_120D)shot(a,c,"dj");
    }else{
      var f=a.physicalFace();var g=a.graphWorkbench();var plot=find(g,null,"Plot curve");
      majorVis=frac(plot);logical=keySize(f,"7");physical=logical*c.dpi;key=keyFits(f,"7");
      click(f,97,161);cap(a,"AC","x","x²");
      if(majorVis>=.95&&plot.getHeight()>0){clickButton(plot);workflow=g.workspace().plotCount()==1;}
      if(c.save)shot(a,c,"advanced");
    }
    System.out.printf(Locale.ROOT,"CASE,%s,%dx%d,%.2f,%s,%s,%s,%.1f,%.1f,%.3f,%d,%d,%s,%.3f%n",c.name,c.w,c.h,c.dpi,p,workflow,key,logical,physical,majorVis,modeRoutes,modeExpected,counters,caseRatio);
   }catch(Throwable t){System.out.println("HARNESS,"+c.name+","+p+","+t);}
  }
 }
 static long samePixels(BufferedImage a,BufferedImage b,Rectangle bounds){
   long diff=0; for(int y=bounds.y;y<bounds.y+bounds.height;y++)for(int x=bounds.x;x<bounds.x+bounds.width;x++)if(a.getRGB(x,y)!=b.getRGB(x,y))diff++;
   return diff;
 }
 static Rectangle lcd(SwingLauncher a){
   var f=a.physicalFace();var z=f.faceTransform();
   Point top=SwingUtilities.convertPoint(f,z.componentPoint(32,108),a.studioRoot());
   Point bot=SwingUtilities.convertPoint(f,z.componentPoint(380,251),a.studioRoot());
   return new Rectangle(top.x,top.y,bot.x-top.x,bot.y-top.y);
 }
 static void extra()throws Exception{
   C c=new C("settings",1040,720,1,true);var a=SwingLauncher.offscreen(new DesktopModel());
   size(a,c.w,c.h);select(a,CalculatorProfile.CW);cap(a,"4","2","EXE");
   var f=a.physicalFace();f.setTypeScale(.85f);BufferedImage small=render(a,c);f.setTypeScale(1.4f);BufferedImage big=render(a,c);
   System.out.println("FONT,ordinary number,different pixels="+samePixels(small,big,lcd(a)));
   ImageIO.write(small,"png",shots.resolve("settings-scalar-85.png").toFile());ImageIO.write(big,"png",shots.resolve("settings-scalar-140.png").toFile());
   cap(a,"AC","3","÷","7","EXE");f.setTypeScale(.85f);small=render(a,c);f.setTypeScale(1.4f);big=render(a,c);
   System.out.println("FONT,stacked fraction,different pixels="+samePixels(small,big,lcd(a)));
   ImageIO.write(small,"png",shots.resolve("settings-fraction-85.png").toFile());ImageIO.write(big,"png",shots.resolve("settings-fraction-140.png").toFile());
   f.setTypeScale(1f);a.model().selectInputOutput(2);
   for(int i=1;i<=6;i++){cap(a,"AC",Integer.toString(i),"EXE");}
   cap(a,"UP","UP");a.model().setSmallLineFont(false);BufferedImage normal=render(a,c);
   a.model().setSmallLineFont(true);BufferedImage multiline=render(a,c);
   System.out.println("MULTILINE,Linear I/O after six results and replay,setting="+a.model().smallLineFont()+",different pixels="+samePixels(normal,multiline,lcd(a)));
   ImageIO.write(normal,"png",shots.resolve("settings-multiline-normal.png").toFile());ImageIO.write(multiline,"png",shots.resolve("settings-multiline-small.png").toFile());
   cap(a,"SETTINGS");row(a,1);row(a,0);shot(a,c,"hardware-contrast");
   cap(a,"BACK","BACK");f.setTypeScale(1.4f);select(a,CalculatorProfile.ES);select(a,CalculatorProfile.CW);
   System.out.println("FONT-RESET,1.40 after CW to ES to CW="+f.typeScale());
   C d=new C("immersive-short",895,442,1.5,true);
   size(a,d.w,d.h);var z=f.faceTransform();a.setApkView(true);layout(a.studioRoot());
   System.out.printf(Locale.ROOT,"IMMERSIVE,895x442,face-scale-normal=%.3f,face-scale-immersive=%.3f%n",z.scale(),f.faceTransform().scale());
   cap(a,"AC","2","+","3","EXE");System.out.println("IMMERSIVE result="+a.model().fullResult());shot(a,d,"cw");
 }
 public static void main(String[] args)throws Exception{
  shots=Files.createDirectories(Path.of(args[0]));
  System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-qa-resize").toString());
  profileChooser=SwingLauncher.class.getDeclaredMethod("profileChooser");profileChooser.setAccessible(true);
  SwingUtilities.invokeAndWait(()->{
    for(C c:cases)try{scenario(c);}catch(Throwable t){System.out.println("HARNESS-CASE,"+c.name+","+t);}
    try{extra();}catch(Throwable t){t.printStackTrace(System.out);}
  });
  System.exit(0);
 }
}
