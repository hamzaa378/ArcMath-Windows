package com.novacalc.app.math;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Native Advanced-only mathematical workbench. It reuses the application's
 * established mathematical engines but never enters an ES/CW/commercial app,
 * mutates a physical profile, or requires the physical on-screen keypad.
 *
 * UI metadata and the evaluation contract live together, so Android can
 * render one editable form for every operation instead of nested sub-forms.
 */
public final class AdvancedMathWorkbench {
    private AdvancedMathWorkbench() {}

    public enum Group { MATRICES, VECTORS, COMPLEX, EQUATIONS, STATISTICS, PROBABILITY, NUMBER_SYSTEMS }

    public enum Operation {
        MAT_DET(Group.MATRICES,"Determinant","Square matrix, up to 5 × 5",new String[]{"Matrix (rows separated by ;)"},new String[]{"1,2;3,4"}),
        MAT_INV(Group.MATRICES,"Inverse","Shows singular-matrix errors explicitly",new String[]{"Matrix"},new String[]{"2,1;1,1"}),
        MAT_MUL(Group.MATRICES,"Multiply A × B","Rectangular matrices supported",new String[]{"Matrix A","Matrix B"},new String[]{"1,2;3,4","2,0;1,2"}),
        MAT_RANK(Group.MATRICES,"Matrix rank","Numerical rank of up to 5 × 5",new String[]{"Matrix"},new String[]{"1,2;2,4"}),
        MAT_TRANSPOSE(Group.MATRICES,"Transpose","Rows become columns",new String[]{"Matrix"},new String[]{"1,2,3;4,5,6"}),
        MAT_SOLVE(Group.MATRICES,"Solve linear system","Solve A × x = b; distinguishes no/infinite solutions",new String[]{"Coefficient matrix A","Right-hand vector b"},new String[]{"2,1;1,-1","7,2"}),
        VEC_DOT(Group.VECTORS,"Dot product","Matching 2D or 3D vectors",new String[]{"Vector a","Vector b"},new String[]{"1,2,3","4,5,6"}),
        VEC_CROSS(Group.VECTORS,"3D cross product","Direction and area of parallelogram",new String[]{"Vector a","Vector b"},new String[]{"1,0,0","0,1,0"}),
        VEC_ANGLE(Group.VECTORS,"Angle between vectors","Output in degrees and radians",new String[]{"Vector a","Vector b"},new String[]{"1,0","0,1"}),
        VEC_UNIT(Group.VECTORS,"Unit vector","Normalizes a direction vector",new String[]{"Vector"},new String[]{"3,4"}),
        VEC_PROJECTION(Group.VECTORS,"Project a onto b","Vector projection; rejects zero direction",new String[]{"Vector a","Direction b"},new String[]{"3,4","1,0"}),
        VEC_RESULTANT(Group.VECTORS,"Resultant a + b","Vector addition and resultant magnitude",new String[]{"Vector a","Vector b"},new String[]{"3,4","-1,2"}),
        CPLX_SUM(Group.COMPLEX,"Complex addition","Real/imaginary Cartesian components",new String[]{"a real","a imaginary","b real","b imaginary"},new String[]{"2","3","4","-1"}),
        CPLX_PRODUCT(Group.COMPLEX,"Complex multiplication","Complex-number product",new String[]{"a real","a imaginary","b real","b imaginary"},new String[]{"2","3","4","-1"}),
        CPLX_DIVIDE(Group.COMPLEX,"Complex division","Checks division by zero",new String[]{"a real","a imaginary","b real","b imaginary"},new String[]{"2","3","4","-1"}),
        CPLX_POLAR(Group.COMPLEX,"Rectangular ↔ polar","Magnitude and argument in degrees/radians",new String[]{"Real component","Imaginary component"},new String[]{"3","4"}),
        CPLX_SQRT(Group.COMPLEX,"Complex square root","Principal complex square root",new String[]{"Real component","Imaginary component"},new String[]{"-4","0"}),
        EQ_QUADRATIC(Group.EQUATIONS,"Quadratic roots","Real and complex roots; stable quadratic formula",new String[]{"Coefficient a","Coefficient b","Coefficient c"},new String[]{"1","-3","2"}),
        EQ_NUMERIC(Group.EQUATIONS,"Numeric equation solver","Solve equation in x using a starting guess",new String[]{"Equation (e.g. x^3 = 2)","Initial x"},new String[]{"x^3=2","1"}),
        STATS_SUMMARY(Group.STATISTICS,"Describe a dataset","Mean, median, SD, range, and quartiles",new String[]{"Numbers (comma/space separated)"},new String[]{"1,2,3,4,5,6"}),
        STATS_LIN_REG(Group.STATISTICS,"Linear regression","Fit y = a + bx; correlation and R²",new String[]{"x values","y values"},new String[]{"0,1,2,3","1,3,5,7"}),
        STATS_QUAD_REG(Group.STATISTICS,"Quadratic regression","Fit y = a + bx + cx²",new String[]{"x values","y values"},new String[]{"0,1,2,3","1,2,5,10"}),
        PROB_NORMAL(Group.PROBABILITY,"Normal probability","Normal CDF P(X ≤ x) and right-tail probability",new String[]{"x","Mean μ","Standard deviation σ"},new String[]{"1.96","0","1"}),
        PROB_BINOMIAL(Group.PROBABILITY,"Binomial probability","Exact P(X = k) and cumulative P(X ≤ k)",new String[]{"Trials n","Successes k","Probability p (0–1)"},new String[]{"10","3","0.5"}),
        PROB_POISSON(Group.PROBABILITY,"Poisson probability","Exact P(X = k) and cumulative P(X ≤ k)",new String[]{"Count k","Average rate λ"},new String[]{"3","2"}),
        PROB_COMB(Group.PROBABILITY,"Combinations nCr","Exact integers, not floating-point approximations",new String[]{"Total n","Chosen r"},new String[]{"10","3"}),
        PROB_PERM(Group.PROBABILITY,"Permutations nPr","Exact integers, not floating-point approximations",new String[]{"Total n","Chosen r"},new String[]{"10","3"}),
        BASE_DEC_TO(Group.NUMBER_SYSTEMS,"Decimal → base","Signed integers; bases 2–36",new String[]{"Decimal integer","Output base (2–36)"},new String[]{"255","16"}),
        BASE_TO_DEC(Group.NUMBER_SYSTEMS,"Base → decimal","Signed integers; bases 2–36",new String[]{"Input integer","Input base (2–36)"},new String[]{"FF","16"});

        public final Group group;
        public final String label,help;
        public final String[] prompts,defaults;
        Operation(Group group,String label,String help,String[] prompts,String[] defaults){
            this.group=group;this.label=label;this.help=help;
            this.prompts=prompts;this.defaults=defaults;
        }
    }

    public static Operation[] operations(Group group) {
        List<Operation> filtered=new ArrayList<>();
        for(Operation op:Operation.values())if(op.group==group)filtered.add(op);
        return filtered.toArray(new Operation[0]);
    }

    public static String evaluate(Operation operation,String[] values,Expression.Angle angle,
                                  Map<String,Complex> variables) {
        if(operation==null||values==null||values.length!=operation.prompts.length)
            throw new IllegalArgumentException("Complete every field");
        for(String value:values)if(value==null||value.trim().isEmpty()||value.length()>12000)
            throw new IllegalArgumentException("A field is empty or too long");
        if(angle==null)angle=Expression.Angle.RAD;
        String[] v=values.clone();
        switch(operation){
            case MAT_DET:return "det(A) = "+fmt(MatrixMath.det(matrix(v[0],angle,variables)));
            case MAT_INV:return "A⁻¹ =\n"+matrixText(MatrixMath.inverse(matrix(v[0],angle,variables)));
            case MAT_MUL:return "A × B =\n"+matrixText(MatrixMath.multiply(matrix(v[0],angle,variables),matrix(v[1],angle,variables)));
            case MAT_RANK:return "rank(A) = "+MatrixMath.rank(matrix(v[0],angle,variables));
            case MAT_TRANSPOSE:return "Aᵀ =\n"+matrixText(MatrixMath.transpose(matrix(v[0],angle,variables)));
            case MAT_SOLVE:{
                double[][] a=matrix(v[0],angle,variables);
                double[] b=vector(v[1],angle,variables,1,5);
                EquationMath.Solution sol=EquationMath.solve(a,b);
                switch(sol.type){
                    case UNIQUE:return "Unique solution\nx = "+vectorText(sol.values);
                    case INFINITE:return "Infinitely many solutions (system is underdetermined)";
                    default:return "No solution (system is inconsistent)";
                }
            }
            case VEC_DOT:return "a · b = "+fmt(VectorMath.dot(vector(v[0],angle,variables,2,3),vector(v[1],angle,variables,2,3)));
            case VEC_CROSS:return "a × b = "+vectorText(VectorMath.cross(vector(v[0],angle,variables,3,3),vector(v[1],angle,variables,3,3)));
            case VEC_ANGLE:{
                double r=VectorMath.angle(vector(v[0],angle,variables,2,3),vector(v[1],angle,variables,2,3));
                return "Angle = "+fmt(Math.toDegrees(r))+"°\n"+fmt(r)+" radians";
            }
            case VEC_UNIT:return "unit(a) = "+vectorText(VectorMath.unit(vector(v[0],angle,variables,2,3)));
            case VEC_PROJECTION:{
                double[] a=vector(v[0],angle,variables,2,3),b=vector(v[1],angle,variables,2,3);
                double d=VectorMath.dot(b,b);
                if(d==0)throw new ArithmeticException("Cannot project onto a zero vector");
                return "proj_b(a) = "+vectorText(VectorMath.scale(b,VectorMath.dot(a,b)/d));
            }
            case VEC_RESULTANT:{
                double[] a=vector(v[0],angle,variables,2,3),b=vector(v[1],angle,variables,2,3);
                double[] r=VectorMath.add(a,b);
                return "a + b = "+vectorText(r)+"\nMagnitude = "+fmt(VectorMath.magnitude(r));
            }
            case CPLX_SUM:return complexText(complex(v,0,angle,variables).add(complex(v,2,angle,variables)));
            case CPLX_PRODUCT:return complexText(complex(v,0,angle,variables).mul(complex(v,2,angle,variables)));
            case CPLX_DIVIDE:return complexText(complex(v,0,angle,variables).div(complex(v,2,angle,variables)));
            case CPLX_POLAR:{
                Complex z=complex(v,0,angle,variables);
                return complexText(z)+"\n|z| = "+fmt(z.abs())+"\narg(z) = "+fmt(Math.toDegrees(z.arg()))+"° / "+fmt(z.arg())+" rad";
            }
            case CPLX_SQRT:return "Principal √z = "+complexText(complex(v,0,angle,variables).sqrt());
            case EQ_QUADRATIC:return quadratic(scalar(v[0],angle,variables),scalar(v[1],angle,variables),scalar(v[2],angle,variables));
            case EQ_NUMERIC:{
                double initial=scalar(v[1],angle,variables);
                EquationSolver.Result solution=EquationSolver.solve(v[0],"x",initial,angle,variables,300);
                if(!solution.converged)return "No convergence after "+solution.iterations+" iterations\nLast x = "+fmt(solution.root)+"\nResidual = "+fmt(solution.residual);
                return "x = "+fmt(solution.root)+"\nResidual = "+fmt(solution.residual)+"\nIterations = "+solution.iterations;
            }
            case STATS_SUMMARY:return descriptive(v[0]);
            case STATS_LIN_REG:return linearRegression(v[0],v[1]);
            case STATS_QUAD_REG:return quadraticRegression(v[0],v[1]);
            case PROB_NORMAL:{
                double x=scalar(v[0],angle,variables),m=scalar(v[1],angle,variables),sd=scalar(v[2],angle,variables);
                double z=ProbabilityMath.standardize(x,m,sd);
                if(!Double.isFinite(z))throw new IllegalArgumentException("Standardized score exceeds supported range");
                return "z = "+fmt(z)+"\nP(X ≤ x) = "+fmt(ProbabilityMath.p(z))+
                       "\nP(X > x) = "+fmt(ProbabilityMath.r(z));
            }
            case PROB_BINOMIAL:{
                int n=whole(v[0],0,10000),k=whole(v[1],0,10000);
                double prob=scalar(v[2],angle,variables);
                return "P(X = "+k+") = "+fmt(ProbabilityMath.binomial(n,k,prob))+
                       "\nP(X ≤ "+k+") = "+fmt(ProbabilityMath.binomialCdf(n,k,prob));
            }
            case PROB_POISSON:{
                int k=whole(v[0],0,10000);
                double lambda=scalar(v[1],angle,variables);
                return "P(X = "+k+") = "+fmt(ProbabilityMath.poisson(k,lambda))+
                       "\nP(X ≤ "+k+") = "+fmt(ProbabilityMath.poissonCdf(k,lambda));
            }
            case PROB_COMB:return combinatorics(v[0],v[1],true);
            case PROB_PERM:return combinatorics(v[0],v[1],false);
            case BASE_DEC_TO:return baseConvert(v[0],v[1],true);
            case BASE_TO_DEC:return baseConvert(v[0],v[1],false);
            default:throw new IllegalArgumentException("Unknown workbench operation");
        }
    }

    private static String complexText(Complex z){
        if(!z.finite())throw new ArithmeticException("Complex result is not finite");
        return "Result = "+z.toString();
    }
    private static Complex complex(String[] v,int offset,Expression.Angle angle,Map<String,Complex> vars){
        return new Complex(scalar(v[offset],angle,vars),scalar(v[offset+1],angle,vars));
    }
    private static double scalar(String raw,Expression.Angle angle,Map<String,Complex> vars){
        try{
            Complex z=Expression.eval(raw.trim(),angle,vars==null?Collections.emptyMap():vars);
            if(z==null||!z.finite()||Math.abs(z.im)>1e-10*Math.max(1,Math.abs(z.re)))
                throw new IllegalArgumentException("Enter a finite real number: "+raw);
            return z.re;
        }catch(IllegalArgumentException e){throw e;}
         catch(RuntimeException e){throw new IllegalArgumentException("Invalid number or expression: "+raw,e);}
    }
    private static double[] vector(String text,Expression.Angle angle,Map<String,Complex> vars,int min,int max){
        if(text.indexOf(';')>=0)throw new IllegalArgumentException("Use commas or spaces between vector components");
        String[] parts=text.trim().split("[,\\s]+",-1);
        if(parts.length<min||parts.length>max)throw new IllegalArgumentException("Expected "+min+"–"+max+" vector components");
        double[] out=new double[parts.length];
        for(int i=0;i<parts.length;i++)out[i]=scalar(parts[i],angle,vars);
        return out;
    }
    private static double[][] matrix(String text,Expression.Angle angle,Map<String,Complex> vars){
        String[] rows=text.trim().split("[;\\r\\n]+",-1);
        if(rows.length<1||rows.length>5)throw new IllegalArgumentException("Matrix supports 1–5 rows separated by ;");
        double[][] out=new double[rows.length][];
        int columns=-1;
        for(int i=0;i<rows.length;i++){
            out[i]=vector(rows[i],angle,vars,1,5);
            if(columns<0)columns=out[i].length;
            if(out[i].length!=columns)throw new IllegalArgumentException("Matrix rows must have the same number of columns");
        }
        return out;
    }
    private static String fmt(double x){
        if(!Double.isFinite(x))throw new ArithmeticException("Numerical result is not finite");
        if(x==0)return "0";
        if(Math.abs(x)<1e12&&x==Math.rint(x))return String.format(Locale.US,"%.0f",x);
        return String.format(Locale.US,"%.12g",x);
    }
    private static String vectorText(double[] v){
        StringBuilder b=new StringBuilder("[");
        for(int i=0;i<v.length;i++){if(i>0)b.append(", ");b.append(fmt(v[i]));}
        return b.append("]").toString();
    }
    private static String matrixText(double[][] matrix){
        StringBuilder b=new StringBuilder();
        for(double[] row:matrix){if(b.length()>0)b.append('\n');b.append(vectorText(row));}
        return b.toString();
    }
    private static String quadratic(double a,double b,double c){
        if(a==0)throw new IllegalArgumentException("Quadratic coefficient a must not be zero");
        double delta=Math.fma(b,b,-4*a*c);
        if(!Double.isFinite(delta))throw new ArithmeticException("Coefficients too large");
        if(delta<0){
            Complex first=new Complex(-b/(2*a),Math.sqrt(-delta)/(2*Math.abs(a)));
            Complex second=first.conj();
            return "Discriminant = "+fmt(delta)+"\nx₁ = "+first+"\nx₂ = "+second;
        }
        if(delta==0)return "Repeated root = "+fmt(-b/(2*a));
        double q=-0.5*(b+Math.copySign(Math.sqrt(delta),b));
        // If q underflows, fall back to the ordinary formula.
        double x1=q==0?(-b+Math.sqrt(delta))/(2*a):q/a;
        double x2=q==0?(-b-Math.sqrt(delta))/(2*a):c/q;
        return "Discriminant = "+fmt(delta)+"\nx₁ = "+fmt(x1)+"\nx₂ = "+fmt(x2);
    }
    private static String descriptive(String text){
        double[] data=StatisticsMath.parse(text);
        double mean=StatisticsMath.mean(data),median=StatisticsMath.median(data);
        double[] sorted=data.clone();Arrays.sort(sorted);
        double q1=halfMedian(sorted,0,sorted.length/2);
        double q3=halfMedian(sorted,(sorted.length+1)/2,sorted.length);
        String sd=data.length>1?fmt(Math.sqrt(StatisticsMath.variance(data,true))):"n/a (n < 2)";
        return "Count = "+data.length+"\nSum = "+fmt(StatisticsMath.sum(data))+
            "\nMean = "+fmt(mean)+"\nMedian = "+fmt(median)+"\nMin = "+fmt(sorted[0])+
            "\nQ1 = "+fmt(q1)+"\nQ3 = "+fmt(q3)+"\nMax = "+fmt(sorted[sorted.length-1])+
            "\nPopulation SD = "+fmt(Math.sqrt(StatisticsMath.variance(data,false)))+
            "\nSample SD = "+sd+"\nQuartiles: median of lower/upper halves";
    }
    private static double halfMedian(double[] sorted,int from,int to){
        if(from==to)return StatisticsMath.median(sorted);
        int count=to-from;
        return count%2==0?(sorted[from+count/2-1]+sorted[from+count/2])/2:sorted[from+count/2];
    }
    private static void pairs(double[] x,double[] y,int min){
        if(x.length!=y.length||x.length<min)throw new IllegalArgumentException("Expected at least "+min+" matching pairs");
    }
    private static String linearRegression(String xText,String yText){
        double[] x=StatisticsMath.parse(xText),y=StatisticsMath.parse(yText);pairs(x,y,2);
        double[] c=StatisticsMath.regression(x,y);
        return "y = "+fmt(c[0])+" + ("+fmt(c[1])+")x\nPearson r = "+fmt(c[2])+"\nR² = "+fmt(c[2]*c[2]);
    }
    private static String quadraticRegression(String xText,String yText){
        double[] x=StatisticsMath.parse(xText),y=StatisticsMath.parse(yText);pairs(x,y,3);
        double[] c=StatisticsMath.fit("QUADRATIC",x,y);
        double avg=StatisticsMath.mean(y),ssTot=0,ssRes=0;
        for(int i=0;i<x.length;i++){
            double pred=c[0]+c[1]*x[i]+c[2]*x[i]*x[i];
            ssRes+=(y[i]-pred)*(y[i]-pred);ssTot+=(y[i]-avg)*(y[i]-avg);
        }
        return "y = "+fmt(c[0])+" + ("+fmt(c[1])+")x + ("+fmt(c[2])+")x²\nR² = "+(ssTot==0?"undefined (constant y)":fmt(1-ssRes/ssTot));
    }
    private static int whole(String text,int min,int max){
        final int value;
        try{value=Integer.parseInt(text.trim());}
        catch(NumberFormatException bad){throw new IllegalArgumentException("Enter a whole number");}
        if(value<min||value>max)throw new IllegalArgumentException("Whole number must be "+min+"–"+max);
        return value;
    }
    private static String combinatorics(String total,String selected,boolean combination){
        int n=whole(total,0,500),r=whole(selected,0,500);
        if(r>n)throw new IllegalArgumentException("Chosen r cannot exceed total n");
        int count=combination?Math.min(r,n-r):r;
        BigInteger out=BigInteger.ONE;
        for(int i=1;i<=count;i++){
            out=out.multiply(BigInteger.valueOf(n-i+1));
            if(combination)out=out.divide(BigInteger.valueOf(i));
        }
        return (combination?"nCr":"nPr")+" = "+out;
    }
    private static String baseConvert(String number,String baseText,boolean decimalInput){
        int base;
        try{base=Integer.parseInt(baseText.trim());}
        catch(NumberFormatException bad){throw new IllegalArgumentException("Base must be an integer from 2 to 36");}
        if(base<2||base>36)throw new IllegalArgumentException("Base must be 2–36");
        String digits=number.trim().replace("_","");
        if(digits.length()>256)throw new IllegalArgumentException("Maximum 256 digits");
        BigInteger n;
        try{n=new BigInteger(digits,decimalInput?10:base);}
        catch(NumberFormatException bad){throw new IllegalArgumentException("Invalid integer for selected base");}
        return decimalInput?"Base "+base+" = "+n.toString(base).toUpperCase(Locale.ROOT):"Decimal = "+n.toString();
    }
}
