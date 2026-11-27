package com.novacalc.app.math;

import java.math.BigInteger;
import java.util.Collections;
import java.util.Map;

/** Exact polynomial plotting from the bounded CAS. No arbitrary symbolic claims. */
public final class AdvancedSymbolicPlot {
  private AdvancedSymbolicPlot(){}
  public enum Operation { DERIVATIVE, ANTIDERIVATIVE }
  public static final class Result {
    public final String exact, plotExpression;
    private Result(String exact,String plotExpression){this.exact=exact;this.plotExpression=plotExpression;}
  }
  public static Result transform(String source,Operation operation){
    if(operation==null)throw new IllegalArgumentException("Select symbolic operation");
    AdvancedPolynomialCas.Poly input=AdvancedPolynomialCas.parse(source);
    AdvancedPolynomialCas.Poly output=operation==Operation.DERIVATIVE?
       input.derivative():input.antiderivative();
    return new Result((operation==Operation.DERIVATIVE?"d/dx: ":"Integral: ")+output.format()+
            (operation==Operation.ANTIDERIVATIVE?" + C":""),toGraphExpression(output));
  }
  /** Explicit multiplication and rational grouping make exact CAS output readable by the AST. */
  private static String toGraphExpression(AdvancedPolynomialCas.Poly p){
    StringBuilder out=new StringBuilder();
    for(int i=p.degree();i>=0;i--){
      AdvancedPolynomialCas.Q q=p.coefficient(i);
      if(q.n.signum()==0)continue;
      boolean negative=q.n.signum()<0;
      if(out.length()>0)out.append(negative?"-":"+");else if(negative)out.append("-");
      BigInteger abs=q.n.abs();
      if(i==0||!abs.equals(q.d)){
        out.append('(').append(abs);
        if(!q.d.equals(BigInteger.ONE))out.append('/').append(q.d);
        out.append(')');
        if(i>0)out.append('*');
      }
      if(i>0){out.append('x');if(i>1)out.append('^').append(i);}
    }
    return out.length()==0?"0":out.toString();
  }
  /** Elementary real symbolic derivative. The existing engine implements RADIAN
   * derivatives, so DEG/GRAD must be rejected instead of producing wrong plots. */
  public static EnhancedGraphWorkspace plotElementary(EnhancedGraphWorkspace existing,String expression,
      Expression.Angle angle,Map<String,Complex> variables,boolean replace){
    if(angle!=Expression.Angle.RAD || (!replace&&existing!=null&&existing.angleUnit()!=Expression.Angle.RAD))
       throw new IllegalArgumentException("Elementary symbolic derivatives require RAD angle mode");
    String derivative=AdvancedSymbolicDerivative.derivative(expression);
    EnhancedGraphWorkspace next=replace||existing==null?
       new EnhancedGraphWorkspace(angle,variables):EnhancedGraphWorkspace.restoreState(existing.saveState(),variables);
    next.add(derivative);next.scene();return next;
  }
  public static EnhancedGraphWorkspace plot(EnhancedGraphWorkspace existing,String expression,
        Operation operation,Expression.Angle angle,Map<String,Complex> variables,boolean replace){
    Result result=transform(expression,operation);
    EnhancedGraphWorkspace next=replace||existing==null?
      new EnhancedGraphWorkspace(angle,variables):EnhancedGraphWorkspace.restoreState(existing.saveState(),variables);
    next.add(result.plotExpression);next.scene();return next;
  }
}
