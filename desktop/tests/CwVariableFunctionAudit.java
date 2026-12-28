package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
public final class CwVariableFunctionAudit{
 static DeviceMenuController menus(SwingLauncher a){try{var f=SwingLauncher.class.getDeclaredField("deviceMenus");f.setAccessible(true);return (DeviceMenuController)f.get(a);}catch(Exception e){throw new AssertionError(e);}}
 static void run(Path shots){
  test("CW original Variable List direct digit edits highlighted A immediately",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"VARIABLE","1","EXE");near(1,a.model().variable("a").re);
  });
  test("CW variable list is a two-column grid with horizontal and vertical navigation",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"VARIABLE");paintNamed(a,shots,"CW-variable-list");
   cap(a,"RIGHT");demand(menus(a).view().title.equals("VARIABLE")&&menus(a).view().selected==1,"RIGHT should highlight B");
   cap(a,"DOWN");demand(menus(a).view().selected==3,"DOWN should highlight D");
   cap(a,"LEFT");demand(menus(a).view().selected==2,"LEFT should highlight C");
   cap(a,"UP");demand(menus(a).view().selected==0,"UP should highlight A");
  });
  test("CW variable list touch selects the second column B instead of a vertical list row",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"VARIABLE");click(a.physicalFace(),270,124);
   demand(menus(a).view().title.equals("VARIABLE • B"),"touch did not enter B: "+menus(a).view().title);
   row(a,1);cap(a,"7","EXE");near(7,a.model().variable("b").re);
  });
  test("CW Edit A accepts shifted variable references and natural templates",()->{
   var a=fresh(CalculatorProfile.CW);a.model().storeVariable("B",Complex.real(9));cap(a,"VARIABLE");row(a,0);row(a,1);
   cap(a,"√","SHIFT","5","RIGHT","+","1");paintNamed(a,shots,"CW-edit-variable-math");cap(a,"EXE");near(4,a.model().variable("a").re);
  });
  test("CW Define f root selected from CATALOG creates owned input and preserves original draft",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2","+","3","FUNCTION");row(a,0);cap(a,"CATALOG");row(a,8);row(a,3);
   cap(a,"9","RIGHT","+","1","EXE");equalsText("sqrt(9)+1",a.model().tableF);equalsText("2+3",a.model().input());
  });
  test("CW Define f summation selected from CATALOG stays inside definition instead of scalar editor",()->{
   var a=fresh(CalculatorProfile.CW);cap(a,"2","+","3","FUNCTION");row(a,0);cap(a,"CATALOG");row(a,0);row(a,2);
   cap(a,"x","+","1","DOWN","1","UP","3");paintNamed(a,shots,"CW-defined-summation");cap(a,"EXE");
   equalsText("sigma(x+1,1,3)",a.model().tableF);equalsText("2+3",a.model().input());
  });
  test("CW Base-N variable grid direct edit preserves calculation context",()->{
   var a=cw("Base-N");cap(a,"VARIABLE","RIGHT","7","EXE");near(7,a.model().variable("B").re);
   demand(hw(a).screen()==HardwareModeSession.Screen.ANDROID_EXPRESSION,"Base-N expression did not restore");
  });
  test("CW Solver variable grid direct edit restores equation draft",()->{
   var a=cw("Equation");row(a,2);cap(a,"VARIABLE","RIGHT","4","EXE");near(4,a.model().variable("B").re);
   demand(hw(a).view().title.equals("SOLVER • Equation"),"Solver input not restored");
  });
  test("CW STAT Calc variable Edit catalog inserts a natural logarithm template",()->{
   var a=cw("Statistics");cap(a,"EXE","EXE");row(a,1);cap(a,"VARIABLE");row(a,0);row(a,1);
   cap(a,"CATALOG");row(a,0);row(a,3);cap(a,"2","RIGHT","1","6","EXE");near(4,a.model().variable("A").re);
  });
  test("CW STAT Calc variable grid direct value changes highlighted B",()->{
   var a=cw("Statistics");cap(a,"EXE","EXE");row(a,1);cap(a,"VARIABLE","RIGHT","8","EXE");near(8,a.model().variable("B").re);
  });
 }
 public static void main(String[] args)throws Exception{Path p=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->run(p));System.out.println("VARIABLE & FUNCTION "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
