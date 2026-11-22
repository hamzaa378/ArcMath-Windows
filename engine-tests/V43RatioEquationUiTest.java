import com.novacalc.app.MainActivity;
import com.novacalc.app.math.CalculatorGrid;
import com.novacalc.app.math.CwCoefficientScreen;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.util.Objects;

/** UI state and coefficient hit-target tests from the original CW user's guide.
 * These use MainActivity.onKey and the production coefficient-grid renderer geometry.
 */
public final class V43RatioEquationUiTest {
    private static int assertions;
    private static Field field(Class<?> owner,String key)throws Exception{
        Field f=owner.getDeclaredField(key);f.setAccessible(true);return f;
    }
    private static Method method(Class<?> owner,String key,Class<?>... types)throws Exception{
        Method m=owner.getDeclaredMethod(key,types);m.setAccessible(true);return m;
    }
    private static void yes(boolean ok,String description){assertions++;if(!ok)throw new AssertionError(description);}
    private static void eq(Object expected,Object actual,String description){yes(Objects.equals(expected,actual),description+" expected="+expected+" actual="+actual);}
    private static final class Session {
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Session(String... keys)throws Exception{
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            skin=(CalculatorSkin)field(MainActivity.class,"skin").get(app);
            press(keys);
        }
        void press(String... keys)throws Exception{
            for(String k:keys)try{method(MainActivity.class,"onKey",String.class).invoke(app,k);}
            catch(InvocationTargetException e){throw new AssertionError("onKey("+k+")",e.getCause());}
        }
        CalculatorGrid grid()throws Exception{
            Object state=field(MainActivity.class,"activeGrid").get(app);
            yes(state!=null,"coefficient editor exists");
            return (CalculatorGrid)field(state.getClass(),"editor").get(state);
        }
        String gridTitle()throws Exception{
            Object state=field(MainActivity.class,"activeGrid").get(app);
            return (String)field(state.getClass(),"title").get(state);
        }
        String menu(){return menuValue("menuTitle").toString();}
        Object menuValue(String fieldName){
            try{return field(CalculatorSkin.class,fieldName).get(skin);}catch(Exception e){throw new RuntimeException(e);}
        }
        String[] pages(){return (String[])menuValue("resultPages");}
        void solve()throws Exception{method(MainActivity.class,"finishGrid").invoke(app);}
    }
    public static void main(String[] args)throws Exception{
        for(boolean first:new boolean[]{true,false}){
            for(int col=0;col<3;col++){
                float center=CwCoefficientScreen.ratioCenter(col,first);
                eq(col,CwCoefficientScreen.ratioHit(center,first),"Ratio drawn center selects matching coefficient");
            }
        }
        for(int n=3;n<=5;n++)for(int c=0;c<n;c++)
            eq(c,CwCoefficientScreen.expressionHit(CwCoefficientScreen.expressionCenter(c,n),n),
                    "Simul/Polynomial draw and touch use same normalized cell");
        eq("9/2",CwCoefficientScreen.exactRatio("3","8","12",true,false,"4.5"),"3:8=X:12 exact MathO result");
        eq("32",CwCoefficientScreen.exactRatio("3","8","12",false,false,"32"),"3:8=12:X exact result");
        eq("7/20",CwCoefficientScreen.exactRatio("0.7","2","1",true,false,"0.35"),"decimal ratio exact proof");
        eq("answer",CwCoefficientScreen.exactRatio("1+2","8","12",true,false,"answer"),"expression is not guessed exact");
        Session ratio=new Session("PROFILE:CW","APP:11");
        eq("RATIO",ratio.menu(),"Physical CW Ratio type menu");
        ratio.press("MENU_PICK:0");
        yes(CwCoefficientScreen.ratio(ratio.gridTitle()),"Ratio has special equation layout");
        eq("1",ratio.grid().text(0,0),"Ratio coefficient defaults to one");
        ratio.grid().load(new double[][]{{3,8,12}});
        ratio.solve();
        yes(ratio.skin.isResultPagesOpen(),"Ratio result displayed");
        eq("X = 9/2",ratio.pages()[0],"Exact fraction on LCD");
        ratio.press("AC");
        eq("3.0",ratio.grid().text(0,0),"AC from result retains coefficients");
        ratio.press("AC");
        eq("1",ratio.grid().text(0,0),"AC inside Ratio editor resets all coefficients to one");
        ratio.press("BACK");
        eq("RATIO",ratio.menu(),"BACK restores Ratio type menu");
        ratio.press("MENU_PICK:1");
        eq("C",ratio.grid().heading(2),"Second ratio layout is A:B=C:X");
        ratio.grid().load(new double[][]{{3,8,12}});
        ratio.solve();eq("X = 32",ratio.pages()[0],"Second ratio type uses exact result");
        Session zero=new Session("PROFILE:CW","APP:11","MENU_PICK:0");
        zero.grid().load(new double[][]{{0,8,12}});
        zero.solve();
        yes(zero.skin.isResultPagesOpen(),"Invalid ratio shows error screen rather than the grid");
        eq("Math ERROR",zero.pages()[0],"Invalid ratio has original CW error label");
        zero.press("BACK");eq("0.0",zero.grid().text(0,0),"Error BACK restores coefficients for correction");
        Session simul=new Session("PROFILE:CW","APP:5");
        eq("EQUATION",simul.menu(),"Equation starts with three-option menu");
        simul.press("MENU_PICK:0");eq("SIMUL EQUATION",simul.menu(),"Simul selection opens unknowns menu");
        simul.press("MENU_PICK:0");
        yes(CwCoefficientScreen.simultaneous(simul.gridTitle()),"Simul uses original equation row presentation");
        eq(2,simul.grid().rows,"Two equation rows");
        simul.grid().load(new double[][]{{1,1,5},{1,-1,1}});
        simul.solve();
        eq(2,simul.pages().length,"Individual answer screens");
        eq("x = 3",simul.pages()[0],"First solution");
        simul.press("EXE");eq(1,simul.skin.selectedResultPage(),"EXE advances to y");
        simul.press("EXE");yes(!simul.skin.isResultPagesOpen(),"EXE on last solution returns to editor");
        simul.press("AC");eq("0",simul.grid().text(0,0),"AC resets simultaneous coefficients to zero");
        simul.press("BACK");eq("SIMUL EQUATION",simul.menu(),"BACK goes to unknowns not Equation HOME");
        Session poly=new Session("PROFILE:CW","APP:5","MENU_PICK:1");
        eq("ax²+bx+c=0",((String[])poly.menuValue("menuItems"))[0],"Physical polynomial type label includes =0");
        poly.press("MENU_PICK:0");
        yes(CwCoefficientScreen.polynomial(poly.gridTitle()),"Polynomial uses expression-style coefficient editor");
        poly.grid().load(new double[][]{{1,-3,2}});
        poly.solve();yes(poly.skin.isResultPagesOpen(),"Polynomial result page shown");
        System.out.println("PASS: "+assertions+" v4.3 Ratio/Equation UI and exact-result assertions");
    }
}
