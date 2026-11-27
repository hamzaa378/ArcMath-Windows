package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;

/** Windows/JDK-only Android-derived regression: LCD form navigation and parameter editing. */
public final class V4270WindowsFormParityTest {
    private static int checks;
    private static void ok(boolean yes,String label){checks++;if(!yes)throw new AssertionError(label);}
    private static HardwareModeSession start(DesktopModel m,String mode){
        m.selectMode(mode);return new HardwareModeSession(m,new DesktopModeService(m));
    }
    public static void main(String[] args){
        DesktopModel cw=new DesktopModel();cw.switchCalculatorProfile(CalculatorProfile.CW);
        HardwareModeSession table=start(cw,"Table");
        table.press("4");ok(table.screen()==HardwareModeSession.Screen.ANDROID_FORM,"CW x-cell editor opened");
        table.press("DOWN");ok(table.view().selected==0,"single-field input clamps DOWN");
        table.press("EXE");ok("4".equals(cw.storedNumberTable.value(0,0)),"EXE saves x value");
        table.press("TOOLS");table.press("MENU_PICK:0");
        ok(table.screen()==HardwareModeSession.Screen.ANDROID_FORM,"Table range form opened");
        for(int i=1;i<=4;i++){table.press("DOWN");ok(table.view().selected==i%4,"Execute row wraps forward "+i);}
        table.press("UP");ok(table.view().selected==3,"Execute row wraps backward");
        table.press("AC");ok(table.view().selected==0,"AC at Execute returns to first field");
        table.press("BACK");ok(table.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"BACK restores Table");
        DesktopModel es=new DesktopModel();es.switchCalculatorProfile(CalculatorProfile.ES);
        HardwareModeSession esTable=start(es,"TABLE");
        esTable.press("x");ok(esTable.view().lines[0].contains("xx"),"ES initial expression uses Android insertion rules");
        esTable.press("AC");esTable.press("x");
        for(int i=0;i<3;i++)esTable.press("EXE");
        esTable.press("DOWN");ok(esTable.view().selected==3,"ES Step has no extra Execute row");
        esTable.press("EXE");ok(esTable.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"ES Table generated immediately on Step EXE");
        DesktopModel distribution=new DesktopModel();distribution.switchCalculatorProfile(CalculatorProfile.CW);
        HardwareModeSession dist=start(distribution,"Distribution");
        dist.press("MENU_PICK:2");ok(dist.screen()==HardwareModeSession.Screen.ANDROID_FORM,"Normal PD form opened");
        dist.press("1");ok(dist.view().lines[0].contains("x: 1"),"First digit replaces default variable");
        System.out.println("PASS: "+checks+" Windows form-navigation / Android insertion parity checks");
    }
}
