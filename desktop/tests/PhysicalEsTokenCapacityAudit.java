package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** ES manual says 99 bytes per calculation and approximately 200 bytes
 * newest replay data; software uses canonical one-command units, not UTF-8. */
public final class PhysicalEsTokenCapacityAudit {
 static void run(Path shots){
  test("ES formula replay uses estimated calculator tokens, not Java UTF-8 characters",()->{
   var a=fresh(CalculatorProfile.ES);
   for(int i=0;i<34;i++){a.model().setInput("sin(0)+"+(i%9+1));a.model().evaluate();demand(a.model().errorState()==null,"sin replay calculation");}
   int count=1;
   while(a.model().replayPrevious()){cap(a,"UP");count++;}
   demand(count==33,"expected 33 estimated six-byte pairs; got "+count);
   demand(a.model().answer().re==7,"history navigation changed Ans");
  });
  test("ES Base-N 99-byte budget rejects excess without losing draft",()->{
   var a=ModeInputOutputAudit.es(3);
   for(int i=0;i<49;i++)cap(a,"1","+");cap(a,"1");
   var v=a.hardwareSession().view();
   demand(v.lines[0].replace("│","").replace("■","").length()==99,"99 key units "+v.lines[0]);
   cap(a,"2");v=a.hardwareSession().view();
   demand(v.lines[0].replace("│","").replace("■","").length()==99&&!v.footer.equals("base-error"),"failed key mutated draft");
   demand(v.lines[0].contains("■"),"limit cursor missing");paintNamed(a,shots,"ES-base-99-byte-cursor");
   cap(a,"=");demand(a.model().answer().re==50,"legal 99-byte calculation not executable");
  });
  test("ES Base-N logic operators/prefixes count as single keys and preserve recent replay",()->{
   BaseNCalculator b=new BaseNCalculator(false);
   for(int i=0;i<30;i++){b.clearEntry();b.insert("1");b.insert(" AND ");b.insert("1");demand(b.execute()==1,"logical value");}
   demand(b.historySize()==25,"expected 25 estimated eight-byte entries, got "+b.historySize());
   b.clearEntry();for(int i=0;i<49;i++){b.insert("1");b.insert(" AND ");}b.insert("1");
   String expr=b.expression();b.insert("2");demand(b.expression().equals(expr),"operator tokens counted incorrectly");
   demand(b.execute()==1,"99-token formula");
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;SwingUtilities.invokeAndWait(()->run(shots));System.out.println("ES TOKEN CAPACITY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
