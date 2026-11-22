package com.novacalc.app.math;
import java.util.*;

/** Advanced-only polynomial and binary logistic regression, with bounded inputs
 * and stable centered/scaled polynomial basis. Results are predictive fits,
 * not evidence of causation or calibrated medical/financial probabilities. */
public final class AdvancedRegressionLab {
  private AdvancedRegressionLab(){}
  public static final class Fit {
    public final String kind;public final double[] coefficients;
    public final double origin,scale,score,rmse;
    private final boolean logistic;
    Fit(String kind,double[] coeff,double origin,double scale,double score,double rmse,boolean log){
      this.kind=kind;coefficients=coeff;this.origin=origin;this.scale=scale;this.score=score;this.rmse=rmse;logistic=log;
    }
    public double predict(double x){double t=(x-origin)/scale,y=0;
      for(int i=coefficients.length-1;i>=0;i--)y=y*t+coefficients[i];
      return logistic?sigmoid(y):y;
    }
    public String report(){StringBuilder b=new StringBuilder(kind+"\nCentered/scaled t = (x - "+origin+") / "+scale+
      "\nCoefficients (ascending powers of t): "+Arrays.toString(coefficients));
      if(logistic)b.append("\nRegularized log loss: ").append(score);
      else b.append("\nR²: ").append(score).append("\nRMSE: ").append(rmse);
      b.append("\nDo not extrapolate far beyond training data.");return b.toString();
    }
    public String csv(double from,double to,int rows){if(rows<2||rows>401||!(to>from))throw new IllegalArgumentException("Grid 2..401, increasing bounds");
      StringBuilder out=new StringBuilder("x,prediction\n");for(int i=0;i<rows;i++){
        double x=from+(to-from)*i/(rows-1.0);out.append(x).append(',').append(predict(x)).append('\n');}
      return out.toString();
    }
  }
  private static void check(double[] x,double[] y,int minimum){
    if(x==null||y==null||x.length!=y.length||x.length<minimum||x.length>2000)
      throw new IllegalArgumentException("Paired x/y vectors require "+minimum+"..2000 observations");
    for(int i=0;i<x.length;i++)if(!Double.isFinite(x[i])||!Double.isFinite(y[i])||Math.abs(x[i])>1e12||Math.abs(y[i])>1e12)
      throw new IllegalArgumentException("Nonfinite or extreme regression input");
  }
  private static double sigmoid(double z){if(z>=0){double q=Math.exp(-z);return 1/(1+q);}double q=Math.exp(z);return q/(1+q);}
  private static double[] solve(double[][] matrix,double[] rhs){
    int n=rhs.length;double[][] a=new double[n][n+1];for(int i=0;i<n;i++){
      System.arraycopy(matrix[i],0,a[i],0,n);a[i][n]=rhs[i];}
    for(int k=0;k<n;k++){
      int pivot=k;for(int row=k+1;row<n;row++)if(Math.abs(a[row][k])>Math.abs(a[pivot][k]))pivot=row;
      if(Math.abs(a[pivot][k])<1e-13)throw new IllegalArgumentException("Rank deficient regression design");
      double[] swap=a[k];a[k]=a[pivot];a[pivot]=swap;
      double leading=a[k][k];for(int j=k;j<=n;j++)a[k][j]/=leading;
      for(int row=0;row<n;row++)if(row!=k){double amount=a[row][k];
        for(int j=k;j<=n;j++)a[row][j]-=amount*a[k][j];}
    }
    double[] solution=new double[n];for(int i=0;i<n;i++)solution[i]=a[i][n];return solution;
  }
  public static Fit polynomial(double[] x,double[] y,int degree){
    if(degree<1||degree>5)throw new IllegalArgumentException("Polynomial degree 1..5");check(x,y,degree+2);
    double mean=0;for(double a:x)mean+=a;mean/=x.length;
    double scale=0;for(double a:x)scale=Math.max(scale,Math.abs(a-mean));
    if(scale<1e-12)throw new IllegalArgumentException("X must vary");
    int cols=degree+1,n=x.length;
    double[][] q=new double[cols][n],r=new double[cols][cols];
    for(int j=0;j<cols;j++){
      for(int i=0;i<n;i++)q[j][i]=Math.pow((x[i]-mean)/scale,j);
      // Modified Gram Schmidt with reorthogonalization, to reduce the
      // Vandermonde conditioning problem at degree 5.
      for(int iteration=0;iteration<2;iteration++)for(int k=0;k<j;k++){
        double dot=0;for(int i=0;i<n;i++)dot+=q[k][i]*q[j][i];r[k][j]+=dot;
        for(int i=0;i<n;i++)q[j][i]-=dot*q[k][i];
      }
      double norm=0;for(int i=0;i<n;i++)norm+=q[j][i]*q[j][i];norm=Math.sqrt(norm);
      if(norm<1e-9)throw new IllegalArgumentException("Polynomial fit is rank deficient");
      r[j][j]=norm;for(int i=0;i<n;i++)q[j][i]/=norm;
    }
    double[] rhs=new double[cols];for(int j=0;j<cols;j++)for(int i=0;i<n;i++)rhs[j]+=q[j][i]*y[i];
    double[] coeff=new double[cols];for(int k=cols-1;k>=0;k--){double v=rhs[k];for(int j=k+1;j<cols;j++)v-=r[k][j]*coeff[j];coeff[k]=v/r[k][k];}
    double average=0;for(double value:y)average+=value;average/=n;
    double ss=0,sst=0;Fit candidate=new Fit("Polynomial degree "+degree,coeff,mean,scale,0,0,false);
    for(int i=0;i<n;i++){ss+=Math.pow(candidate.predict(x[i])-y[i],2);sst+=Math.pow(y[i]-average,2);}
    return new Fit(candidate.kind,coeff,mean,scale,sst<=1e-20?Double.NaN:1-ss/sst,Math.sqrt(ss/n),false);
  }
  public static Fit logistic(double[] x,double[] y,double ridge){
    check(x,y,6);if(!Double.isFinite(ridge)||ridge<1e-6||ridge>100)
      throw new IllegalArgumentException("Logistic L2 penalty must be within 1e-6..100");
    int positive=0;for(double value:y){if(value!=0&&value!=1)
      throw new IllegalArgumentException("Logistic labels must be 0 or 1");if(value==1)positive++;}
    if(positive<2||positive>x.length-2)throw new IllegalArgumentException("Both classes need at least 2 records");
    double origin=0;for(double value:x)origin+=value;origin/=x.length;
    double scale=0;for(double value:x)scale=Math.max(scale,Math.abs(value-origin));
    if(scale<1e-12)throw new IllegalArgumentException("X must vary");
    double b0=Math.log((positive+.5)/(x.length-positive+.5)),b1=0;
    for(int iteration=0;iteration<150;iteration++){
      double g0=0,g1=-ridge*b1,h00=0,h01=0,h11=ridge;
      for(int i=0;i<x.length;i++){
        double t=(x[i]-origin)/scale,p=sigmoid(b0+b1*t),w=Math.max(1e-9,p*(1-p));
        g0+=y[i]-p;g1+=(y[i]-p)*t;h00+=w;h01+=w*t;h11+=w*t*t;
      }
      double determinant=h00*h11-h01*h01;
      if(determinant<1e-15)throw new IllegalArgumentException("Logistic Hessian ill-conditioned");
      double step0=(h11*g0-h01*g1)/determinant,step1=(h00*g1-h01*g0)/determinant;
      double max=Math.max(Math.abs(step0),Math.abs(step1));
      double damping=max>2?2/max:1;b0+=damping*step0;b1+=damping*step1;
      if(max<1e-9)break;
    }
    double loss=.5*ridge*b1*b1;
    for(int i=0;i<x.length;i++){double p=sigmoid(b0+b1*(x[i]-origin)/scale);
      loss-=y[i]*Math.log(Math.max(1e-15,p))+(1-y[i])*Math.log(Math.max(1e-15,1-p));}
    return new Fit("Binary logistic regression",new double[]{b0,b1},origin,scale,loss/x.length,Double.NaN,true);
  }
}
