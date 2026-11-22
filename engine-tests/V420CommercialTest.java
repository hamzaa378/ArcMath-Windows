import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.math.CommercialCalculator.Model;
import java.math.BigDecimal;
import java.util.Random;
public class V420CommercialTest {
    static int checks=0;
    static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    static void eq(String expected,String actual,String caseName){check(expected.equals(actual),caseName+": expected "+expected+" got "+actual);}
    static void number(String expected,BigDecimal actual,String caseName){check(new BigDecimal(expected).compareTo(actual)==0,caseName+": expected "+expected+" got "+actual);}
    static void seq(CommercialCalculator c,String... keys){for(String key:keys)c.press(key);}
    static void smoke(Model model){
        CommercialCalculator c=new CommercialCalculator(model);
        seq(c,"6","÷","3","×","5","+","2",".","4","-","1","=");
        number("11.4",c.value(),"left to right basic manual "+model);
        check(c.totalRecordedSteps()>=5,"recorded steps");
        c.press("AC");seq(c,"4","8","0","MU","2","5","%");
        number("640",c.value(),"manual MU selling price "+model);
        c.press("MU");number("160",c.value(),"manual MU profit "+model);
        c.press("AC");seq(c,"1","0","0","×","5","%");number("5",c.value(),"percentage "+model);
        c.press("AC");seq(c,"1","0","0","+","5","%");number("105",c.value(),"addition percent "+model);
        c.press("AC");seq(c,"1","0","0","-","2","0","%");number("80",c.value(),"sub percent "+model);
        c.press("AC");seq(c,"3","0","÷","6","0","%");number("50",c.value(),"division percent "+model);
        c.press("AC");seq(c,"1","0","0","0","+","2","0","0","=");number("1200",c.value(),"big entry "+model);
        c.press("AC");seq(c,"1","+","5","=");number("6",c.value(),"manual constant addition first");
        seq(c,"3","=");number("8",c.value(),"manual constant addition second");
        c.press("AC");seq(c,"7","-","6","=");number("1",c.value(),"manual constant subtract first");
        seq(c,"2","=");number("-4",c.value(),"manual constant subtract second");
        c.press("AC");seq(c,"2","×","3","=");number("6",c.value(),"manual constant mult first");
        seq(c,"4","=");number("8",c.value(),"manual constant mult second");
        c.press("AC");seq(c,"1","5","÷","3","=");number("5",c.value(),"manual constant divide first");
        seq(c,"2","1","=");number("7",c.value(),"manual constant divide second");
        c.press("AC");seq(c,"1","2","3","▶");number("12",c.value(),"backspace "+model);
        c.press("AC");seq(c,"1","2","3","+/-");number("-123",c.value(),"sign "+model);
        c.press("AC");seq(c,"4","9","√");number("7",c.value(),"sqrt "+model);
        c.press("AC");seq(c,"9","÷","0","=");check(c.error(),"division zero "+model);
        c.press("C");check(!c.error(),"error clears");
        c.press("AC");seq(c,"9","9","9","9","9","9","9","9","9","9","9","9","+","1","=");
        check(c.error(),"12-digit overflow "+model);
        c.press("AC");seq(c,"2","+","3","=");number("5",c.value(),"after error recovery");
        c.press("AC");seq(c,"8","×","9","=");c.press("M+");number("72",c.memory(),"M+ "+model);
        c.press("MRC");number("72",c.value(),"MRC first "+model);
        c.press("MRC");number("0",c.memory(),"MRC second clears "+model);
        c.press("GT");c.press("GT");c.press("AC");seq(c,"1","+","5","=");number("6",c.value(),"first GT "+model);
        seq(c,"3","+","5","=");number("8",c.value(),"second GT "+model);
        c.press("GT");number("14",c.value(),"grand total "+model);
        c.press("GT");number("0",c.grandTotal(),"GT twice clears "+model);
        c.press("AC");seq(c,"2","+","3","=");
        c.press("▲");number("5",new BigDecimal(c.display().replace(",","")),"final result is review step");
        c.press("C");number("5",c.value(),"C leaves result after review");
        check(c.reviewableSteps().size()==3,"three manual steps including = "+model);
        c.press("▲");check(c.reviewIndex()==2,"review last result step");
        c.press("▲");check(c.reviewIndex()==1,"review second operand step");
        c.press("CORRECT");check(c.correcting(),"correction starts");
        c.correctStep("4","+");number("6",c.value(),"replay corrected total "+model);
        c.press("AC");check(c.reviewableSteps().isEmpty(),"AC clears review "+model);
        c.press("1");c.press("2");c.press("3");c.press("4");c.press("5");c.press("6");c.press("7");
        c.setGrouping(CommercialCalculator.Grouping.INDIAN);
        eq("12,34,567",c.display(),"Indian grouping");
        c.setGrouping(CommercialCalculator.Grouping.B);
        eq("1.234.567",c.display(),"European grouping");
        c.setGrouping(CommercialCalculator.Grouping.C);
        eq("1 234 567",c.display(),"space grouping");
        c.setGrouping(CommercialCalculator.Grouping.A);
        eq("1,234,567",c.display(),"western grouping");
        c.press("DISP");eq("12,34,567",c.display(),"alternate display");
        if(model==Model.DJ_120D){
            c.press("AC");c.setDecimals(2);c.setRounding(CommercialCalculator.Round.CUT);
            seq(c,"5","÷","3","=");eq("1.66",c.display(),"DJ CUT 2");
            c.press("AC");c.setRounding(CommercialCalculator.Round.UP);
            seq(c,"5","÷","3","=");eq("1.67",c.display(),"DJ UP 2");
            c.press("AC");c.setRounding(CommercialCalculator.Round.NEAREST);
            seq(c,"5","÷","3","=");eq("1.67",c.display(),"DJ 5/4 2");
            c.setDecimals(-2);c.press("AC");seq(c,"1","2","3","+","3","2","1","=");
            number("4.44",c.value(),"DJ ADD2 manual");
            c.press("AC");seq(c,"5","+","6","=");c.goTo(1);check(c.reviewIndex()==0,"DJ GO TO");
            c.setDecimals(-1);c.press("AC");seq(c,"1","2","3","000");number("123000",c.value(),"DJ 000");
        }else{
            c.press("AC");seq(c,"1","2","3","000");number("123",c.value(),"MJ has no 000");
            try{c.setDecimals(2);throw new AssertionError("MJ accepted DJ rounding switch");}
            catch(IllegalArgumentException expected){checks++;}
        }
        c.press("AC");for(int i=0;i<170;i++){c.press("1");c.press("+");}
        c.press("1");c.press("=");check(c.totalRecordedSteps()==172,"manual final result is extra step");
        check(c.reviewableSteps().size()==150,"150-step review limit "+model);
        c.press("▲");check(c.reviewIndex()==149,"last reviewable is 150");
    }
    public static void main(String[] args){for(Model m:Model.values())smoke(m);System.out.println("PASS: "+checks+" commercial calculator manual/edge assertions");}
}
