package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;

/** Regression gates for the Android 4.21.37 behavior imported into desktop. */
public final class V4263Android42137ParityTest {
    private static int n;
    private static void check(boolean yes,String meaning){n++;if(!yes)throw new AssertionError(meaning);}
    private static void near(double expected,double actual,String meaning){check(Math.abs(expected-actual)<1e-9,meaning+" expected="+expected+" actual="+actual);}
    public static void main(String[] args)throws Exception {
        // CwCatalogData itself is Android production source, not a desktop copy.
        check(CwCatalogData.CONVERSION_NAMES[6][2].equals("J→cal₁₅"),"latest CW energy order");
        near(1.,CwCatalogData.convert(6,2,4.1855),"energy J -> cal direction");
        near(4.1855,CwCatalogData.convert(6,3,1),"energy cal -> J direction");
        check(CwCatalogData.applyExpression(0,0,"").contains("ans"),"implicit Ans CW conversion");
        check(UnitConversions.applyExpression(0,"").contains("ans"),"implicit Ans ES conversion");
        check(UnitConversions.presentation(0,"").startsWith("Ans"),"ES conversion is an LCD token");
        check(CwCatalogData.presentation(0,0,"").startsWith("Ans"),"CW conversion is an LCD token");
        DesktopModel m=new DesktopModel();
        m.restoreAnswer(Complex.real(2));
        m.insertEsConversion(0);
        check(m.lcdInput().equals("Ansin→cm"),"ES display label, not raw factor");
        check(!m.input().equals(m.lcdInput()),"unrounded computation separate from LCD");
        m.evaluate();near(5.08,m.answer().re,"ES conversion with empty operand uses Ans");
        m.setInput("7");check(m.lcdInput().equals("7"),"manual edit removes conversion token");
        m.insertEsConversion(32);
        check(m.lcdInput().contains("°F"),"ES temperature conversion label");
        m.setInput("0");m.insertEsConversion(33);m.evaluate();near(32,m.answer().re,"Celsius to Fahrenheit");
        m.switchCalculatorProfile(CalculatorProfile.CW);
        m.restoreAnswer(Complex.real(3));m.insertCwConversion(0,0);
        check(m.lcdInput().equals("Ansin→cm"),"CW display label with Ans");
        m.evaluate();near(7.62,m.answer().re,"CW conversion with Ans");
        m.setInput("4.1855");m.insertCwConversion(6,2);m.evaluate();near(1.,m.answer().re,"CW Energy conversion correct");
        m.setInput("1");m.insertCwConversion(6,3);m.evaluate();near(4.1855,m.answer().re,"CW reverse conversion correct");
        m.setInput("6");m.insertCwConversion(0,0);m.press("7");
        check(m.lcdInput().equals(m.input()),"physical key invalidates old token");
        // Result definitions must be isolated between scientific profiles.
        m.tableF="x+1";m.tableG="x^2";
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        check(m.tableF.isEmpty()&&m.tableG.isEmpty(),"Enhanced does not inherit CW f/g");
        m.tableF="x+10";m.tableG="x^3";
        m.switchCalculatorProfile(CalculatorProfile.ES);
        check(!m.tableF.equals("x+1")&&!m.tableF.equals("x+10"),"ES does not inherit CW/Enhanced f");
        m.tableF="x-3";m.tableG="x+9";
        m.switchCalculatorProfile(CalculatorProfile.CW);
        check(m.tableF.equals("x+1")&&m.tableG.equals("x^2"),"CW f/g retained");
        m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        check(m.tableF.equals("x+10")&&m.tableG.equals("x^3"),"Enhanced f/g retained");
        m.switchCalculatorProfile(CalculatorProfile.ES);
        check(m.tableF.equals("x-3")&&m.tableG.equals("x+9"),"ES f/g retained");
        Path dir=Files.createTempDirectory("v4263-android-");
        try {
            DesktopStateStore state=new DesktopStateStore(dir.resolve("saved.properties"));
            state.save(m);
            DesktopModel restored=new DesktopModel();
            check(state.load(restored),"saved profile state loaded");
            check(restored.tableF.equals("x-3"),"saved ES function restored");
            restored.switchCalculatorProfile(CalculatorProfile.CW);
            check(restored.tableF.equals("x+1")&&restored.tableG.equals("x^2"),"CW functions survive restart");
            restored.switchCalculatorProfile(CalculatorProfile.ENHANCED);
            check(restored.tableF.equals("x+10")&&restored.tableG.equals("x^3"),"Enhanced functions survive restart");
            // Old schema-1 settings, from desktop 4.26.2, must migrate only into the original profile.
            Properties legacy=new Properties();legacy.setProperty("schema","1");legacy.setProperty("profile","CW");
            legacy.setProperty("table.f","x*91");legacy.setProperty("table.g","x*92");
            try(var out=Files.newOutputStream(dir.resolve("legacy.properties"))){legacy.store(out,"old config");}
            DesktopModel migrated=new DesktopModel();
            check(new DesktopStateStore(dir.resolve("legacy.properties")).load(migrated),"old state loads");
            check(migrated.tableF.equals("x*91"),"migration honors original CW profile");
            migrated.switchCalculatorProfile(CalculatorProfile.ENHANCED);
            check(!migrated.tableF.equals("x*91"),"no migration leak into Advanced");
        }finally{
            try(var entries=Files.list(dir)){for(Path p:entries.toList())Files.deleteIfExists(p);}
            Files.deleteIfExists(dir);
        }
        // The desktop Table data grid is the actual Android NumberTable class.
        DesktopModel table=new DesktopModel();table.switchCalculatorProfile(CalculatorProfile.CW);
        table.selectMode("Table");HardwareModeSession session=new HardwareModeSession(table,new DesktopModeService(table));
        check(session.touchTableCell(0,0),"touch x column selects native entry directly");
        check(session.screen()==HardwareModeSession.Screen.ANDROID_FORM &&
            session.view().title.equals("TABLE • x(1)"),
            "x editing follows Android one-field LCD modal");
        session.press("2");session.press("EXE");
        check(table.storedNumberTable.value(0,0).equals("2"),"direct x entry commits value");
        check(table.storedNumberTable.value(0,1).equals("ERROR"),"undefined f(x) shows ERROR, not blank");
        check(table.storedNumberTable.value(0,2).equals("ERROR"),"undefined g(x) shows ERROR, not blank");
        check(session.touchTableHeader(1),"function header retains its direct edit workflow");
        DesktopModel menuModel=new DesktopModel();
        List<String> chosen=new ArrayList<>();DeviceMenuController menu=new DeviceMenuController(menuModel,chosen::add);
        menu.esConversions();check(menu.isOpen()&&menu.view().entries.length==UnitConversions.NAMES.length,
            "ES SHIFT+8 original conversion catalog entries");
        menu.press("1");check(chosen.equals(List.of("ES_CONVERT:0")),"ES conversion dispatch command");
        check(!menu.isOpen(),"conversion submenu closes after choosing token");
        System.out.println("PASS: "+n+" Android 4.21.37 Windows source, unit conversion, Table and cross-profile persistence assertions");
    }
}
