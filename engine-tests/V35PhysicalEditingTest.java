import com.novacalc.app.math.*;
import java.util.Objects;

/** Original fx-991CW MathI template and argument-INS parity regression. */
public final class V35PhysicalEditingTest {
    private static int checks;
    private static void eq(Object wanted,Object got,String label){
        checks++;
        if(!Objects.equals(wanted,got))throw new AssertionError(label+" expected "+wanted+" got "+got);
    }
    private static void okay(boolean result,String label){checks++;if(!result)throw new AssertionError(label);}
    public static void main(String[] args){
        NaturalMathEditor.Edit e=NaturalMathEditor.wrapPreviousInRoot("2+3",3);
        eq("2+sqrt(3)",e.text,"INS wraps preceding numeric argument");
        eq(e.text.length(),e.cursor,"INS caret after newly wrapped root");
        e=NaturalMathEditor.wrapPreviousInRoot("1+(7)/(6)",9);
        eq("1+sqrt((7)/(6))",e.text,"INS captures entire stacked fraction, not denominator");
        e=NaturalMathEditor.wrapPreviousInRoot("sqrt(3)+4",9);
        eq("sqrt(3)+sqrt(4)",e.text,"INS preserves earlier root");
        e=NaturalMathEditor.wrapPreviousInRoot("",0);
        eq("sqrt()",e.text,"INS on empty field creates empty root");
        eq(5,e.cursor,"new root caret is in radicand");
        String mixed="mixed(2,1,3)+5";
        eq(12,NaturalMathEditor.jumpOutsideTemplate(mixed,8,"RIGHT"),"SHIFT RIGHT exits mixed fraction");
        eq(0,NaturalMathEditor.jumpOutsideTemplate(mixed,8,"LEFT"),"SHIFT LEFT exits mixed fraction");
        eq(13,NaturalMathEditor.jumpOutsideTemplate("intg(x^2,0,3)+5",8,"RIGHT"),"SHIFT RIGHT exits integral");
        eq(0,NaturalMathEditor.jumpOutsideTemplate("intg(x^2,0,3)+5",8,"LEFT"),"SHIFT LEFT exits integral");
        eq(12,NaturalMathEditor.jumpOutsideTemplate("sigma(x,1,5)+7",7,"RIGHT"),"SHIFT RIGHT exits summation");
        eq(0,NaturalMathEditor.jumpOutsideTemplate("sigma(x,1,5)+7",7,"LEFT"),"SHIFT LEFT exits summation");
        eq(3,NaturalMathEditor.jumpOutsideTemplate("2+3",3,"RIGHT"),"SHIFT RIGHT outside template keeps caret");
        eq(0,NaturalMathEditor.jumpOutsideTemplate("sqrt(3)+5",0,"LEFT"),"non-multislot root is unaffected");
        okay(MathTemplateTree.parse("sqrt(mixed(2,1,3))").templates().size()>=2,"nested MathIO tree still parsed");
        System.out.println("PASS: "+checks+" v3.5 MathIO INS and template-jump checks");
    }
}
