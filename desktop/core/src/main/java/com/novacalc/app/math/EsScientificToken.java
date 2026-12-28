package com.novacalc.app.math;

/** One internal UTF-16 code unit per physical ES scientific command.
 * The private-use characters are never drawn directly; LCD presentation
 * expands them to their calculator labels. Keeping a single token preserves
 * cursor/delete semantics, implicit multiplication, and input byte limits. */
public final class EsScientificToken {
    private EsScientificToken(){}
    private static final int CONSTANT=0xE100, CONVERSION=0xE140;
    public static final char EULER='\uE182';
    public static String euler(){return String.valueOf(EULER);}
    private static final String[] SYMBOLS={
        "mₚ","mₙ","mₑ","mμ","a₀","h","μN","μB","ℏ","α","re","λC","γp","λCp","λCn","R∞",
        "u","μp","μe","μn","μμ","F","e","NA","k","Vm","R","c₀","c₁","c₂","σ","ε₀","μ₀",
        "Φ₀","g","G₀","Z₀","t","G","atm"
    };
    private static void check(int code){if(code<1||code>40)throw new IllegalArgumentException("Expected code 01–40");}
    public static String constant(int code){check(code);return String.valueOf((char)(CONSTANT+code-1));}
    public static String conversion(int code){check(code);return String.valueOf((char)(CONVERSION+code-1));}
    public static boolean isConstant(char c){return c>=CONSTANT&&c<CONSTANT+40;}
    public static boolean isConversion(char c){return c>=CONVERSION&&c<CONVERSION+40;}
    // ES PLUS second edition uses the 2014, not current, CODATA set.
    // https://physics.nist.gov/cuu/Constants/ArchiveASCII/allascii_2014.txt
    // 26: standard 273.15 K / 100 kPa value (Casio English page has a
    // transposed temperature typo); confirm exact stored value on hardware.
    private static final double[] VALUES_2014={
        1.672621898e-27,1.674927471e-27,9.10938356e-31,1.883531594e-28,
        5.2917721067e-11,6.626070040e-34,5.050783699e-27,9.274009994e-24,
        1.054571800e-34,7.2973525664e-3,2.8179403227e-15,2.4263102367e-12,
        2.675221900e8,1.32140985396e-15,1.31959090481e-15,10973731.568508,
        1.660539040e-27,1.4106067873e-26,-9.284764620e-24,-9.6623650e-27,
        -4.49044826e-26,96485.33289,1.6021766208e-19,6.022140857e23,
        1.38064852e-23,0.022710947,8.3144598,299792458,
        3.741771790e-16,1.43877736e-2,5.670367e-8,
        1/(4*Math.PI*1e-7*299792458d*299792458d),4*Math.PI*1e-7,
        2.067833831e-15,9.80665,7.7480917310e-5,
        4*Math.PI*1e-7*299792458d,273.15,6.67408e-11,101325
    };
    public static double value(char c){return VALUES_2014[c-CONSTANT];}
    public static int code(char c){return c-CONVERSION+1;}
    public static boolean contains(String value){return value!=null&&(value.contains("pow10(")||value.chars().anyMatch(c->isConstant((char)c)||isConversion((char)c)||c==SexagesimalMath.ENTRY||c==EULER||EngineeringSymbols.isToken((char)c)||CwScientificToken.isToken((char)c)||PhysicalPowerToken.isToken((char)c)||PhysicalRandomToken.isToken((char)c)||c==SheetMath.IMPLICIT_E.charAt(0)));}
    public static String display(String value){
        if(value==null||!contains(value))return value;
        StringBuilder out=new StringBuilder();
        for(char c:value.toCharArray()){
            if(isConstant(c))out.append(SYMBOLS[c-CONSTANT]);
            else if(isConversion(c))out.append(EsMetricConversions.commandLabel(code(c)));
            else if(c==SexagesimalMath.ENTRY)out.append('°');
            else if(c==EULER)out.append('e');
            else if(EngineeringSymbols.isToken(c))out.append(EngineeringSymbols.label(c));
            else if(CwScientificToken.isToken(c))out.append(CwScientificToken.label(c));
            else if(PhysicalPowerToken.isToken(c))out.append(PhysicalPowerToken.label(c));
            else if(PhysicalRandomToken.isToken(c))out.append("Ran#");
            else if(c==SheetMath.IMPLICIT_E.charAt(0))out.append("E");
            else out.append(c);
        }
        return out.toString().replace("pow10(","10^(");
    }
}
