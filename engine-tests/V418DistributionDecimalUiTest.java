import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import java.lang.reflect.*;
import java.util.*;

/** Exercises actual LCD renderer with API-stub recording canvas. Not a pixel test. */
public final class V418DistributionDecimalUiTest {
    static int count;
    static void check(boolean result,String message){count++;if(!result)throw new AssertionError(message);}
    static Object field(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static void call(Object target,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=target.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{m.invoke(target,args);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static boolean callBoolean(Object target,String name)throws Exception{
        Method m=target.getClass().getDeclaredMethod(name);m.setAccessible(true);
        return (Boolean)m.invoke(target);
    }
    static class RecordingCanvas extends Canvas{
        final List<String> printed=new ArrayList<>();
        @Override public void drawText(String text,float x,float y,Paint p){printed.add(text);}
        boolean has(String token){for(String t:printed)if(t.contains(token))return true;return false;}
    }
    public static void main(String[] args)throws Exception{
        MainActivity app=new MainActivity();
        call(app,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
        call(app,"onKey",new Class<?>[]{String.class},"PROFILE:CW");
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        DistributionList list=new DistributionList(DistributionList.Kind.BINOMIAL_PD);
        list.set(0,"15");list.calculateBinomial(20,.05,new DisplayFormat());
        skin.showDistribution(list);list.selectColumn(1);
        RecordingCanvas canvas=new RecordingCanvas();
        call(skin,"drawDistribution",new Class<?>[]{Canvas.class,int.class},canvas,0xff111111);
        check(canvas.has("P"),"physical distribution P column present");
        check(canvas.has("E-"),"small probability rendered in scientific notation rather than tail-only digits");
        String full="P=0."+"0".repeat(65)+"123456789012345";
        RecordingCanvas selected=new RecordingCanvas();
        call(skin,"drawSelectedValue",new Class<?>[]{Canvas.class,String.class,int.class},selected,full,0xff111111);
        check(selected.has("≈")||selected.has("E-"),"long selected numeric begins with readable summary");
        check(field(skin,"lcdSelectedIdentity").equals(full),"original precision retained for detail paging");
        call(skin,"turnSelectedValuePage",new Class<?>[]{int.class},1);
        RecordingCanvas detail=new RecordingCanvas();
        call(skin,"drawSelectedValue",new Class<?>[]{Canvas.class,String.class,int.class},detail,full,0xff111111);
        check(detail.has("P=0."),"first original characters readable after first swipe");
        check((Integer)field(skin,"lcdSelectedPage")==1,"page remains on detail screen");
        String pageResult="P = 0.00000000000001234567890123456789";
        skin.showResultPages("DISTRIBUTION • RESULT",new String[]{pageResult});
        RecordingCanvas result=new RecordingCanvas();
        call(skin,"drawResultPage",new Class<?>[]{Canvas.class,int.class},result,0xff111111);
        check(result.has("P ="),"distribution result label preserved");
        check(result.has("×10")&&result.has("-14"),
                "long probability uses raised scientific exponent on its dedicated line");
        check(Boolean.TRUE.equals(callBoolean(skin,"resultValueNeedsPaging")),"long Distribution result can be horizontally paged");
        RectF screen=(RectF)field(skin,"lcd");
        float y=screen.top+screen.height()*.82f;
        float start=screen.left+screen.width()*.77f,end=screen.left+screen.width()*.20f;
        skin.onTouchEvent(MotionEvent.obtain(10,10,MotionEvent.ACTION_DOWN,start,y,0));
        skin.onTouchEvent(MotionEvent.obtain(10,45,MotionEvent.ACTION_UP,end,y,0));
        check((Integer)field(skin,"lcdValuePage")==1,"horizontal gesture pages Distribution long numeric result");
        skin.showResultPages("DISTRIBUTION • RESULT",new String[]{"P = 0.5"});
        check((Integer)field(skin,"lcdValuePage")==0,"new result starts at the beginning");
        check(!callBoolean(skin,"resultValueNeedsPaging"),"short probability uses ordinary result navigation");
        System.out.println("PASS: "+count+" v4.18 renderer integration assertions");
    }
}
