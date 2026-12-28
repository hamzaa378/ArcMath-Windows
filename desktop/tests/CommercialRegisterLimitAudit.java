package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.BigDecimal;
import java.util.*;
import java.io.*;
/** Manufacturer general calculator FAQ documents E for memory/GT overflow.
 * Original register contents after overflow are unmeasured; preserve prior
 * valid register as a deliberate conservative software policy. */
public class CommercialRegisterLimitAudit {
 static int count;
 static void ok(boolean b,String label){count++;if(!b)throw new AssertionError(label);}
 static void keys(CommercialCalculator c,String... k){for(String x:k)c.press(x);}
 static void number(CommercialCalculator c,String n){for(char k:n.toCharArray())c.press(String.valueOf(k));}
 static void maximum(CommercialCalculator c){number(c,"999999999999");}
 static void exact(BigDecimal a,String b,String what){ok(a.compareTo(new BigDecimal(b))==0,what+" got "+a);}
 public static void main(String[] args)throws Exception{
  for(var model:CommercialCalculator.Model.values()){
   var c=new CommercialCalculator(model);maximum(c);keys(c,"M+","AC","1","M+");
   ok(c.error()&&c.indicator().equals("E"),model+" independent memory overflow now");
   exact(c.memory(),"999999999999","last valid memory preserved");ok(c.reviewableSteps().isEmpty(),"error clears review");
   keys(c,"AC","MRC");exact(c.value(),"999999999999","recover memory");keys(c,"MRC");exact(c.memory(),"0","double recall clears");
   c=new CommercialCalculator(model);maximum(c);keys(c,"=","AC","1","=");
   ok(c.error()&&c.indicator().equals("E"),model+" grand total overflow now");
   exact(c.grandTotal(),"999999999999","last valid GT preserved");
   keys(c,"AC","GT");exact(c.value(),"999999999999","recover GT");keys(c,"GT");exact(c.grandTotal(),"0","double GT clears");
   c=new CommercialCalculator(model);maximum(c);keys(c,"=","AC","0","=","▼","CORRECT","1","CORRECT");
   ok(c.error(),model+" correcting GT overflow");exact(c.grandTotal(),"999999999999","correction overflow retained GT");ok(!c.canReview(),"failed correction invalidates review");
   c=new CommercialCalculator(model);maximum(c);keys(c,"M+","AC","0","M+","▼","CORRECT","1","CORRECT");
   ok(c.error(),model+" correcting memory overflow");exact(c.memory(),"999999999999","correction overflow retained memory");
  }
  var dj=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
  ok(dj.rounding()==CommercialCalculator.Round.F&&dj.decimalPlaces()==2,"concrete default mechanical decimal detent");
  dj.setRounding(CommercialCalculator.Round.CUT);dj.setDecimals(3);keys(dj,"5","÷","3","=");exact(dj.value(),"1.666","CUT 3");
  keys(dj,"M+");dj.resetRearMemoryButton();ok(dj.rounding()==CommercialCalculator.Round.CUT&&dj.decimalPlaces()==3,"rear memory button moved mechanical selector");
  exact(dj.memory(),"0","rear clear M");exact(dj.grandTotal(),"0","rear clear GT");keys(dj,"5","÷","3","=");exact(dj.value(),"1.666","detent applied after rear clear");
  Properties old=new Properties();old.load(new ByteArrayInputStream(Base64.getDecoder().decode(dj.saveState())));
  old.setProperty("decimalPlaces","-1");old.setProperty("rounding","NEAREST");ByteArrayOutputStream out=new ByteArrayOutputStream();old.store(out,"legacy");
  var migrated=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
  ok(migrated.restoreState(Base64.getEncoder().encodeToString(out.toByteArray())),"legacy snapshot");
  ok(migrated.rounding()==CommercialCalculator.Round.F&&migrated.decimalPlaces()==2,"legacy effective floating migrated to real F switch");
  System.out.println("COMMERCIAL REGISTER "+count+" passed");
 }
}
