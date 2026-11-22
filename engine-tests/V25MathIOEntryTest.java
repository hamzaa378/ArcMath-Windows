import com.novacalc.app.math.*;
import java.util.Collections;
public class V25MathIOEntryTest {
 private static int checks=0;
 private static void ok(boolean p,String text){checks++;if(!p)throw new AssertionError(text);}
 private static void approx(double a,double b,String text){ok(Double.isFinite(a)&&Math.abs(a-b)<1e-5,text+" got="+a);}
 private static double calc(String text){return Expression.eval(text,Expression.Angle.RAD).re;}
 public static void main(String[] a){
  NaturalMathEditor.Edit p=NaturalMathEditor.power("",0);
  ok(p.text.equals("()^()"),"Blank-base power must create base and exponent slots");
  ok(p.cursor==1,"Cursor must begin inside empty base");
  NaturalMathLayout.Plan plan=NaturalMathLayout.layout(p.text,p.cursor,24f);
  ok(plan.containsCaret(),"Power template must show cursor");
  ok(plan.width>0&&plan.bottom>plan.top,"Power template must have visible geometry");
  ok(plan.glyphs.stream().anyMatch(g->g.text.contains("□")),"Blank base/exponent placeholders visible");
  approx(calc("(2)^(3)"),8,"Power template evaluation");
  approx(calc("intg(x^2,0,3)"),9,"Numerical integral in-expression");
  approx(calc("diff(x^3,2)"),12,"Derivative in-expression");
  approx(calc("sigma(x^2,1,5)"),55,"Summation in-expression");
  for(String t:new String[]{"intg(x^2,0,3)","diff(x^3,2)","sigma(x^2,1,5)"}){
   NaturalMathLayout.Plan l=NaturalMathLayout.layout(t,Math.min(7,t.length()),24);
   ok(l.glyphs.size()>1,"Calculus layout uses graphical elements: "+t);
  }
  System.out.println("PASS: "+checks+" v2.5 blank-power and calculus MathIO checks");
 }
}
