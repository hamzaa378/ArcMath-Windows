import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorProfile;
import java.lang.reflect.*;
import java.util.*;

public final class V42127OriginalModelSetupUiTest {
  static int checks;
  static void ok(boolean value,String message){checks++; if(!value)throw new AssertionError(message);}
  static Object field(Object target,String name)throws Exception {
    Field f=target.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(target);
  }
  static Object call(Object target,String method,Class<?>[] types,Object... args)throws Exception {
    Method m=target.getClass().getDeclaredMethod(method,types);m.setAccessible(true);return m.invoke(target,args);
  }
  static final class UI{
    final MainActivity activity=new MainActivity();final CalculatorSkin skin;
    UI(String model)throws Exception{
      call(activity,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
      skin=(CalculatorSkin)field(activity,"skin");
      key("PROFILE:"+model);
    }
    void key(String... keys)throws Exception{for(String k:keys)call(activity,"onKey",new Class<?>[]{String.class},k);}
    String title()throws Exception{return (String)field(skin,"menuTitle");}
    String[] items()throws Exception{return (String[])field(skin,"menuItems");}
  }
  static void esSecondPage()throws Exception{
    UI es=new UI("ES");es.key("SHIFT","MODE");
    ok(es.skin.isMenuOpen(),"Original ES setup opens");
    ok(es.title().equals("ES • SHIFT MODE SETUP"),"ES first setup page stable");
    ok(es.items().length==8,"ES first page is eight original choices");
    for(int i=0;i<8;i++)es.key("DOWN");
    ok(es.title().equals("ES • SETUP PAGE 2"),"DOWN from eighth setting opens physical page 2");
    String[] second=es.items();
    ok(second.length==6,"Second ES page has six original controls");
    ok(second[0].startsWith("ab/c")&&second[1].startsWith("d/c"),"Fraction menu uses original order");
    ok(second[2].startsWith("CMPLX")&&second[3].startsWith("STAT"),"CMPLX and STAT preserved");
    ok(second[4].startsWith("Disp")&&second[5].startsWith("CONT"),"Display and contrast choices present");
    for(String s:second)ok(!s.contains("Extended")&&!s.contains("Advanced")&&!s.contains("Sound"),
      "Hardware setup contains no nonoriginal calculations or app-only features");
    es.key("MENU_PICK:0");
    ok((boolean)field(es.activity,"fractionMixedPref"),"Mixed fraction setting updates");
    es.key("SHIFT","MODE");for(int i=0;i<8;i++)es.key("DOWN");
    es.key("MENU_PICK:1");
    ok(!(boolean)field(es.activity,"fractionMixedPref"),"Improper fraction setting updates");
    es.key("SHIFT","MODE");for(int i=0;i<8;i++)es.key("DOWN");
    es.key("MENU_PICK:2");
    ok(es.title().equals("ES • CMPLX FORMAT"),"Complex result submenu opens");
    es.key("MENU_PICK:1");
    ok((boolean)field(es.activity,"complexPolar"),"Complex polar setting applied");
    es.key("SHIFT","MODE");for(int i=0;i<8;i++)es.key("DOWN");
    es.key("MENU_PICK:3");
    ok(es.title().equals("ES • STAT FORMAT"),"Statistic frequency submenu opens");
    es.key("MENU_PICK:0");
    ok((boolean)field(es.activity,"statFrequencyDefault"),"STAT Freq On applied");
    es.key("SHIFT","MODE");for(int i=0;i<8;i++)es.key("DOWN");
    es.key("MENU_PICK:4");
    ok(es.title().equals("ES • DISP"),"Decimal mark submenu opens");
    es.key("MENU_PICK:1");
    ok((boolean)es.activity.getPreferences(0).getBoolean("decimalComma",false),"Comma persists");
    es.key("SHIFT","MODE");for(int i=0;i<8;i++)es.key("DOWN");
    es.key("MENU_PICK:5");
    ok((boolean)field(es.activity,"contrastEditing"),"Original contrast editor starts");
    es.key("EXE");
    ok(!(boolean)field(es.activity,"contrastEditing"),"Contrast saves");
    ok(es.title().equals("ES • SETUP PAGE 2"),"Contrast returns to ES page, never CW settings");
    // The old implementation only honored complex polar format for CW.
    Field mode=es.activity.getClass().getDeclaredField("mode");mode.setAccessible(true);
    mode.set(es.activity,"CMPLX");
    com.novacalc.app.math.Complex z=new com.novacalc.app.math.Complex(3,4);
    String polar=(String)call(es.activity,"complexResultText",
                  new Class<?>[]{com.novacalc.app.math.Complex.class},z);
    ok(polar.contains("∠")&&polar.startsWith("5"),"ES CMPLX uses polar result preference");
    es.key("SHIFT","MODE");for(int i=0;i<8;i++)es.key("DOWN");
    es.key("MENU_PICK:2","MENU_PICK:0");
    String rectangular=(String)call(es.activity,"complexResultText",
                  new Class<?>[]{com.novacalc.app.math.Complex.class},z);
    ok(!rectangular.contains("∠"),"ES CMPLX rectangular output restored");
  }
  static void identities()throws Exception{
    ok(CalculatorProfile.fromId("ES")==CalculatorProfile.ES,"Historic ES profile ID load");
    ok(CalculatorProfile.fromId("CW")==CalculatorProfile.CW,"Historic CW profile ID load");
    ok(CalculatorProfile.fromId("DJ-120D")==CalculatorProfile.DJ_120D,"Commercial DJ profile ID load");
    ok(CalculatorProfile.fromId("MJ-12D")==CalculatorProfile.MJ_12D,"Commercial MJ profile ID load");
    ok(CalculatorProfile.fromId("ENHANCED")==CalculatorProfile.ENHANCED,"Advanced profile ID load");
    ok(com.novacalc.app.math.OriginalModelIdentity.APP_NAME.equals("ArcMath Studio"),"Canonical app name");
    ok(com.novacalc.app.math.OriginalModelIdentity.displayName(CalculatorProfile.ES).equals("fx-991ES"),"ES public label");
    ok(com.novacalc.app.math.OriginalModelIdentity.displayName(CalculatorProfile.CW).equals("fx-991CW"),"CW public label");
    ok(com.novacalc.app.math.OriginalModelIdentity.displayName(CalculatorProfile.DJ_120D).equals("DJ-120D"),"DJ public label");
    ok(com.novacalc.app.math.OriginalModelIdentity.displayName(CalculatorProfile.MJ_12D).equals("MJ-12D"),"MJ public label");
    ok(com.novacalc.app.math.OriginalModelIdentity.disclaimer().contains("not affiliated"),"No official endorsement claimed");
    Field titles=CalculatorSkin.class.getDeclaredField("PROFILE_TITLES");titles.setAccessible(true);
    String[] values=(String[])titles.get(null);
    ok(values[0].contains("fx-991ES"),"Original ES appears in chooser");
    ok(values[1].contains("fx-991CW"),"Original CW appears in chooser");
    ok(values[2].contains("ARCMATH"),"Advanced has independent product identity");
    ok(values[3].contains("DJ-120D")&&values[4].contains("MJ-12D"),"Both commercial model names restored");
    Field subtitles=CalculatorSkin.class.getDeclaredField("PROFILE_SUBTITLES");subtitles.setAccessible(true);
    String[] labels=(String[])subtitles.get(null);
    ok(labels[0].contains("unofficial")&&labels[1].contains("unofficial"),"Model naming does not imply endorsement");
    UI cw=new UI("CW");cw.key("APP:0","SETTINGS");
    ok(cw.skin.isMenuOpen(),"Original CW SETTINGS opens a menu");
  }
  public static void main(String[] args)throws Exception{
    identities();esSecondPage();
    System.out.println("PASS: "+checks+" v4.21.27 original-model identity, ES SETUP 2, state and menu tests");
  }
}
