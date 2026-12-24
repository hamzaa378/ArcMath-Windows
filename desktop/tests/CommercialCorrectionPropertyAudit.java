package com.novacalc.desktop;
import com.novacalc.app.math.CommercialCalculator;
import java.math.*;
import java.util.Random;
/** Deterministic independent arithmetic checks around original DJ/MJ constant
 * calculation examples. Tape corrections are ArcMath consistency checks,
 * not claims about unobserved firmware implementation details. */
public final class CommercialCorrectionPropertyAudit {
 static int checks;
 static MathContext MC=new MathContext(28,RoundingMode.HALF_UP);
 static void keys(CommercialCalculator c,String...keys){for(String k:keys)c.press(k);}
 static void input(CommercialCalculator c,int n){for(char ch:Integer.toString(n).toCharArray())c.press(String.valueOf(ch));}
 static BigDecimal math(int a,int b,String op){
    BigDecimal x=new BigDecimal(a),y=new BigDecimal(b);
    return switch(op){case "+"->x.add(y);case "-"->x.subtract(y);case "×"->x.multiply(y);case "÷"->x.divide(y,MC);default->throw new IllegalArgumentException();};
 }
 static BigDecimal repeated(int a,int b,int next,String op){return "×".equals(op)?math(a,next,op):math(next,b,op);}
 static BigDecimal total(int a,int b,int[] repeats,String op){
   BigDecimal t=math(a,b,op);for(int n:repeats)t=t.add(repeated(a,b,n,op),MC);return t;
 }
 static void equal(BigDecimal expected,BigDecimal observed,String label){
   checks++;if(expected.subtract(observed).abs().compareTo(new BigDecimal("0.000000001").multiply(expected.abs().max(BigDecimal.ONE)))>0)
     throw new AssertionError(label+" expected "+expected+" got "+observed);
 }
 static void verify(CommercialCalculator c,int a,int b,int[] repeat,String op){
   if(c.error())throw new AssertionError("unexpected "+c.errorMessage());
   equal(repeated(a,b,repeat[repeat.length-1],op),c.value(),"final");
   equal(total(a,b,repeat,op),c.grandTotal(),"GT");
 }
 static void correct(CommercialCalculator c,int zeroBased,int value){
   if(c.reviewIndex()>=0)keys(c,"C");
   for(int i=0;i<=zeroBased;i++)keys(c,"▼");
   if(c.reviewIndex()!=zeroBased)throw new AssertionError("wrong step "+c.reviewIndex());
   keys(c,"CORRECT");input(c,value);keys(c,"CORRECT");
 }
 public static void main(String[] args){
   Random r=new Random(42622024L);
   int cases=0;
   for(var m:CommercialCalculator.Model.values())for(String op:new String[]{"+","-","×","÷"})for(int k=0;k<40;k++){
     int a=1+r.nextInt(90),b=1+r.nextInt(9),repeats[]={1+r.nextInt(90),1+r.nextInt(90),1+r.nextInt(90)};
     var c=new CommercialCalculator(m);
     input(c,a);keys(c,op);input(c,b);keys(c,"=");
     for(int n:repeats){input(c,n);keys(c,"=");}
     verify(c,a,b,repeats,op);
     var restored=new CommercialCalculator(m);if(!restored.restoreState(c.saveState()))throw new AssertionError("state restore");
     c=restored;verify(c,a,b,repeats,op);
     a=1+r.nextInt(90);correct(c,0,a);verify(c,a,b,repeats,op);
     b=1+r.nextInt(9);correct(c,1,b);verify(c,a,b,repeats,op);
     repeats[1]=1+r.nextInt(90);correct(c,5,repeats[1]);verify(c,a,b,repeats,op);
     int next=1+r.nextInt(90);
     if(c.reviewIndex()>=0)keys(c,"C");input(c,next);keys(c,"=");
     equal(repeated(a,b,next,op),c.value(),"next constant");
     equal(total(a,b,repeats,op).add(repeated(a,b,next,op),MC),c.grandTotal(),"next GT");
     cases++;
   }
   System.out.println("COMMERCIAL CORRECTION PROPERTY "+cases+" sequences, "+checks+" independent numeric comparisons, seed 42622024");
 }
}
