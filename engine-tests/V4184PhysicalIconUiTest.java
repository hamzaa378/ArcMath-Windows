import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;
import java.util.*;

/** Original vector redraw audit: source-level draw calls, not pixel-matched device screenshots. */
public final class V4184PhysicalIconUiTest {
    private static int assertions;
    private static void check(boolean b,String description){assertions++;if(!b)throw new AssertionError(description);}
    private static Object field(Object obj,String name)throws Exception{
        Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);
    }
    private static Object call(Object obj,String name,Class<?>[] signature,Object...arguments)throws Exception{
        Method method=obj.getClass().getDeclaredMethod(name,signature);method.setAccessible(true);
        return method.invoke(obj,arguments);
    }
    static final class RecordingCanvas extends Canvas {
        final List<String> texts=new ArrayList<>();
        int lines,rectangles;
        @Override public void drawText(String text,float x,float y,Paint paint){texts.add(text);}
        @Override public void drawLine(float x,float y,float x2,float y2,Paint paint){lines++;}
        @Override public void drawRoundRect(RectF bounds,float xradius,float yradius,Paint paint){rectangles++;}
        boolean has(String s){return texts.contains(s);}
    }
    public static void main(String[] args)throws Exception{
        MainActivity app=new MainActivity();
        call(app,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
        call(app,"onKey",new Class<?>[]{String.class},"PROFILE:CW");
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        for(int idx=0;idx<13;idx++){
            RecordingCanvas c=new RecordingCanvas();
            call(skin,"drawHomeIcon",new Class<?>[]{Canvas.class,int.class,float.class,float.class,int.class},
                    c,idx,100f,100f,0xff112233);
            check(c.lines+c.rectangles+c.texts.size()>0,"HOME icon "+idx+" must not be empty");
            if(idx==0){
                for(String mark:new String[]{"×","÷","+","="})check(c.has(mark),"Calculate icon "+mark);
                check(!c.has("x²+1"),"Calculate no longer uses unrelated x²+1 icon");
            }
            if(idx==5){check(c.has("xy=0"),"Equation original expression icon");check(!c.has("x²"),"no fake equation power icon");}
            if(idx==6){check(c.has("xy>0"),"Inequality original expression icon");check(!c.has("x²>0"),"no fake inequality power icon");}
            if(idx==8){check(c.has("10")&&c.has("16"),"Base-N radix labels drawn");}
            if(idx==11){check(c.rectangles>=4,"Ratio has two outlined input boxes");check(!c.has("A:B"),"Ratio no longer hardcodes unrelated A:B glyph");}
            if(idx==12){check(c.rectangles>=3&&c.lines>=4,"Math Box depicts both dice and diamond");}
        }
        List<?> keys=(List<?>)field(skin,"keys");
        for(String action:new String[]{"VARIABLE","CATALOG","TOOLS","SHIFT","a b/c","√","xʸ","x²","HOME","BACK"}){
            Object key=null;
            for(Object candidate:keys)if(action.equals(field(candidate,"action"))){key=candidate;break;}
            check(key!=null,action+" exists on CW keypad");
            RecordingCanvas icon=new RecordingCanvas();
            boolean didDraw=(Boolean)call(skin,"drawKeyPictogram",
                    new Class<?>[]{Canvas.class,key.getClass(),float.class,int.class,float.class},
                    icon,key,470f,0xff112233,17f);
            check(didDraw,action+" has physical-style artwork");
            check(icon.lines+icon.rectangles>0,action+" uses vector strokes");
            if(action.equals("VARIABLE")){
                check(!icon.has("↔"),"VARIABLE uses geometry, not a device-dependent arrow font");
                check(icon.lines>=6,"VARIABLE has opposing vector arrows");
            }
        }
        System.out.println("PASS: "+assertions+" v4.18.4 documented HOME icon and key artwork assertions");
    }
}
