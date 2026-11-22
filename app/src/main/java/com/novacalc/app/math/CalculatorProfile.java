package com.novacalc.app.math;

/** Five top-level calculator selections: three scientific profiles and two
 * independent commercial models. Only the scientific profiles use the AST UI. */
public enum CalculatorProfile {
    ES("ES", false, false), CW("CW", true, false), ENHANCED("ENHANCED", true, true),
    DJ_120D("DJ-120D", false, false), MJ_12D("MJ-12D", false, false);

    public final String id;
    public final boolean cwLayout;
    public final boolean extendedFeatures;
    CalculatorProfile(String id, boolean cwLayout, boolean extendedFeatures) {
        this.id=id;this.cwLayout=cwLayout;this.extendedFeatures=extendedFeatures;
    }
    public boolean isCommercial(){return this==DJ_120D||this==MJ_12D;}
    public static CalculatorProfile fromId(String value) {
        if(value==null)throw new IllegalArgumentException("Calculator profile required");
        for(CalculatorProfile p:values())if(p.id.equalsIgnoreCase(value))return p;
        throw new IllegalArgumentException("Unknown calculator profile: "+value);
    }
    public static CalculatorProfile restore(String saved,boolean oldCwPreference) {
        if(saved!=null)try{return fromId(saved);}catch(IllegalArgumentException ignored){}
        return oldCwPreference?CW:ES;
    }
}
