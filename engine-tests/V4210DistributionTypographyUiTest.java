import com.novacalc.app.ui.CalculatorSkin;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.lang.reflect.*;
import java.util.*;

/** Fixed-size Distribution cell text with full-value inspection kept elsewhere. */
public final class V4210DistributionTypographyUiTest {
    static int checks;
    static void ok(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    static final class CanvasLog extends Canvas {
        final List<Float> sizes=new ArrayList<>();
        final List<String> texts=new ArrayList<>();
        @Override public void drawText(String text,float x,float y,Paint p){
            texts.add(text);sizes.add(p.getTextSize());
        }
    }
    public static void main(String[] args)throws Exception{
        CalculatorSkin skin=new CalculatorSkin(new Activity(),k->{});
        skin.setProfile(true);
        skin.setSizeForTest(420,875);
        Method draw=CalculatorSkin.class.getDeclaredMethod("drawDistributionCell",Canvas.class,
                String.class,float.class,float.class,float.class,int.class);
        draw.setAccessible(true);
        CanvasLog canvas=new CanvasLog();
        float same=0;
        for(String value:new String[]{"0.5","0.0000000000000000000000123","1.23456789012345E-17","987654321.123456789"}){
            draw.invoke(skin,canvas,value,120f,130f,95f,0xff111111);
            ok(!canvas.sizes.isEmpty(),"draws cell preview");
            float size=canvas.sizes.get(canvas.sizes.size()-1);
            if(same==0)same=size;
            ok(Math.abs(size-same)<0.01f,"long numeric previews keep the same physical font size");
        }
        ok(canvas.texts.get(0).equals("0.5"),"short cell remains unchanged");
        System.out.println("PASS: "+checks+" v4.21 fixed-size Distribution LCD assertions");
    }
}
