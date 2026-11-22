import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.ui.CommercialKeypadLayout;
import com.novacalc.app.math.CommercialCalculator;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.RectF;
import java.lang.reflect.*;
import java.util.*;
/** Machine-generated key inventory; it does NOT score pixel accuracy. */
public class V4209KeyInventoryExport {
    private static Object get(Object o,String name)throws Exception {
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static String csv(Object value) {
        String s=value==null?"":String.valueOf(value);
        return "\""+s.replace("\"","\"\"")+"\"";
    }
    private static void output(String model,String orientation,int row,int column,String action,
                                String face,String shift,String alpha,String glyph,String rect){
        for(String v:new String[]{model,orientation,String.valueOf(row),String.valueOf(column),
                 action,face,shift,alpha,glyph,rect})System.out.print(csv(v)+",");
        System.out.println(csv("Source inventory; physical screenshot check pending"));
    }
    private static void keys(CalculatorSkin skin,String profile,String orientation,int w,int h)throws Exception {
        skin.setSizeForTest(w,h);
        Method draw=CalculatorSkin.class.getDeclaredMethod("drawCalculatorFrame",Canvas.class);
        draw.setAccessible(true);draw.invoke(skin,new Canvas());
        int n=0;
        for(Object k:(List<?>)get(skin,"keys")) {
            String action=(String)get(k,"action");RectF a=(RectF)get(k,"area");
            String face=(String)get(k,"printed");String shift=(String)get(k,"shifted");
            String alpha=(String)get(k,"alpha");
            Method icon=CalculatorSkin.class.getDeclaredMethod("drawKeyPictogram",Canvas.class,k.getClass(),float.class,int.class,float.class);
            icon.setAccessible(true);
            boolean vector=(Boolean)icon.invoke(skin,new Canvas(),k,a.centerY(),0xff123456,16f);
            output(profile,orientation,n++,0,action,face,shift,alpha,vector?"Vector pictogram":"Text face",
                    a.left+"/"+a.top+"/"+a.right+"/"+a.bottom);
        }
    }
    public static void main(String[] args)throws Exception {
        System.out.println("model,orientation,key_index_or_row,column,action,printed,SHIFT,ALPHA,art_route,rectangle,verification");
        CalculatorSkin skin=new CalculatorSkin(new Activity(),k->{});
        skin.setProfile(false);keys(skin,"fx-991ES","portrait",420,875);
        keys(skin,"fx-991ES","landscape",900,480);
        skin.setProfile(true);skin.setEnhancedProfile(false);
        keys(skin,"fx-991CW","portrait",420,875);
        keys(skin,"fx-991CW","landscape",900,480);
        skin.setEnhancedProfile(true);
        keys(skin,"NovaCalc Enhanced","portrait",420,875);
        keys(skin,"NovaCalc Enhanced","landscape",900,480);
        for(CommercialCalculator.Model model:CommercialCalculator.Model.values()) {
            CommercialKeypadLayout layout=CommercialKeypadLayout.forModel(model);
            for(int row=0;row<6;row++)for(int col=0;col<6;col++) {
                String key=layout.keyAt(row,col);if(key!=null)
                    output(model==CommercialCalculator.Model.DJ_120D?"DJ-120D":"MJ-12D",
                        "six-column grid",row,col,key,key,"","","Native Android text keycap",
                        "cell " + (row+1) + ":" + (col+1));
            }
        }
    }
}
