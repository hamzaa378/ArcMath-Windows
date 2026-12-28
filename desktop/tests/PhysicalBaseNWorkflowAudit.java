package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalBaseNWorkflowAudit {
 static void digits(SwingLauncher a,String s){for(char c:s.toCharArray())cap(a,String.valueOf(c));}
 static void prefix(SwingLauncher a,int row){cap(a,"CATALOG");a.pressKey("LCD_MENU_PICK:1");a.pressKey("LCD_MENU_PICK:"+row);}
 static void variable(SwingLauncher a,int row,int action){cap(a,"VARIABLE");a.pressKey("LCD_MENU_PICK:"+row);a.pressKey("LCD_MENU_PICK:"+action);}
 static void answer(SwingLauncher a,int expected){demand(a.model().answer().re==expected,"expected "+expected+" got "+a.model().answer().re);}
 static void run(Path shots){
  test("CW manual literal prefixes, no closing parenthesis; decimal 36 and binary conversion",()->{
   var a=ModeInputOutputAudit.cw("Base-N");
   for(int i=0;i<4;i++){prefix(a,i);digits(a,"10");if(i<3)cap(a,"+");}
   cap(a,"EXE");answer(a,36);paintNamed(a,shots,"CW-base-prefix");
   cap(a,"FORMAT","FORMAT");paintNamed(a,shots,"CW-base-binary");
  });
  test("CW variable A recalled distinctly from hexadecimal digit A; result Store and exact range",()->{
   var a=ModeInputOutputAudit.cw("Base-N");
   cap(a,"7","EXE");variable(a,0,0);demand(a.model().variable("a").re==7,"Store A");
   cap(a,"AC","FORMAT");variable(a,0,0);cap(a,"+","SHIFT","4","EXE");answer(a,17);
   paintNamed(a,shots,"CW-base-variable");
   a.model().storeVariable("A",Complex.physicalDecimal(new java.math.BigDecimal("7.0000000000000000000001"),false));
   cap(a,"AC");variable(a,0,0);cap(a,"EXE");answer(a,17);
  });
  test("ES 16-bit narrow boundaries and mixed radix reject excess without truncation",()->{
   for(String expr:new String[]{"d:32768","h:FFFF","d:40000","ANS"})try{
      BaseNPhysical.evaluate(expr,BaseNMath.Base.BIN,false,40000);throw new AssertionError("accepted "+expr);
   }catch(ArithmeticException expected){}
   demand(BaseNPhysical.evaluate("d:32767",BaseNMath.Base.BIN,false)==32767,"max");
   demand(BaseNPhysical.evaluate("h:FFFF8000",BaseNMath.Base.BIN,false)==-32768,"min");
   var a=ModeInputOutputAudit.es(3);cap(a,"1","5","×","3","7","=","xʸ","log");answer(a,555);
   paintNamed(a,shots,"ES-base-binary");cap(a,"ln");paintNamed(a,shots,"ES-base-octal");
  });
  test("ES RCL, STO, ALPHA variable distinct from hex and M+",()->{
   var a=ModeInputOutputAudit.es(3);cap(a,"7","SHIFT","RCL","(-)");demand(a.model().variable("a").re==7,"ES STO");
   cap(a,"AC","xʸ","ALPHA","(-)","+","(-)","=");answer(a,17);
   cap(a,"AC","RCL","(-)");answer(a,7);cap(a,"M+");demand(a.model().variable("m").re==7,"memory plus");
   cap(a,"AC","ALPHA","M+","+","1","=");answer(a,8);
  });
  test("Both Base-N profiles cursor, prefix atom, replay with calculation radix",()->{
   for(boolean cw:new boolean[]{true,false}){
    BaseNCalculator b=new BaseNCalculator(cw);b.insert("1");b.insert("3");b.move(-1);b.insert("2");
    demand(b.execute()==123,"insertion at cursor");b.insert("+");b.insert("1");demand(b.execute()==124,"result continuation");
    demand(b.replay(-1)&&b.value()==123,"prior");demand(b.replay(1)&&b.value()==124,"newer");demand(b.replay(-1)&&b.value()==123,"prior again");
    b.move(-1);b.backspace();b.insert("4");demand(b.execute()==124,"replay edit");
    b.clear();b.insert("d:");b.insert("9");b.move(-1);b.backspace();demand(b.expression().equals("9"),"prefix atom deletion");
   }
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));
  System.out.println("BASE N WORKFLOW "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
