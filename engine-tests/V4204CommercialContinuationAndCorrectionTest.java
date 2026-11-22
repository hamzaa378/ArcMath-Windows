import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.math.CommercialCalculator.Model;
import java.math.BigDecimal;
import java.util.List;

/** v4.20.4: Casio 150-step ledger continuation, review correction and GT. */
public final class V4204CommercialContinuationAndCorrectionTest {
    private static int assertions;
    static void ok(boolean condition,String message){assertions++;if(!condition)throw new AssertionError(message);}
    static void number(BigDecimal actual,String expected,String message){
        ok(actual.compareTo(new BigDecimal(expected))==0,message+": expected="+expected+", actual="+actual);
    }
    static void keys(CommercialCalculator e,String... sequence){for(String key:sequence)e.press(key);}
    static void run(Model model){
        CommercialCalculator e=new CommercialCalculator(model);
        keys(e,"2","0","+","1","0","=");
        number(e.value(),"30",model+" initial sum");
        ok(e.totalRecordedSteps()==3,"initial ledger has only 20, +10 and =");
        ok(e.indicator().startsWith("003"),"finalized result indicates its own step");
        e.press("+");
        ok(e.totalRecordedSteps()==3,"operator continuation does not duplicate Ans");
        ok(e.indicator().startsWith("004"),"next input is step 4");
        keys(e,"5","=");
        number(e.value(),"35","continued arithmetic");
        ok(e.totalRecordedSteps()==5,"continued formula adds +5 and = only");
        ok(e.indicator().startsWith("005"),"continued final answer is step 5");
        List<CommercialCalculator.Step> ledger=e.reviewableSteps();
        ok(ledger.size()==5,"review size");
        ok("20".equals(ledger.get(0).value),"first operand preserved");
        ok("10".equals(ledger.get(1).value)&&"+".equals(ledger.get(1).key),"second operand preserved");
        ok("30".equals(ledger.get(2).result)&&"=".equals(ledger.get(2).key),"first answer preserved");
        ok("5".equals(ledger.get(3).value)&&"+".equals(ledger.get(3).key),"continuation operand correctly indexed");
        ok("35".equals(ledger.get(4).result),"last answer recorded");
        number(e.grandTotal(),"65","GT counts both finalized calculations");
        e.reviewFromFirst();
        ok(e.reviewIndex()==0,"rewind to first");
        e.press("CORRECT");
        ok(e.correcting(),"first operand editable");
        keys(e,"1","0","CORRECT");
        number(e.value(),"25","first operand correction propagates through both results");
        number(e.grandTotal(),"45","GT reconciles both changed results, without double count");
        ledger=e.reviewableSteps();
        ok("20".equals(ledger.get(2).result)&&"25".equals(ledger.get(4).result),
                "both result steps refreshed");
        ok(e.totalRecordedSteps()==5,"correction does not add review steps");
        String snapshot=e.saveState();
        CommercialCalculator restored=new CommercialCalculator(model);
        ok(restored.restoreState(snapshot),"corrected review persists");
        number(restored.grandTotal(),"45","corrected GT persists");
        ok(restored.reviewableSteps().size()==5,"corrected five-step ledger persists");
        // Changing an existing operator should recalculate the entire expression.
        e.press("AC");keys(e,"2","+","3","=");
        e.reviewFromFirst();e.reviewStep(1);e.press("CORRECT");
        e.correctStep("3","×");
        number(e.value(),"6","operator correction + to multiplication");
        number(e.grandTotal(),"51","GT delta for operator edit only");
        // Invalid division by zero must leave all historical steps and GT intact.
        e.reviewFromFirst();e.reviewStep(1);e.press("CORRECT");
        e.correctStep("0","÷");
        number(e.value(),"6","invalid edit leaves last correct result");
        number(e.grandTotal(),"51","invalid edit does not modify GT");
        ok(e.reviewableSteps().size()==3,"invalid edit keeps ledger intact");
        ok("×".equals(e.reviewableSteps().get(1).key),"old operator survives rejected correction");
        // Consecutive equals are separate result steps. On correction,
        // every repeated result must be replayed from the corrected operand.
        e.press("AC");keys(e,"2","+","3","=","=");
        number(e.value(),"8","repeated equals reuses +3");
        ok(e.totalRecordedSteps()==4,"repeated equals is exactly one new step");
        e.reviewFromFirst();e.press("CORRECT");keys(e,"4","CORRECT");
        number(e.value(),"10","corrected + repeated equals result");
        ok("7".equals(e.reviewableSteps().get(2).result)&&
           "10".equals(e.reviewableSteps().get(3).result),
           "first and second equals both recalculated");
        number(e.grandTotal(),"68","GT reconciles both repeated-equals contributions");
        // Multiplication uses the same repeated-equals replay path.
        e.press("AC");keys(e,"2","×","3","=","=");
        number(e.value(),"18","repeated multiplication");
        e.reviewFromFirst();e.press("CORRECT");keys(e,"4","CORRECT");
        number(e.value(),"36","corrected × repeated equals result");
        ok("12".equals(e.reviewableSteps().get(2).result)&&
           "36".equals(e.reviewableSteps().get(3).result),
           "repeated multiplication ledger recalculated");
        number(e.grandTotal(),"116","GT delta includes both corrected multiplication results");
        // Beyond 150, the history retains only first 150 reviewable steps.
        e.press("AC");keys(e,"1","+","1","=");
        for(int i=0;i<80;i++)keys(e,"+","1","=");
        ok(e.totalRecordedSteps()==163,"step count continues past review ceiling");
        ok(e.reviewableSteps().size()==150,"first 150 review entries retained");
        e.reviewFromFirst();ok(e.reviewIndex()==0,"first step remains viewable beyond 150");
        e.reviewStep(-1);ok(e.reviewIndex()==0,"review left boundary");
        if(model==Model.DJ_120D){e.goTo(150);ok(e.reviewIndex()==149,"DJ GO TO 150 maximum");}
        else{e.press("GO TO");ok(!e.awaitingGoTo(),"MJ never exposes GO TO");}
        e.reviewStep(999);ok(e.reviewIndex()==149,"review right boundary at step 150");
        ok(!e.correcting(),"not correcting before CORRECT");
        e.press("CORRECT");ok(!e.correcting(),"corrections disabled after exceeding 150 recorded steps");
    }
    public static void main(String[] args){
        for(Model model:Model.values()){
            // the DJ-only GO TO check is performed explicitly after each run
            runSafe(model);
        }
        System.out.println("PASS: "+assertions+" v4.20.4 commercial continuation, correction and 150-step assertions");
    }
    static void runSafe(Model model){
        // Run same checks against both models without invoking DJ-only keys in MJ.
        run(model);
    }
}
