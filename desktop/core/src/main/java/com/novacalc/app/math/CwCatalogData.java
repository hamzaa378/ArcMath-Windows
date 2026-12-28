package com.novacalc.app.math;

/** Original fx-991CW category paths for constants and conversion commands.
 * The available values are independently provided approximations and are not a
 * certification of bit-identical 2018 CODATA constants or firmware precision.
 * This model deliberately does not include later CW+ catalog shortcuts.
 */
public final class CwCatalogData {
    private CwCatalogData() {}
    public static final String[] CONSTANT_CATEGORIES={
        "Universal","Electromagnetic","Atomic&Nuclear","Physico-Chem","Adopted Values","Other"};
    public static final String[][] CONSTANT_NAMES={
        {"h","ℏ","c","ε₀","μ₀","Z₀","G","lₚ","tₚ"},
        {"μN","μB","e","Φ₀","G₀","KJ","RK"},
        {"mp","mn","me","mμ","a₀","α","re","λC","γp","λCp","λCn","R∞","μp","μe","μn","μμ","mτ"},
        {"mu","F","NA","k","Vm","R","c₁","c₂","σ"},
        {"gn","atm","RK-90","KJ-90"},
        {"t"}
    };
    private static final double H=6.62607015e-34,E=1.602176634e-19,C=299792458;
    public static final double[][] CONSTANT_VALUES={
        {H,H/(2*Math.PI),C,8.8541878128e-12,1.25663706212e-6,376.730313668,6.67430e-11,1.616255e-35,5.391247e-44},
        {5.0507837461e-27,9.2740100783e-24,E,2.067833848e-15,7.748091729e-5,2*E/H,H/(E*E)},
        {1.67262192369e-27,1.67492749804e-27,9.1093837015e-31,1.883531627e-28,5.29177210903e-11,
          0.0072973525693,2.8179403262e-15,2.42631023867e-12,267522187.44,1.32140985539e-15,
          1.31959090581e-15,10973731.568160,1.41060679736e-26,-9.2847647043e-24,-9.6623651e-27,-4.49044830e-26,3.16754e-27},
        {1.66053906660e-27,96485.33212,6.02214076e23,1.380649e-23,0.02241396954,
         8.314462618,3.741771852e-16,0.01438776877,5.670374419e-8},
        {9.80665,101325,25812.807,483597.9e9},
        {273.15}
    };
    public static final String[] CONVERSION_CATEGORIES={
        "Length","Area","Volume","Mass","Velocity","Pressure","Energy","Power","Temperature"};
    public static final String[][] CONVERSION_NAMES={
        {"in→cm","cm→in","ft→m","m→ft","yd→m","m→yd","mile→km","km→mile","n mile→m","m→n mile","pc→km","km→pc"},
        {"acre→m²","m²→acre"},
        {"gal(US)→L","L→gal(US)","gal(UK)→L","L→gal(UK)"},
        {"oz→g","g→oz","lb→kg","kg→lb"},
        {"km/h→m/s","m/s→km/h"},
        {"atm→Pa","Pa→atm","mmHg→Pa","Pa→mmHg","kgf/cm²→Pa","Pa→kgf/cm²","lbf/in²→kPa","kPa→lbf/in²"},
        {"kgf·m→J","J→kgf·m","J→cal₁₅","cal₁₅→J"},
        {"hp→kW","kW→hp"},
        {"°F→°C","°C→°F"}
    };
    /** Multiplicative base factors for each forward/reverse command pair. */
    private static final double[] FACTORS={2.54,0.3048,0.9144,1.609344,1852.,3.085677581491367e13,
        4046.8564224,3.785411784,4.54609,28.349523125,0.45359237,1/3.6,
        101325.,133.322387415,98066.5,6.894757293168,9.80665,4.1858,0.7456998715822702,1.};
    public static int totalConstants(){int n=0;for(String[] group:CONSTANT_NAMES)n+=group.length;return n;}
    public static int totalConversions(){int n=0;for(String[] group:CONVERSION_NAMES)n+=group.length;return n;}
    public static double constant(int category,int entry){return CONSTANT_VALUES[category][entry];}
    /** Preserve declared decimal constants; exact SI-derived constants use
     * guard precision, while the published CODATA measured digits remain
     * approximations rather than fabricated extra precision. */
    public static java.math.BigDecimal constantDecimal(int category,int entry){
        java.math.MathContext mc=new java.math.MathContext(40,java.math.RoundingMode.HALF_UP);
        java.math.BigDecimal h=new java.math.BigDecimal("6.62607015e-34"),e=new java.math.BigDecimal("1.602176634e-19");
        if(category==0&&entry==1)return h.divide(new java.math.BigDecimal("6.283185307179586476925286766559005768394"),mc);
        if(category==1){
            if(entry==3)return h.divide(e.multiply(java.math.BigDecimal.valueOf(2)),mc);
            if(entry==4)return e.multiply(e).multiply(java.math.BigDecimal.valueOf(2)).divide(h,mc);
            if(entry==5)return e.multiply(java.math.BigDecimal.valueOf(2)).divide(h,mc);
            if(entry==6)return h.divide(e.multiply(e),mc);
        }
        if(category==3){
            if(entry==1)return e.multiply(new java.math.BigDecimal("6.02214076e23"));
            if(entry==5)return new java.math.BigDecimal("1.380649e-23").multiply(new java.math.BigDecimal("6.02214076e23"));
        }
        return java.math.BigDecimal.valueOf(constant(category,entry));
    }
    public static java.math.BigDecimal convertDecimal(int category,int entry,java.math.BigDecimal value){
        java.math.MathContext mc=new java.math.MathContext(40,java.math.RoundingMode.HALF_UP);
        java.math.BigDecimal five=java.math.BigDecimal.valueOf(5),nine=java.math.BigDecimal.valueOf(9),thirtyTwo=java.math.BigDecimal.valueOf(32);
        if(category==8)return entry==0?value.subtract(thirtyTwo).multiply(five).divide(nine,mc):value.multiply(nine).divide(five,mc).add(thirtyTwo);
        if(category==4)return entry==0?value.divide(new java.math.BigDecimal("3.6"),mc):value.multiply(new java.math.BigDecimal("3.6"));
        if(category==6&&entry>=2)return entry==2?value.divide(new java.math.BigDecimal("4.1858"),mc):value.multiply(new java.math.BigDecimal("4.1858"));
        int pair=0;for(int i=0;i<category;i++)pair+=CONVERSION_NAMES[i].length/2;
        pair+=entry/2;
        java.math.BigDecimal factor=java.math.BigDecimal.valueOf(FACTORS[pair]);
        return entry%2==0?value.multiply(factor):value.divide(factor,mc);
    }
    public static String constantName(int category,int entry){return CONSTANT_NAMES[category][entry];}
    public static String conversionName(int category,int entry){return CONVERSION_NAMES[category][entry];}
    public static double convert(int category,int entry,double value){
        if(!Double.isFinite(value))throw new IllegalArgumentException("Finite value required");
        if(category==8)return entry==0?(value-32)*5/9:value*9/5+32;
        if(category==6&&entry>=2)return entry==2?value/4.1858:value*4.1858;
        int pair=0;
        for(int i=0;i<category;i++)pair+=CONVERSION_NAMES[i].length/2;
        pair+=entry/2;
        double k=FACTORS[pair];return entry%2==0?value*k:value/k;
    }
    /** Authentic-looking LCD command label; arithmetic continues to use the
     * complete internal numeric expression to avoid rounding the factor.
     * It is only displayed while that expression remains unedited. */
    public static String presentation(int category,int entry,String prior){
        if(category<0||category>=CONVERSION_NAMES.length||entry<0||entry>=CONVERSION_NAMES[category].length)
            throw new IllegalArgumentException("Invalid unit conversion");
        String source=prior==null||prior.trim().isEmpty()?"Ans":prior.trim();
        if(source.length()>1 && !(source.matches("[A-Za-z][A-Za-z0-9]*")||source.matches("[0-9.]+")))
            source="("+source+")";
        return source+CONVERSION_NAMES[category][entry];
    }
    public static String applyExpression(int category,int entry,String prior){
        // When the command is inserted with an empty entry, the physical
        // calculator has an implicit preceding Ans operand. Never reject the
        // menu selection and never substitute an unexplained value of one.
        if(prior==null||prior.trim().isEmpty())prior="ans";
        if(category==8)return entry==0?"(("+prior+")-32)*5/9":"(("+prior+")*9/5)+32";
        if(category==6&&entry>=2)return "("+prior+")*"+Double.toString(convert(category,entry,1));
        double factor=convert(category,entry,1);
        return "("+prior+")*"+Double.toString(factor);
    }
}
