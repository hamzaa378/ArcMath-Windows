package com.novacalc.app.math;

/** Enhanced-only least-squares models. No expression parser or calculator registers are changed. */
public final class EnhancedRegression {
    public enum Model { LINEAR, QUADRATIC, CUBIC, EXPONENTIAL, LOGARITHMIC, POWER }
    public final Model model;
    public final double rSquared;
    /** Polynomial coefficients in centered/scaled x, or transformed-space coefficients. */
    private final double[] coefficients;
    private final double origin,scale;
    private EnhancedRegression(Model model,double[] c,double origin,double scale,double r2){
        this.model=model;this.coefficients=c;this.origin=origin;this.scale=scale;this.rSquared=r2;
    }
    public static EnhancedRegression fit(EnhancedScatterSeries data,Model model){
        if(data==null||model==null)throw new IllegalArgumentException("Dataset and model required");
        int n=data.size();int degree=model==Model.CUBIC?3:model==Model.QUADRATIC?2:1;
        if(n<degree+1)throw new IllegalArgumentException(model+" requires at least "+(degree+1)+" observations");
        double[] x=new double[n],y=new double[n];
        for(int i=0;i<n;i++){
            double xx=data.x(i),yy=data.y(i);
            if((model==Model.LOGARITHMIC||model==Model.POWER)&&xx<=0)
                throw new IllegalArgumentException("Logarithmic and power fits require x > 0");
            if((model==Model.EXPONENTIAL||model==Model.POWER)&&yy<=0)
                throw new IllegalArgumentException("Exponential and power fits require y > 0");
            x[i]=(model==Model.LOGARITHMIC||model==Model.POWER)?Math.log(xx):xx;
            y[i]=(model==Model.EXPONENTIAL||model==Model.POWER)?Math.log(yy):yy;
        }
        double origin=0;
        for(double v:x)origin+=v/n;
        double var=0;
        for(double v:x){double d=v-origin;var+=d*d/n;}
        double scale=Math.sqrt(var);
        if(!(scale>1e-12)||!Double.isFinite(scale))
            throw new IllegalArgumentException("Distinct X coordinates are required");
        double[][] augmented=new double[degree+1][degree+2];
        for(int i=0;i<n;i++){
            double t=(x[i]-origin)/scale;
            if(!Double.isFinite(t))throw new IllegalArgumentException("X values exceed numeric range");
            double[] powers=new double[degree*2+1];powers[0]=1;
            for(int j=1;j<powers.length;j++)powers[j]=powers[j-1]*t;
            for(int r=0;r<=degree;r++){
                for(int c=0;c<=degree;c++)augmented[r][c]+=powers[r+c]/n;
                augmented[r][degree+1]+=powers[r]*y[i]/n;
            }
        }
        // Partial-pivot Gaussian elimination, rejecting unstable/duplicate data.
        for(int col=0;col<=degree;col++){
            int best=col;
            for(int r=col+1;r<=degree;r++)
                if(Math.abs(augmented[r][col])>Math.abs(augmented[best][col]))best=r;
            if(Math.abs(augmented[best][col])<1e-11)
                throw new IllegalArgumentException("Regression matrix is singular or ill-conditioned");
            double[] tmp=augmented[best];augmented[best]=augmented[col];augmented[col]=tmp;
            double pivot=augmented[col][col];
            for(int k=col;k<=degree+1;k++)augmented[col][k]/=pivot;
            for(int r=0;r<=degree;r++)if(r!=col){
                double fac=augmented[r][col];
                for(int k=col;k<=degree+1;k++)augmented[r][k]-=fac*augmented[col][k];
            }
        }
        double[] c=new double[degree+1];
        for(int i=0;i<c.length;i++){
            c[i]=augmented[i][degree+1];
            if(!Double.isFinite(c[i]))throw new IllegalArgumentException("Unstable regression coefficients");
        }
        EnhancedRegression preview=new EnhancedRegression(model,c,origin,scale,Double.NaN);
        double mean=0;for(int i=0;i<n;i++)mean+=data.y(i)/n;
        double ssTotal=0,ssError=0;
        for(int i=0;i<n;i++){
            double actual=data.y(i),pred=preview.predict(data.x(i));
            if(!Double.isFinite(pred))throw new IllegalArgumentException("Regression prediction overflow");
            ssError+=Math.pow(actual-pred,2);ssTotal+=Math.pow(actual-mean,2);
        }
        if(!Double.isFinite(ssError)||!Double.isFinite(ssTotal))
            throw new IllegalArgumentException("Regression residual range exceeded");
        double r2=ssTotal>1e-20?1-ssError/ssTotal:(ssError<1e-18?1:0);
        return new EnhancedRegression(model,c,origin,scale,r2);
    }
    public double predict(double x){
        if(!Double.isFinite(x))return Double.NaN;
        if((model==Model.LOGARITHMIC||model==Model.POWER)&&x<=0)return Double.NaN;
        double xv=(model==Model.LOGARITHMIC||model==Model.POWER)?Math.log(x):x;
        double z=(xv-origin)/scale,polynomial=0;
        for(int i=coefficients.length-1;i>=0;i--)polynomial=polynomial*z+coefficients[i];
        double value=(model==Model.EXPONENTIAL||model==Model.POWER)?Math.exp(polynomial):polynomial;
        return Double.isFinite(value)?value:Double.NaN;
    }
    public double[] coefficients(){return coefficients.clone();}
    public String description(){
        if(model==Model.LOGARITHMIC)return "y = a + b ln(x)";
        if(model==Model.EXPONENTIAL)return "y = a exp(b x)";
        if(model==Model.POWER)return "y = a x^b";
        return "Least-squares polynomial (degree "+(coefficients.length-1)+")";
    }
}
