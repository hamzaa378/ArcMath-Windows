import com.novacalc.app.math.StatisticsTable;
import com.novacalc.app.math.CatalogModel;

/** New profile-aware descriptive statistics tests; exercises frequency ranks without array expansion. */
public final class StatisticsParityTest {
    private static int assertions;
    private static void check(boolean ok,String message){assertions++;if(!ok)throw new AssertionError(message);}
    private static void near(double actual,double expected,String message){
        check(Double.isFinite(actual)&&Math.abs(actual-expected)<1e-9*Math.max(1,Math.abs(expected)),
                message+" expected "+expected+" got "+actual);
    }
    private static StatisticsTable series(double... x){
        StatisticsTable s=new StatisticsTable(true,false,false);
        for(int i=0;i<x.length;i++)s.set(i,0,x[i]);return s;
    }
    private static void percentiles(StatisticsTable s,double q1,double med,double q3,String label){
        StatisticsTable.Summary v=s.summary();near(v.q1,q1,label+" Q1");near(v.median,med,label+" Med");near(v.q3,q3,label+" Q3");
    }
    private static CatalogModel.Item find(CatalogModel.Item item,String label){
        for(CatalogModel.Item child:item.children)if(child.label.equals(label))return child;
        throw new AssertionError("Missing "+label+" from "+item.label);
    }
    private static void reject(Runnable run,String message){
        boolean rejected=false;try{run.run();}catch(IllegalArgumentException expected){rejected=true;}check(rejected,message);
    }
    public static void main(String[] args){
        percentiles(series(1),1,1,1,"single");
        percentiles(series(1,2),1,1.5,2,"two");
        percentiles(series(1,2,3),1,2,3,"odd three");
        percentiles(series(1,2,3,4),1.5,2.5,3.5,"even four");
        percentiles(series(8,1,7,2,6,3,5,4),2.5,4.5,6.5,"unsorted eight");
        percentiles(series(1,2,3,4,5),1.5,3,4.5,"odd five");
        percentiles(series(7,7,7,7,7),7,7,7,"all equal");
        percentiles(series(-10,-5,0,5,10),-7.5,0,7.5,"negative values");
        StatisticsTable f=new StatisticsTable(true,false,true);
        f.set(0,0,1);f.set(0,1,1);f.set(1,0,2);f.set(1,1,2);f.set(2,0,3);f.set(2,1,3);
        percentiles(f,2,2.5,3,"weighted six");
        near(f.summary().n,6,"weighted n");near(f.summary().sumX,14,"weighted sum");
        near(f.summary().sumX2,36,"weighted squared sum");
        near(f.summary().sumX3,98,"weighted cubed sum");
        near(f.summary().sumX4,276,"weighted fourth-power sum");
        near(f.summary().popVarX,5.0/9,"population variance");
        near(f.summary().sampleVarX,2.0/3,"sample variance");
        f.set(3,0,-1000);f.set(3,1,0);percentiles(f,2,2.5,3,"zero frequency ignored");
        StatisticsTable giant=new StatisticsTable(true,false,true);
        giant.set(0,0,-2);giant.set(0,1,1_000_000);
        giant.set(1,0,10);giant.set(1,1,1_000_000);
        percentiles(giant,-2,4,10,"two million weighted ranks");
        near(giant.summary().n,2_000_000,"large frequency compressed");
        StatisticsTable oddLarge=new StatisticsTable(true,false,true);
        oddLarge.set(0,0,1);oddLarge.set(0,1,1_000_000);
        oddLarge.set(1,0,9);oddLarge.set(1,1,1_000_000);
        oddLarge.set(2,0,4);oddLarge.set(2,1,1);
        percentiles(oddLarge,1,4,9,"large odd weight central rank");
        StatisticsTable paired=new StatisticsTable(true,true,true);
        paired.set(0,0,2);paired.set(0,1,5);paired.set(0,2,2);
        paired.set(1,0,4);paired.set(1,1,7);paired.set(1,2,1);
        StatisticsTable.Summary p=paired.summary();
        near(p.n,3,"paired n");near(p.sumX3,80,"paired sum x3");
        near(p.sumX4,288,"paired sum x4");near(p.sumX2Y,152,"paired sum x2*y");
        near(p.minY,5,"paired min y");near(p.maxY,7,"paired max y");
        near(p.meanY,17.0/3,"paired mean y");
        near(p.popVarY,8.0/9,"paired population variance y");
        near(p.sampleVarY,4.0/3,"paired sample variance y");
        check(Double.isNaN(p.median)&&Double.isNaN(p.q1)&&Double.isNaN(p.q3),
                "quartiles disabled for paired mode");
        // Sorting must move entire observation rows together, not just one column.
        StatisticsTable sort=new StatisticsTable(true,true,true);
        sort.set(0,0,4);sort.set(0,1,40);sort.set(0,2,2);
        sort.set(1,0,1);sort.set(1,1,10);sort.set(1,2,3);
        sort.set(2,0,3);sort.set(2,1,30); // default frequency 1
        sort.sortBy(0,true);
        near(sort.value(0,0),1,"sort asc x start");near(sort.value(0,1),10,"sort preserves y");
        near(sort.value(1,0),3,"sort asc x middle");near(sort.value(2,2),2,"sort preserves frequency");
        sort.sortBy(1,false);near(sort.value(0,1),40,"sort descending y");
        sort.sortBy(2,true);near(sort.value(0,0),3,"sort default frequency as one");
        reject(()->sort.sortBy(4,true),"invalid column rejected");
        // The CW CATALOG gives quartiles only for single-variable data.
        CatalogModel.Item one=find(CatalogModel.root("statistics",true,false),"Statistics");
        CatalogModel.Item minMax=find(one,"Min/Max/Quartile");
        check(find(minMax,"Q1").action.equals("STAT_VALUE:q1"),"Q1 action bound");
        check(find(minMax,"Med").action.equals("STAT_VALUE:median"),"Med action bound");
        check(find(minMax,"Q3").action.equals("STAT_VALUE:q3"),"Q3 action bound");
        check(find(find(one,"Mean/Var/Dev..."),"σ²x").action.equals("STAT_VALUE:popVarX"),"x variance action");
        check(find(one,"Summation").children.size()==2,"1-var summations restricted");
        check(find(find(CatalogModel.root("statistics",true,true).child(0),"Summation"),"Σx⁴").action.equals("STAT_VALUE:sumX4"),"fourth powers action");
        CatalogModel.Item two=find(CatalogModel.root("statistics",true,true),"Statistics");
        CatalogModel.Item pairedMin=find(two,"Min/Max");
        check(find(pairedMin,"min(y)").action.equals("STAT_VALUE:minY"),"paired y minimum action");
        check(two.children.stream().noneMatch(item->item.label.contains("Quartile")),"paired hides quartiles");
        check(find(find(two,"Regression"),"r").action.equals("STAT_VALUE:regR"),"regression action");
        // Regression predictions mirror the seven supported physical STAT families.
        StatisticsTable linear=new StatisticsTable(true,true,false);
        for(int i=0;i<5;i++){linear.set(i,0,i+1);linear.set(i,1,3+2*(i+1));}
        near(linear.estimateY("LINEAR",6),15,"linear y estimate");
        near(linear.estimateX("LINEAR",15)[0],6,"linear inverse estimate");
        StatisticsTable quadratic=new StatisticsTable(true,true,false);
        for(int i=0;i<5;i++){double x=i-2;quadratic.set(i,0,x);quadratic.set(i,1,x*x);}
        near(quadratic.estimateY("QUADRATIC",3),9,"quadratic y estimate");
        double[] roots=quadratic.estimateX("QUADRATIC",4);
        check(roots.length==2,"quadratic two estimated roots");
        near(roots[0],-2,"quadratic x1 estimate");near(roots[1],2,"quadratic x2 estimate");
        reject(()->quadratic.estimateX("QUADRATIC",-1),"quadratic no-real-root rejection");
        StatisticsTable logarithmic=new StatisticsTable(true,true,false);
        for(int i=0;i<5;i++){double x=i+1;logarithmic.set(i,0,x);logarithmic.set(i,1,2+3*Math.log(x));}
        near(logarithmic.estimateY("LOG",5),2+3*Math.log(5),"log estimate");
        near(logarithmic.estimateX("LOG",2+3*Math.log(5))[0],5,"log inverse");
        reject(()->logarithmic.estimateY("LOG",0),"log non-positive x rejected");
        StatisticsTable expn=new StatisticsTable(true,true,false);
        for(int i=0;i<5;i++){expn.set(i,0,i);expn.set(i,1,3*Math.exp(.25*i));}
        near(expn.estimateY("EXP",6),3*Math.exp(1.5),"exp prediction");
        near(expn.estimateX("EXP",3*Math.exp(1.5))[0],6,"exp inverse");
        StatisticsTable ab=new StatisticsTable(true,true,false);
        for(int i=0;i<5;i++){ab.set(i,0,i);ab.set(i,1,2*Math.pow(3,i));}
        near(ab.estimateY("ABX",5),486,"a*b^x prediction");
        near(ab.estimateX("ABX",486)[0],5,"a*b^x inverse");
        StatisticsTable power=new StatisticsTable(true,true,false);
        for(int i=0;i<5;i++){power.set(i,0,i+1);power.set(i,1,2*Math.pow(i+1,3));}
        near(power.estimateY("POWER",5),250,"power prediction");
        near(power.estimateX("POWER",250)[0],5,"power inverse");
        StatisticsTable inv=new StatisticsTable(true,true,false);
        for(int i=0;i<5;i++){inv.set(i,0,i+1);inv.set(i,1,2+3.0/(i+1));}
        near(inv.estimateY("INVERSE",6),2.5,"inverse prediction");
        near(inv.estimateX("INVERSE",2.5)[0],6,"inverse prediction inversion");
        // Formula parity and CATALOG selection must avoid fabricated quartiles in paired mode.
        check(find(find(two,"Regression"),"ŷ / x̂").action.equals("STAT_ESTIMATE"),"reg prediction catalog");
        System.out.println("PASS: "+assertions+" additional quartile, weighted order statistic, sort, regression prediction and CATALOG checks");
    }
}
