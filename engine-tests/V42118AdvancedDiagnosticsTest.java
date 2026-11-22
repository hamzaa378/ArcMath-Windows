import com.novacalc.app.math.*;
import java.util.*;

public class V42118AdvancedDiagnosticsTest {
  private static int checks;
  private static void ok(boolean value,String msg){checks++;if(!value)throw new AssertionError(msg);}
  private static void near(double actual,double expected,double tolerance,String msg){
    ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,msg+" "+actual+" != "+expected);}
  private static void reject(Runnable action,String msg){boolean thrown=false;try{action.run();}
    catch(IllegalArgumentException e){thrown=true;}ok(thrown,msg);}
  public static void main(String[] ignored){
    double[] x=new double[36],y=new double[36];
    for(int i=0;i<x.length;i++){x[i]=i/3.0-5;y[i]=4+2*x[i]+.2*x[i]*x[i]+.2*Math.sin(i*2.5);}
    AdvancedRegressionDiagnostics.Result d=AdvancedRegressionDiagnostics.analyze(x,y,2);
    ok(d.x.length==36,"preserved row count");ok(d.r2>.999,"quadratic fit R2");
    ok(d.loocvRmse>=d.standardError*.65,"LOOCV estimate finite");
    double sumH=0,sumResidual=0;
    for(int i=0;i<x.length;i++){
      sumH+=d.leverage[i];sumResidual+=d.residual[i];
      ok(d.leverage[i]>=0&&d.leverage[i]<1,"valid leverage");
      near(d.residual[i],d.y[i]-d.predicted[i],1e-10,"residual identity");
      if(Double.isFinite(d.cooks[i]))ok(d.cooks[i]>=0,"nonnegative Cook's distance");
    }
    near(sumH,3,1e-8,"sum of leverages equals model dimension");
    near(sumResidual,0,1e-9,"intercept residual sum zero");
    // Independently recompute all leave-one-out fits and compare their squared errors.
    double direct=0;
    for(int excluded=0;excluded<x.length;excluded++){
      double[] xx=new double[x.length-1],yy=new double[x.length-1];int write=0;
      for(int i=0;i<x.length;i++)if(i!=excluded){xx[write]=x[i];yy[write++]=y[i];}
      double prediction=AdvancedRegressionLab.polynomial(xx,yy,2).predict(x[excluded]);
      direct+=Math.pow(prediction-y[excluded],2);
    }
    near(d.press,direct,1e-7,"analytic PRESS vs independent refitting");
    String report=d.report();ok(report.contains("LOOCV")&&report.contains("AIC"),"diagnostic report");
    ok(d.csv().startsWith("row,x,observed,predicted,residual"),"diagnostic CSV header");
    ok(d.csv().split("\\n").length==x.length+1,"diagnostic CSV row count");
    ok(d.predictionInterval(1.5,.95).contains("new-observation prediction interval"),"prediction interval");
    reject(()->d.predictionInterval(1,.1),"confidence bounds");
    reject(()->AdvancedRegressionDiagnostics.analyze(new double[]{1,1,1,1},new double[]{1,2,3,4},1),
      "rank deficient regression rejected");
    double[] rx={1,2,3,4,5,6},ry={2,4,6,8,10,12};
    near(AdvancedStatisticalExtensions.correlation(rx,ry,false).r,1,1e-12,"Pearson perfect positive");
    near(AdvancedStatisticalExtensions.correlation(rx,new double[]{12,10,8,6,4,2},true).r,-1,1e-12,"Spearman descending");
    AdvancedStatisticalExtensions.Correlation tied=AdvancedStatisticalExtensions.correlation(
      new double[]{1,2,2,4,5,5,7},new double[]{2,2,3,4,7,9,10},true);
    ok(Double.isFinite(tied.r)&&tied.r>.8,"tie-corrected Spearman");
    reject(()->AdvancedStatisticalExtensions.correlation(rx,new double[]{1,1,1,1,1,1},false),"constant series rejected");
    AdvancedStatisticalExtensions.Proportion z=AdvancedStatisticalExtensions.oneProportion(50,100,.5);
    near(z.z,0,1e-12,"null-proportion z statistic");near(z.twoSidedP,1,1e-7,"null-proportion p");
    near(z.lower,.40383153,2e-5,"Wilson lower");near(z.upper,.59616847,2e-5,"Wilson upper");
    ok(AdvancedStatisticalExtensions.oneProportion(0,10,.5).lower>=0,"Wilson boundary at zero successes");
    reject(()->AdvancedStatisticalExtensions.oneProportion(10,5,.5),"proportion impossible numerator rejected");
    double[] medianData={1,1,2,3,3,7,9,12,13,15};
    AdvancedStatisticalExtensions.Bootstrap b1=AdvancedStatisticalExtensions.bootstrapMedian(medianData,1000,42),
      b2=AdvancedStatisticalExtensions.bootstrapMedian(medianData,1000,42);
    near(b1.estimate,5,1e-12,"median of even sample");
    near(b1.lower,b2.lower,0,"bootstrap reproducible lower");
    near(b1.upper,b2.upper,0,"bootstrap reproducible upper");
    ok(b1.lower<=b1.estimate&&b1.upper>=b1.estimate,"bootstrap contains median");
    reject(()->AdvancedStatisticalExtensions.bootstrapMedian(medianData,10,42),"bounded bootstrap draws");
    AdvancedInferenceLab.Family logNormal=AdvancedInferenceLab.Family.LOGNORMAL,
        weibull=AdvancedInferenceLab.Family.WEIBULL;
    near(AdvancedInferenceLab.cdf(logNormal,1,0,1),.5,1e-7,"lognormal median CDF");
    near(AdvancedInferenceLab.pdf(logNormal,1,0,1),1/Math.sqrt(2*Math.PI),1e-12,"lognormal density");
    near(AdvancedInferenceLab.quantile(logNormal,.5,0,1),1,1e-6,"lognormal median quantile");
    near(AdvancedInferenceLab.cdf(weibull,3,2,3),1-Math.exp(-1),1e-12,"Weibull CDF at scale");
    near(AdvancedInferenceLab.pdf(weibull,3,2,3),2/(3*Math.E),1e-12,"Weibull PDF at scale");
    near(AdvancedInferenceLab.quantile(weibull,1-Math.exp(-1),2,3),3,1e-11,"Weibull quantile at scale");
    reject(()->AdvancedInferenceLab.cdf(weibull,1,-1,2),"Weibull invalid shape");
    reject(()->AdvancedInferenceLab.pdf(logNormal,1,0,0),"Lognormal invalid SD");
    AdvancedSurface3D plane=AdvancedSurface3D.sample("x+y",-2,2,-2,2,41,Expression.Angle.RAD,Collections.emptyMap());
    near(AdvancedSurfaceContours.parseLevels("0")[0],0,0,"one user contour level allowed");
    ok(AdvancedSurfaceContours.parseLevels("0, 1;2").length==3,"mixed contour separators");
    reject(()->AdvancedSurfaceContours.parseLevels("oops"),"invalid contour label");
    AdvancedSurfaceContours.Map contours=AdvancedSurfaceContours.generate(plane,0,1);
    ok(contours.segments.size()>40,"plane contour segments generated");
    for(AdvancedSurfaceContours.Segment s:contours.segments){
      near(s.x1+s.y1,s.level,2e-9,"plane first endpoint on contour");
      near(s.x2+s.y2,s.level,2e-9,"plane second endpoint on contour");
      ok(s.length()>0,"nondegenerate contour segments");
    }
    ok(contours.csv().startsWith("level,x1,y1,x2,y2"),"contour CSV fields");
    AdvancedSurfaceContours.Map auto=AdvancedSurfaceContours.automatic(plane,5);
    ok(auto.levels.length==5&&auto.segments.size()>0,"auto five levels");
    AdvancedSurface3D circle=AdvancedSurface3D.sample("x*x+y*y",-2,2,-2,2,41,Expression.Angle.RAD,Collections.emptyMap());
    AdvancedSurfaceContours.Map ring=AdvancedSurfaceContours.generate(circle,1);
    ok(ring.segments.size()>45,"ring contour sampled");
    for(AdvancedSurfaceContours.Segment s:ring.segments){
      ok(Math.abs(s.x1*s.x1+s.y1*s.y1-1)<.02,"ring interpolation near radius");
    }
    AdvancedSurface3D gap=AdvancedSurface3D.sample("1/x+y",-2,2,-1,1,41,Expression.Angle.RAD,Collections.emptyMap());
    AdvancedSurfaceContours.Map gapMap=AdvancedSurfaceContours.generate(gap,0);
    for(AdvancedSurfaceContours.Segment s:gapMap.segments)
      ok(!(s.x1<0&&s.x2>0||s.x1>0&&s.x2<0),"contour cannot bridge pole");
    reject(()->AdvancedSurfaceContours.generate(plane,Double.NaN),"nonfinite contour level rejected");
    reject(()->AdvancedSurfaceContours.generate(plane,1,1),"duplicate contour levels rejected");
    reject(()->AdvancedSurfaceContours.automatic(plane,9),"contour count cap");
    AdvancedSurfaceMeasure.Result measured=AdvancedSurfaceMeasure.integrate(plane,20);
    near(measured.signedVolume,0,1e-9,"symmetric plane integral");
    near(measured.approximateSurfaceArea,16*Math.sqrt(3),1e-5,"plane area on 4x4 window");
    near(measured.domainCoverage,1,1e-12,"full plane coverage");
    near(measured.positiveVolume,measured.negativeMagnitude,1e-12,"symmetrical signed volumes");
    AdvancedSurfaceMeasure.Result quadraticMeasure=AdvancedSurfaceMeasure.integrate(circle,30);
    near(quadraticMeasure.signedVolume,128.0/3.0,.1,"quadratic surface volume on [-2,2]^2");
    ok(quadraticMeasure.approximateSurfaceArea>16,"curved surface area exceeds planar domain");
    AdvancedSurfaceMeasure.Result gapMeasure=AdvancedSurfaceMeasure.integrate(gap,24);
    ok(gapMeasure.domainCoverage>0&&gapMeasure.domainCoverage<=1,"gap surface sampled with bounded coverage");
    reject(()->AdvancedSurfaceMeasure.integrate(plane,7),"surface integration subdivision lower bound");
    Random random=new Random(5);
    for(int i=0;i<1000;i++){
      double noise=.01*random.nextGaussian();
      near(AdvancedInferenceLab.cdf(AdvancedInferenceLab.Family.NORMAL,noise,0,1),
        AdvancedInferenceLab.normal(noise),1e-13,"inherited normal CDF consistency");
    }
    System.out.println("PASS: "+checks+" v4.21.18 regression diagnostics, direct LOOCV refits, " +
      "correlation, Wilson interval, bootstrap, 3D contour correctness and gap safety assertions");
  }
}
