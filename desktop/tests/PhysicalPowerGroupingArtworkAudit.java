package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
/** MathI serialized base slot parentheses cannot hide actual grouping. */
public final class PhysicalPowerGroupingArtworkAudit{
 static String flat(String src){StringBuilder s=new StringBuilder();for(var g:NaturalMathLayout.layoutResult(src,24).glyphs)s.append(g.text);return s.toString();}
 static void group(String src){String view=flat(src);demand(view.contains("(")&&view.contains(")"),src+" visually ungrouped: "+view);}
 static void run(Path shots){
  test("Compound and negative MathI powers keep the grouping parentheses",()->{
   for(String s:new String[]{"(1-i)^(-1)","(-2)^(2)","(2+3)^(4)","(2*3)^(4)","(2π)^(3)"})group(s);
  });
  test("Simple and blank base templates do not acquire artificial parentheses",()->{
   for(String s:new String[]{"()^()","(2)^(3)","(A)^(2)","(Ans)^(2)","(sqrt(2))^(3)"})demand(!flat(s).contains("("),s+" visually artificial parentheses: "+flat(s));
  });
  test("ES reciprocal manual expression and CW negative-base power actual LCD",()->{
   var a=ModeInputOutputAudit.es(1);a.model().setInput("(1-i)^(-1)");a.model().evaluate();group(a.model().input());paintNamed(a,shots,"ES-complex-reciprocal-grouped");
   var b=fresh(CalculatorProfile.CW);b.model().setInput("(-2)^(2)");b.model().evaluate();group(b.model().input());paintNamed(b,shots,"CW-negative-base-grouped");
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;SwingUtilities.invokeAndWait(()->run(shots));System.out.println("POWER GROUPING ART "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
