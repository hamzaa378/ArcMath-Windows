package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.*;
import javax.swing.*;
import static com.novacalc.desktop.ResolutionAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;

/** Every actual physical cap rect and direction pad is exercised through
 * real Swing synthetic press/release at several sizes, without altering
 * calculator modes. Commercial buttons use the actual deepest-component
 * hit tree. This does not stand in for native OS touch hardware. */
public final class AllKeyTouchHitAudit {
 static int assertions,failed,scenarios;static double minimum=Double.POSITIVE_INFINITY;
 static void check(boolean ok,String details){assertions++;if(!ok){failed++;if(failed<=30)System.out.println("FAIL "+details);}}
 static void tap(PhysicalFacePanel f,double x,double y,double releaseX,double releaseY){
    Point p=f.faceTransform().componentPoint(x,y),q=f.faceTransform().componentPoint(releaseX,releaseY);long now=System.currentTimeMillis();
    f.dispatchEvent(new MouseEvent(f,MouseEvent.MOUSE_PRESSED,now,0,p.x,p.y,1,false,MouseEvent.BUTTON1));
    f.dispatchEvent(new MouseEvent(f,MouseEvent.MOUSE_RELEASED,now+300,0,q.x,q.y,1,false,MouseEvent.BUTTON1));
 }
 static void verify(PhysicalFacePanel f,ArrayList<String> actions,double x,double y,String expected,String context){
    actions.clear();tap(f,x,y,x,y);
    check(expected==null?actions.isEmpty():actions.equals(java.util.List.of(expected)),context+" "+x+","+y+" expected "+expected+" got "+actions);
 }
 static void scientific(SwingLauncher app,String context){
    PhysicalFacePanel original=app.physicalFace();var actions=new ArrayList<String>();
    var face=new PhysicalFacePanel(app.model(),actions::add);face.setStudioSkin(true);face.setSize(original.getSize());
    double[][] samples={{.5,.5},{.22,.22},{.78,.22},{.22,.78},{.78,.78}};
    for(var k:face.physicalKeys()){
      for(var s:samples)verify(face,actions,k.x+k.w*s[0],k.y+k.h*s[1],k.action,context+" "+k.action);
      minimum=Math.min(minimum,Math.min(k.w,k.h)*face.faceTransform().scale());
      actions.clear();tap(face,k.x+k.w*.5,k.y+k.h*.5,12,840);check(actions.isEmpty(),context+" drag outside "+k.action+" "+actions);
    }
    boolean cw=app.selectedProfile()==CalculatorProfile.CW,advanced=app.selectedProfile()==CalculatorProfile.ENHANCED;
    var pad=new double[][]{{216,283},{177,317},{216,317},{254,317},{216,348}};
    String[] directions={"UP","LEFT",cw||advanced?"OK":null,"RIGHT","DOWN"};
    for(int i=0;i<pad.length;i++)verify(face,actions,pad[i][0],pad[i][1],directions[i],context+" pad");
    verify(face,actions,10,845,null,context+" body margin");
 }
 static void business(SwingLauncher app,String context){
    var panel=app.commercialFace();var keys=new ArrayList<AbstractButton>();CompactKeyAudit.keys(panel,keys);
    double[][] samples={{.5,.5},{.22,.22},{.78,.22},{.22,.78},{.78,.78}};
    for(var key:keys){
      minimum=Math.min(minimum,Math.min(key.getWidth(),key.getHeight()));
      for(var s:samples){Point p=SwingUtilities.convertPoint(key,(int)(key.getWidth()*s[0]),(int)(key.getHeight()*s[1]),panel);
        Component hit=SwingUtilities.getDeepestComponentAt(panel,p.x,p.y);
        check(hit==key||hit!=null&&SwingUtilities.isDescendingFrom(hit,key),context+" button "+key.getName()+" hit "+(hit==null?"null":hit.getName()));
      }
    }
 }
 static void scenario(int w,int h,boolean large,CalculatorProfile p){
    SwingLauncher a=SwingLauncher.offscreen(new DesktopModel());size(a,w,h);select(a,p);a.setLargeKeys(large);size(a,w,h);
    for(int turn=0;turn<2;turn++){
      String label=p+" "+(turn==0?w+"x"+h:h+"x"+w)+(large?" large":" fit");
      if(p.isCommercial())business(a,label);else scientific(a,label);
      scenarios++;size(a,h,w);
    }
 }
 public static void main(String[] args)throws Exception{
   System.setProperty("arcmath.userDataDir",java.nio.file.Files.createTempDirectory("arcmath-all-key-hit").toString());
   SwingUtilities.invokeAndWait(()->{
     int[][] sizes={{764,379},{895,442},{1077,537},{1264,644},{1518,786},{1888,1002}};
     for(var dim:sizes)for(var p:StudioShell.PROFILES)for(boolean large:new boolean[]{false,true})scenario(dim[0],dim[1],large,p);
   });
   System.out.printf(Locale.ROOT,"ALL KEY HIT %d/%d assertions, %d view scenarios, minimum logical target %.1f%n",assertions-failed,assertions,scenarios,minimum);
   System.exit(failed==0?0:1);
 }
}
