package com.novacalc.app.math;

/** Input/output choices are distinct: a linear fraction is neither a stacked
 * MathO fraction nor a forced DecimalO result. Keep these semantics independent
 * of the selected calculation app, display font or physical keymap. */
public final class PhysicalInputOutput {
    private PhysicalInputOutput(){}
    public static final class Choice {
        public final String label;
        public final boolean naturalInput,exactOutput,linearOutput;
        private Choice(String label,boolean naturalInput,boolean exactOutput,boolean linearOutput){
            this.label=label;this.naturalInput=naturalInput;
            this.exactOutput=exactOutput;this.linearOutput=linearOutput;
        }
        public boolean stackedMathOutput(){return exactOutput&&!linearOutput;}
        public boolean decimalOnlyOutput(){return !exactOutput;}
    }
    private static final Choice[] CW={
        new Choice("MathI/MathO",true,true,false),
        new Choice("MathI/DecimalO",true,false,false),
        new Choice("LineI/LineO",false,true,true),
        new Choice("LineI/DecimalO",false,false,true)
    };
    private static final Choice[] ES={
        new Choice("MthIO • MathO",true,true,false),
        new Choice("MthIO • LineO",true,true,true),
        new Choice("LineIO",false,true,true)
    };
    public static int checkedCwChoice(int choice){return choice>=0&&choice<CW.length?choice:0;}
    public static int checkedEsChoice(int choice){return choice>=0&&choice<ES.length?choice:0;}
    public static Choice cw(int index){
        if(index<0||index>=CW.length)throw new IllegalArgumentException("CW Input/Output index");
        return CW[index];
    }
    public static Choice es(int index){
        if(index<0||index>=ES.length)throw new IllegalArgumentException("ES Input/Output index");
        return ES[index];
    }
    public static int legacyCw(boolean naturalInput,boolean exact){
        return naturalInput?(exact?0:1):(exact?2:3);
    }
    public static int legacyEs(boolean naturalInput,boolean exact){
        return naturalInput?(exact?0:1):2;
    }
}
