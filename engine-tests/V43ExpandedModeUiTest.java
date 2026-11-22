import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.util.*;

/** Source-level UI audits for CW mode entry/editor/result navigation. These
 * are not screenshots and are not tests on physical Casio hardware. */
public final class V43ExpandedModeUiTest {
    static int assertions;
    static void ok(boolean good,String label){assertions++;if(!good)throw new AssertionError(label);}
    static void eq(Object expected,Object observed,String label){ok(Objects.equals(expected,observed),label+" expected="+expected+" observed="+observed);}
    static Field field(Class<?> cls,String name)throws Exception{
        Field f=cls.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static Method method(Class<?> cls,String name,Class<?>...args)throws Exception{
        Method m=cls.getDeclaredMethod(name,args);m.setAccessible(true);return m;
    }
    static final class Session {
        final MainActivity app=new MainActivity();final CalculatorSkin skin;
        Session(String... keys)throws Exception {
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            skin=(CalculatorSkin)field(MainActivity.class,"skin").get(app);
            press(keys);
        }
        void press(String...keys)throws Exception {
            for(String key:keys){try{method(MainActivity.class,"onKey",String.class).invoke(app,key);}
                catch(InvocationTargetException e){throw new AssertionError("Key="+key,e.getCause());}}
        }
        Object get(String name)throws Exception{return field(MainActivity.class,name).get(app);}
        String gridTitle()throws Exception{
            Object active=get("activeGrid");ok(active!=null,"Active editor");
            return (String)field(active.getClass(),"title").get(active);
        }
        CalculatorGrid grid()throws Exception{
            Object active=get("activeGrid");ok(active!=null,"Active editor");
            return (CalculatorGrid)field(active.getClass(),"editor").get(active);
        }
        String title()throws Exception{return (String)field(CalculatorSkin.class,"menuTitle").get(skin);}
        String[] entries()throws Exception{return (String[])field(CalculatorSkin.class,"menuItems").get(skin);}
        String[] pages()throws Exception{return (String[])field(CalculatorSkin.class,"resultPages").get(skin);}
        void finish()throws Exception{method(MainActivity.class,"finishGrid").invoke(app);}
    }
    public static void main(String[] args)throws Exception {
        // All 13 original HOME apps should enter without crashing, and the
        // original HOME order must remain stable after updating the skins.
        for(int app=0;app<13;app++){
            Session s=new Session("PROFILE:CW","APP:"+app);
            eq(new String[]{"CALCULATE","STATISTICS","DISTRIBUTION","SPREADSHEET", "TABLE", "EQUATION",
                "INEQUALITY","COMPLEX","BASE-N","MATRIX","VECTOR","RATIO","MATH BOX"}[app],
                s.get("mode"),"CW HOME app "+app);
            s.press("HOME");ok(s.skin.isHomeOpen(),"HOME returns from app "+app);
        }
        // Algebraic Inequality now uses the equation renderer and keeps sign.
        String[] orientations={">0","<0","≥0","≤0"};
        for(int sign=0;sign<4;sign++){
            Session s=new Session("PROFILE:CW","APP:6","MENU_PICK:0","MENU_PICK:"+sign);
            String title=s.gridTitle();
            ok(CwCoefficientScreen.inequality(title),"CW Inequality editor recognized");
            ok(CwCoefficientScreen.expressionGrid(title),"Inequality uses mathematical expression renderer");
            eq(orientations[sign],CwCoefficientScreen.inequalitySuffix(title),"Inequality sign retained on LCD");
            s.press("BACK");eq("INEQUALITY • TYPE",s.title(),"Inequality BACK restores sign selection");
        }
        // Matrix and Vector are visual cell/register screens, not text forms.
        Session matrix=new Session("PROFILE:CW","APP:9","VARIABLE","MENU_PICK:0","MENU_PICK:2");
        eq("MatA • MATRIX EDITOR",matrix.gridTitle(),"CW matrix is special register editor");
        eq(2,matrix.grid().rows,"Matrix starts with two rows");
        eq(2,matrix.grid().columns,"Matrix starts with two columns");
        Session vector=new Session("PROFILE:CW","APP:10","VARIABLE","MENU_PICK:0","MENU_PICK:1");
        eq("VctA • VECTOR EDITOR",vector.gridTitle(),"CW vector is special register editor");
        eq(2,vector.grid().rows,"Vector starts as 2D");
        eq(1,vector.grid().columns,"Vector has one column");
        for(int rows=1;rows<=4;rows++)for(int cols=1;cols<=4;cols++){
            for(int row=0;row<rows;row++)for(int col=0;col<cols;col++){
                float x=CwModeEditorLayout.centerX(col,cols),y=CwModeEditorLayout.centerY(row,rows);
                eq(col,CwModeEditorLayout.hitColumn(x,cols),"Column hit matches drawing");
                eq(row,CwModeEditorLayout.hitRow(y,rows),"Row hit matches drawing");
            }
        }
        // Exact Simul Equation answers derive from the coefficient literals,
        // never from a float-to-rational approximation.
        CalculatorGrid g=new CalculatorGrid(2,"a","b","c");
        g.set(0,0,"2");g.set(0,1,"3");g.set(0,2,"1");
        g.set(1,0,"1");g.set(1,1,"-1");g.set(1,2,"0");
        String[] exact=CwCoefficientScreen.exactLinear(g,new double[]{.2,.2},false);
        eq("1/5",exact[0],"Exact x result");eq("1/5",exact[1],"Exact y result");
        ok(CwCoefficientScreen.exactLinear(g,new double[]{.201,.2},false)==null,
            "Do not promote a contradictory float result to exact");
        g.set(0,0,"1+1");ok(CwCoefficientScreen.exactLinear(g,new double[]{.2,.2},false)==null,
            "Non-literal coefficient must use existing numerical result");
        Session simul=new Session("PROFILE:CW","APP:5","MENU_PICK:0","MENU_PICK:0");
        CalculatorGrid sg=simul.grid();
        sg.set(0,0,"2");sg.set(0,1,"3");sg.set(0,2,"1");
        sg.set(1,0,"1");sg.set(1,1,"-1");sg.set(1,2,"0");
        simul.finish();ok(simul.skin.isResultPagesOpen(),"Simul shows separate pages");
        eq("x = 1/5",simul.pages()[0],"Physical-style exact x result page");
        eq("y = 1/5",simul.pages()[1],"Physical-style exact y result page");
        simul.press("EXE");eq(1,simul.skin.selectedResultPage(),"Simul EXE navigates result pages");
        // Existing non-visual workflows: Distribution, Base-N, Spreadsheet.
        Session distribution=new Session("PROFILE:CW","APP:2");
        eq("Binomial PD",distribution.entries()[0],"Distribution retains original type order");
        distribution.press("MENU_PICK:0","MENU_PICK:0");
        ok(distribution.skin.isDistributionOpen(),"Distribution List editor opens");
        Session base=new Session("PROFILE:CW","APP:8");
        Object baseEngine=base.get("physicalBase");
        for(int i=0;i<4;i++){
            eq(new String[]{"Dec","Hex","Bin","Oct"}[i],
                method(baseEngine.getClass(),"indicator").invoke(baseEngine),"Base-N cycle step "+i);
            base.press("FORMAT");
        }
        System.out.println("PASS: "+assertions+" v4.3 expanded mode UI and geometry assertions");
    }
}
