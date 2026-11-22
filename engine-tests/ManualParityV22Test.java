import com.novacalc.app.math.*;

/** Verified against original fx-991CW manual workflows: Distribution List/Variable,
 * Inequality degree/type/coefficient, and errors/limits; standalone JVM assertions. */
public final class ManualParityV22Test {
    private static int assertions;
    private static void check(boolean condition,String message){assertions++;if(!condition)throw new AssertionError(message);}
    private static void near(double a,double b,double tol,String message){check(Math.abs(a-b)<=tol,message+" got "+a+" expected "+b);}
    public static void main(String[] args){
        DisplayFormat f=new DisplayFormat();
        for(DistributionList.Kind kind:DistributionList.Kind.values()){
            DistributionList t=new DistributionList(kind);
            check(t.rows()==1&&t.dataRows()==0,"initial blank "+kind);
            check(!t.exe(),"blank EXE opens parameters");
            for(int x=2;x<=5;x++){
                t.insert(Integer.toString(x));check(t.typing(),"editing x");
                check(t.exe(),"EXE stores entered x");
            }
            check(t.dataRows()==4&&t.row()==4&&t.rows()==5,"row advance");
            check(!t.exe(),"EXE without typing opens parameters");
            check(t.values().equals(java.util.Arrays.asList(2,3,4,5)),"values");
            if(t.binomial())t.calculateBinomial(5,.5,f);
            else t.calculatePoisson(2.5,f);
            check(t.calculated(),"results visible");
            check(t.probabilityAt(0).length()>0,"result row 1");
            check(t.probabilityAt(3).length()>0,"result row 4");
            check(t.probabilityAt(4).isEmpty(),"trailing blank result");
            t.select(1);t.insert("1");t.commit();
            check(!t.calculated(),"editing clears probability column");
            check(t.inputAt(1).equals("1"),"modified row");
            t.insertRow();check(t.rows()==6&&t.inputAt(t.row()).equals("0"),"insert row zero");
            t.deleteRow();check(t.rows()==5,"delete row");
            t.deleteAll();check(t.rows()==1&&t.dataRows()==0,"delete all");
        }
        DistributionList bin=new DistributionList(DistributionList.Kind.BINOMIAL_CD);
        for(int x=2;x<=5;x++){bin.insert(Integer.toString(x));bin.exe();}
        bin.calculateBinomial(5,.5,f);
        String[] expected={"0.5","0.8125","0.96875","1"};
        for(int i=0;i<4;i++)near(Double.parseDouble(bin.probabilityAt(i)),Double.parseDouble(expected[i]),1e-10,"binom cd row "+i);
        DistributionList pd=new DistributionList(DistributionList.Kind.BINOMIAL_PD);
        pd.insert("2");pd.exe();pd.calculateBinomial(5,.5,f);
        near(Double.parseDouble(pd.probabilityAt(0)),.3125,1e-10,"binom PD");
        DistributionList pois=new DistributionList(DistributionList.Kind.POISSON_PD);
        pois.insert("0");pois.exe();pois.calculatePoisson(0,f);
        near(Double.parseDouble(pois.probabilityAt(0)),1,1e-10,"zero poisson mean allowed");
        DistributionList poisCd=new DistributionList(DistributionList.Kind.POISSON_CD);
        poisCd.insert("2");poisCd.exe();poisCd.calculatePoisson(3,f);
        near(Double.parseDouble(poisCd.probabilityAt(0)),Math.exp(-3)*(1+3+4.5),1e-9,"Poisson CD");
        DistributionList rowError=new DistributionList(DistributionList.Kind.BINOMIAL_PD);
        rowError.insert("8");rowError.exe();rowError.calculateBinomial(5,.5,f);
        check("ERROR".equals(rowError.probabilityAt(0)),"per-row invalid k shows ERROR");
        for(int i=0;i<45;i++){
            if(i>0){rowError.move("DOWN");}
            // Already started with x=8: reaching full capacity via 44 appended values.
            if(i<44){rowError.insert("1");rowError.exe();}
        }
        check(rowError.rows()==45,"45-row limit");
        boolean exceeded=false;try{rowError.insertRow();}catch(IllegalArgumentException ex){exceeded=true;}
        check(exceeded,"row insertion limit");
        String interval=CWMath.inequality(new double[]{1,0,-1},">=");
        check(interval.contains("-1")&&interval.contains("1")&&interval.contains("∞"),"quadratic interval");
        check(CWMath.inequality(new double[]{1,0,1},"<").equals("No Solution"),"no solution matches device");
        check(CWMath.inequality(new double[]{1,0,1},">=").equals("All Real Numbers"),"all-real matches device");
        System.out.println("PASS: "+assertions+" official-manual v2.2 workflow assertions");
    }
}
