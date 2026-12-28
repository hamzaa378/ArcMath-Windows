package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.nio.file.*;
public class PhysicalRegressionPropertyOracle {
 static void compare(double actual,String reference,String where){
   double expected=Double.parseDouble(reference);
   if(!Double.isFinite(actual)||Math.abs(actual-expected)>Math.max(Math.abs(expected)*2e-9,1e-12))
      throw new AssertionError(where+" expected "+expected+" got "+actual);
 }
 public static void main(String[] args)throws Exception{
   int rows=0,comparisons=0;String previous="";
   for(String line:Files.readAllLines(Path.of(args[0])).subList(1,Files.readAllLines(Path.of(args[0])).size())){
     String[] f=line.split(",",-1);String[] x=f[1].split(";"),y=f[2].split(";"),w=f[3].split(";");
     for(boolean cw:new boolean[]{true,false}){
       var t=new StatisticsTable(cw,true,true,true);
       for(int i=0;i<x.length;i++){t.setDecimal(i,0,new BigDecimal(x[i]));t.setDecimal(i,1,new BigDecimal(y[i]));t.set(i,2,Long.parseLong(w[i]));}
       String label=f[0]+" "+rows+" "+(cw?"CW":"ES");
       double[] c=t.regression(f[0]);
       for(int j=0;j<3;j++){compare(c[j],f[5+j],label+" coefficient "+j);comparisons++;}
       compare(t.estimateYDecimal(f[0],new BigDecimal(f[4])).doubleValue(),f[8],label+" prediction");comparisons++;
       BigDecimal[] estimates=t.estimateXDecimal(f[0],new BigDecimal(f[8]));
       int n=f[10].isEmpty()?1:2;
       if(estimates.length!=n)throw new AssertionError(label+" incorrect estimate count");
       for(int j=0;j<n;j++){compare(estimates[j].doubleValue(),f[9+j],label+" estimated x "+j);comparisons++;}
     }
     rows++;
     previous=f[0];
   }
   System.out.println("PASS "+rows+" independent weighted/noisy regression datasets, "+comparisons+" coefficient/prediction/estimate comparisons across CW and ES");
 }
}
