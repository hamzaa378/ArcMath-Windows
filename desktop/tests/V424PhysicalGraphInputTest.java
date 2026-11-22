package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.SwingUtilities;

/** Regression: no secondary Swing input form for calculator or graph parameters. */
public final class V424PhysicalGraphInputTest {
    private static int assertions;
    private static void check(boolean condition,String message){
        assertions++;if(!condition)throw new AssertionError(message);
    }
    private static void controller(){
        StringBuilder actions=new StringBuilder();
        GraphKeypadEditor g=new GraphKeypadEditor(s->actions.append(s),()->{});
        check(g.active()==1,"Graph begins on LCD expression field");
        check(g.view().title.contains("GRAPH INPUT"),"Graph LCD contains editor");
        g.press("AC");g.press("x");g.press("xʸ");g.press("2");
        check("x^2".equals(g.field(1)),"Physical keys compose AST expression");
        g.press("DEL");check("x^".equals(g.field(1)),"Physical DEL edits field");
        g.press("2");g.press("UP");
        check(g.active()==0,"UP changes active field");
        g.press("RIGHT");check(g.kind()==1,"RIGHT selects parametric graph");
        g.press("RIGHT");check(g.kind()==2,"RIGHT selects polar graph");
        g.press("LEFT");check(g.kind()==1,"LEFT changes graph profile");
        g.selectField(3);g.press("AC");g.press("1");
        g.press("DOWN");g.press("AC");g.press("3");
        check(g.field(3).equals("1")&&g.field(4).equals("3"),"Graph bounds use physical LCD editor");
        g.press("TOOLS");check(g.isMenuOpen(),"Graph TOOLS inside LCD");
        g.press("DOWN");g.press("EXE");
        check("Set X range".contentEquals(actions),"TOOLS executes the chosen graph action");
        g.selectField(1);g.press("AC");g.press("SHIFT");g.press("0");
        check("x".equals(g.field(1)),"SHIFT+0 enters x on calculator keypad");
        check(g.view().lines.length==6,"All parameters visible as LCD rows");
    }
    private static void window() throws Exception{
        AtomicReference<Throwable> error=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{
            SwingLauncher ui=new SwingLauncher(new DesktopModel());
            ui.frame().setVisible(true);
            try{
                ui.selectProfile(CalculatorProfile.ENHANCED);
                JMenu tools=ui.frame().getJMenuBar().getMenu(3);
                JMenuItem graph=null;
                for(int i=0;i<tools.getItemCount();i++){
                    JMenuItem item=tools.getItem(i);
                    if(item!=null&&item.getText().startsWith("Enhanced graph workbench")){graph=item;break;}
                }
                check(graph!=null,"Graph action exposed on desktop menu");
                graph.doClick();
                check(ui.isGraphWorkbenchVisible(),"Enhanced graph visualizer in same window");
                check(!ui.isWorkspaceVisible(),"No secondary desktop input workspace");
                check(ui.physicalFace()!=null&&ui.graphWorkbench()!=null,"Physical calculator retained beside graph");
                ui.pressKey("AC");ui.pressKey("x");ui.pressKey("xʸ");ui.pressKey("2");
                check("x^2".equals(ui.graphWorkbench().input(1)),"Graph input driven by physical calculator keys");
                check(!ui.isWorkspaceVisible(),"Graph inputs do not activate secondary input editor");
                ui.pressKey("TOOLS");
                check(ui.graphWorkbench().keypad().isMenuOpen(),"Graph action menu appears in LCD");
                ui.pressKey("EXE");
                check(ui.graphWorkbench().workspace().formulas().size()==1,"Physical TOOLS/EXE adds an AST graph curve");
                var table=ui.graphWorkbench().graphValueTable(1,3,3);
                check(table.size()==3&&Math.abs(table.get(1).value(0)-4)<1e-9,
                    "Graph table reuses Android AST sampling");
                ui.pressKey("BACK");check(!ui.isGraphWorkbenchVisible(),"BACK closes graph without popup");
                ui.selectProfile(CalculatorProfile.CW);
                ui.pressKey("HOME");ui.pressKey("HOME_PICK:4");
                check(ui.hardwareSession()!=null&&!ui.isWorkspaceVisible(),
                    "CW Table opens its LCD state instead of secondary editor");
                ui.pressKey("1");ui.pressKey("EXE");
                check(!ui.isWorkspaceVisible(),"Table cell input stays on physical calculator");
                ui.pressKey("HOME");ui.pressKey("HOME_PICK:5");
                check(ui.hardwareSession()!=null&&!ui.isWorkspaceVisible(),
                    "CW Equation opens its LCD mode editor");
                ui.pressKey("F5");check(!ui.isWorkspaceVisible(),"Retired side-editor shortcut cannot open textbox");
                ui.selectProfile(CalculatorProfile.DJ_120D);
                CommercialDesktopPanel dj=ui.commercialFace();
                check(dj!=null,"Independent DJ commercial profile visible");
                dj.openPhysicalSettings();
                check(dj.settingsOnLcd(),"DJ rounding selection opens in commercial LCD");
                dj.press("DOWN");dj.press("=");
                check(dj.settingsOnLcd(),"DJ decimals follow rounding on same LCD");
                dj.press("DOWN");dj.press("=");
                check(!dj.settingsOnLcd(),"DJ settings commit without secondary input dialog");
                ui.selectProfile(CalculatorProfile.MJ_12D);
                check(ui.commercialFace()!=null&&!ui.commercialFace().settingsOnLcd(),"MJ settings remain independent");
            }catch(Throwable ex){error.set(ex);}finally{ui.frame().dispose();}
        });
        if(error.get()!=null)throw new AssertionError("Desktop keypad GUI",error.get());
    }
    public static void main(String[] args)throws Exception{
        controller();window();System.out.println("PASS: "+assertions+" v4.24 graph physical-key/LCD input and GUI checks");
    }
}
