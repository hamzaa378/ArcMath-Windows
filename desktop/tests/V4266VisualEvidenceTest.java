package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Actual Java2D Swing screenshots, not Android-device or Casio hardware captures. */
public final class V4266VisualEvidenceTest {
    private static int count;
    private static void snapshot(String label,DesktopModel model,HardwareModeSession state){
        try{
            PhysicalFacePanel face=new PhysicalFacePanel(model,k->{});
            face.setSize(420,875);face.setHardwareView(state.view());
            BufferedImage image=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics g=image.getGraphics();face.paint(g);g.dispose();
            Path out=Path.of("desktop/build/v4266_"+label+".png");
            Files.createDirectories(out.getParent());
            ImageIO.write(image,"png",out.toFile());
            if(Files.size(out)<5000)throw new AssertionError("Unexpected empty screenshot: "+out);
            count++;
        }catch(Exception e){throw new AssertionError("Screenshot "+label,e);}
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            DesktopModel cw=new DesktopModel();cw.switchCalculatorProfile(CalculatorProfile.CW);
            cw.selectMode("Table");
            HardwareModeSession table=new HardwareModeSession(cw,new DesktopModeService(cw));
            snapshot("table_undefined",cw,table);
            table.press("2");table.press("EXE");table.press("+");
            snapshot("table_step",cw,table);
            table.press("TOOLS");snapshot("table_tools",cw,table);
            cw.selectMode("Statistics");
            HardwareModeSession stats=new HardwareModeSession(cw,new DesktopModeService(cw));
            stats.press("EXE");
            for(String entry:new String[]{"2","4","6","8"}){
                stats.press(entry);stats.press("EXE");
            }
            snapshot("statistics_grid",cw,stats);
            stats.press("EXE");stats.press("EXE");
            snapshot("statistics_results",cw,stats);
            stats.touchStatsResult(0);snapshot("statistics_full_value",cw,stats);
            stats.press("BACK");stats.press("BACK");stats.press("EXE");stats.press("DOWN");stats.press("EXE");
            stats.press("CATALOG");snapshot("statistics_catalog_root",cw,stats);
            stats.press("RIGHT");snapshot("statistics_catalog_categories",cw,stats);
            stats.press("DOWN");stats.press("RIGHT");snapshot("statistics_catalog_mean",cw,stats);
            System.out.println("PASS: "+count+" source-driven Swing Table/Statistics/Catalog images rendered");
        });
    }
}
