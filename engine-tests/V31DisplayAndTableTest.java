import com.novacalc.app.math.*;

/** JVM regression for physical-vs-extended capacities and TABLE LCD density. */
public final class V31DisplayAndTableTest {
    private static int count=0;
    private static void check(boolean ok,String what){count++;if(!ok)throw new AssertionError(what);}
    private static void fails(Runnable run,String what){count++;try{run.run();throw new AssertionError("Expected rejection: "+what);}catch(IllegalArgumentException good){}}
    public static void main(String[] args){
        check(TableRange.maxRows(false,NumberTable.F_ONLY)==30,"ES physical max");
        check(TableRange.maxRows(true,NumberTable.F_ONLY)==45,"CW physical single max");
        check(TableRange.maxRows(true,NumberTable.G_ONLY)==45,"CW physical g max");
        check(TableRange.maxRows(true,NumberTable.BOTH)==30,"CW physical dual max");
        for(boolean cw:new boolean[]{false,true})for(int type=0;type<=2;type++){
            int physical=TableRange.maxRows(cw,type);
            final int selectedType=type;
            check(TableDisplayOptions.maximumRows(cw,type,0)==physical,"physical cap unchanged");
            check(TableRange.values(0,physical-1,1,cw,type).length==physical,"physical range");
            fails(()->TableRange.values(0,physical,1,cw,selectedType),"original overflow");
            for(int extension:new int[]{100,250,500}){
                check(TableDisplayOptions.maximumRows(cw,type,extension)==extension,"extended cap");
                check(TableRange.values(0,extension-1,1,cw,type,extension).length==extension,
                        "extended inclusive range");
                fails(()->TableRange.values(0,extension,1,cw,selectedType,extension),"extended overflow");
            }
        }
        for(int pref:new int[]{0,4,6,8,10}){
            int rows=TableDisplayOptions.visibleRows(pref,193f);
            check(rows==(pref==0?8:pref),"visible row selection");
            check(TableDisplayOptions.rowHeight(rows,193f)>=13f,"minimum dense height");
            check(44f+rows*TableDisplayOptions.rowHeight(rows,193f)<193f-8f,
                    "footer stays outside row cells");
        }
        fails(()->TableDisplayOptions.visibleRows(11,193),"illegal visible row preference");
        fails(()->TableDisplayOptions.maximumRows(true,NumberTable.BOTH,300),"illegal extension");
        fails(()->TableRange.values(0,500,1,true,NumberTable.F_ONLY,500),"501 not allowed");
        String[][] big=new String[500][2];for(int i=0;i<big.length;i++)big[i]=new String[]{""+i,""+(i*i)};
        NumberTable table=new NumberTable(big,NumberTable.F_ONLY);
        check(table.rows()==500,"500-row number table model");
        table.select(499,1);check("249001".equals(table.value(table.row(),table.col())),"last cell accessible");
        check(table.firstVisibleRow(10)==490,"last 10-row page maps exactly to model");
        check(table.firstVisibleRow(4)==496,"last 4-row page maps exactly to model");
        table.move("UP");check(table.row()==498,"extended navigation");
        check(table.snapshot().length==500,"extended snapshot");
        String[][] tooBig=new String[501][2];
        for(int i=0;i<tooBig.length;i++)tooBig[i]=new String[]{""+i,""};
        fails(()->new NumberTable(tooBig,NumberTable.F_ONLY),"cap 500 enforced");
        DisplayFormat fmt=new DisplayFormat();
        check("1.5k".equals(EngineeringSymbols.format(1500,fmt)),"kilo result");
        check("1.5m".equals(EngineeringSymbols.format(.0015,fmt)),"milli result");
        check("2M".equals(EngineeringSymbols.format(2e6,fmt)),"mega result");
        check("0".equals(EngineeringSymbols.format(0,fmt)),"zero result");
        check("1".equals(EngineeringSymbols.format(1,fmt)),"plain mantissa");
        System.out.println("PASS: "+count+" v3.1 TABLE density, 500-row extension and engineering-display assertions");
    }
}
