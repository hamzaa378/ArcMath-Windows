package com.novacalc.app.math;

import java.util.Locale;

/** Advanced-only exact one-variable rational-function limits, using Q[x].
 * Classifies removable singularities and one-sided pole signs without floating
 * sampling. Only polynomial numerators/denominators of bounded degree are accepted. */
public final class AdvancedRationalLimits {
    private AdvancedRationalLimits() {}
    private static final AdvancedPolynomialCas.Q ZERO = new AdvancedPolynomialCas.Q(0);
    private static final AdvancedPolynomialCas.Q ONE = new AdvancedPolynomialCas.Q(1);

    public static final class Result {
        public final String classification, twoSided, left, right, explanation;
        public final boolean finite;
        private Result(String kind,String value,String l,String r,boolean isFinite,String why) {
            classification=kind;twoSided=value;left=l;right=r;finite=isFinite;explanation=why;
        }
        public String report(){
            return "Exact rational limit: "+classification+"\n"+
                "Two-sided: "+twoSided+"\n"+
                "From left: "+left+"\n"+
                "From right: "+right+"\n"+explanation+
                "\nOriginal expression is undefined wherever its denominator is zero.";
        }
    }
    private static int sign(AdvancedPolynomialCas.Q value) {return value.n.signum();}
    private static String infinity(int sign){return sign<0?"-infinity":"+infinity";}
    private static String format(AdvancedPolynomialCas.Q q){return q.toString();}
    private static final class Vanishing {
        final int order;
        final AdvancedPolynomialCas.Q first;
        Vanishing(int n,AdvancedPolynomialCas.Q q){order=n;first=q;}
    }
    private static Vanishing at(AdvancedPolynomialCas.Poly p,AdvancedPolynomialCas.Q x) {
        if(p.zero())return new Vanishing(Integer.MAX_VALUE,ZERO);
        AdvancedPolynomialCas.Poly divider=AdvancedPolynomialCas.parse("x").sub(
            new AdvancedPolynomialCas.Poly(new AdvancedPolynomialCas.Q[]{x}));
        int n=0;
        while(p.evaluateExact(x).zero()) {
            AdvancedPolynomialCas.Division div=p.divide(divider);
            if(!div.remainder.zero())throw new IllegalStateException("Exact factor cancellation failed");
            p=div.quotient;n++;
        }
        return new Vanishing(n,p.evaluateExact(x));
    }
    public static Result atFinite(String numerator,String denominator,String point) {
        AdvancedPolynomialCas.Poly top=AdvancedPolynomialCas.parse(numerator);
        AdvancedPolynomialCas.Poly bottom=AdvancedPolynomialCas.parse(denominator);
        if(bottom.zero())throw new IllegalArgumentException("Denominator is identically zero");
        final AdvancedPolynomialCas.Q x;
        try{x=AdvancedPolynomialCas.Q.decimal(point==null?"":point.trim());}
        catch(NumberFormatException ex){throw new IllegalArgumentException("Use a finite rational decimal point",ex);}
        if(top.zero())return new Result("zero function","0","0","0",true,"All defined nearby values are zero.");
        Vanishing n=at(top,x),d=at(bottom,x);
        int difference=n.order-d.order;
        AdvancedPolynomialCas.Q ratio=n.first.div(d.first);
        String reason="Numerator vanishing order="+n.order+", denominator order="+d.order+
            "; exact first nonzero ratio="+ratio+".";
        if(difference>0)return new Result("finite zero","0","0","0",true,reason);
        if(difference==0)return new Result(d.order>0?"removable singularity":"ordinary finite limit",
            format(ratio),format(ratio),format(ratio),true,reason);
        int rightSign=sign(ratio);
        int leftSign=(-difference)%2==0?rightSign:-rightSign;
        String l=infinity(leftSign),r=infinity(rightSign);
        String both=leftSign==rightSign?l:"does not exist (opposite one-sided infinities)";
        return new Result(leftSign==rightSign?"same-sign pole":"opposite-sign pole",both,l,r,false,reason);
    }
    /** point is a rational decimal or one of inf, +inf, -inf, infinity, -infinity. */
    public static Result evaluate(String numerator,String denominator,String point) {
        if(point==null)throw new IllegalArgumentException("Enter the limit point");
        String p=point.trim().toLowerCase(Locale.ROOT);
        if(!p.equals("inf")&&!p.equals("+inf")&&!p.equals("-inf")&&
           !p.equals("infinity")&&!p.equals("+infinity")&&!p.equals("-infinity"))
            return atFinite(numerator,denominator,p);
        AdvancedPolynomialCas.Poly n=AdvancedPolynomialCas.parse(numerator);
        AdvancedPolynomialCas.Poly d=AdvancedPolynomialCas.parse(denominator);
        if(d.zero())throw new IllegalArgumentException("Denominator is identically zero");
        if(n.zero())return new Result("infinite-domain zero","0","0","0",true,"Zero numerator.");
        int delta=n.degree()-d.degree();
        AdvancedPolynomialCas.Q lead=n.coefficient(n.degree()).div(d.coefficient(d.degree()));
        String value=delta<0?"0":delta==0?format(lead):
            infinity(sign(lead)*((p.startsWith("-")&&delta%2!=0)?-1:1));
        return new Result("limit as x -> "+p,value,"not applicable","not applicable",delta<=0,
            "Degree difference="+delta+", exact leading-coefficient ratio="+lead+".");
    }
}
