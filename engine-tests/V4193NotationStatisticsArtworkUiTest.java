import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.lang.reflect.*;
import java.util.*;

/** Source/Android-stub drawing-path tests; does not claim pixel-perfect phone output. */
public final class V4193NotationStatisticsArtworkUiTest {
    static int count=0;
    static void ok(boolean v,String why){count++;if(!v)throw new AssertionError(why);}
    static Object get(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    static Object call(Object object,String method,Class<?>[] types,Object...values)throws Exception{
        Method m=object.getClass().getDeclaredMethod(method,types);m.setAccessible(true);
        try{return m.invoke(object,values);}catch(InvocationTargetException ex){throw new AssertionError(method,ex.getCause());}
    }
    static final class Printed {
        final String text;final float x,y,size;
        Printed(String text,float x,float y,Paint p){this.text=text;this.x=x;this.y=y;this.size=p.getTextSize();}
    }
    static final class Trace extends Canvas {
        final List<Printed> printed=new ArrayList<>();
        int lines;
        @Override public void drawText(String text,float x,float y,Paint p){printed.add(new Printed(text,x,y,p));}
        @Override public void drawLine(float x,float y,float x2,float y2,Paint p){lines++;}
        boolean has(String text){return printed.stream().anyMatch(p->p.text.contains(text));}
        int count(String text){return (int)printed.stream().filter(p->p.text.equals(text)).count();}
        Printed first(String text){return printed.stream().filter(p->p.text.equals(text)).findFirst().orElse(null);}
    }
    static final class Device {
        final MainActivity app=new MainActivity();final CalculatorSkin skin;
        Device(String profile)throws Exception{
            call(app,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
            skin=(CalculatorSkin)get(app,"skin");
            key("PROFILE:"+profile);
            if(!profile.equals("ES"))key("APP:0");
        }
        void key(String key)throws Exception{call(app,"onKey",new Class<?>[]{String.class},key);}
        Trace draw()throws Exception{
            Trace c=new Trace();call(skin,"display",new Class<?>[]{Canvas.class},c);return c;
        }
    }
    static void testNotation(){
        String[][] fixtures={
            {"1E-16","1×10^-16"},{"5E-3","5×10^-3"},
            {"1.234567890E+09","1.23456789×10^9"},
            {"-3.14159265359E-16","-3.141592654×10^-16"},
            {"9.99999999999E+99","1×10^100"},
            {"0.0000000000000001","1×10^-16"},
            {"1234567890123456","1.23456789×10^15"}
        };
        for(String[] pair:fixtures){
            CasioDisplayNotation.Scientific notation=CasioDisplayNotation.forDisplay(pair[0],true,10);
            ok(notation!=null,pair[0]+" returns scientific form");
            ok(notation.text().equals(pair[1]),pair[0]+" -> "+(notation==null?"null":notation.text()));
        }
        for(String value:new String[]{"x=1","P=0.5","Math ERROR","1+2","NaN","Infinity","1/4","(1,2)",""})
            ok(CasioDisplayNotation.forDisplay(value,true,10)==null,"non-number unchanged: "+value);
        ok(CasioDisplayNotation.forDisplay("0",true,10)==null,"zero stays zero");
        ok(CasioDisplayNotation.forDisplay("123.45",false,10)==null,"short ordinary decimal unchanged");
        ok(CasioDisplayNotation.forDisplay("1E-16",false,10)!=null,"E converted even when short");
    }
    static void setAnswer(CalculatorSkin skin,String result){
        skin.update("",result,skin.isCW()?"CALCULATE":"COMP","DEG",false,false,true,false,0,false,false);
    }
    static void testRenderer(String profile)throws Exception {
        Device d=new Device(profile);
        d.skin.setSizeForTest(420,875);
        setAnswer(d.skin,"1E-16");
        Trace x=d.draw();
        ok(x.has("1×10"),profile+" raised science shows ×10");
        Printed mantissa=x.first("1×10"),exponent=x.first("-16");
        ok(mantissa!=null&&exponent!=null,profile+" exponent text present");
        ok(exponent.y<mantissa.y,profile+" exponent raised above baseline");
        ok(exponent.size<mantissa.size,profile+" exponent smaller than mantissa");
        ok(!x.has("E-16"),profile+" no machine E notation on LCD");
        setAnswer(d.skin,"12345678901234567890");
        x=d.draw();
        ok(x.has("×10"),profile+" long decimal switches to scientific form");
        ok(!x.has("12345678901234567890"),profile+" long number not printed tiny");
        setAnswer(d.skin,"Math ERROR");
        x=d.draw();ok(x.has("Math ERROR"),profile+" error still renders");
    }
    static void testStatistics()throws Exception {
        Device cw=new Device("CW");
        cw.skin.setSizeForTest(420,875);
        String[] labels={"x̄","Σx","Σx²","σ²x","σx","s²x","sx","n","min(x)"};
        String[] vals={"3.5","14","70","1.25","1.12","1.66","1.29","4","1"};
        cw.skin.showStatisticsResults("",labels,vals);
        Trace initial=cw.draw();
        ok(initial.has("x̄ ="),"mean is a real list row");
        ok(initial.count("x̄ =")==1,"mean not duplicated into footer");
        ok(!initial.has("1-VAR RESULTS"),"statistics list has no artificial title");
        cw.skin.statisticsResultsMove(1);
        Trace next=cw.draw();
        ok(!next.has("x̄ ="),"mean scrolls away rather than remaining in last line");
        ok(next.has("Σx ="),"subsequent row becomes top after scrolling");
        cw.skin.showStatisticsResults("y=a·e^(bx)",new String[]{"a","b","r"},
                new String[]{"1E-16","-0.5","0.99"});
        Trace regression=cw.draw();
        ok(regression.has("y=a·e^(bx)"),"e exponential equation visible");
        ok(!regression.has("REG RESULTS"),"no artificial regression result heading");
        ok(regression.has("1×10"),"tiny regression coefficient uses raised exponent");
        ok(regression.has("-16"),"regression exponent visible");
        // The menu item remains legitimate on the physical CW, even though the
        // result page is headed by the equation rather than 'REG RESULTS'.
        cw.skin.showMenu("STATISTICS",new String[]{"2-Var Results","Reg Results","Statistics Calc"});
        ok(cw.draw().has("Reg Results"),"physical Reg Results menu item preserved");
    }
    static void testDistribution()throws Exception{
        Device cw=new Device("CW");
        DistributionList list=new DistributionList(DistributionList.Kind.BINOMIAL_PD);
        list.set(0,"15");list.calculateBinomial(20,.05,new DisplayFormat());
        cw.skin.showDistribution(list);list.selectColumn(1);
        Trace content=cw.draw();
        ok(content.has("P"),"physical probability column header retained");
        ok(!content.has("P="),"spurious probability footer label removed");
    }
    static void testArtwork()throws Exception{
        Device cw=new Device("CW");
        Object key=null;
        for(Object item:(List<?>)get(cw.skin,"keys"))if("CATALOG".equals(get(item,"action")))key=item;
        ok(key!=null,"catalog key present");
        Trace c=new Trace();
        boolean handled=(Boolean)call(cw.skin,"drawKeyPictogram",
            new Class<?>[]{Canvas.class,key.getClass(),float.class,int.class,float.class},
            c,key,500f,0xff112233,16f);
        ok(handled,"catalog icon is drawn as a vector");
        ok(c.lines>=9,"open-book has eight page edges and spine");
        ok(!c.has("CATALOG"),"key label printed separately, not in icon");
        for(Object item:(List<?>)get(cw.skin,"keys"))if("FUNCTION".equals(get(item,"action"))){
            Trace symbol=new Trace();
            boolean drawn=(Boolean)call(cw.skin,"drawKeyPictogram",
                new Class<?>[]{Canvas.class,item.getClass(),float.class,int.class,float.class},
                symbol,item,500f,0xff112233,16f);
            ok(drawn&&symbol.has("f(x)"),"FUNCTION key has mathematical f(x) artwork");
            ok(symbol.first("f(x)").size>=19f,"FUNCTION uses readable large type");
        }
    }
    public static void main(String[] args)throws Exception {
        testNotation();for(String profile:new String[]{"CW","ES","ENHANCED"})testRenderer(profile);
        testStatistics();testDistribution();testArtwork();
        System.out.println("PASS: "+count+" v4.19.3 scientific LCD, regression statistics, CATALOG icon assertions");
    }
}
