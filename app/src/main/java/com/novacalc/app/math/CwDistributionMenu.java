package com.novacalc.app.math;
/** Menu order taken from the original fx-991CW Distribution app guide. */
public final class CwDistributionMenu {
    private CwDistributionMenu(){}
    public static final String[] OPTIONS={"Binomial PD","Binomial CD","Normal PD",
        "Normal CD","Inverse Normal","Poisson PD","Poisson CD"};
    // Internal probability engine order is Normal PD/CD/Inv, Binomial PD/CD, Poisson PD/CD.
    private static final int[] INTERNAL={3,4,0,1,2,5,6};
    public static int internalKind(int selection){
        if(selection<0||selection>=OPTIONS.length)throw new IllegalArgumentException("Invalid distribution type");
        return INTERNAL[selection];
    }
    public static boolean isNormal(int selection){return selection>=2&&selection<=4;}
    public static DistributionList.Kind listKind(int selection){switch(selection){
        case 0:return DistributionList.Kind.BINOMIAL_PD;
        case 1:return DistributionList.Kind.BINOMIAL_CD;
        case 5:return DistributionList.Kind.POISSON_PD;
        case 6:return DistributionList.Kind.POISSON_CD;
        default:throw new IllegalArgumentException("Normal distribution has no List mode");
    }}
}
