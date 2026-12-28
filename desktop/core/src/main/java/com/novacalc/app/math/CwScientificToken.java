package com.novacalc.app.math;
import java.math.BigDecimal;

/** Original CW scientific constants and unit conversions are atomic LCD
 * commands, not typed decimal expansions. Separate from ES 2014 constants. */
public final class CwScientificToken {
    private CwScientificToken(){}
    private static final int CONST=0xE200, CONV=0xE240;
    private static int flat(String[][] categories,int category,int entry){
        if(category<0||category>=categories.length||entry<0||entry>=categories[category].length)
            throw new IllegalArgumentException("Catalog category/entry");
        int i=entry;for(int c=0;c<category;c++)i+=categories[c].length;return i;
    }
    private static int[] path(String[][] categories,int index){
        for(int c=0;c<categories.length;c++){
            if(index<categories[c].length)return new int[]{c,index};index-=categories[c].length;
        }
        throw new IllegalArgumentException("Catalog token");
    }
    public static String constant(int c,int i){return String.valueOf((char)(CONST+flat(CwCatalogData.CONSTANT_NAMES,c,i)));}
    public static String conversion(int c,int i){return String.valueOf((char)(CONV+flat(CwCatalogData.CONVERSION_NAMES,c,i)));}
    public static boolean isConstant(char c){return c>=CONST&&c<CONST+47;}
    public static boolean isConversion(char c){return c>=CONV&&c<CONV+40;}
    public static boolean isToken(char c){return isConstant(c)||isConversion(c);}
    private static final String[][] DISPLAY_CONSTANTS={
        {"h","ℏ","c","ε₀","μ₀","Z₀","G","lₚ","tₚ"},
        {"μN","μB","e","Φ₀","G₀","Kⱼ","Rᴋ"},
        {"mₚ","mₙ","mₑ","mμ","a₀","α","rₑ","λC","γₚ","λCₚ","λCₙ","R∞","μₚ","μₑ","μₙ","μμ","mτ"},
        {"mᵤ","F","Nₐ","k","Vₘ","R","c₁","c₂","σ"},
        {"gₙ","atm","Rᴋ-90","Kⱼ-90"},{"t"}
    };
    public static String label(char ch){
        if(isConstant(ch)){int[] p=path(CwCatalogData.CONSTANT_NAMES,ch-CONST);return DISPLAY_CONSTANTS[p[0]][p[1]];}
        int[] p=path(CwCatalogData.CONVERSION_NAMES,ch-CONV);return CwCatalogData.conversionName(p[0],p[1]);
    }
    public static BigDecimal value(char ch){
        int[] p=path(CwCatalogData.CONSTANT_NAMES,ch-CONST);
        return CwCatalogData.constantDecimal(p[0],p[1]);
    }
    public static BigDecimal convert(char ch,BigDecimal value){
        int[] p=path(CwCatalogData.CONVERSION_NAMES,ch-CONV);
        return CwCatalogData.convertDecimal(p[0],p[1],value);
    }
}
