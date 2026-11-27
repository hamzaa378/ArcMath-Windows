package com.novacalc.desktop;

import com.novacalc.app.math.*;
import com.novacalc.app.ui.CommercialKeypadLayout;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;

/** Linux/Xvfb and Windows JDK-17 source-driven LCD hit-testing/visual workflows.
 * No assertions of pixel parity with an unobserved Android physical device. */
public final class V4265VisualWorkflowTest {
    private static int checks;
    private static void check(boolean yes,String description){
        checks++;if(!yes)throw new AssertionError(description);
    }
    private static PhysicalFacePanel panel(DesktopModel m,List<String> actions){
        PhysicalFacePanel p=new PhysicalFacePanel(m,actions::add);
        p.setSize(420,875);
        p.paint(new BufferedImage(420,875,BufferedImage.TYPE_INT_ARGB).getGraphics());
        return p;
    }
    private static void tap(PhysicalFacePanel p,int x,int y){
        p.dispatchEvent(new MouseEvent(p,MouseEvent.MOUSE_PRESSED,System.currentTimeMillis(),0,x,y,1,false));
    }
    private static void expectTap(PhysicalFacePanel p,List<String> actions,int x,int y,String token,String meaning){
        actions.clear();tap(p,x,y);
        check(actions.equals(List.of(token)),meaning+" expected "+token+" actual "+actions);
    }
    private static DesktopModel mode(CalculatorProfile profile,String name){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(profile);m.selectMode(name);return m;
    }
    private static void snapshot(PhysicalFacePanel p,String name){
        try{
            BufferedImage image=new BufferedImage(420,875,BufferedImage.TYPE_INT_RGB);
            p.paint(image.getGraphics());
            File file=new File("desktop/build/v4265_"+name+".png");
            file.getParentFile().mkdirs();ImageIO.write(image,"png",file);
            check(file.isFile()&&file.length()>4000,"Screenshot rendered: "+name);
        }catch(Exception ex){throw new AssertionError(name,ex);}
    }
    public static void main(String[] args)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            check(LcdTouchMap.firstVisible(0,10,6)==0,"first visible start");
            check(LcdTouchMap.firstVisible(7,10,6)==2,"menu page starts at 2 for selection 7");
            check(LcdTouchMap.menuRow(135,7,10,false)==2,"overlay first visible menu hit");
            check(LcdTouchMap.menuRow(151,7,10,false)==3,"overlay next visible menu hit");
            check(LcdTouchMap.menuRow(120,7,10,false)==-1,"overlay title is not a selectable row");
            check(LcdTouchMap.menuRow(124,7,10,true)==3,"hardware menu scroll first row");
            check(LcdTouchMap.statisticsResultRow(130,8,15)==8,"results Android scroll-offset positioning");

            // All dynamic CatalogModel nesting indicators must survive into desktop renderer.
            DesktopModel catalogModel=mode(CalculatorProfile.CW,"Calculate");
            List<String> dispatched=new ArrayList<>();
            DeviceMenuController menus=new DeviceMenuController(catalogModel,dispatched::add);
            menus.catalog(false);
            CatalogModel.Item root=CatalogModel.root("Calculate",true,false);
            DeviceMenuController.View v=menus.view();
            check(v!=null,"Catalog visible");
            check(v.entries.length==root.children.size(),"Catalog child count from Android source");
            for(int i=0;i<root.children.size();i++)
                check(v.children[i]==root.child(i).isGroup(),"Catalog group arrow " +i);
            int nested=-1;
            for(int i=0;i<v.children.length;i++)if(v.children[i]){nested=i;break;}
            check(nested>=0,"Catalog contains nested submenu");
            menus.choose(nested);
            check(menus.view()!=null,"LCD tap opens correct nested Catalog submenu");
            menus.press("BACK");
            check(menus.view().selected==nested,"BACK restores the exact selected Catalog row");
            menus.close();check(!menus.isOpen(),"menu close releases state");

            // General overlay taps use the same scrolled menu row as the painted text.
            List<String> actions=new ArrayList<>();
            PhysicalFacePanel face=panel(catalogModel,actions);
            String[] many={"0","1","2","3","4","5","6","7","8","9"};
            face.setOverlay("SCROLL",many,7);
            snapshot(face,"cw_scrolled_menu");
            expectTap(face,actions,82,135,"LCD_MENU_PICK:2","scrolled first overlay row");
            expectTap(face,actions,82,151,"LCD_MENU_PICK:3","scrolled second overlay row");
            actions.clear();tap(face,82,116);check(actions.isEmpty(),"menu heading cannot execute item");
            face.clearOverlay();

            // CW Table function heading and direct x cell; noneditable labels cannot trigger evaluation.
            DesktopModel table=mode(CalculatorProfile.CW,"Table");
            HardwareModeSession tab=new HardwareModeSession(table,new DesktopModeService(table));
            face=panel(table,actions);face.setHardwareView(tab.view());
            snapshot(face,"cw_table_grid");
            expectTap(face,actions,220,137,"TABLE_HEADER:1","CW f(x) heading editor");
            expectTap(face,actions,327,137,"TABLE_HEADER:2","CW g(x) heading editor");
            actions.clear();tap(face,117,137);check(actions.isEmpty(),"x heading is not a function editor");
            expectTap(face,actions,115,156,"TABLE_CELL:0:0","x value cell enters Table editor");
            check(tab.touchTableCell(0,0),"Android Table direct x entry exists");
            tab.press("3");tab.press("EXE");
            check("3".equals(table.storedNumberTable.value(0,0)),"Table value committed after tap");

            // Spreadsheet receives a 2D cell address, not generic LCD EXE.
            DesktopModel sheet=mode(CalculatorProfile.CW,"Spreadsheet");
            HardwareModeSession sheetMode=new HardwareModeSession(sheet,new DesktopModeService(sheet));
            face=panel(sheet,actions);face.setHardwareView(sheetMode.view());
            snapshot(face,"cw_spreadsheet");
            expectTap(face,actions,220,172,"LCD_GRID_PICK:1:1","Spreadsheet B2 direct selection");
            check(sheetMode.touchGridCell(1,1),"Spreadsheet B2 tap processed");
            check(sheetMode.view().grid.selectedRow==1&&sheetMode.view().grid.selectedColumn==1,
                "Spreadsheet selection persists");
            check(sheetMode.touchGridCell(1,1),"same cell enters editor");
            check(sheetMode.screen()==HardwareModeSession.Screen.ANDROID_FORM,
                "same Spreadsheet cell opens existing edit workflow");
            sheetMode.press("BACK");check(sheetMode.view().grid!=null,"BACK returns to Spreadsheet grid");
            check(!sheetMode.touchGridCell(-1,1),"invalid Spreadsheet row ignored");

            // CW statistics: direct tap selects cell and commits previous value first.
            DesktopModel stats=mode(CalculatorProfile.CW,"Statistics");
            HardwareModeSession stat=new HardwareModeSession(stats,new DesktopModeService(stats));
            stat.press("EXE");
            check(stat.view().grid!=null,"CW Statistics editor open");
            face=panel(stats,actions);face.setHardwareView(stat.view());
            snapshot(face,"cw_statistics");
            expectTap(face,actions,110,166,"LCD_GRID_PICK:1:0","STAT visible row touch");
            check(stat.touchGridCell(1,0),"STAT row selection");
            check(stat.statisticsTable().row()==1,"STAT selected row data model matches rendering");

            // Ratio: right-hand X symbol is deliberately NOT an editable value.
            DesktopModel ratio=mode(CalculatorProfile.CW,"Ratio");
            HardwareModeSession rat=new HardwareModeSession(ratio,new DesktopModeService(ratio));
            rat.press("EXE");
            check(rat.view().grid!=null&&"Ratio".equals(rat.view().grid.kind),"Ratio view is original 3-value equation");
            face=panel(ratio,actions);face.setHardwareView(rat.view());
            snapshot(face,"cw_ratio");
            expectTap(face,actions,37+Math.round(.15f*347),186,"LCD_GRID_PICK:0:0","Ratio A coefficient tap");
            actions.clear();tap(face,37+Math.round(.55f*347),186);
            check(actions.isEmpty(),"Ratio punctuation does not open wrong value");

            // Distribution: calculated P column is read-only before Execute.
            DesktopModel dist=mode(CalculatorProfile.CW,"Distribution");
            HardwareModeSession distribution=new HardwareModeSession(dist,new DesktopModeService(dist));
            distribution.press("MENU_PICK:0"); distribution.press("EXE");
            check(distribution.view().grid!=null&&"Distribution".equals(distribution.view().grid.kind),
                "Binomial list mode reached");
            check(distribution.touchGridCell(0,0),"Distribution x value selectable");
            check(!distribution.touchGridCell(0,1),"Uncomputed probability remains read-only");
            face=panel(dist,actions);face.setHardwareView(distribution.view());
            snapshot(face,"cw_distribution");

            // Advanced graph/workflow LCD list hit targets match scrolled selections.
            DesktopModel adv=mode(CalculatorProfile.ENHANCED,"Calculate");
            face=panel(adv,actions);
            String[] list={"Graph","Gallery","Functions","Symbolic","Analyze","Surface","Data"};
            face.setHardwareView(new HardwareModeSession.View("ADVANCED • FUNCTIONS",list,5,0,"▲▼ select"));
            snapshot(face,"advanced_list");
            expectTap(face,actions,100,131,"LCD_LIST_PICK:2","advanced scrolled list tap");
            actions.clear();tap(face,102,116);check(actions.isEmpty(),"advanced header is noninteractive");

            // Commercial models use distinct 6x6 hardware matrices and tall-plus spacers.
            for(CommercialCalculator.Model device:CommercialCalculator.Model.values()){
                CommercialKeypadLayout layout=CommercialKeypadLayout.forModel(device);
                int plus=layout.tallPlusColumn();
                check(plus>=0&&layout.keyAt(5,plus)==null,"tall + column reserved: "+device);
                check(layout.keyAt(4,plus).equals("+"),"commercial plus key remains 2 rows high");
            }
            // Real model-specific commercial Swing panels and independent calculator state.
            try {
                CommercialDesktopSession commercial=new CommercialDesktopSession(
                    java.nio.file.Files.createTempDirectory("arcmath4265_commercial_"));
                for(CommercialCalculator.Model device:CommercialCalculator.Model.values()){
                    CommercialDesktopPanel ui=new CommercialDesktopPanel(device,commercial,()->{});
                    javax.swing.JFrame preview=new javax.swing.JFrame("Commercial verification");
                    preview.setContentPane(ui);preview.setSize(500,840);
                    preview.validate();preview.setVisible(true);
                    BufferedImage capture=new BufferedImage(500,840,BufferedImage.TYPE_INT_RGB);
                    ui.paint(capture.getGraphics());preview.dispose();
                    File output=new File("desktop/build/v4265_"+device.name()+".png");
                    output.getParentFile().mkdirs();ImageIO.write(capture,"png",output);
                    check(output.isFile()&&output.length()>5000,"Commercial Swing render " +device);
                    ui.press("2");ui.press("+");ui.press("3");ui.press("=");
                    check(commercial.forModel(device).display().contains("5"),
                        "Commercial real button sequence computed 2+3 "+device);
                    ui.press("AC");
                    check(!commercial.forModel(device).error(),"Commercial AC error recovery "+device);
                }
            }catch(Exception ex){throw new IllegalStateException("Commercial visual checks",ex);}
            System.out.println("PASS: "+checks+" v4.26.5 Android-source menu arrows, all-mode LCD taps, geometry, rendering and commerce gates");
        });
    }
}
