import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import java.lang.reflect.*;
import java.util.*;
import java.io.*;

/** Covers Canvas and real (non-mocked) production touch routing,
 * which the earlier UI dispatch-only tests never exercised. Android API
 * stubs remain insufficient to prove a physical phone no longer crashes.
 */
public final class V4191BaseNRenderingAndESLegendTest {
    static int assertions=0;
    static void ok(boolean value,String what){assertions++;if(!value)throw new AssertionError(what);}
    static Object get(Object target,String name)throws Exception {
        Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);
    }
    static Object invoke(Object target,String method,Class<?>[] types,Object... args)throws Exception {
        Method m=target.getClass().getDeclaredMethod(method,types);m.setAccessible(true);
        try{return m.invoke(target,args);}catch(InvocationTargetException e){throw new AssertionError(method,e.getCause());}
    }
    static class Ink {
        String text;float left,right,top,bottom,baseline,x;
        Ink(String t,float x,float y,Paint paint){
            text=t;baseline=y;this.x=x;
            float w=paint.measureText(t)*paint.getTextScaleX();
            switch(paint.getTextAlign()){
                case CENTER:left=x-w/2;break;
                case RIGHT:left=x-w;break;
                default:left=x;
            }
            right=left+w;top=y-paint.getTextSize();bottom=y+paint.getTextSize()*.25f;
        }
    }
    static class TracingCanvas extends Canvas {
        final ArrayList<Ink> text=new ArrayList<>();
        @Override public void drawText(String value,float x,float y,Paint paint){
            text.add(new Ink(value,x,y,paint));
        }
        boolean has(String word){for(Ink item:text)if(item.text.contains(word))return true;return false;}
    }
    static class BrokenCanvas extends TracingCanvas {
        boolean broken=true;
        @Override public void drawText(String value,float x,float y,Paint paint){
            if(broken){broken=false;throw new IllegalStateException("injected rendering fault");}
            super.drawText(value,x,y,paint);
        }
    }
    static class Device {
        final MainActivity a=new MainActivity();
        final CalculatorSkin skin;
        Device(String profile)throws Exception{
            invoke(a,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
            skin=(CalculatorSkin)get(a,"skin");key("PROFILE:"+profile);
        }
        void key(String v)throws Exception{invoke(a,"onKey",new Class[]{String.class},v);}
        void render(int w,int h)throws Exception{
            skin.setSizeForTest(w,h);
            TracingCanvas rendered=draw(new TracingCanvas());
            ok(!rendered.has("Display error"),"No unexpected renderer fallback at "+w+"x"+h);
        }
        TracingCanvas draw(TracingCanvas c)throws Exception{
            invoke(skin,"onDraw",new Class[]{Canvas.class},c);
            return c;
        }
    }
    static void assertPairLegends(Device d,int width,int height)throws Exception{
        d.skin.setSizeForTest(width,height);
        TracingCanvas canvas=d.draw(new TracingCanvas());
        @SuppressWarnings("unchecked")
        List<Object> keys=(List<Object>)get(d.skin,"keys");
        int pairs=0;
        for(Object k:keys){
            String sh=(String)get(k,"shifted"),al=(String)get(k,"alpha");
            if(sh.isEmpty()||al.isEmpty())continue;
            RectF area=(RectF)get(k,"area");
            Ink shift=null,alpha=null;
            for(Ink ink:canvas.text){
                if(ink.x<area.left||ink.x>area.right||ink.baseline<area.top-3||ink.baseline>area.top+19)continue;
                if(ink.text.equals(sh))shift=ink;
                if(ink.text.equals(al))alpha=ink;
            }
            ok(shift!=null,"ES secondary legend drawn for "+get(k,"action"));
            ok(alpha!=null,"ES alpha legend drawn for "+get(k,"action"));
            ok(shift.right<=alpha.left+.01f,"ES gold/pink text separation "+get(k,"action")+" goldR="+shift.right+" pinkL="+alpha.left);
            ok(shift.left>=area.left-1&&alpha.right<=area.right+1,
                    "ES combined legends remain within their key "+get(k,"action"));
            pairs++;
        }
        ok(pairs>=3,"At least three combined ES gold/pink legends verified");
    }
    public static void main(String[] ignored)throws Exception{
        // Physical Base-N is a CW HOME app. Advanced has its own independent Studio HOME.
        for(String profile:new String[]{"CW"}){
            Device d=new Device(profile);
            for(int w=0;w<3;w++){
                int width=new int[]{360,1080,2400}[w],height=new int[]{800,2400,1080}[w];
                for(int idx=0;idx<13;idx++){
                    d.key("HOME");d.key("APP:"+idx);
                    ok(!d.skin.isHomeOpen(),profile+" app "+idx+" HOME overlay removed");
                    d.render(width,height);
                }
            }
            d.key("HOME");
            for(int i=0;i<8;i++)d.key("RIGHT"); // actual CW HOME key cursor selection
            d.key("EXE");
            ok("BASE-N".equals(get(d.a,"mode")),profile+" physical HOME -> Base-N");
            ok(!d.skin.isHomeOpen(),profile+" Base-N closes HOME");
            ok(get(d.a,"physicalBase")!=null,profile+" Base-N model ready");
            TracingCanvas c=d.draw(new TracingCanvas());
            ok(!c.has("Display error"),profile+" Base-N drawing has no unhandled exception");
            ok(c.has("Decimal"),profile+" Base-N initial readout visible");
            d.key("0");d.key("÷");d.key("0");d.key("EXE");
            ok(Boolean.TRUE.equals(get(d.a,"error")),profile+" division by zero returns LCD error");
            d.draw(new TracingCanvas());
            d.key("AC");d.key("FORMAT");d.draw(new TracingCanvas());
            d.key("FORMAT");d.draw(new TracingCanvas());
            d.key("FORMAT");d.draw(new TracingCanvas());
            d.key("FORMAT");d.draw(new TracingCanvas());
            // Force a real render-time exception, AFTER dispatch, and verify
            // that a diagnostic screen appears rather than propagating a crash.
            BrokenCanvas broken=new BrokenCanvas();d.draw(broken);
            ok(broken.has("Display error"),profile+" injected renderer fault survives");
        }
        Device advanced = new Device("ENHANCED");
        ok(advanced.skin.isAdvancedStudioHomeOpen(), "Advanced Studio keeps its independent home");
        advanced.render(360,800);
        // The source of the original phone report: select the Base-N HOME
        // icon by a real MotionEvent tap, not just a synthetic APP:8 dispatch.
        Device touched=new Device("CW");
        touched.key("HOME");
        for(int i=0;i<8;i++)touched.key("RIGHT");
        touched.render(360,800);
        float ux=27+11+2*((366-34)/3f+6)+((366-34)/3f)*.5f;
        float uy=68+39+34;
        float px=ux*(360f/420f),py=uy*(800f/875f);
        touched.skin.onTouchEvent(MotionEvent.obtain(0,100,MotionEvent.ACTION_DOWN,px,py,0));
        touched.skin.onTouchEvent(MotionEvent.obtain(0,130,MotionEvent.ACTION_UP,px,py,0));
        ok("BASE-N".equals(get(touched.a,"mode")),"Actual HOME icon touch enters CW Base-N");
        ok(!touched.draw(new TracingCanvas()).has("Display error"),
            "Touch-selected Base-N draws without unexpected render fallback");
        // ES exposes Base-N via MODE->4 instead of the CW HOME launcher.
        Device esBase=new Device("ES");
        esBase.key("MODE");esBase.key("4");
        ok("BASE-N".equals(get(esBase.a,"mode")),"ES MODE->4 selects Base-N");
        ok(!esBase.draw(new TracingCanvas()).has("Display error"),
            "ES Base-N renders without exception");
        java.util.List<String> noAngle=CwLcdIndicators.visible(false,true,"",
            DisplayFormat.Mode.NORM1,false,false,false,false);
        ok(!noAngle.contains("D")&&!noAngle.contains("R")&&!noAngle.contains("G"),
            "Base-N status has no angle-unit badge");
        Device es=new Device("ES");
        for(int[] size:new int[][]{{360,800},{1080,2400},{2400,1080}})assertPairLegends(es,size[0],size[1]);
        for(int style=0;style<3;style++){
            es.skin.setAlternateLabelSize(style);
            for(int i=1;i<=8;i++){
                es.key("MODE");es.key(Integer.toString(i));
                es.render(360,800);es.render(1080,2400);es.render(2400,1080);
            }
            es.key("MODE");es.key("1");
            for(int[] size:new int[][]{{360,800},{1080,2400},{2400,1080}})assertPairLegends(es,size[0],size[1]);
        }
        System.out.println("PASS: "+assertions+" real Canvas-path/ES legend/physical HOME->Base-N assertions");
    }
}
