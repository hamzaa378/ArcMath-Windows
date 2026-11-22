import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import android.graphics.RectF;
import android.view.MotionEvent;
import java.lang.reflect.*;
import java.util.*;

/** v4.4 source-only skin/key/menu checks. These are not device screenshots.
 * The same key objects used for rendering and touch are inspected here. */
public final class V44PhysicalVisualUiTest {
    static int assertions;
    static void ok(boolean b,String name){assertions++;if(!b)throw new AssertionError(name);}
    static void eq(Object want,Object have,String name){ok(Objects.equals(want,have),name+" want="+want+" got="+have);}
    static Field f(Class<?> cls,String n)throws Exception{
        Field f=cls.getDeclaredField(n);f.setAccessible(true);return f;
    }
    static Object val(Object owner,String key)throws Exception{return f(owner.getClass(),key).get(owner);}
    static Method method(Class<?> cls,String name,Class<?>...types)throws Exception{
        Method m=cls.getDeclaredMethod(name,types);m.setAccessible(true);return m;
    }
    static class Session {
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Session(String...steps)throws Exception{
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            skin=(CalculatorSkin)f(MainActivity.class,"skin").get(app);
            press(steps);
        }
        void press(String...steps)throws Exception{
            for(String step:steps)try{method(MainActivity.class,"onKey",String.class).invoke(app,step);}
            catch(InvocationTargetException error){throw new AssertionError("dispatch "+step,error.getCause());}
        }
        CalculatorGrid grid()throws Exception{
            Object g=f(MainActivity.class,"activeGrid").get(app);
            return g==null?null:(CalculatorGrid)f(g.getClass(),"editor").get(g);
        }
        String menu()throws Exception{return (String)f(CalculatorSkin.class,"menuTitle").get(skin);}
        void tap(float x,float y){
            MotionEvent down=MotionEvent.obtain(100,100,MotionEvent.ACTION_DOWN,x,y,0);
            MotionEvent up=MotionEvent.obtain(100,105,MotionEvent.ACTION_UP,x,y,0);
            skin.onTouchEvent(down);skin.onTouchEvent(up);
        }
    }
    static void checkKeys(CalculatorSkin skin,boolean cw)throws Exception{
        @SuppressWarnings("unchecked")
        List<Object> keys=(List<Object>)f(CalculatorSkin.class,"keys").get(skin);
        int legends=0,alphas=0;
        Set<String> labels=new HashSet<>();
        for(Object k:keys){
            String action=(String)val(k,"action"),printed=(String)val(k,"printed");
            String sh=(String)val(k,"shifted"),al=(String)val(k,"alpha");
            RectF hit=(RectF)val(k,"area");
            ok(hit.width()>34&&hit.height()>32,"Tap area "+action);
            ok(labels.add(action),"Unique primary key "+action);
            ok(printed!=null&&!printed.isEmpty(),"Printed primary legend "+action);
            String phys=PhysicalKeyMap.shiftLegend(cw,action);
            if(!phys.isEmpty()){
                eq(phys,sh,"Gold text and SHIFT action map remain synchronized for "+action);
                legends++;
            }
            if(!cw){
                eq(PhysicalKeyMap.alphaLegend(false,action),al,"ES ALPHA map for "+action);
                if(!al.isEmpty())alphas++;
            }else ok(al.isEmpty(),"CW must not expose ES ALPHA legend "+action);
        }
        ok(legends>=14,"Enough physical gold secondary legends: "+legends);
        if(!cw)ok(alphas>=8,"ES has A-F and X/Y/M alpha marks");
        else ok(labels.containsAll(Arrays.asList("HOME","SETTINGS","BACK","CATALOG","FUNCTION","VARIABLE","TOOLS")),
            "CW dedicated control keys");
    }
    public static void main(String[] ignored)throws Exception{
        for(int[] phone:new int[][]{{1080,2340},{1170,2532},{1080,2400},{1440,3120},{1284,2778}}){
            float scale=PhoneTypography.legendScale(phone[0],phone[1]);
            ok(scale>=.96f&&scale<=1.08f,"Phone portrait letter proportions");
            for(int setting=0;setting<=2;setting++){
                float label=PhoneTypography.legendSize(false,setting,scale);
                ok(label>=13.4f&&label<19f,"Readable physical gold legend at "+phone[0]+"x"+phone[1]);
            }
            ok(PhoneTypography.legendSize(false,2,scale)>PhoneTypography.legendSize(false,1,scale),
                "Larger preset is actually larger");
        }
        for(boolean cw:new boolean[]{false,true}){
            Session s=new Session("PROFILE:"+(cw?"CW":"ES"));
            checkKeys(s.skin,cw);
            float expected=1.08f;
            float actual=(Float)f(CalculatorSkin.class,"lcdTypeScale").get(s.skin);
            ok(Math.abs(actual-expected)<.001,"108% readable LCD typography default");
        }
        // The CW Ratio drawing has exactly three selectable coefficient cells;
        // X and mathematical punctuation are not touch-selectable input values.
        for(boolean first:new boolean[]{false,true}){
            for(int col=0;col<3;col++)
                eq(col,CwCoefficientScreen.ratioHitValue(CwCoefficientScreen.ratioCenter(col,first),first),
                   "Touch the visible Ratio coefficient "+col);
            for(float operator:new float[]{.265f,.5f,.735f})
                eq(-1,CwCoefficientScreen.ratioHitValue(operator,first),
                    "Ratio punctuation is not a hidden editable field at "+operator);
        }
        Session ratio=new Session("PROFILE:CW","APP:11","MENU_PICK:0");
        CalculatorGrid g=ratio.grid();
        ok(g!=null,"Ratio coefficient editor");
        ratio.tap(27+366f*CwCoefficientScreen.ratioCenter(2,true),68+83);
        eq(2,g.column(),"Ratio third coefficient receives real LCD tap");
        ratio.tap(27+366*.265f,68+83);
        eq(2,g.column(),"Ratio colon does not change active coefficient");
        // Ratio and Simul Equation natural output should DRAW a fraction bar,
        // rather than rendering the exact 9/2 as a one-line ASCII division.
        Method fractionGlyph=method(CalculatorSkin.class,"drawPageFraction",
            android.graphics.Canvas.class,String.class,int.class,float.class);
        android.graphics.Canvas drawing=new android.graphics.Canvas();
        eq(true,fractionGlyph.invoke(ratio.skin,drawing,"9/2",0xff000000,150f),
            "Natural MathO solution uses a stacked fractional glyph");
        eq(false,fractionGlyph.invoke(ratio.skin,drawing,"1+sqrt(2)",0xff000000,150f),
            "Nonfraction solutions are left to the existing renderer");
        // Representative mode entry and BACK paths that had previously been
        // incorrectly routed to generic editor screens.
        Session equation=new Session("PROFILE:CW","APP:5","MENU_PICK:0","MENU_PICK:1");
        ok(CwCoefficientScreen.simultaneous((String)f(f(MainActivity.class,"activeGrid").get(equation.app).getClass(),"title").get(f(MainActivity.class,"activeGrid").get(equation.app))),
           "Simul Equation uses its mathematical coefficient editor");
        equation.press("BACK");eq("SIMUL EQUATION",equation.menu(),"Simul BACK returns to unknown-count menu");
        Session inequality=new Session("PROFILE:CW","APP:6","MENU_PICK:0","MENU_PICK:2");
        ok(inequality.grid()!=null,"Inequality coefficients available");
        inequality.press("BACK");eq("INEQUALITY • TYPE",inequality.menu(),"Inequality BACK returns to sign menu");
        // A single-line polynomial/inequality formula reserves width for its
        // comparison suffix. Tapping '≥0' or '=0' must NOT change a coefficient.
        for(boolean polynomial:new boolean[]{false,true}){
            Session polynomialOrInequality=polynomial?
                new Session("PROFILE:CW","APP:5","MENU_PICK:1","MENU_PICK:0"):
                new Session("PROFILE:CW","APP:6","MENU_PICK:0","MENU_PICK:2");
            CalculatorGrid editor=polynomialOrInequality.grid();
            int last=editor.columns-1;
            float drawingWidth=366f-32f-48f;
            float cx=27+16+drawingWidth*CwCoefficientScreen.expressionCenter(last,editor.columns);
            polynomialOrInequality.tap(cx,68+65);
            eq(last,editor.column(),"Equation coefficient hit agrees with shortened formula row");
            polynomialOrInequality.tap(393-28,68+65);
            eq(last,editor.column(),"Visible equation comparison symbol is not editable");
        }
        Session distribution=new Session("PROFILE:CW","APP:2");
        eq("Binomial PD",((String[])f(CalculatorSkin.class,"menuItems").get(distribution.skin))[0],"Distribution type order");
        Session matrix=new Session("PROFILE:CW","APP:9","VARIABLE","MENU_PICK:0","MENU_PICK:2");
        ok(matrix.grid()!=null&&matrix.grid().columns==2,"Matrix enters register editor");
        Session vector=new Session("PROFILE:CW","APP:10","VARIABLE","MENU_PICK:0","MENU_PICK:1");
        ok(vector.grid()!=null&&vector.grid().columns==1,"Vector enters dimension editor");
        Session base=new Session("PROFILE:CW","APP:8");
        for(String state:new String[]{"Dec","Hex","Bin","Oct"}){
            Object b=f(MainActivity.class,"physicalBase").get(base.app);
            eq(state,method(b.getClass(),"indicator").invoke(b),"Base-N numeral mode "+state);
            base.press("FORMAT");
        }
        System.out.println("PASS: "+assertions+" v4.4 physical UI glyph/phone layout/menu assertions");
    }
}
