package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ResolutionAudit.*;

public class CompactKeyAudit {
 static void keys(Component c, java.util.List<AbstractButton> out) {
  if(c instanceof AbstractButton b && b.getName()!=null && b.getName().startsWith("arcmath.business.key."))out.add(b);
  if(c instanceof Container t)for(Component x:t.getComponents())keys(x,out);
 }
 static void run(int w,int h,boolean immersive){
  var a=SwingLauncher.offscreen(new DesktopModel());size(a,w,h);a.setApkView(immersive);layout(a.studioRoot());
  for(var p:new CalculatorProfile[]{CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D}){
   select(a,p);size(a,w,h);
   var q=a.commercialFace();var rows=new ArrayList<AbstractButton>();keys(q,rows);
   var missing=new ArrayList<String>();int min=Integer.MAX_VALUE;
   for(var b:rows){var r=visible(b);if(r.isEmpty()||frac(b)<.95)missing.add(b.getName().substring(21));min=Math.min(min,r.isEmpty()?0:Math.min(r.width,r.height));}
   boolean pass=false;
   try{for(String k:new String[]{"AC","7","2","÷","2","=","▲"})clickButton(find(q,"arcmath.business.key."+k,null));pass=q.calculator().value().intValue()==36&&q.calculator().reviewIndex()>=0;}catch(IllegalArgumentException e){}
   System.out.printf("%dx%d,%s,%s,%d,%d,%s,%s%n",w,h,immersive,p,rows.size(),min,pass,String.join(" ",missing));
  }
  select(a,CalculatorProfile.ENHANCED);size(a,w,h);
  var g=a.graphWorkbench();Rectangle r=visible(g);var plot=find(g,null,"Plot curve");Rectangle q=visible(plot);
  System.out.printf("%dx%d,%s,ADVANCED,graphPanel=%dx%d,plotButton=%dx%d%n",w,h,immersive,r.width,r.height,q.width,q.height);
 }
 public static void main(String[] args)throws Exception{
 System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-compact-key-audit").toString());
 System.out.println("client,immersive,profile,total keys,min visible key side,72/2 and review,clipped or missing");
 SwingUtilities.invokeAndWait(()->{for(int[] x:new int[][]{{520,550},{520,590},{640,590},{764,379},{895,442},{944,462},{1077,537},{1200,510},{1264,644}}) for(boolean b:new boolean[]{false,true}) run(x[0],x[1],b);});System.exit(0);
 }
}
