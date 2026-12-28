package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.HF10RenderedGeometryTest.*;
/** Reference: original CW Getting Started illustration 05 and ES
 * Getting Started 03. Check stable anchor regions rather than copying font. */
public class IndicatorArtworkAudit {
 static void run(Path output)throws Exception{
  DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);PhysicalFacePanel p=new PhysicalFacePanel(m,k->{});p.setSize(420,875);
  BufferedImage r=render(p);ok(dark(r,74,86,34,16)>4,"CW Math anchor");ok(dark(r,113,87,14,15)>8,"CW angle anchor");
  ok(dark(r,223,86,20,16)==0,"CW noncomplex no imaginary flag");
  m.selectMode("Complex");m.setComplexPolar(true);ok(dark(render(p),223,86,25,16)>4,"CW Complex polar indicator");
  m.selectMode("Distribution");r=render(p);ok(dark(r,74,86,34,16)==0,"Distribution D only");ok(dark(r,113,87,14,15)>8,"Distribution D retained");
  m.selectMode("Calculate");p.setOverlay("CW • Settings",new String[]{"Calc Settings"},0);ok(dark(render(p),38,82,340,19)==0,"full menu has no flags");p.clearOverlay();
  m.switchCalculatorProfile(CalculatorProfile.ES);p.refreshProfile();m.setInput("2+3");m.evaluate();r=render(p);
  ok(dark(r,226,87,14,15)>8,"ES angle near center");ok(dark(r,305,86,40,16)>5,"ES Math near right");ok(dark(r,349,86,15,16)==0,"ES first result has no older history");
  m.setInput("3+4");m.evaluate();r=render(p);ok(dark(r,349,86,15,16)>5,"ES older history at far right");
  ok(dark(r,340,208,38,31)>10,"ES right-aligned result");
  if(output!=null)ImageIO.write(r,"png",output.resolve("ES-indicator-reference.png").toFile());
  System.out.println("PASS: "+n+" profile indicator anchors");
 }
 public static void main(String[] args)throws Exception{Path output=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->{try{run(output);}catch(Exception ex){throw new RuntimeException(ex);}});}
}
