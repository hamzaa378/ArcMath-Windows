import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.NaturalMathLayout;
import android.graphics.Canvas;
import android.view.MotionEvent;
import java.lang.reflect.*;
import java.util.*;

/** Check actual CalculatorSkin.onTouchEvent routing with geometry-aware JVM stubs. */
public final class V38MathTouchUiTest {
    private static int assertions;
    private static void check(boolean value,String description){assertions++;if(!value)throw new AssertionError(description);}
    private static Field field(String name)throws Exception{
        Field f=CalculatorSkin.class.getDeclaredField(name);f.setAccessible(true);return f;
    }
    private static float number(CalculatorSkin skin,String fieldName)throws Exception{return field(fieldName).getFloat(skin);}
    private static float[] point(CalculatorSkin skin,int sourceOffset)throws Exception{
        NaturalMathLayout.Plan plan=(NaturalMathLayout.Plan)field("mathTapPlan").get(skin);
        NaturalMathLayout.Stop found=null;
        for(NaturalMathLayout.Stop stop:plan.stops)if(stop.sourceOffset==sourceOffset){found=stop;break;}
        if(found==null)throw new AssertionError("No caret anchor at "+sourceOffset+"; found "+plan.stops.stream().map(s->""+s.sourceOffset).toList());
        float scale=number(skin,"mathTapScale");
        return new float[]{number(skin,"mathTapLeft")+(found.x-number(skin,"mathTapScroll"))*scale,
             number(skin,"mathTapBaseline")+found.y*scale};
    }
    private static void emit(CalculatorSkin skin,float[] start,float[] end,long duration){
        skin.onTouchEvent(MotionEvent.obtain(0,100,MotionEvent.ACTION_DOWN,start[0],start[1],0));
        skin.onTouchEvent(MotionEvent.obtain(0,100+duration,MotionEvent.ACTION_UP,end[0],end[1],0));
    }
    static void run()throws Exception{
        for(boolean cw:new boolean[]{false,true}){
            List<String> sent=new ArrayList<>();
            CalculatorSkin skin=new CalculatorSkin(new android.content.Context(),sent::add);
            skin.setProfile(cw);skin.setNaturalDisplay(true);skin.feedbackSettings(false,false);
            String formula="sqrt((12)/(345))";
            skin.update(formula,"0",cw?"CALCULATE":"COMP","DEG",false,false,true,false,9,false,false);
            Method draw=CalculatorSkin.class.getDeclaredMethod("drawNaturalMath",Canvas.class,String.class,int.class);
            draw.setAccessible(true);
            check((Boolean)draw.invoke(skin,new Canvas(),formula,0xFF122211),"math display draw available");
            float[] numerator=point(skin,7),denominator=point(skin,12);
            check(denominator[1]>numerator[1],"numerator appears above denominator");
            emit(skin,numerator,numerator,60);
            check(!sent.isEmpty()&&sent.get(sent.size()-1).startsWith("MATHIO_CARET:"),"tap sends real caret event");
            sent.clear();
            emit(skin,numerator,numerator,600);
            check(!sent.isEmpty()&&sent.get(sent.size()-1).startsWith("MATHIO_ATOM:"),"long press selects an atom");
            sent.clear();
            emit(skin,numerator,denominator,140);
            check(!sent.isEmpty()&&sent.get(sent.size()-1).startsWith("MATHIO_SELECT:"),"drag sends selection endpoints");
        }
        System.out.println("PASS: "+assertions+" v3.8 real Canvas-keypad touch-route assertions (JVM stubs)");
    }
    public static void main(String[] args)throws Exception{run();}
}
