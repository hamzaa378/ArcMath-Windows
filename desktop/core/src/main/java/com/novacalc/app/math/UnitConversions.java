package com.novacalc.app.math;

/** Practical unit conversions; entries are directional, some affine. */
public final class UnitConversions {
    private UnitConversions() {}
    private static final String[][] PAIRS = {
        {"in → cm","cm → in"}, {"ft → m","m → ft"}, {"yd → m","m → yd"},
        {"mi → km","km → mi"},{"nmi → km","km → nmi"},{"acre → m²","m² → acre"},
        {"US gal → L","L → US gal"},{"UK gal → L","L → UK gal"},
        {"oz → g","g → oz"},{"lb → kg","kg → lb"},
        {"atm → Pa","Pa → atm"},{"mmHg → Pa","Pa → mmHg"},
        {"hp → kW","kW → hp"},{"kgf/cm² → Pa","Pa → kgf/cm²"},
        {"dyn → N","N → dyn"},{"cal(th) → J","J → cal(th)"},
        {"°F → °C","°C → °F"},{"kWh → J","J → kWh"},
        {"km/h → m/s","m/s → km/h"},{"knot → km/h","km/h → knot"}
    };
    private static final double[] FACTORS={2.54,0.3048,0.9144,1.609344,1.852,4046.8564224,3.785411784,4.54609,28.349523125,0.45359237,101325,133.322387415,0.7456998715822702,98066.5,1e-5,4.184,1,3600000,1.0/3.6,1.852};
    public static final String[] NAMES=new String[40];
    static{for(int i=0;i<PAIRS.length;i++){NAMES[2*i]=PAIRS[i][0];NAMES[2*i+1]=PAIRS[i][1];}}
    public static String applyExpression(int index,String prior){
        if(index<0||index>=NAMES.length)throw new IllegalArgumentException("Invalid conversion");
        String value=prior==null||prior.trim().isEmpty()?"ans":prior;
        if(index==32)return "(("+value+")-32)*5/9";
        if(index==33)return "(("+value+")*9/5)+32";
        return "("+value+")*"+Double.toString(convert(index,1));
    }
    public static String presentation(int index,String prior){
        if(index<0||index>=NAMES.length)throw new IllegalArgumentException("Invalid conversion");
        String value=prior==null||prior.trim().isEmpty()?"Ans":prior;
        if(!value.matches("[A-Za-z][A-Za-z0-9]*|[0-9.]+"))value="("+value+")";
        return value+NAMES[index].replace(" → ","→");
    }
    public static double convert(int index,double input){
        if(index<0||index>=NAMES.length||!Double.isFinite(input))throw new IllegalArgumentException("Invalid conversion");
        double output;
        if(index==32)output=(input-32)*(5.0/9.0);
        else if(index==33)output=input*(9.0/5.0)+32;
        else{
            double factor=FACTORS[index/2];
            output=index%2==0?input*factor:input/factor;
        }
        if(!Double.isFinite(output))throw new ArithmeticException("Conversion overflow");
        return output;
    }
}
