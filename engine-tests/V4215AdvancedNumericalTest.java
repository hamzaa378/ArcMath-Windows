import com.novacalc.app.math.*;
import java.util.*;

/** Repeatable pure-Java numeric and serialization checks for v4.21.5 features. */
public final class V4215AdvancedNumericalTest {
    static int count;
    static void ok(boolean yes,String description){count++;if(!yes)throw new AssertionError(description);}
    static void close(double actual,double expected,double tol,String what){
        ok(Double.isFinite(actual)&&Math.abs(actual-expected)<tol,what+": "+actual+" expected "+expected);
    }
    static void rejects(Runnable action,String name){
        boolean seen=false;try{action.run();}catch(IllegalArgumentException ex){seen=true;}
        ok(seen,name);
    }
    static EnhancedGraphWorkspace graph(){return new EnhancedGraphWorkspace(Expression.Angle.RAD,new HashMap<>());}
    static void regression(EnhancedRegression.Model model,double[] x,double[] y,double testX,double expected){
        EnhancedScatterSeries data=EnhancedScatterSeries.create(x,y,false);
        EnhancedRegression fit=EnhancedRegression.fit(data,model);
        close(fit.predict(testX),expected,1e-6,model+" prediction");
        close(fit.rSquared,1,1e-8,model+" R^2");
        ok(fit.coefficients().length==(model==EnhancedRegression.Model.CUBIC?4:
                model==EnhancedRegression.Model.QUADRATIC?3:2),"coefficients length");
    }
    public static void main(String[]args){
        regression(EnhancedRegression.Model.LINEAR,new double[]{0,1,2,3},new double[]{2,5,8,11},4,14);
        regression(EnhancedRegression.Model.QUADRATIC,new double[]{-2,-1,0,1,2},
                new double[]{5,2,1,2,5},3,10);
        regression(EnhancedRegression.Model.CUBIC,new double[]{-2,-1,0,1,2},
                new double[]{-7,0,1,2,9},3,28); // y = x^3+1
        double[] xs={0,1,2,3,4}, exponential=new double[xs.length];
        for(int i=0;i<xs.length;i++)exponential[i]=2*Math.exp(.5*xs[i]);
        regression(EnhancedRegression.Model.EXPONENTIAL,xs,exponential,5,2*Math.exp(2.5));
        regression(EnhancedRegression.Model.LOGARITHMIC,new double[]{1,2,3,4},
                new double[]{1,1+2*Math.log(2),1+2*Math.log(3),1+2*Math.log(4)},5,1+2*Math.log(5));
        regression(EnhancedRegression.Model.POWER,new double[]{1,2,3,4},
                new double[]{2,8,18,32},5,50);
        rejects(()->EnhancedRegression.fit(EnhancedScatterSeries.create(new double[]{0,1,2},
                new double[]{1,2,3},false),EnhancedRegression.Model.CUBIC),"too few data for cubic");
        rejects(()->EnhancedRegression.fit(EnhancedScatterSeries.create(new double[]{-1,1,2},
                new double[]{1,2,3},false),EnhancedRegression.Model.LOGARITHMIC),"log domain rejected");
        EnhancedGraphWorkspace g=graph();g.add("x");g.add("-x");
        close(g.arcLength(0,0,1),Math.sqrt(2),1e-4,"arc length line");
        close(g.areaBetween(0,1,-1,1),2,1e-4,"unsigned area crossing");
        rejects(()->g.arcLength(0,2,1),"inverted arc interval");
        rejects(()->g.areaBetween(0,0,-1,1),"duplicate area functions");
        EnhancedGraphWorkspace circle=graph();circle.addImplicit("x^2+y^2-25");
        ok(circle.implicitLabels().size()==1,"implicit contour added");
        EnhancedGraphWorkspace.Scene circleScene=circle.scene();
        ok(circleScene.curves.size()==1&&circleScene.curves.get(0).x.length>20,
                "circle contour is sampled and drawn");
        for(int i=0;i<circleScene.curves.get(0).x.length;i++){
            double x=circleScene.curves.get(0).x[i],y=circleScene.curves.get(0).y[i];
            ok(Math.abs(x*x+y*y-25)<.25,"contour point near circle");
        }
        String saved=circle.saveState();
        ok(!saved.isEmpty(),"NCG4 serialized");
        EnhancedGraphWorkspace restored=EnhancedGraphWorkspace.restoreState(saved,new HashMap<>());
        ok(restored.implicitLabels().equals(circle.implicitLabels()),"contour NCG4 round-trip");
        EnhancedGraphWorkspace seq=graph();seq.addSequence("n^2",false,0,11,0);
        ok(seq.sequenceTable(0).size()==11,"explicit term count");
        close(seq.sequenceTable(0).get(5).value,25,1e-12,"explicit sequence fifth");
        seq.addSequence("a+2",true,0,11,1);
        close(seq.sequenceTable(1).get(5).value,13,1e-12,"recursive sequence initial value");
        ok(seq.scene().sequencePoints.size()==22,"sequence dots in graph scene");
        restored=EnhancedGraphWorkspace.restoreState(seq.saveState(),new HashMap<>());
        ok(restored.sequenceLabels().equals(seq.sequenceLabels()),"sequence NCG4 labels round-trip");
        close(restored.sequenceTable(1).get(9).value,21,1e-12,"sequence NCG4 values round-trip");
        EnhancedGraphWorkspace points=graph();points.setScatter(new double[]{-2,-1,0,1,2},
                new double[]{5,2,1,2,5},true);
        points.selectRegressionModel(EnhancedRegression.Model.QUADRATIC);
        close(points.regression().predict(3),10,1e-6,"selected quadratic model");
        ok(points.scene().curves.get(0).formula.equals("QUADRATIC fit"),"nonlinear overlay visible");
        EnhancedGraphWorkspace after=EnhancedGraphWorkspace.restoreState(points.saveState(),new HashMap<>());
        ok(after.regressionModel()==EnhancedRegression.Model.QUADRATIC,"NCG4 model round-trip");
        close(after.regression().predict(3),10,1e-6,"NCG4 regression values round-trip");
        rejects(()->points.selectRegressionModel(null),"null model rollback");
        ok(points.regressionModel()==EnhancedRegression.Model.QUADRATIC,"null model does not destroy selection");
        // Named XY datasets are isolated snapshots, retained through NCG4 and reloadable.
        EnhancedGraphWorkspace named=graph();named.setScatter(new double[]{0,1,2},
                new double[]{2,4,6},true);named.storeDataset("Trial A");
        named.replaceScatterObservations(new double[]{0,1,2},new double[]{1,1,1});
        named.storeDataset("Flat B");
        named.activateDataset("Trial A");
        close(named.scatter().y(2),6,1e-12,"named dataset load restores observations");
        ok(named.namedDatasetNames().size()==2,"two named datasets");
        EnhancedGraphWorkspace namedRound=EnhancedGraphWorkspace.restoreState(named.saveState(),new HashMap<>());
        ok(namedRound.namedDatasetNames().size()==2,"named dataset NCG4 persistence");
        namedRound.activateDataset("Flat B");
        close(namedRound.scatter().y(2),1,1e-12,"second named dataset restored");
        rejects(()->namedRound.storeDataset("* invalid"),"invalid dataset name rejected");
        ok(namedRound.namedDatasetNames().size()==2,"failed named save retains library");
        namedRound.deleteNamedDataset("Flat B");
        ok(namedRound.namedDatasetNames().size()==1,"named dataset deletion");
        // Statistical plots generate geometry and do not alter the real XY measurements.
        for(EnhancedGraphWorkspace.StatisticsView view:
                EnhancedGraphWorkspace.StatisticsView.values()){
            named.setStatisticsView(view);
            EnhancedGraphWorkspace.Scene plot=named.scene();
            ok(plot.minX<plot.maxX&&plot.minY<plot.maxY,"valid "+view+" bounds");
            ok(view==EnhancedGraphWorkspace.StatisticsView.XY_GRAPH||
                    !plot.curves.isEmpty()||plot.scatter!=null,"statistical graphic is nonempty "+view);
        }
        ok(named.statisticsView()==EnhancedGraphWorkspace.StatisticsView.NORMAL_QQ,"QQ view selected");
        EnhancedGraphWorkspace statReload=EnhancedGraphWorkspace.restoreState(named.saveState(),new HashMap<>());
        ok(statReload.statisticsView()==EnhancedGraphWorkspace.StatisticsView.NORMAL_QQ,
                "statistical view persisted NCG4");
        statReload.setStatisticsView(EnhancedGraphWorkspace.StatisticsView.XY_GRAPH);
        ok(statReload.scene().scatter.size()==3,"original XY graph restored after statistics view");
        Map<String,Complex> memory=new HashMap<>();memory.put("ans",Complex.real(92));
        EnhancedGraphWorkspace isolated=new EnhancedGraphWorkspace(Expression.Angle.RAD,memory);
        isolated.addImplicit("x^2+y^2-16");isolated.addSequence("n+2",false,0,5,0);
        isolated.scene();close(memory.get("ans").re,92,1e-12,"graph modes do not update Ans");
        System.out.println("PASS: "+count+" v4.21.5 numerical, contour, sequence and NCG4 assertions");
    }
}
