import com.novacalc.desktop.*;
import java.util.Arrays;

/** Functional Windows/Linux-neutral mode regression using only the original engine. */
public final class DesktopModeServiceTest {
    static int assertions;
    static void ok(boolean yes,String why){assertions++;if(!yes)throw new AssertionError(why);}
    static void has(String result,String needle){ok(result.contains(needle),"Expected "+needle+" in: "+result);}
    static void fails(Runnable action,String description){
        assertions++;
        try{action.run();throw new AssertionError("Expected failure: "+description);}
        catch(IllegalArgumentException|ArithmeticException|UnsupportedOperationException expected){}
    }
    static String run(DesktopModeService s,String mode,String op,String a,String b,String c,String d){return s.run(mode,op,a,b,c,d);}
    public static void main(String[] args){
        DesktopModel model=new DesktopModel();DesktopModeService service=new DesktopModeService(model);
        ok(Arrays.asList(model.modes()).contains("STAT"),"ES modes preserved");
        ok(service.supported("STAT")&&service.supported("TABLE")&&service.supported("BASE-N"),"ES workflows");
        ok(service.operations("Calculate").length==0,"Calculate uses keypad");
        has(run(service,"STAT","Summary","1, 2, 3","","",""),"Mean = 2");
        has(run(service,"STAT","Summary","1, 2, 3","","",""),"Median = 2");
        has(run(service,"Statistics","Linear regression","1,2,3","2,4,6","",""),"b = 2");
        fails(()->run(service,"Statistics","Linear regression","1,2,3","2,4","",""),"regression mismatched lengths");
        String table=run(service,"TABLE","Generate f(x) table","x^2+1","0","2","1");
        has(table,"2\t5");
        ok(table.split("\n").length==4,"three table data rows");
        fails(()->run(service,"Table","Generate f(x) table","x","0","100","1"),"table row limit");
        has(run(service,"Distribution","Normal PDF","0","0","1",""),"0.3989");
        has(run(service,"Distribution","Normal CDF","-1","1","0","1"),"0.6826");
        String inverse=run(service,"Distribution","Inverse normal","0.5","0","1","");
        ok(Math.abs(Double.parseDouble(inverse.substring(inverse.indexOf('=')+1).trim()))<1e-9,"inverse normal near zero");
        has(run(service,"Distribution","Binomial PD","10","3","0.5",""),"0.1171875");
        has(run(service,"Distribution","Binomial CD","10","3","0.5",""),"0.171875");
        has(run(service,"Distribution","Poisson PD","0","0","",""),"= 1");
        has(run(service,"Distribution","Poisson CD","0","0","",""),"= 1");
        fails(()->run(service,"Distribution","Binomial PD","2","3","0.5",""),"invalid k");
        has(run(service,"Spreadsheet","Set cell","A1","=2+3","",""),"A1");
        has(run(service,"Spreadsheet","Calculate cell","A1","","",""),"= 5");
        has(run(service,"Spreadsheet","Set cell","B1","=A1*2","",""),"B1");
        has(run(service,"Spreadsheet","Calculate cell","B1","","",""),"= 10");
        has(run(service,"Spreadsheet","Show sheet","","","",""),"row    A");
        has(run(service,"Spreadsheet","Clear sheet","","","",""),"cleared");
        has(run(service,"BASE-N","Hexadecimal","FF+1","","",""),"DEC: 256");
        has(run(service,"Base-N","Binary","1010+1","","",""),"DEC: 11");
        has(run(service,"Base-N","Decimal","12 AND 10","","",""),"DEC: 8");
        fails(()->run(service,"BASE-N","Binary","2+1","","",""),"invalid binary digit");
        has(run(service,"EQN","Solve linear system","2,1; 1,-1","5,1","",""),"[2, 1]");
        has(run(service,"Equation","Polynomial roots","1,-3,2","","",""),"x1");
        has(run(service,"Equation","Numeric SOLVE","x^2=9","x","2",""),"Converged = true");
        has(run(service,"Inequality","Greater than zero","1,0,-4","","",""),"Solutions:");
        has(run(service,"Matrix","Determinant","1,2;3,4","","",""),"-2");
        has(run(service,"Matrix","Inverse","1,0;0,2","","",""),"0.5");
        has(run(service,"Matrix","Multiply","1,2;3,4","2,0;0,2","",""),"8");
        has(run(service,"Matrix","Rank","1,2;2,4","","",""),"= 1");
        fails(()->run(service,"Matrix","Inverse","1,2;2,4","","",""),"singular matrix");
        has(run(service,"Vector","Dot","1,2,3","4,5,6","",""),"32");
        has(run(service,"Vector","Cross","1,0,0","0,1,0","",""),"[0, 0, 1]");
        has(run(service,"Vector","Magnitude","3,4","","",""),"= 5");
        has(run(service,"Vector","Angle (degrees)","1,0","0,1","",""),"90");
        has(run(service,"Ratio","A:B = X:D","2","3","9",""),"= 6");
        has(run(service,"Ratio","A:B = C:X","2","3","9",""),"= 13.5");
        has(run(service,"Math Box","Coin toss","1","6","",""),"Coin toss");
        model.switchProfile(DesktopModel.Profile.CW);
        ok(model.modes().length==13,"all CW app names preserved");
        for(String mode:model.modes())ok(service.supported(mode),"CW app not mapped "+mode);
        ok(model.modes().length==13,"all CW preserved");
        System.out.println("PASS: "+assertions+" v4.20 desktop mode-engine checks");
    }
}
