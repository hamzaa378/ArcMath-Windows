package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.BigDecimal;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
public class RegisterScalarContextAudit {
 static void mat(SwingLauncher a,String expression,String expected){
   cap(a,"AC");hw(a).insertCatalogText(expression);cap(a,"EXE");
   demand(hw(a).androidFlow().stage()==AndroidModeFlow.Stage.MATRIX_RESULT,expression+" failed "+hw(a).view().title);
   demand(a.model().matrixDecimal("MatAns")[0][0].compareTo(new BigDecimal(expected))==0,expression+" expected "+expected+" got "+a.model().matrixDecimal("MatAns")[0][0]);
 }
 static void run(){
  test("CW matrix expression accepts ordinary scalar exponent and parenthesized shared AST",()->{
   var a=cw("Matrix");a.model().storeMatrixDecimal("MatA",new BigDecimal[][]{{BigDecimal.ONE}});
   mat(a,"2^4*MatA","16");mat(a,"(2^3^2)*MatA","512");mat(a,"2!^3*MatA","8");
  });
  test("CW matrix scalar function with multiple or nested arguments uses shared AST",()->{
   var a=cw("Matrix");a.model().storeMatrixDecimal("MatA",new BigDecimal[][]{{BigDecimal.ONE}});
   mat(a,"log(2,8)*MatA","3");mat(a,"exp(ln(2))*MatA","2");mat(a,"50%*MatA","0.5");
   mat(a,"(1/2)*MatA","0.5");
  });
  test("Physical matrix powers stay restricted while scalar determinant can be raised to arbitrary power",()->{
   var a=cw("Matrix");a.model().storeMatrixDecimal("MatA",new BigDecimal[][]{{BigDecimal.valueOf(2)}});
   mat(a,"MatA^(-1)","0.5");mat(a,"MatA^3","8");
   cap(a,"AC");hw(a).insertCatalogText("det(MatA)^4");cap(a,"EXE");demand(a.model().answer().re==16,"det scalar power");
   cap(a,"AC");hw(a).insertCatalogText("MatA^4");cap(a,"EXE");demand(hw(a).view().footer.equals("register-error"),"unsupported matrix power accepted");
  });
 }
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(RegisterScalarContextAudit::run);System.out.println("REGISTER SCALAR "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
