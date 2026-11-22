import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.lang.reflect.*;
import java.util.*;

/** Source-level rendering contracts, not an Android screenshot comparison. */
public final class V4181CwStatusAndKeyArtworkUiTest {
    private static int count;
    static void ok(boolean condition,String message){count++;if(!condition)throw new AssertionError(message);}
    static Object field(Object obj,String name)throws Exception{
        Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);
    }
    static Object invoke(Object obj,String name,Class<?>[] types,Object...values)throws Exception{
        Method m=obj.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(obj,values);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static final class Trace extends Canvas {
        final List<String> texts=new ArrayList<>();
        int lines,rectangles;
        @Override public void drawText(String s,float x,float y,Paint p){texts.add(s);}
        @Override public void drawLine(float x,float y,float a,float b,Paint p){lines++;}
        @Override public void drawRoundRect(android.graphics.RectF bounds,float rx,float ry,Paint p){rectangles++;}
        boolean has(String s){return texts.contains(s);}
    }
    static void flag(List<String> all,String name,boolean expected){ok(all.contains(name)==expected,name+" flag expected="+expected+" got "+all);}
    public static void main(String[] args)throws Exception {
        List<String> normal=CwLcdIndicators.visible(false,true,"DEG",DisplayFormat.Mode.NORM1,false,false,false,false);
        flag(normal,"MATH_IO",true);flag(normal,"D",true);flag(normal,"i",true);
        flag(normal,"S",false);flag(normal,"FIX",false);flag(normal,"SCI",false);
        List<String> polar=CwLcdIndicators.visible(true,true,"RAD",DisplayFormat.Mode.SCI,true,true,true,true);
        for(String flag:new String[]{"S","MATH_IO","R","SCI","E","∠","▲","▼"})flag(polar,flag,true);
        flag(polar,"i",false);flag(polar,"FIX",false);
        List<String> line=CwLcdIndicators.visible(false,false,"GRAD",DisplayFormat.Mode.FIX,false,false,false,false);
        flag(line,"MATH_IO",false);flag(line,"G",true);flag(line,"FIX",true);
        ok(line.size()<polar.size(),"shorter status set has fewer indicators");
        try{CwLcdIndicators.visible(false,true,"bogus",DisplayFormat.Mode.NORM1,false,false,false,false);
            throw new AssertionError("Unknown angle was accepted");}
        catch(IllegalArgumentException expected){count++;}
        try{normal.add("UNEXPECTED");throw new AssertionError("Mutable status list");}
        catch(UnsupportedOperationException expected){count++;}
        MainActivity app=new MainActivity();
        invoke(app,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
        invoke(app,"onKey",new Class<?>[]{String.class},"PROFILE:CW");
        CalculatorSkin skin=(CalculatorSkin)field(app,"skin");
        Trace standard=new Trace();
        invoke(skin,"drawCwStatusBar",new Class<?>[]{Canvas.class,int.class},standard,0xff112233);
        ok(standard.has("D"),"CW screen draws degree indicator");
        ok(standard.has("i"),"CW screen draws complex rectangular indicator");
        ok(standard.lines>=4,"MathIO mini root icon and status divider drawn as vectors");
        ok(!standard.has("CW")&&!standard.has("COMP"),"status bar is not generic mode breadcrumb");
        skin.setCwIndicatorSettings(DisplayFormat.Mode.FIX,true,true,false,false);
        Trace changed=new Trace();
        invoke(skin,"drawCwStatusBar",new Class<?>[]{Canvas.class,int.class},changed,0xff112233);
        for(String item:new String[]{"D","FIX","E","∠"})ok(changed.has(item),"LCD updated "+item);
        ok(!changed.has("i"),"polar indicator replaces rectangular");
        skin.setNaturalDisplay(false);
        Trace lineIO=new Trace();
        invoke(skin,"drawCwStatusBar",new Class<?>[]{Canvas.class,int.class},lineIO,0xff112233);
        ok(lineIO.lines<changed.lines,"LineIO omits MathIO vector icon");
        List<?> keys=(List<?>)field(skin,"keys");
        for(String keyName:new String[]{"a b/c","√","xʸ","x²","CATALOG","SHIFT","FORMAT"}){
            Object key=keys.stream().filter(k->{try{return field(k,"action").equals(keyName);}catch(Exception ex){return false;}})
                    .findFirst().orElseThrow(()->new AssertionError("Missing CW "+keyName+" key"));
            Trace art=new Trace();
            boolean pictogram=(Boolean)invoke(skin,"drawKeyPictogram",
                    new Class<?>[]{Canvas.class,key.getClass(),float.class,int.class,float.class},art,key,480f,0xff111111,16f);
            if(keyName.equals("FORMAT"))ok(!pictogram,"FORMAT must print the hardware text, not the former F/menu glyph");
            else ok(pictogram&&art.lines+art.rectangles>0,"vector art required for "+keyName);
            if(keyName.equals("a b/c"))ok(art.rectangles>=2,"fraction contains both filled template slots");
            if(keyName.equals("xʸ"))ok(art.rectangles>=2,"power contains base and exponent slots");
        }
        ok(PhysicalKeyMap.shiftLegend(true,"a b/c").equals("mixed"),"CW SHIFT fraction still maps to mixed fraction");
        ok(PhysicalKeyMap.shiftLegend(true,"x²").equals("log"),"CW inverse power key label retained");
        ok(PhysicalKeyMap.shiftLegend(true,"log").equals("10ˣ"),"base-10 power legend unchanged");
        System.out.println("PASS: "+count+" v4.18.1 CW status/art UI assertions");
    }
}
