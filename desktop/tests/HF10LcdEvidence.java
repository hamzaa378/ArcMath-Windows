package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
/** Offscreen Java2D screenshots from actual production rendering; no mock LCD art. */
public final class HF10LcdEvidence {
    static Path output;static DesktopModel m;static PhysicalFacePanel panel;
    static void snap(String name)throws Exception{BufferedImage b=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);Graphics2D g=b.createGraphics();panel.paint(g);g.dispose();ImageIO.write(b.getSubimage(27,78,366,178),"png",output.resolve(name+".png").toFile());}
    static void mode(String name){m.selectMode(name);panel.clearHardwareView();panel.clearOverlay();}
    static void base(AndroidModeFlow f,String...keys){for(String k:keys)f.press(k);var v=f.view();panel.setHardwareView(new HardwareModeSession.View(v.title,v.lines,v.selected,v.horizontalOffset,v.footer,f.tableView(),f.stage()==AndroidModeFlow.Stage.MENU,f.menuChildren(),false));}
    static void eval(String s){m.setInput(s);m.evaluate();}
    static void draw()throws Exception{
        m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);panel=new PhysicalFacePanel(m,k->{});panel.setSize(420,875);
        snap("01-idle");eval("2+3");snap("02-scalar");m.press("+");m.press("2");m.press("EXE");snap("03-ans");
        eval("1/2+1/3");snap("04-fraction");eval("sqrt(8)");snap("05-radical");m.setFormat(DisplayFormat.Mode.SCI,6);eval("1234567890");snap("06-scientific");m.setFormat(DisplayFormat.Mode.NORM1,4);
        eval("14/0*2");snap("07-math-error");m.press("RIGHT");snap("08-error-recovery");eval("2+*3");snap("09-syntax-error");
        mode("Calculate");panel.setOverlay("CW • CATALOG",CatalogModel.root("Calculate").entries(),7,new boolean[]{true,true,true,true,true,true,true,true,true});snap("10-menu-scroll");panel.clearOverlay();
        panel.setOverlay("HOME • Apps",m.modes(),0);panel.setHomeGrid(true);snap("11-home");panel.clearOverlay();
        mode("Base-N");AndroidModeFlow f=new AndroidModeFlow(m);base(f);snap("12-base-idle");base(f,"1","0","EXE","FORMAT","FORMAT");snap("13-base-binary");panel.setTypeScale(1.4f);snap("14-base-binary-large-type");panel.setTypeScale(1f);
        mode("Matrix");f=new AndroidModeFlow(m);base(f);snap("15-matrix-entry");base(f,"VARIABLE","EXE");snap("16-matrix-size");
        mode("Vector");f=new AndroidModeFlow(m);base(f);snap("17-vector-entry");base(f,"VARIABLE","EXE");snap("18-vector-size");
        mode("Inequality");f=new AndroidModeFlow(m);base(f,"MENU_PICK:2","MENU_PICK:0");snap("19-quartic-inequality");
        mode("Calculate");m.presentResult("1234567890".repeat(6)+"123456789");snap("20-long-result");
        mode("Table");m.defineFunction(true,"x^2");m.defineFunction(false,"x+1");f=new AndroidModeFlow(m);base(f);snap("23-defined-table-empty");
        for(int degree=2;degree<=4;degree++){
            mode("Equation");f=new AndroidModeFlow(m);base(f,"MENU_PICK:1","MENU_PICK:"+(degree-2));snap("24-equation-degree-"+degree);
            mode("Inequality");f=new AndroidModeFlow(m);base(f,"MENU_PICK:"+(degree-2),"MENU_PICK:0");snap("25-inequality-degree-"+degree);
        }
        m.switchCalculatorProfile(CalculatorProfile.ES);panel.refreshProfile();mode("COMP");eval("2+3");snap("21-es-scalar");
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);panel.refreshProfile();mode("Calculate");eval("2+3");snap("22-advanced-scalar");
    }
    public static void main(String[] args)throws Exception{output=Path.of(args[0]);Files.createDirectories(output);SwingUtilities.invokeAndWait(()->{try{draw();}catch(Exception e){throw new RuntimeException(e);}});System.out.println("PASS: actual LCD captures at "+output);}
}
