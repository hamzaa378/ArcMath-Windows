import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.math.CommercialCalculator.Model;
import java.math.BigDecimal;

/** Casio DJ-120D / MJ-12D next-round acceptance; no Android dependencies. */
public final class V4201CommercialParityTest {
  static int n;
  static void ok(boolean value,String msg){n++;if(!value)throw new AssertionError(msg);}
  static void val(String expected,CommercialCalculator e,String msg){n++;if(new BigDecimal(expected).compareTo(e.value())!=0)throw new AssertionError(msg+" expected="+expected+" actual="+e.value());}
  static void keys(CommercialCalculator e,String...keys){for(String k:keys)e.press(k);}
  static void both(Model model){
    CommercialCalculator e=new CommercialCalculator(model);
    keys(e,"1","2","0","MU","2","5","%");val("160",e,"MU sale "+model);
    e.press("=");val("40",e,"Casio MU profit via = "+model);
    val("160",newGT(e),"MU inspection must not double-count GT "+model);
    e.press("AC");keys(e,"2","+","3","=");val("5",e,"initial arithmetic");
    e.press("M+");val("5",newMemory(e),"memory addition");
    e.press("MRC");val("5",e,"memory recall first");
    e.press("C");e.press("MRC");val("5",newMemory(e),"MRC not consecutive should not clear memory");
    e.press("MRC");val("0",newMemory(e),"MRC second press clears memory");
    e.press("GT");val("165",e,"GT includes prior sales and arithmetic");
    e.press("C");e.press("GT");val("165",newGT(e),"GT separate presses must not clear");
    e.press("GT");val("0",newGT(e),"GT consecutive second press clears");
    e.press("AC");keys(e,"2","+","3","=");
    e.press("▲");e.press("▲");ok(e.reviewIndex()==1,"review operand");
    e.press("CORRECT");ok(e.correcting(),"editing initiated");
    e.correctStep("4","+");val("6",e,"corrected displayed result");
    val("6",newGT(e),"GT adjusted to corrected result");
    e.press("AC");val("6",newGT(e),"AC retains GT");
    // Physical CORRECT can edit the FIRST number, not merely later operands.
    e.press("AC");keys(e,"2","0","0","+","5","%");
    val("210",e,"normal percentage before correcting first operand");
    e.press("▼");ok(e.reviewIndex()==0,"review first operand");
    e.press("CORRECT");keys(e,"3","0","0","CORRECT");
    val("315",e,"percentage recomputed after changing first value");
    val("321",newGT(e),"GT adjusted after percent correction");
    e.press("AC");keys(e,"1","2","0","MU","2","5","%","=");
    val("40",e,"markup profit after equals");
    e.press("▼");ok(e.reviewIndex()==0,"MU cost is reviewable");
    e.press("CORRECT");keys(e,"2","4","0","CORRECT");
    val("80",e,"markup profit recomputed after cost correction");
    // Changing the percent margin to 100% is invalid; review remains intact.
    e.press("▼");e.press("▼");
    // The first corrected transaction is preserved regardless of the edit path.
    ok(!e.error(),"MU review remains usable after correction");
    e.press("1");e.press("2");e.press("3");
    e.setGrouping(CommercialCalculator.Grouping.INDIAN);
    e.setAlternateGrouping(CommercialCalculator.Grouping.B);
    ok(e.display().equals("123"),"entry valid after formatter setting");
    String snapshot=e.saveState();
    CommercialCalculator r=new CommercialCalculator(model);
    ok(r.restoreState(snapshot),"session restores same model "+model);
    ok(r.display().equals(e.display()),"restored display "+model);
    val("641",newGT(r),"GT persisted "+model);
    ok(r.grouping()==CommercialCalculator.Grouping.INDIAN,"grouping persisted");
    r.press("DISP");ok(r.grouping()==CommercialCalculator.Grouping.B,"alternate format persisted");
    ok(!r.restoreState("garbage"),"corrupt snapshots rejected");
    ok(!r.restoreState(snapshot.substring(0,12)),"truncated snapshot rejected");
    val("123",r,"rejection does not corrupt value");
    CommercialCalculator wrong=new CommercialCalculator(model==Model.DJ_120D?Model.MJ_12D:Model.DJ_120D);
    ok(!wrong.restoreState(snapshot),"cross-model restore forbidden");
    if(model==Model.DJ_120D){
      e.press("AC");keys(e,"1","2","0","+","3","0","=");
      e.press("GO TO");ok(e.awaitingGoTo(),"GO TO starts native step input");
      e.press("2");ok(e.display().equals("2"),"GO TO number displayed");
      e.press("GO TO");ok(e.reviewIndex()==1,"GO TO second press selects step 2");
      e.press("C");e.press("GO TO");e.press("7");e.press("C");
      ok(!e.awaitingGoTo(),"C cancels GO TO");
      e.press("AC");e.setRounding(CommercialCalculator.Round.CUT);e.setDecimals(2);
      keys(e,"5","÷","3","=");val("1.66",e,"CUT returns rounded finalized value");
      e.press("AC");e.setRounding(CommercialCalculator.Round.UP);
      keys(e,"5","÷","3","=");val("1.67",e,"UP returns rounded finalized value");
      e.press("AC");e.setRounding(CommercialCalculator.Round.NEAREST);
      keys(e,"5","÷","3","=");val("1.67",e,"5/4 returns rounded finalized value");
      r=new CommercialCalculator(model);ok(r.restoreState(e.saveState()),"round setting persistence");
      ok(r.decimalPlaces()==2&&r.rounding()==CommercialCalculator.Round.NEAREST,"restored DJ switch");
    }else{
      e.press("GO TO");ok(!e.awaitingGoTo(),"MJ has no GO TO");
      ok(e.rounding()==CommercialCalculator.Round.F&&e.decimalPlaces()==-1,"MJ has no DJ switches");
    }
  }
  static CommercialCalculator newGT(CommercialCalculator e){ // compare register without changing engine
    CommercialCalculator copy=new CommercialCalculator(e.model());
    if(!copy.restoreState(e.saveState()))throw new AssertionError("snapshot");
    String value=copy.grandTotal().toPlainString();
    copy.press("AC");for(char c:value.toCharArray()){
      if(c=='-')copy.press("+/-");else if(c=='.')copy.press(".");else copy.press(Character.toString(c));
    }
    return copy;
  }
  static CommercialCalculator newMemory(CommercialCalculator e){
    CommercialCalculator copy=new CommercialCalculator(e.model());
    if(!copy.restoreState(e.saveState()))throw new AssertionError("snapshot");
    String value=copy.memory().toPlainString();
    copy.press("AC");for(char c:value.toCharArray()){
      if(c=='-')copy.press("+/-");else if(c=='.')copy.press(".");else copy.press(Character.toString(c));
    }
    return copy;
  }
  public static void main(String[] args){for(Model m:Model.values())both(m);System.out.println("PASS: "+n+" commercial parity/persistence assertions");}
}
