package com.novacalc.app.math;
import java.math.*;
import java.util.Arrays;
/** Exact real decimal register operations. The display/physical-expression
 * boundary owns 15/23-digit rounding and range checks; internal sums and
 * determinant rank decisions use full supplied decimal values. */
public final class DecimalLinearAlgebra {
 private static final MathContext GUARD=new MathContext(48,RoundingMode.HALF_UP);
 private DecimalLinearAlgebra(){}
 public static BigDecimal[][] copy(BigDecimal[][] a){
  if(a==null||a.length<1||a.length>4||a[0]==null||a[0].length<1||a[0].length>4)throw dimension();
  int c=a[0].length;BigDecimal[][] out=new BigDecimal[a.length][c];
  for(int i=0;i<a.length;i++){
   if(a[i]==null||a[i].length!=c)throw dimension();
   for(int j=0;j<c;j++){if(a[i][j]==null)throw dimension();out[i][j]=a[i][j];}
  }return out;
 }
 public static BigDecimal[] copy(BigDecimal[] a){
  if(a==null||a.length<2||a.length>3||Arrays.stream(a).anyMatch(java.util.Objects::isNull))throw dimension();
  return a.clone();
 }
 public static BigDecimal[][] from(double[][] a){
  if(a==null)return null;return Arrays.stream(a).map(row->Arrays.stream(row).mapToObj(BigDecimal::valueOf).toArray(BigDecimal[]::new)).toArray(BigDecimal[][]::new);
 }
 public static BigDecimal[] from(double[] a){return a==null?null:Arrays.stream(a).mapToObj(BigDecimal::valueOf).toArray(BigDecimal[]::new);}
 public static double[][] doubles(BigDecimal[][] a){return Arrays.stream(a).map(row->Arrays.stream(row).mapToDouble(BigDecimal::doubleValue).toArray()).toArray(double[][]::new);}
 public static double[] doubles(BigDecimal[] a){return Arrays.stream(a).mapToDouble(BigDecimal::doubleValue).toArray();}
 private static IllegalArgumentException dimension(){return new IllegalArgumentException("Dimension ERROR");}
 public static BigDecimal[][] add(BigDecimal[][] left,BigDecimal[][] right,boolean minus){
  BigDecimal[][] a=copy(left),b=copy(right);if(a.length!=b.length||a[0].length!=b[0].length)throw dimension();
  for(int i=0;i<a.length;i++)for(int j=0;j<a[i].length;j++)a[i][j]=minus?a[i][j].subtract(b[i][j]):a[i][j].add(b[i][j]);
  return a;
 }
 public static BigDecimal[] add(BigDecimal[] left,BigDecimal[] right,boolean minus){
  BigDecimal[] a=copy(left),b=copy(right);if(a.length!=b.length)throw dimension();
  for(int i=0;i<a.length;i++)a[i]=minus?a[i].subtract(b[i]):a[i].add(b[i]);return a;
 }
 public static BigDecimal[][] scale(BigDecimal[][] value,BigDecimal scale){
  BigDecimal[][] a=copy(value);for(int i=0;i<a.length;i++)for(int j=0;j<a[i].length;j++)a[i][j]=a[i][j].multiply(scale);return a;
 }
 public static BigDecimal[] scale(BigDecimal[] value,BigDecimal scale){
  BigDecimal[] a=copy(value);for(int i=0;i<a.length;i++)a[i]=a[i].multiply(scale);return a;
 }
 public static BigDecimal[][] divide(BigDecimal[][] value,BigDecimal divisor){
  BigDecimal[][] a=copy(value);for(int i=0;i<a.length;i++)for(int j=0;j<a[i].length;j++)a[i][j]=a[i][j].divide(divisor,GUARD);return a;
 }
 public static BigDecimal[] divide(BigDecimal[] value,BigDecimal divisor){
  BigDecimal[] a=copy(value);for(int i=0;i<a.length;i++)a[i]=a[i].divide(divisor,GUARD);return a;
 }
 public static BigDecimal[][] multiply(BigDecimal[][] left,BigDecimal[][] right){
  BigDecimal[][] a=copy(left),b=copy(right);if(a[0].length!=b.length)throw dimension();
  BigDecimal[][] result=new BigDecimal[a.length][b[0].length];
  for(int i=0;i<a.length;i++)for(int j=0;j<b[0].length;j++){
   BigDecimal sum=BigDecimal.ZERO;for(int k=0;k<b.length;k++)sum=sum.add(a[i][k].multiply(b[k][j]));result[i][j]=sum;
  }return result;
 }
 public static BigDecimal determinant(BigDecimal[][] value){
  BigDecimal[][] a=copy(value);if(a.length!=a[0].length)throw dimension();return EquationMath.determinant(a);
 }
 public static BigDecimal[][] inverse(BigDecimal[][] value){
  BigDecimal[][] a=copy(value);if(a.length!=a[0].length)throw dimension();int n=a.length;
  BigDecimal det=EquationMath.determinant(a);if(det.signum()==0)throw new ArithmeticException("Math ERROR: matrix is singular");
  BigDecimal[][] out=new BigDecimal[n][n];
  if(n==1){out[0][0]=BigDecimal.ONE.divide(det,GUARD);return out;}
  for(int i=0;i<n;i++)for(int j=0;j<n;j++){
    BigDecimal[][] minor=new BigDecimal[n-1][n-1];int rr=0;
    for(int row=0;row<n;row++)if(row!=j){int cc=0;for(int col=0;col<n;col++)if(col!=i)minor[rr][cc++]=a[row][col];rr++;}
    BigDecimal cofactor=EquationMath.determinant(minor);if((i+j)%2!=0)cofactor=cofactor.negate();
    out[i][j]=cofactor.divide(det,GUARD);
  }return out;
 }
 public static BigDecimal[][] transpose(BigDecimal[][] value){
  BigDecimal[][] a=copy(value),out=new BigDecimal[a[0].length][a.length];
  for(int i=0;i<a.length;i++)for(int j=0;j<a[i].length;j++)out[j][i]=a[i][j];return out;
 }
 public static BigDecimal[][] abs(BigDecimal[][] value){
  BigDecimal[][] a=copy(value);for(int i=0;i<a.length;i++)for(int j=0;j<a[i].length;j++)a[i][j]=a[i][j].abs();return a;
 }
 public static BigDecimal dot(BigDecimal[] left,BigDecimal[] right){
  BigDecimal[] a=copy(left),b=copy(right);if(a.length!=b.length)throw dimension();
  BigDecimal sum=BigDecimal.ZERO;for(int i=0;i<a.length;i++)sum=sum.add(a[i].multiply(b[i]));return sum;
 }
 public static BigDecimal[] cross(BigDecimal[] left,BigDecimal[] right){
  BigDecimal[] a=copy(left),b=copy(right);if(a.length!=b.length)throw dimension();
  BigDecimal z=a[0].multiply(b[1]).subtract(a[1].multiply(b[0]));
  if(a.length==2)return new BigDecimal[]{BigDecimal.ZERO,BigDecimal.ZERO,z};
  return new BigDecimal[]{a[1].multiply(b[2]).subtract(a[2].multiply(b[1])),
      a[2].multiply(b[0]).subtract(a[0].multiply(b[2])),z};
 }
 public static BigDecimal magnitude(BigDecimal[] a){return dot(a,a).sqrt(GUARD);}
 public static BigDecimal[] unit(BigDecimal[] a){
  BigDecimal m=magnitude(a);if(m.signum()==0)throw new ArithmeticException("Math ERROR: zero vector");
  return divide(a,m);
 }
 public static double angle(BigDecimal[] a,BigDecimal[] b){
  if(magnitude(a).signum()==0||magnitude(b).signum()==0)throw new ArithmeticException("Math ERROR: zero vector angle");
  return Math.atan2(magnitude(cross(a,b)).doubleValue(),dot(a,b).doubleValue());
 }
}
