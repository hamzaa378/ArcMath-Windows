package com.novacalc.app.math;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Read-only statistical calculation context for the CW Statistics Calc LCD.
 * Values stay tied to the active table; no string substitution or eval is used.
 * Identifier names are printable in the calculator expression line.
 */
public final class StatisticsExpressions {
    private StatisticsExpressions() {}
    private static void put(Map<String,Complex> m,String name,double value) {
        if(Double.isFinite(value))m.put(name.toLowerCase(Locale.ROOT),Complex.real(value));
    }
    public static Map<String,Complex> variables(StatisticsTable table,String regression) {
        if(table==null)throw new IllegalArgumentException("Enter statistics observations first");
        if(table.physicalPrecision()){
            Map<String,Complex> values=new HashMap<>();
            table.decimalStatistics().forEach((name,value)->values.put(name.toLowerCase(Locale.ROOT),Complex.physicalDecimal(value,!table.cw)));
            if(table.paired){
                try{table.decimalRegression(regression).forEach((name,value)->values.put(name.toLowerCase(Locale.ROOT),Complex.physicalDecimal(value,!table.cw)));}
                catch(IllegalArgumentException ignored){/* Other statistics remain available. */}
            }
            return values;
        }
        StatisticsTable.Summary s=table.summary();
        Map<String,Complex> m=new HashMap<>();
        put(m,"n",s.n);put(m,"sumX",s.sumX);put(m,"sumX2",s.sumX2);
        put(m,"sumX3",s.sumX3);put(m,"sumX4",s.sumX4);
        put(m,"meanX",s.meanX);put(m,"sigmaX",s.popSdX);put(m,"sx",s.sampleSdX);
        put(m,"sigma2X",s.popVarX);put(m,"s2X",s.sampleVarX);
        put(m,"minX",s.minX);put(m,"maxX",s.maxX);
        if(!table.paired) {
            if(table.cw){put(m,"Q1",s.q1);put(m,"Med",s.median);put(m,"Q3",s.q3);}
        } else {
            put(m,"sumY",s.sumY);put(m,"sumY2",s.sumY2);
            put(m,"sumXY",s.sumXY);put(m,"sumX2Y",s.sumX2Y);
            put(m,"meanY",s.meanY);put(m,"sigmaY",s.popSdY);put(m,"sy",s.sampleSdY);
            put(m,"sigma2Y",s.popVarY);put(m,"s2Y",s.sampleVarY);
            put(m,"minY",s.minY);put(m,"maxY",s.maxY);
            try {
                double[] coeff=table.regression(regression);
                put(m,"regA",coeff[0]);put(m,"regB",coeff[1]);
                if(coeff.length>2)put(m,regression.equals("QUADRATIC")?"regC":"regR",coeff[2]);
            }catch(IllegalArgumentException ignored){/* Invalid regression is unavailable, not a fake 0. */}
        }
        return m;
    }
    /** Physical display label to parser-safe named statistical value. */
    public static String token(String catalogAction) {
        switch(catalogAction){
            case "q1":return "Q1";case "median":return "Med";case "q3":return "Q3";
            case "popSdX":return "sigmaX";case "popSdY":return "sigmaY";
            case "sampleSdX":return "sx";case "sampleSdY":return "sy";
            case "popVarX":return "sigma2X";case "popVarY":return "sigma2Y";
            case "sampleVarX":return "s2X";case "sampleVarY":return "s2Y";
            default:return catalogAction;
        }
    }
}
