import com.novacalc.desktop.*;
import com.novacalc.app.math.CalculatorProfile;
import java.util.Arrays;

/** Regression for the LCD-only mode flow; no Android or Swing dependencies. */
public final class HardwareModeSessionTest {
    private static int checks;
    private static void ok(boolean test,String message){checks++;if(!test)throw new AssertionError(message);}
    private static void includes(HardwareModeSession session,String text){
        ok(Arrays.stream(session.view().lines).anyMatch(v->v.contains(text)),
           session.mode()+" / "+session.screen()+" missing "+text+": "+Arrays.toString(session.view().lines));
    }
    private static void text(HardwareModeSession session,String value){
        for(char c:value.toCharArray())session.press(Character.toString(c));
    }
    private static HardwareModeSession session(DesktopModel m,DesktopModeService service,String mode){
        m.selectMode(mode);return new HardwareModeSession(m,service);
    }
    private static void execute(HardwareModeSession s,String... args){
        ok(s.screen()==HardwareModeSession.Screen.FIELDS,"Expected input screen for "+s.mode());
        for(int i=0;i<args.length;i++)s.setField(i,args[i]);
        for(int i=1;i<args.length;i++)s.press("DOWN");
        s.press("EXE");
        ok(s.screen()==HardwareModeSession.Screen.RESULT,"Expected result screen for "+s.mode()+": "+s.notice());
    }
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();DesktopModeService service=new DesktopModeService(m);
        // CW: type -> actual Android StatisticsTable cell editor -> full StatisticsResultLayout.
        m.switchCalculatorProfile(CalculatorProfile.CW);
        HardwareModeSession stat=session(m,service,"Statistics");
        ok(stat.screen()==HardwareModeSession.Screen.TYPE,"CW statistics type menu");
        stat.press("MENU_PICK:0");ok(stat.screen()==HardwareModeSession.Screen.STAT_GRID,"CW statistics data grid");
        for(String number:new String[]{"2","4","6","8"}){text(stat,number);stat.press("EXE");}
        ok(stat.statisticsTable().row()==4,"Statistics advance to fifth observation");
        stat.press("EXE");ok(stat.screen()==HardwareModeSession.Screen.STAT_OPTIONS,"CW EXE options");
        stat.press("MENU_PICK:0");ok(stat.screen()==HardwareModeSession.Screen.STAT_RESULTS,"CW statistics results");
        for(String label:new String[]{"x̄","Σx","Σx²","σ²x","σx","s²x","sx","n","min(x)","Q1","Med","Q3","max(x)"})
            includes(stat,label);
        includes(stat,"x̄ = 5");includes(stat,"Q1 = 3");includes(stat,"Q3 = 7");
        stat.press("BACK");stat.press("TOOLS");ok(stat.screen()==HardwareModeSession.Screen.STAT_TOOLS,"TOOLS in STAT grid");
        includes(stat,"Frequency");stat.press("DOWN");stat.press("EXE");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_TOOL_DETAIL,"CW Frequency submenu");
        stat.press("UP");stat.press("EXE");ok(stat.statisticsTable().frequency,"Freq ON");
        ok(stat.statisticsTable().value(0,0)==null,"Android clears STAT data when frequency setting changes");
        stat.statisticsTable().set(0,0,2);stat.statisticsTable().set(0,1,2);
        stat.statisticsTable().set(1,0,4);stat.statisticsTable().set(1,1,3);
        stat.press("EXE");stat.press("MENU_PICK:0");includes(stat,"x̄ = 3.2");
        stat.press("BACK");stat.press("TOOLS");stat.press("DOWN");stat.press("DOWN");stat.press("EXE");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_TOOL_DETAIL,"CW Sort submenu");
        stat.press("EXE");ok(stat.screen()==HardwareModeSession.Screen.STAT_GRID,"STAT sort retains grid");
        stat.press("BACK");ok(stat.screen()==HardwareModeSession.Screen.STAT_OPTIONS,"BACK opens Android CW Statistics options");

        // Paired statistics: x/y columns, regression menu, comprehensive 2-var metrics.
        stat=session(m,service,"Statistics");stat.press("MENU_PICK:1");
        text(stat,"1");stat.press("RIGHT");text(stat,"2");stat.press("EXE");stat.press("LEFT");
        text(stat,"2");stat.press("RIGHT");text(stat,"4");stat.press("EXE");stat.press("LEFT");
        text(stat,"3");stat.press("RIGHT");text(stat,"6");stat.press("EXE");
        stat.press("EXE");stat.press("MENU_PICK:0");
        includes(stat,"Σxy");includes(stat,"Σx³");includes(stat,"Σx²y");includes(stat,"Σx⁴");
        includes(stat,"min(y)");includes(stat,"max(y)");
        stat.press("BACK");stat.press("EXE");stat.press("MENU_PICK:1");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_REGRESSIONS,"Choose regression family");
        stat.press("MENU_PICK:0");includes(stat,"b = 2");
        stat.press("BACK");stat.press("EXE");stat.press("MENU_PICK:2");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_REGRESSIONS,"Paired CW Stat Calc requires regression type");
        stat.press("MENU_PICK:0");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_CALC,"Stat calc maintains separate entry");
        stat.press("CATALOG");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_CATALOG,"Android CW categorized catalog opens");
        stat.press("MENU_PICK:0"); // Statistics
        stat.press("MENU_PICK:1"); // Mean/Var/Dev...
        stat.press("MENU_PICK:0"); // x-bar / meanX
        ok(stat.currentDraft().isEmpty(),"STAT draft not reused in calc");
        includes(stat,"meanX");stat.press("EXE");includes(stat,"= 2");
        ok(m.input().isEmpty(),"Statistics never appended to normal calculator input");

        // ES: the original 8-type selector and grid, not the reduced comma-separated form.
        m.switchCalculatorProfile(CalculatorProfile.ES);
        stat=session(m,service,"STAT");ok(stat.view().lines.length==8,"8 ES STAT types");
        stat.press("1");text(stat,"5");stat.press("=");text(stat,"7");stat.press("=");
        stat.press("AC");
        ok(stat.screen()==HardwareModeSession.Screen.STAT_CALC,"ES AC enters STAT Calc directly");
        stat.press("STAT_SHIFT1");stat.press("4");stat.press("2");
        includes(stat,"meanX");stat.press("EXE");includes(stat,"= 6");

        // Check the public controller's real LCD state transition and ensure
        // keys never spill into the normal Calculate AST expression.
        for(CalculatorProfile profile:new CalculatorProfile[]{CalculatorProfile.ES,CalculatorProfile.CW,CalculatorProfile.ENHANCED}){
            m.switchCalculatorProfile(profile);
            for(String mode:m.modes())if(!m.supportsScalarEntry()){
                HardwareModeSession state=session(m,service,mode);
                ok(!state.view().title.isBlank(),"Mode opens LCD screen: "+profile+"/"+mode);
                ok(state.screen()!=HardwareModeSession.Screen.FIELDS &&
                   state.screen()!=HardwareModeSession.Screen.OPERATION,
                   "No legacy batch input: "+profile+"/"+mode);
                state.press("DOWN");state.press("UP");
                ok(m.input().isEmpty(),"Mode keys do not modify calculator expression: "+profile+"/"+mode);
            }
        }
        System.out.println("PASS: "+checks+" LCD-mode, Statistics metrics, regression, frequency, and 34 mode-state assertions");
    }
}
