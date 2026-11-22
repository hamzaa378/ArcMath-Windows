package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Java-only adapters for the original Android engine's non-scalar workflows.
 * No new expression parser or independently reimplemented numerical routines.
 * Strictly validates the input shapes before dispatching to existing APIs.
 */
public final class DesktopModeService {
    private final DesktopModel model;
    private final SheetMath sheet = new SheetMath();

    public DesktopModeService(DesktopModel model) {
        if (model == null) throw new IllegalArgumentException("Model required");
        this.model = model;
    }
    public SheetMath sheet(){return sheet;}
    public boolean supported(String mode) {
        switch(mode){
            case "COMP": case "CMPLX": case "Calculate": case "Complex":
            case "STAT": case "Statistics": case "Distribution":
            case "TABLE": case "Table": case "Spreadsheet":
            case "BASE-N": case "Base-N": case "EQN": case "Equation": case "Inequality":
            case "MATRIX": case "Matrix": case "VECTOR": case "Vector":
            case "Ratio": case "Math Box":return true;
            default:return false;
        }
    }
    public String[] operations(String mode) {
        switch(mode){
            case "STAT": case "Statistics": return new String[]{"Summary", "Linear regression"};
            case "Distribution": return new String[]{"Normal PDF", "Normal CDF", "Inverse normal", "Binomial PD", "Binomial CD", "Poisson PD", "Poisson CD"};
            case "TABLE": case "Table": return new String[]{"Generate f(x) table"};
            case "Spreadsheet": return new String[]{"Set cell", "Read cell", "Calculate cell", "Show sheet", "Clear sheet"};
            case "BASE-N": case "Base-N":return new String[]{"Decimal", "Binary", "Octal", "Hexadecimal"};
            case "EQN": case "Equation":return new String[]{"Solve linear system", "Polynomial roots", "Numeric SOLVE"};
            case "Inequality":return new String[]{"Greater than zero", "Greater or equal to zero", "Less than zero", "Less or equal to zero"};
            case "MATRIX": case "Matrix":return new String[]{"Determinant", "Inverse", "Transpose", "Rank", "Trace", "Add", "Multiply"};
            case "VECTOR": case "Vector":return new String[]{"Dot", "Cross", "Magnitude", "Unit", "Add", "Angle (degrees)"};
            case "Ratio":return new String[]{"A:B = X:D", "A:B = C:X"};
            case "Math Box":return new String[]{"Coin toss", "Dice roll"};
            default:return new String[0];
        }
    }
    /** A, B, C, D are mode-dependent structured fields, not an expression grammar. */
    public String run(String mode,String operation,String a,String b,String c,String d) {
        a=nonNull(a);b=nonNull(b);c=nonNull(c);d=nonNull(d);
        switch(mode){
            case "STAT": case "Statistics":return statistics(operation,a,b);
            case "Distribution":return distribution(operation,a,b,c,d);
            case "TABLE": case "Table":return table(a,b,c,d);
            case "Spreadsheet":return spreadsheet(operation,a,b);
            case "BASE-N": case "Base-N":return baseN(operation,a);
            case "EQN": case "Equation":return equation(operation,a,b,c);
            case "Inequality":return inequality(operation,a);
            case "MATRIX": case "Matrix":return matrix(operation,a,b);
            case "VECTOR": case "Vector":return vector(operation,a,b);
            case "Ratio":return ratio(operation,a,b,c);
            case "Math Box":return mathBox(operation,a,b);
            default:throw new UnsupportedOperationException("No desktop workspace for "+mode);
        }
    }
    private static String nonNull(String s){return s==null?"":s.trim();}
    private double scalar(String s){
        Complex v=Expression.eval(s,model.angle(),model.variables());
        if(!v.finite()||Math.abs(v.im)>1e-10)throw new IllegalArgumentException("A finite real value is required");
        return v.re;
    }
    private static int intValue(String text){
        double d=Double.parseDouble(text);
        if(!Double.isFinite(d)||Math.rint(d)!=d||d<Integer.MIN_VALUE||d>Integer.MAX_VALUE)throw new IllegalArgumentException("Enter a whole number");
        return (int)d;
    }
    private String fmt(double value){return model.format().format(value);}
    private static String[] rows(String text){
        if(text.isEmpty())throw new IllegalArgumentException("Enter matrix rows separated by semicolons");
        return text.split("\\s*;\\s*");
    }
    private static double[][] parseMatrix(String text){
        String[] lines=rows(text);
        if(lines.length>4)throw new IllegalArgumentException("Up to four matrix rows are supported");
        double[][] result=new double[lines.length][];
        for(int i=0;i<lines.length;i++){
            result[i]=StatisticsMath.parse(lines[i]);
            if(result[i].length>4||result[i].length!=result[0].length)throw new IllegalArgumentException("Rectangular matrices up to 4x4 required");
        }
        return result;
    }
    private String formatMatrix(double[][] matrix){
        StringBuilder out=new StringBuilder();
        for(double[] row:matrix){
            for(int j=0;j<row.length;j++) {if(j>0)out.append("\t");out.append(fmt(row[j]));}
            out.append('\n');
        }
        return out.toString();
    }
    private String formatVector(double[] v){StringBuilder out=new StringBuilder("[");
        for(int i=0;i<v.length;i++){if(i>0)out.append(", ");out.append(fmt(v[i]));}
        return out.append(']').toString();}
    private String statistics(String op,String values,String second){
        double[] x=StatisticsMath.parse(values);
        if("Linear regression".equals(op)){
            double[] fit=StatisticsMath.regression(x,StatisticsMath.parse(second));
            return "y = a + b·x\na = "+fmt(fit[0])+"\nb = "+fmt(fit[1])+"\nr = "+fmt(fit[2]);
        }
        double pop=StatisticsMath.variance(x,false);
        String sample=x.length>1?fmt(Math.sqrt(StatisticsMath.variance(x,true))):"N/A (n < 2)";
        return "n = "+x.length+"\nΣx = "+fmt(StatisticsMath.sum(x))+"\nMean = "+fmt(StatisticsMath.mean(x))+
                "\nMedian = "+fmt(StatisticsMath.median(x))+"\nσx = "+fmt(Math.sqrt(pop))+"\nsx = "+sample;
    }
    private String distribution(String op,String a,String b,String c,String d){
        double result;
        switch(op){
            case "Normal PDF":result=CWMath.normalPdf(scalar(a),scalar(b),scalar(c));break;
            case "Normal CDF":result=CWMath.normalCdf(scalar(a),scalar(b),scalar(c),scalar(d));break;
            case "Inverse normal":result=CWMath.inverseNormal(scalar(a),scalar(b),scalar(c));break;
            case "Binomial PD":result=ProbabilityMath.binomial(intValue(a),intValue(b),scalar(c));break;
            case "Binomial CD":result=ProbabilityMath.binomialCdf(intValue(a),intValue(b),scalar(c));break;
            case "Poisson PD":result=ProbabilityMath.poisson(intValue(a),scalar(b));break;
            case "Poisson CD":result=ProbabilityMath.poissonCdf(intValue(a),scalar(b));break;
            default:throw new IllegalArgumentException("Invalid distribution");
        }
        return op+" = "+fmt(result);
    }
    private String table(String fx,String start,String end,String step){
        double lo=scalar(start),hi=scalar(end),delta=scalar(step);
        if(!Double.isFinite(lo)||!Double.isFinite(hi)||!Double.isFinite(delta)||delta<=0||hi<lo)
            throw new IllegalArgumentException("Require finite start ≤ end and positive step");
        double estimate=(hi-lo)/delta;
        int maxRows=model.tableLimit(com.novacalc.app.math.NumberTable.F_ONLY);
        if(estimate>maxRows-1+1e-9)throw new IllegalArgumentException("Maximum "+maxRows+" table rows in this profile; increase step");
        Map<String,Complex> v=new LinkedHashMap<>(model.variables());
        StringBuilder out=new StringBuilder("x\tf(x)\n");
        for(int i=0;i<maxRows;i++){
            double x=lo+i*delta;
            if(x>hi+Math.abs(hi)*1e-12+1e-12)break;
            v.put("x",Complex.real(x));Complex y=Expression.eval(fx,model.angle(),v);
            if(!y.finite())throw new ArithmeticException("Nonfinite table value at x="+x);
            out.append(fmt(x)).append('\t').append(model.format().complex(y)).append('\n');
        }
        return out.toString();
    }
    private String spreadsheet(String op,String address,String value){
        sheet.setAngle(model.angle());
        switch(op){
            case "Set cell":sheet.put(address,value);return address.toUpperCase()+" ← "+value;
            case "Read cell":return address.toUpperCase()+" = "+sheet.get(address);
            case "Calculate cell":return address.toUpperCase()+" = "+fmt(sheet.evaluate(address));
            case "Show sheet":return sheet.render(1,Math.min(10,SheetMath.ROWS));
            case "Clear sheet":sheet.clear();return "Spreadsheet cleared";
            default:throw new IllegalArgumentException("Unknown spreadsheet action");
        }
    }
    private String baseN(String op,String expression){
        BaseNMath.Base base;
        switch(op){
            case "Binary":base=BaseNMath.Base.BIN;break;
            case "Octal":base=BaseNMath.Base.OCT;break;
            case "Hexadecimal":base=BaseNMath.Base.HEX;break;
            default:base=BaseNMath.Base.DEC;
        }
        int value=BaseNPhysical.evaluate(expression,base,model.cwLayout());
        return "DEC: "+BaseNPhysical.pad(value,BaseNMath.Base.DEC,model.cwLayout())+
                "\nBIN: "+BaseNPhysical.pad(value,BaseNMath.Base.BIN,model.cwLayout())+
                "\nOCT: "+BaseNPhysical.pad(value,BaseNMath.Base.OCT,model.cwLayout())+
                "\nHEX: "+BaseNPhysical.pad(value,BaseNMath.Base.HEX,model.cwLayout());
    }
    private String equation(String op,String a,String b,String c){
        if("Numeric SOLVE".equals(op)){
            String var=b.isEmpty()?"x":b;
            EquationSolver.Result result=EquationSolver.solve(a,var,c.isEmpty()?0:scalar(c),model.angle(),model.variables(),120);
            return result.variable+" = "+fmt(result.root)+"\nResidual = "+fmt(result.residual)+
                    "\nIterations = "+result.iterations+"\nConverged = "+result.converged;
        }
        if("Polynomial roots".equals(op)){
            Complex[] roots=PolynomialMath.roots(StatisticsMath.parse(a));
            StringBuilder out=new StringBuilder();
            for(int i=0;i<roots.length;i++)out.append("x").append(i+1).append(" = ").append(model.format().complex(roots[i])).append('\n');
            return out.toString();
        }
        EquationMath.Solution result=EquationMath.solve(parseMatrix(a),StatisticsMath.parse(b));
        if(result.type!=EquationMath.Solution.Type.UNIQUE)return "System: "+result.type;
        return "Solution = "+formatVector(result.values);
    }
    private String inequality(String op,String a){
        String relation="Greater than zero".equals(op)?">":
                "Greater or equal to zero".equals(op)?">=":
                "Less than zero".equals(op)?"<":"<=";
        return "Solutions: "+CWMath.inequality(StatisticsMath.parse(a),relation);
    }
    private String matrix(String op,String a,String b){
        double[][] x=parseMatrix(a);
        switch(op){
            case "Determinant":return "det(A) = "+fmt(MatrixMath.det(x));
            case "Inverse":return formatMatrix(MatrixMath.inverse(x));
            case "Transpose":return formatMatrix(MatrixMath.transpose(x));
            case "Rank":return "rank(A) = "+MatrixMath.rank(x);
            case "Trace":return "tr(A) = "+fmt(MatrixMath.trace(x));
            case "Add":return formatMatrix(MatrixMath.add(x,parseMatrix(b)));
            case "Multiply":return formatMatrix(MatrixMath.multiply(x,parseMatrix(b)));
            default:throw new IllegalArgumentException("Unknown matrix operation");
        }
    }
    private String vector(String op,String a,String b){
        double[] x=StatisticsMath.parse(a);
        if(x.length<2||x.length>3)throw new IllegalArgumentException("2D/3D vectors required");
        switch(op){
            case "Magnitude":return "|A| = "+fmt(VectorMath.magnitude(x));
            case "Unit":return formatVector(VectorMath.unit(x));
            default:break;
        }
        double[] y=StatisticsMath.parse(b);
        switch(op){
            case "Dot":return "A·B = "+fmt(VectorMath.dot(x,y));
            case "Cross":return formatVector(VectorMath.cross(x,y));
            case "Add":return formatVector(VectorMath.add(x,y));
            case "Angle (degrees)":return "∠(A,B) = "+fmt(Math.toDegrees(VectorMath.angle(x,y)))+"°";
            default:throw new IllegalArgumentException("Unknown vector operation");
        }
    }
    private String ratio(String op,String a,String b,String c){
        boolean numerator="A:B = X:D".equals(op);
        return "X = "+fmt(CWMath.ratio(scalar(a),scalar(b),scalar(c),numerator));
    }
    private String mathBox(String op,String a,String b){
        CWMath.Simulation simulation=CWMath.simulate("Dice roll".equals(op),intValue(a),intValue(b),new Random());
        return simulation.describe();
    }
}
