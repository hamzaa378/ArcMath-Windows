package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.CalculatorGrid;
import com.novacalc.app.math.NumberTable;
import java.util.Arrays;

/** Model-wide LCD interaction parity checks against the v4.18.3 Android flow.
 * All computations use the copied Android math classes and the original AST. */
public final class CrossProfileAndroidFlowTest {
    private static int checks;
    private static void ok(boolean cond,String detail){checks++;if(!cond)throw new AssertionError(detail);}
    private static void key(AndroidModeFlow f,String... keys){for(String k:keys){
        // Old tests used CW numbered-menu shortcuts. Represent those as a
        // synthetic tapped menu item; the physical CW digit path is separately tested.
        if(f.isCwProfile()&&f.stage()==AndroidModeFlow.Stage.MENU&&k.matches("[1-9]"))
            f.press("MENU_PICK:"+(Integer.parseInt(k)-1));
        else f.press(k);
    }}
    private static AndroidModeFlow flow(DesktopModel m,String mode){m.selectMode(mode);return new AndroidModeFlow(m);}
    private static void stage(AndroidModeFlow f,AndroidModeFlow.Stage stage){
        ok(f.stage()==stage,"Mode "+f.fullText()+" expected stage "+stage+" got "+f.stage()+" ("+f.notice()+")");
    }
    private static void contains(AndroidModeFlow f,String text){
        ok(f.fullText().contains(text),"Missing '"+text+"' in "+f.fullText()+" / error="+f.notice());
    }
    private static void entry(AndroidModeFlow f,String value){
        key(f,"AC");
        for(char c:value.toCharArray())f.press(Character.toString(c));
    }
    private static void form(AndroidModeFlow f,String... values){
        stage(f,AndroidModeFlow.Stage.FORM);
        for(String v:values){entry(f,v);f.press("EXE");}
        if(f.stage()==AndroidModeFlow.Stage.FORM)f.press("EXE");
        ok(f.notice().isEmpty(),"Invalid form: "+f.notice()+" / "+f.fullText());
    }
    private static void grid(AndroidModeFlow f,String... values){
        stage(f,AndroidModeFlow.Stage.GRID);
        CalculatorGrid g=f.grid();ok(g.rows*g.columns==values.length,"Wrong grid dimensions "+g.rows+"x"+g.columns);
        for(int i=0;i<values.length;i++){
            // Android coefficient grids replace the selected zero as soon as typing starts.
            // AC on a CW coefficient grid resets *all* coefficients, so do not
            // clear each cell before entering the next value.
            for(char c:values[i].toCharArray())f.press(Character.toString(c));
            f.press("EXE");
            if(i==values.length-1&&f.stage()==AndroidModeFlow.Stage.GRID)f.press("EXE");
            ok(f.notice().isEmpty(),"Invalid grid: "+f.notice()+" / "+f.fullText());
        }
    }
    private static void checkES(DesktopModel m){
        m.switchCalculatorProfile(CalculatorProfile.ES);
        ok(m.modes().length==8,"ES must retain eight modes");
        for(String mode:m.modes()){
            m.selectMode(mode);
            if(m.supportsScalarEntry()){
                m.setInput(mode.equals("CMPLX")?"3+4i":"2+3*4");m.evaluate();
                ok(m.showingResult()&&!m.result().startsWith("ERROR"),"ES scalar AST "+mode);
            } else {
                AndroidModeFlow f=new AndroidModeFlow(m);
                ok(!f.view().title.isBlank(),"ES LCD screen "+mode);
            }
        }
        AndroidModeFlow f=flow(m,"TABLE");stage(f,AndroidModeFlow.Stage.FORM);
        form(f,"x^2","0","2","1");stage(f,AndroidModeFlow.Stage.TABLE);
        ok(f.numberTable().rows()==3,"ES generated table has 3 rows");
        ok(f.numberTable().value(2,1).equals("4"),"ES f(2)=4");
        f=flow(m,"EQN");stage(f,AndroidModeFlow.Stage.MENU);contains(f,"aX+bY=c");
        key(f,"1");stage(f,AndroidModeFlow.Stage.GRID);
        grid(f,"1","1","5","1","-1","1");stage(f,AndroidModeFlow.Stage.RESULT);
        contains(f,"x = 3");contains(f,"y = 2");
        f=flow(m,"MATRIX");key(f,"1");stage(f,AndroidModeFlow.Stage.MENU);
        contains(f,"MATRIX SIZE");key(f,"5");grid(f,"1","2","3","4");
        stage(f,AndroidModeFlow.Stage.EXPRESSION);ok(m.storedMatrices.containsKey("MatA"),"Matrix editor closes and saves MatA");
        f=flow(m,"VECTOR");key(f,"1");key(f,"2");grid(f,"3","4");
        stage(f,AndroidModeFlow.Stage.EXPRESSION);ok(m.storedVectors.containsKey("VctA"),"Vector editor closes and saves VctA");
        f=flow(m,"BASE-N");stage(f,AndroidModeFlow.Stage.EXPRESSION);
        key(f,"log","1","0","1","0","EXE");stage(f,AndroidModeFlow.Stage.EXPRESSION);contains(f,"1010");key(f,"x²");contains(f,"10");
    }
    private static void checkCW(DesktopModel m,CalculatorProfile profile){
        m.switchCalculatorProfile(profile);
        ok(m.modes().length==13,"CW/Enhanced must retain 13 apps");
        ok(m.cwLayout(),"CW layout required");
        for(String mode:m.modes()){
            m.selectMode(mode);
            if(m.supportsScalarEntry()){
                m.setInput(mode.equals("Complex")?"1+2i":"1+2");m.evaluate();
                ok(!m.result().startsWith("ERROR"),"CW scalar AST "+mode);
            } else {
                AndroidModeFlow f=new AndroidModeFlow(m);
                ok(f.stage()!=null&&f.view().title!=null,"LCD mode opens "+mode);
                ok(m.input().isEmpty(),"Structured app must not corrupt AST input: "+mode);
            }
        }
        AndroidModeFlow f=flow(m,"Table");stage(f,AndroidModeFlow.Stage.TABLE);
        ok(f.numberTable().rows()==4&&f.numberTable().columns()==3,"CW Table 4-row editable dual table");
        key(f,"2","EXE");ok(f.numberTable().value(0,0).equals("2"),"CW Table physical x entry");
        key(f,"TOOLS");stage(f,AndroidModeFlow.Stage.MENU);contains(f,"Table Range");
        key(f,"2","1");form(f,"x^2");stage(f,AndroidModeFlow.Stage.TABLE);
        ok(f.numberTable().value(0,1).equals("4"),"CW function registration recalculates and returns directly to table");
        key(f,"TOOLS","1");form(f,"0","2","1");stage(f,AndroidModeFlow.Stage.TABLE);
        ok(f.numberTable().rows()==3,"CW range Table generated 3 rows");
        ok(f.numberTable().value(2,1).equals("4"),"CW f(2)=4");
        // Leaving Table for another app resets range and rows, but retains f/g definitions.
        m.quickSwitch("Equation");m.quickSwitch("Table");
        f=new AndroidModeFlow(m);ok(f.numberTable().rows()==4,"Return to Table has 4 empty rows");
        key(f,"TOOLS","2","1");stage(f,AndroidModeFlow.Stage.FORM);contains(f,"x^2");
        f=flow(m,"Equation");stage(f,AndroidModeFlow.Stage.MENU);contains(f,"Simul Equation");
        key(f,"1");stage(f,AndroidModeFlow.Stage.MENU);key(f,"1");
        grid(f,"1","1","5","1","-1","1");stage(f,AndroidModeFlow.Stage.RESULT);
        contains(f,"x = 3");contains(f,"y = 2");
        f=flow(m,"Equation");key(f,"1","1");
        grid(f,"2","0","1","0","3","1");
        contains(f,"x = 1/2");contains(f,"y = 1/3");
        f=flow(m,"Equation");key(f,"2","1");grid(f,"1","0","-4");
        stage(f,AndroidModeFlow.Stage.RESULT);contains(f,"x");
        f=flow(m,"Distribution");key(f,"3");form(f,"0","0","1");
        stage(f,AndroidModeFlow.Stage.RESULT);contains(f,"0.3989");
        ok(Math.abs(m.answer().re-1/Math.sqrt(2*Math.PI))<1e-12,"Distribution Variable updates shared Ans");
        f=flow(m,"Distribution");key(f,"1");stage(f,AndroidModeFlow.Stage.MENU);key(f,"2");
        form(f,"2","5","0.5");stage(f,AndroidModeFlow.Stage.RESULT);contains(f,"0.3125");
        f=flow(m,"Spreadsheet");stage(f,AndroidModeFlow.Stage.SHEET);
        key(f,"EXE");stage(f,AndroidModeFlow.Stage.FORM);form(f,"=2+3");
        stage(f,AndroidModeFlow.Stage.SHEET);contains(f,"=2+3");
        ok(Math.abs(f.sheet().displayed("A1")-5)<1e-12,"Android defaults to Formula, numeric result remains 5");
        f=flow(m,"Inequality");key(f,"1","1");grid(f,"1","0","-4");
        stage(f,AndroidModeFlow.Stage.RESULT);contains(f,"2.000");
        f=flow(m,"Ratio");key(f,"1");grid(f,"2","3","9");
        stage(f,AndroidModeFlow.Stage.RESULT);contains(f,"6");
        f=flow(m,"Ratio");key(f,"2");grid(f,"2","3","1");
        contains(f,"3/2");
        f=flow(m,"Matrix");stage(f,AndroidModeFlow.Stage.VECTOR_HINT);
        key(f,"VARIABLE","1");
        if(f.view().title.contains("STORED"))key(f,"2");
        key(f,"3");grid(f,"1","2","3","4");stage(f,profile==CalculatorProfile.ENHANCED?AndroidModeFlow.Stage.MENU:AndroidModeFlow.Stage.EXPRESSION);
        ok(m.storedMatrices.containsKey("MatA"),"CW Matrix editor saves register without result page");
        f=flow(m,"Matrix");key(f,"VARIABLE");contains(f,"MatA  2×2");
        f=flow(m,"Vector");stage(f,AndroidModeFlow.Stage.VECTOR_HINT);
        key(f,"VARIABLE","1");
        if(f.view().title.contains("STORED"))key(f,"2");
        key(f,"2");grid(f,"3","4");ok(m.storedVectors.containsKey("VctA"),"CW Vector A stored without result page");
        f=flow(m,"Vector");key(f,"VARIABLE");contains(f,"VctA  2D");
        f=flow(m,"Vector");key(f,"VARIABLE","2");
        if(f.view().title.contains("STORED"))key(f,"2");
        key(f,"2");grid(f,"0","1");ok(m.storedVectors.containsKey("VctB"),"CW Vector B stored without result page");
        m.setAngle(com.novacalc.app.math.Expression.Angle.RAD);
        f=flow(m,"Vector");key(f,"VARIABLE","5","5");
        stage(f,AndroidModeFlow.Stage.RESULT);
        ok(Math.abs(m.answer().re-Math.acos(4.0/5.0))<1e-12,"Vector angle follows RAD setting and updates Ans");
        m.setAngle(com.novacalc.app.math.Expression.Angle.DEG);
        f=flow(m,"Base-N");key(f,"FORMAT","FORMAT","1","0","1","0","EXE");
        stage(f,AndroidModeFlow.Stage.EXPRESSION);contains(f,"1010");key(f,"FORMAT","FORMAT");contains(f,"10");
        f=flow(m,"Math Box");stage(f,AndroidModeFlow.Stage.MENU);
        key(f,"1");contains(f,"Attempts");key(f,"4");stage(f,AndroidModeFlow.Stage.MENU);
        contains(f,"RESULT TYPE");key(f,"1");stage(f,AndroidModeFlow.Stage.MATHBOX_TABLE);contains(f,"No.");
        if(profile==CalculatorProfile.ENHANCED){
            m.setEnhancedTableLimit(100);
            f=flow(m,"Table");key(f,"TOOLS","1");form(f,"1","100","1");
            stage(f,AndroidModeFlow.Stage.TABLE);ok(f.numberTable().rows()==100,"Enhanced optional 100 rows");
            m.setEnhancedTableLimit(0);
        }else{
            boolean rejected=false;
            try{m.setEnhancedTableLimit(100);}catch(IllegalStateException ex){rejected=true;}
            ok(rejected,"CW must reject Enhanced-only limit setting");
        }
        int previousHistory=m.history().size();
        m.selectMode("Calculate");m.setInput("2+2");m.evaluate();
        if(profile==CalculatorProfile.ENHANCED){
            ok(m.history().size()==previousHistory+1,"Enhanced history stores calculation");
            m.home();ok(m.history().size()==previousHistory+1,"Enhanced history survives HOME");
        }else ok(m.history().isEmpty(),"CW must not store Enhanced history");
    }
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();
        checkES(m);checkCW(m,CalculatorProfile.CW);checkCW(m,CalculatorProfile.ENHANCED);
        ok(m.storedMatrices.containsKey("MatA"),"Matrix registers persist across CW app changes");
        ok(m.storedVectors.containsKey("VctA"),"Vector registers persist across CW app changes");
        System.out.println("PASS: "+checks+" three-profile Android mode-flow assertions");
    }
}
