import com.novacalc.app.math.NumberTable;
import com.novacalc.app.math.TableRange;

/** Self-contained TABLE workflow regressions for both calculator profiles. */
public final class V23TableTest {
    static int n=0;
    static void check(boolean value,String what){n++;if(!value)throw new AssertionError(what);}
    static void fail(Runnable action,String title){n++;try{action.run();throw new AssertionError(title);}catch(IllegalArgumentException okay){}}
    public static void main(String[] args){
        for(boolean cw:new boolean[]{true,false}){
            int type=cw?NumberTable.BOTH:NumberTable.F_ONLY;
            double[] a=TableRange.values(-1,1,.5,cw,type);
            check(a.length==5,"five values");
            check(a[0]==-1&&a[4]==1,"endpoints");
            check(TableRange.maxRows(cw,type)==30,"dual and ES limit 30");
            check(TableRange.values(0,29.5,1,cw,type).length==30,"inclusive last partial interval");
            fail(()->TableRange.values(0,30,1,cw,type),"31 rows too many");
            fail(()->TableRange.values(10,0,1,cw,type),"reverse range invalid");
            fail(()->TableRange.values(0,10,0,cw,type),"zero step invalid");
            fail(()->TableRange.values(0,10,Double.NaN,cw,type),"nan step invalid");
        }
        check(TableRange.maxRows(true,NumberTable.F_ONLY)==45,"CW f-only 45");
        check(TableRange.maxRows(true,NumberTable.G_ONLY)==45,"CW g-only 45");
        check(TableRange.values(0,44,1,true,NumberTable.F_ONLY).length==45,"45 rows accepted");
        fail(()->TableRange.values(0,45,1,true,NumberTable.G_ONLY),"46 rows rejected");
        fail(()->TableRange.values(0,Double.POSITIVE_INFINITY,1,true,NumberTable.F_ONLY),"infinite end");
        String[][] sample={{"1","1","2"},{"2","4","3"}};
        NumberTable t=new NumberTable(sample,NumberTable.BOTH);
        t.select(1,2);
        check(t.col()==2&&t.row()==1,"selection");
        t.replaceRow(1,new String[]{"4","16","5"});
        check(t.value(1,0).equals("4")&&t.value(1,1).equals("16"),"x and formula update");
        check(t.snapshot()[1][2].equals("5"),"snapshot");
        String[][] copy=t.snapshot();copy[1][1]="altered";
        check(t.value(1,1).equals("16"),"snapshot does not mutate table");
        t.insertRow(1,new String[]{"","",""},30);
        check(t.rows()==3&&t.value(1,0).isEmpty(),"insert blank row");
        t.replaceRow(1,new String[]{"3","9","4"});
        check(t.value(1,2).equals("4"),"fill inserted row");
        t.deleteRow(1);
        check(t.rows()==2&&t.value(1,1).equals("16"),"delete selected row");
        fail(()->t.insertRow(0,new String[]{"0","0","0"},2),"row limit");
        fail(()->t.replaceRow(0,new String[]{"1","2"}),"columns checked");
        fail(()->new NumberTable(sample,NumberTable.F_ONLY),"ES wrong columns");
        NumberTable g=new NumberTable(new String[][]{{"1","8"}},NumberTable.G_ONLY);
        check(g.header(1).equals("g(x)")&&g.columns()==2,"CW g-only header");
        fail(()->g.deleteRow(0),"keep a row");
        System.out.println("PASS: "+n+" v2.3 TABLE range/editor assertions");
    }
}
