import com.novacalc.app.math.*;
import java.util.*;

/** Original 991CW menu order, row-local Distribution errors, reset data partition. */
public final class V40ModeEngineTest {
    private static int assertions;
    private static void ok(boolean value,String label){assertions++;if(!value)throw new AssertionError(label);}
    private static void eq(Object expected,Object actual,String label){
        ok(Objects.equals(expected,actual),label+" expected="+expected+" actual="+actual);
    }
    private static void rejects(Runnable action,String label){
        try{action.run();throw new AssertionError(label+" unexpectedly accepted");}
        catch(IllegalArgumentException expected){assertions++;}
    }
    public static void main(String[] args){
        String[] labels={"Binomial PD","Binomial CD","Normal PD","Normal CD",
            "Inverse Normal","Poisson PD","Poisson CD"};
        eq(Arrays.asList(labels),Arrays.asList(CwDistributionMenu.OPTIONS),"CW official distribution order");
        int[] original={3,4,0,1,2,5,6};
        for(int i=0;i<7;i++)eq(original[i],CwDistributionMenu.internalKind(i),"distribution mapped index "+i);
        for(int i=0;i<7;i++)eq(i>=2&&i<=4,CwDistributionMenu.isNormal(i),"normal List branch absence "+i);
        eq(DistributionList.Kind.BINOMIAL_PD,CwDistributionMenu.listKind(0),"binomial PD List mapping");
        eq(DistributionList.Kind.BINOMIAL_CD,CwDistributionMenu.listKind(1),"binomial CD List mapping");
        eq(DistributionList.Kind.POISSON_PD,CwDistributionMenu.listKind(5),"poisson PD List mapping");
        eq(DistributionList.Kind.POISSON_CD,CwDistributionMenu.listKind(6),"poisson CD List mapping");
        rejects(()->CwDistributionMenu.listKind(2),"Normal PD cannot open list");
        rejects(()->CwDistributionMenu.listKind(4),"Inverse Normal cannot open list");
        rejects(()->CwDistributionMenu.internalKind(-1),"negative menu index");
        rejects(()->CwDistributionMenu.internalKind(7),"out-of-range index");
        DistributionList dist=new DistributionList(DistributionList.Kind.BINOMIAL_PD);
        dist.set(0,"2");dist.insertRow();dist.set(0,"-1");dist.select(1);
        dist.insertRow();dist.set(1,"6");
        dist.calculateBinomial(5,.5,new DisplayFormat());
        eq("ERROR",dist.probabilityAt(0),"negative x produces row-local P error");
        eq("ERROR",dist.probabilityAt(1),"x above N produces row-local P error");
        ok(!dist.probabilityAt(2).equals("ERROR"),"valid x row still evaluates");
        eq(3,dist.values().size(),"invalid x values retained in List");
        dist.select(0);dist.insert("3");dist.commit();
        ok(!dist.calculated(),"editing a row invalidates all displayed P values");
        eq(45,DistributionList.MAX_ROWS,"physical list maximum remains 45 rows");
        for(CwResetPolicy.Kind kind:CwResetPolicy.Kind.values()){
            boolean expectedData=kind!=CwResetPolicy.Kind.VARIABLE_MEMORY;
            boolean expectedVars=kind!=CwResetPolicy.Kind.SETTINGS_DATA;
            eq(expectedData,CwResetPolicy.clearsAppData(kind),"data reset partition "+kind);
            eq(expectedVars,CwResetPolicy.clearsUserMemory(kind),"memory reset partition "+kind);
            ok(CwResetPolicy.preservesContrastAndPowerOff(kind),"hardware options preserved "+kind);
        }
        eq("Settings & Data",CwResetPolicy.label(CwResetPolicy.Kind.SETTINGS_DATA),"reset label");
        eq("Variable Memory",CwResetPolicy.label(CwResetPolicy.Kind.VARIABLE_MEMORY),"memory label");
        eq("Initialize All",CwResetPolicy.label(CwResetPolicy.Kind.INITIALIZE_ALL),"initialize label");
        System.out.println("PASS: "+assertions+" v4.0 documented CW engine/policy assertions");
    }
}
