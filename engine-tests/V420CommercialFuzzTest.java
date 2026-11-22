import com.novacalc.app.math.CommercialCalculator;
import java.util.Random;
public final class V420CommercialFuzzTest {
    public static void main(String[] args){
        String[] keys={"0","1","2","3","4","5","6","7","8","9","00",".",
                "+","-","×","÷","=","%","√","MU","M+","M-","MRC","GT",
                "▶","+/-","C","AC","▲","▼","CORRECT","DISP"};
        Random random=new Random(420042L);
        int count=0;
        for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
            CommercialCalculator e=new CommercialCalculator(model);
            for(int i=0;i<12500;i++){
                String key=keys[random.nextInt(keys.length)];
                try{e.press(key);e.display();e.indicator();e.reviewableSteps();}
                catch(RuntimeException ex){throw new AssertionError(model+" at action "+i+" key "+key,ex);}
                if(e.reviewableSteps().size()>CommercialCalculator.MAX_REVIEW_STEPS)throw new AssertionError("History unbounded");
                count++;
            }
        }
        System.out.println("PASS: "+count+" deterministic mixed commercial key and display actions");
    }
}
