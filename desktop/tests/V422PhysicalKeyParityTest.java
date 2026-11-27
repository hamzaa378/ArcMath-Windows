package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.Arrays;

/** Android-model-derived physical paths not covered by mathematical unit tests. */
public final class V422PhysicalKeyParityTest {
    private static int assertions;
    private static void ok(boolean value,String why){assertions++;if(!value)throw new AssertionError(why);}
    private static void same(Object a,Object b,String why){ok(a.equals(b),why+" "+a+" != "+b);}
    private static void keys(AndroidModeFlow flow,String... keys){for(String key:keys)flow.press(key);}
    public static void main(String[] args){
        DesktopModel model=new DesktopModel();
        model.switchCalculatorProfile(CalculatorProfile.CW);
        model.setInput("7");model.evaluate();
        DeviceMenuController menus=new DeviceMenuController(model,cmd->{
            if(cmd.startsWith("INSERT:"))model.append(cmd.substring(7));
        });
        menus.memory(true);
        same(menus.view().title,"STO • store answer in","physical STO title");
        ok(menus.view().entries.length==9,"Nine STO targets");
        menus.choose(6);same(model.variable("x").re,7.0,"STO stores original Ans");
        menus.memory(false);menus.choose(6);
        ok(model.input().endsWith("x"),"RCL X inserts variable token");
        model.adjustMemory(1);same(model.variable("m").re,7.0,"M+ stores answer");
        model.adjustMemory(-1);same(model.variable("m").re,0.0,"SHIFT M+ subtracts answer");
        model.clearEntry();model.press("hyp");model.press("sin");
        ok(model.input().contains("sinh("),"HYP sin inserts original hyperbolic function");
        model.press("0");model.press(")");model.press("EXE");
        ok(Math.abs(model.answer().re)<1e-10,"HYP sin evaluated via AST");
        model.clearEntry();model.press("∫");
        ok(!model.input().isEmpty(),"Integral uses original MathIO template instead of desktop dialog");
        model.clearEntry();model.press("d/dx");
        ok(!model.input().isEmpty(),"Derivative uses original MathIO template");
        model.press("SHIFT");menus.settings();
        ok(menus.isOpen(),"CW SETTINGS visible while SHIFT active");
        model.press("AC");menus.close();
        ok(!model.isPowered(),"SHIFT AC powers off from menu state");
        model.press("ON");ok(model.isPowered(),"ON powers on");
        menus.scalarTools();same(menus.view().entries[0],"Undo","CW Calculate TOOLS uses original Undo menu");
        menus.close();
        model.quickSwitch("Vector");
        AndroidModeFlow vector=new AndroidModeFlow(model);
        keys(vector,"TOOLS");
        ok(vector.stage()==AndroidModeFlow.Stage.MENU,"CW Vector TOOLS opens menu");
        ok(Arrays.equals(vector.view().lines,new String[]{"Define Vector","Vector Calc","View registers"}),
            "CW Vector TOOLS three original Android choices");
        model.quickSwitch("Base-N");
        AndroidModeFlow base=new AndroidModeFlow(model);
        base.press("TOOLS");ok(base.stage()==AndroidModeFlow.Stage.EXPRESSION,"CW Base-N consumes TOOLS");
        base.press("FORMAT");base.press("FORMAT");
        ok(base.view().title.contains("Bin"),"CW Base-N FORMAT cycles DEC→HEX→BIN");
        keys(base,"1","0","1","0","EXE");
        ok(base.view().lines[1].endsWith("1010"),"CW Base-N signed-width evaluator");
        keys(base,"FORMAT","FORMAT");ok(base.view().lines[1].equals("10"),"CW conversion preserves answer");
        AndroidModeFlow extra=new AndroidModeFlow(model);
        extra.press("CATALOG");
        ok(extra.stage()==AndroidModeFlow.Stage.MENU,"CW Base-N CATALOG opens physical menu");
        ok(Arrays.equals(extra.view().lines,new String[]{"Hex Value","Base Prefix","Logic Operation"}),
            "CW Base-N catalog hierarchy");
        model.switchCalculatorProfile(CalculatorProfile.ES);
        menus=new DeviceMenuController(model,cmd->{});
        menus.settings();menus.choose(7);ok(menus.awaitingEsFormat(),"ES Norm pending digit");
        menus.press("2");same(model.format().mode(),DisplayFormat.Mode.NORM2,"ES Norm2");
        System.out.println("PASS: "+assertions+" v4.22 physical key, menus, Base-N, memory and AST assertions");
    }
}
