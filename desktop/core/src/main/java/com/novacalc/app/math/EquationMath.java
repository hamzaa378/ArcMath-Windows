package com.novacalc.app.math;

import java.util.Arrays;
import java.math.BigDecimal;
import java.math.MathContext;

/** Gaussian elimination with partial pivoting and explicit inconsistent/underdetermined statuses. */
public final class EquationMath {
    private EquationMath() {}
    public static final class Solution {
        public enum Type { UNIQUE, INFINITE, NONE }
        public final Type type;
        public final double[] values;
        public Solution(Type type,double[] values){this.type=type;this.values=values;}
    }
    public record DecimalSolution(Solution.Type type,BigDecimal[] values){}
    /** Exact finite-decimal rank test and determinants for physical 2–4
     * unknown coefficient editors; divisions round only the resulting root.
     * The generic Advanced solver retains its numerical tolerance policy. */
    public static DecimalSolution solveDecimal(BigDecimal[][] coefficients,BigDecimal[] rhs){
        if(coefficients==null||rhs==null||coefficients.length<1||coefficients.length>5||rhs.length!=coefficients.length)
            throw new IllegalArgumentException("Supply 1–5 equations");
        int n=coefficients.length;
        BigDecimal[][] augmented=new BigDecimal[n][n+1];
        for(int r=0;r<n;r++){
            if(coefficients[r]==null||coefficients[r].length!=n||rhs[r]==null)throw new IllegalArgumentException("Expected square coefficient matrix");
            for(int c=0;c<n;c++){if(coefficients[r][c]==null)throw new IllegalArgumentException("Invalid coefficient");augmented[r][c]=coefficients[r][c];}
            augmented[r][n]=rhs[r];
        }
        BigDecimal determinant=determinant(coefficients);
        if(determinant.signum()!=0){
            BigDecimal[] result=new BigDecimal[n];
            for(int col=0;col<n;col++){
                BigDecimal[][] replaced=new BigDecimal[n][];
                for(int r=0;r<n;r++){replaced[r]=coefficients[r].clone();replaced[r][col]=rhs[r];}
                result[col]=determinant(replaced).divide(determinant,MathContext.DECIMAL128);
            }
            return new DecimalSolution(Solution.Type.UNIQUE,result);
        }
        // Fraction-free elimination of a rank-deficient augmented system.
        int rank=0;
        for(int c=0;c<n&&rank<n;c++){
            int p=rank;while(p<n&&augmented[p][c].signum()==0)p++;
            if(p==n)continue;
            BigDecimal[] t=augmented[p];augmented[p]=augmented[rank];augmented[rank]=t;
            BigDecimal pivot=augmented[rank][c];
            for(int r=rank+1;r<n;r++){
                BigDecimal factor=augmented[r][c];if(factor.signum()==0)continue;
                for(int j=c+1;j<=n;j++)augmented[r][j]=augmented[r][j].multiply(pivot).subtract(augmented[rank][j].multiply(factor)).stripTrailingZeros();
                augmented[r][c]=BigDecimal.ZERO;
            }
            rank++;
        }
        for(int r=rank;r<n;r++)if(augmented[r][n].signum()!=0)return new DecimalSolution(Solution.Type.NONE,new BigDecimal[0]);
        return new DecimalSolution(Solution.Type.INFINITE,new BigDecimal[0]);
    }
    static BigDecimal determinant(BigDecimal[][] a){
        if(a.length==1)return a[0][0];
        BigDecimal total=BigDecimal.ZERO;
        for(int col=0;col<a.length;col++){
            if(a[0][col].signum()==0)continue;
            BigDecimal[][] minor=new BigDecimal[a.length-1][a.length-1];
            for(int r=1;r<a.length;r++)for(int j=0,k=0;j<a.length;j++)if(j!=col)minor[r-1][k++]=a[r][j];
            BigDecimal term=a[0][col].multiply(determinant(minor));
            total=col%2==0?total.add(term):total.subtract(term);
        }
        return total;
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
