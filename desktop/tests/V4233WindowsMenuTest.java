package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.util.Arrays;

/** Windows/JDK-only verification, no Android SDK needed.
 * Production Android menu comparisons run separately in V4233SubmenuDifferentialTest.
 */
public final class V4233WindowsMenuTest {
    private static int checks;
    private static void require(boolean value,String description){
        checks++;if(!value)throw new AssertionError(description);
    }
    private static void settings(CalculatorProfile p){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(p);
        DeviceMenuController menu=new DeviceMenuController(m,ignored->{});
        menu.settings();
        require(menu.view().selected==0,"Settings starts on first item");
        menu.press("2");require(menu.view().selected==0&&menu.view().entries.length==4,"CW digit ignored");
        menu.press("DOWN");menu.press("DOWN");menu.press("DOWN");
        menu.press("RIGHT");require(menu.view().title.contains("SETTINGS")&&menu.view().selected==3,
            "Get Started has no RIGHT child");
        menu.press("UP");menu.press("UP");menu.press("UP");menu.press("RIGHT");
        require(menu.view().title.contains("Calc Settings"),"RIGHT opens child");
        menu.press("DOWN");menu.press("RIGHT");
        require(menu.view().title.contains("Angle Unit"),"RIGHT enters Angle Unit");
        menu.press("2");require(m.angle()==com.novacalc.app.math.Expression.Angle.DEG,
            "CW digits cannot change settings in a menu");
        menu.press("DOWN");menu.press("EXE");
        require(m.angle()==com.novacalc.app.math.Expression.Angle.RAD,"EXE changes angle");
        require(menu.view()!=null,"Selected CW radio returns to parent menu");
        menu.press("AC");require(!menu.isOpen(),"AC closes settings stack");
    }
    private static void menus(CalculatorProfile p){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(p);
        m.selectMode("Equation");AndroidModeFlow flow=new AndroidModeFlow(m);
        require(flow.stage()==AndroidModeFlow.Stage.MENU,"CW Equation starts in menu");
        flow.press("2");require(flow.view().selected==0,"Physical number does not choose polynomial");
        flow.press("RIGHT");require(flow.view().title.equals("SIMUL EQUATION"),"RIGHT enters child");
        flow.press("LEFT");require(flow.view().title.equals("EQUATION"),"LEFT restores parent");
        flow.press("DOWN");flow.press("RIGHT");require(flow.view().title.equals("POLYNOMIAL"),"RIGHT enters second child");
        flow.press("AC");require(flow.stage()!=AndroidModeFlow.Stage.MENU,"AC exits menu");
        m.selectMode("Base-N");flow=new AndroidModeFlow(m);flow.press("CATALOG");
        require(flow.stage()==AndroidModeFlow.Stage.MENU,"Base-N catalog menu");
        flow.press("RIGHT");require(flow.view().title.contains("Hex Value"),"RIGHT enters hexadecimal submenu");
        flow.press("LEFT");require(flow.view().title.contains("CATALOG"),"LEFT returns to catalog");
        m.selectMode("Table");flow=new AndroidModeFlow(m);flow.press("TOOLS");
        flow.press("RIGHT");require(flow.view().title.equals("TABLE • TOOLS"),"Range has no RIGHT child");
        flow.press("DOWN");flow.press("RIGHT");require(flow.view().title.equals("Define f(x)/g(x)"),
            "Define f/g opens only at marked child");
        require(m.input().isEmpty(),"Menu digits cannot leak to scalar expression");
    }
    private static void statistics(CalculatorProfile p){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(p);m.selectMode("Statistics");
        HardwareModeSession s=new HardwareModeSession(m,new DesktopModeService(m));
        s.press("2");require(s.screen()==HardwareModeSession.Screen.TYPE,"CW STAT digit ignored in type menu");
        s.press("DOWN");s.press("EXE");
        require(s.screen()==HardwareModeSession.Screen.STAT_GRID,"Two-variable statistics editor");
        s.press("EXE");s.press("DOWN");s.press("DOWN");s.press("EXE");
        require(s.screen()==HardwareModeSession.Screen.STAT_REGRESSIONS,"Paired STAT Calc regression-type menu");
        require(Arrays.equals(s.view().lines,new String[]{"y=a+bx","y=a+bx+cx²","y=a+b·ln(x)",
            "y=a·e^(bx)","y=a b^x","y=a x^b","y=a+b/x"}),"Android regression prompts");
        s.press("EXE");require(s.screen()==HardwareModeSession.Screen.STAT_CALC,"Regression selection enters Stat Calc");
        require(m.input().isEmpty(),"Stat Calc remains isolated from scalar expression");
    }
    private static void es(){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ES);
        DeviceMenuController device=new DeviceMenuController(m,unused->{});device.settings();
        device.press("7");require(device.awaitingEsFormat(),"ES numbered menu remains supported");
        device.press("2");require(!device.awaitingEsFormat(),"ES formatting menu finishes");
        m.selectMode("STAT");HardwareModeSession s=new HardwareModeSession(m,new DesktopModeService(m));
        s.press("1");require(s.screen()==HardwareModeSession.Screen.STAT_GRID,"ES numbered STAT type selection");
        s.press("STAT_SHIFT1");
        require(Arrays.equals(s.view().lines,new String[]{"Type","Data","Edit","Sum","Var","MinMax","Distr"}),
            "ES original SHIFT+1 labels");
        s.press("3");require(Arrays.equals(s.view().lines,new String[]{"Ins","Del-A"}),"ES Edit submenu labels");
    }
    public static void main(String[] args){
        for(CalculatorProfile p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            settings(p);menus(p);statistics(p);
        }
        es();
        System.out.println("PASS: "+checks+" v4.23.3 Windows-compatible physical menu, submenu and Statistics checks");
    }
}
