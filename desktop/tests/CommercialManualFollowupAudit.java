package com.novacalc.desktop;
import com.novacalc.app.math.CommercialCalculator;
import java.math.BigDecimal;
public final class CommercialManualFollowupAudit {
 static int count;
 static void ok(boolean value,String label){if(!value)throw new AssertionError(label);count++;}
 static void keys(CommercialCalculator c,String...keys){for(String k:keys)c.press(k);}
 static void val(CommercialCalculator c,String want){ok(c.value().compareTo(new BigDecimal(want))==0,c.model()+" expected "+want+" actual "+c.value());}
 public static void main(String[] args){
  for(var m:CommercialCalculator.Model.values()){
   var c=new CommercialCalculator(m);
   // Exact examples in original DJ and MJ guides.
   keys(c,"AC","6","÷","3","×","5","+","2",".","4","-","1","=");val(c,"11.4");
   keys(c,"AC","1","+","5","=");val(c,"6");keys(c,"3","=");val(c,"8");
   keys(c,"AC","7","-","6","=");val(c,"1");keys(c,"2","=");val(c,"-4");
   keys(c,"AC","2","×","3","=");val(c,"6");keys(c,"4","=");val(c,"8");
   keys(c,"AC","1","5","÷","3","=");val(c,"5");keys(c,"2","1","=");val(c,"7");
   keys(c,"AC","1","0","0","×","5","%");val(c,"5");keys(c,"AC","3","0","÷","6","0","%");val(c,"50");
   keys(c,"AC","4","8","0","MU","2","5","%");val(c,"640");keys(c,"=");val(c,"160");
   c.resetRearMemoryButton();
   keys(c,"8","×","9","M+","5","×","6","M-","2","×","3","M+","MRC");val(c,"48");
   keys(c,"AC","5","+","MRC","=");val(c,"53");
   c.resetRearMemoryButton();
   keys(c,"5","×","6","=","2","×","8","=","GT");val(c,"46");
   keys(c,"AC","4","+","GT","=");val(c,"50");
   c.resetRearMemoryButton();
   keys(c,"AC","1",".","2","0");
   ok(c.display().equals("1.20"),m+" typed zeros retained");
   keys(c,"AC","2","=");ok(c.display().equals("2."),m+" final integer decimal indicator");
   keys(c,"AC","9","9","9","9","9","9","9","9","9","9","9","9","+","1","=");
   ok(c.error()&&c.display().equals("1.")&&c.indicator().equals("E"),m+" exact overflow LCD");
   ok(!c.canReview()&&c.reviewableSteps().isEmpty(),m+" error invalidates review");
   keys(c,"AC","1");for(int i=0;i<148;i++)keys(c,"+","1");keys(c,"=");
   ok(c.totalRecordedSteps()==150&&c.canReview(),m+" 150 steps reviewable");
   keys(c,"+","1","=");ok(c.totalRecordedSteps()>150,m+" over capacity");
   ok(c.canReview()==(m==CommercialCalculator.Model.DJ_120D),m+" variant-specific capacity");
   // An arithmetic error while correcting invalidates the entire review.
   keys(c,"AC","8","÷","2","=","▼","▼","CORRECT","0","CORRECT");
   ok(c.error()&&!c.canReview()&&c.totalRecordedSteps()==0,m+" correction by zero clears tape");
   keys(c,"AC","8","÷","2","=","▼","▼","CORRECT","4","CORRECT");
   val(c,"2");ok(c.canReview(),m+" valid correction");
   System.out.println("PASS "+m+" original manual examples and edge cases");
  }
  System.out.println("COMMERCIAL FOLLOWUP "+count+" passed");
 }
}
