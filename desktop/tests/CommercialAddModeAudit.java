package com.novacalc.desktop;
import com.novacalc.app.math.CommercialCalculator;
import java.math.*;
public final class CommercialAddModeAudit {
 static int checks;
 static void keys(CommercialCalculator c,String... k){for(String s:k)c.press(s);}
 static void num(CommercialCalculator c,String result){checks++;if(c.value().compareTo(new BigDecimal(result))!=0)throw new AssertionError("expected "+result+" actual "+c.value());}
 static void check(boolean x,String label){checks++;if(!x)throw new AssertionError(label);}
 public static void main(String[] args){
   var c=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
   c.setRounding(CommercialCalculator.Round.CUT);c.setDecimals(-2);
   // Original DJ-120D manual, ADD2 example, intermediate displays and result.
   keys(c,"1","2","3","+");num(c,"1.23");
   keys(c,"3","2","1","-");num(c,"4.44");
   keys(c,"1","1","1","+");num(c,"3.33");
   keys(c,"2",".","=");num(c,"5.33");
   check(c.display().equals("5.33"),"ADD2 exact display");
   // Manufacturer general ADD2 rule: multiplication/division unaffected.
   keys(c,"AC","2","5","0","×","2","=");num(c,"500");check(c.display().equals("500."),"floating product");
   keys(c,"AC","2","5","0","÷","2","=");num(c,"125");
   keys(c,"AC","1","÷","8","=");num(c,"0.125");check(c.display().equals("0.125"),"ADD2 division does not truncate to cents");
   keys(c,"AC","2","5","0","×","2","=","3","=");num(c,"750");
   keys(c,"AC","2","5","0","×","2","=","▼","CORRECT","1","0","0","CORRECT");num(c,"200");
   keys(c,"AC","1","0","0","0","+","5","%");num(c,"10.5");
   System.out.println("COMMERCIAL ADD2 "+checks+" passed");
 }
}
