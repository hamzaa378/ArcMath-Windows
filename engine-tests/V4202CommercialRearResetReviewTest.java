import com.novacalc.app.math.CommercialCalculator;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.Properties;
import java.io.*;

/** Manual-reviewed step/finalize/rear-clear and snapshot-integrity checks. */
public final class V4202CommercialRearResetReviewTest {
  private static int checks;
  static void ok(boolean yes,String msg){checks++;if(!yes)throw new AssertionError(msg);}
  static void keys(CommercialCalculator c,String...seq){for(String s:seq)c.press(s);}
  static void equalsValue(CommercialCalculator c,String v,String msg){ok(c.value().compareTo(new BigDecimal(v))==0,msg+" value="+c.value());}
  static String poisonedSnapshot(CommercialCalculator c,String key,String val)throws Exception {
    Properties p=new Properties();p.load(new ByteArrayInputStream(Base64.getDecoder().decode(c.saveState())));
    p.setProperty(key,val);ByteArrayOutputStream out=new ByteArrayOutputStream();p.store(out,"edited");
    return Base64.getEncoder().encodeToString(out.toByteArray());
  }
  static void run(CommercialCalculator.Model model)throws Exception {
    CommercialCalculator c=new CommercialCalculator(model);
    ok(!c.canReview(),"new session not reviewable");
    keys(c,"2","0","+","1","0");
    ok(!c.canReview(),"incomplete arithmetic not reviewable");
    c.press("▼");ok(c.reviewIndex()==-1,"cannot review before finalizing");
    c.press("=");equalsValue(c,"30","completed sum");
    ok(c.canReview(),"complete calculation reviewable");
    c.press("▼");ok(c.reviewIndex()==0,"down starts on first step");
    ok(!c.indicator().contains("ANS"),"ordinary reviewed operand has no ANS");
    c.press("▲");ok(c.reviewIndex()==0,"first step bounded");
    c.press("▼");c.press("▼");
    ok(c.indicator().contains("REV ANS"),"final result shows REV ANS");
    c.press("C");ok(c.reviewIndex()==-1,"C exits review");
    c.press("M+");ok(c.memory().compareTo(new BigDecimal("30"))==0,"M+ persists independently");
    c.press("AC");ok(c.memory().compareTo(new BigDecimal("30"))==0,"AC preserves independent memory");
    ok(c.grandTotal().compareTo(new BigDecimal("30"))==0,"AC preserves GT");
    ok(!c.canReview(),"AC clears review");
    c.setGrouping(CommercialCalculator.Grouping.INDIAN);
    c.setAlternateGrouping(CommercialCalculator.Grouping.C);
    c.press("DISP");ok(c.grouping()==CommercialCalculator.Grouping.C,"alternate preset active");
    if(model==CommercialCalculator.Model.DJ_120D){
      c.setRounding(CommercialCalculator.Round.CUT);c.setDecimals(2);
    }
    c.resetRearMemoryButton();
    ok(!c.canReview()&&c.reviewableSteps().isEmpty(),"rear reset erases review");
    ok(c.totalRecordedSteps()==0,"rear reset zeroes step counter");
    equalsValue(c,"0","rear reset clears result");
    ok(c.memory().signum()==0&&c.grandTotal().signum()==0,"rear reset clears independent memory and GT");
    ok(c.grouping()==CommercialCalculator.Grouping.A,"rear reset restores default grouping");
    ok(c.rounding()==CommercialCalculator.Round.F&&c.decimalPlaces()==-1,"rear reset restores model-specific selectors");
    ok(!c.error()&&c.reviewIndex()==-1,"rear reset exits error and review");
    keys(c,"7","×","8","=");equalsValue(c,"56","normal calculations after reset");
    // Saved snapshots must reject untrusted/missing fields without altering the active calculator.
    ok(!c.restoreState(poisonedSnapshot(c,"s0k","BOGUS")),"unknown historical key rejected");
    equalsValue(c,"56","bad key state does not corrupt session");
    ok(!c.restoreState(poisonedSnapshot(c,"s0v","NOT-A-NUMBER")),"nonnumeric history rejected");
    equalsValue(c,"56","bad value state does not corrupt session");
    ok(!c.restoreState(poisonedSnapshot(c,"pending","BAD")),"unsupported pending command rejected");
    ok(!c.restoreState(poisonedSnapshot(c,"lastOperator","BAD")),"unsupported last operation rejected");
    ok(!c.restoreState(poisonedSnapshot(c,"s1r","1".repeat(129))),"unbounded historical result rejected");
    ok(c.restoreState(c.saveState()),"valid session still restores");
    equalsValue(c,"56","valid state retained");
  }
  public static void main(String[] args)throws Exception{
    run(CommercialCalculator.Model.DJ_120D);run(CommercialCalculator.Model.MJ_12D);
    // A rear reset on one isolated model must never affect another model's saved state.
    CommercialCalculator dj=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
    CommercialCalculator mj=new CommercialCalculator(CommercialCalculator.Model.MJ_12D);
    keys(dj,"1","0","+","5","=");keys(mj,"2","0","+","5","=");
    dj.resetRearMemoryButton();equalsValue(mj,"25","MJ unaffected by DJ reset");
    ok(mj.grandTotal().compareTo(new BigDecimal("25"))==0,"MJ GT unaffected");
    System.out.println("PASS: "+checks+" v4.20.2 DJ/MJ manual-review, rear-reset and snapshot assertions");
  }
}
