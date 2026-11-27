package com.novacalc.app.math;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/** Advanced-only descriptive and inferential statistics. These approximate
 * tests must be interpreted with their design and independence assumptions. */
public final class AdvancedStatisticalExtensions {
  private AdvancedStatisticalExtensions() {}
  private static void validate(double[] x,int minimum){
    if(x==null||x.length<minimum||x.length>2000)throw new IllegalArgumentException("Use "+minimum+"..2000 sample values");
    for(double v:x)if(!Double.isFinite(v)||Math.abs(v)>1e12)throw new IllegalArgumentException("Nonfinite or extreme sample");
  }
  public static final class Correlation {
    public final String kind;public final int n;public final double r,twoSidedP,ciLower,ciUpper;
    Correlation(String name,int n,double r,double p,double lo,double hi){kind=name;this.n=n;this.r=r;twoSidedP=p;ciLower=lo;ciUpper=hi;}
    public String report(){return String.format(Locale.ROOT,
      "%s (n=%d)\nr = %.9g\nTwo-sided approximate p = %.9g\n95%% interval: [%.9g, %.9g]\n"+
      "Pearson assumes independent paired observations; Spearman p-value/interval are large-sample approximations, especially with ties.",
      kind,n,r,twoSidedP,ciLower,ciUpper);}
  }
  private static double[] midRanks(double[] x){int n=x.length;Integer[] indices=new Integer[n];for(int i=0;i<n;i++)indices[i]=i;
    Arrays.sort(indices,(a,b)->Double.compare(x[a],x[b]));
    double[] result=new double[n];int start=0;while(start<n){int end=start+1;
      while(end<n&&x[indices[end]]==x[indices[start]])end++;
      double rank=(start+end+1)/2.0;for(int j=start;j<end;j++)result[indices[j]]=rank;
      start=end;
    }return result;
  }
  public static Correlation correlation(double[] x,double[] y,boolean spearman){
    validate(x,4);validate(y,4);if(x.length!=y.length)throw new IllegalArgumentException("Paired data lengths differ");
    double[] a=spearman?midRanks(x):x,b=spearman?midRanks(y):y;
    int n=a.length;double ma=0,mb=0;for(int i=0;i<n;i++){ma+=a[i];mb+=b[i];}ma/=n;mb/=n;
    double aa=0,bb=0,ab=0;for(int i=0;i<n;i++){double dx=a[i]-ma,dy=b[i]-mb;aa+=dx*dx;bb+=dy*dy;ab+=dx*dy;}
    if(!(aa>1e-22&&bb>1e-22))throw new IllegalArgumentException("Both paired variables must vary");
    double r=Math.max(-1,Math.min(1,ab/Math.sqrt(aa*bb)));
    double p=Math.abs(r)>=1-1e-13?0:Math.max(0,Math.min(1,2*(1-AdvancedInferenceLab.cdf(
      AdvancedInferenceLab.Family.STUDENT_T,Math.abs(r)*Math.sqrt((n-2.0)/(1-r*r)),n-2,0))));
    double lo=Double.NaN,hi=Double.NaN;
    if(n>4){double z=.5*Math.log((1+Math.min(.999999999999,r))/(1-Math.max(-.999999999999,r))),d=1.95996398454005/Math.sqrt(n-3);
      lo=Math.tanh(z-d);hi=Math.tanh(z+d);}
    return new Correlation(spearman?"Spearman rank correlation":"Pearson correlation",n,r,p,lo,hi);
  }
  public static final class Proportion {
    public final double observed,lower,upper,z,twoSidedP;
    Proportion(double value,double lo,double hi,double z,double p){observed=value;lower=lo;upper=hi;this.z=z;twoSidedP=p;}
    public String report(){return String.format(Locale.ROOT,
      "Proportion estimate = %.9g\n95%% Wilson interval = [%.9g, %.9g]\n"+
      "Null z statistic = %.9g\nTwo-sided normal-approximation p = %.9g\n"+
      "The Wilson interval and normal z test use different formulas. Check count and sampling assumptions.",
      observed,lower,upper,z,twoSidedP);}
  }
  public static Proportion oneProportion(int successes,int trials,double nullP){
    if(trials<1||trials>1000000||successes<0||successes>trials||!Double.isFinite(nullP)||nullP<=0||nullP>=1)
      throw new IllegalArgumentException("Use 0≤successes≤trials≤1000000 and null probability strictly between 0 and 1");
    double p=successes/(double)trials,zCrit=1.95996398454005,z2=zCrit*zCrit;
    double center=(p+z2/(2*trials))/(1+z2/trials);
    double half=zCrit/(1+z2/trials)*Math.sqrt(p*(1-p)/trials+z2/(4.0*trials*trials));
    double test=(p-nullP)/Math.sqrt(nullP*(1-nullP)/trials);
    double pv=Math.max(0,Math.min(1,2*(1-AdvancedInferenceLab.normal(Math.abs(test)))));
    return new Proportion(p,Math.max(0,center-half),Math.min(1,center+half),test,pv);
  }
  public static final class Bootstrap {
    public final int count,repetitions;public final double estimate,lower,upper;
    Bootstrap(int n,int reps,double estimate,double lo,double hi){count=n;repetitions=reps;this.estimate=estimate;lower=lo;upper=hi;}
    public String report(){return String.format(Locale.ROOT,
      "Bootstrap median (n=%d, draws=%d)\nMedian = %.9g\n95%% percentile interval = [%.9g, %.9g]\n"+
      "Fixed seed gives reproducible resamples. Percentile intervals can be biased for small or skewed samples.",
      count,repetitions,estimate,lower,upper);}
  }
  private static double median(double[] sample){Arrays.sort(sample);int n=sample.length;
    return n%2==0?(sample[n/2-1]/2+sample[n/2]/2):sample[n/2];}
  public static Bootstrap bootstrapMedian(double[] values,int repetitions,long seed){
    validate(values,4);if(repetitions<200||repetitions>4000)throw new IllegalArgumentException("Use 200..4000 bootstrap draws");
    if(seed==Long.MIN_VALUE)throw new IllegalArgumentException("Invalid bootstrap seed");
    int n=values.length;Random random=new Random(seed);double[] medians=new double[repetitions],sample=new double[n];
    for(int i=0;i<repetitions;i++){for(int j=0;j<n;j++)sample[j]=values[random.nextInt(n)];medians[i]=median(sample);}
    Arrays.sort(medians);
    return new Bootstrap(n,repetitions,median(values.clone()),medians[(int)Math.floor(.025*(repetitions-1))],
      medians[(int)Math.ceil(.975*(repetitions-1))]);
  }
}
