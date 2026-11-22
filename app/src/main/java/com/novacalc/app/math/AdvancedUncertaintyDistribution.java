package com.novacalc.app.math;

import java.util.Arrays;
import java.util.Locale;

/** Immutable histogram + empirical CDF of simulated outputs, with explicit bounds.
 * Visualization never mutates graph state and does not assume output normality. */
public final class AdvancedUncertaintyDistribution {
    public static final int MIN_BINS=8, MAX_BINS=40;
    public final int bins,sampleCount;
    public final double min,max,step,median,lower95,upper95;
    private final int[] counts;
    private final double[] sorted;
    public AdvancedUncertaintyDistribution(double[] samples,int binCount){
        if(samples==null||samples.length<2||samples.length>4000||binCount<MIN_BINS||binCount>MAX_BINS)
            throw new IllegalArgumentException("Histogram requires 2–4000 finite samples and 8–40 bins");
        sorted=samples.clone();for(double number:sorted){
            if(!Double.isFinite(number)||Math.abs(number)>1e12)
                throw new IllegalArgumentException("Histogram samples must be finite and bounded");
        }
        Arrays.sort(sorted);sampleCount=sorted.length;bins=binCount;
        median=percentile(.5);lower95=percentile(.025);upper95=percentile(.975);
        double low=sorted[0],high=sorted[sorted.length-1];
        if(low==high){double pad=Math.max(1e-6,Math.abs(low)*1e-6);low-=pad;high+=pad;}
        else{double pad=(high-low)*.01;low-=pad;high+=pad;}
        min=low;max=high;step=(max-min)/bins;
        counts=new int[bins];
        for(double value:sorted){
            int index=(int)((value-min)/(max-min)*bins);
            counts[Math.max(0,Math.min(bins-1,index))]++;
        }
    }
    public int count(int index){check(index);return counts[index];}
    public int maxCount(){int maximum=0;for(int count:counts)maximum=Math.max(maximum,count);return maximum;}
    public double start(int index){check(index);return min+(max-min)*index/bins;}
    public double end(int index){check(index);return index==bins-1?max:min+(max-min)*(index+1)/bins;}
    public double cdfAt(double value){
        if(Double.isNaN(value))throw new IllegalArgumentException("Finite CDF coordinate required");
        int index=upperBound(value);return (double)index/sampleCount;
    }
    public double percentile(double p){
        if(!Double.isFinite(p)||p<0||p>1)throw new IllegalArgumentException("Quantile p must be 0..1");
        double at=p*(sorted.length-1);int a=(int)at;
        return sorted[a]+(sorted[Math.min(a+1,sorted.length-1)]-sorted[a])*(at-a);
    }
    private int upperBound(double value){int l=0,r=sorted.length;
        while(l<r){int middle=(l+r)>>>1;
            if(sorted[middle]<=value)l=middle+1;else r=middle;
        }return l;
    }
    private void check(int i){if(i<0||i>=bins)throw new IllegalArgumentException("Histogram bin out of range");}
    public String binSummary(int i){return String.format(Locale.ROOT,
        "Bin %d/%d: [%.7g, %.7g]%s; count=%d; relative frequency %.3f%%; CDF at upper edge %.3f%%",
        i+1,bins,start(i),end(i),i==bins-1?"":" (upper edge excluded)",
        count(i),100.0*count(i)/sampleCount,100*cdfAt(end(i)));
    }
    public String csv(){StringBuilder result=new StringBuilder("bin,lower,upper,count,relative_frequency,cumulative_frequency\n");
        int cumulative=0;for(int i=0;i<bins;i++){
            cumulative+=counts[i];result.append(i+1).append(',').append(start(i)).append(',')
                .append(end(i)).append(',').append(counts[i]).append(',')
                .append((double)counts[i]/sampleCount).append(',')
                .append((double)cumulative/sampleCount).append('\n');
        }return result.toString();
    }
}
