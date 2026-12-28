package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.math.BigDecimal;
import java.util.Random;
import javax.swing.SwingUtilities;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;

public final class PhysicalStatisticsPrecisionAudit {
    static void equal(double got,double expected,String label){
        demand(Math.abs(got-expected)<=Math.abs(expected)*2e-12+1e-280,label+": expected "+expected+" but got "+got);
    }
    static void put(StatisticsTable t,int row,int column,String value){t.setDecimal(row,column,new BigDecimal(value));}
    static void core(){
        test("STAT cancellation preserves small residual and high-offset variance",()->{
            var t=new StatisticsTable(true,false,false,true);
            put(t,0,0,"1e20");put(t,1,0,"1");put(t,2,0,"-1e20");
            equal(t.summary().sumX,1,"sum");
            t=new StatisticsTable(true,false,false,true);
            put(t,0,0,"100000000000000000000");put(t,1,0,"100000000000000000001");put(t,2,0,"100000000000000000002");
            equal(t.summary().popVarX,2./3,"population variance");
            equal(t.summary().sampleSdX,1,"sample sd");
            demand(t.text(1,0).equals("100000000000000000001"),"unrounded cell");
        });
        test("STAT regression preserves tiny positive-frequency variation and excludes zero-weight observations",()->{
            var t=new StatisticsTable(true,true,true,true);
            for(int i=0;i<3;i++){t.set(i,0,1e-90*(i+1));t.set(i,1,2e-90*(i+1));}
            t.set(3,0,9e99);t.set(3,1,-9e99);t.set(3,2,0);
            equal(t.summary().r,1,"correlation");
            equal(t.regression("LINEAR")[1],2,"slope");
            equal(t.estimateY("LINEAR",4e-90),8e-90,"predicted y");
            equal(t.estimateX("LINEAR",8e-90)[0],4e-90,"estimated x");
            demand(t.regression("LOG").length==3,"ignored zero weight in transform");
        });
        test("STAT exact-decimal linear fit survives indistinguishable binary64 input values",()->{
            var t=new StatisticsTable(true,true,false,true);
            for(int i=0;i<3;i++){
                put(t,i,0,new BigDecimal("100000000000000000000").add(BigDecimal.valueOf(i)).toString());
                t.set(i,1,2*i+5);
            }
            equal(t.regression("LINEAR")[1],2,"slope");
            equal(t.regression("LINEAR")[2],1,"r");
            equal(t.estimateY("LINEAR",1e20),5,"centered prediction");
        });
        test("STAT weighted manual example and sample quartile",()->{
            var t=new StatisticsTable(true,false,true,true);
            int[] counts={1,2,1,2,2,2,3,4,2,1};
            int total=0,sum=0,sq=0;
            for(int i=0;i<counts.length;i++){int x=i+1,w=counts[i];t.set(i,0,x);t.set(i,1,w);total+=w;sum+=x*w;sq+=x*x*w;}
            var s=t.summary();equal(s.n,total,"n");equal(s.meanX,(double)sum/total,"mean");
            equal(s.popVarX,((double)sq-sum*(double)sum/total)/total,"variance");
            equal(s.q1,4,"Q1");equal(s.median,6.5,"median");equal(s.q3,8,"Q3");
        });
        test("STAT skips impossible zero-weight log samples; inverse and power domains checked",()->{
            var t=new StatisticsTable(true,true,true,true);
            for(int i=0;i<3;i++){double x=i+1;t.set(i,0,x);t.set(i,1,3*x*x);}
            t.set(3,0,-1);t.set(3,1,-4);t.set(3,2,0);
            equal(t.regression("POWER")[1],2,"power coefficient");
            equal(t.estimateY("POWER",4),48,"power y");
            try{t.estimateX("POWER",0);throw new AssertionError("accepted x=0 outside log-transform domain");}catch(IllegalArgumentException expected){}
        });
    }
    static void ui(){
        test("CW STAT key entry and VARIABLE store retain physical decimal precision",()->{
            var a=ModeInputOutputAudit.cw("Statistics");
            cap(a,"EXE");for(char k:"100000000000000000001".toCharArray())cap(a,Character.toString(k));cap(a,"EXE","UP");
            demand(a.hardwareSession().statisticsTable().decimalValue(0,0).compareTo(new BigDecimal("100000000000000000001"))==0,"exact entry");
            cap(a,"VARIABLE","EXE","EXE");
            demand(a.model().variable("A").decimalValue().compareTo(new BigDecimal("100000000000000000001"))==0,"exact store");
        });
    }
    static void properties(){
        Random r=new Random(42623122);int comparisons=0;
        for(int trial=0;trial<500;trial++){
            var t=new StatisticsTable(true,true,true,true);
            BigDecimal offset=new BigDecimal("1e"+(10+r.nextInt(11)));
            long n=0,sum=0,sq=0;
            int count=3+r.nextInt(12),a=r.nextInt(10)-5,b=1+r.nextInt(8);
            for(int i=0;i<count;i++){
                int x=i+1,w=r.nextInt(100)+1;
                t.setDecimal(i,0,offset.add(BigDecimal.valueOf(x)));
                t.set(i,1,a+b*x);t.set(i,2,w);
                n+=w;sum+=w*x;sq+=w*x*x;
            }
            var s=t.summary();
            double var=(sq-(double)sum*sum/n)/n;
            equal(s.popVarX,var,"trial "+trial+" population variance");
            equal(s.sampleVarX,var*n/(n-1),"trial "+trial+" sample variance");
            equal(s.popVarY,var*b*b,"trial "+trial+" y variance");
            equal(s.r,1,"trial "+trial+" correlation");
            equal(t.regression("LINEAR")[1],b,"trial "+trial+" slope");
            equal(t.estimateY("LINEAR",offset.doubleValue()),a,"trial "+trial+" estimate at offset");
            comparisons+=6;
        }
        System.out.println("PASS weighted STAT independent integer moment/line cases: "+comparisons);
    }
    public static void main(String[] args)throws Exception{
        core();SwingUtilities.invokeAndWait(PhysicalStatisticsPrecisionAudit::ui);
        properties();
        System.out.println("STAT precision "+passed+"/"+(passed+failures.size()));
        System.exit(failures.isEmpty()?0:1);
    }
}
