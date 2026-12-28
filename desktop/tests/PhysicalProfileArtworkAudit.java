package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
/** Compare original model-specific color and button categories to front-view
 * references, not exact photographic pixels. Paint the actual production UI. */
public class PhysicalProfileArtworkAudit {
 static Color sample(PhysicalFacePanel p,String key,double dx,double dy){
  var k=p.physicalKeys().stream().filter(item->item.action.equals(key)).findFirst().orElseThrow();
  var pos=p.faceTransform().componentPoint(k.x+k.w/2.+dx,k.y+k.h/2.+dy);
  BufferedImage b=HF10RenderedGeometryTest.render(p);return new Color(b.getRGB(pos.x,pos.y));
 }
 static Color businessColor(AbstractButton key){
  BufferedImage b=new BufferedImage(key.getWidth(),key.getHeight(),BufferedImage.TYPE_INT_RGB);
  Graphics2D g=b.createGraphics();key.paint(g);g.dispose();
  return new Color(b.getRGB(key.getWidth()/2,key.getHeight()/4));
 }
 static void run(Path shots)throws Exception{
  test("CW dark ON, neutral EXE and pale gold SHIFT, individual cursor keys",()->{
   var a=fresh(CalculatorProfile.CW);size(a,1100,1000);var p=a.physicalFace();
   Color on=sample(p,"ON",9,-5),exe=sample(p,"EXE",13,-9),shift=sample(p,"SHIFT",10,-8);
   demand(Math.abs(on.getRed()-on.getBlue())<18,"ON is not neutral");demand(Math.abs(exe.getRed()-exe.getBlue())<18,"EXE is not neutral");
   demand(shift.getRed()>130&&shift.getGreen()>110&&shift.getRed()>shift.getBlue()+25,"SHIFT is not pale gold");
   cap(a,"HOME");for(String k:new String[]{"UP","DOWN","LEFT","RIGHT","OK"}){demand(p.getToolTipText(new java.awt.event.MouseEvent(p,0,0,0,p.faceTransform().componentPoint(216,317).x,p.faceTransform().componentPoint(216,317).y,0,false))!=null,"cursor accessibility");}
   paintNamed(a,shots,"CW-production-profile-home");
   cap(a,"BACK");paintNamed(a,shots,"CW-production-profile-calc");
  });
  test("ES metallic top controls, green DEL/AC, gray equals; center is not an invented key",()->{
   var a=fresh(CalculatorProfile.ES);size(a,1100,1000);var p=a.physicalFace();
   Color metal=sample(p,"SHIFT",10,-7),del=sample(p,"DEL",13,-9),ac=sample(p,"AC",13,-9),eq=sample(p,"=",13,-9);
   demand(metal.getRed()>120&&Math.abs(metal.getRed()-metal.getBlue())<30,"SHIFT is not silver");
   demand(del.getGreen()>del.getRed()&&del.getGreen()>del.getBlue()+30,"DEL is not green");demand(ac.getGreen()>ac.getRed()&&ac.getGreen()>ac.getBlue()+30,"AC is not green");
   demand(Math.abs(eq.getRed()-eq.getBlue())<35,"equals is not neutral");
   cap(a,"2","+","3");click(p,216,317);demand(!a.model().showingResult(),"ES cursor center executed");
   cap(a,"=");equalsText("5",a.model().fullResult());paintNamed(a,shots,"ES-production-profile");
  });
  test("DJ pink C, neutral dark AC; white DISP and light numeric caps",()->{
   var a=fresh(CalculatorProfile.DJ_120D);size(a,1100,900);var panel=a.commercialFace();
   Color c=businessColor(find(panel,"arcmath.business.key.C",null)),ac=businessColor(find(panel,"arcmath.business.key.AC",null)),digit=businessColor(find(panel,"arcmath.business.key.7",null)),disp=businessColor(find(panel,"arcmath.business.key.DISP",null));
   demand(c.getRed()>c.getGreen()+25&&c.getRed()>c.getBlue()+18,"C not rose "+c);
   demand(Math.abs(ac.getRed()-ac.getBlue())<18,"AC not neutral");demand(digit.getRed()>ac.getRed()+25,"numeric not contrasting");demand(disp.getRed()>170,"DISP not light");
   paintNamed(a,shots,"DJ-production-profile");
  });
  test("MJ purple C/AC, neutral operators and white DISP",()->{
   var a=fresh(CalculatorProfile.MJ_12D);size(a,1100,900);var panel=a.commercialFace();
   for(String k:new String[]{"C","AC"}){Color c=businessColor(find(panel,"arcmath.business.key."+k,null));
    demand(c.getRed()>c.getGreen()+25&&c.getBlue()>c.getGreen()+20,"clear key not purple "+c);}
   Color add=businessColor(find(panel,"arcmath.business.key.+",null));demand(Math.abs(add.getRed()-add.getBlue())<20,"add not neutral");
   paintNamed(a,shots,"MJ-production-profile");
  });
  test("Physical cursor centers and gaps dispatch only painted controls at 100–150%",()->{
   for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    DesktopModel m=new DesktopModel();m.switchCalculatorProfile(profile);
    ArrayList<String> action=new ArrayList<>();PhysicalFacePanel p=new PhysicalFacePanel(m,action::add);p.setStudioSkin(true);
    for(int w:new int[]{420,525,630}){
     p.setSize(w,Math.round(w*875f/420));action.clear();
     int[][] coords={{216,283},{177,317},{254,317},{216,348},{216,317}};
     String[] expected={"UP","LEFT","RIGHT","DOWN","OK"};
     for(int i=0;i<coords.length;i++){click(p,coords[i][0],coords[i][1]);if(i<4||profile==CalculatorProfile.CW)demand(action.remove(0).equals(expected[i]),"wrong key "+profile+" "+i);else demand(action.isEmpty(),"ES OK not on device");}
     click(p,197,300);demand(action.isEmpty(),"gap dispatched "+profile);
    }
   }
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});
 System.out.println("PROFILE ART "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
