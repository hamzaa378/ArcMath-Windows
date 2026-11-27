package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.CatalogModel;
import com.novacalc.app.math.NumberTable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Behavioral checks against MainActivity.tableStepValue,
 * statisticsCatalogValue, CalculatorSkin.showStatisticsResultDetail and
 * the Android CatalogModel category tree. Does not imply physical device UI parity. */
public final class V4266AndroidTableStatisticsCatalogTest {
    private static int checks;
    private static void check(boolean condition,String description){
        checks++;
        if(!condition)throw new AssertionError(description);
    }
    private static void pick(HardwareModeSession s,int row){s.press("MENU_PICK:"+row);}
    private static HardwareModeSession start(DesktopModel m,String mode){
        m.selectMode(mode);
        return new HardwareModeSession(m,new DesktopModeService(m));
    }
    private static void keys(HardwareModeSession s,String value){
        for(char c:value.toCharArray())s.press(String.valueOf(c));
    }
    public static void main(String[] args){
        DesktopModel model=new DesktopModel();
        model.switchCalculatorProfile(CalculatorProfile.CW);
        model.tableStep=.5;
        HardwareModeSession table=start(model,"Table");
        check(table.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"CW Table opens native NumberTable");
        check(model.storedNumberTable.rows()==4,"CW Table begins with four blank x rows");
        check(model.storedNumberTable.value(0,0).isEmpty(),"First x row is initially undefined");
        check(table.view().grid.headings[0].equals("x"),"Android x header");
        table.press("+");
        check(model.storedNumberTable.value(0,0).isEmpty(),"Row one plus must not enter x input");
        keys(table,"2");table.press("EXE");
        check("2".equals(model.storedNumberTable.value(0,0)),"First x saved");
        // Hardware reference replaces the old Android-derived ERROR expectation.
        check(model.storedNumberTable.value(0,1).isEmpty(),"Unregistered function leaves result cell blank");
        check(model.storedNumberTable.row()==0,"Android Table x form EXE retains selected x row");
        table.press("DOWN");
        table.press("+");
        check("2.5".equals(model.storedNumberTable.value(1,0)),"Plus uses configured range step");
        check(model.storedNumberTable.row()==1,"Step action does not move selected row");
        table.press("DOWN");table.press("−");
        check("2".equals(model.storedNumberTable.value(2,0)),"Minus subtracts configured step");
        table.press("DOWN");table.press("+");
        check("2.5".equals(model.storedNumberTable.value(3,0)),"Last x row can use + step");
        check(model.storedNumberTable.rows()==5,"Nonempty last x appends blank editor row");
        check(model.storedNumberTable.value(4,0).isEmpty(),"Appended row starts blank");
        table.press("RIGHT");
        String savedX=model.storedNumberTable.value(3,0);
        table.press("+");table.press("−");table.press("7");
        check(savedX.equals(model.storedNumberTable.value(3,0)),"Calculated column ignores x row-step keys");
        table.press("LEFT");
        table.press("DEL");
        check(model.storedNumberTable.rows()==4,"DEL removes whole selected row");
        table.press("TOOLS");
        check(Arrays.equals(table.view().lines,new String[]{"Table Range","Define f(x)/g(x)","Table Type","Edit","Recalculate"}),
            "Table TOOLS original five-item order");
        table.press("BACK");
        check(table.screen()==HardwareModeSession.Screen.ANDROID_TABLE,"BACK from Table TOOLS restores grid");
        model.tableType=NumberTable.G_ONLY; // range/type policy must be tested through a fresh Table controller
        table.press("AC");
        check(model.tableF.isEmpty()&&model.tableG.isEmpty(),"AC clears f and g");
        check(model.tableStep==.5,"AC retains configured step");
        check(model.storedNumberTable.rows()==4,"AC clears observations to four blank rows");

        HardwareModeSession stat=start(model,"Statistics");
        pick(stat,0);
        check(stat.screen()==HardwareModeSession.Screen.STAT_GRID,"CW 1-variable data entry");
        for(int n:new int[]{2,4,6,8}){keys(stat,Integer.toString(n));stat.press("EXE");}
        stat.press("EXE");pick(stat,0);
        check(stat.screen()==HardwareModeSession.Screen.STAT_RESULTS,"CW statistics results opened");
        String[] originalRows=stat.view().lines.clone();
        check(Arrays.stream(originalRows).anyMatch(s->s.contains("x̄ = 5")),"mean row matches original statistics engine");
        check(stat.touchStatsResult(0),"Tapping a valid result opens full value detail");
        check(stat.screen()==HardwareModeSession.Screen.STAT_DETAIL,"Result detail is its own LCD view");
        check(stat.view().title.startsWith("STAT • "),"Result detail uses Android style heading");
        check(Arrays.asList(stat.view().lines).contains("Full value:"),"Full value visible in detail page");
        check(!stat.touchStatsResult(100),"Result-detail taps cannot mutate out-of-range row");
        stat.press("BACK");
        check(stat.screen()==HardwareModeSession.Screen.STAT_RESULTS,"BACK from detail returns to results");
        check(Arrays.equals(stat.view().lines,originalRows),"Full results retained exactly after detail");
        stat.press("BACK");
        check(stat.screen()==HardwareModeSession.Screen.STAT_GRID,"BACK from results returns to saved observations");
        check(stat.statisticsTable().value(0,0)==2.0,"Detail navigation does not change observations");
        stat.press("EXE");pick(stat,1);
        check(stat.screen()==HardwareModeSession.Screen.STAT_CALC,"CW one-variable statistics calc");
        stat.press("CATALOG");
        CatalogModel.Item root=CatalogModel.root("Statistics",true,false);
        check(stat.screen()==HardwareModeSession.Screen.STAT_CATALOG,"CW Statistics Calc uses categorized catalog");
        check(Arrays.equals(stat.view().lines,root.entries()),"CW catalog root titles match Android source");
        check(stat.view().menuChildren.length==root.entries().length,"Every root category has child indicator");
        check(stat.view().menuChildren[0],"Statistics category opens via RIGHT");
        stat.press("RIGHT");
        check(stat.view().title.contains("Statistics"),"RIGHT enters Android Statistics category");
        stat.press("DOWN");
        check(stat.selection()==1,"Select Mean/Var category");
        stat.press("RIGHT");
        check(stat.view().lines[0].equals("x̄"),"Mean/Var uses original Android first xbar entry");
        stat.press("LEFT");
        check(stat.selection()==1,"LEFT returns to selected parent row");
        stat.press("RIGHT");
        stat.press("EXE");
        check(stat.screen()==HardwareModeSession.Screen.STAT_CALC,"Stat variable inserts and returns to calculation LCD");
        check(Arrays.stream(stat.view().lines).anyMatch(s->s.contains("meanX")),"Android meanX token inserted, not frozen numeric literal");
        stat.press("EXE");
        check(Arrays.stream(stat.view().lines).anyMatch(s->s.contains("= 5")),"Live Stat Calc expression evaluates current data");
        check(model.input().isEmpty(),"Statistics catalog must not alter Calculate expression");

        // Verify ES remains on its own SHIFT+1 / Data / Sum / Var menus.
        model.switchCalculatorProfile(CalculatorProfile.ES);
        HardwareModeSession es=start(model,"STAT");
        es.press("1");es.press("CATALOG");
        check(es.screen()==HardwareModeSession.Screen.STAT_TOOLS,"ES STAT editor does not display CW category tree");
        check(es.view().lines.length==7,"ES STAT editor retains seven entries");
        es.press("AC");es.press("AC");
        check(es.screen()==HardwareModeSession.Screen.STAT_CALC,"ES AC enters STAT calculation LCD");
        es.press("CATALOG");
        check(es.screen()==HardwareModeSession.Screen.STAT_CATALOG,"ES Calc legacy statistics values catalog retained");
        check(es.view().lines[0].equals("meanX"),"ES simple Statistics tokens unchanged");

        // Same Android CatalogModel drives the desktop scientific root menu.
        model.switchCalculatorProfile(CalculatorProfile.CW);
        model.selectMode("Calculate");
        List<String> commands=new ArrayList<>();
        DeviceMenuController catalog=new DeviceMenuController(model,commands::add);
        catalog.catalog(false);
        CatalogModel.Item rootCalc=CatalogModel.root("Calculate",true,false);
        check(Arrays.equals(catalog.view().entries,rootCalc.entries()),"CW Calculate catalog original Android inventory");
        for(int i=0;i<rootCalc.entries().length;i++){
            check(catalog.view().children[i]==rootCalc.child(i).isGroup(),"Nested icon matches Android child flag "+i);
        }
        catalog.choose(0);
        catalog.press("BACK");
        check(catalog.view().selected==0,"Catalog BACK retains parent selection");
        catalog.close();
        check(!catalog.isOpen(),"Catalog releases menu on closing");
        System.out.println("PASS: "+checks+" v4.26.6 Android Table, Statistics result detail, and categorized Catalog checks");
    }
}
