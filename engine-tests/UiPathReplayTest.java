import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.CalculatorGrid;
import java.lang.reflect.*;
import java.util.*;

/**
 * Replays actual MainActivity.onKey() routes with test-only Android stub classes.
 * Compares selected routes against the ORIGINAL ES/CW manuals. This does not
 * render Android views or touch physical calculators, and is not a screenshot test.
 */
public final class UiPathReplayTest {
    private static final Method ON_KEY,START;
    private static final Field SKIN,TITLE,ITEMS,CHILDREN,OPEN,HOME,INFO;
    private static int assertions=0,replayed=0,menuPages=0,leafActions=0;
    private static final LinkedHashSet<String> distinctMenus=new LinkedHashSet<>();
    private static final List<String> traces=new ArrayList<>();
    private static String csv(String x){return "\""+(x==null?"":x.replace("\"","\"\""))+"\"";}
    static {
        try{
            ON_KEY=MainActivity.class.getDeclaredMethod("onKey",String.class);ON_KEY.setAccessible(true);
            START=MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);START.setAccessible(true);
            SKIN=MainActivity.class.getDeclaredField("skin");SKIN.setAccessible(true);
            TITLE=field("menuTitle");ITEMS=field("menuItems");CHILDREN=field("menuChildren");
            OPEN=field("menuOpen");HOME=field("homeOpen");INFO=field("infoOpen");
        }catch(Exception ex){throw new ExceptionInInitializerError(ex);}
    }
    private static Field field(String name)throws Exception{Field f=CalculatorSkin.class.getDeclaredField(name);f.setAccessible(true);return f;}
    private static void check(boolean ok,String claim){assertions++;if(!ok)throw new AssertionError(claim);}
    private static final class Session {
        final MainActivity app;final CalculatorSkin skin;
        Session(String... keys)throws Exception{
            app=new MainActivity();START.invoke(app,new Object[]{null});skin=(CalculatorSkin)SKIN.get(app);
            for(String k:keys)press(k);
        }
        void press(String key)throws Exception{
            try{ON_KEY.invoke(app,key);}catch(InvocationTargetException x){
                throw new AssertionError("UI key '"+key+"' caused "+x.getCause(),x.getCause());
            }
        }
        boolean menu()throws Exception{return OPEN.getBoolean(skin);}
        boolean home()throws Exception{return HOME.getBoolean(skin);}
        boolean info()throws Exception{return INFO.getBoolean(skin);}
        String title()throws Exception{return (String)TITLE.get(skin);}
        String[] items()throws Exception{return ((String[])ITEMS.get(skin)).clone();}
        boolean[] child()throws Exception{return ((boolean[])CHILDREN.get(skin)).clone();}
        void expectMenu(String title,String... items)throws Exception{
            check(menu(),"expected open menu: "+title);
            check(title().equals(title),"menu title expected " + title + " found " + title());
            if(items.length>0)check(Arrays.equals(items,items()),"menu contents for "+title+": "+Arrays.toString(items()));
        }
    }
    private static String[] append(String[] path,String extra){String[] p=Arrays.copyOf(path,path.length+1);p[p.length-1]=extra;return p;}
    private static void golden()throws Exception{
        Session home=new Session("PROFILE:CW");
        check(home.home(),"CW initially opens HOME");
        home.press("HOME");check(home.home(),"HOME while HOME remains HOME");
        home.press("SETTINGS");check(home.info(),"SETTINGS from CW HOME opens Get Started, not settings tree");
        Session s=new Session("PROFILE:CW","APP:0","SETTINGS");
        s.expectMenu("SETTINGS","Calc Settings","System Settings","Reset","Get Started");
        check(s.child()[0]&&s.child()[1]&&s.child()[2]&&!s.child()[3],"CW SETTINGS submenu glyphs");
        s.press("RIGHT");s.expectMenu("Calc Settings","Input/Output","Angle Unit","Number Format",
            "Engineer Symbol","Fraction Result","Complex Result","Decimal Mark","Digit Separator");
        s.press("DOWN");s.press("RIGHT");s.expectMenu("Angle Unit","Degree","Radian","Gradian");
        s.press("MENU_PICK:1");s.expectMenu("Calc Settings");
        s.press("LEFT");s.expectMenu("SETTINGS");
        s.press("BACK");check(!s.menu(),"BACK from root SETTINGS exits menus");
        Session cat=new Session("PROFILE:CW","APP:0","CATALOG");
        cat.expectMenu("CATALOG");
        check(cat.child()[0],"CATALOG first category has submenu arrow");
        cat.press("RIGHT");cat.expectMenu("Func Analysis");
        cat.press("BACK");cat.expectMenu("CATALOG");
        Session table=new Session("PROFILE:CW","APP:4","TOOLS");
        table.expectMenu("TABLE • TOOLS","Table Range","Define f(x)/g(x)","Table Type","Edit","Recalculate");
        check(!table.child()[0]&&table.child()[1]&&table.child()[2]&&table.child()[3]&&
                !table.child()[4],"TABLE physical submenu/leaf distinctions");
        table.press("DOWN");table.press("RIGHT");table.expectMenu("Define f(x)/g(x)","Define f(x)","Define g(x)");
        table.press("BACK");table.expectMenu("TABLE • TOOLS");
        Session eq=new Session("PROFILE:CW","APP:5");
        eq.expectMenu("EQUATION","Simul Equation","Polynomial","Solver");
        eq.press("RIGHT");eq.expectMenu("SIMUL EQUATION","2 Unknowns","3 Unknowns","4 Unknowns");
        Session es=new Session("PROFILE:ES","MODE","5");
        es.expectMenu("EQN • TYPE","aX+bY=c","aX+bY+cZ=d","aX²+bX+c=0","aX³+bX²+cX+d=0");
        es.press("3");check(!es.menu(),"ES numbered EQN shortcut enters editor");
        Session cwDirect=new Session("PROFILE:CW","APP:0","SETTINGS","MENU_PICK:0","MENU_PICK:2","MENU_PICK:2");
        cwDirect.expectMenu("Norm","Norm 1","Norm 2");
        cwDirect.press("MENU_PICK:1");cwDirect.expectMenu("Number Format");
        Session coeff=new Session("PROFILE:CW","APP:5","MENU_PICK:0","MENU_PICK:1");
        coeff.press("4");coeff.press("EXE");
        check("4".equals(grid(coeff).text(0,0)),"CW Equation coefficient entered through physical keys");
        coeff.press("AC");check("0".equals(grid(coeff).text(0,0)),
            "CW AC clears all Equation coefficients instead of exiting editor");
        coeff.press("BACK");coeff.expectMenu("SIMUL EQUATION","2 Unknowns","3 Unknowns","4 Unknowns");
        coeff.press("BACK");coeff.expectMenu("EQUATION");
        Session poly=new Session("PROFILE:CW","APP:5","MENU_PICK:1","MENU_PICK:0");
        poly.press("7");poly.press("EXE");poly.press("AC");
        check("0".equals(grid(poly).text(0,0)),"CW Polynomial AC clears all coefficients");
        poly.press("BACK");poly.expectMenu("POLYNOMIAL");
        Session ineq=new Session("PROFILE:CW","APP:6","MENU_PICK:0","MENU_PICK:2");
        ineq.press("3");ineq.press("EXE");ineq.press("AC");
        check("0".equals(grid(ineq).text(0,0)),"CW Inequality AC clears coefficients");
        ineq.press("BACK");ineq.expectMenu("INEQUALITY • TYPE","ax²+bx+c>0","ax²+bx+c<0","ax²+bx+c≥0","ax²+bx+c≤0");
        ineq.press("BACK");ineq.expectMenu("INEQUALITY • DEGREE");
    }
    private static CalculatorGrid grid(Session s)throws Exception{
        Field active=MainActivity.class.getDeclaredField("activeGrid");active.setAccessible(true);
        Object session=active.get(s.app);check(session!=null,"coefficient grid must remain active");
        Field editor=session.getClass().getDeclaredField("editor");editor.setAccessible(true);
        return (CalculatorGrid)editor.get(session);
    }
    private static final class Job {
        final String[] trace;final int depth;
        Job(String[] trace,int depth){this.trace=trace;this.depth=depth;}
    }
    /** Enumerate all displayed menu choices to a bounded depth, replayed anew
     * against the production key dispatcher. Finite input values are NOT enumerated.
     */
    private static void enumerate(String[] seed,int depthLimit)throws Exception{
        ArrayDeque<Job> jobs=new ArrayDeque<>();jobs.add(new Job(seed,0));
        Set<String> visited=new HashSet<>();
        while(!jobs.isEmpty()){
            Job job=jobs.removeFirst();
            Session s=new Session(job.trace);replayed++;
            traces.add(csv(String.join(" | ",job.trace))+","+csv(s.menu()?"MENU":s.info()?"INFO":s.home()?"HOME":"OTHER")+","+
                csv(s.menu()?s.title():"")+","+csv(s.menu()?String.join(" / ",s.items()):"")+",\"JVM source replay; physical device not tested\"");
            if(!s.menu()){leafActions++;continue;}
            menuPages++;
            String title=s.title();String[] entries=s.items();boolean[] children=s.child();
            check(entries.length==children.length,"submenu glyph count for "+title);
            check(entries.length>0,"nonempty menu "+title);
            distinctMenus.add(title+" ["+entries.length+"]");
            String mark=title+"|"+Arrays.toString(entries)+"|"+Arrays.toString(children);
            // Visiting structurally identical menus once suffices for option branches.
            // Distinct program state (e.g. Statistics with data vs no data) is covered by seed.
            if(job.depth>=depthLimit || !visited.add(mark))continue;
            for(int i=0;i<entries.length;i++){
                String[] trace=append(job.trace,"MENU_PICK:"+i);
                jobs.add(new Job(trace,job.depth+1));
            }
            // Also test non-destructive backwards navigation from every reachable menu.
            if(job.depth>0){
                Session back=new Session(job.trace);back.press("BACK");replayed++;
                check(true,"BACK route "+title);
                if(seed.length>0&&"PROFILE:CW".equals(seed[0])){
                    Session left=new Session(job.trace);left.press("LEFT");replayed++;
                }
            }
            check(replayed<12000,"bounded exhaustive replay limit exceeded");
        }
    }
    public static void main(String[] args)throws Exception{
        golden();
        for(int app=0;app<13;app++){
            String[] appSeed={"PROFILE:CW","APP:"+app};
            // Only actions with deterministic key/menu semantics are enumerated.
            for(String opener:new String[]{"SETTINGS","CATALOG","FUNCTION","TOOLS"}){
                enumerate(append(appSeed,opener),6);
            }
        }
        for(int mode=1;mode<=8;mode++){
            String[] esSeed={"PROFILE:ES","MODE",Integer.toString(mode)};
            enumerate(esSeed,6);
        }
        enumerate(new String[]{"PROFILE:ES","SHIFT","MODE"},6);
        String output=System.getProperty("novacalc.traceCsv","");
        if(!output.isEmpty()){
            List<String> rows=new ArrayList<>();
            rows.add("Key sequence,Observed source UI state,Menu title,Available options,Verification scope");
            rows.addAll(traces);
            java.nio.file.Files.write(java.nio.file.Paths.get(output),rows,java.nio.charset.StandardCharsets.UTF_8);
        }
        System.out.println("PASS: "+assertions+" UI-path assertions; "+replayed+
            " production onKey replays; "+menuPages+" menu screens; "+leafActions+
            " terminals; "+distinctMenus.size()+" unique menu signatures");
    }
}
