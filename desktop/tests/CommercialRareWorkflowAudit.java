package com.novacalc.desktop;
import com.novacalc.app.math.CommercialCalculator;
import java.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
public class CommercialRareWorkflowAudit {
 static void keys(CommercialCalculator c,String... ks){for(String k:ks)c.press(k);}
 static void digits(CommercialCalculator c,String s){for(char ch:s.toCharArray())keys(c,String.valueOf(ch));}
 static void eq(CommercialCalculator c,String want){demand(!c.error()&&c.value().compareTo(new BigDecimal(want))==0,"want "+want+" got "+c.value()+" error "+c.errorMessage());}
 static int digitsShown(CommercialCalculator c){return c.display().replaceAll("[^0-9]","").length();}
 static void run(Path shots){
  test("DJ manual digit correction and subtotal finalization without stale constant",()->{
   for(var m:CommercialCalculator.Model.values()){
    var c=new CommercialCalculator(m);keys(c,"5","+","7","7","▶","=");eq(c,"12");
    keys(c,"AC","5","+","7","+","=");eq(c,"12");
    demand(c.totalRecordedSteps()==3,"spurious extra zero step: "+c.totalRecordedSteps());
    keys(c,"AC","1","+","3","=","5","+","7","+","=");eq(c,"12");
    var tape=c.reviewableSteps();demand(tape.get(tape.size()-1).result.equals("12"),"review final result");
   }
  });
  test("Pending arithmetic square root preserves other operand and command",()->{
   for(var m:CommercialCalculator.Model.values()){
    var c=new CommercialCalculator(m);keys(c,"2","+","9","√","=");eq(c,"5");
    keys(c,"AC","6","×","9","√","=");eq(c,"18");
    keys(c,"AC","9","√","×","5","=");eq(c,"15");
    keys(c,"AC","4","+","9","√","+","2","=");eq(c,"9");
   }
  });
  test("DJ fixed decimal switch never shows more than twelve digits",()->{
   var c=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
   for(var round:new CommercialCalculator.Round[]{CommercialCalculator.Round.CUT,CommercialCalculator.Round.UP,CommercialCalculator.Round.NEAREST}){
    for(int places=0;places<=4;places++){
     c.resetRearMemoryButton();c.setRounding(round);c.setDecimals(places);
     digits(c,"123456789012");keys(c,"=");eq(c,"123456789012");
     demand(digitsShown(c)<=12,"LCD "+round+" "+places+" "+c.display());
     for(int frac=0;frac<=4;frac++){keys(c,"AC","GT","GT");digits(c,"12345678901");keys(c,"+","0",".");digits(c,"1234".substring(0,frac));keys(c,"=");
      demand(!c.error()&&digitsShown(c)<=12,"width on fractional result "+c.display());}
    }
   }
  });
  test("Both commercial screens enforce physical display width near positive and negative carry",()->{
   for(var m:CommercialCalculator.Model.values()){
    var c=new CommercialCalculator(m);digits(c,"999999999999");keys(c,"+","0",".","5","=");
    demand(c.error()||digitsShown(c)<=12,"overwide "+c.display());
    c.resetRearMemoryButton();digits(c,"999999999999");keys(c,"+/-","-","0",".","5","=");
    demand(c.error()||digitsShown(c)<=12,"negative overwide "+c.display());
   }
  });
  test("Long small-value sequence retains bounded exact memory across restart",()->{
   for(var m:CommercialCalculator.Model.values()){
    var c=new CommercialCalculator(m);keys(c,"1","÷");digits(c,"999999999999");keys(c,"=");
    for(int i=0;i<35;i++)keys(c,"=");
    var before=c.value();var total=c.grandTotal();keys(c,"M+");var memory=c.memory();
    var restored=new CommercialCalculator(m);
    demand(restored.restoreState(c.saveState()),"failed to restore tiny nonzero decimal result");
    demand(restored.value().compareTo(before)==0&&restored.memory().compareTo(memory)==0&&restored.grandTotal().compareTo(total)==0,"hidden decimal memory lost");
    demand(digitsShown(restored)<=12,"display width after restore");
   }
  });
  test("Original 5/3 rounding examples and 12-digit display",()->{
   var c=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
   var rounds=new CommercialCalculator.Round[]{CommercialCalculator.Round.F,CommercialCalculator.Round.CUT,CommercialCalculator.Round.UP,CommercialCalculator.Round.NEAREST};
   String[] expected={"1.66666666666","1.66","1.67","1.67"};
   for(int i=0;i<rounds.length;i++){c.resetRearMemoryButton();c.setRounding(rounds[i]);c.setDecimals(2);keys(c,"5","÷","3","=");equalsText(expected[i],c.display());}
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(()->run(null));System.out.println("COMMERCIAL RARE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
