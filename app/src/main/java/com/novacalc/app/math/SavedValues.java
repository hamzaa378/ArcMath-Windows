package com.novacalc.app.math;

/** Strict compact codecs for persistent three-register matrices and vectors. */
public final class SavedValues {
    private SavedValues(){}
    public static double[] vector(String s){double[] a=values(s);if(a.length<2||a.length>3)throw new IllegalArgumentException("Vector must have 2 or 3 entries");return a;}
    public static double[][] matrix(String s){
        if(s==null||s.trim().isEmpty())throw new IllegalArgumentException("Matrix is empty");
        String[] rows=s.trim().split("[;\\n]+");if(rows.length>5)throw new IllegalArgumentException("Maximum 5 rows");
        double[][] m=new double[rows.length][];
        for(int i=0;i<rows.length;i++)m[i]=values(rows[i]);
        return MatrixMath.copy(m);
    }
    private static double[] values(String text){
        if(text==null||text.trim().isEmpty())throw new IllegalArgumentException("Enter numbers");
        String[] tokens=text.trim().split("[,\\s]+");double[] arr=new double[tokens.length];
        for(int i=0;i<tokens.length;i++){arr[i]=Double.parseDouble(tokens[i]);if(!Double.isFinite(arr[i]))throw new IllegalArgumentException("Finite numbers only");}
        return arr;
    }
    public static String stringify(double[][] matrix){
        double[][] a=MatrixMath.copy(matrix);StringBuilder out=new StringBuilder();
        for(int i=0;i<a.length;i++){if(i>0)out.append(';');for(int j=0;j<a[i].length;j++){if(j>0)out.append(',');out.append(Double.toString(a[i][j]));}}
        return out.toString();
    }
    public static String stringify(double[] vector){
        if(vector==null||vector.length<2||vector.length>3)throw new IllegalArgumentException("Vector must have 2–3 entries");
        StringBuilder out=new StringBuilder();for(int i=0;i<vector.length;i++){if(!Double.isFinite(vector[i]))throw new IllegalArgumentException("Invalid vector");if(i>0)out.append(',');out.append(Double.toString(vector[i]));}
        return out.toString();
    }
}
