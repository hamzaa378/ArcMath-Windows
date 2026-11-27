package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;

/** Windows-host regression: no Android SDK or emulator is required. */
public final class V4273WindowsCoefficientParityTest {
    private static int checks;
    private static void ok(boolean value,String label){checks++;if(!value)throw new AssertionError(label);}
    private static AndroidModeFlow open(String mode,DesktopModel model){
        model.selectMode(mode);return new AndroidModeFlow(model);
    }
    private static void press(AndroidModeFlow f,String... keys){
        for(String k:keys){f.press(k);ok(!f.notice().startsWith("ERROR:"),"Key "+k+" in "+f.stage()+": "+f.notice());}
    }
    private static DesktopModel cw(){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);return m;
    }
    private static void inequality(){
        AndroidModeFlow f=open("Inequality",cw());
        press(f,"MENU_PICK:2","MENU_PICK:3");
        ok(f.grid().columns==5,"Quartic has 5 editable coefficients");
        press(f,"GRID_PICK:0:3","9");
        ok("9".equals(f.grid().text(0,3)),"Direct touch changes fourth coefficient");
        press(f,"BACK");
        ok("INEQUALITY • TYPE".equals(f.view().title),"BACK restores sign menu");
        ok(f.view().selected==3,"Selected less-than-equal sign restored");
        press(f,"BACK");
        ok("INEQUALITY • DEGREE".equals(f.view().title),"Second BACK restores degree menu");
        ok(f.view().selected==2,"Degree selection retained in parent menu");
    }
    private static void equation(boolean decimal){
        DesktopModel m=cw();
        if(decimal)m.selectInputOutput(1);
        AndroidModeFlow f=open("Equation",m);
        press(f,"MENU_PICK:0","MENU_PICK:0");
        double[][] data={{2,0,1},{0,3,1}};
        for(int r=0;r<2;r++)for(int c=0;c<3;c++)f.grid().set(r,c,Double.toString(data[r][c]));
        press(f,"EXE");
        ok(f.stage()==AndroidModeFlow.Stage.RESULT,"Coefficient execution opens results");
        String[] pages=f.resultPages();
        ok(pages.length==2,"Two solution pages");
        ok(pages[0].contains(decimal?"0.5":"1/2"),"Correct output format: "+pages[0]);
        press(f,"EXE");
        ok(f.stage()==AndroidModeFlow.Stage.RESULT,"EXE moves to second solution");
        press(f,"AC");
        ok(f.stage()==AndroidModeFlow.Stage.GRID,"AC restores coefficient editor");
        ok("2.0".equals(f.grid().text(0,0)),"Existing coefficient preserved");
        press(f,"BACK");
        ok("SIMUL EQUATION".equals(f.view().title),"CW BACK returns to chosen operation menu");
        ok(f.view().selected==0,"Rebuilt child menu starts at first item");
    }
    private static void error(){
        AndroidModeFlow f=open("Ratio",cw());press(f,"MENU_PICK:0");
        f.grid().set(0,1,"0");f.grid().set(0,2,"1");
        press(f,"EXE");
        ok("Math ERROR".equals(f.resultPages()[0]),"Error mapped to Android LCD label");
        press(f,"BACK");
        ok(f.stage()==AndroidModeFlow.Stage.GRID,"Return from error to grid");
        ok("0".equals(f.grid().text(0,1)),"Invalid input retained for correction");
    }
    public static void main(String[] args){
        inequality();equation(false);equation(true);error();
        System.out.println("PASS: "+checks+" v4.26.13 Windows coefficient input/output/return assertions");
    }
}
