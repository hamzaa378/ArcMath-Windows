package com.novacalc.app.math;
/** fx-991ES PLUS second-edition conversion numbering; independent of the
 * legacy ArcMath conversion list. Factors are SI definitions / conventional
 * conversion values from the reference manual (NIST SP 811). */
public final class EsMetricConversions {
    private EsMetricConversions(){}
    private static final String[][] UNITS={
        {"in","cm"},{"ft","m"},{"yd","m"},{"mile","km"},{"n mile","m"},{"acre","m²"},
        {"gal(US)","L"},{"gal(UK)","L"},{"pc","km"},{"km/h","m/s"},{"oz","g"},{"lb","kg"},
        {"atm","Pa"},{"mmHg","Pa"},{"hp","kW"},{"kgf/cm²","Pa"},{"kgf·m","J"},
        {"lbf/in²","kPa"},{"°F","°C"},{"J","cal"}
    };
    private static final double[] FACTOR={2.54,.3048,.9144,1.609344,1852,4046.8564224,
        3.785411784,4.54609,3.0856775814913673e13,1.0/3.6,28.349523125,.45359237,
        101325,133.322387415,.7456998715822702,98066.5,9.80665,6.894757293168,.0,1/4.1858};
    public static String expression(int code,String prior){
        check(code);String v=prior==null||prior.isBlank()?"ans":prior;
        if(code==37)return "(("+v+")-32)*5/9";
        if(code==38)return "(("+v+")*9/5)+32";
        double f=FACTOR[(code-1)/2];
        return "("+v+")*"+Double.toString((code&1)==1?f:1/f);
    }
    public static double convert(int code,double value){
        check(code);
        if(code==37)return (value-32)*5/9;
        if(code==38)return value*9/5+32;
        double f=FACTOR[(code-1)/2];return (code&1)==1?value*f:value/f;
    }
    /** Both original physical families cite NIST SP 811. Share its
     * decimal conversion arithmetic while retaining the ES code ordering. */
    public static java.math.BigDecimal convertDecimal(int code,java.math.BigDecimal value){
        check(code);
        int[][] paths={{0,0},{0,2},{0,4},{0,6},{0,8},{1,0},{2,0},{2,2},{0,10},{4,0},{3,0},{3,2},{5,0},{5,2},{7,0},{5,4},{6,0},{5,6},{8,0},{6,2}};
        int[] p=paths[(code-1)/2];
        return CwCatalogData.convertDecimal(p[0],p[1]+(code-1)%2,value);
    }
    public static String commandLabel(int code){
        check(code);int p=(code-1)%2;String[] u=UNITS[(code-1)/2];return u[p]+"→"+u[1-p];
    }
    public static String label(int code,String prior){
        return (prior==null||prior.isBlank()?"Ans":prior)+commandLabel(code);
    }
    private static void check(int code){if(code<1||code>40)throw new IllegalArgumentException("Invalid conversion code");}
}
