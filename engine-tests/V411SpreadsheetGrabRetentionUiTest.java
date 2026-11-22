import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.SheetMath;
import java.lang.reflect.*;
import java.util.*;

/** Real fx-991CW spreadsheet Grab, DEL and HOME retained function workflows. */
public final class V411SpreadsheetGrabRetentionUiTest {
    static int assertions;
    static void check(boolean b,String what){assertions++;if(!b)throw new AssertionError(what);}
    static void equal(Object expected,Object actual,String what){check(Objects.equals(expected,actual),what+" expected="+expected+" got="+actual);}
    static Field field(Class<?> cls,String name)throws Exception{
        Field f=cls.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static Object read(Object instance,String name)throws Exception{return field(instance.getClass(),name).get(instance);}
    static void write(Object instance,String name,Object value)throws Exception{field(instance.getClass(),name).set(instance,value);}
    static void key(MainActivity app,String key)throws Exception{
        Method m=MainActivity.class.getDeclaredMethod("onKey",String.class);m.setAccessible(true);
        try{m.invoke(app,key);}catch(InvocationTargetException ex){throw new AssertionError("Key "+key,ex.getCause());}
    }
    static MainActivity create()throws Exception{
        MainActivity app=new MainActivity();
        Method create=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
        create.setAccessible(true);create.invoke(app,new Object[]{null});
        key(app,"PROFILE:CW");return app;
    }
    static String[] formValues(MainActivity app)throws Exception {
        Object form=read(app,"activeForm");check(form!=null,"form exists");
        return (String[])read(form,"values");
    }
    public static void main(String[] unused)throws Exception{
        MainActivity app=create();
        CalculatorSkin lcd=(CalculatorSkin)read(app,"skin");
        key(app,"APP:3");
        SheetMath sheet=(SheetMath)read(app,"sheet");
        check(lcd.isSheetOpen(),"Spreadsheet grid open");
        sheet.put("A1","35");sheet.put("A2","42");
        key(app,"RIGHT");key(app,"DOWN");
        equal("B2",lcd.selectedCell(),"editing cell B2");
        key(app,"=");equal("=",formValues(app)[0],"formula editor starts with equals");
        key(app,"CATALOG");
        equal("Spreadsheet",((String[])read(lcd,"menuItems"))[0],"catalog category");
        key(app,"MENU_PICK:0");
        equal("Grab",((String[])read(lcd,"menuItems"))[5],"Grab at end of Spreadsheet catalog");
        key(app,"MENU_PICK:5");
        check((Boolean)read(app,"sheetGrabActive"),"Grab state active");
        check(!lcd.isEntryOpen(),"Grab temporarily hides formula editor");
        equal("Set:[OK]",read(lcd,"sheetPastePrompt"),"physical Grab status label");
        equal("B2",lcd.selectedCell(),"cursor begins at selected cell");
        key(app,"LEFT");equal("A2",lcd.selectedCell(),"grab navigates live grid");
        key(app,"EXE");
        check(!(Boolean)read(app,"sheetGrabActive"),"Grab ends on EXE");
        check(lcd.isEntryOpen(),"editor restored after Grab");
        equal("=A2",formValues(app)[0],"reference inserted at original caret");
        equal("",read(lcd,"sheetPastePrompt"),"Grab status cleared");
        key(app,"+");key(app,"7");key(app,"EXE");
        equal("=A2+7",sheet.get("B2"),"formula committed after Grab");
        check(Math.abs(sheet.evaluate("B2")-49)<1e-10,"Grab formula evaluates");
        key(app,"UP");equal("B2",lcd.selectedCell(),"row advances then returns");
        key(app,"EXE");equal("=A2+7",formValues(app)[0],"editing existing formula");
        key(app,"CATALOG");key(app,"MENU_PICK:0");key(app,"MENU_PICK:5");
        key(app,"RIGHT");key(app,"DOWN");
        key(app,"BACK");
        equal("=A2+7",formValues(app)[0],"Grab BACK preserves input");
        check(lcd.isEntryOpen(),"cancel restores editor");
        key(app,"BACK");
        equal("B2",lcd.selectedCell(),"canceling editor keeps selected cell");
        key(app,"CATALOG");
        equal("A=",((String[])read(lcd,"menuItems"))[0],"Spreadsheet grid store group");
        key(app,"MENU_PICK:0");key(app,"MENU_PICK:0");key(app,"MENU_PICK:0");
        @SuppressWarnings("unchecked") Map<String,com.novacalc.app.math.Complex> saved=
            (Map<String,com.novacalc.app.math.Complex>)read(app,"vars");
        check(Math.abs(saved.get("a").re-49)<1e-10,"stores selected formula result in A");
        equal("B2",lcd.selectedCell(),"storing does not jump to A1");
        key(app,"DEL");
        equal("",sheet.get("B2"),"DEL immediately erases selected cell");
        check(!lcd.isMenuOpen(),"DEL does not open confirmation menu");
        equal("35.0",sheet.get("A1"),"DEL preserves unrelated cell");
        // Function storage persists across HOME and app changes, except
        // explicit reset/AC paths that intentionally clear it.
        write(app,"fFunction","x^2+7");
        write(app,"gFunction","2*x");
        key(app,"HOME");
        equal("x^2+7",read(app,"fFunction"),"HOME retains f(x)");
        equal("2*x",read(app,"gFunction"),"HOME retains g(x)");
        equal(0,sheet.used(),"HOME still clears spreadsheet data");
        key(app,"APP:4");
        equal("x^2+7",read(app,"fFunction"),"Table still sees f(x)");
        equal("2*x",read(app,"gFunction"),"Table still sees g(x)");
        key(app,"TABLE_PICK:3:0");key(app,"9");key(app,"EXE");
        com.novacalc.app.math.NumberTable table=(com.novacalc.app.math.NumberTable)read(app,"activeNumberTable");
        equal("9",table.value(3,0),"manual x row committed");
        key(app,"HOME");key(app,"APP:4");
        com.novacalc.app.math.NumberTable sameTable=(com.novacalc.app.math.NumberTable)read(app,"activeNumberTable");
        equal("9",sameTable.value(3,0),"HOME and reenter same Table retains data");
        key(app,"HOME");key(app,"APP:0");key(app,"HOME");key(app,"APP:4");
        com.novacalc.app.math.NumberTable switched=(com.novacalc.app.math.NumberTable)read(app,"activeNumberTable");
        equal("",switched.value(3,0),"opening different app clears Table x rows");
        equal("x^2+7",read(app,"fFunction"),"other app retains f(x) definition");
        key(app,"AC");
        equal("",read(app,"fFunction"),"Table AC explicitly clears f(x)");
        equal("",read(app,"gFunction"),"Table AC explicitly clears g(x)");
        key(app,"TOOLS");key(app,"MENU_PICK:0");
        String[] badRange=formValues(app);badRange[2]="0";
        key(app,"DOWN");key(app,"DOWN");key(app,"DOWN");key(app,"EXE");
        equal("Table Range ERROR",read(lcd,"infoTitle"),"Table Range errors use own title");
        check(read(app,"activeForm")!=null,"invalid Table Range retains editor");
        key(app,"BACK");key(app,"BACK");
        key(app,"HOME");key(app,"APP:3");
        key(app,"TOOLS");key(app,"MENU_PICK:0");
        String[] badFill=formValues(app);badFill[0]="=1+2";badFill[1]="A0:A2";
        key(app,"DOWN");key(app,"DOWN");key(app,"EXE");
        equal("Spreadsheet ERROR",read(lcd,"infoTitle"),"Spreadsheet fill errors use own title");
        check(read(app,"activeForm")!=null,"invalid Spreadsheet Fill preserves editor");
        key(app,"BACK");key(app,"BACK");
        sheet.put("A1","123");
        key(app,"SHIFT");key(app,"AC");
        check(!(Boolean)read(app,"powered"),"SHIFT+AC turns off from Spreadsheet");
        equal(0,sheet.used(),"power off discards Spreadsheet contents");
        key(app,"5");
        check(read(app,"activeForm")==null,"powered off keypad cannot edit hidden sheet");
        key(app,"ON");
        check((Boolean)read(app,"powered"),"ON restores powered LCD");
        equal("",sheet.get("A1"),"power on does not restore discarded cells");
        equal("",read(lcd,"sheetSelectedContents"),"power-on LCD refreshes cleared cell");
        System.out.println("PASS: "+assertions+" v4.11 physical spreadsheet/retention UI assertions");
    }
}
