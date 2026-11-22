package com.novacalc.app.math;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Advanced-only read-only uncertainty propagation for an existing y=f(x).
 * A stated Normal input model is sampled with a deterministic seeded,
 * antithetic Monte Carlo method. Output quantiles are empirical, not
 * confidence intervals for unknown true parameters. No expressions, registers,
 * original-model engines, graph history, or worksheets are modified.
 */
public final class AdvancedSensitivityLab {
    private AdvancedSensitivityLab() {}
    public static final int MIN_SAMPLES=200,MAX_SAMPLES=4000;
    public static final class Report {
        public final String formula;
        public final double x0,sigma,central,leftSlope,rightSlope,derivative,linearSigma;
        public final double mean,standardDeviation,median,lower95,upper95;
        public final int sampleCount;
        private final double[] xs,ys;
        private Report(String label,double x,double s,double center,double l,double r,double d,
                       double ls,double avg,double sd,double mid,double lo,double hi,double[] inputs,double[] outputs){
            formula=label;x0=x;sigma=s;central=center;leftSlope=l;rightSlope=r;
            derivative=d;linearSigma=ls;mean=avg;standardDeviation=sd;
            median=mid;lower95=lo;upper95=hi;xs=inputs.clone();ys=outputs.clone();sampleCount=xs.length;
        }
        public String readable(){
            return String.format(Locale.ROOT,
                "ADVANCED • INPUT UNCERTAINTY\ny = %s\nx = %.10g; input standard deviation = %.10g\n"+
                "f(x) = %.10g\nLeft/right numerical slopes: %.10g / %.10g\n"+
                "Central slope estimate: %s\nFirst-order output σ: %s\n"+
                "Antithetic normal samples: %d (fixed seed)\n"+
                "Sampled output mean: %.10g; standard deviation: %.10g\n"+
                "Sample median: %.10g\nSample 2.5%%–97.5%% quantiles: [%.10g, %.10g]\n\n"+
                "Assumes normally distributed uncertainty in x only. Quantiles describe " +
                "the simulated output, NOT a confidence interval for model parameters. " +
                "Nonlinear functions can have asymmetric output distributions. " +
                "Undefined values within the sampled region invalidate this calculation.",
                formula,x0,sigma,central,leftSlope,rightSlope,
                Double.isFinite(derivative)?format(derivative):"undefined (corner/discontinuity)",
                Double.isFinite(linearSigma)?format(linearSigma):"undefined",
                sampleCount,mean,standardDeviation,median,lower95,upper95);
        }
        public String csv(){
            StringBuilder out=new StringBuilder("sample,input_x,output_y\n");
            for(int i=0;i<sampleCount;i++)out.append(i+1).append(',').append(xs[i]).append(',').append(ys[i]).append('\n');
            return out.toString();
        }
        public double[] outputSamples(){return ys.clone();}
        private static String format(double x){return String.format(Locale.ROOT,"%.10g",x);}
    }
    private static double value(EnhancedGraphWorkspace graph,int selected,double x){
        if(!Double.isFinite(x))throw new IllegalArgumentException("Input overflow");
        double y;
        try{y=graph.value(selected,x);}
        catch(RuntimeException failure){throw new IllegalArgumentException("Function undefined within uncertainty range",failure);}
        if(!Double.isFinite(y)||Math.abs(y)>1e12)
            throw new IllegalArgumentException("Function undefined or unbounded within uncertainty range");
        return y;
    }
    private static double quantile(double[] values,double p){
        double position=p*(values.length-1);int lower=(int)position;
        return values[lower]+(values[Math.min(lower+1,values.length-1)]-values[lower])*(position-lower);
    }
    public static Report analyze(EnhancedGraphWorkspace graph,int selected,double x,double sigma,int samples){
        if(graph==null||selected<0||selected>=graph.formulas().size())
            throw new IllegalArgumentException("Select a plotted y=f(x) formula");
        if(!Double.isFinite(x)||!Double.isFinite(sigma)||sigma<=0||sigma>1e6||Math.abs(x)>1e9)
            throw new IllegalArgumentException("Finite x and positive standard deviation (up to 1e6) required");
        if(samples<MIN_SAMPLES||samples>MAX_SAMPLES||samples%2!=0)
            throw new IllegalArgumentException("Use an even number of samples from 200 to 4000");
        if(!Double.isFinite(x+4*sigma)||!Double.isFinite(x-4*sigma))
            throw new IllegalArgumentException("Invalid uncertainty interval");
        double center=value(graph,selected,x);
        // Probe a bounded support window before sampling. This catches common
        // domain gaps instead of silently reporting a truncated distribution.
        for(int i=-64;i<=64;i++)value(graph,selected,x+sigma*i/16.0);
        double h=Math.max(1e-7*Math.max(1,Math.abs(x)),sigma*1e-4);
        h=Math.min(h,sigma/4);
        if(x-h==x||x+h==x)throw new IllegalArgumentException("Input scale is too small for slope estimation");
        double left=(center-value(graph,selected,x-h))/h;
        double right=(value(graph,selected,x+h)-center)/h;
        boolean smooth=Double.isFinite(left)&&Double.isFinite(right)&&
            Math.abs(left-right)<=Math.max(1e-6,1e-3*Math.max(Math.abs(left),Math.abs(right)));
        double slope=smooth?(left+right)/2:Double.NaN;
        double linear=Double.isFinite(slope)?Math.abs(slope)*sigma:Double.NaN;
        double[] inputs=new double[samples],outputs=new double[samples];
        Random random=new Random(42129L);
        double mean=0,m2=0;
        for(int i=0;i<samples;i+=2){
            double z=random.nextGaussian();
            for(int j=0;j<2;j++){
                double input=x+(j==0?z:-z)*sigma;
                double output=value(graph,selected,input);
                inputs[i+j]=input;outputs[i+j]=output;
                int n=i+j+1;double delta=output-mean;
                mean+=delta/n;m2+=delta*(output-mean);
            }
        }
        double stdev=Math.sqrt(Math.max(0,m2/(samples-1)));
        if(!Double.isFinite(mean)||!Double.isFinite(stdev))
            throw new IllegalArgumentException("Unstable sampled output; reduce input uncertainty");
        double[] sorted=outputs.clone();Arrays.sort(sorted);
        return new Report(graph.formulas().get(selected),x,sigma,center,left,right,slope,
            linear,mean,stdev,quantile(sorted,.5),quantile(sorted,.025),quantile(sorted,.975),inputs,outputs);
    }
}
