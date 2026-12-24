package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import static com.novacalc.desktop.ResolutionAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public class TouchLargeKeyAudit {
 static int pass,fail,accessible;
 static void require(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static Rectangle target(PhysicalFacePanel f,PhysicalFacePanel.PhysicalKey k){
    var t=f.faceTransform();Point a=t.componentPoint(k.x,k.y),b=t.componentPoint(k.x+k.w,k.y+k.h);
    return new Rectangle(a.x,a.y,b.x-a.x,b.y-a.y);
 }
 static void reveal(SwingLauncher a,JComponent c,Rectangle r){
    c.scrollRectToVisible(r);
    var vp=a.touchViewport().scrollPane().getViewport();
    Rectangle v=SwingUtilities.convertRectangle(c,r,vp);
    require(new Rectangle(0,0,vp.getWidth(),vp.getHeight()).contains(v),"target not wholly visible after scroll "+v+" viewport "+vp.getSize());
 }
 static double allTargets(SwingLauncher a){
    double min=Double.POSITIVE_INFINITY;
    if(a.isCommercialProfile()){
      var keys=new java.util.ArrayList<AbstractButton>();CompactKeyAudit.keys(a.commercialFace(),keys);
      for(var k:keys){reveal(a,k,new Rectangle(0,0,k.getWidth(),k.getHeight()));require(frac(k)>.99,"commercial clipped");min=Math.min(min,Math.min(k.getWidth(),k.getHeight()));accessible++;}
    }else{
      var f=a.physicalFace();
      for(var k:f.physicalKeys()){Rectangle r=target(f,k);reveal(a,f,r);min=Math.min(min,Math.min(r.width,r.height));accessible++;}
    }
    require(min>=32,"touch targets below 32 logical px: "+min);
    return min;
 }
 static void key(SwingLauncher a,String k){
    if(a.isCommercialProfile()){
      var b=find(a.commercialFace(),"arcmath.business.key."+k,null);
      reveal(a,b,new Rectangle(0,0,b.getWidth(),b.getHeight()));clickButton(b);
    }else{
      var f=a.physicalFace();var pk=f.physicalKeys().stream().filter(x->x.action.equals(k)).findFirst().orElseThrow();
      reveal(a,f,target(f,pk));cap(a,k);
    }
 }
 static void clickLcd(SwingLauncher a,int x,int y){
   var f=a.physicalFace();var q=f.faceTransform().componentPoint(x,y);
   reveal(a,f,new Rectangle(q.x-2,q.y-2,4,4));click(f,x,y);
 }
 static void nav(SwingLauncher a,String label){clickButton(find(a.studioRoot(),"arcmath.touch."+label,null));}
 static void scenario(int w,int h,double scale,CalculatorProfile p,Path out)throws Exception{
   var a=SwingLauncher.offscreen(new DesktopModel());size(a,w,h);select(a,p);
   a.setLargeKeys(true);size(a,w,h);layout(a.studioRoot());
   require(a.isLargeKeys(),"large-key mode not active");
   double first=allTargets(a);nav(a,"lcd");
   if(p==CalculatorProfile.ENHANCED){
      clickLcd(a,97,161);key(a,"AC");key(a,"x");key(a,"x²");
   }else {key(a,"AC");key(a,"7");key(a,"2");key(a,"÷");}
   size(a,h,w);double second=allTargets(a);
   if(p==CalculatorProfile.ENHANCED){
      nav(a,"panels");var plot=find(a.graphWorkbench(),null,"Plot curve");
      reveal(a,plot,new Rectangle(0,0,plot.getWidth(),plot.getHeight()));clickButton(plot);
      require(a.graphWorkbench().workspace().plotCount()==1,"graph draft lost");
      nav(a,"lcd");
   }else {key(a,"2");key(a,p==CalculatorProfile.CW?"EXE":"=");
      require(p.isCommercial()?a.commercialFace().calculator().value().intValue()==36:a.model().answer().re==36,"rotated calculation state lost");
      nav(a,"keys");
   }
   if(out!=null&&w==764){
      javax.imageio.ImageIO.write(render(a,new C("large-portrait",h,w,scale,false)),"png",out.resolve("large-"+p+"-portrait.png").toFile());
      size(a,w,h);nav(a,"lcd");
      javax.imageio.ImageIO.write(render(a,new C("large-landscape",w,h,scale,false)),"png",out.resolve("large-"+p+"-landscape-lcd.png").toFile());
      nav(a,"keys");
      javax.imageio.ImageIO.write(render(a,new C("large-landscape",w,h,scale,false)),"png",out.resolve("large-"+p+"-landscape-keys.png").toFile());
   }
   size(a,w,h);nav(a,"fit");layout(a.studioRoot());
   require(!a.isLargeKeys(),"fit view could not be restored");
   require(p==CalculatorProfile.ENHANCED?a.graphWorkbench().workspace().plotCount()==1:p.isCommercial()?a.commercialFace().calculator().value().intValue()==36:a.model().answer().re==36,"view toggle lost state");
   System.out.printf(java.util.Locale.ROOT,"PASS,%dx%d,%.2f,%s,min_landscape=%.1f,min_portrait=%.1f%n",w,h,scale,p,first,second);
 }
 public static void main(String[] args)throws Exception{
   Path out=args.length>0?Files.createDirectories(Path.of(args[0])):null;
   System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-touch").toString());
   SwingUtilities.invokeAndWait(()->{
    int[][] sizes={{764,379},{895,442},{1077,537},{1264,644},{1518,786},{1888,1002}};
    double[] scales={1.75,1.5,1.25,1.5,2.5,1};
    for(int i=0;i<sizes.length;i++)for(var p:StudioShell.PROFILES){
       try{scenario(sizes[i][0],sizes[i][1],scales[i],p,out);pass++;}
       catch(Throwable e){fail++;System.out.println("FAIL,"+sizes[i][0]+","+p+","+e);}
    }
   });
   System.out.println("LARGE TOUCH "+pass+"/"+(pass+fail)+" workflows; "+accessible+" revealed targets");
   System.exit(fail==0?0:1);
 }
}
