package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import java.math.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class PhysicalSexagesimalAudit {
 static void value(SwingLauncher a,String expression,String expected){
   a.model().setInput(expression);a.model().evaluate();
   demand(a.model().errorState()==null,"DMS error "+a.model().fullResult());equalsText(expected,a.model().fullResult());
 }
 static void entry(SwingLauncher a,String d,String m,String s){
  for(String value:new String[]{d,m,s}){
   for(char c:value.toCharArray())cap(a,Character.toString(c));
   if(a.model().cwLayout())cap(a,"SHIFT","+");else cap(a,"°′″");
  }
 }
 static void run(Path shots){
  test("CW manual 2°20′30″+9′30″ real keys and FORMAT conversions",()->{
   var a=fresh(CalculatorProfile.CW);
   entry(a,"2","20","30");cap(a,"+");entry(a,"0","9","30");cap(a,"EXE");
   equalsText("2°30′0″",a.model().fullResult());paintNamed(a,shots,"CW-DMS-manual-result");
   demand(a.model().answer().re==2.5,"correct Ans");
   cap(a,"FORMAT");row(a,1);equalsText("2.5",a.model().fullResult());
   cap(a,"FORMAT");String[] menu=a.physicalFace().overlayItems();int n=java.util.Arrays.asList(menu).indexOf("Sexagesimal");demand(n>=0,"DMS missing");row(a,n);
   equalsText("2°30′0″",a.model().fullResult());
  });
  test("ES manual direct DMS input, conversion key and numeric memory",()->{
   var a=fresh(CalculatorProfile.ES);
   entry(a,"2","20","30");cap(a,"+");entry(a,"0","39","30");cap(a,"=");
   equalsText("3°0′0″",a.model().fullResult());paintNamed(a,shots,"ES-DMS-manual-result");
   cap(a,"AC");entry(a,"2","15","18");cap(a,"=","°′″");equalsText("2.255",a.model().fullResult());
   cap(a,"°′″");equalsText("2°15′18″",a.model().fullResult());demand(a.model().answer().re==2.255,"Ans changed");
  });
  test("Physical DMS component range permits normalization and angle mode does not change time arithmetic",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setAngle(Expression.Angle.RAD);entry(a,"1","90","0");cap(a,"EXE");
   equalsText("2°30′0″",a.model().fullResult());demand(a.model().answer().re==2.5,"time input lost");
   cap(a,"AC");a.model().setInput("90°");a.model().evaluate();demand(a.model().errorState()==null,"angle suffix error");
   demand(Math.abs(a.model().answer().re-Math.PI/2)<1e-12,"angle conversion");
  });
  test("Sexagesimal range and exact two-decimal seconds",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setInput("10000000");a.model().evaluate();cap(a,"FORMAT");
   demand(!java.util.Arrays.asList(a.physicalFace().overlayItems()).contains("Sexagesimal"),"invalid conversion shown");
   var v=Complex.physicalDecimal(new BigDecimal("1.00001234567890123456"),false);
   equalsText("1°0′0.04″",SexagesimalMath.formatPhysical(v));
  });
  test("CW physical format omits fictitious fraction for surd and tiny complex never treated as real",()->{
   var a=fresh(CalculatorProfile.CW);a.model().setInput("sqrt(2)");a.model().evaluate();cap(a,"FORMAT");
   var rows=java.util.Arrays.asList(a.physicalFace().overlayItems());
   demand(!rows.contains("Improper Fraction")&&!rows.contains("Mixed Fraction"),"irrational fraction menu "+rows);
   var c=fresh(CalculatorProfile.CW);c.model().selectMode("Complex");c.model().setInput("1+1e-20*i");c.model().evaluate();cap(c,"FORMAT");
   var r=java.util.Arrays.asList(c.physicalFace().overlayItems());demand(r.size()==2&&r.contains("Rectangular Coord")&&r.contains("Polar Coord"),"tiny complex menu "+r);
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(shots));System.out.println("DMS / FORMAT "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
