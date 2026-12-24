package com.novacalc.desktop;
import com.novacalc.app.math.CommercialCalculator;
import java.math.BigDecimal;
public final class CommercialCorrectionFocusAudit {
 static int checks;
 static void ok(boolean b,String label){if(!b)throw new AssertionError(label);checks++;}
 static void keys(CommercialCalculator c,String...keys){for(String k:keys)c.press(k);}
 public static void main(String[] args){
  for(var m:CommercialCalculator.Model.values()){
   var c=new CommercialCalculator(m);
   keys(c,"2","0","+","1","0","-","5","×","2","÷","5","=");
   ok(c.value().compareTo(BigDecimal.TEN)==0,"manual original result");
   keys(c,"▼","CORRECT");ok(c.correcting()&&c.correctionFocus()==CommercialCalculator.CorrectionFocus.NONE,"CRT and no flashing before arrow");
   keys(c,"▼");ok(c.reviewIndex()==0&&c.correctionFocus()==CommercialCalculator.CorrectionFocus.VALUE,"value focus");
   keys(c,"▼");ok(c.reviewIndex()==0&&c.correctionFocus()==CommercialCalculator.CorrectionFocus.COMMAND,"command focus");
   ok(c.indicator().contains("+")&&!c.indicator(false).contains("+")&&c.indicator(false).contains("CRT"),"only command disappears");
   keys(c,"-","CORRECT","▼","CORRECT","5","-","CORRECT","▼","▼","CORRECT","3","÷","CORRECT");
   ok(!c.correcting()&&c.correctionFocus()==CommercialCalculator.CorrectionFocus.NONE,"CRT exits");
   ok(c.value().compareTo(new BigDecimal("6"))==0,"manual corrected result");
   ok(c.grandTotal().compareTo(new BigDecimal("6"))==0,"corrected GT");
   keys(c,"▼","▼","CORRECT");ok(!c.correcting(),"result read-only");
   System.out.println("PASS "+m+" original chained correction, field focus and calculated output");
  }
  System.out.println("CORRECTION FOCUS "+checks+" passed");
 }
}
