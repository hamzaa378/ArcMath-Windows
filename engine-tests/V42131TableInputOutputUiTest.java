import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.*;
import java.lang.reflect.*;
import java.util.*;

/** Actual production key dispatch replay against Android signature stubs.
 * No original device or screen rendering is claimed by this test. */
public final class V42131TableInputOutputUiTest {
    private static int checks;
    private static void yes(boolean condition,String explanation){
        checks++;if(!condition)throw new AssertionError(explanation);
    }
    private static Object field(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    private static void invoke(Object object,String method,Class<?>[] types,Object... args)throws Exception{
        Method f=object.getClass().getDeclaredMethod(method,types);f.setAccessible(true);
        try{f.invoke(object,args);}catch(InvocationTargetException ex){throw new AssertionError(method+": "+ex.getCause(),ex.getCause());}
    }
    private static final class UI{
        final MainActivity app=new MainActivity();
        final CalculatorSkin skin;
        UI(String profile)throws Exception{
            invoke(app,"onCreate",new Class<?>[]{android.os.Bundle.class},new Object[]{null});
            skin=(CalculatorSkin)field(app,"skin");
            key("PROFILE:"+profile);
            if(profile.equals("CW"))key("APP:0");
        }
        void key(String... keys)throws Exception{for(String key:keys)invoke(app,"onKey",new Class<?>[]{String.class},key);}
        void menu(String label)throws Exception{
            yes(skin.isMenuOpen(),"expected menu "+label);
            yes(label.equals(field(skin,"menuTitle")),"actual menu title for "+label+": "+field(skin,"menuTitle"));
        }
        String output()throws Exception{return (String)field(app,"output");}
        void cwChoice(int option)throws Exception{
            key("SETTINGS","MENU_PICK:0","MENU_PICK:0");
            menu("Input/Output");
            key("MENU_PICK:"+option);
            menu("Calc Settings");
            key("BACK");menu("SETTINGS");key("BACK");
        }
    }
    private static void modelSemantics(){
        yes(PhysicalInputOutput.cw(0).stackedMathOutput(),"CW MathO stacked");
        yes(PhysicalInputOutput.cw(0).exactOutput,"MathO exact");
        yes(PhysicalInputOutput.cw(1).decimalOnlyOutput(),"MathI DecimalO decimal");
        yes(!PhysicalInputOutput.cw(2).naturalInput,"LineI linear input");
        yes(PhysicalInputOutput.cw(2).exactOutput,"LineO fraction-or-decimal result");
        yes(PhysicalInputOutput.cw(2).linearOutput,"LineO visually linear");
        yes(!PhysicalInputOutput.cw(2).stackedMathOutput(),"LineO never stacked MathO");
        yes(PhysicalInputOutput.cw(3).decimalOnlyOutput(),"LineI DecimalO forces decimal");
        yes(PhysicalInputOutput.es(1).exactOutput && PhysicalInputOutput.es(1).linearOutput,
            "ES MthIO/LineO retains exact result");
        yes(PhysicalInputOutput.es(2).linearOutput&&!PhysicalInputOutput.es(2).naturalInput,
            "ES LineIO remains fully linear");
        yes(PhysicalInputOutput.checkedCwChoice(-10)==0 && PhysicalInputOutput.checkedEsChoice(17)==0,
            "invalid persisted choices sanitized");
        try{PhysicalInputOutput.cw(4);throw new AssertionError("Invalid CW choice accepted");}
        catch(IllegalArgumentException expected){checks++;}
    }
    private static void cwFourFormats()throws Exception{
        for(int option=0;option<4;option++){
            UI s=new UI("CW");
            s.cwChoice(option);
            PhysicalInputOutput.Choice expected=PhysicalInputOutput.cw(option);
            yes((boolean)field(s.app,"naturalDisplay")==expected.naturalInput,"CW input flag "+option);
            yes((boolean)field(s.app,"naturalOutput")==expected.exactOutput,"CW exact flag "+option);
            yes((boolean)field(s.app,"linearOutput")==expected.linearOutput,"CW line flag "+option);
            yes((boolean)field(s.skin,"naturalOutput")==expected.stackedMathOutput(),"CW LCD renderer "+option);
            yes(s.app.getPreferences(0).getInt("cwInputOutputChoice",-1)==option,"CW persisted choice "+option);
            s.key("1","÷","2","EXE");
            String result=s.output();
            if(expected.exactOutput){
                yes("1/2".equals(result),"exact output stays fraction in CW mode "+option+": "+result);
            }else yes("0.5".equals(result),"decimal mode converts 1/2 to 0.5 in CW mode "+option+": "+result);
            s.key("HOME","APP:7");
            yes((boolean)field(s.app,"naturalDisplay")==expected.naturalInput,"CW IO persists when changing app");
            yes((boolean)field(s.app,"linearOutput")==expected.linearOutput,"CW output style persists when changing app");
        }
    }
    private static void esThreeFormats()throws Exception{
        for(int choice=0;choice<3;choice++){
            UI s=new UI("ES");
            s.key("SHIFT","MODE");s.menu("ES • SHIFT MODE SETUP");
            if(choice<2){s.key("MENU_PICK:0");s.menu("ES • MthIO");s.key("MENU_PICK:"+choice);}
            else s.key("MENU_PICK:1");
            PhysicalInputOutput.Choice e=PhysicalInputOutput.es(choice);
            yes((boolean)field(s.app,"naturalDisplay")==e.naturalInput,"ES natural input "+choice);
            yes((boolean)field(s.app,"naturalOutput")==e.exactOutput,"ES exact output "+choice);
            yes((boolean)field(s.app,"linearOutput")==e.linearOutput,"ES linear output "+choice);
            yes((boolean)field(s.skin,"naturalOutput")==e.stackedMathOutput(),"ES renderer "+choice);
            yes(s.app.getPreferences(0).getInt("esInputOutputChoice",-1)==choice,"ES persisted choice "+choice);
        }
    }
    private static void tableEditPaths()throws Exception{
        UI s=new UI("CW");s.key("HOME","APP:4");
        yes(s.skin.isNumberTableOpen(),"Table starts at editable number-table screen");
        s.key("TABLE_DEFINE:f");
        yes(s.skin.isEntryOpen()&&!s.skin.isMenuOpen(),"f heading opens editor immediately");
        yes("Define f(x)".equals(field(field(s.app,"activeForm"),"title")),"direct f editor title");
        s.key("BACK");
        s.key("TOOLS");s.menu("TABLE • TOOLS");
        s.key("MENU_PICK:1");s.menu("Define f(x)/g(x)");
        s.key("MENU_PICK:0");
        yes(s.skin.isEntryOpen()&&!s.skin.isMenuOpen(),"TOOLS > f menu choice enters expression field, not recursive menu");
        yes("Define f(x)".equals(field(field(s.app,"activeForm"),"title")),"TOOLS leads to f expression editor");
        s.key("BACK");
        s.key("TABLE_DEFINE:g");
        yes(s.skin.isEntryOpen()&&!s.skin.isMenuOpen(),"g heading immediately enters g editor");
        yes("Define g(x)".equals(field(field(s.app,"activeForm"),"title")),"direct g editor title");
        s.key("BACK");
        s.key("TOOLS","MENU_PICK:2","MENU_PICK:1");
        yes(((NumberTable)field(s.app,"activeNumberTable")).type()==NumberTable.F_ONLY,"f-only type selected");
        s.key("TABLE_DEFINE:g");
        yes(!s.skin.isEntryOpen(),"Hidden g header cannot open g editor in f-only table");
        s.key("TABLE_DEFINE:f");
        yes(s.skin.isEntryOpen(),"f-only retains direct f editor");
        s.key("BACK");
    }
    private static void actualTouchHeading()throws Exception{
        UI s=new UI("CW");s.key("HOME","APP:4");
        android.graphics.RectF lcd=(android.graphics.RectF)field(s.skin,"lcd");
        NumberTable t=(NumberTable)field(s.app,"activeNumberTable");
        yes(t.columns()==3,"CW Table displays f and g columns");
        float cellW=(lcd.width()-32f)/(t.columns()+.30f);
        float headingY=lcd.top+35f;
        float fX=lcd.left+16f+.30f*cellW+1.5f*cellW;
        s.skin.dispatchTouchEvent(android.view.MotionEvent.obtain(0,100,
            android.view.MotionEvent.ACTION_DOWN,fX,headingY,0));
        s.skin.dispatchTouchEvent(android.view.MotionEvent.obtain(0,160,
            android.view.MotionEvent.ACTION_UP,fX,headingY,0));
        yes(s.skin.isEntryOpen()&&!s.skin.isMenuOpen(),"LCD f(x) header touch opens editor, not submenu");
        yes("Define f(x)".equals(field(field(s.app,"activeForm"),"title")),"Actual touch targets f(x)");
        s.key("BACK");
        float gX=lcd.left+16f+.30f*cellW+2.5f*cellW;
        s.skin.dispatchTouchEvent(android.view.MotionEvent.obtain(200,300,
            android.view.MotionEvent.ACTION_DOWN,gX,headingY,0));
        s.skin.dispatchTouchEvent(android.view.MotionEvent.obtain(200,370,
            android.view.MotionEvent.ACTION_UP,gX,headingY,0));
        yes(s.skin.isEntryOpen()&&!s.skin.isMenuOpen(),"LCD g(x) header touch opens editor, not submenu");
        yes("Define g(x)".equals(field(field(s.app,"activeForm"),"title")),"Actual touch targets g(x)");
        s.key("BACK");
    }
    private static void tableInvalidationAndProfiles()throws Exception{
        UI s=new UI("CW");s.key("HOME","APP:4");
        s.key("TABLE_DEFINE:f","x","EXE");
        yes("x".equals(field(s.app,"fFunction")),"Typing in a prefilled Table editor replaces, not appends, the old formula");
        yes(!s.skin.isEntryOpen(),"Valid function entry closes the input editor");
        s.key("TABLE_PICK:0:0","2","EXE");
        NumberTable t=(NumberTable)field(s.app,"activeNumberTable");
        yes(!t.value(0,0).isEmpty(),"Table x value committed before I/O switch");
        s.cwChoice(0);
        t=(NumberTable)field(s.app,"activeNumberTable");
        yes(!t.value(0,0).isEmpty(),"Selecting the current I/O setting retains table rows");
        s.cwChoice(1);
        t=(NumberTable)field(s.app,"activeNumberTable");
        yes(t.value(0,0).isEmpty(),"Changing to DecimalO clears table rows");
        yes(((String)field(s.app,"fFunction")).isEmpty(),"Changing IO clears f definition even if input family unchanged");
        s.key("HOME","APP:0");s.cwChoice(2);
        s.key("HOME","PROFILE:ES");
        yes((boolean)field(s.app,"naturalDisplay"),"ES restores independent natural entry");
        yes(!(boolean)field(s.app,"linearOutput"),"ES restores independent MathO default");
        s.key("SHIFT","MODE","MENU_PICK:0","MENU_PICK:1");
        yes((boolean)field(s.app,"linearOutput"),"ES chooses MathI/LineO");
        s.key("PROFILE:CW");
        yes(!(boolean)field(s.app,"naturalDisplay"),"CW restores saved LineI input");
        yes((boolean)field(s.app,"linearOutput"),"CW restores saved LineO output");
        yes(s.app.getPreferences(0).getInt("cwInputOutputChoice",-1)==2,"CW per-profile preference intact");
        s.key("PROFILE:ENHANCED");
        yes((boolean)field(s.app,"naturalDisplay"),"Advanced restores independent natural input");
        yes(!(boolean)field(s.app,"linearOutput"),"Advanced restores independent MathO default");
        // An Advanced-side choice must not replace the protected CW profile choice.
        s.key("ADVANCED_STUDIO");
        invoke(s.app,"selectCwInputOutput",new Class<?>[]{int.class},3);
        yes(s.app.getPreferences(0).getInt("advancedInputOutputChoice",-1)==3,
            "Advanced keeps its own format preference");
        yes(s.app.getPreferences(0).getInt("cwInputOutputChoice",-1)==2,
            "Advanced format changes do not overwrite the CW setting");
        s.key("PROFILE:CW");
        yes((boolean)field(s.app,"naturalOutput"),"CW exact LineO restored after Advanced format change");
        yes((boolean)field(s.app,"linearOutput"),"CW linear output restored after Advanced format change");
        s.key("PROFILE:DJ-120D");
        yes(field(s.app,"commercialScreen")!=null,"DJ commercial engine still reachable");
        s.key("PROFILE:MJ-12D");
        yes(field(s.app,"commercialScreen")!=null,"MJ commercial engine still reachable");
    }
    public static void main(String[] args)throws Exception{
        modelSemantics();cwFourFormats();esThreeFormats();tableEditPaths();actualTouchHeading();tableInvalidationAndProfiles();
        System.out.println("PASS: "+checks+" v4.21.31 CW/ES input-output, direct Table editor, retention and commercial isolation assertions");
    }
}
