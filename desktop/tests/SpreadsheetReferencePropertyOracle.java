package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.math.*;
import java.util.*;
/** Independent bounded A1 reference and integer range oracle. */
public class SpreadsheetReferencePropertyOracle {
 static int checks;
 static String name(int row,int col){return String.valueOf((char)('A'+col))+(row+1);}
 static void eq(String want,String got,String label){checks++;if(!want.equals(got))throw new AssertionError(label+" expected "+want+" got "+got);}
 static void value(SheetMath s,String cell,BigDecimal want){checks++;var x=s.displayedValue(cell);var actual=x.decimalValue()==null?BigDecimal.valueOf(x.re):x.decimalValue();
  if(actual.compareTo(want)!=0)throw new AssertionError(cell+" expected "+want+" got "+actual);}
 static void copy(Random r){
  int generated=0;
  while(generated<600){
   int sr=r.nextInt(45),sc=r.nextInt(5),tr=r.nextInt(45),tc=r.nextInt(5);
   int cr=r.nextInt(45),cc=r.nextInt(5);boolean ar=r.nextBoolean(),ac=r.nextBoolean();
   int movedR=ar?cr:cr+tr-sr,movedC=ac?cc:cc+tc-sc;
   if(sr==tr&&sc==tc||cr==sr&&cc==sc||cr==tr&&cc==tc)continue;
   boolean valid=movedR>=0&&movedR<45&&movedC>=0&&movedC<5;
   if(valid&&(movedR==sr&&movedC==sc||movedR==tr&&movedC==tc))continue;
   SheetMath sheet=new SheetMath();
   int original=1+r.nextInt(90),next=1+r.nextInt(90),factor=1+r.nextInt(9),offset=r.nextInt(11);
   sheet.put(name(cr,cc),Integer.toString(original));
   if(valid){if(movedR==cr&&movedC==cc)next=original;else sheet.put(name(movedR,movedC),Integer.toString(next));}
   String srcRef=(ac?"$":"")+(char)('A'+cc)+(ar?"$":"")+(cr+1);
   String dstRef=(ac?"$":"")+(movedC>=0&&movedC<5?String.valueOf((char)('A'+movedC)):"?")+(ar?"$":"")+(movedR>=0&&movedR<45?Integer.toString(movedR+1):"?");
   String originalFormula="="+factor+"*"+srcRef+"+"+offset,expectedFormula="="+factor+"*"+dstRef+"+"+offset;
   sheet.put(name(sr,sc),originalFormula);sheet.copy(name(sr,sc),name(tr,tc));
   eq(originalFormula,sheet.get(name(sr,sc)),"source");
   eq(expectedFormula,sheet.get(name(tr,tc)),"shifted");
   value(sheet,name(sr,sc),BigDecimal.valueOf(factor*original+offset));
   if(valid)value(sheet,name(tr,tc),BigDecimal.valueOf(factor*next+offset));
   else{checks++;try{sheet.displayedValue(name(tr,tc));throw new AssertionError("bad reference treated as numeric");}catch(IllegalArgumentException good){}}
   generated++;
  }
 }
 static void aggregates(Random r){
  for(int scenario=0;scenario<300;scenario++){
   SheetMath s=new SheetMath();int rows=2+r.nextInt(5),cols=1+r.nextInt(4);long sum=0;int min=Integer.MAX_VALUE,max=Integer.MIN_VALUE;
   for(int y=0;y<rows;y++)for(int x=0;x<cols;x++){
    int v=r.nextInt(20001)-10000;sum+=v;min=Math.min(min,v);max=Math.max(max,v);
    s.put(name(y,x),Integer.toString(v));
   }
   String range="(A1:"+name(rows-1,cols-1)+")";
   String[] commands={"Sum","Min","Max","Mean"};
   BigDecimal[] wants={BigDecimal.valueOf(sum),BigDecimal.valueOf(min),BigDecimal.valueOf(max),
       BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(rows*cols),new MathContext(23,RoundingMode.HALF_UP))};
   for(int i=0;i<4;i++){String cell="E"+(i+1);s.put(cell,"="+commands[i]+range);value(s,cell,wants[i]);}
  }
 }
 public static void main(String[] args){Random r=new Random(42623163L);copy(r);aggregates(r);System.out.println("SHEET REFERENCES "+checks+" independent reference/value checks PASS");}
}
