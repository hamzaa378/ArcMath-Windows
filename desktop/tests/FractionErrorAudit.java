package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public final class FractionErrorAudit {
 static void run(){
  for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES})test(p+" LineIO zero denominator points to original entered cell, retains Ans",()->{
   var a=fresh(p);a.model().selectInputOutput(2);String exe=p==CalculatorProfile.CW?"EXE":"=";cap(a,"7",exe,"AC","1","a b/c","1","a b/c","0",exe);
   demand(a.model().errorState()!=null&&a.model().fullResult().contains("Math"),"zero denominator must be Math ERROR");
   demand(a.model().answer().re==7,"Ans mutated");
   int zero=a.model().input().lastIndexOf('0'),caret=a.model().errorState().caret();
   demand(caret==zero||caret==zero+1,"wrong physical denominator offset: "+caret+" expected "+zero);
  });
  test("Linear mixed denominator-zero and malformed marker report raw offsets",()->{
   try{Expression.eval("5+1┘1┘0",Expression.Angle.DEG);throw new AssertionError("accepted denominator zero");}
   catch(ExpressionFailureLocation.Math e){demand(e.offset==6,"actual zero offset "+e.offset);}
   try{Expression.eval("5+1┘",Expression.Angle.DEG);throw new AssertionError("accepted incomplete separator");}
   catch(ExpressionFailureLocation.Syntax e){demand(e.offset==3,"actual invalid marker offset "+e.offset);}
  });
  test("Natural mixed zero denominator classified as Math ERROR and retains Ans",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"7","EXE","AC","SHIFT","a b/c","1","RIGHT","1","DOWN","0","EXE");
   demand(a.model().fullResult().contains("Math")&&a.model().answer().re==7,"zero denominator error "+a.model().fullResult());
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(FractionErrorAudit::run);System.out.println("FRACTION ERRORS "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
