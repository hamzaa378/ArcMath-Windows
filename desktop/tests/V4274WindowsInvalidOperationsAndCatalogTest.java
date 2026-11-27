package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;
/** Windows-only reproducible contextual Catalog and invalid-operation safety. */
public final class V4274WindowsInvalidOperationsAndCatalogTest {
    private static int count;
    private static void ok(boolean yes,String why){count++;if(!yes)throw new AssertionError(why);}
    private static DesktopModel cw(){DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.CW);return m;}
    private static Object get(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static void set(Object o,String name,Object value)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);f.set(o,value);
    }
    private static void press(AndroidModeFlow f,String... keys){for(String k:keys)f.press(k);}
    private static AndroidModeFlow open(DesktopModel m,String mode){m.selectMode(mode);return new AndroidModeFlow(m);}
    private static void matrixForms()throws Exception{
        DesktopModel m=cw();
        m.storedMatrices.put("MatA",new double[][]{{1,2},{2,4}}); // singular
        m.storedMatrices.put("MatB",new double[][]{{3,5,7}}); // mismatched for +
        AndroidModeFlow f=open(m,"Matrix");
        press(f,"VARIABLE","MENU_PICK:4","MENU_PICK:4"); // Matrix Operations -> inverse
        ok(f.stage()==AndroidModeFlow.Stage.FORM,"Matrix inverse form open");
        press(f,"EXE");
        ok(f.stage()==AndroidModeFlow.Stage.FORM_ERROR,"Singular inverse uses Android-style input error");
        ok("INPUT ERROR".equals(f.view().title),"Invalid inverse modal label");
        ok(!m.storedMatrices.containsKey("MatAns"),"Invalid inverse does not store MatAns");
        press(f,"BACK");ok(f.stage()==AndroidModeFlow.Stage.FORM,"BACK preserves editable matrix field");
        ok(((String[])get(f,"formValues"))[0].equals("MatA"),"Matrix field value retained");
        // Change to valid matrix, verify result and register. 
        m.storedMatrices.put("MatA",new double[][]{{1,0},{0,2}});
        press(f,"EXE");ok(f.stage()==AndroidModeFlow.Stage.MATRIX_RESULT,"Corrected matrix inverse succeeds and shows MatAns grid");
        ok(m.storedMatrices.containsKey("MatAns"),"Valid inverse creates MatAns");
        double[][] original=MatrixMath.copy(m.storedMatrices.get("MatAns"));
        // Mismatch, stale answer must not be overwritten. Begin a fresh Matrix
        // operation selection after the Android v4.21.44 MatAns grid closes.
        f=open(m,"Matrix");
        press(f,"VARIABLE","MENU_PICK:4","MENU_PICK:0"); // add with incompatible dimensions
        ok(f.stage()==AndroidModeFlow.Stage.FORM,"Matrix addition form open");
        set(f,"formIndex",1);
        press(f,"EXE");
        ok(f.stage()==AndroidModeFlow.Stage.FORM_ERROR,"Bad matrix dimensions rejected");
        ok(Arrays.deepEquals(original,m.storedMatrices.get("MatAns")),"Bad operation preserves last valid MatAns");
    }
    private static void vectorCases(){
        DesktopModel m=cw();m.storedVectors.put("VctA",new double[]{0,0});
        AndroidModeFlow f=open(m,"Vector");
        press(f,"TOOLS","MENU_PICK:1","MENU_PICK:3");
        ok(f.notice().startsWith("ERROR:"),"Zero vector unit operation fails without fake answer");
        ok(!m.storedVectors.containsKey("VctAns"),"Zero vector does not overwrite VctAns");
        m.storedVectors.put("VctB",new double[]{1,0,0});
        f=open(m,"Vector");press(f,"TOOLS","MENU_PICK:1","MENU_PICK:1");
        ok(f.notice().startsWith("ERROR:"),"2D-3D cross product rejected");
        ok(!m.storedVectors.containsKey("VctAns"),"Dimension error leaves VctAns unchanged");
        m.storedVectors.put("VctB",new double[]{1,0});
        f=open(m,"Vector");press(f,"TOOLS","MENU_PICK:1","MENU_PICK:4");
        ok(f.notice().startsWith("ERROR:"),"Zero vector angle rejected");
    }
    private static void catalog()throws Exception{
        DesktopModel m=cw();m.selectMode("Statistics");
        HardwareModeSession h=new HardwareModeSession(m,new DesktopModeService(m));
        ok(h.executeStatisticsCatalogAction("STAT_RESULTS"),"STAT_RESULTS routed to statistics controller");
        ok(h.notice().startsWith("ERROR:"),"Statistics requires observations");
        h.press("EXE"); // choose 1-variable from the initial Statistics menu
        h.press("3");h.press("EXE"); // first observation
        h.press("5");h.press("EXE"); // second observation
        ok(h.executeStatisticsCatalogAction("STAT_RESULTS"),"STAT_RESULTS menu action recognized");
        ok(h.screen()==HardwareModeSession.Screen.STAT_TOOLS,"Statistics tools screen, no unported modal");
        ok(h.executeStatisticsCatalogAction("STAT_VALUE:meanX"),"Statistic value token routed");
        ok(h.screen()==HardwareModeSession.Screen.STAT_CALC,"Stats expression screen opened");
        ok(h.executeStatisticsCatalogAction("STAT_REG"),"Regression action recognized in one-var STAT");
        ok(h.notice().startsWith("ERROR:"),"Regression properly requires paired data");
        ok(h.executeStatisticsCatalogAction("STAT_STANDARDIZE"),"Standardize routed");
        ok(h.view().title.contains("z score"),"One-variable z-score is shown on Statistics LCD");
        ok(h.executeStatisticsCatalogAction("STAT_NORM"),"Normal P/Q/R routed");
        ok(h.view().title.contains("Normal"),"Normal statistic form is rendered");
        ok(!h.executeStatisticsCatalogAction("MATRIX_TOOLS"),"Non-stat action not intercepted");
        DesktopModel paired=cw();paired.selectMode("Statistics");
        HardwareModeSession h2=new HardwareModeSession(paired,new DesktopModeService(paired));
        h2.press("DOWN");h2.press("EXE");
        ok(h2.executeStatisticsCatalogAction("STAT_REG"),"Paired regression result selection routed");
        ok(h2.screen()==HardwareModeSession.Screen.STAT_REGRESSIONS,
            "Regression opens seven-option result menu, not unported dialog");
        ok(h2.view().lines.length==7,"Seven regression choices visible");
        ok(h2.executeStatisticsCatalogAction("STAT_ESTIMATE"),"Paired regression estimate routed");
        ok(h2.view().title.contains("Regression"),"Regression estimate uses LCD form");
    }
    private static void rejects(Runnable action,String description){
        boolean failed=false;
        try{action.run();}catch(IllegalArgumentException|ArithmeticException expected){failed=true;}
        ok(failed,description);
    }
    private static void invalidEngineCases(){
        final double[][] rectangular={{1,2,3},{4,5,6}};
        final double[][] square={{1,2},{3,4}};
        final double[][] singular={{1,2},{2,4}};
        final double[][] one={{2}};
        rejects(()->MatrixMath.add(rectangular,square),"Reject matrix addition with unequal shape");
        rejects(()->MatrixMath.subtract(square,rectangular),"Reject matrix subtraction with unequal shape");
        rejects(()->MatrixMath.multiply(rectangular,rectangular),"Reject matrix multiply with bad inner dimensions");
        rejects(()->MatrixMath.det(rectangular),"Reject rectangular determinant");
        rejects(()->MatrixMath.inverse(rectangular),"Reject rectangular inverse");
        rejects(()->MatrixMath.trace(rectangular),"Reject rectangular trace");
        rejects(()->MatrixMath.power(rectangular,2),"Reject rectangular matrix power");
        rejects(()->MatrixMath.inverse(singular),"Reject singular inverse");
        rejects(()->MatrixMath.power(square,-1),"Reject negative matrix power");
        rejects(()->MatrixMath.power(square,101),"Reject matrix exponent beyond 100");
        rejects(()->MatrixMath.scale(square,Double.POSITIVE_INFINITY),"Reject infinite matrix scalar");
        rejects(()->MatrixMath.copy(new double[][]{{1,Double.NaN}}),"Reject non-finite matrix entry");
        rejects(()->MatrixMath.copy(new double[][]{{1,2},{3}}),"Reject jagged matrix");
        ok(MatrixMath.det(one)==2.0,"1x1 determinant remains valid");
        ok(MatrixMath.power(square,0)[0][0]==1.0,"Power zero returns identity");
        final double[] two={1,2},three={1,2,3},zero={0,0};
        rejects(()->VectorMath.dot(two,three),"Reject mismatched vector dot");
        rejects(()->VectorMath.add(two,three),"Reject mismatched vector add");
        rejects(()->VectorMath.subtract(two,three),"Reject mismatched vector subtract");
        rejects(()->VectorMath.cross(two,two),"Reject 2D cross");
        rejects(()->VectorMath.cross(two,three),"Reject mixed-dimension cross");
        rejects(()->VectorMath.unit(zero),"Reject normalization of zero vector");
        rejects(()->VectorMath.angle(zero,two),"Reject zero-vector angle");
        rejects(()->VectorMath.scale(two,Double.NaN),"Reject NaN vector scalar");
        ok(VectorMath.cross(three,new double[]{1,0,0}).length==3,"Valid 3D cross remains available");
    }
    public static void main(String[] args)throws Exception{
        matrixForms();vectorCases();catalog();invalidEngineCases();
        System.out.println("PASS: "+count+" Windows invalid Matrix/Vector and Statistics Catalog assertions");
    }
}
