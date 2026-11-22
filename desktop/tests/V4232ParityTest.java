package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.GraphMath;
import com.novacalc.app.math.NumberTable;

/** Corrective tests for real Android Enhanced graph form and Table LCD density. */
public final class V4232ParityTest {
    private static int count;
    private static void check(boolean passed,String message){count++;if(!passed)throw new AssertionError(message);}
    public static void main(String[] args){
        DesktopModel m=new DesktopModel();m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        m.setInput("2+2"); // Android graph form defaults to saved Table function, not Calculate editor.
        m.tableF="x^2";
        EnhancedGraphWorkflow graph=new EnhancedGraphWorkflow(m);
        check(graph.value(0).equals("x^2"),"Default f(x) comes from Android Table state");
        check(graph.value(1).equals("-5")&&graph.value(2).equals("5"),"Android default X range");
        graph.press("EXE");check(graph.selected()==1,"EXE advances to Minimum x");
        graph.press("AC");graph.press("1");check(graph.value(1).equals("1"),"AC clears initial minimum for new value");
        graph.press("EXE");check(graph.selected()==2,"EXE advances to Maximum x");
        graph.press("AC");graph.press("3");check(graph.value(2).equals("3"),"AC clears initial maximum for new value");
        graph.press("EXE");check(graph.isReady(),"Graph samples chosen range using Android GraphMath");
        GraphMath.Series series=graph.graph();
        check(series.minX==1.0&&series.maxX==3.0,"Actual plotted X range is editable");
        check(Math.abs(series.maxY-9)<1e-10,"Graph uses shared AST x^2");
        check(m.tableF.equals("x^2")&&m.input().equals("2+2"),"Plotting does not overwrite calculator or Table input");
        graph=new EnhancedGraphWorkflow(m);graph.press("EXE");graph.press("AC");graph.press("3");
        graph.press("EXE");graph.press("AC");graph.press("2");graph.press("EXE");
        check(!graph.isReady()&&!graph.error().isEmpty(),"Reversed range remains editable with error");
        graph.press("AC");graph.press("4");graph.press("EXE");
        check(graph.isReady(),"Corrected range executes without reopening graph tool");
        graph=new EnhancedGraphWorkflow(m);graph.press("AC");graph.press("SHIFT");graph.press("0");
        check(graph.value(0).equals("x"),"Graph expression accepts Android physical SHIFT+0 variable x");
        check(!m.shift(),"Graph consumes physical modifier without leaking it to other modes");
        graph.press("BACK");check(graph.isClosed(),"BACK from first field cancels graph");
        m.setEnhancedTableVisibleRows(10);m.selectMode("Table");
        String[][] entries=new String[16][3];
        for(int i=0;i<entries.length;i++){entries[i][0]=Integer.toString(i);entries[i][1]=Integer.toString(i*i);entries[i][2]="";}
        m.storedNumberTable=new NumberTable(entries,NumberTable.BOTH);
        AndroidModeFlow table=new AndroidModeFlow(m);
        check(table.view().lines.length==11,"Enhanced 10-row Table density includes heading and 10 data rows");
        check(table.view().lines[10].startsWith("10"),"10th row is present in LCD view model");
        m.setEnhancedTableVisibleRows(6);
        check(table.view().lines.length==7,"Enhanced Table row density changes immediately");
        m.setEnhancedTableVisibleRows(0);
        check(table.view().lines.length==5,"Auto defaults to four data rows");
        m.switchCalculatorProfile(CalculatorProfile.CW);
        check(m.enhancedTableVisibleRows()==0,"CW does not inherit Enhanced row setting");
        m.selectMode("Table");table=new AndroidModeFlow(m);
        check(table.view().lines.length==5,"Physical CW Table remains four data rows");
        m.switchCalculatorProfile(CalculatorProfile.ES);
        boolean rejected=false;
        try{new EnhancedGraphWorkflow(m);}catch(IllegalArgumentException ex){rejected=true;}
        check(rejected,"ES cannot invoke Enhanced graph tool");
        System.out.println("PASS: "+count+" v4.23.2 Android graph, Table LCD and profile isolation checks");
    }
}
