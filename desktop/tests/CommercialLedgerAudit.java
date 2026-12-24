package com.novacalc.desktop;
import com.novacalc.app.math.CommercialCalculator;
import java.math.BigDecimal;
public final class CommercialLedgerAudit {
 static int count;
 static void ok(boolean b,String label){if(!b)throw new AssertionError(label);count++;}
 static void keys(CommercialCalculator c,String...keys){for(String k:keys)c.press(k);}
 static void eq(BigDecimal x,String y,String label){ok(x.compareTo(new BigDecimal(y))==0,label+" expected "+y+" actual "+x);}
 static void correct(CommercialCalculator c,int row,String number){
   if(c.reviewIndex()>=0)keys(c,"C");keys(c,"▼");for(int i=1;i<row;i++)keys(c,"▼");keys(c,"CORRECT",number,"CORRECT");
 }
 static CommercialCalculator fresh(CommercialCalculator.Model m){return new CommercialCalculator(m);}
 public static void main(String[] args) {
  for(var m:CommercialCalculator.Model.values()){
   var c=fresh(m);
   keys(c,"2","×","3","=","4","=");
   eq(c.value(),"8","initial repeat ×");
   var restored=fresh(m);ok(restored.restoreState(c.saveState()),"new metadata restore");c=restored;
   correct(c,1,"3");
   eq(c.value(),"12","corrected repeated ×");eq(c.grandTotal(),"21","GT corrected repeat ×");
   keys(c,"5","=");eq(c.value(),"15","next literal after correction");
   c=fresh(m);keys(c,"1","+","5","=","3","=");correct(c,2,"4");eq(c.value(),"7","repeat + corrected");eq(c.grandTotal(),"12","repeat + GT");
   c=fresh(m);keys(c,"7","-","6","=","2","=");correct(c,2,"3");eq(c.value(),"-1","repeat - corrected");eq(c.grandTotal(),"3","repeat - GT");
   c=fresh(m);keys(c,"1","5","÷","3","=","2","1","=");correct(c,2,"7");eq(c.value(),"3","repeat ÷ corrected");
   c=fresh(m);keys(c,"2","×","3","=","=","4","=");correct(c,1,"3");eq(c.value(),"12","repeat after bare equals");
   eq(c.grandTotal(),"48","GT repeat after bare equals");
   c=fresh(m);keys(c,"2","+","3","=","GT","GT");correct(c,2,"4");eq(c.value(),"6","edit after GT clear");eq(c.grandTotal(),"0","GT not resurrected");
   c=fresh(m);keys(c,"8","×","9","M+","5","×","6","M-","2","×","3","M+");correct(c,1,"7");eq(c.value(),"6","last M+ still 6");eq(c.memory(),"39","memory correction");
   c=fresh(m);keys(c,"8","×","9","M+","MRC","MRC");correct(c,1,"7");eq(c.value(),"63","M+ review corrected");eq(c.memory(),"0","memory not resurrected");
   c=fresh(m);keys(c,"1","2","M+","÷","2","=","MRC","÷","5","=","MRC","÷","8","=");eq(c.grandTotal(),"9.9","manual memory/GT sequence");correct(c,3,"3");eq(c.value(),"1.5","literal MRC replay preserved");eq(c.grandTotal(),"7.9","GT corrected manual memory sequence");
   System.out.println("PASS "+m+" corrected ledger, repeat operations and cleared registers");
  }
  System.out.println("COMMERCIAL LEDGER "+count+" passed");
 }
}
