package com.novacalc.app.math;

/** Dense matrix operations for educational matrices up to 5x5. */
public final class MatrixMath {
    private MatrixMath() {}
    public static double[][] copy(double[][] a) {
        check(a);
        double[][] r=new double[a.length][a[0].length];
        for (int i=0;i<a.length;i++) System.arraycopy(a[i],0,r[i],0,a[i].length);
        return r;
    }
    private static void check(double[][] a) {
        if (a==null || a.length==0 || a.length>5 || a[0]==null || a[0].length==0 || a[0].length>5) throw new IllegalArgumentException("Matrix size must be 1–5");
        int n=a[0].length;
        for(double[] row:a) {
            if(row==null||row.length!=n) throw new IllegalArgumentException("Matrix rows must have equal length");
            for(double x:row) if(!Double.isFinite(x)) throw new IllegalArgumentException("Invalid matrix entry");
        }
    }
    public static double[][] add(double[][] a,double[][] b) { return combine(a,b,1); }
    public static double[][] subtract(double[][] a,double[][] b) { return combine(a,b,-1); }
    private static double[][] combine(double[][] a,double[][] b,int sign) {
        check(a);check(b);
        if(a.length!=b.length||a[0].length!=b[0].length) throw new IllegalArgumentException("Matrix dimensions must match");
        double[][] c=copy(a); for(int i=0;i<a.length;i++) for(int j=0;j<a[0].length;j++) c[i][j]+=sign*b[i][j];return c;
    }
    public static double[][] scale(double[][] a,double k){
        double[][] c=copy(a);if(!Double.isFinite(k))throw new IllegalArgumentException("Invalid scalar");
        for(int i=0;i<c.length;i++)for(int j=0;j<c[0].length;j++)c[i][j]*=k;return c;
    }
    public static double[][] power(double[][] a,int n){
        square(a);if(n<0||n>100)throw new IllegalArgumentException("Matrix power must be 0–100");
        double[][] result=new double[a.length][a.length];for(int i=0;i<a.length;i++)result[i][i]=1;
        double[][] base=copy(a);
        while(n>0){if((n&1)!=0)result=multiply(result,base);n>>=1;if(n>0)base=multiply(base,base);}
        return result;
    }
    public static double[][] multiply(double[][] a,double[][] b) {
        check(a);check(b);
        if(a[0].length!=b.length) throw new IllegalArgumentException("Matrix inner dimensions must match");
        double[][] c=new double[a.length][b[0].length];
        for(int i=0;i<a.length;i++) for(int j=0;j<b[0].length;j++) for(int k=0;k<a[0].length;k++) c[i][j]+=a[i][k]*b[k][j];
        return c;
    }
    public static double[][] elementAbs(double[][] a){
        double[][] result=copy(a);
        for(int row=0;row<result.length;row++)for(int col=0;col<result[row].length;col++)
            result[row][col]=Math.abs(result[row][col]);
        return result;
    }
    public static double[][] transpose(double[][] a) {
        check(a);double[][] c=new double[a[0].length][a.length];
        for(int i=0;i<a.length;i++) for(int j=0;j<a[0].length;j++)c[j][i]=a[i][j];return c;
    }
    public static double trace(double[][] a) { square(a);double s=0;for(int i=0;i<a.length;i++)s+=a[i][i];return s; }
    private static void square(double[][] a) {check(a);if(a.length!=a[0].length)throw new IllegalArgumentException("Square matrix required");}
    public static double det(double[][] a) {
        square(a);double[][] w=copy(a);int n=a.length;double d=1;
        double scale=0;for(double[] row:a)for(double v:row)scale=Math.max(scale,Math.abs(v));
        for(int col=0;col<n;col++) {
            int pivot=col;for(int r=col+1;r<n;r++) if(Math.abs(w[r][col])>Math.abs(w[pivot][col])) pivot=r;
            if(Math.abs(w[pivot][col])<=1e-14*scale)return 0;
            if(pivot!=col){double[] t=w[pivot];w[pivot]=w[col];w[col]=t;d=-d;}
            double x=w[col][col];d*=x;
            for(int r=col+1;r<n;r++) {double k=w[r][col]/x;for(int j=col+1;j<n;j++)w[r][j]-=k*w[col][j];}
        }
        return d;
    }
    public static double[][] inverse(double[][] a) {
        square(a);int n=a.length;double[][] w=new double[n][2*n];
        double scale=0;for(double[] row:a)for(double v:row)scale=Math.max(scale,Math.abs(v));
        for(int i=0;i<n;i++){System.arraycopy(a[i],0,w[i],0,n);w[i][n+i]=1;}
        for(int col=0;col<n;col++) {
            int pivot=col;for(int r=col+1;r<n;r++)if(Math.abs(w[r][col])>Math.abs(w[pivot][col]))pivot=r;
            if(Math.abs(w[pivot][col])<=1e-12*scale)throw new ArithmeticException("Matrix is singular");
            double[] t=w[col];w[col]=w[pivot];w[pivot]=t;
            double x=w[col][col];for(int j=0;j<2*n;j++)w[col][j]/=x;
            for(int r=0;r<n;r++)if(r!=col){double k=w[r][col];for(int j=0;j<2*n;j++)w[r][j]-=k*w[col][j];}
        }
        double[][] result=new double[n][n];for(int i=0;i<n;i++)System.arraycopy(w[i],n,result[i],0,n);return result;
    }
    public static int rank(double[][] a) {
        double[][] w=copy(a);int m=w.length,n=w[0].length,r=0;double max=0;
        for(double[] row:w)for(double x:row)max=Math.max(max,Math.abs(x));
        double eps=1e-11*max;
        for(int c=0;c<n&&r<m;c++){
            int pivot=r;for(int i=r+1;i<m;i++)if(Math.abs(w[i][c])>Math.abs(w[pivot][c]))pivot=i;
            if(Math.abs(w[pivot][c])<=eps)continue;
            double[] t=w[pivot];w[pivot]=w[r];w[r]=t;
            for(int i=r+1;i<m;i++){double k=w[i][c]/w[r][c];for(int j=c;j<n;j++)w[i][j]-=k*w[r][j];}
            r++;
        }return r;
    }
}
