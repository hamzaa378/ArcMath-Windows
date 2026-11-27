package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;

/** Android 4.21.1 workflow regression, key-driven and JVM-only for Windows CI. */
public final class V4244ModeParityTest {
    private static int checks;
    private static void yes(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    private static void press(AndroidModeFlow flow,String... keys){for(String k:keys){flow.press(k);yes(flow.notice().isEmpty(),k+" -> "+flow.notice()+" / "+flow.fullText());}}
    private static void pick(AndroidModeFlow flow,int index){press(flow,"MENU_PICK:"+index);}
    private static void at(AndroidModeFlow flow,AndroidModeFlow.Stage stage){yes(flow.stage()==stage,stage+" expected; got "+flow.stage()+" / "+flow.fullText());}
    private static void spreadsheet(DesktopModel model){
        model.selectMode("Spreadsheet");AndroidModeFlow flow=new AndroidModeFlow(model);
        at(flow,AndroidModeFlow.Stage.SHEET);
        flow.sheet().put("A1","=2+3");
        yes(flow.fullText().contains("=2+3"),"Show Cell defaults to Formula (Android behavior)");
        press(flow,"TOOLS");pick(flow,8);pick(flow,1);at(flow,AndroidModeFlow.Stage.SHEET);
        yes(!flow.fullText().contains("=2+3")&&flow.fullText().contains("5"),"Show Cell Value renders evaluated result");
        press(flow,"TOOLS");pick(flow,8);pick(flow,0);
        yes(flow.fullText().contains("=2+3"),"Show Cell Formula restores full formula");
        press(flow,"sin");at(flow,AndroidModeFlow.Stage.SHEET);
        press(flow,"2");at(flow,AndroidModeFlow.Stage.FORM);
        yes(flow.fullText().contains("2"),"First digit starts fresh LCD cell editor");
        press(flow,"EXE");at(flow,AndroidModeFlow.Stage.SHEET);
        yes(flow.sheet().displayed("A1")==2,"Fresh entry replaces stored formula; actual="+flow.sheet().get("A1"));
        press(flow,"UP","TOOLS");pick(flow,4);at(flow,AndroidModeFlow.Stage.SHEET_PICK);
        press(flow,"DOWN","EXE");at(flow,AndroidModeFlow.Stage.SHEET_PICK);
        yes(flow.sheet().displayed("A2")==2,"Copy and paste updates destination cell");
        press(flow,"BACK");at(flow,AndroidModeFlow.Stage.SHEET);
        press(flow,"UP","UP","TOOLS");pick(flow,5);at(flow,AndroidModeFlow.Stage.SHEET_PICK);
        press(flow,"RIGHT","EXE");at(flow,AndroidModeFlow.Stage.SHEET);
        yes(flow.sheet().displayed("B1")==2&&flow.sheet().get("A1").isEmpty(),"Cut paste moves value and exits picker");
    }
    private static void distribution(DesktopModel model){
        model.selectMode("Distribution");AndroidModeFlow flow=new AndroidModeFlow(model);
        pick(flow,2);at(flow,AndroidModeFlow.Stage.FORM);
        yes(flow.fullText().contains("Normal PD")&&flow.fullText().contains("Execute"),"Android Normal PD parameter page");
        press(flow,"1","EXE","EXE","EXE");at(flow,AndroidModeFlow.Stage.FORM);
        press(flow,"EXE");at(flow,AndroidModeFlow.Stage.RESULT);
        yes(flow.fullText().contains("P = "),"Distribution result shows P");
        yes(model.answer().finite(),"Distribution updates Ans");
        press(flow,"BACK");at(flow,AndroidModeFlow.Stage.FORM);
        yes(flow.fullText().contains("x: 1"),"BACK retains edited parameter");
        // Android retains parameter defaults when revisiting Distribution.
        model.selectMode("Table");model.selectMode("Distribution");
        flow=new AndroidModeFlow(model);pick(flow,2);
        yes(flow.fullText().contains("x: 1"),"Parameter memory survives app navigation");
        model.selectMode("Distribution");flow=new AndroidModeFlow(model);
        pick(flow,0);at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,0);at(flow,AndroidModeFlow.Stage.DIST_LIST);
        press(flow,"TOOLS");at(flow,AndroidModeFlow.Stage.MENU);
        yes(flow.fullText().contains("Edit"),"Distribution TOOLS has Edit submenu");
    }
    private static void vector(DesktopModel model){
        model.selectMode("Vector");AndroidModeFlow flow=new AndroidModeFlow(model);
        at(flow,AndroidModeFlow.Stage.VECTOR_HINT);
        press(flow,"VARIABLE");at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,0);at(flow,AndroidModeFlow.Stage.MENU);
        yes(flow.fullText().contains("Dimensions")&&flow.fullText().contains("Confirm"),"Initial CW dimension menu matches Android");
        pick(flow,0);at(flow,AndroidModeFlow.Stage.MENU);
        yes(flow.fullText().contains("3 Dimensions"),"Dimension choice includes 3D");
        pick(flow,1);at(flow,AndroidModeFlow.Stage.MENU);
        yes(flow.fullText().contains("3 Dimensions")&&flow.fullText().contains("Confirm"),"3D confirmation screen");
        press(flow,"EXE");at(flow,AndroidModeFlow.Stage.GRID);
        yes(flow.grid().rows==3,"Confirmed dimension creates 3D coefficient grid");
    }
    private static void matrix(DesktopModel model){
        model.selectMode("Matrix");AndroidModeFlow flow=new AndroidModeFlow(model);
        at(flow,AndroidModeFlow.Stage.VECTOR_HINT);
        press(flow,"VARIABLE");at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,0);at(flow,AndroidModeFlow.Stage.MENU);
        yes(flow.fullText().contains("Rows  2")||flow.fullText().contains("Rows 2"),"Matrix size Rows selection");
        pick(flow,0);at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,3);at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,1);at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,2);at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,2);at(flow,AndroidModeFlow.Stage.GRID);
        yes(flow.grid().rows==4&&flow.grid().columns==3,"CW 4x3 matrix editor");
    }
    private static void matrixOperations(DesktopModel model){
        model.storedMatrices.put("MatA",new double[][]{{1,0},{0,1}});
        model.storedMatrices.put("MatB",new double[][]{{2,3},{4,5}});
        model.selectMode("Matrix");AndroidModeFlow flow=new AndroidModeFlow(model);
        press(flow,"VARIABLE");pick(flow,4);at(flow,AndroidModeFlow.Stage.MENU);
        pick(flow,0);at(flow,AndroidModeFlow.Stage.FORM);
        yes(flow.fullText().contains("Matrix A")&&flow.fullText().contains("MatA")&&flow.fullText().contains("Matrix B"),
            "Android matrix addition asks which registers to use in LCD");
        press(flow,"EXE","EXE");at(flow,AndroidModeFlow.Stage.MATRIX_RESULT);
        double[][] sum=model.storedMatrices.get("MatAns");
        yes(sum!=null&&sum.length==2&&sum[0][0]==3&&sum[0][1]==3&&sum[1][0]==4&&sum[1][1]==6,
            "Matrix addition uses chosen registers and stores MatAns");
        model.selectMode("Matrix");flow=new AndroidModeFlow(model);
        press(flow,"VARIABLE");pick(flow,4);pick(flow,3);at(flow,AndroidModeFlow.Stage.FORM);
        press(flow,"EXE");at(flow,AndroidModeFlow.Stage.RESULT);
        yes(flow.fullText().contains("det(A)"),"Determinant follows Android register form");
        model.selectMode("Matrix");flow=new AndroidModeFlow(model);
        press(flow,"VARIABLE");pick(flow,4);pick(flow,9);at(flow,AndroidModeFlow.Stage.FORM);
        press(flow,"EXE","AC","2",".","5");flow.press("EXE");at(flow,AndroidModeFlow.Stage.FORM_ERROR);
        yes(flow.fullText().contains("INPUT ERROR")&&flow.fullText().contains("Math ERROR"),
            "Noninteger matrix power is rejected with Android-style INPUT ERROR screen");
        press(flow,"BACK");at(flow,AndroidModeFlow.Stage.FORM);
        yes(flow.fullText().contains("2.5"),"Invalid scalar retained for editing after BACK");
    }
    private static void equation(DesktopModel model){
        model.selectMode("Equation");AndroidModeFlow flow=new AndroidModeFlow(model);
        pick(flow,2);at(flow,AndroidModeFlow.Stage.FORM);
        press(flow,"x","x²","−","2","EXE");at(flow,AndroidModeFlow.Stage.MENU);
        yes(flow.fullText().contains("Solve Target"),"Android detects variables before SOLVER initial value");
        pick(flow,0);at(flow,AndroidModeFlow.Stage.FORM);
        press(flow,"1","EXE","EXE");at(flow,AndroidModeFlow.Stage.RESULT);
        yes(Math.abs(model.answer().re-Math.sqrt(2))<1e-8,"Equation Solver updates Ans through original solver engine");
        press(flow,"BACK");at(flow,AndroidModeFlow.Stage.FORM);
        yes(flow.fullText().contains("Initial Value"),"SOLVER BACK returns to the initial-value screen");
    }
    public static void main(String[] args){
        for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            DesktopModel model=new DesktopModel();model.switchCalculatorProfile(profile);
            spreadsheet(model);distribution(model);vector(model);matrix(model);matrixOperations(model);equation(model);
        }
        DesktopModel es=new DesktopModel();es.switchCalculatorProfile(CalculatorProfile.ES);
        yes(es.modes().length==8,"ES still has exactly eight modes");
        yes(DesktopModel.CW_APPS.length==13,"CW still has thirteen apps");
        System.out.println("PASS: "+checks+" v4.24.4 Spreadsheet, Distribution, Matrix, Vector and profile parity checks");
    }
}
