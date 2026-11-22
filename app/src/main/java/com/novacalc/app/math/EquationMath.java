package com.novacalc.app.math;

import java.util.Arrays;

/** Gaussian elimination with partial pivoting and explicit inconsistent/underdetermined statuses. */
public final class EquationMath {
    private EquationMath() {}
    public static final class Solution {
        public enum Type { UNIQUE, INFINITE, NONE }
        public final Type type;
        public final double[] values;
        public Solution(Type type,double[] values){this.type=type;this.values=values;}
    }
    public static Solution solve(double[][] coefficients,double[] rhs) {
        if(coefficients==null||rhs==null||coefficients.length<1||coefficients.length>5||coefficients.length!=rhs.length)
            throw new IllegalArgumentException("Supply 1–5 equations");
        int n=coefficients.length;double[][] a=new double[n][n+1];double norm=0;
        for(int r=0;r<n;r++){
            if(coefficients[r]==null||coefficients[r].length!=n||!Double.isFinite(rhs[r]))throw new IllegalArgumentException("Expected square coefficient matrix");
            for(int c=0;c<n;c++){
                double x=coefficients[r][c];if(!Double.isFinite(x))throw new IllegalArgumentException("Invalid coefficient");
                a[r][c]=x;norm=Math.max(norm,Math.abs(x));
            }
            a[r][n]=rhs[r];norm=Math.max(norm,Math.abs(rhs[r]));
        }
        double eps=1e-12*Math.max(norm,1e-100);
        int[] pivots=new int[n];Arrays.fill(pivots,-1);int rank=0;
        for(int c=0;c<n&&rank<n;c++){
            int p=rank;for(int r=rank+1;r<n;r++)if(Math.abs(a[r][c])>Math.abs(a[p][c]))p=r;
            if(Math.abs(a[p][c])<=eps)continue;
            double[] t=a[p];a[p]=a[rank];a[rank]=t;
            double factor=a[rank][c];for(int j=c;j<=n;j++)a[rank][j]/=factor;
            for(int r=0;r<n;r++)if(r!=rank){double k=a[r][c];for(int j=c;j<=n;j++)a[r][j]-=k*a[rank][j];}
            pivots[rank]=c;rank++;
        }
        for(int r=rank;r<n;r++)if(Math.abs(a[r][n])>eps)return new Solution(Solution.Type.NONE,new double[0]);
        if(rank<n)return new Solution(Solution.Type.INFINITE,new double[0]);
        double[] x=new double[n];for(int r=0;r<n;r++)x[pivots[r]]=a[r][n];return new Solution(Solution.Type.UNIQUE,x);
    }
}
