package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalExponentialKeyAudit {
 static void digits(SwingLauncher a,String value){for(char c:value.toCharArray())cap(a,Character.toString(c));}
 static void shifted(SwingLauncher a,String argument){
  if(a.model().cwLayout())a.model().insertCatalogToken("10^(");else cap(a,"SHIFT","log");
  digits(a,argument);
  if(!a.model().naturalInput())cap(a,")");
  cap(a,a.model().cwLayout()?"EXE":"=");
 }
 static void run(Path shots){
  test("ES direct 10^x key distinguishes documented range from ordinary x^y, MathI and LineIO",()->{
   for(int io:new int[]{0,2}){
    var a=fresh(CalculatorProfile.ES);a.model().selectInputOutput(io);
    shifted(a,"99.999999995");equalsText("Math ERROR",a.model().fullResult());
    cap(a,"AC");shifted(a,"99.99999999");demand(a.model().errorState()==null,"boundary rejected");
    demand(a.model().input().startsWith("pow10("),"direct function origin lost");
    demand(!a.model().lcdInput().contains("pow10"),"internal token displayed");
    paintNamed(a,shots,"ES-direct-ten-power-"+io);
    cap(a,"AC");a.model().setInput("10^(99.999999995)");a.model().evaluate();
    demand(a.model().errorState()==null,"general power must not inherit shifted bound");
   }
  });
  test("CW physical ten-power template uses published limit, retains editable/replay origin",()->{
   var a=fresh(CalculatorProfile.CW);
   a.model().insertCatalogToken("10^(");demand(a.model().input().equals("pow10()")&&a.model().cursor()==6,"owned exponent slot");
   digits(a,"99.999999995");cap(a,"EXE");equalsText("Math ERROR",a.model().fullResult());
   cap(a,"BACK");demand(a.model().input().startsWith("pow10("),"error recovery changed function");
   cap(a,"AC");shifted(a,"2");equalsText("100",a.model().fullResult());
   cap(a,"UP");demand(a.model().input().startsWith("pow10("),"replay lost origin");
  });
  test("Euler constant and e^1 are distinct physical symbols and equal numerical values",()->{
   for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
    var a=fresh(p);a.model().storeVariable("e",Complex.real(7));
    if(p==CalculatorProfile.CW)cap(a,"SHIFT","8","EXE");else cap(a,"ALPHA","×10ˣ","=");
    demand(a.model().input().equals(EsScientificToken.euler()),"e constant key");
    demand(a.model().lcdInput().equals("e"),"constant appearance");
    BigDecimal first=a.model().answer().decimalValue();demand(first!=null,"constant precision");
    cap(a,"AC");
    if(p==CalculatorProfile.CW){a.model().setInput("exp(1)");cap(a,"EXE");}
    else cap(a,"SHIFT","ln","1",")","=");
    demand(a.model().errorState()==null&&a.model().answer().decimalValue().compareTo(first)==0,"e^1 numerical match");
    demand(a.model().input().startsWith("exp("),"e^1 distinct expression");
    demand(NaturalMathLayout.layoutResult(a.model().input(),23f).glyphs.stream().anyMatch(g->g.text.equals("1")),"missing exponent artwork");
    paintNamed(a,shots,p+"-Euler-exponent");
   }
  });
 }
 public static void main(String[] args)throws Exception{
  Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));
  System.out.println("EXP KEY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
 }
}
