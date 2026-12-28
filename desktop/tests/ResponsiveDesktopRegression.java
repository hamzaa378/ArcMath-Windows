package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import java.awt.*;
import java.nio.file.*;
import javax.swing.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ResolutionAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.row;
public class ResponsiveDesktopRegression {
 static void commercial(SwingLauncher app,CalculatorProfile p,int w,int h) {
  select(app,p);size(app,w,h);
  var q=app.commercialFace();
  for(boolean tape:new boolean[]{false,true}){
   q.setTapeVisible(tape);layout(app.studioRoot());
   var all=new java.util.ArrayList<AbstractButton>();CompactKeyAudit.keys(q,all);
   ok(all.size()==(p==CalculatorProfile.DJ_120D?35:33),"all physical business buttons");
   for(var b:all)ok(frac(b)==1.0&&b.getHeight()>=6,b.getName()+" "+w+"×"+h+" tape="+tape+" "+b.getBounds());
   for(String k:new String[]{"AC","GT","GT","AC","7","2","÷","2","=","▲"})clickButton(find(q,"arcmath.business.key."+k,null));
   ok(q.calculator().value().intValue()==36&&q.calculator().reviewIndex()>=0,"72÷2 and review");
   for(String k:new String[]{"AC","GT","GT","AC","9","9","9","9","9","9","9","9","9","9","9","9","="})clickButton(find(q,"arcmath.business.key."+k,null));
   layout(app.studioRoot());
   ok(!q.calculator().error()&&q.calculator().value().compareTo(new java.math.BigDecimal("999999999999"))==0&&q.lcdText().contains("999"),"long value updates LCD with tape="+tape);
  }
  q.setTapeVisible(false);
 }
 static JScrollPane scroll(Component root,String name){
  if(root instanceof JScrollPane s&&(name==null||name.equals(s.getName())))return s;
  if(root instanceof Container p)for(Component child:p.getComponents()){var res=scroll(child,name);if(res!=null)return res;}
  return null;
 }
 static void app() throws Exception {
  var app=SwingLauncher.offscreen(new DesktopModel());
  for(int[] t:new int[][]{{764,379},{895,442},{944,462},{1077,537},{520,550},{1264,644}}){
   for(var p:new CalculatorProfile[]{CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D})commercial(app,p,t[0],t[1]);
  }
  size(app,764,379);
  var chooser=SwingLauncher.class.getDeclaredMethod("profileChooser");
  chooser.setAccessible(true);chooser.invoke(app);layout(app.studioRoot());
  var glass=app.studioRoot().getGlassPane();
  var c=scroll(glass,"arcmath.profile.scroll");ok(c!=null&&c.getVerticalScrollBar().isVisible(),"chooser has a real scrolling viewport");
  var first=lookup(glass,"ES");ok(frac(first)==1,"first card fits before scroll");
  var last=lookup(glass,"MJ_12D");last.scrollRectToVisible(new Rectangle(0,0,last.getWidth(),last.getHeight()));
  layout(app.studioRoot());ok(frac(last)==1,"last card fits after scroll");clickButton(last);
  ok(app.selectedProfile()==CalculatorProfile.MJ_12D,"last card is clickable");
  select(app,CalculatorProfile.ENHANCED);button(app.graphWorkbench(),null,"HOME");layout(app.studioRoot());
  glass=app.studioRoot().getGlassPane();
  var advanced=scroll(glass,null);ok(advanced!=null&&advanced.getVerticalScrollBar().isVisible(),"Advanced dashboard scrolls");
  var bottom=StudioHardwareUseTest.findTile(glass,"DIAGNOSTIC");
  bottom.scrollRectToVisible(new Rectangle(0,0,bottom.getWidth(),bottom.getHeight()));layout(app.studioRoot());
  ok(frac(bottom)==1&&bottom.getHeight()>=40,"last Advanced tile remains readable and clickable");
  glass.setVisible(false);
  for(int width:new int[]{440,520,610,790,940,1200}){
   size(app,width,590);ok(readableTabs(app).isEmpty(),"tab labels fit at "+width);
  }
  ok(StudioShell.PROFILE_DIGITS[0]==2&&StudioShell.PROFILE_DIGITS[1]==1&&StudioShell.PROFILE_DIGITS[4]==3,"tabs agree with shortcuts");
  var fit=SwingLauncher.fitWindow(new Dimension(680,620),new Dimension(895,442));
  ok(fit.equals(new Dimension(680,442)),"window size bounded by monitor work area");
  select(app,CalculatorProfile.CW);size(app,1040,720);var f=app.physicalFace();
  var spec=new C("test",1040,720,1,false);
  cap(app,"AC","3","÷","7","EXE");
  f.setTypeScale(.85f);var small=render(app,spec);
  f.setTypeScale(1.4f);var large=render(app,spec);
  ok(samePixels(small,large,lcd(app))>50,"stacked fraction scales");
  select(app,CalculatorProfile.ES);select(app,CalculatorProfile.CW);
  ok(f.typeScale()==1.4f,"physical profile switch retains font size");
  for(int io:new int[]{2,3}){
   app.model().selectInputOutput(io);
   for(int i=1;i<=6;i++)cap(app,"AC",Integer.toString(i),"EXE");
   cap(app,"UP","UP");
   app.model().setSmallLineFont(false);small=render(app,spec);ok(f.linearRowCapacity()==4,"normal linear capacity");
   app.model().setSmallLineFont(true);large=render(app,spec);ok(f.linearRowCapacity()==6,"small linear capacity");
   ok(samePixels(small,large,lcd(app))>50,"linear font setting changes rendered LCD");
   ok(app.model().previousLinearPairs(2).size()==2,"two older pairs available");
  }
  cap(app,"SETTINGS");row(app,1);row(app,0);
  ok("CW • Contrast".equals(f.overlayTitle()),"real contrast adjustment screen");
  small=render(app,spec);cap(app,"RIGHT","RIGHT");large=render(app,spec);
  ok(app.model().cwContrast()==6&&samePixels(small,large,lcd(app))>500,"contrast preview updates rendered LCD");
  cap(app,"OK");ok("CW • System Settings".equals(f.overlayTitle()),"confirm returns to System Settings");
 }
 public static void main(String[] args)throws Exception {
  System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-responsive-test").toString());
  SwingUtilities.invokeAndWait(()->{try{app();}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS responsive release: "+StudioHardwareUseTest.checks+" assertions");System.exit(0);
 }
}
