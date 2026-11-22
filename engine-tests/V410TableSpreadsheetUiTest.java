import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.NumberTable;
import com.novacalc.app.math.SheetMath;
import java.lang.reflect.*;
import java.util.*;

/** Production key-sequence checks against original CW Table/Spreadsheet examples. */
public final class V410TableSpreadsheetUiTest {
    static int n;
    static void ok(boolean result,String message){n++;if(!result)throw new AssertionError(message);}
    static void eq(Object got,Object expected,String message){ok(Objects.equals(got,expected),message+" got="+got+" expected="+expected);}
    static Field field(Class<?> type,String name)throws Exception{
        Field f=type.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static Method method(Class<?> type,String name,Class<?>...args)throws Exception{
        Method m=type.getDeclaredMethod(name,args);m.setAccessible(true);return m;
    }
    static final class Session {
        final MainActivity app=new MainActivity();
        final CalculatorSkin lcd;
        Session()throws Exception{
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            lcd=(CalculatorSkin)field(MainActivity.class,"skin").get(app);
            key("PROFILE:CW");
        }
        void key(String k)throws Exception {
            try{method(MainActivity.class,"onKey",String.class).invoke(app,k);}
            catch(InvocationTargetException e){throw new AssertionError("onKey: "+k,e.getCause());}
        }
        Object state(String name)throws Exception{return field(MainActivity.class,name).get(app);}
        NumberTable table()throws Exception{return (NumberTable)state("activeNumberTable");}
        SheetMath sheet()throws Exception{return (SheetMath)state("sheet");}
        String title()throws Exception{return (String)field(CalculatorSkin.class,"menuTitle").get(lcd);}
        String[] options()throws Exception{return (String[])field(CalculatorSkin.class,"menuItems").get(lcd);}
        Object form()throws Exception{return state("activeForm");}
        String[] formValues()throws Exception {
            Object f=form();ok(f!=null,"form active");return (String[])field(f.getClass(),"values").get(f);
        }
        String formTitle()throws Exception{return (String)field(form().getClass(),"title").get(form());}
        boolean formFlag(String name)throws Exception{return field(form().getClass(),name).getBoolean(form());}
        String lcdAction()throws Exception{return (String)field(CalculatorSkin.class,"entryActionLabel").get(lcd);}
    }
    public static void main(String[] args)throws Exception {
        Session t=new Session();
        t.key("APP:4");
        ok(t.lcd.isNumberTableOpen(),"CW opens an LCD number table");
        eq(t.table().rows(),4,"initial four editable x rows");
        eq(t.table().value(3,0),"","fourth x row blank");
        t.key("TOOLS");
        eq(t.options()[0],"Table Range","Table Range first in TOOLS");
        eq(t.options()[1],"Define f(x)/g(x)","Definition tools after range");
        t.key("MENU_PICK:0");
        eq(t.formTitle(),"TABLE • Range","Table Range editor opened");
        ok(t.formFlag("tableRangeParameters"),"Table Range uses LCD multi-row editor");
        ok((Boolean)field(CalculatorSkin.class,"entryDistributionParameters").get(t.lcd),"all table parameters share same LCD screen");
        eq(t.lcdAction(),"Execute","Table uses Execute not Confirm");
        String[] range=t.formValues();range[0]="1";range[1]="4";range[2]="1";
        t.key("DOWN");t.key("DOWN");t.key("DOWN");
        ok(t.formFlag("distributionExecuteSelected"),"Execute selected via DOWN");
        t.key("EXE");
        ok(t.lcd.isNumberTableOpen(),"range result returns to table");
        eq(t.table().rows(),4,"four generated range rows");
        eq(t.table().value(3,0),"4","range uses correct final x");
        t.key("AC");eq(t.table().rows(),4,"AC resets four editable rows");
        t.key("TABLE_PICK:3:0");t.key("7");
        ok(t.form()!=null,"typing fourth x opens editor");
        eq(t.formValues()[0],"7","new x replaces blank row");
        t.key("EXE");
        eq(t.table().rows(),5,"typing last x appends next empty row");
        eq(t.table().value(3,0),"7","entered x retained");
        eq(t.table().value(4,0),"","appended row blank");
        t.key("TABLE_PICK:3:0");t.key("CATALOG");
        eq(t.title(),"CATALOG","Table CATALOG shown");
        eq(t.options().length,1,"Table CATALOG only shows contextual store group");
        eq(t.options()[0],"A=","Table CATALOG store label");
        t.key("MENU_PICK:0");eq(t.options()[0],"Store","Table submenu Store");
        t.key("MENU_PICK:0");eq(t.options()[0],"A","register list appears");
        t.key("MENU_PICK:0");
        ok(t.lcd.isNumberTableOpen(),"Store returns to table");
        // Spreadsheet preserves the CW 4-column viewport as the cursor moves left.
        t.key("HOME");t.key("APP:3");
        ok(t.lcd.isSheetOpen(),"Spreadsheet LCD open");
        eq(t.lcd.selectedCell(),"A1","start A1");
        eq(t.lcd.visibleSheetRows(),4,"four visible spreadsheet rows");
        eq(t.lcd.firstSheetColumn(),0,"initial A-D viewport");
        t.key("3");eq(t.formValues()[0],"3","first key starts fresh cell editor");
        t.key("EXE");
        eq(t.sheet().get("A1"),"3.0","saved A1 numeric value");
        eq(t.lcd.selectedCell(),"A2","EXE advances to next row");
        t.key("4");t.key("EXE");eq(t.lcd.selectedCell(),"A3","second entry advances to A3");
        t.key("5");t.key("EXE");eq(t.lcd.selectedCell(),"A4","third entry advances to A4");
        t.key("UP");t.key("UP");t.key("UP");
        eq(t.lcd.selectedCell(),"A1","UP returns to A1");
        t.key("TOOLS");
        eq(Arrays.asList(Arrays.copyOf(t.options(),4)),
                Arrays.asList("Fill Formula","Fill Value","Edit Cell","Available Memory"),
                "CW Spreadsheet TOOLS first page sequence");
        t.key("MENU_PICK:1");
        eq(t.formTitle(),"Fill Value","Fill Value editor");
        ok(t.formFlag("spreadsheetFillParameters"),"Fill Value one-LCD parameter list");
        eq(t.lcdAction(),"Confirm","Spreadsheet uses Confirm action");
        String[] fill=t.formValues();
        eq(fill[0],"","no invented default formula");
        eq(fill[1],"A1:A1","default range starts at selected cell");
        fill[0]="A1*2";fill[1]="C1:C3";
        t.key("DOWN");t.key("DOWN");
        ok(t.formFlag("distributionExecuteSelected"),"Confirm reachable by DOWN");
        t.key("EXE");
        ok(t.lcd.isSheetOpen(),"fill returns to spreadsheet grid");
        eq(t.sheet().get("C1"),"6.0","fill value C1");
        eq(t.sheet().get("C2"),"8.0","relative reference advances C2");
        eq(t.sheet().get("C3"),"10.0","relative reference advances C3");
        eq(t.lcd.selectedCell(),"A1","fill preserves selected cell");
        for(int i=0;i<4;i++)t.key("RIGHT");
        eq(t.lcd.selectedCell(),"E1","right navigation reaches E1");
        eq(t.lcd.firstSheetColumn(),1,"view shifts to B-E for E");
        t.key("LEFT");eq(t.lcd.selectedCell(),"D1","E->D cursor");
        eq(t.lcd.firstSheetColumn(),1,"B-E view retained when moving to D");
        t.key("LEFT");t.key("LEFT");
        eq(t.lcd.firstSheetColumn(),1,"B-E view retained through B");
        t.key("LEFT");
        eq(t.lcd.selectedCell(),"A1","return to A1");
        eq(t.lcd.firstSheetColumn(),0,"A-D view restores at A");
        // CATALOG is context-sensitive: the grid stores its selected value;
        // formula-only operations appear while an editor is active.
        t.key("CATALOG");
        eq(t.options()[0],"A=","Spreadsheet grid has contextual A= store group");
        t.key("MENU_PICK:0");
        eq(t.options()[0],"Store","Spreadsheet A= Store submenu");
        t.key("MENU_PICK:0");
        eq(t.options()[0],"A","Spreadsheet store offers variable A");
        t.key("BACK");t.key("BACK");t.key("BACK");
        t.key("EXE");t.key("CATALOG");
        eq(t.options()[0],"Spreadsheet","Formula editor has Spreadsheet functions");
        t.key("MENU_PICK:0");
        eq(Arrays.asList(Arrays.copyOf(t.options(),5)),
                Arrays.asList("Min(","Max(","Mean(","Sum(",":"),
                "physical Spreadsheet formula CATALOG functions");
        System.out.println("PASS: "+n+" v4.10 Table and Spreadsheet production/UI assertions");
    }
}
