package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.util.Arrays;

/** Host-only Windows/Linux regression, independent of Android API stubs. */
public final class V4272WindowsMatrixVectorGridTest {
    private static int checked;
    private static void ok(boolean condition,String label){checked++;if(!condition)throw new AssertionError(label);}
    private static AndroidModeFlow flow(DesktopModel model,String mode){model.selectMode(mode);return new AndroidModeFlow(model);}
    private static void press(AndroidModeFlow f,String... keys){for(String key:keys){f.press(key);ok(!f.notice().startsWith("ERROR:"),key+": "+f.notice());}}
    public static void main(String[] args){
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.CW);
        AndroidModeFlow matrix=flow(model,"Matrix");
        press(matrix,"VARIABLE","MENU_PICK:0","MENU_PICK:2","8","BACK");
        ok(matrix.stage()!=AndroidModeFlow.Stage.GRID,"BACK closes Matrix grid");
        ok(model.storedMatrices.containsKey("MatA")&&model.storedMatrices.get("MatA")[0][0]==8,"BACK saves MatA");
        matrix=flow(model,"Matrix");press(matrix,"VARIABLE","MENU_PICK:0","MENU_PICK:0","RIGHT","5","AC");
        ok(model.storedMatrices.get("MatA")[0][1]==5,"AC commits edited MatA");
        matrix=flow(model,"Matrix");press(matrix,"VARIABLE","MENU_PICK:0","MENU_PICK:0","TOOLS");
        ok(matrix.stage()==AndroidModeFlow.Stage.MENU,"Editor TOOLS opens LCD menu");
        press(matrix,"MENU_PICK:1");ok(matrix.stage()==AndroidModeFlow.Stage.GRID,"Clear cell returns to editor");
        press(matrix,"BACK");ok(model.storedMatrices.get("MatA")[0][0]==0,"Cleared grid value stored by BACK");
        AndroidModeFlow vector=flow(model,"Vector");
        press(vector,"VARIABLE","MENU_PICK:0","MENU_PICK:1","4","BACK");
        ok(Arrays.equals(model.storedVectors.get("VctA"),new double[]{4,0}),"Vector BACK saves VctA");
        vector=flow(model,"Vector");press(vector,"VARIABLE","MENU_PICK:0","MENU_PICK:0","DOWN","3","AC");
        ok(Arrays.equals(model.storedVectors.get("VctA"),new double[]{4,3}),"Vector AC saves second component");
        vector=flow(model,"Vector");press(vector,"TOOLS","MENU_PICK:2");
        ok(vector.fullText().contains("(not stored)"),"Unstored vectors display original Android wording");
        model.storedVectors.put("VctB",new double[]{0,3});
        vector=flow(model,"Vector");press(vector,"TOOLS","MENU_PICK:1","MENU_PICK:4");
        ok(vector.fullText().contains("53.1301023542 DEG")||vector.fullText().contains("53.130102")&&vector.fullText().contains("DEG"),"Angle has correct degree suffix");
        System.out.println("PASS: "+checked+" host Matrix/Vector grid and output assertions");
    }
}
