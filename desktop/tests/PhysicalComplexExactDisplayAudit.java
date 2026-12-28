package com.novacalc.desktop;
import com.novacalc.app.math.*;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.ModeInputOutputAudit.row;
/** Real-manual exact complex examples and reversible display-only conversions. */
public final class PhysicalComplexExactDisplayAudit {
 static SwingLauncher complex(CalculatorProfile p){return p==CalculatorProfile.CW?ModeInputOutputAudit.cw("Complex"):ModeInputOutputAudit.es(1);}
 static void calc(SwingLauncher a,String x){a.model().setInput(x);a.model().evaluate();demand(a.model().errorState()==null,x+" "+a.model().fullResult());}
 static void run(Path shots){
  for(var p:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES}){
   test(p+" manual polar to exact rectangular radicals in MathO",()->{
    var a=complex(p);calc(a,"2∠45");equalsText("√2 + √2i",a.model().fullResult());paintNamed(a,shots,p+"-polar-exact-rect");
    calc(a,"2.000000000001∠45");demand(!a.model().fullResult().contains("√2"),"decimal-neighbor mislabel");
   });
   test(p+" source rectangular radicals and exact complex reciprocal",()->{
    var a=complex(p);calc(a,"sqrt(2)+sqrt(2)i");equalsText("√2 + √2i",a.model().fullResult());
    calc(a,"(1-i)^(-1)");equalsText("1/2 + 1/2i",a.model().fullResult());paintNamed(a,shots,p+"-complex-reciprocal-exact");
    calc(a,".5+.5i");demand(!a.model().fullResult().contains("/"),"plain decimal source silently promoted");
   });
   test(p+" absolute value and polar magnitude keep exact root",()->{
    var a=complex(p);calc(a,"abs(1+i)");equalsText("√2",a.model().fullResult());
    a.model().setComplexPolar(true);calc(a,"1+i");equalsText("√2∠45",a.model().fullResult());paintNamed(a,shots,p+"-complex-polar-root");
   });
  }
  test("CW original FORMAT roundtrip and linear polar output two rows",()->{
    var a=complex(CalculatorProfile.CW);calc(a,"sqrt(2)+sqrt(2)i");cap(a,"FORMAT");row(a,1);
    equalsText("2∠45",a.model().fullResult());cap(a,"FORMAT");row(a,0);equalsText("√2 + √2i",a.model().fullResult());
    a.model().selectInputOutput(2);calc(a,"1+i");cap(a,"FORMAT");row(a,1);
    demand(a.model().fullResult().contains("\n∠45"),"polar output lacks separate rows: "+a.model().fullResult());
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length>0?Files.createDirectories(Path.of(args[0])):null;SwingUtilities.invokeAndWait(()->run(shots));System.out.println("COMPLEX EXACT DISPLAY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
