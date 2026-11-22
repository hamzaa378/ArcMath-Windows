package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;

/** Regression scenarios for actual Android-form workflows, not mere math parity. */
public final class V423WorkflowTest {
    private static int n;
    static void check(boolean b,String message){n++;if(!b)throw new AssertionError(message);}
    static void keys(AndroidModeFlow f,String... actions){for(String s:actions){
        if(f.isCwProfile()&&f.stage()==AndroidModeFlow.Stage.MENU&&s.matches("[1-9]"))
            f.press("MENU_PICK:"+(Integer.parseInt(s)-1));
        else f.press(s);
    }}
    static void stage(AndroidModeFlow f,AndroidModeFlow.Stage s){
        check(f.stage()==s,"Expected "+s+", got "+f.stage()+" / "+f.fullText()+" / "+f.notice());
    }
    static void form(AndroidModeFlow f,String... data){
        stage(f,AndroidModeFlow.Stage.FORM);
        for(String s:data){
            keys(f,"AC");for(char c:s.toCharArray())f.press(Character.toString(c));
            f.press("EXE");
        }
        if(f.stage()==AndroidModeFlow.Stage.FORM)f.press("EXE");
        check(f.notice().isEmpty(),"Form failed: "+f.notice()+" / "+f.fullText());
    }
    static void sheet(DesktopModel model){
        model.selectMode("Spreadsheet");
        AndroidModeFlow f=new AndroidModeFlow(model);
        stage(f,AndroidModeFlow.Stage.SHEET);
        keys(f,"EXE");form(f,"=2+3");stage(f,AndroidModeFlow.Stage.SHEET);
        check(f.sheet().displayed("A1")==5,"Spreadsheet formula evaluation");
        keys(f,"UP","TOOLS","5");stage(f,AndroidModeFlow.Stage.SHEET_PICK);
        check(f.view().footer.contains("Copy A1"),"Copy toolbar prompt");
        keys(f,"DOWN","EXE");stage(f,AndroidModeFlow.Stage.SHEET_PICK);
        check(f.sheet().displayed("A2")==5,"Copy via destination selection");
        keys(f,"EXE");check(f.sheet().displayed("A3")==5,"Repeat copying without leaving sheet");
        keys(f,"BACK");stage(f,AndroidModeFlow.Stage.SHEET);
        keys(f,"UP","UP","UP","TOOLS","6");stage(f,AndroidModeFlow.Stage.SHEET_PICK);
        keys(f,"RIGHT","EXE");stage(f,AndroidModeFlow.Stage.SHEET);
        check(f.sheet().get("B1").equals("=2+3"),"Cut changes destination");
        check(f.sheet().get("A1").isEmpty(),"Cut clears source");
        // Grab pauses the formula field, selects the reference using the actual sheet, and resumes.
        keys(f,"LEFT","UP","EXE");stage(f,AndroidModeFlow.Stage.FORM);
        keys(f,"AC","=");
        keys(f,"SHEET_GRAB");stage(f,AndroidModeFlow.Stage.SHEET_GRAB);
        keys(f,"RIGHT","EXE");stage(f,AndroidModeFlow.Stage.FORM);
        check(f.fullText().contains("=B1"),"Grab inserts selected cell reference");
        keys(f,"EXE");stage(f,AndroidModeFlow.Stage.SHEET);
        check(f.sheet().displayed("A1")==5,"Grabbed cell reference evaluates");
        // CATALOG on a selected Spreadsheet cell should follow A= > Store.
        keys(f,"LEFT","UP","CATALOG");stage(f,AndroidModeFlow.Stage.MENU);
        keys(f,"1","1","1");stage(f,AndroidModeFlow.Stage.SHEET);
        check(Math.abs(model.variable("a").re-5)<1e-12,"Spreadsheet CATALOG stores A1 value in register A");
        // Original Android CATALOG > Spreadsheet > Grab in formula context.
        keys(f,"EXE");stage(f,AndroidModeFlow.Stage.FORM);
        keys(f,"AC","=","CATALOG","1","6");stage(f,AndroidModeFlow.Stage.SHEET_GRAB);
        keys(f,"RIGHT","EXE");stage(f,AndroidModeFlow.Stage.FORM);
        check(f.fullText().contains("=B1"),"CATALOG Grab uses real Android CatalogModel");
        keys(f,"BACK");stage(f,AndroidModeFlow.Stage.SHEET);
        // Empty source should not open Copy destination picker.
        keys(f,"RIGHT","RIGHT","TOOLS","5");stage(f,AndroidModeFlow.Stage.SHEET);
        check(f.notice().contains("nonempty"),"Empty copy request rejected");
    }
    static void solver(DesktopModel model){
        model.selectMode("Equation");AndroidModeFlow f=new AndroidModeFlow(model);
        keys(f,"3");stage(f,AndroidModeFlow.Stage.FORM);
        keys(f,"x","x²","−","2","EXE");stage(f,AndroidModeFlow.Stage.MENU);
        check(f.fullText().contains("x"),"Solver detects x in equation");
        check(!f.fullText().contains("z"),"Solver does not offer unused variable z");
        keys(f,"1");stage(f,AndroidModeFlow.Stage.FORM);
        form(f,"1");stage(f,AndroidModeFlow.Stage.RESULT);
        check(f.fullText().contains("1.414"),"Solver finds sqrt(2)");
        check(Math.abs(model.variable("x").re-Math.sqrt(2))<1e-8,"Solver stores x");
        check(Math.abs(model.answer().re-Math.sqrt(2))<1e-8,"Solver updates Ans");
        keys(f,"BACK");stage(f,AndroidModeFlow.Stage.FORM);
        check(f.fullText().contains("Initial Value"),"Solver BACK returns to initial value");
        // Invalid equations must keep their editing field rather than masquerade as a solved result.
        f=new AndroidModeFlow(model);keys(f,"3");stage(f,AndroidModeFlow.Stage.FORM);
        keys(f,"AC","=","EXE");stage(f,AndroidModeFlow.Stage.FORM);
        check(f.notice().startsWith("ERROR:"),"Invalid equation reported without losing editor");
        // Android BACK from target selection restores equation with last input.
        f=new AndroidModeFlow(model);keys(f,"3","x","x²","−","2","EXE");
        stage(f,AndroidModeFlow.Stage.MENU);
        keys(f,"BACK");stage(f,AndroidModeFlow.Stage.FORM);
        check(f.fullText().contains("x^2-2"),"BACK restores editable equation");
    }
    static void coefficients(DesktopModel model){
        model.selectMode("Equation");AndroidModeFlow f=new AndroidModeFlow(model);
        keys(f,"2","1");stage(f,AndroidModeFlow.Stage.GRID);
        keys(f,"2","EXE","3","EXE","4");
        check(f.grid().editing(),"Last polynomial coefficient still being typed");
        keys(f,"EXE");stage(f,AndroidModeFlow.Stage.GRID);
        check(!f.grid().editing(),"First EXE commits final CW coefficient");
        keys(f,"EXE");stage(f,AndroidModeFlow.Stage.RESULT);
        // AC in a CW coefficient grid resets the complete grid, not one cell.
        keys(f,"BACK");stage(f,AndroidModeFlow.Stage.GRID);
        keys(f,"AC");
        check(f.grid().text(0,0).equals("0")&&f.grid().text(0,1).equals("0")&&f.grid().text(0,2).equals("0"),
              "CW AC resets all equation coefficients");
        f=new AndroidModeFlow(model);model.selectMode("Ratio");f=new AndroidModeFlow(model);
        keys(f,"1");stage(f,AndroidModeFlow.Stage.GRID);
        keys(f,"8","EXE","9","AC");
        check(f.grid().text(0,0).equals("1")&&f.grid().text(0,1).equals("1"),
            "CW AC restores original Ratio ones");
    }
    static void profiles(){
        DesktopModel model=new DesktopModel();
        for(CalculatorProfile p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            model.switchCalculatorProfile(p);sheet(model);solver(model);coefficients(model);
        }
        model.switchCalculatorProfile(CalculatorProfile.ES);
        check(model.modes().length==8,"Original ES eight modes preserved");
        check(!model.enhanced(),"Enhanced features isolated from ES");
    }
    public static void main(String[] args){profiles();System.out.println("PASS: "+n+" v4.23 Spreadsheet and CW/Enhanced Solver physical workflow checks");}
}
