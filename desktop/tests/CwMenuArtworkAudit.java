package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.HF10RenderedGeometryTest.*;
/** Reference: original CW Getting Started, Matrix Size and Vector Dimension illustrations. */
public class CwMenuArtworkAudit {
 static void run(Path output)throws Exception{
  DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);
  ArrayList<String> actions=new ArrayList<>();PhysicalFacePanel p=new PhysicalFacePanel(m,actions::add);p.setSize(420,875);
  p.setOverlay("CW • Settings",new String[]{"Calc Settings","System Settings","Reset","Get Started"},0,new boolean[]{true,true,true,true});
  BufferedImage menu=render(p);
  ok(dark(menu,40,82,340,19)==0,"full menu has no calculator status flags");
  ok(dark(menu,45,104,10,32)>100,"first menu highlight begins near upper LCD");
  ok(dark(menu,40,221,330,27)>50,"fourth item uses lower LCD");
  ok(dark(menu,363,152,13,15)>6,"solid submenu arrow");
  if(output!=null)ImageIO.write(menu,"png",output.resolve("CW-settings.png").toFile());
  String[] apps={"Calculate","Statistics","Distribution","Spreadsheet","Table","Equation","Inequality","Complex","Base-N","Matrix","Vector","Ratio","Math Box"};
  p.setOverlay("HOME",apps,0);p.setHomeGrid(true);
  BufferedImage home=render(p);
  ok(dark(home,40,82,340,19)==0,"HOME status area empty");
  ok(dark(home,40,103,8,65)>400,"HOME selection block");
  ok(dark(home,39,231,330,20)>30,"second row captions");
  for(int size:new int[]{420,525,630}){
   p.setSize(size,Math.round(size*875f/420));
   for(int i=0;i<6;i++){click(p,90+116*(i%3),121+75*(i/3));ok(actions.remove(0).equals("HOME_PICK:"+i),"home exact row/column "+i);}
  }
  p.setSize(420,875);if(output!=null)ImageIO.write(home,"png",output.resolve("CW-home.png").toFile());p.clearOverlay();
  String[] rows={"Rows :2","Columns :2","Confirm"};
  p.setHardwareView(new HardwareModeSession.View("MatA • MATRIX SIZE?",rows,0,0,"",null,true,new boolean[]{true,true,false},false));
  BufferedImage matrix=render(p);ok(dark(matrix,40,143,12,20)>100,"matrix size highlight");ok(dark(matrix,43,214,16,19)>50,"confirm icon");
  for(int i=0;i<3;i++){click(p,100,151+i*36);ok(actions.remove(0).equals("LCD_MENU_PICK:"+i),"matrix exact row");}
  if(output!=null)ImageIO.write(matrix,"png",output.resolve("CW-matrix-size.png").toFile());
  p.setHardwareView(new HardwareModeSession.View("VctA • Dimension?",new String[]{"Dimensions :2","Confirm"},0,0,"",null,true,new boolean[]{true,false},false));
  if(output!=null)ImageIO.write(render(p),"png",output.resolve("CW-vector-dimension.png").toFile());
  System.out.println("PASS: "+n+" CW menu artwork and hit checks");
 }
 public static void main(String[] args)throws Exception{Path output=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->{try{run(output);}catch(Exception e){throw new RuntimeException(e);}});}
}
