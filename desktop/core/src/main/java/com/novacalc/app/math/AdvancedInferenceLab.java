package com.novacalc.app.math;
import java.util.*;

/** Advanced-only probability and inference. Stable incomplete gamma/beta functions;
 * all tests explicitly distinguish one-sided from two-sided p values. */
public final class AdvancedInferenceLab {
    private AdvancedInferenceLab(){}
    private static final double[] L={0.99999999999980993,676.5203681218851,-1259.1392167224028,
      771.32342877765313,-176.61502916214059,12.507343278686905,-0.13857109526572012,
      9.9843695780195716e-6,1.5056327351493116e-7};
    public static double logGamma(double z){
      if(!Double.isFinite(z)||z<=0)throw new IllegalArgumentException("Shape must be positive");
      if(z<.5)return Math.log(Math.PI)-Math.log(Math.sin(Math.PI*z))-logGamma(1-z);
      double x=L[0];z-=1;for(int i=1;i<L.length;i++)x+=L[i]/(z+i);
      double t=z+7.5;return .5*Math.log(2*Math.PI)+(z+.5)*Math.log(t)-t+Math.log(x);
    }
    public static double regularGammaP(double a,double x){
      if(!(a>0)||!Double.isFinite(a)||x<0||!Double.isFinite(x))throw new IllegalArgumentException("Gamma domain");
      if(x==0)return 0;
      if(x>=a+1)return 1-regularGammaQ(a,x);
      double sum=1/a,term=sum;
      for(int n=1;n<1000;n++){term*=x/(a+n);sum+=term;if(Math.abs(term)<Math.abs(sum)*1e-14)break;}
      return clamp(sum*Math.exp(-x+a*Math.log(x)-logGamma(a)));
    }
    public static double regularGammaQ(double a,double x){
      if(!(a>0)||!Double.isFinite(a)||x<0||!Double.isFinite(x))throw new IllegalArgumentException("Gamma domain");
      if(x==0)return 1;
      if(x<a+1)return 1-regularGammaP(a,x);
      double b=x+1-a,c=1/1e-300,d=1/b,h=d;
      for(int i=1;i<=1000;i++){
        double an=-i*(i-a);b+=2;d=an*d+b;if(Math.abs(d)<1e-300)d=1e-300;
        c=b+an/c;if(Math.abs(c)<1e-300)c=1e-300;
        d=1/d;double delta=d*c;h*=delta;if(Math.abs(delta-1)<2e-14)break;
      }
      return clamp(Math.exp(-x+a*Math.log(x)-logGamma(a))*h);
    }
    private static double betaCF(double a,double b,double x){
      double qab=a+b,qap=a+1,qam=a-1,c=1,d=1-qab*x/qap;
      if(Math.abs(d)<1e-300)d=1e-300;d=1/d;double h=d;
      for(int m=1;m<=600;m++){
        int m2=2*m;double aa=m*(b-m)*x/((qam+m2)*(a+m2));
        d=1+aa*d;if(Math.abs(d)<1e-300)d=1e-300;c=1+aa/c;if(Math.abs(c)<1e-300)c=1e-300;
        d=1/d;h*=d*c;
        aa=-(a+m)*(qab+m)*x/((a+m2)*(qap+m2));
        d=1+aa*d;if(Math.abs(d)<1e-300)d=1e-300;c=1+aa/c;if(Math.abs(c)<1e-300)c=1e-300;
        d=1/d;double delta=d*c;h*=delta;if(Math.abs(delta-1)<2e-14)break;
      }return h;
    }
    public static double regularBeta(double a,double b,double x){
      if(!(a>0&&b>0)||!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(x)||x<0||x>1)
        throw new IllegalArgumentException("Beta domain");
      if(x==0)return 0;if(x==1)return 1;
      double bt=Math.exp(logGamma(a+b)-logGamma(a)-logGamma(b)+a*Math.log(x)+b*Math.log1p(-x));
      return clamp(x<(a+1)/(a+b+2)?bt*betaCF(a,b,x)/a:1-bt*betaCF(b,a,1-x)/b);
    }
    private static double clamp(double v){return Math.max(0,Math.min(1,v));}
    public enum Family { NORMAL, STUDENT_T, CHI_SQUARE, F, BINOMIAL, POISSON, EXPONENTIAL, GAMMA, BETA, LOGNORMAL, WEIBULL }
    public static double cdf(Family family,double x,double a,double b){
      if(!Double.isFinite(x)||!Double.isFinite(a)||!Double.isFinite(b))throw new IllegalArgumentException("Finite inputs required");
      switch(family){
        case NORMAL: if(!(b>0))throw new IllegalArgumentException("Standard deviation > 0");return normal((x-a)/b);
        case STUDENT_T: if(!(a>0))throw new IllegalArgumentException("Degrees of freedom > 0");
          return x>=0?1-.5*regularBeta(a/2,.5,a/(a+x*x)):.5*regularBeta(a/2,.5,a/(a+x*x));
        case CHI_SQUARE: if(!(a>0))throw new IllegalArgumentException("Degrees of freedom > 0");return x<=0?0:regularGammaP(a/2,x/2);
        case F: if(!(a>0&&b>0))throw new IllegalArgumentException("Degrees of freedom > 0");return x<=0?0:regularBeta(a/2,b/2,a*x/(a*x+b));
        case EXPONENTIAL: if(!(a>0))throw new IllegalArgumentException("Rate > 0");return x<=0?0:-Math.expm1(-a*x);
        case GAMMA: if(!(a>0&&b>0))throw new IllegalArgumentException("Shape and scale > 0");return x<=0?0:regularGammaP(a,x/b);
        case BETA: return x<=0?0:x>=1?1:regularBeta(a,b,x);
        case LOGNORMAL: if(!(b>0))throw new IllegalArgumentException("Lognormal log-space SD must be positive");
          return x<=0?0:normal((Math.log(x)-a)/b);
        case WEIBULL: if(!(a>0&&b>0))throw new IllegalArgumentException("Weibull shape and scale must be positive");
          return x<=0?0:-Math.expm1(-Math.pow(x/b,a));
        case BINOMIAL: {
          int n=integer(a,0,2000);if(b<0||b>1)throw new IllegalArgumentException("Probability must be in [0,1]");
          if(x<0)return 0;if(x>=n)return 1;int k=(int)Math.floor(x);
          if(b==0)return 1;if(b==1)return k<n?0:1;
          return regularBeta(n-k,k+1,1-b);
        }
        case POISSON: {
          if(a<0)throw new IllegalArgumentException("Mean must be nonnegative");
          if(x<0)return 0;if(a==0)return 1;int k=(int)Math.min(100000,Math.floor(x));
          return regularGammaQ(k+1,a);
        }
        default:throw new IllegalArgumentException("Unknown distribution");
      }
    }
    public static double pdf(Family family,double x,double a,double b){
      if(!Double.isFinite(x)||!Double.isFinite(a)||!Double.isFinite(b))throw new IllegalArgumentException("Finite inputs required");
      switch(family){
        case NORMAL: if(!(b>0))throw new IllegalArgumentException("Standard deviation > 0");double z=(x-a)/b;return Math.exp(-.5*z*z)/(Math.sqrt(2*Math.PI)*b);
        case STUDENT_T: if(!(a>0))throw new IllegalArgumentException("Degrees of freedom >0");return Math.exp(logGamma((a+1)/2)-logGamma(a/2))/(Math.sqrt(a*Math.PI))*Math.pow(1+x*x/a,-(a+1)/2);
        case CHI_SQUARE: if(!(a>0))throw new IllegalArgumentException("Degrees of freedom >0");return x<0?0:Math.exp((a/2-1)*Math.log(Math.max(1e-300,x))-x/2-(a/2)*Math.log(2)-logGamma(a/2));
        case F: if(!(a>0&&b>0))throw new IllegalArgumentException("Degrees of freedom >0");return x<=0?0:Math.exp(.5*a*Math.log(a/b)+(.5*a-1)*Math.log(x)-((a+b)/2)*Math.log1p(a*x/b)+logGamma((a+b)/2)-logGamma(a/2)-logGamma(b/2));
        case EXPONENTIAL: if(!(a>0))throw new IllegalArgumentException("Rate >0");return x<0?0:a*Math.exp(-a*x);
        case GAMMA: if(!(a>0&&b>0))throw new IllegalArgumentException("Shape and scale >0");return x<=0?0:Math.exp((a-1)*Math.log(x)-x/b-logGamma(a)-a*Math.log(b));
        case BETA: if(!(a>0&&b>0))throw new IllegalArgumentException("Shape parameters >0");return x<=0||x>=1?0:Math.exp((a-1)*Math.log(x)+(b-1)*Math.log1p(-x)-logGamma(a)-logGamma(b)+logGamma(a+b));
        case LOGNORMAL: if(!(b>0))throw new IllegalArgumentException("Lognormal log-space SD must be positive");
          if(x<=0)return 0;double lx=(Math.log(x)-a)/b;
          return Math.exp(-.5*lx*lx)/(x*b*Math.sqrt(2*Math.PI));
        case WEIBULL: if(!(a>0&&b>0))throw new IllegalArgumentException("Weibull shape and scale must be positive");
          if(x<0)return 0;if(x==0)return a<1?Double.POSITIVE_INFINITY:a==1?1/b:0;
          return (a/b)*Math.pow(x/b,a-1)*Math.exp(-Math.pow(x/b,a));
        case BINOMIAL: {int n=integer(a,0,2000),k=(int)Math.rint(x);if(k!=x||k<0||k>n)return 0;
          if(b<0||b>1)throw new IllegalArgumentException("Probability in [0,1]");
          if(b==0)return k==0?1:0;if(b==1)return k==n?1:0;
          return Math.exp(logGamma(n+1)-logGamma(k+1)-logGamma(n-k+1)+k*Math.log(b)+(n-k)*Math.log1p(-b));}
        case POISSON: {if(a<0)throw new IllegalArgumentException("Mean nonnegative");int k=(int)Math.rint(x);if(k!=x||k<0)return 0;
          if(a==0)return k==0?1:0;return Math.exp(k*Math.log(a)-a-logGamma(k+1));}
        default:throw new IllegalArgumentException("Unknown distribution");
      }
    }
    private static int integer(double n,int lo,int hi){if(n!=Math.rint(n)||n<lo||n>hi)
      throw new IllegalArgumentException("Integer parameter outside supported range");return (int)n;}
    /** Abramowitz-Stegun erf approximation; normal CDF error about 1e-7. */
    public static double normal(double x){double z=Math.abs(x)/Math.sqrt(2),t=1/(1+.3275911*z);
      double erf=1-(((((1.061405429*t-1.453152027)*t)+1.421413741)*t-.284496736)*t+.254829592)*t*Math.exp(-z*z);
      return clamp(.5*(1+Math.copySign(erf,x)));}
    public static double quantile(Family family,double p,double a,double b){
      if(!Double.isFinite(p)||p<=0||p>=1)throw new IllegalArgumentException("Use 0 < probability < 1");
      double lo=-1,hi=1;switch(family){case NORMAL:lo=a-8*b;hi=a+8*b;break;
        case STUDENT_T:lo=-1;hi=1;break;case BETA:lo=0;hi=1;break;
        default:lo=0;hi=1;
      }
      for(int i=0;i<128&&cdf(family,lo,a,b)>p;i++)lo=lo<0?lo*2:lo-1;
      for(int i=0;i<128&&cdf(family,hi,a,b)<p;i++)hi=hi<=0?1:hi*2;
      if(cdf(family,hi,a,b)<p||cdf(family,lo,a,b)>p)throw new IllegalArgumentException("Quantile outside numerical bounds");
      for(int i=0;i<110;i++){double mid=lo+(hi-lo)/2;
        if(cdf(family,mid,a,b)<p)lo=mid;else hi=mid;}
      if(family==Family.BINOMIAL||family==Family.POISSON){
        // Invert a step CDF on integer support. Floating bisection can return
        // k+ε at an exact probability jump, incorrectly rounding to k+1.
        int left=(int)Math.max(0,Math.floor(lo)-1),right=(int)Math.ceil(hi)+2;
        if(family==Family.BINOMIAL)right=Math.min((int)a,right);
        while(left<right){int mid=left+(right-left)/2;
          if(cdf(family,mid,a,b)+1e-13>=p)right=mid;else left=mid+1;}
        return left;
      }
      return (lo+hi)/2;
    }
    public static String distributionCurve(Family f,double a,double b,double lo,double hi,int n){
      if(!(hi>lo)||!Double.isFinite(hi-lo)||n<10||n>401)throw new IllegalArgumentException("Curve needs increasing bounds and 10..401 points");
      StringBuilder csv=new StringBuilder("x,pdf,cdf\n");
      for(int i=0;i<n;i++){double x=lo+(hi-lo)*i/(n-1.0);
        csv.append(x).append(',').append(pdf(f,x,a,b)).append(',').append(cdf(f,x,a,b)).append('\n');}
      return csv.toString();
    }
    public static double[] parseData(String raw){
      if(raw==null||raw.length()>12000)throw new IllegalArgumentException("Data list too long");
      String[] words=raw.trim().split("[,;\s]+",-1);
      if(words.length<2||words.length>2000)throw new IllegalArgumentException("Provide 2 to 2000 numeric values");
      double[] values=new double[words.length];for(int i=0;i<words.length;i++){
        values[i]=Double.parseDouble(words[i]);if(!Double.isFinite(values[i])||Math.abs(values[i])>1e12)
          throw new IllegalArgumentException("Nonfinite or extreme sample value");}
      return values;
    }
    public static final class Result {
      public final String name;public final double statistic,df,pValue,estimate,standardError;
      Result(String name,double stat,double df,double p,double estimate,double se){this.name=name;statistic=stat;this.df=df;pValue=p;this.estimate=estimate;standardError=se;}
      public String report(){String tail=name.contains("Chi-square")||name.contains("ANOVA")?"Upper-tail":"Two-sided";
        return String.format(Locale.ROOT,"%s\nStatistic = %.10g\ndf = %.10g\n%s p = %.10g\nEstimate = %.10g\nSE = %.10g\nInterpret with study design and assumptions; a p-value is not an effect size.",
          name,statistic,df,tail,pValue,estimate,standardError)+
          (tail.equals("Two-sided")&&Double.isFinite(standardError)&&Double.isFinite(df)&&df>0?
            String.format(Locale.ROOT,"\n95%% t interval: [%.10g, %.10g]",
              estimate-quantile(Family.STUDENT_T,.975,df,0)*standardError,
              estimate+quantile(Family.STUDENT_T,.975,df,0)*standardError):"");}
    }
    private static double mean(double[] x){double m=0;for(double v:x)m+=v;return m/x.length;}
    private static double variance(double[] x,double m){double s=0;for(double v:x)s+=(v-m)*(v-m);return s/(x.length-1);}
    public static Result oneSampleT(double[] values,double nullMean){
      if(values.length<2||!Double.isFinite(nullMean))throw new IllegalArgumentException("At least 2 samples required");
      double m=mean(values),v=variance(values,m);if(v<=0)throw new IllegalArgumentException("Sample variance must be positive");
      double se=Math.sqrt(v/values.length),t=(m-nullMean)/se,df=values.length-1;
      return new Result("One-sample t test",t,df,clamp(2*(1-cdf(Family.STUDENT_T,Math.abs(t),df,0))),m,se);
    }
    public static Result twoSampleWelch(double[] first,double[] second){
      if(first.length<2||second.length<2)throw new IllegalArgumentException("Two samples each require at least 2 values");
      double a=mean(first),b=mean(second),va=variance(first,a)/first.length,vb=variance(second,b)/second.length;
      if(va+vb<=0)throw new IllegalArgumentException("Nonzero variance required");
      double df=(va+vb)*(va+vb)/(va*va/(first.length-1)+vb*vb/(second.length-1));
      double se=Math.sqrt(va+vb),t=(a-b)/se;
      return new Result("Independent Welch t test",t,df,clamp(2*(1-cdf(Family.STUDENT_T,Math.abs(t),df,0))),a-b,se);
    }
    public static Result pairedT(double[] a,double[] b){if(a.length!=b.length)throw new IllegalArgumentException("Paired lengths differ");
      double[] differences=new double[a.length];for(int i=0;i<a.length;i++)differences[i]=a[i]-b[i];
      Result r=oneSampleT(differences,0);return new Result("Paired t test",r.statistic,r.df,r.pValue,r.estimate,r.standardError);
    }
    public static Result chiSquareGoodness(double[] observed,double[] expected){
      if(observed.length!=expected.length||observed.length<2)throw new IllegalArgumentException("Counts length mismatch");
      double statistic=0,obs=0,exp=0;for(int i=0;i<observed.length;i++){
        if(!Double.isFinite(observed[i])||!Double.isFinite(expected[i])||observed[i]<0||expected[i]<=0)
          throw new IllegalArgumentException("Observed >=0, expected >0");
        obs+=observed[i];exp+=expected[i];statistic+=Math.pow(observed[i]-expected[i],2)/expected[i];}
      if(Math.abs(obs-exp)>1e-6*Math.max(1,obs))throw new IllegalArgumentException("Expected counts must sum to observed total");
      double df=observed.length-1;return new Result("Chi-square goodness of fit",statistic,df,regularGammaQ(df/2,statistic/2),obs,Double.NaN);
    }
    public static Result oneWayAnova(double[][] groups){
      if(groups.length<2||groups.length>20)throw new IllegalArgumentException("Use 2 to 20 groups");
      double total=0;int n=0;double[] means=new double[groups.length];
      for(int k=0;k<groups.length;k++){if(groups[k].length<2)throw new IllegalArgumentException("Each group needs ≥2 values");
        means[k]=mean(groups[k]);total+=means[k]*groups[k].length;n+=groups[k].length;}
      double grand=total/n,between=0,within=0;for(int k=0;k<groups.length;k++){
        between+=groups[k].length*Math.pow(means[k]-grand,2);
        for(double v:groups[k])within+=(v-means[k])*(v-means[k]);}
      if(within<=0)throw new IllegalArgumentException("Within-group variance must be positive");
      double df1=groups.length-1,df2=n-groups.length,f=(between/df1)/(within/df2);
      return new Result("One-way ANOVA F test",f,df1,1-cdf(Family.F,f,df1,df2),grand,Math.sqrt(within/df2));
    }
}
