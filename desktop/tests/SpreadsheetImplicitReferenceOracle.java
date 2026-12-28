package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.Random;
import java.math.BigDecimal;
/** Independent integer expectations for shifting implicit column references.
 * Specialized regression for the separate E-column/exponent input command. */
public class SpreadsheetImplicitReferenceOracle{
 public static void main(String[] args){
  Random r=new Random(426231622);int checks=0;
  for(int k=0;k<1000;k++){
   SheetMath s=new SheetMath();
   boolean right=r.nextBoolean();
   int sourceCol=right?2+r.nextInt(2):3+r.nextInt(2),delta=right?1:-1;
   int sourceRow=2+r.nextInt(43),rowDelta=r.nextBoolean()?0:1;
   boolean absoluteCol=r.nextBoolean(),absoluteRow=r.nextBoolean();
   int destCol=absoluteCol?sourceCol:sourceCol+delta,destRow=absoluteRow?sourceRow:sourceRow+rowDelta;
   int coeff=1+r.nextInt(99),v1=1+r.nextInt(10000),v2=1+r.nextInt(10000);
   String srcCell=""+(char)('A'+sourceCol)+sourceRow,destCell=""+(char)('A'+destCol)+destRow;
   s.put(srcCell,Integer.toString(v1));if(!srcCell.equals(destCell))s.put(destCell,Integer.toString(v2));else v2=v1;
   String ref=(absoluteCol?"$":"")+(sourceCol==4&&!absoluteCol?SheetMath.IMPLICIT_E:String.valueOf((char)('A'+sourceCol)))+(absoluteRow?"$":"")+sourceRow;
   String source=(right?"A":"B")+"1",dest=(right?"B":"A")+(1+rowDelta);
   s.put(source,"="+coeff+ref);
   verify(s,source,coeff*v1);checks++;
   s.copy(source,dest);verify(s,dest,coeff*v2);checks++;
   String expected="="+coeff+(absoluteCol?"$":"")+(char)('A'+destCol)+(absoluteRow?"$":"")+destRow;
   if(!EsScientificToken.display(s.get(dest)).equals(expected))throw new AssertionError("expected visible "+expected+" got "+EsScientificToken.display(s.get(dest)));
  }
  System.out.println("SHEET IMPLICIT REFERENCE ORACLE "+checks+"/"+checks+" independent integer comparisons");
 }
 static void verify(SheetMath s,String addr,int wanted){
  Complex v=s.displayedValue(addr);BigDecimal got=v.decimalValue()!=null?v.decimalValue():BigDecimal.valueOf(v.re);
  if(got.compareTo(BigDecimal.valueOf(wanted))!=0)throw new AssertionError(addr+" "+s.get(addr)+" expected "+wanted+" got "+got);
 }
}
