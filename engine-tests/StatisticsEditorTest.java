import com.novacalc.app.math.StatisticsTable;
import com.novacalc.app.math.PhysicalKeyMap;

/** Regression checks for profile-specific row editors, weighted STAT and physical variables. */
public final class StatisticsEditorTest {
    private static int checks;
    private static void yes(boolean ok,String why){checks++;if(!ok)throw new AssertionError(why);}
    private static void near(double actual,double expected,double tol,String why){yes(Double.isFinite(actual)&&Math.abs(actual-expected)<tol,why+" expected "+expected+" got "+actual);}
    private static void fails(Runnable fn,String label){boolean rejected=false;try{fn.run();}catch(IllegalArgumentException e){rejected=true;}yes(rejected,label);}
    public static void main(String[] args){
        int[] es={80,40,40,26},cw={160,80,80,53};
        boolean[][] settings={{false,false},{false,true},{true,false},{true,true}};
        for(int i=0;i<4;i++){
            boolean paired=settings[i][0],freq=settings[i][1];
            yes(StatisticsTable.maxRows(false,paired,freq)==es[i],"ES capacity "+i);
            yes(StatisticsTable.maxRows(true,paired,freq)==cw[i],"CW capacity "+i);
            StatisticsTable s=new StatisticsTable(true,paired,freq);
            yes(s.columns()==(1+(paired?1:0)+(freq?1:0)),"column count");
            yes(s.heading(0).equals("x"),"x heading");
            if(paired)yes(s.heading(1).equals("y"),"y heading");
            if(freq)yes(s.heading(s.columns()-1).equals("Freq"),"frequency heading");
            yes(s.text(0,0).isEmpty(),"blank x displayed blank");
            if(freq)yes(s.text(0,s.columns()-1).equals("1"),"default frequency is one");
        }
        StatisticsTable one=new StatisticsTable(true,false,true);
        one.set(0,0,1);one.set(0,1,2);one.set(1,0,2);one.set(1,1,1);
        one.set(2,0,3);one.set(2,1,1);
        StatisticsTable.Summary r=one.summary();
        near(r.n,4,1e-12,"frequency total");
        near(r.sumX,7,1e-12,"weighted sum");
        near(r.sumX2,15,1e-12,"weighted sum squares");
        near(r.meanX,1.75,1e-12,"weighted mean");
        near(r.popSdX,Math.sqrt(.6875),1e-12,"weighted population sd");
        near(r.sampleSdX,Math.sqrt(11.0/12.0),1e-12,"weighted sample sd");
        near(r.minX,1,1e-12,"minimum");near(r.maxX,3,1e-12,"maximum");
        one.set(3,0,100);one.set(3,1,0);
        near(one.summary().meanX,1.75,1e-12,"zero-weight observation ignored");
        one.select(0,1);fails(()->one.set(0,1,-1),"reject negative frequency");
        fails(()->one.set(0,1,1.25),"reject fractional frequency");
        fails(()->one.set(0,1,1000001),"reject frequency over cap");
        fails(()->one.set(0,0,Double.POSITIVE_INFINITY),"reject infinity");
        StatisticsTable empty=new StatisticsTable(false,false,false);
        fails(empty::summary,"empty stats not silently evaluated");
        empty.set(0,0,42);near(empty.summary().meanX,42,1e-12,"single observation");
        yes(Double.isNaN(empty.summary().sampleSdX),"sample stdev undefined for n=1");
        one.select(0,0);one.move("UP");yes(one.row()==0,"up clamped at start");
        one.move("RIGHT");yes(one.col()==1,"right enters frequency");
        one.move("DOWN");yes(one.row()==1,"down one row");
        one.move("LEFT");yes(one.col()==0,"left returns x");
        one.advance();yes(one.row()==2,"EXE moves down column");
        one.select(1,0);one.insertRow();yes(one.value(1,0)==null,"insert blank row");
        near(one.value(2,0),2,1e-12,"insert shifts values");
        one.deleteRow();near(one.value(1,0),2,1e-12,"delete restores values");
        StatisticsTable two=new StatisticsTable(true,true,true);
        two.set(0,0,1);two.set(0,1,2);two.set(0,2,2);
        two.set(1,0,2);two.set(1,1,4);two.set(1,2,1);
        two.set(2,0,3);two.set(2,1,6);two.set(2,2,1);
        StatisticsTable.Summary p=two.summary();
        near(p.n,4,1e-12,"weighted paired n");near(p.meanX,1.75,1e-12,"weighted mean x");
        near(p.meanY,3.5,1e-12,"weighted mean y");near(p.sumXY,30,1e-12,"weighted sum xy");
        near(p.r,1,1e-12,"perfect correlation");
        double[] lin=two.regression("LINEAR");near(lin[0],0,1e-12,"weighted regression intercept");
        near(lin[1],2,1e-12,"weighted regression slope");near(lin[2],1,1e-12,"weighted transformed r");
        StatisticsTable incomplete=new StatisticsTable(true,true,false);incomplete.set(0,0,2);
        fails(incomplete::summary,"reject row missing y");
        StatisticsTable q=new StatisticsTable(true,true,false);
        for(int i=0;i<4;i++){q.set(i,0,i);q.set(i,1,1+2*i+i*i);}
        double[] quadratic=q.regression("QUADRATIC");
        near(quadratic[0],1,1e-10,"quadratic a");near(quadratic[1],2,1e-10,"quadratic b");
        near(quadratic[2],1,1e-10,"quadratic c");
        StatisticsTable exp=new StatisticsTable(true,true,false);
        for(int i=0;i<4;i++){exp.set(i,0,i);exp.set(i,1,2*Math.exp(.25*i));}
        double[] expFit=exp.regression("EXP");near(expFit[0],2,1e-10,"exp intercept");near(expFit[1],.25,1e-10,"exp rate");
        StatisticsTable abx=new StatisticsTable(true,true,false);
        for(int i=0;i<4;i++){abx.set(i,0,i);abx.set(i,1,3*Math.pow(2,i));}
        double[] abxFit=abx.regression("ABX");near(abxFit[0],3,1e-10,"ABX base coefficient");near(abxFit[1],2,1e-10,"ABX exponent base");
        StatisticsTable power=new StatisticsTable(true,true,false);
        for(int i=1;i<=4;i++){power.set(i-1,0,i);power.set(i-1,1,3*i*i);}
        double[] powerFit=power.regression("POWER");near(powerFit[0],3,1e-10,"power a");near(powerFit[1],2,1e-10,"power b");
        StatisticsTable log=new StatisticsTable(true,true,false);
        for(int i=1;i<=4;i++){log.set(i-1,0,i);log.set(i-1,1,2+3*Math.log(i));}
        double[] logFit=log.regression("LOG");near(logFit[0],2,1e-10,"log a");near(logFit[1],3,1e-10,"log b");
        StatisticsTable inverse=new StatisticsTable(true,true,false);
        for(int i=1;i<=4;i++){inverse.set(i-1,0,i);inverse.set(i-1,1,2+3.0/i);}
        double[] invFit=inverse.regression("INVERSE");near(invFit[0],2,1e-10,"inverse a");near(invFit[1],3,1e-10,"inverse b");
        String[] keys={"(-)","°′″","hyp","sin","cos","tan",")","S⇔D","M+"};
        String[] alpha={"A","B","C","D","E","F","X","Y","M"};
        for(int i=0;i<keys.length;i++){
            yes(alpha[i].equals(PhysicalKeyMap.alphaLegend(false,keys[i])),"ES physical ALPHA legend "+keys[i]);
            yes(alpha[i].equalsIgnoreCase(PhysicalKeyMap.alphaToken(keys[i])),"ES ALPHA inserted token "+keys[i]);
            yes(PhysicalKeyMap.alphaLegend(true,keys[i]).isEmpty(),"CW independent variable control "+keys[i]);
        }
        yes(PhysicalKeyMap.shiftLegend(false,"1").equals("STAT"),"ES SHIFT 1 STAT legend");
        yes(PhysicalKeyMap.shiftLegend(false,"9").equals("CLR"),"ES SHIFT 9 CLR legend");
        System.out.println("PASS: "+checks+" statistics-editor, weighted regression and variable-key checks");
    }
}
