package com.novacalc.app.math;

import java.util.Locale;

/** Diagnostics for Advanced-only polynomial least squares. Fitted coefficients
 * use the same centered/scaled basis as AdvancedRegressionLab; no refitting
 * through an unstable unscaled Vandermonde system. Observational diagnostics
 * are descriptive and do not establish causation or model validity. */
public final class AdvancedRegressionDiagnostics {
  private AdvancedRegressionDiagnostics() {}
  public static final class Result {
    public final AdvancedRegressionLab.Fit model;
    public final double[] x,y,predicted,residual,leverage,standardized,cooks;
    public final double r2, adjustedR2, sse, standardError, press, loocvRmse, aic, bic;
    private Result(AdvancedRegressionLab.Fit m,double[] xx,double[] yy,double[] pp,double[] rr,
                   double[] h,double[] sr,double[] cd,double r2,double ar2,double sse,
                   double se,double press,double cv,double aic,double bic){
      model=m;x=xx;y=yy;predicted=pp;residual=rr;leverage=h;standardized=sr;cooks=cd;
      this.r2=r2;adjustedR2=ar2;this.sse=sse;standardError=se;
      this.press=press;loocvRmse=cv;this.aic=aic;this.bic=bic;
    }
    public String report(){
      int influential=0;double maximum=0;int index=-1;
      for(int i=0;i<cooks.length;i++)if(Double.isFinite(cooks[i])){
        if(cooks[i]>4.0/x.length)influential++;
        if(cooks[i]>maximum){maximum=cooks[i];index=i;}
      }
      return String.format(Locale.ROOT,
        "Advanced polynomial diagnostics (degree %d, n=%d)\nR² = %.9g  Adjusted R² = %.9g\n"+
        "Residual standard error = %.9g\nSSE = %.9g\nPRESS = %.9g  LOOCV RMSE = %.9g\n"+
        "AIC = %.9g  BIC = %.9g\n"+
        "Cook's D > 4/n: %d rows; largest D = %.6g at row %d\n"+
        "LOOCV is calculated analytically using leverage; high leverage makes it unstable. " +
        "AIC/BIC assume Gaussian errors. Check residual patterns and study assumptions.",
        model.coefficients.length-1,x.length,r2,adjustedR2,standardError,sse,press,
        loocvRmse,aic,bic,influential,maximum,index+1);
    }
    public String csv(){StringBuilder out=new StringBuilder("row,x,observed,predicted,residual,leverage,standardized_residual,cooks_d\n");
      for(int i=0;i<x.length;i++)out.append(i+1).append(',').append(x[i]).append(',')
        .append(y[i]).append(',').append(predicted[i]).append(',').append(residual[i]).append(',')
        .append(leverage[i]).append(',').append(standardized[i]).append(',').append(cooks[i]).append('\n');
      return out.toString();
    }
    /** Approximate Student-t intervals conditional on the specified polynomial
     * model, independent Gaussian errors and full-rank design. */
    public String predictionInterval(double at,double confidence){
      if(!Double.isFinite(at)||!Double.isFinite(confidence)||confidence<=.5||confidence>=1)
        throw new IllegalArgumentException("Finite x and confidence between 0.5 and 1 required");
      int n=x.length,p=model.coefficients.length;
      if(!(standardError>=0))throw new IllegalArgumentException("Undefined residual standard error");
      double[][] gram=new double[p][p];
      for(int i=0;i<n;i++){
        double t=(x[i]-model.origin)/model.scale;double[] power=basis(t,p);
        for(int j=0;j<p;j++)for(int k=0;k<p;k++)gram[j][k]+=power[j]*power[k];
      }
      double[] target=basis((at-model.origin)/model.scale,p);
      double[] solution=linear(gram,target);double h=0;
      for(int j=0;j<p;j++)h+=target[j]*solution[j];
      if(!Double.isFinite(h)||h< -1e-7)throw new IllegalArgumentException("Prediction design is ill-conditioned");
      h=Math.max(0,h);
      double fit=model.predict(at),critical=AdvancedInferenceLab.quantile(
        AdvancedInferenceLab.Family.STUDENT_T,(1+confidence)/2,n-p,0);
      double meanHalf=critical*standardError*Math.sqrt(h),predictionHalf=critical*standardError*Math.sqrt(1+h);
      return String.format(Locale.ROOT,
        "At x=%.9g: ŷ=%.9g\n%.3g%% mean-response interval: [%.9g, %.9g]\n"+
        "%.3g%% new-observation prediction interval: [%.9g, %.9g]\n"+
        "Intervals are conditional on independent, homoscedastic Gaussian errors and fixed degree.",
        at,fit,confidence*100,fit-meanHalf,fit+meanHalf,confidence*100,fit-predictionHalf,fit+predictionHalf);
    }
  }
  private static double[] basis(double t,int p){double[] out=new double[p];out[0]=1;
    for(int j=1;j<p;j++)out[j]=out[j-1]*t;return out;}
  private static double[] linear(double[][] gram,double[] rhs){int n=rhs.length;double[][] a=new double[n][n+1];
    for(int i=0;i<n;i++){System.arraycopy(gram[i],0,a[i],0,n);a[i][n]=rhs[i];}
    for(int j=0;j<n;j++){int pivot=j;for(int k=j+1;k<n;k++)if(Math.abs(a[k][j])>Math.abs(a[pivot][j]))pivot=k;
      if(Math.abs(a[pivot][j])<1e-12)throw new IllegalArgumentException("Ill-conditioned design matrix");
      double[] tmp=a[j];a[j]=a[pivot];a[pivot]=tmp;
      double d=a[j][j];for(int k=j;k<=n;k++)a[j][k]/=d;
      for(int i=0;i<n;i++)if(i!=j){double f=a[i][j];for(int k=j;k<=n;k++)a[i][k]-=f*a[j][k];}}
    double[] x=new double[n];for(int i=0;i<n;i++)x[i]=a[i][n];return x;}
  public static Result analyze(double[] x,double[] y,int degree){
    if(x==null||y==null||degree<1||degree>5||x.length!=y.length||x.length<degree+3||x.length>2000)
      throw new IllegalArgumentException("Use matching 4..2000 values, with at least degree+3 observations");
    AdvancedRegressionLab.Fit fit=AdvancedRegressionLab.polynomial(x,y,degree);
    int n=x.length,p=degree+1;
    double[][] q=new double[p][n];
    for(int j=0;j<p;j++){
      for(int i=0;i<n;i++)q[j][i]=Math.pow((x[i]-fit.origin)/fit.scale,j);
      for(int twice=0;twice<2;twice++)for(int k=0;k<j;k++){
        double dot=0;for(int i=0;i<n;i++)dot+=q[k][i]*q[j][i];
        for(int i=0;i<n;i++)q[j][i]-=dot*q[k][i];
      }
      double norm=0;for(int i=0;i<n;i++)norm+=q[j][i]*q[j][i];norm=Math.sqrt(norm);
      if(norm<1e-9)throw new IllegalArgumentException("Rank deficient diagnostic design");
      for(int i=0;i<n;i++)q[j][i]/=norm;
    }
    double[] xx=x.clone(),yy=y.clone(),pred=new double[n],res=new double[n],lev=new double[n],stan=new double[n],cook=new double[n];
    double avg=0;for(double val:y)avg+=val;avg/=n;
    double sse=0,sst=0;
    for(int i=0;i<n;i++){
      pred[i]=fit.predict(x[i]);res[i]=y[i]-pred[i];sse+=res[i]*res[i];sst+=(y[i]-avg)*(y[i]-avg);
      for(int j=0;j<p;j++)lev[i]+=q[j][i]*q[j][i];
      if(lev[i]>1+1e-7)throw new IllegalArgumentException("Invalid fit leverage");
      lev[i]=Math.max(0,Math.min(1,lev[i]));
    }
    double mse=sse/(n-p),se=Math.sqrt(mse),press=0;
    for(int i=0;i<n;i++){
      double denom=1-lev[i];
      if(denom<1e-8)throw new IllegalArgumentException("LOOCV undefined due to near-unit leverage");
      press+=Math.pow(res[i]/denom,2);
      stan[i]=se>1e-13?res[i]/(se*Math.sqrt(denom)):Double.NaN;
      cook[i]=mse>1e-24?(res[i]*res[i]/(p*mse))*lev[i]/(denom*denom):Double.NaN;
    }
    if(!Double.isFinite(press))throw new IllegalArgumentException("Unstable cross-validation residuals");
    double r2=sst>1e-20?1-sse/sst:Double.NaN;
    double adj=Double.isFinite(r2)?1-(1-r2)*(n-1.0)/(n-p):Double.NaN;
    double logResidualVariance=Math.log(Math.max(sse/n,1e-300));
    return new Result(fit,xx,yy,pred,res,lev,stan,cook,r2,adj,sse,se,press,Math.sqrt(press/n),
      n*(Math.log(2*Math.PI)+1+logResidualVariance)+2*p,
      n*(Math.log(2*Math.PI)+1+logResidualVariance)+p*Math.log(n));
  }
}
