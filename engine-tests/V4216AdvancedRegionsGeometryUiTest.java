import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.CalculatorSkin;
import java.lang.reflect.*;

/** Tests actual Android-dispatch/source UI using stubbed Android APIs. */
public final class V4216AdvancedRegionsGeometryUiTest {
    static int count;
    static void ok(boolean yes,String label){count++;if(!yes)throw new AssertionError(label);}
    static Object get(Object o,String field)throws Exception{
        Field f=o.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(o);
    }
    static Object call(Object o,String name,Class<?>[] types,Object...args)throws Exception{
        Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);
        try{return m.invoke(o,args);}catch(InvocationTargetException e){throw new AssertionError(name,e.getCause());}
    }
    static void key(MainActivity app,String text)throws Exception{call(app,"onKey",new Class[]{String.class},text);}
    static void choose(MainActivity app,int number)throws Exception{key(app,"GRAPH_OPTIONS");key(app,"MENU_PICK:"+number);}
    static void enter(MainActivity app,int fields)throws Exception{for(int i=0;i<fields;i++)key(app,"EXE");}
    static EnhancedGraphWorkspace graph(MainActivity app)throws Exception{return (EnhancedGraphWorkspace)get(app,"enhancedGraph");}
    static class RenderProbe extends android.graphics.Canvas {
        int fills;
        @Override public void drawRoundRect(android.graphics.RectF bounds,float rx,float ry,android.graphics.Paint paint){
            if(bounds.width()>0&&bounds.height()>0)fills++;
        }
    }
    public static void main(String[]args)throws Exception{
        MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        CalculatorSkin skin=(CalculatorSkin)get(app,"skin");
        key(app,"PROFILE:ENHANCED");key(app,"APP:0");key(app,"ENHANCED_TOOLS");key(app,"MENU_PICK:8");
        ok(skin.isEnhancedGraphOpen(),"advanced graph launches");
        key(app,"GRAPH_OPTIONS");String[] menu=(String[])get(skin,"menuItems");
        ok(menu.length==49,"six new actions appended to original 43");
        ok(menu[42].startsWith("Statistical plots")&&menu[43].contains("2D inequality"),"old action indices retained");
        ok(menu[47].contains("arc length")&&menu[48].contains("tangent"),"new geometry controls visible");
        key(app,"MENU_PICK:43");ok(skin.isMenuOpen(),"2D comparator selector opened");
        key(app,"MENU_PICK:1");ok(skin.isEntryOpen(),"native inequality formula form opened");
        enter(app,1);
        ok(graph(app).regionLabels().size()==1,"actual Android form adds 2D region");
        RenderProbe probe=new RenderProbe();
        call(skin,"drawEnhancedWorkspace",new Class[]{android.graphics.Canvas.class,float.class,float.class},probe,420f,780f);
        ok(probe.fills>10,"renderer emits merged 2D mask rectangles");
        choose(app,44);ok(skin.isMenuOpen(),"first comparator selector opened");
        key(app,"MENU_PICK:1");ok(skin.isMenuOpen(),"second comparator selector opened");
        key(app,"MENU_PICK:2");ok(skin.isEntryOpen(),"AND composition editor opened");
        enter(app,2);ok(graph(app).regionLabels().size()==2,"AND composition saved from form");
        ok(graph(app).regionLabels().get(1).contains("AND"),"composite operator label");
        choose(app,20);key(app,"MENU_PICK:1");
        String snapshot=app.getPreferences(0).getString("enhancedGraphSlot_1","");
        ok(snapshot.length()>50,"Android preferences store NCG5 graph");
        key(app,"BACK");
        choose(app,46);key(app,"MENU_PICK:1");
        ok(graph(app).regionLabels().size()==1,"remove second region from actual menu");
        choose(app,21);key(app,"MENU_PICK:1");
        ok(graph(app).regionLabels().size()==2,"Android load restores both NCG5 regions");
        choose(app,14);enter(app,4);
        ok(graph(app).extraPlotLabels().size()==1,"parametric curve added in real native form");
        choose(app,47);key(app,"MENU_PICK:0");
        ok(skin.isEntryOpen(),"arc interval editor opens");
        enter(app,2);ok(skin.isInfoOpen(),"curve arc length result shown");
        key(app,"BACK");
        choose(app,48);key(app,"MENU_PICK:0");
        ok(skin.isEntryOpen(),"parametric tangent editor opens");
        enter(app,1);ok(skin.isInfoOpen(),"parametric tangent result shown");
        key(app,"PROFILE:CW");ok(graph(app)==null,"Scientific Menu cannot access graph state");
        for(String mode:new String[]{"ES","DJ-120D","MJ-12D"}){
            key(app,"PROFILE:"+mode);key(app,"GRAPH_OPTIONS");
            ok(!skin.isEnhancedGraphOpen(),"graph workspace isolated from "+mode);
        }
        System.out.println("PASS: "+count+" v4.21.6 production Android-stub UI/region/geometry/isolation assertions");
    }
}
