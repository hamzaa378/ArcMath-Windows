import com.novacalc.app.math.PracticalMath;
import com.novacalc.app.math.PracticalMath.Tool;
import com.novacalc.app.math.PracticalMath.Conversion;
import java.util.Random;

/** Standalone, deterministic offline workflow regression. */
public final class V4218PracticalMathTest {
    private static int checked=0;
    static void assertNear(double actual,double expected,double tol,String label){
        checked++;
        if(!Double.isFinite(actual)||Math.abs(actual-expected)>tol)
            throw new AssertionError(label+": expected "+expected+" got "+actual);
    }
    static void ok(boolean condition,String label){checked++;if(!condition)throw new AssertionError(label);}
    static double v(Tool tool,String field,String...input){return PracticalMath.calculate(tool,input).get(field);}
    static void bad(Tool tool,String... input){
        checked++;
        try{PracticalMath.calculate(tool,input);throw new AssertionError("Did not reject invalid "+tool);}
        catch(IllegalArgumentException expected){}
    }
    public static void main(String[] args){
        assertNear(v(Tool.CHECKOUT,"Total","100","2","10","5"),189,1e-9,"checkout");
        assertNear(v(Tool.CHECKOUT,"Tax","100","2","10","5"),9,1e-9,"discount-before-tax");
        assertNear(v(Tool.TAX_INCLUDED,"Before tax","118","18"),100,1e-10,"inclusive tax");
        assertNear(v(Tool.TAX_INCLUDED,"Tax included","118","18"),18,1e-10,"included tax portion");
        assertNear(v(Tool.TIP_SPLIT,"Per person","80","15","4"),23,1e-10,"tip split");
        assertNear(v(Tool.UNIT_PRICE,"A per unit","7.5","3","13","5"),2.5,1e-12,"unit price");
        assertNear(v(Tool.UNIT_PRICE,"B per unit","7.5","3","13","5"),2.6,1e-12,"unit price B");
        assertNear(v(Tool.PROFIT,"Gross profit","60","100","3"),120,1e-9,"profit");
        assertNear(v(Tool.PROFIT,"Gross margin","60","100","3"),40,1e-9,"margin vs markup");
        assertNear(v(Tool.PROFIT,"Markup on cost","60","100","3"),200.0/3,1e-9,"markup on cost");
        ok(!PracticalMath.calculate(Tool.PROFIT,"0","10","3").values().containsKey("Markup on cost"),
           "markup of zero cost is undefined, never invented");
        assertNear(v(Tool.PERCENT_CHANGE,"Percent change","120","150"),25,1e-9,"percent change");
        assertNear(v(Tool.PERCENT_OF,"Percent amount","100","12.5"),12.5,1e-9,"percent of");
        assertNear(v(Tool.LOAN,"Monthly payment","120000","6","30","0"),719.460,0.001,"mortgage");
        assertNear(v(Tool.LOAN,"Balance after payments","120000","6","30","360"),0,1e-9,"loan fully paid");
        assertNear(v(Tool.LOAN,"Balance after payments","1200","0","1","6"),600,1e-10,"zero-interest balance");
        assertNear(v(Tool.SAVINGS,"Projected balance","1000","100","0","1"),2200,1e-9,"zero-return savings");
        assertNear(v(Tool.TRIP_FUEL,"Estimated cost","250","12.5","1.8"),36,1e-9,"fuel cost");
        assertNear(v(Tool.TRIP_TIME,"Total minutes","100","50","15"),135,1e-9,"trip time");
        assertNear(v(Tool.ENERGY,"Estimated cost","1000","2","30","0.15"),9,1e-9,"energy tariff");
        assertNear(v(Tool.RECIPE,"New ingredient amount","4","6","200"),300,1e-10,"recipe scale");
        assertNear(v(Tool.COVERAGE,"Packs required","24","10","10"),3,1e-9,"coverage round up");
        assertNear(v(Tool.OHM,"Current","12","6","2"),2,1e-9,"Ohm current");
        assertNear(v(Tool.OHM,"Power","12","6","2"),24,1e-9,"Ohm power");
        assertNear(v(Tool.OHM,"Energy","12","6","2"),0.048,1e-9,"Ohm energy");
        assertNear(PracticalMath.calculate(Tool.CONVERT,Conversion.CELSIUS_F,"0").get("Converted value"),
                32,1e-12,"Celsius to F");
        assertNear(PracticalMath.calculate(Tool.CONVERT,Conversion.F_CELSIUS,"212").get("Converted value"),
                100,1e-12,"Fahrenheit to C");
        assertNear(PracticalMath.calculate(Tool.CONVERT,Conversion.LITRES_US_GAL,"3.785411784").get("Converted value"),
                1,1e-12,"litre to US gallon");
        assertNear(PracticalMath.calculate(Tool.CONVERT,Conversion.SQM_SQFT,"0.09290304").get("Converted value"),
                1,1e-12,"square feet");
        for(Tool t:Tool.values()){ok(t.fields!=null && t.label!=null && !t.category.isEmpty(),"tool metadata "+t);}
        bad(Tool.CHECKOUT,"100","2","101","5");
        bad(Tool.CHECKOUT,"100","2","-1","5");
        bad(Tool.CHECKOUT,"100","0","0","5");
        bad(Tool.TIP_SPLIT,"100","10","2.5");
        bad(Tool.TIP_SPLIT,"100","10","0");
        bad(Tool.UNIT_PRICE,"10","0","12","2");
        bad(Tool.LOAN,"1000","4","0","0");
        bad(Tool.LOAN,"1000","4","1","13");
        bad(Tool.LOAN,"1000","4","1.1","0");
        bad(Tool.LOAN,"1000","4","1","0.5");
        bad(Tool.SAVINGS,"0","0","-100","1");
        bad(Tool.ENERGY,"100","25","1","0.2");
        bad(Tool.COVERAGE,"100","0","2");
        bad(Tool.OHM,"12","0","1");
        bad(Tool.CHECKOUT,"NaN","2","0","1");
        bad(Tool.CHECKOUT,"Infinity","2","0","1");
        bad(Tool.CHECKOUT,"1,000","2","0","1");
        bad(Tool.PERCENT_CHANGE,"0","2");
        bad(Tool.CONVERT,"12");
        bad(Tool.CHECKOUT,"1","2","3");
        Random random=new Random(42108);
        for(int i=0;i<1000;i++){
            double x=random.nextDouble()*100000+0.001;
            double tax=random.nextDouble()*100;
            double gross=x*(1+tax/100);
            assertNear(v(Tool.TAX_INCLUDED,"Before tax",Double.toString(gross),Double.toString(tax)),
                    x,1e-7,"tax round-trip "+i);
            double principal=10+random.nextDouble()*100000;
            double apr=random.nextDouble()*15;
            double years=1+random.nextInt(40);
            double payment=v(Tool.LOAN,"Monthly payment",Double.toString(principal),Double.toString(apr),Double.toString(years),"0");
            ok(payment>0 && Double.isFinite(payment),"finite amortization "+i);
            double bal=v(Tool.LOAN,"Balance after payments",Double.toString(principal),Double.toString(apr),Double.toString(years),"0");
            assertNear(bal,principal,1e-6,"loan balance start "+i);
            double saved=v(Tool.SAVINGS,"Projected balance","0",Double.toString(10+random.nextDouble()*1000),"0",Double.toString(years));
            ok(saved>=0,"savings nonnegative "+i);
        }
        for(Conversion convert:Conversion.values()){
            double v=PracticalMath.calculate(Tool.CONVERT,convert,"37.5").get("Converted value");
            ok(Double.isFinite(v),"conversion finite "+convert);
        }
        System.out.println("PASS: "+checked+" v4.21.8 practical workflow assertions");
    }
}
