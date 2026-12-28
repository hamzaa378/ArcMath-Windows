package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.math.BigDecimal;

/** Functions used by the newer HOME/app-style scientific calculator interface.
 * Computation is independent of Android to permit repeatable unit tests. */
public final class CWMath {
    private CWMath() {}

    public static double normalPdf(double x,double mean,double sd) {
        validateNormal(x,mean,sd);
        double z=(x-mean)/sd;
        return Math.exp(-0.5*z*z)/(sd*Math.sqrt(2*Math.PI));
    }
    public static double normalCdf(double lo,double hi,double mean,double sd) {
        if(Double.isNaN(lo)||Double.isNaN(hi)||hi<lo) throw new IllegalArgumentException("Upper limit must be >= lower limit");
        validateNormal(mean,mean,sd);
        double a=(lo-mean)/sd,b=(hi-mean)/sd;
        if(a==b)return 0;
        if(a>=0)return Math.max(0,ProbabilityMath.upperTail(a)-ProbabilityMath.upperTail(b));
        if(b<=0)return Math.max(0,ProbabilityMath.upperTail(-b)-ProbabilityMath.upperTail(-a));
        return ProbabilityMath.q(b)-ProbabilityMath.q(a);
    }
    private static void validateNormal(double x,double mean,double sd){
        if(!Double.isFinite(x)||!Double.isFinite(mean)||!Double.isFinite(sd)||sd<=0)
            throw new IllegalArgumentException("Finite x and mean, positive standard deviation required");
    }
    /** Inverse standard normal CDF (Acklam rational approximation with bisection refinement). */
    public static double inverseNormal(double area,double mean,double sd) {
        validateNormal(mean,mean,sd);
        if(!Double.isFinite(area)||area<0||area>1)throw new IllegalArgumentException("Area must be from 0 to 1");
        if(area==0)return Double.NEGATIVE_INFINITY;
        if(area==1)return Double.POSITIVE_INFINITY;
        if(area==.5)return mean;
        double lo=0,hi=39,target=Math.min(area,1-area);
        for(int i=0;i<75;i++){
            double mid=(lo+hi)*.5;
            if(ProbabilityMath.upperTail(mid)>target)lo=mid;else hi=mid;
        }
        return mean+sd*Math.copySign((lo+hi)*.5,area-.5);
    }
    /** Solve A:B=X:D or A:B=C:X. */
    public static double ratio(double a,double b,double other,boolean unknownNumerator){
        if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(other)||
                a==0||b==0||other==0)
            throw new IllegalArgumentException("Math ERROR: all ratio coefficients must be nonzero");
        // Scale the product before division to reduce overflow in ordinary
        // physical-calculator inputs. Reject an unrepresentable result.
        double result=unknownNumerator?(a/b)*other:(b/a)*other;
        if(!Double.isFinite(result)||result==0)
            throw new IllegalArgumentException("Math ERROR: ratio outside calculation range");
        return result;
    }
    public static String primeFactorization(long input){
        if(input<2||input>9_999_999_999L)
            throw new IllegalArgumentException("Math ERROR: prime factorization requires a positive integer of at most ten digits");
        long n=input;
        java.util.ArrayList<long[]> factors=new java.util.ArrayList<>();
        for(long f=2;f<=n/f;f+=(f==2?1:2)){
            int count=0;
            while(n%f==0){n/=f;count++;}
            if(count>0)factors.add(new long[]{f,count});
        }
        if(n>1)factors.add(new long[]{n,1});
        // Original fx-991CW: if two or more prime factors are four-digit
        // numbers or a remaining factor is too large, show that portion
        // in parentheses rather than pretending all prime factors display.
        int largeCount=0;
        for(long[] factor:factors)if(factor[0]>=1000)
            largeCount+=factor[1];
        boolean groupLarge=largeCount>=2;
        StringBuilder shown=new StringBuilder();
        long unexpanded=1;
        for(long[] factor:factors){
            long prime=factor[0];int power=(int)factor[1];
            if((groupLarge&&prime>=1000)||prime>=1_018_081){
                for(int i=0;i<power;i++)unexpanded*=prime;
            }else{
                if(shown.length()>0)shown.append(" × ");
                shown.append(prime);
                if(power>1)shown.append('^').append(power);
            }
        }
        if(unexpanded!=1){
            if(shown.length()>0)shown.append(" × ");
            shown.append('(').append(unexpanded).append(')');
        }
        return shown.toString();
    }
    /** Exact discriminant/sign classification for the physical quadratic
     * inequality app. Never merge tiny distinct roots into a spurious zero. */
    public static String quadraticInequality(BigDecimal a,BigDecimal b,BigDecimal c,String operator){
        return quadraticInequality(a,b,c,operator,false);
    }
    public static String quadraticInequality(BigDecimal a,BigDecimal b,BigDecimal c,String operator,boolean provenRepeated){
        if(!List.of(">","<",">=","<=").contains(operator))throw new IllegalArgumentException("Invalid inequality");
        PolynomialMath.QuadraticSolution solution=PolynomialMath.quadraticDecimal(a,b,c,false,provenRepeated);
        Complex first=solution.roots()[0],second=solution.roots()[1];
        boolean outside=(a.signum()>0)==operator.startsWith(">"),inclusive=operator.endsWith("=");
        if(first.im!=0||second.im!=0)return outside?"All Real Numbers":"No Solution";
        BigDecimal x=first.decimalValue(),y=second.decimalValue();
        if(x==null||y==null)throw new ArithmeticException("Nonfinite inequality root");
        String lo=x.min(y).stripTrailingZeros().toString(),hi=x.max(y).stripTrailingZeros().toString();
        if(solution.repeated()){
            if(outside)return inclusive?"All Real Numbers":"(-∞, "+lo+") ∪ ("+lo+", ∞)";
            return inclusive?"{"+lo+"}":"No Solution";
        }
        if(outside)return "(-∞, "+lo+(inclusive?"]":")")+" ∪ "+(inclusive?"[":"(")+hi+", ∞)";
        return (inclusive?"[":"(")+lo+", "+hi+(inclusive?"]":")");
    }
    /** Solve P(x) op 0, degree 1–4; return a human-readable union of real intervals.
     * Repeated real roots are merged; the method uses sign checks between roots. */
    public static String inequality(double[] coefficients,String operator){
        if(coefficients==null||coefficients.length<2||coefficients.length>5)throw new IllegalArgumentException("Degree must be 1–4");
        if(!operator.equals(">")&&!operator.equals(">=")&&!operator.equals("<")&&!operator.equals("<="))throw new IllegalArgumentException("Choose >, >=, < or <=");
        Complex[] all=PolynomialMath.roots(coefficients);
        List<Double> real=new ArrayList<>();
        for(Complex z:all)if(Math.abs(z.im)<1e-6*Math.max(1,Math.abs(z.re))){
            if(!Double.isFinite(z.re))throw new IllegalArgumentException("Nonfinite roots");
            real.add(z.re);
        }
        Collections.sort(real);
        List<Double> distinct=new ArrayList<>();
        for(double x:real)if(distinct.isEmpty()||Math.abs(x-distinct.get(distinct.size()-1))>1e-5*Math.max(1,Math.abs(x)))distinct.add(x);
        int n=distinct.size();
        boolean[] chosen=new boolean[n+1];
        for(int i=0;i<=n;i++){
            double sample;
            if(n==0)sample=0;
            else if(i==0)sample=distinct.get(0)-Math.max(1,Math.abs(distinct.get(0))*0.1);
            else if(i==n)sample=distinct.get(n-1)+Math.max(1,Math.abs(distinct.get(n-1))*0.1);
            else sample=(distinct.get(i-1)+distinct.get(i))*0.5;
            double value=horner(coefficients,sample);
            chosen[i]=operator.startsWith(">")?value>0:value<0;
        }
        boolean eq=operator.endsWith("=");
        List<String> intervals=new ArrayList<>();
        // Combine adjacent same-sign intervals across zeros when equality permits it.
        for(int i=0;i<=n;i++){
            if(!chosen[i])continue;
            int j=i;
            while(j<n&&chosen[j+1]&&eq)j++;
            String left=i==0?"(-∞":(eq?"[":"(")+fmt(distinct.get(i-1));
            String right=j==n?"∞)":fmt(distinct.get(j))+(eq?"]":")");
            intervals.add(left+", "+right);i=j;
        }
        if(eq)for(int i=0;i<n;i++)if(!chosen[i]&&!chosen[i+1])intervals.add("{"+fmt(distinct.get(i))+"}");
        if(intervals.isEmpty())return "No Solution";
        // >= / <= include every zero. When all open intervals satisfy the
        // inequality, there is no excluded point anywhere on the real line.
        boolean entireLine=chosen[0];
        for(boolean selected:chosen)entireLine&=selected;
        if(entireLine&&(eq||n==0))return "All Real Numbers";
        return String.join(" ∪ ",intervals);
    }
    private static double horner(double[] a,double x){double z=0;for(double c:a)z=z*x+c;return z;}
    private static String fmt(double x){if(Math.abs(x)<1e-10)x=0;return String.format(Locale.US,"%.9g",x);}

    public static final class Simulation {
        public final int[] counts;
        public final int[] sample;
        public final int trials,units;
        public final boolean dice;
        /** Every trial, retained for the on-calculator List and Relative Freq screens. */
        public final int[][] outcomes;
        Simulation(int[] counts,int[] sample,int trials,int units,boolean dice,int[][] outcomes){
            this.counts=counts;this.sample=sample;this.trials=trials;this.units=units;
            this.dice=dice;this.outcomes=outcomes;
        }
        public int sumAt(int trial){
            requireTrial(trial);int sum=0;
            for(int value:outcomes[trial])sum+=value;
            return sum;
        }
        public int differenceAt(int trial){
            requireTrial(trial);
            if(!dice||units!=2)throw new IllegalArgumentException("Diff requires two dice");
            return Math.abs(outcomes[trial][0]-outcomes[trial][1]);
        }
        public int[] frequency(boolean difference){
            if(difference&&(!dice||units!=2))throw new IllegalArgumentException("Diff requires two dice");
            if(!difference)return counts.clone();
            int[] freq=new int[6];
            for(int i=0;i<trials;i++)freq[differenceAt(i)]++;
            return freq;
        }
        public int firstOutcome(boolean difference){return dice?(difference?0:units):0;}
        private void requireTrial(int trial){
            if(trial<0||trial>=trials)throw new IllegalArgumentException("Trial out of range");
        }
        public String describe(){
            StringBuilder s=new StringBuilder(dice?"Dice roll":"Coin toss");s.append(" • ").append(units).append(" units × ").append(trials).append(" trials\n");
            for(int i=0;i<counts.length;i++)s.append(dice?i+units:i).append(dice?" total: ":" heads: ").append(counts[i]).append('\n');
            s.append("First results: ");for(int i=0;i<sample.length;i++){if(i>0)s.append(", ");s.append(sample[i]);}
            return s.toString();
        }
    }
    /** Random source is injected to make math-box logic testable without fixing runtime randomness. */
    public static Simulation simulate(boolean dice,int units,int trials,Random random){
        if(units<1||units>3||trials<1||trials>250||random==null)throw new IllegalArgumentException("1–3 coins/dice and 1–250 trials required");
        int[] freq=new int[dice?5*units+1:units+1];
        int[] first=new int[Math.min(trials,12)];
        int[][] outcomes=new int[trials][units];
        for(int i=0;i<trials;i++){
            int sum=0;
            for(int k=0;k<units;k++){
                outcomes[i][k]=dice?1+random.nextInt(6):random.nextInt(2);
                sum+=outcomes[i][k];
            }
            freq[dice?sum-units:sum]++;
            if(i<first.length)first[i]=sum;
        }
        return new Simulation(freq,first,trials,units,dice,outcomes);
    }
}
