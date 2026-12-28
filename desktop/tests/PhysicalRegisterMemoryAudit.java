package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.RegisterLcdAudit.*;
public class PhysicalRegisterMemoryAudit {
 static void eq(BigDecimal value,String expected,String label){demand(value!=null&&value.compareTo(new BigDecimal(expected))==0,label+" expected "+expected+" got "+value);}
 static void run(Path shots){
  test("CW actual coefficient keys retain hidden decimal digits through determinant",()->{
   var a=cw("Matrix");cap(a,"VARIABLE");row(a,0);row(a,2);
   sequence(a,"EXE","100000000000000000000","1","100000000000000000001","1");
   eq(a.model().matrixDecimal("MatA")[1][0],"100000000000000000001","saved MatA");
   cap(a,"OK");hw(a).insertCatalogText("det(MatA)");cap(a,"EXE");
   eq(a.model().answer().decimalValue(),"-1","det");
   paintNamed(a,shots,"CW-hidden-digit-determinant");
  });
  test("CW MatAns selected value store and editable copy preserve exact memory",()->{
   var a=cw("Matrix");a.model().storeMatrixDecimal("MatA",new BigDecimal[][]{{new BigDecimal("100000000000000000001"),BigDecimal.ONE},{BigDecimal.ZERO,BigDecimal.ONE}});
   cwToken(a,0);cap(a,"EXE");stage(a,AndroidModeFlow.Stage.MATRIX_RESULT);
   ReleaseEquivalenceFixTest.storeA(a);eq(a.model().variable("A").decimalValue(),"100000000000000000001","selected variable");
   cap(a,"TOOLS");row(a,1);row(a,3);stage(a,AndroidModeFlow.Stage.GRID);
   eq(a.model().matrixDecimal("MatD")[0][0],"100000000000000000001","copy");
   cap(a,"5","EXE");eq(a.model().matrixDecimal("MatD")[0][0],"5","edit copy");
   eq(a.model().matrixDecimal("MatAns")[0][0],"100000000000000000001","original answer");
  });
  test("CW actual vector entry and dot product retain tiny cancellation residual",()->{
   var a=cw("Vector");cap(a,"TOOLS");row(a,0);row(a,1);
   sequence(a,"EXE","100000000000000000001","100000000000000000000");cap(a,"OK");
   a.model().storeVectorDecimal("VctB",new BigDecimal[]{BigDecimal.ONE,BigDecimal.ONE.negate()});
   cwToken(a,0);hw(a).insertCatalogText("·");cwToken(a,1);cap(a,"EXE");
   eq(a.model().answer().decimalValue(),"1","dot");
  });
  test("Both scientific device banks and disk state retain decimal registers",()->{
   Path dir=Files.createTempDirectory("arcmath-exact-registers");var file=dir.resolve("state.properties");
   try{
    DesktopModel m=new DesktopModel();
    m.storeMatrixDecimal("MatA",new BigDecimal[][]{{new BigDecimal("100000000000001")}});
    m.storeVectorDecimal("VctA",new BigDecimal[]{new BigDecimal("100000000000001"),BigDecimal.ONE});
    m.switchCalculatorProfile(CalculatorProfile.CW);
    m.storeMatrixDecimal("MatA",new BigDecimal[][]{{new BigDecimal("100000000000000000001")}});
    m.storeVectorDecimal("VctA",new BigDecimal[]{new BigDecimal("100000000000000000001"),BigDecimal.ONE});
    m.switchCalculatorProfile(CalculatorProfile.DJ_120D);var store=new DesktopStateStore(file);store.save(m);
    DesktopModel restored=new DesktopModel();demand(store.load(restored),"load");
    restored.switchCalculatorProfile(CalculatorProfile.ES);
    eq(restored.matrixDecimal("MatA")[0][0],"100000000000001","ES MatA");eq(restored.vectorDecimal("VctA")[0],"100000000000001","ES VctA");
    restored.switchCalculatorProfile(CalculatorProfile.CW);
    eq(restored.matrixDecimal("MatA")[0][0],"100000000000000000001","CW MatA");eq(restored.vectorDecimal("VctA")[0],"100000000000000000001","CW VctA");
   }finally{Files.deleteIfExists(file);Files.deleteIfExists(dir);}
  });
 }
 public static void main(String[] args)throws Exception{Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));SwingUtilities.invokeAndWait(()->{try{run(shots);}catch(Exception e){throw new RuntimeException(e);}});System.out.println("REGISTER MEMORY "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
