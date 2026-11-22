import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.lang.reflect.*;
import java.util.*;

/** Four-radix conversion, addition and production UI/render sequences.
 * Android stubs validate Java control flow, NOT an installed APK or phone.
 */
public final class V4191BaseNConversionAdditionUiTest {
    private static int checks;
    private static void ok(boolean condition,String name){checks++;if(!condition)throw new AssertionError(name);}
    private static void throwsError(Runnable work,String name){
        boolean threw=false;
        try{work.run();}catch(ArithmeticException|IllegalArgumentException expected){threw=true;}
        ok(threw,name);
    }
    private static String literal(int value,BaseNMath.Base b,boolean cw){
        if(b==BaseNMath.Base.DEC)return Integer.toString(value);
        if(b==BaseNMath.Base.BIN&&!cw)return Integer.toBinaryString(value&0xffff);
        switch(b){
            case BIN:return Integer.toBinaryString(value);
            case OCT:return Integer.toOctalString(value);
            case HEX:return Integer.toHexString(value).toUpperCase(Locale.ROOT);
            default:throw new AssertionError();
        }
    }
    private static String expected(int value,BaseNMath.Base b,boolean cw){
        String s=literal(value,b,cw);
        int width=b==BaseNMath.Base.BIN?(cw?32:16):b==BaseNMath.Base.HEX?8:b==BaseNMath.Base.OCT?11:0;
        if(width==0)return s;
        return "0".repeat(Math.max(0,width-s.length()))+s;
    }
    private static void mathChecks(){
        BaseNMath.Base[] bases=BaseNMath.Base.values();
        for(boolean cw:new boolean[]{false,true}){
            for(int signed:new int[]{0,1,15,255,555,32767,-1,-32768,2147483647,Integer.MIN_VALUE}){
                for(BaseNMath.Base initial:bases){
                    if(!cw&&initial==BaseNMath.Base.BIN&&(signed<-32768||signed>32767))continue;
                    BaseNCalculator calc=new BaseNCalculator(cw);
                    calc.choose(initial);
                    calc.insert(literal(signed,initial,cw));
                    ok(calc.execute()==signed,"decode "+cw+"/"+initial+"/"+signed);
                    ok(calc.answer().equals(expected(signed,initial,cw)),"display "+cw+"/"+initial+"/"+signed);
                    for(BaseNMath.Base destination:bases){
                        if(!cw&&destination==BaseNMath.Base.BIN&&(signed<-32768||signed>32767)){
                            final BaseNMath.Base dest=destination;
                            BaseNMath.Base former=calc.base();
                            throwsError(()->calc.choose(dest),"ES binary range "+signed);
                            ok(calc.base()==former,"failed conversion is atomic");
                            continue;
                        }
                        calc.choose(destination);
                        ok(calc.base()==destination,"switch to "+destination);
                        ok(calc.value()==signed,"signed value unchanged by conversion");
                        ok(calc.answer().equals(expected(signed,destination,cw)),
                                "converted result "+cw+" "+signed+" -> "+destination);
                    }
                }
            }
            // Independent arithmetic fixtures across all four bases.
            for(BaseNMath.Base base:bases){
                int[][] sums={{0,0,0},{1,1,2},{15,1,16},{255,1,256},{100,455,555},
                        {-1,1,0},{-123,100,-23},{-32768,1,-32767},{32767,1,32768}};
                for(int[] v:sums){
                    if(!cw&&base==BaseNMath.Base.BIN&&
                            (v[0]<-32768||v[0]>32767||v[1]<-32768||v[1]>32767||v[2]<-32768||v[2]>32767))continue;
                    BaseNCalculator c=new BaseNCalculator(cw);c.choose(base);
                    c.insert(literal(v[0],base,cw));c.insert("+");c.insert(literal(v[1],base,cw));
                    ok(c.execute()==v[2],"sum "+cw+"/"+base+":"+v[0]+"+"+v[1]);
                    ok(c.answer().equals(expected(v[2],base,cw)),"sum LCD "+cw+"/"+base);
                    c.insert("+");c.insert(literal(1,base,cw));
                    ok(c.execute()==v[2]+1,"Ans continuation "+base);
                }
                BaseNCalculator c=new BaseNCalculator(cw);c.choose(base);
                c.insert(literal(!cw&&base==BaseNMath.Base.BIN?32767:Integer.MAX_VALUE,base,cw));c.insert("+");c.insert("1");
                throwsError(c::execute,"positive overflow "+base);
                ok(!c.showingResult(),"overflow preserves entered expression");
                c.clear();c.insert("1");c.insert("/");c.insert("0");
                throwsError(c::execute,"divide by zero "+base);
                c.clear();c.insert("1");c.insert("+");c.insert("1");
                ok(c.execute()==2,"post-error recovery "+base);
            }
        }
        ok(BaseNPhysical.evaluate("d(10)+h(10)+b(10)+o(10)",BaseNMath.Base.DEC,true)==36,
                "four-radix mixed-prefix addition");
        BaseNCalculator mixing=new BaseNCalculator(true);
        for(String key:new String[]{"d(","1","0",")","+","h(","1","0",")","+","b(","1","0",")","+","o(","1","0",")"})mixing.insert(key);
        ok(mixing.execute()==36,"typed four-radix prefixes");
        BaseNCalculator hex=new BaseNCalculator(true);hex.choose(BaseNMath.Base.HEX);
        for(String key:new String[]{"1","F","+","1"})hex.insert(key);
        ok(hex.execute()==32&&hex.answer().equals("00000020"),"Casio reference 1F16+116 = 2016");
        BaseNCalculator dec=new BaseNCalculator(true);
        for(String key:new String[]{"1","5","*","3","7"})dec.insert(key);
        ok(dec.execute()==555,"Casio reference 15*37");
        dec.choose(BaseNMath.Base.HEX);
        ok(dec.answer().equals("0000022B"),"Casio reference 555 hexadecimal");
    }
    private static Object get(Object target,String field)throws Exception{
        Field f=target.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(target);
    }
    private static void invoke(Object target,String name,String key)throws Exception{
        Method m=target.getClass().getDeclaredMethod(name,String.class);m.setAccessible(true);
        try{m.invoke(target,key);}catch(InvocationTargetException ex){throw new AssertionError(name+" "+key,ex.getCause());}
    }
    private static class InkCanvas extends Canvas{
        final ArrayList<String> labels=new ArrayList<>();
        @Override public void drawText(String text,float x,float y,Paint paint){labels.add(text);}
        boolean shows(String fragment){for(String s:labels)if(s.contains(fragment))return true;return false;}
    }
    private static class Device{
        final MainActivity activity=new MainActivity();final CalculatorSkin skin;
        Device(String profile)throws Exception{
            Method boot=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
            boot.setAccessible(true);boot.invoke(activity,(Object)null);
            skin=(CalculatorSkin)get(activity,"skin");key("PROFILE:"+profile);
            if(!profile.equals("ES"))key("APP:8");
            else {key("MODE");key("4");}
            ok("BASE-N".equals(get(activity,"mode")),"mode enter "+profile);
        }
        void key(String name)throws Exception{invoke(activity,"onKey",name);}
        BaseNCalculator model()throws Exception{return (BaseNCalculator)get(activity,"physicalBase");}
        void render()throws Exception{
            Method draw=CalculatorSkin.class.getDeclaredMethod("onDraw",Canvas.class);draw.setAccessible(true);
            for(int[] size:new int[][]{{360,800},{1080,2400},{2400,1080}}){
                skin.setSizeForTest(size[0],size[1]);InkCanvas trace=new InkCanvas();
                try{draw.invoke(skin,trace);}catch(InvocationTargetException ex){throw new AssertionError("Canvas Base-N",ex.getCause());}
                ok(!trace.shows("Display error"),"Canvas no fallback at "+size[0]+"x"+size[1]);
            }
        }
    }
    private static void deviceChecks()throws Exception{
        // Only real physical profiles expose the Base-N hardware app.
        for(String profile:new String[]{"CW","ES"}){
            Device d=new Device(profile);
            d.render();
            // Basic decimal arithmetic followed by 3-step CW conversion.
            for(char key:"15".toCharArray())d.key(Character.toString(key));
            d.key("×");for(char key:"37".toCharArray())d.key(Character.toString(key));d.key("EXE");
            ok(d.model().value()==555,profile+" 15*37 output");
            if(profile.equals("ES"))d.key("xʸ");else d.key("FORMAT");
            ok(d.model().base()==BaseNMath.Base.HEX,profile+" decimal-to-hex key");
            ok(d.model().answer().equals("0000022B"),profile+" decimal-to-hex digits");d.render();
            if(profile.equals("ES")){d.key("log");}else d.key("FORMAT");
            ok(d.model().base()==BaseNMath.Base.BIN,profile+" hexadecimal-to-binary");d.render();
            if(profile.equals("ES")){d.key("ln");}else d.key("FORMAT");
            ok(d.model().base()==BaseNMath.Base.OCT,profile+" binary-to-octal");d.render();
            if(profile.equals("ES")){d.key("x²");}else d.key("FORMAT");
            ok(d.model().base()==BaseNMath.Base.DEC,profile+" octal-to-decimal");
            ok(d.model().value()==555,profile+" roundtrip numerical identity");d.render();
            d.key("AC");
            if(profile.equals("ES"))d.key("log");else {d.key("FORMAT");d.key("FORMAT");}
            for(String key:new String[]{"1","1","+","1","EXE"})d.key(key);
            ok(d.model().value()==4,profile+" binary 11+1=100");d.render();
            if(profile.equals("ES"))d.key("xʸ");else d.key("FORMAT");
            ok(d.model().base()==(profile.equals("ES")?BaseNMath.Base.HEX:BaseNMath.Base.OCT),
                    profile+" conversion after addition");
            if(!profile.equals("ES")){
                d.key("FORMAT");d.key("FORMAT");d.key("AC");
                for(String key:new String[]{"1","SHIFT","3","+","1","EXE"})d.key(key);
                ok(d.model().value()==32,profile+" physical hex SHIFT+3 -> F then addition: base="+d.model().base()+" expr="+d.model().expression()+" val="+d.model().value()+" error="+get(d.activity,"error"));d.render();
            }
            d.key("AC");
            for(String key:new String[]{"1","÷","0","EXE"})d.key(key);
            ok(Boolean.TRUE.equals(get(d.activity,"error")),profile+" zero divisor displayed not crashed");d.render();
            d.key("AC");d.key("1");d.key("+");d.key("1");d.key("EXE");
            ok(d.model().value()==2,profile+" can add after error");d.render();
        }
    }
    public static void main(String[] ignored)throws Exception{
        mathChecks();deviceChecks();
        System.out.println("PASS: "+checks+" Base-N four-base conversion/addition, UI key, rendering and error recovery assertions");
    }
}
