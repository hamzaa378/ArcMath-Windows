package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.*;
/** The old streamed ordinary function kept comma characters inside one
 * child despite matching serialized input. Confirm actual AST semantics. */
public class StreamedArgumentsAudit {
 static int n;
 static void ok(boolean b,String label){n++;if(!b)throw new AssertionError(label);}
 static void compare(MathIOEditingSession s,String source,double expected){
  ok(s.source().equals(source),"source "+s.source()+" != "+source);
  var fromKey=MathIOEvaluator.calculate(s.document(),Expression.Angle.DEG,Map.of(),Map.of(),true,true).value;
  var fromText=Expression.evalPhysical(source,Expression.Angle.DEG,Map.of(),Map.of(),true);
  ok(Math.abs(fromKey.re-expected)<1e-9&&Math.abs(fromKey.re-fromText.re)<1e-9,"streamed result "+source+" "+fromKey);
 }
 static MathIOEditingSession type(String... keys){
  var s=new MathIOEditingSession();
  for(String k:keys)if(k.equals(")"))s.closeTemplate();else s.insert(k);
  return s;
 }
 public static void main(String[] args){
  compare(type("log(","2",",","1","6",")"),"log(2,16)",4);
  compare(type("log(","2",",","log(","2",",","2","5","6",")",")"),"log(2,log(2,256))",3);
  compare(type("log(","2",",","sqrt(","2","5","6",")",")"),"log(2,sqrt(256))",4);
  var s=type("log(","2",",","1","6",")");
  s.placeCaret(6);s.insert("0");compare(s,"log(2,016)",4);
  ok(s.undo(),"undo");compare(s,"log(2,16)",4);
  ok(s.redo(),"redo");compare(s,"log(2,016)",4);
  java.util.Random random=new java.util.Random(42623057);
  for(int i=0;i<2000;i++){
   int base=2+random.nextInt(6),exponent=1+random.nextInt(5);long arg=1;for(int j=0;j<exponent;j++)arg*=base;
   var edit=type("log(",Integer.toString(base),",",Long.toString(arg),")");
   compare(edit,"log("+base+","+arg+")",exponent);
  }
  System.out.println("PASS: "+n+" streamed argument checks");
 }
}
