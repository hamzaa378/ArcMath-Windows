package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

/** Renders Android-derived structured data as actual LCD cells, not prose. */
public final class V4251TableMenuParityTest {
    private static int checks;
    private static void ok(boolean result,String message){checks++;if(!result)throw new AssertionError(message);}
    private static HardwareModeSession mode(CalculatorProfile profile,String name){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(profile);m.selectMode(name);
        return new HardwareModeSession(m,new DesktopModeService(m));
    }
    private static void writeImage(DesktopModel m,HardwareModeSession s,String filename) throws Exception{
        PhysicalFacePanel p=new PhysicalFacePanel(m,key->{});
        p.setHardwareView(s.view());p.setSize(420,875);
        BufferedImage img=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=img.createGraphics();p.paint(g);g.dispose();
        File dest=new File(System.getProperty("java.io.tmpdir"),new File(filename).getName());
        ImageIO.write(img,"PNG",dest);
        int left=img.getRGB(37,147),mid=img.getRGB(220,147);
        if(s.view().grid.kind.equals("Table")||s.view().grid.kind.equals("Spreadsheet"))
            ok(left!=mid,"grid header and cell boundary must draw separately");
    }
    public static void main(String[] args) throws Exception {
        HardwareModeSession table=mode(CalculatorProfile.CW,"Table");
        HardwareModeSession.View tv=table.view();
        ok(tv.grid!=null,"CW Table must render as a true LCD table");
        ok(tv.grid.headings.length==3,"CW number table displays x, f(x), g(x)");
        ok(tv.grid.values.length==4,"default four rows of CW NumberTable");
        ok(tv.grid.selectedColumn==0,"selected cell column is not lost");
        table.press("7");
        tv=table.view();ok(table.screen()==HardwareModeSession.Screen.ANDROID_FORM &&
            tv.title.equals("TABLE • x(1)") && tv.lines[0].contains("7"),
            "Android Table opens a separate LCD x-value editor");
        table.press("EXE");
        tv=table.view();ok(tv.grid.values[0][0].equals("7"),"commit retains original table cell");
        table.press("TOOLS");
        ok(table.view().menu,"TABLE TOOLS is a menu not expression text");
        ok(!table.view().menuChildren[0]&&table.view().menuChildren[1],"RIGHT child-arrow contract follows Android physical menus");
        table.press("BACK");ok(table.view().grid!=null,"BACK returns from TOOLS to number table");

        HardwareModeSession sheet=mode(CalculatorProfile.CW,"Spreadsheet");
        HardwareModeSession.View sh=sheet.view();
        ok(sh.grid!=null&&sh.grid.headings.length==4,"spreadsheet has four visible grid columns");
        ok(sh.grid.headings[0].equals("A")&&sh.grid.headings[3].equals("D"),"spreadsheet column headers");
        sheet.press("RIGHT");sheet.press("RIGHT");sheet.press("RIGHT");sheet.press("RIGHT");
        sh=sheet.view();
        ok(sh.grid.firstColumn==1&&sh.grid.headings[3].equals("E"),"spreadsheet horizontal viewport tracks E");
        ok(sh.grid.selectedColumn==4,"spreadsheet selected cell tracks E");

        HardwareModeSession stat=mode(CalculatorProfile.CW,"Statistics");
        ok(stat.view().menu,"statistics initially offers type selection");
        stat.press("EXE");
        HardwareModeSession.View sv=stat.view();
        ok(sv.grid!=null&&sv.grid.headings[0].equals("x"),"CW statistics renders x column");
        ok(sv.grid.values.length==7,"CW statistics editor visible 7 rows, matching Android default LCD");
        stat.press("2");
        ok(stat.view().grid.values[0][0].contains("2"),"statistics input displayed in selected cell");

        HardwareModeSession dist=mode(CalculatorProfile.CW,"Distribution");
        ok(dist.view().menu&&dist.view().lines.length==7,"seven Android distribution choices");
        dist.press("EXE"); // Binomial PD is first in the Android physical ordering
        ok(dist.view().menu&&dist.view().lines.length==2,"distribution opens List/Variable submenu");
        dist.press("EXE");
        HardwareModeSession.View dv=dist.view();
        ok(dv.grid!=null,"Distribution List is a cell grid");
        ok(dv.grid.headings[0].equals("x")&&dv.grid.headings[1].equals("P"),"distribution x/P headers");

        HardwareModeSession equation=mode(CalculatorProfile.CW,"Equation");
        ok(equation.view().menu,"Equation starts in a physical selection menu");
        equation.press("EXE");
        ok(equation.view().menu,"simultaneous equation opens unknown count selection");
        equation.press("EXE");
        ok(equation.view().grid!=null&&equation.view().grid.kind.equals("Equation"),
           "CW equation uses original natural coefficient display rather than grid appearance");
        HardwareModeSession ratio=mode(CalculatorProfile.CW,"Ratio");
        ratio.press("EXE");
        ok(ratio.view().grid!=null&&ratio.view().grid.kind.equals("Ratio"),
           "CW Ratio uses A:B=X:D formula visual, not generic coefficient table");

        HardwareModeSession esStat=mode(CalculatorProfile.ES,"STAT");
        ok(esStat.view().menu&&esStat.view().lines.length==8,"ES STAT has eight numbered types");
        esStat.press("1");
        ok(esStat.view().grid!=null,"ES STAT uses original statistics editor grid");
        esStat.press("AC");
        ok(esStat.view().grid==null,"ES AC switches to STAT Calc instead of generic form");

        DesktopModel cw=new DesktopModel();cw.switchCalculatorProfile(CalculatorProfile.CW);
        DeviceMenuController device=new DeviceMenuController(cw,k->{});
        device.settings();ok(device.view().entries.length==4,"CW SETTINGS tree main page");
        ok(device.view().children[0]&&!device.view().children[3],"CW menu chevrons are derived from Android PhysicalMenus");
        device.press("EXE");ok(device.view().entries.length==8,"CW Calc Settings child page");
        device.press("LEFT");ok(device.view().entries.length==4,"CW LEFT returns to parent page");
        device.press("1");ok(device.view().entries.length==4,"CW number keys do not activate menu entries");
        DesktopModel em=new DesktopModel();DeviceMenuController eMenu=new DeviceMenuController(em,k->{});
        eMenu.settings();eMenu.press("3");
        ok(em.angle().name().equals("DEG"),"ES menu continues to accept numbered shortcuts");

        DesktopModel drawModel=new DesktopModel();drawModel.switchCalculatorProfile(CalculatorProfile.CW);
        drawModel.selectMode("Table");
        HardwareModeSession drawing=new HardwareModeSession(drawModel,new DesktopModeService(drawModel));
        writeImage(drawModel,drawing,"desktop/build/v4251_table_lcd.png");
        drawModel.selectMode("Spreadsheet");drawing=new HardwareModeSession(drawModel,new DesktopModeService(drawModel));
        writeImage(drawModel,drawing,"desktop/build/v4251_spreadsheet_lcd.png");
        drawModel.selectMode("Equation");drawing=new HardwareModeSession(drawModel,new DesktopModeService(drawModel));
        drawing.press("EXE");drawing.press("EXE");
        writeImage(drawModel,drawing,"desktop/build/v4251_equation_lcd.png");
        drawModel.selectMode("Ratio");drawing=new HardwareModeSession(drawModel,new DesktopModeService(drawModel));
        drawing.press("EXE");
        writeImage(drawModel,drawing,"desktop/build/v4251_ratio_lcd.png");
        System.out.println("PASS: "+checks+" v4.25.1 Android-derived table and submenu assertions");
    }
}
