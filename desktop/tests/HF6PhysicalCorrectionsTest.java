package com.novacalc.desktop;
import com.novacalc.app.math.*;
import java.util.*;
import java.math.BigDecimal;
/** Literal manual-derived assertions; independent of HF5 expectations. */
public final class HF6PhysicalCorrectionsTest {
  private static int n;
  static void check(boolean ok,String description){n++;if(!ok)throw new AssertionError(description);}
  static void keys(CommercialCalculator c,String... keys){for(String key:keys)c.press(key);}
  static void eq(CommercialCalculator c,int value,String label){check(c.value().compareTo(BigDecimal.valueOf(value))==0,label+": "+c.value());}
  public static void main(String[] args){
    for(CommercialCalculator.Model model:CommercialCalculator.Model.values()){
      CommercialCalculator c=new CommercialCalculator(model);
      keys(c,"AC","2","0","+","1","0","-","5","×","2","÷","5","=");eq(c,10,"initial manual result");
      keys(c,"▼","CORRECT","2","0","-");check(c.correcting(),"arithmetic key retains correction mode");
      keys(c,"CORRECT");check(c.reviewIndex()==0,"first correction retains position");
      keys(c,"▼","CORRECT","5","-","CORRECT");check(c.reviewIndex()==1,"second correction retains position");
      keys(c,"▼","▼","CORRECT","3","÷","CORRECT","▼","▼");
      eq(c,6,"edited manual result");check(c.reviewIndex()==5,"final result step");check(c.totalRecordedSteps()==6,"no spurious replay entries");
      check(c.grandTotal().compareTo(BigDecimal.valueOf(6))==0,"GT reflects correction");
      CommercialCalculator restored=new CommercialCalculator(model);
      check(restored.restoreState(c.saveState()),"restore corrected state");
      check(restored.grandTotal().compareTo(BigDecimal.valueOf(6))==0,"restored GT");
      keys(c,"AC","DISP HOLD");
      String[] previews={"8,888,888,888.","8'88'88'88'888.","8,88,88,88,888.","8'888'888'888,","8.888.888.888,","8'888'888'888."};
      for(String preview:previews){check(c.display().equals(preview),"DISP expected "+preview+" got "+c.display());keys(c,"▼");}
      check(c.display().equals(previews[0]),"six-format wrap");
      keys(c,"▼","DISP");check(c.isDisplaySetup()&&c.displaySetupSlot()==1,"slot two");
      keys(c,"▼","DISP");check(!c.isDisplaySetup(),"atomic finish");
      check(c.grouping()==CommercialCalculator.Grouping.RAISED_INDIAN,"first preset saved");
      keys(c,"DISP");check(c.grouping()!=CommercialCalculator.Grouping.RAISED_INDIAN,"second format toggle");
    }
    java.util.function.DoubleFunction<String> fmt=x->BigDecimal.valueOf(x).stripTrailingZeros().toPlainString();
    check(PhysicalInequalityDisplay.render("(-∞, -3.000] ∪ [1.000, ∞)",true,fmt).equals("x≤a, b≤x\nx≤-3, 1≤x"),"manual natural inequality");
    check(PhysicalInequalityDisplay.render("(-∞, -3.000] ∪ [1.000, ∞)",false,fmt).equals("x≤a, b≤x\na=-3\nb=1"),"manual linear inequality");
    check(PhysicalInequalityDisplay.render("(-2, 2)",true,fmt).equals("a<x<b\n-2<x<2"),"bounded strict inequality");
    check(PhysicalInequalityDisplay.render("{2}",true,fmt).equals("x=a\nx=2"),"singleton inequality");
    check(PhysicalInequalityDisplay.render("No Solution",true,fmt).equals("No Solution"),"no solution");
    Map<String,double[][]> mat=new HashMap<>();mat.put("MatA",new double[][]{{1,2},{3,4}});mat.put("MatB",new double[][]{{2,0},{0,2}});
    Map<String,double[]> vec=new HashMap<>();vec.put("VctA",new double[]{1,2,3});vec.put("VctB",new double[]{4,5,6});
    java.util.function.ToDoubleFunction<String> numeric=Double::parseDouble;
    check(((Number)PhysicalRegisterExpression.evaluate("det(MatA)",true,mat,vec,numeric)).doubleValue()==-2,"matrix determinant");
    check(Arrays.deepEquals((double[][])PhysicalRegisterExpression.evaluate("Trn(MatA)",true,mat,vec,numeric),new double[][]{{1,3},{2,4}}),"matrix transpose");
    check(Arrays.deepEquals((double[][])PhysicalRegisterExpression.evaluate("MatA*MatB",true,mat,vec,numeric),new double[][]{{2,4},{6,8}}),"matrix product");
    check(Arrays.deepEquals((double[][])PhysicalRegisterExpression.evaluate("MatA+MatB",true,mat,vec,numeric),new double[][]{{3,2},{3,6}}),"matrix sum");
    double[][] inv=(double[][])PhysicalRegisterExpression.evaluate("MatA^-1",true,mat,vec,numeric);
    check(Math.abs(inv[0][0]+2)<1e-12&&Math.abs(inv[1][1]+0.5)<1e-12,"matrix inverse");
    check(((Number)PhysicalRegisterExpression.evaluate("VctA·VctB",false,mat,vec,numeric)).doubleValue()==32,"vector dot");
    check(Arrays.equals((double[])PhysicalRegisterExpression.evaluate("VctA*VctB",false,mat,vec,numeric),new double[]{-3,6,-3}),"vector cross");
    check(Math.abs(((Number)PhysicalRegisterExpression.evaluate("Abs(VctA)",false,mat,vec,numeric)).doubleValue()-Math.sqrt(14))<1e-12,"vector magnitude");
    check(Arrays.equals((double[])PhysicalRegisterExpression.evaluate("2*VctA-VctB",false,mat,vec,numeric),new double[]{-2,-1,0}),"vector expression precedence");
    boolean rejected=false;try{PhysicalRegisterExpression.evaluate("MatC",true,mat,vec,numeric);}catch(IllegalArgumentException e){rejected=true;}check(rejected,"undefined register");
    rejected=false;try{PhysicalRegisterExpression.evaluate("MatA/0",true,mat,vec,numeric);}catch(ArithmeticException e){rejected=true;}check(rejected,"division by zero");
    System.out.println("PASS: "+n+" HF6 literal manual-derived assertions");
  }
}
