package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import javax.swing.SwingUtilities;
import java.lang.reflect.Field;

/** End-to-end Java Swing keypad routing, including Function in CW Table.
 * Uses real SwingLauncher + Calculator LCD; no Android pixel-parity claim. */
public final class V4268SwingCatalogRoutingTest {
    private static int checks;
    private static void ok(boolean yes,String reason){checks++;if(!yes)throw new AssertionError(reason);}
    private static <T> T field(SwingLauncher gui,String key,Class<T> type){
        try{Field f=SwingLauncher.class.getDeclaredField(key);f.setAccessible(true);return type.cast(f.get(gui));}
        catch(ReflectiveOperationException ex){throw new AssertionError(ex);}
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            SwingLauncher gui=new SwingLauncher(new DesktopModel());
            try{
                gui.frame().setVisible(true);gui.selectProfile(CalculatorProfile.CW);
                gui.pressKey("HOME");gui.pressKey("HOME_PICK:4");
                DesktopModel model=gui.model();
                ok("Table".equals(model.mode()),"CW home picks Table");
                ok(gui.hardwareSession()!=null,"Actual physical Table controller mounted");
                gui.pressKey("2");gui.pressKey("EXE");
                ok("2".equals(model.storedNumberTable.value(0,0)),"Table row x=2 recorded");
                gui.pressKey("FUNCTION");
                DeviceMenuController menu=field(gui,"deviceMenus",DeviceMenuController.class);
                ok(menu.isOpen()&&menu.view().entries[0].equals("Define f(x)"),
                    "FUNCTION opens Android catalog from Table, not silent no-op");
                gui.pressKey("EXE");
                CatalogFormWorkflow form=field(gui,"catalogForm",CatalogFormWorkflow.class);
                ok(form!=null&&form.view().title.equals("Define f(x)"),"Define f starts LCD form");
                gui.pressKey("AC");gui.pressKey("x");gui.pressKey("^");gui.pressKey("2");gui.pressKey("EXE");
                ok("x^2".equals(model.tableF),"Function saved through GUI key event path");
                ok("4".equals(model.storedNumberTable.value(0,1)),
                    "Table dependent numeric cell recomputed after defining f");
                gui.pressKey("BACK");gui.pressKey("BACK");
                ok(field(gui,"catalogForm",CatalogFormWorkflow.class)==null,"BACK releases form controller");
                gui.pressKey("FUNCTION");
                gui.pressKey("LCD_MENU_PICK:1");
                CatalogFormWorkflow g=field(gui,"catalogForm",CatalogFormWorkflow.class);
                ok(g!=null&&g.view().title.equals("Define g(x)"),"Touch chooses g from FUNCTION menu");
                gui.pressKey("AC");gui.pressKey("x");gui.pressKey("+");gui.pressKey("1");gui.pressKey("EXE");
                ok("x+1".equals(model.tableG),"Function g saved via LCD");
                gui.pressKey("BACK");gui.pressKey("BACK");
                gui.pressKey("HOME");gui.pressKey("HOME_PICK:0");
                model.setInput("f(2)+g(2)");model.evaluate();
                ok(model.answer().re==7,"Registered functions resolve in CW Calculate from Table definitions");
                System.out.println("PASS: "+checks+" v4.26.8 complete Swing Function/Table/Calculate workflow checks");
            }finally{gui.frame().dispose();}
        });
    }
}
