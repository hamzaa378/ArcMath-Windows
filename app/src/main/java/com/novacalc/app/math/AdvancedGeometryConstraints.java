package com.novacalc.app.math;
import java.util.*;

/** Bounded Gauss-Newton geometry constraint solver for Advanced only.
 * Solves against a cloned scene, never mutating the original on failure.
 * Supported: FIX, DIST, HORIZ, VERT, COINC, PAR, PERP, ANGLE,
 * EQUAL (segment lengths), MID (midpoint), ONCIRCLE (radius).
 * Requires an explicitly specified rule set. Does not promise global optimality. */
public final class AdvancedGeometryConstraints {
  private AdvancedGeometryConstraints(){}
  private static final int MAX_FREE=10, MAX_RULES=32, MAX_ITER=90;
  private static final class Rule {
    final String type;final String[] a;
    Rule(String type,String[] args){this.type=type;this.a=args;}
  }
  public static final class Solution {
    public final AdvancedGeometryScene scene;public final double maximumError;public final int iterations;
    Solution(AdvancedGeometryScene s,double err,int n){scene=s;maximumError=err;iterations=n;}
    public String report(){return String.format(Locale.ROOT,
      "Constrained scene: %d points / %d iterations\nMaximum constraint residual: %.8g\n"+scene.report(),
      scene.points().size(),iterations,maximumError);}
  }
  private static double number(String text){double n=Double.parseDouble(text);
    if(!Double.isFinite(n)||Math.abs(n)>1e6)throw new IllegalArgumentException("Invalid rule parameter");return n;}
  private static Rule[] parse(AdvancedGeometryScene scene,String text){
    if(text==null||text.length()>5000)throw new IllegalArgumentException("Constraint text length limit");
    ArrayList<Rule> rules=new ArrayList<>();
    for(String line:text.split("\n")){
      String trimmed=line.trim();if(trimmed.isEmpty()||trimmed.startsWith("#"))continue;
      String[] word=trimmed.split("\\s+");String type=word[0].toUpperCase(Locale.ROOT);
      int required;
      switch(type){case "FIX":required=4;break;case "DIST":required=4;break;
        case "HORIZ":case "VERT":case "COINC":required=3;break;
        case "MID":case "ONCIRCLE":required=4;break;
        case "EQUAL":required=5;break;
        case "PAR":case "PERP":required=5;break;
        case "ANGLE":required=5;break;
        default:throw new IllegalArgumentException("Unknown constraint: "+type);}
      if(word.length!=required)throw new IllegalArgumentException(type+" expects "+(required-1)+" arguments");
      for(int i=1;i<required;i++){
        boolean numeric=type.equals("FIX")&&i>=2||type.equals("DIST")&&i==3||
            type.equals("ANGLE")&&i==4||type.equals("ONCIRCLE")&&i==3;
        if(numeric)number(word[i]);else scene.point(word[i]);}
      rules.add(new Rule(type,Arrays.copyOfRange(word,1,required)));
      if(rules.size()>MAX_RULES)throw new IllegalArgumentException("At most 32 constraints per solve");
    }
    if(rules.isEmpty())throw new IllegalArgumentException("Enter at least one constraint");
    return rules.toArray(new Rule[0]);
  }
  private static double[] residuals(AdvancedGeometryScene scene,Rule[] rules){
    ArrayList<Double> residual=new ArrayList<>();
    for(Rule rule:rules){String[] a=rule.a;
      AdvancedGeometryScene.Point p=scene.point(a[0]);
      switch(rule.type){
        case "FIX":residual.add(p.x-number(a[1]));residual.add(p.y-number(a[2]));break;
        case "DIST":residual.add(scene.distance(a[0],a[1])-number(a[2]));break;
        case "MID":{
          AdvancedGeometryScene.Point q=scene.point(a[1]),s=scene.point(a[2]);
          residual.add(p.x-(q.x+s.x)*.5);residual.add(p.y-(q.y+s.y)*.5);break;
        }
        case "ONCIRCLE":{
          AdvancedGeometryScene.Point center=scene.point(a[1]);double radius=number(a[2]);
          if(radius<=0)throw new IllegalArgumentException("ONCIRCLE radius must be positive");
          residual.add(Math.hypot(p.x-center.x,p.y-center.y)-radius);break;
        }
        case "EQUAL":{
          AdvancedGeometryScene.Point b=scene.point(a[1]),c=scene.point(a[2]),d=scene.point(a[3]);
          double first=Math.hypot(p.x-b.x,p.y-b.y),second=Math.hypot(c.x-d.x,c.y-d.y);
          if(first<1e-12||second<1e-12)throw new IllegalArgumentException("EQUAL segments must be nonzero");
          residual.add(first-second);break;
        }
        case "HORIZ":residual.add(scene.point(a[1]).y-p.y);break;
        case "VERT":residual.add(scene.point(a[1]).x-p.x);break;
        case "COINC":residual.add(scene.point(a[1]).x-p.x);residual.add(scene.point(a[1]).y-p.y);break;
        case "PAR":case "PERP":{
          AdvancedGeometryScene.Point b=scene.point(a[1]),c=scene.point(a[2]),d=scene.point(a[3]);
          double ux=b.x-p.x,uy=b.y-p.y,vx=d.x-c.x,vy=d.y-c.y;
          double norm=Math.hypot(ux,uy)*Math.hypot(vx,vy);
          if(norm<1e-12)throw new IllegalArgumentException("Parallel/perpendicular segments must be nondegenerate");
          residual.add(rule.type.equals("PAR")?(ux*vy-uy*vx)/norm:(ux*vx+uy*vy)/norm);break;
        }
        case "ANGLE":{
          AdvancedGeometryScene.Point b=scene.point(a[1]),c=scene.point(a[2]);
          double ux=p.x-b.x,uy=p.y-b.y,vx=c.x-b.x,vy=c.y-b.y;
          double n=Math.hypot(ux,uy)*Math.hypot(vx,vy);
          if(n<1e-12)throw new IllegalArgumentException("Angle rays must be nonzero");
          double target=number(a[3]);if(target<0||target>180)throw new IllegalArgumentException("Angle must be 0..180 degrees");
          double radians=Math.toRadians(target);
          residual.add((ux*vx+uy*vy)/n-Math.cos(radians));break;
        }
      }
    }
    double[] result=new double[residual.size()];
    for(int i=0;i<result.length;i++){result[i]=residual.get(i);if(!Double.isFinite(result[i]))throw new IllegalArgumentException("Nonfinite geometric residual");}
    return result;
  }
  private static double norm(double[] r){double sum=0;for(double value:r)sum+=value*value;return sum;}
  private static double max(double[] r){double maximum=0;for(double value:r)maximum=Math.max(maximum,Math.abs(value));return maximum;}
  private static AdvancedGeometryScene instantiate(String saved,List<String> adjustable,double[] values){
    AdvancedGeometryScene scene=AdvancedGeometryScene.load(saved);
    for(int i=0;i<adjustable.size();i++)scene.putPoint(adjustable.get(i),values[2*i],values[2*i+1]);
    return scene;
  }
  /** Partial-pivot Gaussian elimination for small Levenberg-Marquardt systems. */
  private static double[] linear(double[][] normal,double[] rhs){
    int n=rhs.length;double[][] a=new double[n][n+1];for(int i=0;i<n;i++){
      System.arraycopy(normal[i],0,a[i],0,n);a[i][n]=rhs[i];}
    for(int col=0;col<n;col++){
      int k=col;for(int r=col+1;r<n;r++)if(Math.abs(a[r][col])>Math.abs(a[k][col]))k=r;
      if(Math.abs(a[k][col])<1e-16)throw new IllegalArgumentException("Constraint Jacobian is singular");
      double[] tmp=a[col];a[col]=a[k];a[k]=tmp;
      double div=a[col][col];for(int j=col;j<=n;j++)a[col][j]/=div;
      for(int i=0;i<n;i++){if(i==col)continue;double f=a[i][col];
        for(int j=col;j<=n;j++)a[i][j]-=f*a[col][j];}
    }
    double[] x=new double[n];for(int i=0;i<n;i++)x[i]=a[i][n];return x;
  }
  /** Estimates local degrees of freedom; this is NOT a global uniqueness proof. */
  public static String diagnose(AdvancedGeometryScene source,String specification){
    if(source==null)throw new IllegalArgumentException("Geometry required");
    Rule[] rules=parse(source,specification);
    ArrayList<String> free=new ArrayList<>();for(AdvancedGeometryScene.Point p:source.points())
      if(source.isEditablePoint(p.id))free.add(p.id);
    if(free.isEmpty()||free.size()>MAX_FREE)throw new IllegalArgumentException("Supports 1..10 independent points");
    int n=2*free.size();double[] x=new double[n];
    for(int i=0;i<free.size();i++){
      AdvancedGeometryScene.Point p=source.point(free.get(i));x[2*i]=p.x;x[2*i+1]=p.y;
    }
    String saved=source.save();double[] residual=residuals(source,rules);
    double[][] jac=new double[residual.length][n];
    for(int col=0;col<n;col++){
      double step=1e-5*Math.max(1,Math.abs(x[col]));
      double[] left=x.clone(),right=x.clone();left[col]-=step;right[col]+=step;
      double[] a=residuals(instantiate(saved,free,left),rules);
      double[] b=residuals(instantiate(saved,free,right),rules);
      for(int row=0;row<residual.length;row++)jac[row][col]=(b[row]-a[row])/(2*step);
    }
    int rank=0;double maxMagnitude=0;
    for(double[] row:jac)for(double v:row)maxMagnitude=Math.max(maxMagnitude,Math.abs(v));
    double threshold=Math.max(1e-9,maxMagnitude*1e-7);
    for(int col=0;col<n&&rank<residual.length;col++){
      int pivot=rank;for(int row=rank+1;row<residual.length;row++)
        if(Math.abs(jac[row][col])>Math.abs(jac[pivot][col]))pivot=row;
      if(Math.abs(jac[pivot][col])<=threshold)continue;
      double[] tmp=jac[rank];jac[rank]=jac[pivot];jac[pivot]=tmp;
      double scale=jac[rank][col];for(int j=col;j<n;j++)jac[rank][j]/=scale;
      for(int row=rank+1;row<residual.length;row++){
        double f=jac[row][col];for(int j=col;j<n;j++)jac[row][j]-=f*jac[rank][j];
      }
      rank++;
    }
    return String.format(Locale.ROOT,
      "Local constraint diagnostic: %d free coordinates, Jacobian rank %d, estimated DOF %d, "+
      "%d scalar residuals, current maximum residual %.8g. "+
      "Local linear estimate, not a global rigidity or solvability guarantee.",
      n,rank,n-rank,residual.length,max(residual));
  }

  public static Solution solve(AdvancedGeometryScene source,String specification){
    if(source==null)throw new IllegalArgumentException("Geometry required");
    Rule[] rules=parse(source,specification);
    ArrayList<String> adjustable=new ArrayList<>();for(AdvancedGeometryScene.Point point:source.points())
      if(source.isEditablePoint(point.id))adjustable.add(point.id);
    if(adjustable.isEmpty()||adjustable.size()>MAX_FREE)throw new IllegalArgumentException("Constraints support 1..10 free points");
    String saved=source.save();double[] initial=new double[2*adjustable.size()];
    for(int i=0;i<adjustable.size();i++){
      AdvancedGeometryScene.Point point=source.point(adjustable.get(i));
      initial[2*i]=point.x;initial[2*i+1]=point.y;
    }
    double[] x=initial.clone();AdvancedGeometryScene current=instantiate(saved,adjustable,x);
    double[] r=residuals(current,rules);double error=norm(r),lambda=1e-3;int iteration=0;
    for(;iteration<MAX_ITER&&max(r)>1e-7;iteration++){
      int m=r.length,n=x.length;double[][] jac=new double[m][n];
      for(int col=0;col<n;col++){
        double step=1e-5*Math.max(1,Math.abs(x[col]));double[] plus=x.clone();plus[col]+=step;
        double[] minus=x.clone();minus[col]-=step;
        double[] rp,rm;
        try{rp=residuals(instantiate(saved,adjustable,plus),rules);
            rm=residuals(instantiate(saved,adjustable,minus),rules);}
        catch(RuntimeException bad){throw new IllegalArgumentException("Constraint becomes undefined near "+adjustable.get(col/2),bad);}
        for(int row=0;row<m;row++)jac[row][col]=(rp[row]-rm[row])/(2*step);
      }
      double[][] normal=new double[n][n];double[] grad=new double[n];
      for(int i=0;i<n;i++){
        for(int k=0;k<m;k++)grad[i]-=jac[k][i]*r[k];
        for(int j=0;j<n;j++)for(int k=0;k<m;k++)normal[i][j]+=jac[k][i]*jac[k][j];
        normal[i][i]+=lambda+1e-9;
        grad[i]-=1e-9*(x[i]-initial[i]);
      }
      double[] move=linear(normal,grad);double[] next=x.clone();for(int i=0;i<n;i++)next[i]+=move[i];
      try{AdvancedGeometryScene trial=instantiate(saved,adjustable,next);
        double[] nr=residuals(trial,rules);double nextError=norm(nr);
        if(nextError<error){x=next;current=trial;r=nr;error=nextError;lambda=Math.max(1e-9,lambda*.3);}
        else lambda=Math.min(1e12,lambda*7);
      }catch(RuntimeException failure){lambda=Math.min(1e12,lambda*10);}
      if(lambda>=1e11)break;
    }
    double maximum=max(r);
    if(maximum>2e-5)throw new IllegalArgumentException(String.format(Locale.ROOT,
      "Constraints are incompatible or did not converge (max residual %.6g); source scene preserved",maximum));
    return new Solution(current,maximum,iteration);
  }
}
