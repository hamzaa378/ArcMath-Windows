package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
public class DecimalRegisterCoreAudit {
 static BigDecimal d(String s){return new BigDecimal(s);}
 static void eq(BigDecimal actual,BigDecimal expected,String label){demand(actual.compareTo(expected)==0,label+" expected "+expected+" got "+actual);}
 static BigDecimal scalar(String source){
  Complex v=Expression.evalPhysical(source,Expression.Angle.DEG,Map.of("ans",Complex.physicalDecimal(d("100000000000000000001"),false)),Map.of(),true,false,new DisplayFormat());
  return v.decimalValue()!=null?v.decimalValue():BigDecimal.valueOf(v.re);
 }
 static void run(){
  test("CW exact hidden-digit determinant rather than false singularity",()->{
   BigDecimal[][] a={{d("1e20"),d("1")},{d("100000000000000000001"),d("1")}};
   var m=Map.of("MatA",a);
   eq((BigDecimal)PhysicalRegisterExpression.evaluatePrecise("det(MatA)",true,m,Map.of(),DecimalRegisterCoreAudit::scalar,true),d("-1"),"det");
   var inverse=(BigDecimal[][])PhysicalRegisterExpression.evaluatePrecise("MatA^(-1)",true,m,Map.of(),DecimalRegisterCoreAudit::scalar,true);
   eq(inverse[1][0],d("100000000000000000001"),"inverse");
   var product=DecimalLinearAlgebra.multiply(a,inverse);eq(product[0][0],BigDecimal.ONE,"identity");eq(product[1][0],BigDecimal.ZERO,"identity off diagonal");
  });
  test("CW exact vector dot/cross cancellation for indistinguishable doubles",()->{
   BigDecimal[] a={d("100000000000000000001"),d("1e20")},b={d("1"),d("-1")};
   eq((BigDecimal)PhysicalRegisterExpression.evaluatePrecise("VctA·VctB",false,Map.of(),Map.of("VctA",a,"VctB",b),DecimalRegisterCoreAudit::scalar,true),BigDecimal.ONE,"dot");
   BigDecimal[] c={d("1e20"),d("100000000000000000001")};
   var cross=(BigDecimal[])PhysicalRegisterExpression.evaluatePrecise("VctA×VctB",false,Map.of(),Map.of("VctA",a,"VctB",c),DecimalRegisterCoreAudit::scalar,true);
   eq(cross[2],d("200000000000000000001"),"cross");
  });
  test("Precise register expression applies scalar provenance and range",()->{
   BigDecimal[][] a={{d("1")}};
   var out=(BigDecimal[][])PhysicalRegisterExpression.evaluatePrecise("Ans MatA",true,Map.of("MatA",a),Map.of(),DecimalRegisterCoreAudit::scalar,true);
   eq(out[0][0],d("100000000000000000001"),"scale");
   out=(BigDecimal[][])PhysicalRegisterExpression.evaluatePrecise("π MatA",true,Map.of("MatA",a),Map.of(),DecimalRegisterCoreAudit::scalar,true);
   eq(out[0][0],d("3.1415926535897932384626"),"pi scale");
   try{PhysicalRegisterExpression.evaluatePrecise("MatA*1e99*10/10",true,Map.of("MatA",a),Map.of(),DecimalRegisterCoreAudit::scalar,true);throw new AssertionError("intermediate overflow concealed");}catch(ExpressionFailureLocation.Math expected){}
  });
 }
 static void property(){
  Random rng=new Random(426231234);int count=0;
  for(int i=0;i<500;i++){
   int n=2+rng.nextInt(3);BigDecimal[][] a=new BigDecimal[n][n];
   for(int row=0;row<n;row++)for(int col=0;col<n;col++)a[row][col]=row==col?BigDecimal.ONE:row<col?BigDecimal.valueOf(rng.nextInt(11)-5):BigDecimal.ZERO;
   eq(DecimalLinearAlgebra.determinant(a),BigDecimal.ONE,"triangular det");count++;
   var product=DecimalLinearAlgebra.multiply(a,DecimalLinearAlgebra.inverse(a));
   for(int row=0;row<n;row++)for(int col=0;col<n;col++){
    eq(product[row][col],row==col?BigDecimal.ONE:BigDecimal.ZERO,"identity");count++;
   }
   BigDecimal o=d("1e20"),delta=BigDecimal.valueOf(rng.nextInt(200)-100);
   var left=new BigDecimal[]{o.add(delta),o};var right=new BigDecimal[]{BigDecimal.ONE,BigDecimal.ONE.negate()};
   eq(DecimalLinearAlgebra.dot(left,right),delta,"known vector cancellation");count++;
  }
  System.out.println("PASS decimal register independent comparisons="+count);
 }
 public static void main(String[] args){run();property();System.out.println("DECIMAL REG CORE "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);}
}
