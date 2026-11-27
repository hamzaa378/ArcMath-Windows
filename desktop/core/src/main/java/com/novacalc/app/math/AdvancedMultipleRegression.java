package com.novacalc.app.math;

import java.util.Locale;

/** Advanced-only two-predictor OLS using centered/scaled Householder QR.
 * Rejects rank-deficient and nonfinite data rather than returning misleading coefficients.
 * This is a descriptive linear model; it does not establish causation. */
public final class AdvancedMultipleRegression {
    private AdvancedMultipleRegression() {}
    public static final class Result {
        public final double intercept, slope1, slope2, rSquared, adjustedRSquared;
        public final double rmse, sigma, df, press, maximumLeverage;
        public final double[] fitted, residuals, leverage, coefficientsStandardError, tStatistics, twoSidedP;
        private final double mean1, mean2, scale1, scale2;
        private final double[][] inverseR;
        Result(double[] b, double[] se, double[] t, double[] p, double r2, double adj,
               double rmse, double sigma, double press, double maxLev,
               double[] fitted, double[] residual, double[] leverage,
               double m1, double m2, double s1, double s2, double[][] inverseR) {
            intercept=b[0];slope1=b[1];slope2=b[2];
            coefficientsStandardError=se;tStatistics=t;twoSidedP=p;
            rSquared=r2;adjustedRSquared=adj;this.rmse=rmse;this.sigma=sigma;
            df=fitted.length-3;this.press=press;maximumLeverage=maxLev;
            this.fitted=fitted;this.residuals=residual;this.leverage=leverage;
            mean1=m1;mean2=m2;scale1=s1;scale2=s2;this.inverseR=inverseR;
        }
        public double predict(double x1,double x2) {
            if(!Double.isFinite(x1)||!Double.isFinite(x2))throw new IllegalArgumentException("Finite predictor values required");
            double y=intercept+slope1*x1+slope2*x2;
            if(!Double.isFinite(y))throw new IllegalArgumentException("Prediction overflow");return y;
        }
        /** 95% two-sided prediction interval; std errors use residual degrees of freedom. */
        public double[] interval95(double x1,double x2,boolean individual) {
            double[] v={1,(x1-mean1)/scale1,(x2-mean2)/scale2};
            double sum=0;
            for(int i=0;i<3;i++){
                double w=0;for(int j=0;j<3;j++)w+=v[j]*inverseR[j][i];sum+=w*w;
            }
            double se=sigma*Math.sqrt(Math.max(0,sum)+(individual?1:0));
            double q=AdvancedInferenceLab.quantile(AdvancedInferenceLab.Family.STUDENT_T,.975,df,0);
            double prediction=predict(x1,x2);
            return new double[]{prediction-q*se,prediction+q*se};
        }
        public String report(double x1,double x2) {
            double[] interval=interval95(x1,x2,true),mean=interval95(x1,x2,false);
            return String.format(Locale.ROOT,
                "Two-predictor OLS (intercept + X1 + X2), n=%d, df=%.0f\n"+
                "y = %.12g + (%.12g)*x1 + (%.12g)*x2\n"+
                "R²=%.9g, adjusted R²=%.9g, RMSE=%.9g, residual sigma=%.9g\n"+
                "Coefficient SEs: intercept=%.9g, x1=%.9g, x2=%.9g\n"+
                "Two-sided t p-values: intercept=%.9g, x1=%.9g, x2=%.9g\n"+
                "PRESS=%.9g, maximum leverage=%.9g\n"+
                "Prediction at (%.9g, %.9g): %.12g\n"+
                "95%% mean CI: [%.9g, %.9g]\n95%% individual prediction interval: [%.9g, %.9g]\n"+
                "Assumptions: independent errors, linear mean, constant variance and valid residual df. No causal inference.",
                fitted.length,df,intercept,slope1,slope2,rSquared,adjustedRSquared,rmse,sigma,
                coefficientsStandardError[0],coefficientsStandardError[1],coefficientsStandardError[2],
                twoSidedP[0],twoSidedP[1],twoSidedP[2],press,maximumLeverage,
                x1,x2,predict(x1,x2),mean[0],mean[1],interval[0],interval[1]);
        }
        public String csv() {
            StringBuilder b=new StringBuilder("row,fitted,residual,leverage\n");
            for(int i=0;i<fitted.length;i++)b.append(i+1).append(',').append(fitted[i]).append(',')
                .append(residuals[i]).append(',').append(leverage[i]).append('\n');
            return b.toString();
        }
    }
    /** CSV rows contain x1,x2,y, one observation per line. */
    public static Result fitCsv(String rows) {
        if(rows==null||rows.length()>200000)throw new IllegalArgumentException("Dataset too large");
        String[] lines=rows.strip().split("\\R");
        if(lines.length<5||lines.length>2048)throw new IllegalArgumentException("Need 5 to 2048 observations");
        double[] x1=new double[lines.length],x2=new double[lines.length],y=new double[lines.length];
        for(int i=0;i<lines.length;i++){
            String[] tokens=lines[i].trim().split(",",-1);
            if(tokens.length!=3)throw new IllegalArgumentException("Row "+(i+1)+": expected x1,x2,y");
            try{x1[i]=Double.parseDouble(tokens[0].trim());
                x2[i]=Double.parseDouble(tokens[1].trim());y[i]=Double.parseDouble(tokens[2].trim());}
            catch(NumberFormatException ex){throw new IllegalArgumentException("Invalid number at row "+(i+1),ex);}
        }
        return fit(x1,x2,y);
    }
    public static Result fit(double[] x1,double[] x2,double[] y) {
        if(x1==null||x2==null||y==null||x1.length!=x2.length||x1.length!=y.length||y.length<5||y.length>2048)
            throw new IllegalArgumentException("Expected 5..2048 paired observations in three columns");
        int n=y.length;double m1=x1[0],m2=x2[0],my=y[0],s1=0,s2=0,sy=0;
        for(int i=0;i<n;i++){
            if(!Double.isFinite(x1[i])||!Double.isFinite(x2[i])||!Double.isFinite(y[i]))
                throw new IllegalArgumentException("All observations must be finite");
            s1+=x1[i]-m1;s2+=x2[i]-m2;sy+=y[i]-my;
        }
        m1+=s1/n;m2+=s2/n;my+=sy/n;
        double a1=0,a2=0,ssy=0;
        for(int i=0;i<n;i++){a1=Math.max(a1,Math.abs(x1[i]-m1));a2=Math.max(a2,Math.abs(x2[i]-m2));
            ssy+=(y[i]-my)*(y[i]-my);}
        if(!(a1>0&&a2>0)||!Double.isFinite(a1+a2+ssy))
            throw new IllegalArgumentException("Predictors must vary and data must have bounded magnitude");
        double[][] cols=new double[3][n];
        for(int i=0;i<n;i++){cols[0][i]=1;cols[1][i]=(x1[i]-m1)/a1;cols[2][i]=(x2[i]-m2)/a2;}
        // Modified Gram-Schmidt with reorthogonalization, for a bounded 3-column QR.
        double[][] q=new double[3][n],r=new double[3][3];
        for(int col=0;col<3;col++){
            double[] v=cols[col].clone();
            for(int pass=0;pass<2;pass++)for(int j=0;j<col;j++){
                double dot=0;for(int i=0;i<n;i++)dot+=q[j][i]*v[i];r[j][col]+=dot;
                for(int i=0;i<n;i++)v[i]-=dot*q[j][i];
            }
            double norm=0;for(double value:v)norm=Math.hypot(norm,value);
            if(norm<1e-10*Math.sqrt(n)||!Double.isFinite(norm))
                throw new IllegalArgumentException("Predictor columns are collinear or numerically rank deficient");
            r[col][col]=norm;for(int i=0;i<n;i++)q[col][i]=v[i]/norm;
        }
        double[] projection=new double[3],theta=new double[3];
        for(int j=0;j<3;j++)for(int i=0;i<n;i++)projection[j]+=q[j][i]*y[i];
        for(int j=2;j>=0;j--){double numerator=projection[j];
            for(int k=j+1;k<3;k++)numerator-=r[j][k]*theta[k];theta[j]=numerator/r[j][j];}
        double intercept=theta[0]-theta[1]*m1/a1-theta[2]*m2/a2;
        double[] b={intercept,theta[1]/a1,theta[2]/a2};
        double[][] inverseR=new double[3][3];
        for(int k=0;k<3;k++)for(int j=2;j>=0;j--){double sum=(j==k?1:0);
            for(int l=j+1;l<3;l++)sum-=r[j][l]*inverseR[l][k];
            inverseR[j][k]=sum/r[j][j];}
        double[] fitted=new double[n],residual=new double[n],leverage=new double[n];
        double sse=0,press=0,maxLev=0;
        for(int i=0;i<n;i++){
            fitted[i]=b[0]+b[1]*x1[i]+b[2]*x2[i];residual[i]=y[i]-fitted[i];
            sse+=residual[i]*residual[i];double h=0;
            for(int j=0;j<3;j++)h+=q[j][i]*q[j][i];
            leverage[i]=h;maxLev=Math.max(maxLev,h);
            if(h>=1-1e-9)throw new IllegalArgumentException("Near-perfect leverage prevents reliable leave-one-out diagnostics");
            press+=Math.pow(residual[i]/(1-h),2);
        }
        double sigma=Math.sqrt(sse/(n-3));
        double[][] covZ=new double[3][3];
        for(int j=0;j<3;j++)for(int k=0;k<3;k++)for(int l=0;l<3;l++)
            covZ[j][k]+=inverseR[j][l]*inverseR[k][l]*sigma*sigma;
        double[][] transform={{1,-m1/a1,-m2/a2},{0,1/a1,0},{0,0,1/a2}};
        double[] se=new double[3],ts=new double[3],pv=new double[3];
        for(int j=0;j<3;j++){
            double variance=0;for(int a=0;a<3;a++)for(int c=0;c<3;c++)
                variance+=transform[j][a]*covZ[a][c]*transform[j][c];
            se[j]=Math.sqrt(Math.max(0,variance));ts[j]=se[j]==0?Double.NaN:b[j]/se[j];
            pv[j]=se[j]==0?(b[j]==0?1:0):2*(1-AdvancedInferenceLab.cdf(AdvancedInferenceLab.Family.STUDENT_T,
                Math.abs(ts[j]),n-3,0));
        }
        double r2=ssy==0?(sse<=1e-20?1:0):1-sse/ssy;
        double adjusted=1-(1-r2)*(n-1.0)/(n-3.0);
        if(!Double.isFinite(sse)||!Double.isFinite(press)||!Double.isFinite(r2))
            throw new IllegalArgumentException("Regression produced nonfinite results");
        return new Result(b,se,ts,pv,r2,adjusted,Math.sqrt(sse/n),sigma,press,maxLev,
            fitted,residual,leverage,m1,m2,a1,a2,inverseR);
    }
}
