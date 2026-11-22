import com.novacalc.app.MainActivity;
import com.novacalc.app.ui.CalculatorSkin;
import com.novacalc.app.math.DistributionList;
import java.lang.reflect.*;
import java.util.*;

/** Original fx-991CW Distribution List -> (N,p,Execute) key-path parity. */
public final class V48DistributionUiTest {
    static int count=0;
    static void ok(boolean yes,String why){count++;if(!yes)throw new AssertionError(why);}
    static void eq(Object actual,Object expected,String why){ok(Objects.equals(actual,expected),why+" expected="+expected+" actual="+actual);}
    static Field field(Class<?> owner,String name)throws Exception{Field f=owner.getDeclaredField(name);f.setAccessible(true);return f;}
    static Object get(Object owner,String name)throws Exception{return field(owner.getClass(),name).get(owner);}
    static Method method(Class<?> owner,String name,Class<?>...args)throws Exception{Method m=owner.getDeclaredMethod(name,args);m.setAccessible(true);return m;}
    static final class Session {
        final MainActivity app=new MainActivity();final CalculatorSkin skin;
        Session()throws Exception{
            method(MainActivity.class,"onCreate",android.os.Bundle.class).invoke(app,new Object[]{null});
            skin=(CalculatorSkin)get(app,"skin");press("PROFILE:CW","APP:2");
        }
        void press(String... keys)throws Exception{for(String k:keys){try{
            method(MainActivity.class,"onKey",String.class).invoke(app,k);
        }catch(InvocationTargetException error){throw new AssertionError("key="+k,error.getCause());}}}
        DistributionList list()throws Exception{return (DistributionList)get(app,"activeDistribution");}
        Object form()throws Exception{return get(app,"activeForm");}
        String[] values()throws Exception{return (String[])get(form(),"values");}
        boolean execute()throws Exception{return (Boolean)get(form(),"distributionExecuteSelected");}
        int fieldIndex()throws Exception{return (Integer)get(form(),"field");}
    }
    public static void main(String[] args)throws Exception{
        Session s=new Session();
        s.press("MENU_PICK:1","MENU_PICK:0"); // Binomial CD > List
        ok(s.skin.isDistributionOpen(),"List opens x/P table");
        for(String v:new String[]{"2","3","4","5"})s.press(v,"EXE");
        eq(s.list().values(),Arrays.asList(2,3,4,5),"Real manual x example retained");
        s.press("OK");
        ok(s.skin.isEntryOpen(),"One LCD parameter screen is open");
        eq(get(s.skin,"entryTitle"),"Binomial CD","LCD distribution title");
        ok((Boolean)get(s.skin,"entryDistributionParameters"),"Dedicated parameter renderer active");
        eq(Arrays.asList((String[])get(s.skin,"entryDistributionLabels")),Arrays.asList("N","p"),"N and p visible together");
        eq(Arrays.asList((String[])get(s.skin,"entryDistributionValues")),Arrays.asList("5","0.5"),"Defaults populated");
        ok(!s.execute()&&s.fieldIndex()==0,"N starts selected");
        s.press("5","EXE");ok(s.fieldIndex()==1,"EXE advances to p");
        s.press("0",".","5","EXE");ok(s.execute(),"Execute selected after p");
        ok((Boolean)get(s.skin,"entryExecuteSelected"),"LCD Execute row highlighted");
        s.press("EXE");
        ok(s.skin.isDistributionOpen()&&s.list().calculated(),"Execute returns to result list");
        List<Double> expected=Arrays.asList(.5,.8125,.96875,1d);
        for(int i=0;i<4;i++){
            eq(s.list().inputAt(i),Integer.toString(i+2),"x cell "+i+" unchanged");
            double val=Double.parseDouble(s.list().probabilityAt(i));
            ok(Math.abs(expected.get(i)-val)<1e-10,"Binomial CD probability for x="+(i+2));
        }
        s.press("OK");ok(s.skin.isEntryOpen(),"OK on P list returns to parameters");
        eq(s.values()[0],"5","N retained");eq(s.values()[1],"0.5","p retained");
        s.press("DOWN");eq(s.fieldIndex(),1,"DOWN from N selects p");
        s.press("DOWN");ok(s.execute(),"DOWN from p reaches Execute");
        s.press("DOWN");eq(s.fieldIndex(),0,"Selection wraps from Execute to N");
        s.press("UP");ok(s.execute(),"UP from first wraps to Execute");
        s.press("DIST_PARAM_PICK:1");eq(s.fieldIndex(),1,"Touching parameter row selects p");
        s.press("BACK");ok(s.skin.isDistributionOpen(),"BACK returns to x/P list");
        eq(s.list().values(),Arrays.asList(2,3,4,5),"BACK retains x data");
        // Revising any existing x cell clears all P values, retaining unmodified x data.
        s.press("DIST_PICK:0","1");ok(!s.list().calculated(),"editing x invalidates P results");
        eq(s.list().probabilityAt(1),"","editing x clears previously calculated P");
        s.press("EXE");eq(s.list().inputAt(0),"1","row edit was committed");
        // A rejected probability must not discard the editor or original list data.
        s.press("OK","DIST_PARAM_PICK:1","1",".","2","DOWN","EXE");
        ok(s.skin.isInfoOpen(),"invalid p shows an LCD error");
        ok(s.form()!=null,"invalid p retains parameter form");
        s.press("BACK");ok(s.skin.isEntryOpen(),"BACK from error restores parameters");
        s.press("BACK");ok(s.skin.isDistributionOpen(),"BACK from parameters returns to list");
        eq(s.list().inputAt(0),"1","invalid parameters do not destroy x");
        // Poisson list should show one parameter + Execute, without x in the form.
        Session p=new Session();p.press("MENU_PICK:5","MENU_PICK:0","2","EXE","OK");
        eq(Arrays.asList((String[])get(p.skin,"entryDistributionLabels")),Arrays.asList("λ"),"Poisson List only prompts lambda");
        eq(get(p.skin,"entryTitle"),"Poisson PD","Poisson parameter title");
        p.press("3","EXE","EXE");
        ok(p.list().calculated(),"Poisson List executes");
        ok(Math.abs(Double.parseDouble(p.list().probabilityAt(0))-9*Math.exp(-3)/2)<1e-10,"Poisson PD P(x=2,lambda=3)");
        // All four supported List types share the same physical workflow.
        Session pd=new Session();pd.press("MENU_PICK:0","MENU_PICK:0","2","EXE","OK");
        eq(Arrays.asList((String[])get(pd.skin,"entryDistributionLabels")),Arrays.asList("N","p"),
            "Binomial PD uses N,p,Execute rather than an x prompt");
        pd.press("EXE","EXE","EXE");
        ok(pd.list().calculated(),"Binomial PD computes from List");
        ok(Math.abs(Double.parseDouble(pd.list().probabilityAt(0))-.3125)<1e-10,
            "Binomial PD computes P(X=2) with N=5 p=0.5");
        Session pc=new Session();pc.press("MENU_PICK:6","MENU_PICK:0","2","EXE","OK");
        eq(Arrays.asList((String[])get(pc.skin,"entryDistributionLabels")),Arrays.asList("λ"),
            "Poisson CD uses lambda, Execute only");
        pc.press("EXE","EXE");
        ok(pc.list().calculated(),"Poisson CD computes from List");
        ok(Math.abs(Double.parseDouble(pc.list().probabilityAt(0))-
            Math.exp(-3)*(1+3+4.5))<1e-10,"Poisson CD P(X<=2) for lambda=3");
        // Normal PD is Variable-only and should never display List/Variable submenu.
        Session normal=new Session();normal.press("MENU_PICK:2");
        ok(normal.form()!=null,"Normal PD opens Variable parameter form immediately");
        ok(!normal.skin.isMenuOpen(),"Normal PD omits List/Variable menu");
        System.out.println("PASS: "+count+" v4.8 CW Distribution List/parameters/result state assertions");
    }
}
