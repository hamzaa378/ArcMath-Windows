import android.app.Activity;
import android.widget.Button;
import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.ui.CommercialCalculatorScreen;
import com.novacalc.app.ui.CommercialKeypadLayout;
import java.lang.reflect.*;
import java.util.*;

/** v4.20.7 model-specific physical key alignment and accessible UI contracts. */
public final class V4207CommercialKeypadLayoutUiTest {
    static int checks=0;
    static void ok(boolean b,String what){checks++;if(!b)throw new AssertionError(what);}
    static Object call(Object o,String name,Class<?>[] types,Object...args)throws Exception{
        Method method=o.getClass().getDeclaredMethod(name,types);
        method.setAccessible(true);
        return method.invoke(o,args);
    }
    static void model(CommercialCalculator.Model model)throws Exception{
        CommercialKeypadLayout spec=CommercialKeypadLayout.forModel(model);
        boolean dj=model==CommercialCalculator.Model.DJ_120D;
        Set<String> keys=new HashSet<>();
        int plus=0,otherKeys=0;
        for(int row=0;row<6;row++){
            for(int col=0;col<6;col++){
                String key=spec.keyAt(row,col);
                if(key==null)continue;
                otherKeys++;
                keys.add(key);
                if("+".equals(key))plus++;
            }
        }
        ok(plus==1,"single tall plus exists");
        ok(spec.tallPlusColumn()==(dj?4:3),"tall plus aligned with physical model");
        ok(spec.keyAt(5,spec.tallPlusColumn())==null,"no hidden duplicate plus beneath tall key");
        ok(otherKeys==(dj?35:33),"key count matches original geometry");
        ok("AUTO REVIEW".equals(spec.keyAt(0,dj?2:2)),"review start on physical row");
        ok("CORRECT".equals(spec.keyAt(0,3)),"correct on physical row");
        ok("▲".equals(spec.keyAt(0,4))&&"▼".equals(spec.keyAt(0,5)),"review arrows aligned");
        ok("AC".equals(spec.keyAt(dj?2:2,dj?0:5)),"AC follows actual physical position");
        ok("MRC".equals(spec.keyAt(dj?1:3,dj?3:5)),"memory recall matches original key location");
        ok(keys.contains("M+")&&keys.contains("M-")&&keys.contains("MU")&&keys.contains("GT"),"hardware memory keys kept");
        ok(keys.contains("00")&&keys.contains("="),"numeric keys complete");
        ok(dj==keys.contains("GO TO")&&dj==keys.contains("000"),"DJ-only keys never leak into MJ");
        ok(dj||spec.keyAt(0,0)==null&&spec.keyAt(0,1)==null,"MJ review row starts at column three");
        CommercialCalculatorScreen screen=new CommercialCalculatorScreen(new Activity(),model,()->{});
        for(String k:new String[]{"AUTO REVIEW","CORRECT","DISP","▲","▼","MRC","GT","AC","C"}){
            Button button=(Button)call(screen,"keyButton",new Class[]{String.class},k);
            ok(button!=null,k+" renders as usable native key");
        }
        CommercialCalculator engine=screen.activeEngine();
        for(String k:new String[]{"1","2","+","3","="}){
            call(screen,"press",new Class[]{String.class},k);
        }
        ok(engine.value().intValue()==15,"redesigned UI preserves physical arithmetic");
        // Non-physical operations are accessible through Options, not fake keypad keys.
        ok(!keys.contains("TAPE")&&!keys.contains("REAR RESET")&&!keys.contains("ROUND / DEC"),
            "nonphysical controls are not front-panel buttons");
        call(screen,"showOptions",new Class[]{});
        call(screen,"showKeyGuide",new Class[]{});
        screen.shutdown();
    }
    static int width(int pixels,float density)throws Exception{
        Method method=CommercialCalculatorScreen.class.getDeclaredMethod("fittedKeypadWidthDp",int.class,float.class);
        method.setAccessible(true);
        return (Integer)method.invoke(null,pixels,density);
    }
    public static void main(String[] args)throws Exception{
        model(CommercialCalculator.Model.DJ_120D);
        model(CommercialCalculator.Model.MJ_12D);
        ok(width(720,2f)==340,"360dp phone uses 340dp bounded keypad");
        ok(width(640,2f)==300,"320dp phone uses 300dp bounded keypad");
        ok(width(2400,2f)==480,"landscape/tablet does not stretch to entire width");
        ok(width(1080,3f)==340,"density-independent sizing");
        ok(width(0,0)==340,"missing metrics has safe fallback");
        System.out.println("PASS: "+checks+" v4.20.7 aligned commercial key and UI assertions");
    }
}
