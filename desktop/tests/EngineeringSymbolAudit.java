package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.row;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
/** Original fx-991CW Engineering Symbols examples, exact postfix priority. */
public class EngineeringSymbolAudit {
 static void symbol(SwingLauncher a,int idx){cap(a,"CATALOG");row(a,5);row(a,idx);}
 static void digits(SwingLauncher a,String s){for(char c:s.toCharArray())cap(a,String.valueOf(c));}
 static void run(Path shots){
  test("CW original 500k entry uses a distinct physical symbol and output",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setEngineeringSymbols(true);digits(a,"500");symbol(a,5);
   equalsText("500k",a.model().lcdInput());cap(a,"EXE");demand(a.model().answer().re==500000,"numeric kilo");
   equalsText("500k",a.model().fullResult());paintNamed(a,shots,"CW-500k-manual");
  });
  test("CW original 999k+25k engineering conversion shifts suffix without changing Ans",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setEngineeringSymbols(true);digits(a,"999");symbol(a,5);cap(a,"+");digits(a,"25");symbol(a,5);cap(a,"EXE");
   demand(a.model().answer().re==1024000,"sum");equalsText("1.024M",a.model().fullResult());
   cap(a,"FORMAT");row(a,3);cap(a,"RIGHT");equalsText("1024k",a.model().fullResult());
   cap(a,"RIGHT");equalsText("1024000",a.model().fullResult());demand(a.model().answer().re==1024000,"ENG changed Ans");
   paintNamed(a,shots,"CW-engineer-manual-converted");
  });
  test("Physical engineering suffix has postfix priority and retains distinct display when setting off",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"1","÷","2");symbol(a,5);cap(a,"EXE");
   demand(Math.abs(a.model().answer().re-.0005)<1e-15,"1/(2k) wrong: "+a.model().answer().re);
   demand(!a.model().fullResult().contains("μ"),"symbol output enabled by input");
   cap(a,"AC");a.model().setEngineeringSymbols(true);digits(a,"0.0012");cap(a,"EXE");equalsText("1.2m",a.model().fullResult());
  });
 }
 public static void main(String[] args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("ENGINEER SYMBOL "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
