import com.novacalc.app.math.*;
public class V25SpreadsheetReferenceTest {
 private static int n;
 private static void ok(boolean condition,String message){n++;if(!condition)throw new AssertionError(message);}
 private static void bad(Runnable r){n++;try{r.run();throw new AssertionError("Expected spreadsheet ERROR");}catch(IllegalArgumentException expected){ok(expected.getMessage().contains("ERROR"),"Error marker");}}
 public static void main(String[] args){
  SheetMath s=new SheetMath();
  s.put("B2","=A1+7");s.copy("B2","A2");
  ok(s.get("A2").equals("=?1+7"),"Out-of-range column is ?");
  bad(()->s.evaluate("A2"));
  s.clear();s.put("C2","=B1");s.copy("C2","C1");
  ok(s.get("C1").equals("=B?"),"Out-of-range row is ?");
  bad(()->s.evaluate("C1"));
  s.clear();s.put("B2","=$A$1+1");s.copy("B2","A2");
  ok(s.get("A2").equals("=$A$1+1"),"Absolute references do not move");
  s.put("A1","10");ok(s.evaluate("A2")==11,"Valid absolute result");
  s.clear();s.put("E45","=D44+2");s.copy("E45","E1");
  ok(s.get("E1").equals("=D?+2"),"Too-small row becomes ?");
  bad(()->s.evaluate("E1"));
  System.out.println("PASS: "+n+" CW invalid-reference spreadsheet assertions");
 }
}
