import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.EnhancedGraphWorkspace;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.lang.reflect.*;
import java.util.*;

/** Production dispatcher & Canvas stub integration. Not a native Android test. */
public final class EnhancedGraphG1UiTest {
    private static int checks;
    private static void yes(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
    private static Object field(Object object,String name)throws Exception{
        Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);
    }
    private static Object invoke(Object object,String name,Class<?>[] params,Object...values)throws Exception{
        Method method=object.getClass().getDeclaredMethod(name,params);method.setAccessible(true);
        try{return method.invoke(object,values);}catch(InvocationTargetException e){
            throw new AssertionError("Method "+name+" failed",e.getCause());
        }
    }
    private static final class Drawing extends Canvas{
        final List<String> labels=new ArrayList<>();
        @Override public void drawText(String text,float x,float y,Paint paint){labels.add(text);}
        boolean contains(String snippet){for(String str:labels)if(str.contains(snippet))return true;return false;}
    }
    private static final class Device {
        final MainActivity activity=new MainActivity();
        final CalculatorSkin skin;
        Device(String profile)throws Exception{
            invoke(activity,"onCreate",new Class<?>[]{android.os.Bundle.class},(Object)null);
            skin=(CalculatorSkin)field(activity,"skin");
            key("PROFILE:"+profile);
            if(!profile.equals("ES"))key("APP:0");
        }
        void key(String k)throws Exception{invoke(activity,"onKey",new Class<?>[]{String.class},k);}
        EnhancedGraphWorkspace graph()throws Exception{return (EnhancedGraphWorkspace)field(activity,"enhancedGraph");}
        String title()throws Exception{return (String)field(skin,"menuTitle");}
        String[] entries()throws Exception{return (String[])field(skin,"menuItems");}
        void setEntry(String value)throws Exception{
            Object form=field(activity,"activeForm");
            yes(form!=null,"form is active");
            Field f=form.getClass().getDeclaredField("values");f.setAccessible(true);
            ((String[])f.get(form))[0]=value;
            invoke(activity,"endForm",new Class<?>[0]);
        }
    }
    public static void main(String[] args)throws Exception{
        Device es=new Device("ES");
        es.key("ENHANCED_TOOLS");
        yes(!es.skin.isMenuOpen(),"ES does not expose graph tools");
        yes(!es.skin.isEnhancedGraphOpen(),"ES has no graph surface");
        Device cw=new Device("CW");
        cw.key("ENHANCED_TOOLS");
        yes(!cw.skin.isMenuOpen(),"CW does not expose graph tools");
        yes(!cw.skin.isEnhancedGraphOpen(),"CW has no Enhanced surface");
        Device advanced=new Device("ENHANCED");
        advanced.key("ENHANCED_TOOLS");
        yes(Arrays.asList(advanced.entries()).contains("Open graph studio"),"Advanced launcher has a graph entry");
        advanced.key("MENU_PICK:8");
        yes(advanced.skin.isEnhancedGraphOpen(),"Graph workspace opens");
        yes(!advanced.skin.isMenuOpen(),"Graph owns display after launcher");
        yes(advanced.graph().formulas().size()==1,"initial plot graph");
        yes(!advanced.graph().formulas().get(0).isEmpty(),"first graph starts with configured function or default");
        Drawing canvas=new Drawing();
        invoke(advanced.skin,"drawEnhancedWorkspace",
                new Class<?>[]{Canvas.class,float.class,float.class},canvas,420f,875f);
        yes(canvas.contains("ADVANCED GRAPH"),"Dedicated fullscreen graph heading renders");
        yes(canvas.contains("PLOTS"),"Plots entry renders");
        yes(canvas.contains("ZOOM +"),"Zoom button renders");
        advanced.key("GRAPH_ZOOM_IN");
        yes(Math.abs(advanced.graph().maxX()-5)<1e-9,"Zoom in action changes window");
        advanced.key("GRAPH_ZOOM_OUT");
        yes(Math.abs(advanced.graph().maxX()-10)<1e-9,"Zoom out restores window");
        advanced.key("GRAPH_TRACE_AT:3");
        yes(Math.abs(advanced.graph().traceX()-3)<1e-12,"Touch cursor update");
        advanced.key("GRAPH_PAN:0.2");
        yes(Math.abs(advanced.graph().traceX()-7)<1e-9,"Touch pan updates trace");
        advanced.key("GRAPH_GRID");
        yes(!advanced.graph().showGrid(),"Grid button flips state");
        advanced.key("GRAPH_ADD");
        yes(advanced.skin.isEntryOpen(),"New function entry opens");
        advanced.setEntry("sin(x)");
        yes(advanced.skin.isEnhancedGraphOpen(),"Entry completion restores graph");
        yes(advanced.graph().formulas().size()==2,"Multi-curve add is persistent");
        yes(!advanced.skin.isEntryOpen(),"Function edit closes after success");
        advanced.key("GRAPH_ADD");
        advanced.setEntry("sqrt(-x^2-1)");
        yes(advanced.skin.isInfoOpen(),"No-real-sample function produces a clear graph error");
        yes(advanced.graph().formulas().size()==2,"Failed graph addition rolls back");
        yes(field(advanced.activity,"activeForm")!=null,"Invalid graph formula remains editable");
        advanced.key("BACK");advanced.key("BACK");
        yes(advanced.skin.isEnhancedGraphOpen(),"Graph stays usable after rejected formula");
        advanced.key("GRAPH_TRACE");
        yes(advanced.skin.isInfoOpen(),"Trace values are accessible");
        advanced.key("BACK");
        yes(!advanced.skin.isInfoOpen()&&advanced.skin.isEnhancedGraphOpen(),"Back from trace returns graph");
        advanced.key("GRAPH_OPTIONS");
        yes(advanced.skin.isMenuOpen(),"Graph options menu opens");
        yes(advanced.title().equals("ENHANCED • GRAPH WORKSPACE"),"Graph options have distinct title");
        advanced.key("MENU_PICK:1");
        yes(advanced.skin.isEntryOpen(),"X window form opens");
        // Validation failure preserves entry so user can correct it.
        Object form=field(advanced.activity,"activeForm");
        Field vals=form.getClass().getDeclaredField("values");vals.setAccessible(true);
        ((String[])vals.get(form))[0]="5";
        ((String[])vals.get(form))[1]="-5";
        invoke(advanced.activity,"endForm",new Class<?>[0]);
        yes(advanced.skin.isInfoOpen(),"Graph input error is explained");
        yes(field(advanced.activity,"activeForm")!=null,"Graph entry can be retried");
        advanced.key("BACK");
        // Close stale form before using graph actions again.
        advanced.key("BACK");
        yes(advanced.skin.isEnhancedGraphOpen(),"Graph state remains after invalid input");
        advanced.key("GRAPH_ROOT");
        yes(advanced.skin.isInfoOpen(),"Root result page opens");
        advanced.key("BACK");
        advanced.key("GRAPH_BACK");
        yes(!advanced.skin.isEnhancedGraphOpen(),"Done exits only graph workspace");
        advanced.key("ENHANCED_TOOLS");
        advanced.key("MENU_PICK:8");
        yes(advanced.graph().formulas().size()==2,"Enhanced session retained after exit");
        advanced.key("PROFILE:CW");
        yes(advanced.graph()==null,"Profile switch discards graph session");
        yes(!advanced.skin.isEnhancedGraphOpen(),"Graph hidden after switch to CW");
        advanced.key("ENHANCED_TOOLS");
        yes(!advanced.skin.isMenuOpen(),"Physical CW still ignores Enhanced tool action");
        System.out.println("PASS: "+checks+" Enhanced graph dispatcher, rendering and profile isolation assertions");
    }
}
