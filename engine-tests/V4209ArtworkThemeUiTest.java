import com.novacalc.app.math.EnhancedUiPalette;
import com.novacalc.app.ui.CalculatorSkin;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.lang.reflect.*;
import java.util.*;

/** UI source/stub assertions, not image-difference or physical hardware certification. */
public final class V4209ArtworkThemeUiTest {
    private static int assertions=0;
    private static void ok(boolean condition,String reason){ assertions++;if(!condition)throw new AssertionError(reason); }
    private static Object field(Object value,String name)throws Exception {
        Field f=value.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(value);
    }
    private static String geometry(CalculatorSkin skin)throws Exception {
        List<?> keys=(List<?>)field(skin,"keys");
        StringBuilder b=new StringBuilder();
        Set<String> actions=new HashSet<>();
        for(Object key:keys){
            String action=(String)field(key,"action");
            RectF area=(RectF)field(key,"area");
            ok(area.right>area.left&&area.bottom>area.top,"positive key dimensions: "+action);
            ok(actions.add(action),"no duplicate touch action: "+action);
            b.append(action).append('@').append(area.left).append(',').append(area.top)
             .append(',').append(area.right).append(',').append(area.bottom).append(';');
        }
        return b.toString();
    }
    private static final class Painted extends Canvas {
        final List<String> text=new ArrayList<>();
        final Set<Integer> fills=new HashSet<>();
        int circles=0;
        @Override public void drawCircle(float x,float y,float r,Paint p){circles++;}
        @Override public void drawText(String v,float x,float y,Paint p){ text.add(v); }
        @Override public void drawRoundRect(RectF r,float rx,float ry,Paint p){ fills.add(p.getColor()); }
        boolean contains(String fragment){return text.stream().anyMatch(s->s.contains(fragment));}
    }
    private static Painted draw(CalculatorSkin skin)throws Exception{
        return draw(skin,420,875);
    }
    private static Painted draw(CalculatorSkin skin,int width,int height)throws Exception{
        skin.setSizeForTest(width,height);
        Method method=CalculatorSkin.class.getDeclaredMethod("drawCalculatorFrame",Canvas.class);
        method.setAccessible(true);Painted c=new Painted();method.invoke(skin,c);return c;
    }
    public static void main(String[] args)throws Exception{
        CalculatorSkin skin=new CalculatorSkin(new Activity(),key->{});
        skin.setProfile(false);
        String es=geometry(skin);
        Painted originalEs=draw(skin);
        ok(!originalEs.contains("NOVA / ENHANCED"),"ES must never show Enhanced theme");
        ok(originalEs.contains("ES SCIENTIFIC"),"ES housing identity preserved");
        ok(originalEs.circles>=3,"ES REPLAY navigation is circular in hardware-art renderer");
        skin.setProfile(true);skin.setEnhancedProfile(false);
        String cw=geometry(skin);
        Painted originalCw=draw(skin);
        ok(!originalCw.contains("NOVA / ENHANCED"),"CW must never show Enhanced theme");
        ok(originalCw.contains("CW • CLASSWIZ"),"CW physical housing identity preserved");
        skin.setEnhancedProfile(true);
        ok(geometry(skin).equals(cw),"Enhanced redesign preserves the exact working CW touch geometry");
        Painted enhanced=draw(skin);
        ok(enhanced.contains("NOVA / ENHANCED"),"Enhanced draws new workbench header");
        ok(enhanced.contains("WORKSPACE"),"Enhanced exposes workbench on screen");
        ok(enhanced.fills.contains(EnhancedUiPalette.SHELL),"Enhanced uses its own outer shell");
        ok(enhanced.fills.contains(EnhancedUiPalette.BEZEL),"Enhanced uses distinct bezel");
        ok(enhanced.fills.contains(EnhancedUiPalette.fill("7","7")),"Enhanced numeric key fill draws");
        ok(enhanced.fills.contains(EnhancedUiPalette.fill("EXE","EXE")),"Enhanced execute key fill draws");
        ok(EnhancedUiPalette.fill("EXE","EXE")!=EnhancedUiPalette.fill("7","7"),"execute and digit color distinguishable");
        ok(EnhancedUiPalette.fill("DEL","DEL")!=EnhancedUiPalette.fill("AC","AC"),"delete and all-clear distinguishable");
        ok(!es.equals(cw),"ES and CW physical key maps remain model-specific");
        skin.setEnhancedProfile(false);
        ok(geometry(skin).equals(cw),"leaving Enhanced restores original CW touch map");
        Painted again=draw(skin);
        ok(again.contains("CW • CLASSWIZ")&&!again.contains("NOVA / ENHANCED"),"no theme leakage to original CW");
        skin.setProfile(false);
        ok(geometry(skin).equals(es),"switching to ES restores original touch map");
        // Landscape uses a different physical key map; Enhanced must inherit
        // only the CW hitboxes while retaining its own visual palette.
        Painted esWide=draw(skin,900,480);
        ok(esWide.contains("ES / SCIENTIFIC"),"landscape ES reference housing retained");
        String esLandscape=geometry(skin);
        skin.setProfile(true);skin.setEnhancedProfile(false);
        Painted cwWide=draw(skin,900,480);
        ok(cwWide.contains("CW / CLASSWIZ-STYLE"),"landscape CW reference housing retained");
        String cwLandscape=geometry(skin);
        ok(!cwLandscape.equals(esLandscape),"landscape ES/CW physical maps distinct");
        skin.setEnhancedProfile(true);
        Painted enhancedWide=draw(skin,900,480);
        ok(enhancedWide.contains("NOVA / ENHANCED"),"landscape Enhanced workbench identity");
        ok(geometry(skin).equals(cwLandscape),"landscape Enhanced touch geometry matches tested CW arrangement");
        skin.setEnhancedProfile(false);
        ok(geometry(skin).equals(cwLandscape),"CW restored after landscape Enhanced exit");
        System.out.println("PASS: "+assertions+" v4.20.9 artwork/theme and physical isolation assertions");
    }
}
