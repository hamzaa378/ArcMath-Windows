package com.novacalc.app.math;

import java.util.Arrays;
import java.util.Locale;

/** Advanced-only bounded dense numerical linear algebra (not the physical MATRIX app). */
public final class AdvancedNumericalLinearAlgebra {
    private AdvancedNumericalLinearAlgebra() {}
    public static double[][] parseMatrix(String text){
        if(text==null||text.trim().isEmpty()||text.length()>3500)
            throw new IllegalArgumentException("Matrix rows are required (semicolon-separated)");
        String[] rows=text.trim().split(";",-1);
        if(rows.length<2||rows.length>50)throw new IllegalArgumentException("Use 2–50 matrix rows");
        double[][] result=new double[rows.length][];int width=-1;
        for(int i=0;i<rows.length;i++){
            if(rows[i].trim().isEmpty())throw new IllegalArgumentException("Empty matrix row");
            String[] cells=rows[i].trim().split("[,\\s]+",-1);
            if(width<0)width=cells.length;
            if(width!=cells.length||width<1||width>6)
                throw new IllegalArgumentException("Every row must have 1–6 columns of the same length");
            result[i]=new double[width];
            for(int j=0;j<width;j++){
                try{result[i][j]=Double.parseDouble(cells[j]);}
                catch(NumberFormatException ex){throw new IllegalArgumentException("Invalid matrix number at row "+(i+1));}
                if(!Double.isFinite(result[i][j])||Math.abs(result[i][j])>1e9)
                    throw new IllegalArgumentException("Matrix entries must be finite and within ±1e9");
            }
        }
        return result;
    }
    public static double[] parseVector(String text){
        if(text==null||text.trim().isEmpty()||text.length()>2000)
            throw new IllegalArgumentException("Vector entries are required");
        String[] parts=text.trim().split("[,;\\s]+",-1);
        if(parts.length<2||parts.length>50)throw new IllegalArgumentException("Use 2–50 vector entries");
        double[] values=new double[parts.length];
        for(int i=0;i<parts.length;i++){
            try{values[i]=Double.parseDouble(parts[i]);}
            catch(NumberFormatException bad){throw new IllegalArgumentException("Invalid vector entry "+(i+1));}
            if(!Double.isFinite(values[i])||Math.abs(values[i])>1e9)
                throw new IllegalArgumentException("Vector entries must be finite and within ±1e9");
        }
        return values;
    }
    public static final class LeastSquares {
        public final double[] coefficients;
        public final int rows,columns;
        public final double residualNorm,rSquared;
        private LeastSquares(double[] c,int n,int p,double norm,double r2){
            coefficients=c.clone();rows=n;columns=p;residualNorm=norm;rSquared=r2;
        }
        public String readable(){return String.format(Locale.ROOT,
            "ADVANCED • HOUSEHOLDER QR LEAST SQUARES\nRows: %d, unknowns: %d\n"+
            "Coefficients: %s\nResidual L2 norm: %.10g\nR²: %s\n"+
            "Full-column-rank, overdetermined or square systems only. " +
            "R² is undefined when all target values are identical. Not an SVD or exact solve.",
            rows,columns,Arrays.toString(coefficients),residualNorm,
            Double.isFinite(rSquared)?String.format(Locale.ROOT,"%.10g",rSquared):"undefined");}
        public String csv(){StringBuilder b=new StringBuilder("coefficient,value\n");
            for(int i=0;i<coefficients.length;i++)b.append(i+1).append(',').append(coefficients[i]).append('\n');
            return b.toString();}
    }
    /** Householder QR: avoids the instability of forming normal equations AᵀA. */
    public static LeastSquares leastSquares(double[][] matrix,double[] target){
        double[][] original=checked(matrix,2,50,1,6);
        int n=original.length,p=original[0].length;
        if(target==null||target.length!=n||n<p)
            throw new IllegalArgumentException("Target length must equal row count, with rows ≥ columns");
        double[][] a=copy(original);double[] rhs=target.clone();
        for(double v:rhs)if(!Double.isFinite(v)||Math.abs(v)>1e9)
            throw new IllegalArgumentException("Target values must be finite and within ±1e9");
        double scale=0;for(double[] row:original)for(double value:row)scale=Math.max(scale,Math.abs(value));
        if(scale==0)throw new IllegalArgumentException("Rank-deficient matrix");
        for(int col=0;col<p;col++){
            double norm=0;for(int i=col;i<n;i++)norm=Math.hypot(norm,a[i][col]);
            if(norm<=scale*1e-11)throw new IllegalArgumentException("Rank-deficient or ill-conditioned matrix");
            double alpha=Math.copySign(norm,a[col][col]>=0?-1:1);
            double[] v=new double[n-col];
            for(int i=col;i<n;i++)v[i-col]=a[i][col];
            v[0]-=alpha;
            double vv=0;for(double value:v)vv+=value*value;
            if(vv==0||!Double.isFinite(vv))throw new IllegalArgumentException("Unstable QR reflector");
            double factor=2/vv;
            for(int j=col;j<p;j++){
                double dot=0;for(int i=col;i<n;i++)dot+=v[i-col]*a[i][j];
                for(int i=col;i<n;i++)a[i][j]-=factor*v[i-col]*dot;
            }
            double dot=0;for(int i=col;i<n;i++)dot+=v[i-col]*rhs[i];
            for(int i=col;i<n;i++)rhs[i]-=factor*v[i-col]*dot;
            a[col][col]=alpha;
            for(int i=col+1;i<n;i++)a[i][col]=0;
        }
        double[] coefficient=new double[p];
        for(int i=p-1;i>=0;i--){
            double t=rhs[i];for(int j=i+1;j<p;j++)t-=a[i][j]*coefficient[j];
            if(Math.abs(a[i][i])<scale*1e-11)
                throw new IllegalArgumentException("Rank-deficient or ill-conditioned matrix");
            coefficient[i]=t/a[i][i];
            if(!Double.isFinite(coefficient[i]))throw new IllegalArgumentException("Unbounded coefficients");
        }
        double mean=0;for(double value:target)mean+=value/n;
        double residual=0,total=0;
        for(int i=0;i<n;i++){
            double prediction=0;for(int j=0;j<p;j++)prediction+=original[i][j]*coefficient[j];
            residual=Math.hypot(residual,target[i]-prediction);
            total=Math.hypot(total,target[i]-mean);
        }
        double r2=total<1e-12?Double.NaN:1-(residual/total)*(residual/total);
        return new LeastSquares(coefficient,n,p,residual,r2);
    }
    public static final class Eigen {
        public final double[] values;
        /** Eigenvector k is column k. */
        public final double[][] vectors;
        public final double maxResidual;
        private Eigen(double[] v,double[][] e,double r){values=v.clone();vectors=copy(e);maxResidual=r;}
        public String readable(){StringBuilder b=new StringBuilder("ADVANCED • SYMMETRIC EIGENSYSTEM (JACOBI)\n"+
            "Eigenvalues ascending: "+Arrays.toString(values)+"\n");
            for(int k=0;k<values.length;k++){
                b.append("v").append(k+1).append(" = [");
                for(int i=0;i<values.length;i++){
                    if(i>0)b.append(", ");b.append(String.format(Locale.ROOT,"%.9g",vectors[i][k]));
                }
                b.append("]\n");
            }
            b.append(String.format(Locale.ROOT,"Max ||Av - λv||₂ = %.6g\n",maxResidual));
            b.append("Eigenvector signs are arbitrary; repeated eigenvalues may have different valid bases.");
            return b.toString();}
        public String csv(){StringBuilder b=new StringBuilder("eigenvalue_index,eigenvalue,eigenvector_components\n");
            for(int k=0;k<values.length;k++){
                b.append(k+1).append(',').append(values[k]);
                for(int j=0;j<values.length;j++)b.append(',').append(vectors[j][k]);
                b.append('\n');
            }
            return b.toString();}
    }
    public static Eigen symmetricEigen(double[][] input){
        double[][] original=checked(input,2,6,2,6);
        int n=original.length;if(original[0].length!=n)
            throw new IllegalArgumentException("Eigenanalysis requires a square 2×2 to 6×6 matrix");
        double[][] a=copy(original);double[][] v=new double[n][n];
        for(int i=0;i<n;i++)v[i][i]=1;
        double scale=0;
        for(int i=0;i<n;i++)for(int j=0;j<n;j++){
            scale=Math.max(scale,Math.abs(a[i][j]));
            if(Math.abs(a[i][j]-a[j][i])>1e-10*Math.max(1,Math.max(Math.abs(a[i][j]),Math.abs(a[j][i]))))
                throw new IllegalArgumentException("Jacobi eigenanalysis requires a symmetric matrix");
        }
        if(scale==0){return new Eigen(new double[n],v,0);}
        int iter=0;
        for(;iter<80*n*n;iter++){
            int p=0,q=1;double largest=0;
            for(int i=0;i<n;i++)for(int j=i+1;j<n;j++){
                if(Math.abs(a[i][j])>largest){largest=Math.abs(a[i][j]);p=i;q=j;}
            }
            if(largest<=1e-13*Math.max(1,scale))break;
            double pivot=a[p][q],tau=(a[q][q]-a[p][p])/(2*pivot);
            double t=Math.copySign(1,tau)/(Math.abs(tau)+Math.sqrt(1+tau*tau));
            double c=1/Math.sqrt(1+t*t),s=t*c;
            double pp=a[p][p],qq=a[q][q];
            a[p][p]=pp-t*pivot;a[q][q]=qq+t*pivot;a[p][q]=0;a[q][p]=0;
            for(int i=0;i<n;i++)if(i!=p&&i!=q){
                double ip=a[i][p],iq=a[i][q];
                a[i][p]=a[p][i]=c*ip-s*iq;
                a[i][q]=a[q][i]=s*ip+c*iq;
            }
            for(int i=0;i<n;i++){
                double ip=v[i][p],iq=v[i][q];
                v[i][p]=c*ip-s*iq;v[i][q]=s*ip+c*iq;
            }
        }
        if(iter==80*n*n)throw new IllegalArgumentException("Eigenanalysis did not converge");
        double[] eigen=new double[n];for(int i=0;i<n;i++)eigen[i]=a[i][i];
        for(int k=0;k<n;k++)for(int j=k+1;j<n;j++)if(eigen[j]<eigen[k]){
            double temp=eigen[k];eigen[k]=eigen[j];eigen[j]=temp;
            for(int i=0;i<n;i++){temp=v[i][k];v[i][k]=v[i][j];v[i][j]=temp;}
        }
        double worst=0;
        for(int k=0;k<n;k++){
            double r=0;
            for(int i=0;i<n;i++){
                double d=-eigen[k]*v[i][k];
                for(int j=0;j<n;j++)d+=original[i][j]*v[j][k];
                r=Math.hypot(r,d);
            }
            worst=Math.max(worst,r);
        }
        return new Eigen(eigen,v,worst);
    }
    private static double[][] checked(double[][] input,int minRows,int maxRows,int minCols,int maxCols){
        if(input==null||input.length<minRows||input.length>maxRows||input[0]==null||
           input[0].length<minCols||input[0].length>maxCols)
            throw new IllegalArgumentException("Matrix dimensions exceed the supported lab bounds");
        int cols=input[0].length;
        for(double[] row:input){
            if(row==null||row.length!=cols)throw new IllegalArgumentException("Matrix must be rectangular");
            for(double d:row)if(!Double.isFinite(d)||Math.abs(d)>1e9)
                throw new IllegalArgumentException("Matrix entries must be finite and within ±1e9");
        }
        return copy(input);
    }
    private static double[][] copy(double[][] a){
        double[][] c=new double[a.length][];for(int i=0;i<a.length;i++)c[i]=a[i].clone();return c;
    }
}
