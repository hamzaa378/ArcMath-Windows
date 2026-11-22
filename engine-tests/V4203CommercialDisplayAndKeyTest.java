import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.math.CommercialCalculator.Model;
import com.novacalc.app.math.CommercialCalculator.Grouping;
import java.math.BigDecimal;

/** v4.20.3: physical long-DISP setup, indicators, strict input bounds, model isolation. */
public final class V4203CommercialDisplayAndKeyTest {
  static int checks=0;
  static void ok(boolean yes,String msg){checks++;if(!yes)throw new AssertionError(msg);}
  static void eq(String got,String want,String msg){ok(want.equals(got),msg+": expected ["+want+"] got ["+got+"]");}
  static void keys(CommercialCalculator c,String...seq){for(String key:seq)c.press(key);}
  static void run(Model model){
    CommercialCalculator c=new CommercialCalculator(model);
    eq(c.display(),"0","initial LCD");
    c.press("DISP HOLD");ok(!c.isDisplaySetup(),"long hold is only enabled after AC");
    c.press("AC");c.press("DISP HOLD");
    ok(c.isDisplaySetup()&&c.displaySetupSlot()==0,"AC+long DISP enters first slot");
    eq(c.indicator(),"SET 1 A","first format indicator");
    eq(c.display(),"888,888,888,888","default preview");
    c.press("▼");ok(c.displaySetupCandidate()==Grouping.B,"next grouping B");
    eq(c.display(),"888.888.888.888","B preview");
    c.press("DISP");ok(c.isDisplaySetup()&&c.displaySetupSlot()==1,"DISP commits first slot");
    ok(c.grouping()==Grouping.B,"committed first B");
    ok(c.displaySetupCandidate()==Grouping.INDIAN,"second starts with previous alternate");
    c.press("DISP");ok(!c.isDisplaySetup(),"second DISP finishes");
    c.press("1");c.press("2");c.press("3");c.press("4");c.press("5");c.press("6");c.press("7");
    eq(c.display(),"1.234.567","first format active");
    c.press("DISP");eq(c.display(),"12,34,567","second format active");
    c.press("DISP");eq(c.display(),"1.234.567","toggle back first");
    c.press("AC");c.press("DISP HOLD");
    ok(c.isDisplaySetup(),"second setup starts");
    c.press("C");ok(!c.isDisplaySetup(),"C cancels setup");
    c.press("1");ok(c.value().compareTo(BigDecimal.ONE)==0,"cancel left calculation usable");
    c.press("DISP HOLD");ok(!c.isDisplaySetup(),"hold without AC ignored");

    // Twelve keyed digits, including zeros after a decimal point. Long
    // leading fractional zero runs must not inflate the display or memory.
    c.press("AC");c.press("0");c.press(".");
    for(int i=0;i<50;i++)c.press("0");
    ok(c.entry().length()<=13,"fractional zero run bounded to 12 LCD digits");
    String before=c.entry();c.press("9");eq(c.entry(),before,"additional digit rejected atomically");
    c.press("AC");keys(c,"1","2","3","4","5","6","7","8","9","0","1","2");
    ok(c.entry().length()==12,"twelve digit entry accepted");
    c.press("00");ok(c.entry().length()==12,"multi-zero atomic reject");
    c.press("AC");
    keys(c,"8","×","9","=");
    c.press("M+");ok(c.indicator().contains(" M"),"independent memory flag set");
    ok(c.indicator().contains(" GT"),"GT flag set");
    c.press("▲");ok(c.indicator().contains("REV"),"review enabled");
    ok(c.indicator().contains(" M")&&c.indicator().contains(" GT"),
       "memory and GT flags remain while reviewing");
    c.press("▲");c.press("▲"); // M+ records its own operand and result steps
    ok(c.indicator().contains("ANS"),"finalized = step shows ANS");
    c.reviewFromFirst();ok(c.reviewIndex()==0,"AUTO REVIEW resets to first from middle");
    c.press("▲");c.reviewFromFirst();ok(c.reviewIndex()==0,"AUTO REVIEW restart is repeatable");
    c.press("C");ok(c.reviewIndex()==-1,"review exits normally");
    // Settings and memory flags must not leak to the other model.
    CommercialCalculator other=new CommercialCalculator(model==Model.DJ_120D?Model.MJ_12D:Model.DJ_120D);
    eq(other.display(),"0","other mode initial display");
    ok(other.memory().signum()==0&&other.grandTotal().signum()==0,"independent registers");
    ok(other.grouping()==Grouping.A,"other model retains default grouping");
    // Restore temporary SET state should not poison a valid saved session.
    c.press("AC");c.press("DISP HOLD");ok(c.isDisplaySetup(),"setup active before serialization");
    String snapshot=c.saveState();
    ok(c.restoreState(snapshot),"snapshot restored");
    ok(!c.isDisplaySetup(),"transient setup does not survive restore");
    keys(c,"3","+","5","=");ok(c.value().compareTo(new BigDecimal("8"))==0,"calculator remains usable");
    if(model==Model.MJ_12D){
      c.press("AC");keys(c,"9","000");ok(c.value().compareTo(new BigDecimal("9"))==0,"MJ lacks 000 key");
    } else {
      c.press("AC");keys(c,"9","000");ok(c.value().compareTo(new BigDecimal("9000"))==0,"DJ 000 retained");
    }
  }
  public static void main(String[] args){for(Model model:Model.values())run(model);
    System.out.println("PASS: "+checks+" v4.20.3 commercial physical-DISP, LCD indicator and input-boundary assertions");}
}
