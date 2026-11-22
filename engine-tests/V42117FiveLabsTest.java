import com.novacalc.app.math.*;
import java.util.*;
public class V42117FiveLabsTest {
 static int tests;
 static void ok(boolean cond,String message){tests++;if(!cond)throw new AssertionError(message);}
 static void near(double actual,double expected,double tolerance,String msg){ok(Double.isFinite(actual)&&Math.abs(actual-expected)<=tolerance,msg+" actual="+actual+" expected="+expected);}
 static void reject(Runnable action,String msg){boolean thrown=false;try{action.run();}catch(IllegalArgumentException | ArithmeticException ex){thrown=true;}ok(thrown,msg);}
 public static void main(String[] args){
   AdvancedInferenceLab.Family n=AdvancedInferenceLab.Family.NORMAL,t=AdvancedInferenceLab.Family.STUDENT_T,
     chi=AdvancedInferenceLab.Family.CHI_SQUARE, f=AdvancedInferenceLab.Family.F,
     bin=AdvancedInferenceLab.Family.BINOMIAL,pois=AdvancedInferenceLab.Family.POISSON;
   near(AdvancedInferenceLab.cdf(n,0,0,1),.5,1e-7,"normal center");
   near(AdvancedInferenceLab.cdf(t,1,1,0),.75,1e-12,"Cauchy t df1");
   near(AdvancedInferenceLab.cdf(chi,2,2,0),1-Math.exp(-1),1e-12,"chi square df2");
   near(AdvancedInferenceLab.cdf(f,1,2,2),.5,1e-12,"F(2,2)");
   near(AdvancedInferenceLab.cdf(bin,5,10,.5),.623046875,1e-10,"binomial CDF");
   near(AdvancedInferenceLab.cdf(pois,2,3,0),Math.exp(-3)*(1+3+4.5),1e-11,"poisson CDF");
   near(AdvancedInferenceLab.cdf(AdvancedInferenceLab.Family.BETA,.5,2,3),.6875,1e-11,"beta CDF");
   near(AdvancedInferenceLab.quantile(n,.975,0,1),1.95996398454,2e-5,"normal quantile");
   near(AdvancedInferenceLab.quantile(t,.75,1,0),1,1e-10,"t quantile");
   near(AdvancedInferenceLab.regularGammaP(2,3)+AdvancedInferenceLab.regularGammaQ(2,3),1,1e-12,"gamma complement");
   for(int k=0;k<1000;k++){
      double x=(k-500)*.01;
      double cdf=AdvancedInferenceLab.cdf(n,x,0,1);
      ok(cdf>=0&&cdf<=1,"normal CDF range");
      if(k>0)ok(cdf>=AdvancedInferenceLab.cdf(n,x-.01,0,1),"monotone normal CDF");
      double density=AdvancedInferenceLab.pdf(n,x,0,1);
      ok(density>=0&&Double.isFinite(density),"normal PDF");
   }
   double[] sample={4,5,6,7,8};
   AdvancedInferenceLab.Result one=AdvancedInferenceLab.oneSampleT(sample,5);
   near(one.statistic,Math.sqrt(2),1e-12,"one sample t");
   ok(one.pValue>0&&one.pValue<1,"one sample p");
   near(AdvancedInferenceLab.twoSampleWelch(sample,sample).pValue,1,1e-12,"Welch identical");
   near(AdvancedInferenceLab.chiSquareGoodness(new double[]{15,25,20},new double[]{20,20,20}).statistic,2.5,1e-12,"chi stat");
   ok(AdvancedInferenceLab.oneWayAnova(new double[][]{{3,4,5,6},{5,6,7,8},{8,9,10,11}}).pValue<.02,"ANOVA signal");
   reject(()->AdvancedInferenceLab.chiSquareGoodness(new double[]{1,2},new double[]{2,2}),"chi expected totals");
   reject(()->AdvancedInferenceLab.oneSampleT(new double[]{1,1,1},0),"zero variance t");
   reject(()->AdvancedInferenceLab.cdf(f,1,-2,4),"negative F df");
   ok(AdvancedInferenceLab.distributionCurve(n,0,1,-4,4,101).split("\n").length>=102,"distribution CSV");
   double[] x={-3,-2,-1,0,1,2,3,4},y=new double[x.length];for(int i=0;i<x.length;i++)y[i]=3+2*x[i]+x[i]*x[i];
   AdvancedRegressionLab.Fit poly=AdvancedRegressionLab.polynomial(x,y,2);
   for(int i=0;i<x.length;i++)near(poly.predict(x[i]),y[i],1e-9,"polynomial regression exact");
   double[] logisticX={-3,-2,-1,0,1,2,3,4},logisticY={0,0,0,0,1,1,1,1};
   AdvancedRegressionLab.Fit log=AdvancedRegressionLab.logistic(logisticX,logisticY,.1);
   ok(log.predict(-3)<.5&&log.predict(4)>.5,"logistic separation");
   ok(log.predict(0)<log.predict(1),"logistic monotonicity");
   reject(()->AdvancedRegressionLab.logistic(logisticX,new double[]{1,1,1,1,1,1,1,1},.1),"single-class logistic");
   ok(AdvancedCasExpansion.integrate("sin(2*x+1)").contains("cos"),"symbolic sine integral");
   ok(AdvancedCasExpansion.integrate("exp(3*x-2)").contains("exp"),"symbolic exponential integral");
   ok(AdvancedCasExpansion.integrate("x^2+3*x").contains("x^3"),"exact polynomial primitive");
   ok(AdvancedCasExpansion.solveExactLinear2("2,3,7","1,-1,1").contains("x = 2"),"exact 2x2 solve x");
   ok(AdvancedCasExpansion.solveExactLinear2("2,3,7","1,-1,1").contains("y = 1"),"exact 2x2 solve y");
   reject(()->AdvancedCasExpansion.integrate("sin(x^2)"),"unsupported general integration rejected");
   AdvancedGeometryScene scene=new AdvancedGeometryScene();scene.putPoint("A",0,0);scene.putPoint("B",2,1);
   String original=scene.save();
   AdvancedGeometryConstraints.Solution solved=AdvancedGeometryConstraints.solve(scene,"FIX A 0 0\nHORIZ A B\nDIST A B 5");
   near(solved.scene.distance("A","B"),5,1e-5,"geometry constrained length");
   near(solved.scene.point("B").y,0,1e-5,"geometry horizontal");
   ok(scene.save().equals(original),"geometry source not mutated by solver");
   reject(()->AdvancedGeometryConstraints.solve(scene,"FIX A 0 0\nFIX B 1 0\nDIST A B 5"),"contradictory rules rejected");
   ok(scene.save().equals(original),"geometry source survives incompatible constraints");
   AdvancedImplicit3D sphere=AdvancedImplicit3D.sample("x^2+y^2+z^2",9,-4,4,-4,4,-4,4,17,Expression.Angle.RAD,new HashMap<>());
   ok(sphere.triangles().size()>100,"implicit sphere triangles");
   for(AdvancedImplicit3D.Triangle triangle:sphere.triangles())for(double[] vertex:new double[][]{triangle.a,triangle.b,triangle.c}){
      near(vertex[0]*vertex[0]+vertex[1]*vertex[1]+vertex[2]*vertex[2],9,.3,"sphere on iso surface");
   }
   ok(sphere.verticesCsv().startsWith("triangle,vertex,x,y,z"),"implicit mesh CSV");
   AdvancedImplicitProject project=new AdvancedImplicitProject(sphere,55,20,1.4);
   String saved=project.save();
   AdvancedImplicitProject restored=AdvancedImplicitProject.load(saved);
   ok(restored.mesh.triangles().size()==sphere.triangles().size(),"implicit saved triangle count");
   near(restored.yaw,55,1e-12,"implicit camera yaw");
   near(restored.zoom,1.4,1e-12,"implicit camera zoom");
   near(restored.mesh.level,9,1e-12,"implicit saved level");
   ok(restored.mesh.expression.equals(sphere.expression),"implicit stored expression");
   reject(()->AdvancedImplicitProject.load(saved.substring(0,saved.length()-2)+"AA"),"implicit project tampering detected");
   reject(()->AdvancedImplicit3D.sample("x^2+y^2+z^2",100,-4,4,-4,4,-4,4,17,Expression.Angle.RAD,new HashMap<>()),"empty iso rejects");
   reject(()->AdvancedImplicit3D.sample("x^2+y^2+z^2",9,-4,4,-4,4,-4,4,100,Expression.Angle.RAD,new HashMap<>()),"oversized grid rejected");
   AdvancedSurface3D explicit=AdvancedSurface3D.sample("sin(x)*cos(y)",-2,2,-2,2,17,Expression.Angle.RAD,new HashMap<>());
   ok(explicit.connectedEdges>100,"explicit shading baseline retains edges");
   System.out.println("PASS: "+tests+" v4.21.17 Advanced five-labs numerical, constraint, probability, regression and 3D assertions");
 }
}
