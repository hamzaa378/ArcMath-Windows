package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.*;
/** Independent Java integer/long reference; software semantics, not a physical-device trace. */
public class PhysicalBaseNPropertyOracle {
 static int checks;
 static int signed(long x,boolean narrow){return narrow?(short)x:(int)x;}
 static String token(int n,BaseNMath.Base base,boolean narrow){
  return base==BaseNMath.Base.DEC?Integer.toString(n):Long.toString(narrow?n&0xffffL:n&0xffffffffL,base.radix);
 }
 static void expect(String src,BaseNMath.Base base,boolean cw,long expected,boolean valid,Map<String,Complex> vars){
  checks++;int got;
  try{got=BaseNPhysical.evaluate(src,base,cw,null,vars);}
  catch(ArithmeticException ex){if(valid)throw new AssertionError(src+" unexpected error",ex);return;}
  if(!valid||got!=expected)throw new AssertionError(src+" expected "+(valid?expected:"overflow")+" got "+got);
 }
 public static void main(String[] args){
  Random r=new Random(42623141L);
  for(boolean cw:new boolean[]{true,false})for(var base:BaseNMath.Base.values()){
   boolean narrow=!cw&&base==BaseNMath.Base.BIN;long min=narrow?Short.MIN_VALUE:Integer.MIN_VALUE,max=narrow?Short.MAX_VALUE:Integer.MAX_VALUE;
   for(int i=0;i<350;i++){
    int a=signed(r.nextInt(),narrow),b=signed(r.nextInt(),narrow),c=signed(r.nextInt(),narrow);
    // Use a narrow decimal literal or independent variable token in arbitrary current radix.
    Map<String,Complex> vars=Map.of("a",Complex.real(a),"b",Complex.real(b));
    String x=token(a,base,narrow),y=token(b,base,narrow),z=token(c,base,narrow);
    expect("@A AND ("+y+")",base,cw,a&b,true,vars);
    expect("@A OR @B",base,cw,a|b,true,vars);
    expect("NOT("+x+")",base,cw,signed(~a,narrow),true,vars);
    expect("NEG("+y+")",base,cw,signed(-(long)b,narrow),true,vars);
    expect("("+x+") XNOR ("+z+")",base,cw,signed(~(a^c),narrow),true,vars);
    expect("@A OR @B XOR ("+z+")",base,cw,(a|b)^c,true,vars);
    expect("@A XNOR @B OR ("+z+")",base,cw,signed(~(a^b),narrow)|c,true,vars);
    expect("@A OR @B AND ("+z+")",base,cw,a|(b&c),true,vars);
    long diff=(long)a-b,prod=(long)a*b;
    expect("@A-@B",base,cw,diff,diff>=min&&diff<=max,vars);
    expect("@A*@B",base,cw,prod,prod>=min&&prod<=max,vars);
    long divide=b==0?0:(long)a/b;
    expect("@A/@B",base,cw,divide,b!=0&&divide>=min&&divide<=max,vars);
    // Mixed explicit decimal operand retains the value in any display radix.
    if(a>=0)expect("D:"+a,base,cw,a,true,vars);
   }
  }
  System.out.println("BASE N ORACLE "+checks+" independent integer checks PASS");
 }
}
