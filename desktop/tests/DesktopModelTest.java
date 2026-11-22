import com.novacalc.desktop.DesktopModel;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.LcdTextViewport;
import java.util.Arrays;

public final class DesktopModelTest {
    private static int assertions=0;
    private static void ok(boolean condition,String description){assertions++;if(!condition)throw new AssertionError(description);}
    private static void near(double expected,double actual,double eps){ok(Math.abs(expected-actual)<eps,"Expected "+expected+", got "+actual);}
    public static void main(String[] args){
        DesktopModel model=new DesktopModel();
        ok(model.modes().length==8,"8 ES modes");
        ok(Arrays.asList(model.modes()).contains("BASE-N"),"ES base N exists");
        model.press("2");model.press("+");model.press("3");model.press("×");model.press("4");model.press("=");
        near(14,model.answer().re,1e-12);
        ok("2+3*4".equals(model.input()),"infix preserved");
        ok(model.result().equals("14"),"result format");
        model.press("+");model.press("1");model.press("=");near(15,model.answer().re,1e-12);
        model.press("4");model.press("=");near(4,model.answer().re,1e-12);
        model.press("AC");model.press("sin");model.press("3");model.press("0");model.press(")");model.press("=");
        near(0.5,model.answer().re,1e-10);
        model.setAngle(Expression.Angle.RAD);model.setInput("sin(π/2)");model.evaluate();near(1.0,model.answer().re,1e-10);
        model.setAngle(Expression.Angle.DEG);
        model.setInput("5nPr3");model.evaluate();near(60,model.answer().re,1e-10);
        model.setInput("5nCr3");model.evaluate();near(10,model.answer().re,1e-10);
        model.setInput("10/3");model.setFormat(DisplayFormat.Mode.FIX,9);model.evaluate();
        ok("3.333333333".equals(model.result()),"FIX9 readable (v4.18.3 hardware cap)");
        String longValue="1234567890.123456789012345678901234567890";
        LcdTextViewport.Page first=LcdTextViewport.page(longValue,10,2,0);
        StringBuilder recovered=new StringBuilder();
        for(int page=0;page<first.pages;page++){
            LcdTextViewport.Page chunk=LcdTextViewport.page(longValue,10,2,page);
            for(String line:chunk.lines)recovered.append(line);
        }
        ok(recovered.toString().equals(longValue),"no lost LCD digits");
        model.switchProfile(DesktopModel.Profile.CW);ok(model.modes().length==13,"13 CW apps");
        model.selectMode("Complex");ok(model.supportsScalarEntry(),"CW complex");
        model.setInput("3+4i");model.evaluate();near(3,model.answer().re,1e-10);near(4,model.answer().im,1e-10);
        model.selectMode("Distribution");ok(!model.supportsScalarEntry(),"unsupported workflows marked unported");
        model.setInput("2+2");model.evaluate();ok(model.status().startsWith("Use the in-window editor"),"distribution routed to in-window editor");
        model.selectMode("Calculate");model.setInput("2+2");model.evaluate();near(4,model.answer().re,1e-12);
        model.press("SHIFT");model.press("AC");ok(!model.isPowered(),"off");
        model.press("5");ok(model.input().equals("2+2"),"off ignores keys");
        model.press("ON");ok(model.isPowered(),"on resumes");
        model.setInput("12");model.press("LEFT");model.press("3");ok(model.input().equals("132"),"caret insert");
        model.press("DEL");ok(model.input().equals("12"),"caret delete");
        model.switchProfile(DesktopModel.Profile.ES);
        model.press("5");model.press("SHIFT");model.press("×");model.press("2");model.press("=");
        near(20,model.answer().re,1e-12);
        ok(model.format().mode()==DisplayFormat.Mode.FIX,"format survives profile switch");
        System.out.println("PASS: "+assertions+" v4.21 shared state, AST, profile, LCD and key assertions");
    }
}
