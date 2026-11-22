import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

/** Production-renderer regression for modal LCD layers and bottom-line clearance.
 * Records text drawn through Android API stubs; NOT a native pixel screenshot. */
public final class V4184LcdMenuOverlayUiTest {
    private static int checks;
    private static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
    private static Object field(Object o,String name)throws Exception{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static Object invoke(Object o,String name,Class<?>[] types,Object...args)throws Exception{
        Method method=o.getClass().getDeclaredMethod(name,types);method.setAccessible(true);
        try{return method.invoke(o,args);}catch(InvocationTargetException ex){throw new AssertionError(name,ex.getCause());}
    }
    private static final class Mark{
        final String text;final float y;
        Mark(String text,float y){this.text=text;this.y=y;}
    }
    private static class RecordingCanvas extends Canvas{
        final List<Mark> labels=new ArrayList<>();
        @Override public void drawText(String value,float x,float y,Paint p){labels.add(new Mark(value,y));}
        boolean has(String value){for(Mark m:labels)if(m.text.contains(value))return true;return false;}
        float yOf(String value){for(Mark m:labels)if(m.text.contains(value))return m.y;return Float.NaN;}
    }
    private static RecordingCanvas draw(CalculatorSkin skin)throws Exception{
        RecordingCanvas canvas=new RecordingCanvas();
        invoke(skin,"display",new Class<?>[]{Canvas.class},canvas);
        return canvas;
    }
    private static class Device{
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        Device(String profile)throws Exception{
            invoke(app,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
            skin=(CalculatorSkin)field(app,"skin");
            key("PROFILE:"+profile);
            if(!profile.equals("ES"))key("APP:0");
        }
        void key(String value)throws Exception{invoke(app,"onKey",new Class<?>[]{String.class},value);}
        void menu(String title,String[] choices,IntConsumer callback)throws Exception{
            invoke(app,"showKeyMenu",new Class<?>[]{String.class,String[].class,IntConsumer.class},
                    title,choices,callback);
        }
    }
    public static void main(String[] args)throws Exception{
        for(String profile:new String[]{"ES","CW","ENHANCED"}){
            Device device=new Device(profile);
            device.skin.showResultPages("PREVIOUS RESULT",new String[]{
                    "P = 0.0000000000000012345678910111213141516171819"});
            check(draw(device.skin).has("PREVIOUS RESULT"),profile+" first shows earlier result");
            AtomicInteger selected=new AtomicInteger(-1);
            device.menu("TOOLS • TEST",new String[]{"First option","Second option","Third option"},selected::set);
            RecordingCanvas menu=draw(device.skin);
            check(menu.has("TOOLS • TEST"),profile+" menu heading is visible above prior result");
            check(menu.has("First option"),profile+" menu entries appear");
            check(!menu.has("PREVIOUS RESULT"),profile+" old result title hidden during menu");
            check(!menu.has("0.0000000000000012345"),profile+" old result value hidden during menu");
            device.key("DOWN");
            check(device.skin.selectedMenuItem()==1,profile+" arrow operates menu not retained page");
            device.key("EXE");
            check(selected.get()==1,profile+" EXE executes active menu item");
            check(!device.skin.isMenuOpen(),profile+" menu closes after execution");
            device.skin.showHome();
            if(!profile.equals("ES")){
                check(device.skin.isHomeOpen(),profile+" HOME opens launcher");
                check(!device.skin.isResultPagesOpen(),profile+" HOME clears stale result overlay");
                check(draw(device.skin).has("HOME"),profile+" HOME drawn instead of old result");
            }
            device.skin.showStatisticsResults("STAT RESULT ORIGINAL",
                    new String[]{"x","sum"},new String[]{"345678.9012","909090909.123"});
            device.menu("STAT TOOLS TEST",new String[]{"Edit","Sort","Frequency"},selected::set);
            check(draw(device.skin).has("STAT TOOLS TEST"),profile+" statistics menu overlays result view");
            check(!draw(device.skin).has("STAT RESULT ORIGINAL"),profile+" statistics result hidden by menu");
            device.key("DOWN");
            check(device.skin.selectedMenuItem()==1,profile+" stats result arrows do not intercept menu");
            device.key("EXE");
            check(selected.get()==1,profile+" stats menu selection dispatched");
            device.skin.showResultPages("PRIOR ANSWER",new String[]{"x = 123456789.1234567890123"});
            device.skin.showInfo("INFO SHOWN", "Explanation");
            device.menu("NEW MENU",new String[]{"Option"},n->{});
            check(!device.skin.isInfoOpen(),profile+" new menu closes stale info overlay");
            check(draw(device.skin).has("NEW MENU"),profile+" new menu renders correctly");
        }
        Device cw=new Device("CW");
        RectF rect=(RectF)field(cw.skin,"lcd");
        for(int font=0;font<=2;font++){
            cw.skin.setLcdTypeScale(font);
            String[] options=new String[20];
            for(int i=0;i<options.length;i++)options[i]="TESTROW_"+i;
            cw.skin.showMenu("LIST",options);
            RecordingCanvas canvas=draw(cw.skin);
            float footer=canvas.yOf("select");
            check(Float.isFinite(footer),"menu footer visible at font "+font);
            int rendered=0;
            for(Mark m:canvas.labels){
                if(m.text.startsWith("TESTROW_")){
                    rendered++;
                    check(m.y<=footer-14,"menu row stays above bottom help line at font "+font);
                }
            }
            check(rendered>=4,"menu shows useful number of rows at font "+font);
            check(footer<=rect.bottom-4,"footer fully inside LCD at font "+font);
        }
        Device pages=new Device("CW");
        pages.skin.showResultPages("DISTRIBUTION • RESULT",new String[]{
                "P = 0.000000000000000000000000000000001234567890123456789"});
        RecordingCanvas recorded=draw(pages.skin);
        check(recorded.has("DISTRIBUTION • RESULT"),"long result title visible");
        float footer=recorded.yOf("BACK edit");
        check(Float.isFinite(footer),"result footer visible");
        for(Mark m:recorded.labels){
            if(m.text.contains("0.0000")||m.text.contains("123456"))
                check(m.y<=footer-18,"long result stays above the result footer");
        }
        System.out.println("PASS: "+checks+" v4.18.4 menu overlay, state, spacing and long-result assertions");
    }
}
