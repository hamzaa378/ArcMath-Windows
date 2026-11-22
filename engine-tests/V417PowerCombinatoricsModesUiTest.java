import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import android.view.MotionEvent;
import java.lang.reflect.*;
import java.util.*;

/** Tests real production key dispatch and LCD touch on Java Android stubs. */
public final class V417PowerCombinatoricsModesUiTest {
    static int n;
    static void yes(boolean b,String what){n++;if(!b)throw new AssertionError(what);}
    static void eq(Object a,Object b,String what){yes(Objects.equals(a,b),what+" expected="+b+" actual="+a);}
    static Object get(Object obj,String name)throws Exception {
        Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);
    }
    static void set(Object obj,String name,Object value)throws Exception {
        Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);f.set(obj,value);
    }
    static Object call(Object obj,String method,Class<?>[] types,Object...args)throws Exception {
        Method m=obj.getClass().getDeclaredMethod(method,types);m.setAccessible(true);return m.invoke(obj,args);
    }
    static String glyphs(NaturalMathLayout.Plan plan){
        StringBuilder b=new StringBuilder();for(NaturalMathLayout.Glyph g:plan.glyphs)b.append(g.text);return b.toString();
    }
    static class D {
        final MainActivity app=new MainActivity();
        final CalculatorSkin lcd;
        D(boolean cw)throws Exception{
            call(app,"onCreate",new Class[]{android.os.Bundle.class},new Object[]{null});
            lcd=(CalculatorSkin)get(app,"skin");key("PROFILE:"+(cw?"CW":"ES"));
            if(cw)key("APP:0");
        }
        void key(String...keys)throws Exception {
            for(String k:keys)try{call(app,"onKey",new Class[]{String.class},k);}
            catch(InvocationTargetException ex){throw new AssertionError("onKey "+k,ex.getCause());}
        }
        String expr()throws Exception{return get(app,"expr").toString();}
        String output()throws Exception{return (String)get(app,"output");}
        double ans()throws Exception{return ((Complex)get(app,"last")).re;}
        void screenTouch(int action,float x,float y){
            lcd.onTouchEvent(MotionEvent.obtain(10,action==MotionEvent.ACTION_DOWN?10:40,action,x,y,0));
        }
    }
    public static void main(String[] args)throws Exception{
        eq(CombinatoricsNotation.operator(false),"nPr","permutation encoded with canonical AST token");
        eq(CombinatoricsNotation.operator(true),"nCr","combination canonical token");
        eq(CombinatoricsNotation.display("10nPr4"),"10P4","LCD shows only P, not duplicate n/r");
        eq(CombinatoricsNotation.display("10nCr4"),"10C4","LCD shows only C");
        eq(CombinatoricsNotation.display(null),"","null safe LCD text");
        eq(CombinatoricsNotation.display("npr"),"P","case-insensitive token accepted");
        eq(glyphs(NaturalMathLayout.layoutResult("10nPr4",24f)),"10P4","MathI operator displays P between operands");
        eq(glyphs(NaturalMathLayout.layoutResult("10nCr4",24f)),"10C4","MathI operator displays C between operands");
        yes(NaturalMathLayout.layout("10nPr4",5,24f).containsCaret(),"caret survives visual token compaction");
        yes(NaturalMathLayout.layoutResult("10nPr4",24f).stops.stream().anyMatch(s->s.sourceOffset==4),"operator source offsets available for touch selection");
        // Key-artwork drawing must use deterministic geometric pictograms,
        // not unsupported font/emoji glyphs on older Android phones.
        D artEs=new D(false);
        D artCw=new D(true);
        for(Object[] pair:new Object[][]{{artEs.lcd,"×10ˣ"},{artEs.lcd,"S⇔D"},
                                         {artCw.lcd,"×10ˣ"},{artCw.lcd,"FORMAT"},
                                         {artCw.lcd,"BACK"}}){
            CalculatorSkin face=(CalculatorSkin)pair[0];String action=(String)pair[1];
            Object found=null;
            for(Object key:(java.util.List<?>)get(face,"keys"))if(action.equals(get(key,"action"))){found=key;break;}
            yes(found!=null,"physical key exists: "+action);
            Method draw=CalculatorSkin.class.getDeclaredMethod("drawKeyPictogram",
                    android.graphics.Canvas.class,found.getClass(),float.class,int.class,float.class);
            draw.setAccessible(true);
            boolean vector=Boolean.TRUE.equals(draw.invoke(face,new android.graphics.Canvas(),found,25f,0xff000000,15f));
            // The real fx-991CW FORMAT cap prints the word, rather than the
            // generic F/menu pictogram used in the older NovaCalc artwork.
            yes(action.equals("FORMAT")?!vector:vector,
                    action.equals("FORMAT")?"physical FORMAT text preserved":"vector key artwork is drawn for "+action);
        }
        eq(PhysicalKeyMap.shiftLegend(false,"×"),"nPr","ES full printed permutation legend retained");
        eq(PhysicalKeyMap.shiftLegend(false,"÷"),"nCr","ES full printed combination legend retained");
        D es=new D(false);
        es.key("1","0","SHIFT","×");
        eq(es.expr(),"10nPr","SHIFT+multiply inserts infix operator, no pre-filled operands");
        yes(get(es.app,"activeForm")==null,"permutation does not create n/r form");
        es.key("4","=");
        eq(es.expr(),"10nPr4","r typed only once after operation");
        yes(Math.abs(es.ans()-5040)<.001,"ES 10P4 = 5040");
        D ec=new D(false);
        ec.key("1","0","SHIFT","÷","4","=");
        eq(ec.expr(),"10nCr4","SHIFT+divide inserts infix combination");
        yes(Math.abs(ec.ans()-210)<.001,"ES 10C4 = 210");
        D accessible=new D(false);
        accessible.key("5","nPr","2","=");
        yes(get(accessible.app,"activeForm")==null,"accessible nPr uses identical operator path");
        yes(Math.abs(accessible.ans()-20)<.001,"accessible 5P2 = 20");
        D accessibleC=new D(true);
        accessibleC.key("7","nCr","3","EXE");
        yes(Math.abs(accessibleC.ans()-35)<.001,"CW accessible combinatorics calculation");
        D line=new D(false);
        set(line.app,"naturalDisplay",false);
        line.lcd.setNaturalDisplay(false);
        line.key("1","0","SHIFT","×","2","=");
        yes(Math.abs(line.ans()-90)<.001,"LineI permutation retains AST evaluation");
        eq(CombinatoricsNotation.display(line.expr()),"10P2","LineI editor gets same operator glyph");
        D power=new D(false);
        power.key("SHIFT","AC");
        yes(!(Boolean)get(power.app,"powered"),"ES powers off");
        power.key("7");yes(!(Boolean)get(power.app,"powered"),"off state blocks digit");
        // Down inside the small ON cap, up just outside: real-world finger drift.
        power.screenTouch(MotionEvent.ACTION_DOWN,394,300);
        power.screenTouch(MotionEvent.ACTION_UP,406,308);
        yes((Boolean)get(power.app,"powered"),"ON wakes despite harmless finger drift");
        D chooser=new D(true);
        chooser.lcd.showProfileChooser();
        call(chooser.app,"powerOff",new Class[]{});
        yes(!(Boolean)get(chooser.app,"powered"),"can power off beneath chooser");
        chooser.key("PROFILE:ES");
        yes(!(Boolean)get(chooser.app,"powered"),"profile selection cannot change a powered-off calculator");
        chooser.screenTouch(MotionEvent.ACTION_DOWN,45,295);
        chooser.screenTouch(MotionEvent.ACTION_UP,46,295);
        yes((Boolean)get(chooser.app,"powered"),"ON wakes even if a chooser overlay was previously open");
        D cw=new D(true);
        cw.key("HOME","APP:7");
        eq(get(cw.app,"mode"),"COMPLEX","complex mode launched");
        cw.key("NOVACALC_SETTINGS","MENU_PICK:13","MENU_PICK:1");
        yes((Boolean)get(cw.app,"complexPolar"),"Complex extras enables polar output without altering physical TOOLS");
        cw.key("3","+","4","SHIFT","9","EXE");
        yes(cw.output().contains("∠"),"polar complex result contains angle separator");
        yes(cw.output().startsWith("5")||cw.output().startsWith("4.999"),"3+4i polar magnitude 5");
        cw.key("NOVACALC_SETTINGS","MENU_PICK:13","MENU_PICK:0");
        yes(!(Boolean)get(cw.app,"complexPolar"),"Complex extras switches back to rectangular output");
        cw.key("AC","3","+","4","SHIFT","9","EXE");
        yes(cw.output().contains("i"),"complex rectangular result displays i");
        // Cross-mode regressions: navigation, calculation and data preservation.
        D sheet=new D(true);
        sheet.key("HOME","APP:3","1","2","EXE");
        eq(((SheetMath)get(sheet.app,"sheet")).get("A1"),"12.0","Spreadsheet saves a multi-digit constant");
        sheet.key("HOME","APP:4");
        yes(sheet.lcd.isNumberTableOpen(),"CW Table opens from HOME");
        eq(((NumberTable)get(sheet.app,"activeNumberTable")).rows(),4,"Table starts with four rows");
        D eqn=new D(true);
        eqn.key("HOME","APP:5","MENU_PICK:2");
        yes(get(eqn.app,"activeForm")!=null,"Equation numerical solver form opens");
        eqn.key("x","SHIFT","(","2");
        Object f=get(eqn.app,"activeForm");
        yes(((String[])get(f,"values"))[0].contains("="),"Equation solver equals sign works in form");
        D calculation=new D(true);
        calculation.key("1","×10ˣ","3","EXE");
        yes(Math.abs(calculation.ans()-1000)<.01,"Calculate scientific notation still works");
        System.out.println("PASS: "+n+" v4.17 power, combinatorics, Complex/Table/Spreadsheet/Equation/Calculate assertions");
    }
}
