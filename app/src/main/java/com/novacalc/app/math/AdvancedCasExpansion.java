package com.novacalc.app.math;
import java.math.*;
import java.util.*;
import java.util.regex.*;

/** Explicitly bounded elementary symbolic primitives and exact rational linear systems.
 * Rejects unknown forms; no numerical approximation is mislabelled symbolic. */
public final class AdvancedCasExpansion {
    private AdvancedCasExpansion(){}
    private static final Pattern FN=Pattern.compile("^([+-]?(?:[0-9]+(?:\\.[0-9]+)?)\\*)?(sin|cos|exp|tan|sinh|cosh)\\((.+)\\)$",Pattern.CASE_INSENSITIVE);
    private static final Pattern AFFINE=Pattern.compile("^([+-]?(?:[0-9]+(?:\\.[0-9]+)?)?\\*?)?x(?:([+-][0-9]+(?:\\.[0-9]+)?))?$",Pattern.CASE_INSENSITIVE);
    private static double coefficient(String prefix){
      if(prefix==null||prefix.isEmpty()||prefix.equals("+"))return 1;
      if(prefix.equals("-"))return -1;
      String cleaned=prefix.endsWith("*")?prefix.substring(0,prefix.length()-1):prefix;
      return Double.parseDouble(cleaned);
    }
    private static String fmt(double number){if(!Double.isFinite(number))throw new IllegalArgumentException("Nonfinite coefficient");
      return BigDecimal.valueOf(number).stripTrailingZeros().toPlainString();}
    private static final class Affine {double a,b;Affine(double a,double b){this.a=a;this.b=b;}}
    private static Affine affine(String input){
      String s=input.replace(" ","");Matcher m=AFFINE.matcher(s);
      if(!m.matches())throw new IllegalArgumentException("Use affine inner expression a*x+b");
      double a=coefficient(m.group(1)),b=m.group(2)==null?0:Double.parseDouble(m.group(2));
      if(a==0||!Double.isFinite(a)||!Double.isFinite(b))throw new IllegalArgumentException("Nonzero finite linear coefficient required");
      return new Affine(a,b);
    }
    /** Integrates exactly over real expressions for supported elementary patterns. */
    public static String integrate(String input){
      if(input==null||input.length()>500)throw new IllegalArgumentException("Expression length limit");
      String s=input.replace(" ","").toLowerCase(Locale.ROOT);
      try {return AdvancedPolynomialCas.parse(s).antiderivative().format()+" + C  [exact polynomial]";}
      catch(IllegalArgumentException unsupported){/* Try a documented elementary pattern. */}
      if(s.equals("1/x")||s.equals("x^-1"))return "ln(abs(x)) + C  (x ≠ 0)";
      if(s.equals("1/(1+x^2)")||s.equals("1/(x^2+1)"))return "atan(x) + C";
      if(s.equals("1/sqrt(1-x^2)"))return "asin(x) + C  (|x| < 1)";
      if(s.equals("sqrt(x)"))return "(2/3)*x^(3/2) + C  (x ≥ 0)";
      if(s.equals("ln(x)"))return "x*ln(x) - x + C  (x > 0)";
      if(s.startsWith("1/(" )&&s.endsWith(")")){
        Affine f=affine(s.substring(3,s.length()-1));
        return "("+fmt(1/f.a)+")*ln(abs("+s.substring(3,s.length()-1)+")) + C  (denominator ≠ 0)";
      }
      Matcher match=FN.matcher(s);
      if(match.matches()){
        double outer=coefficient(match.group(1));String fn=match.group(2),arg=match.group(3);
        Affine f=affine(arg);String factor=fmt(outer/f.a);
        switch(fn){
          case "sin":return "("+fmt(-outer/f.a)+")*cos("+arg+") + C";
          case "cos":return "("+factor+")*sin("+arg+") + C";
          case "exp":return "("+factor+")*exp("+arg+") + C";
          case "sinh":return "("+factor+")*cosh("+arg+") + C";
          case "cosh":return "("+factor+")*sinh("+arg+") + C";
          case "tan":return "("+fmt(-outer/f.a)+")*ln(abs(cos("+arg+"))) + C  (cos(argument) ≠ 0)";
        }
      }
      throw new IllegalArgumentException("No symbolic rule for this expression. Supported: polynomials, 1/x, " +
        "1/(linear), sin/cos/tan/exp/sinh/cosh(linear), ln(x), sqrt(x), 1/(1+x^2), 1/sqrt(1-x^2). " +
        "No unevaluated integral is presented as a solution.");
    }
    public static String solveExactLinear2(String row1,String row2){
      AdvancedPolynomialCas.Q[][] equations={parseRow(row1),parseRow(row2)};
      AdvancedPolynomialCas.Q a=equations[0][0],b=equations[0][1],c=equations[0][2];
      AdvancedPolynomialCas.Q d=equations[1][0],e=equations[1][1],f=equations[1][2];
      AdvancedPolynomialCas.Q det=a.mul(e).sub(b.mul(d));
      if(det.zero()){
        AdvancedPolynomialCas.Q x=a.mul(f).sub(c.mul(d)),y=b.mul(f).sub(c.mul(e));
        boolean zeroCoefficient=a.zero()&&b.zero()&&d.zero()&&e.zero();
        if(zeroCoefficient)return c.zero()&&f.zero()?"Every (x,y) satisfies both zero equations":"No solution (zero coefficients, nonzero constant)";
        if(a.zero()&&b.zero()&&!c.zero()||d.zero()&&e.zero()&&!f.zero())return "No solution (inconsistent zero row)";
        return x.zero()&&y.zero()?"Infinitely many solutions (dependent linear equations)":"No solution (inconsistent linear equations)";
      }
      AdvancedPolynomialCas.Q x=c.mul(e).sub(b.mul(f)).div(det),y=a.mul(f).sub(c.mul(d)).div(det);
      return "Exact rational solution:\nx = "+x+"\ny = "+y+"\nDeterminant = "+det;
    }
    private static AdvancedPolynomialCas.Q[] parseRow(String row){
      if(row==null||row.length()>200)throw new IllegalArgumentException("Equation too long");
      String[] terms=row.trim().split(",",-1);
      if(terms.length!=3)throw new IllegalArgumentException("Enter coefficients a,b,c for a*x+b*y=c");
      AdvancedPolynomialCas.Q[] result=new AdvancedPolynomialCas.Q[3];
      for(int i=0;i<3;i++)result[i]=AdvancedPolynomialCas.Q.decimal(terms[i].trim());
      return result;
    }
    public static String criticalPoints(String polynomial){
      AdvancedPolynomialCas.Poly p=AdvancedPolynomialCas.parse(polynomial);
      if(p.degree()<2)return "A constant or linear polynomial has no isolated stationary points";
      AdvancedPolynomialCas.Poly derivative=p.derivative();
      String roots=AdvancedPolynomialRoots.report(derivative.format());
      return "d/dx = "+derivative+"\nStationary x coordinates (numerical):\n"+roots;
    }

    /** Exact rational inverse of a square 2..6 matrix. Singular matrices are
     * rejected; this is a bounded exact CAS operation, not a floating inverse. */
    public static String exactMatrixInverse(String matrix){
        if(matrix==null||matrix.length()>2500)throw new IllegalArgumentException("Matrix input too large");
        String[] rows=matrix.trim().split("\\R");
        int n=rows.length;
        if(n<2||n>6)throw new IllegalArgumentException("Use a square 2..6 matrix");
        AdvancedPolynomialCas.Q[][] a=new AdvancedPolynomialCas.Q[n][n*2];
        for(int i=0;i<n;i++){
            String[] fields=rows[i].split(",",-1);
            if(fields.length!=n)throw new IllegalArgumentException("Matrix row "+(i+1)+" needs "+n+" values");
            for(int j=0;j<n;j++){
                try{a[i][j]=AdvancedPolynomialCas.Q.decimal(fields[j].trim());}
                catch(NumberFormatException bad){throw new IllegalArgumentException("Invalid rational decimal",bad);}
            }
            for(int j=0;j<n;j++)a[i][n+j]=new AdvancedPolynomialCas.Q(i==j?1:0);
        }
        AdvancedPolynomialCas.Q det=new AdvancedPolynomialCas.Q(1);
        for(int col=0;col<n;col++){
            int pivot=col;while(pivot<n&&a[pivot][col].zero())pivot++;
            if(pivot==n)throw new IllegalArgumentException("Matrix singular: no inverse exists");
            if(pivot!=col){AdvancedPolynomialCas.Q[] temp=a[col];a[col]=a[pivot];a[pivot]=temp;det=det.neg();}
            AdvancedPolynomialCas.Q d=a[col][col];det=det.mul(d);
            for(int j=0;j<2*n;j++)a[col][j]=a[col][j].div(d);
            for(int row=0;row<n;row++)if(row!=col){
                AdvancedPolynomialCas.Q factor=a[row][col];
                if(factor.zero())continue;
                for(int j=0;j<2*n;j++)a[row][j]=a[row][j].sub(factor.mul(a[col][j]));
            }
        }
        StringBuilder out=new StringBuilder("Exact inverse "+n+"×"+n+"; determinant="+det+"\n");
        for(int i=0;i<n;i++){
            for(int j=0;j<n;j++){
                if(j>0)out.append(',');out.append(a[i][n+j]);
            }
            if(i<n-1)out.append('\n');
        }
        return out.toString();
    }

    /** Exact rational square linear systems, 2..6 unknowns, augmented CSV rows.
     * Singular and inconsistent cases are distinguished by row reduction. */
    public static String solveExactSystem(String rows){
        if(rows==null||rows.length()>3000)throw new IllegalArgumentException("System too large");
        String[] lines=rows.trim().split("\\r?\\n");
        int n=lines.length;if(n<2||n>6)throw new IllegalArgumentException("Use 2..6 equations");
        AdvancedPolynomialCas.Q[][] a=new AdvancedPolynomialCas.Q[n][n+1];
        for(int r=0;r<n;r++){
            String[] fields=lines[r].trim().split(",",-1);
            if(fields.length!=n+1)throw new IllegalArgumentException("Row "+(r+1)+" requires "+(n+1)+" entries");
            for(int c=0;c<=n;c++){
                a[r][c]=AdvancedPolynomialCas.Q.decimal(fields[c].trim());
            }
        }
        int rank=0;AdvancedPolynomialCas.Q zero=new AdvancedPolynomialCas.Q(0);
        for(int col=0;col<n&&rank<n;col++){
            int pivot=rank;while(pivot<n&&a[pivot][col].zero())pivot++;
            if(pivot==n)continue;
            AdvancedPolynomialCas.Q[] tmp=a[rank];a[rank]=a[pivot];a[pivot]=tmp;
            AdvancedPolynomialCas.Q div=a[rank][col];
            for(int j=col;j<=n;j++)a[rank][j]=a[rank][j].div(div);
            for(int row=0;row<n;row++)if(row!=rank){
                AdvancedPolynomialCas.Q factor=a[row][col];
                if(factor.zero())continue;
                for(int j=col;j<=n;j++)a[row][j]=a[row][j].sub(factor.mul(a[rank][j]));
            }
            rank++;
        }
        for(int row=rank;row<n;row++){
            boolean allZero=true;for(int col=0;col<n;col++)if(!a[row][col].zero())allZero=false;
            if(allZero&&!a[row][n].zero())return "No solution (inconsistent exact system)";
        }
        if(rank<n)return "Infinitely many solutions (rank "+rank+" of "+n+")";
        StringBuilder out=new StringBuilder("Unique exact solution ("+n+" variables):");
        for(int i=0;i<n;i++)out.append("\n").append("x").append(i+1).append(" = ").append(a[i][n]);
        return out.toString();
    }
    /** Exact integral P(x)/((a*x+b)(c*x+d)), including repeated linear factors.
     * Rational polynomial quotient and partial fractions are computed entirely
     * in Q, with no floating-point root guesses. Output is a primitive on each
     * connected domain where the denominator is nonzero. */
    public static String integrateTwoLinears(String numerator,String first,String second){
        AdvancedPolynomialCas.Poly p=AdvancedPolynomialCas.parse(numerator);
        AdvancedPolynomialCas.Poly a=AdvancedPolynomialCas.parse(first);
        AdvancedPolynomialCas.Poly b=AdvancedPolynomialCas.parse(second);
        if(a.degree()!=1||b.degree()!=1)
            throw new IllegalArgumentException("Both denominators must be nonconstant linear polynomials");
        AdvancedPolynomialCas.Poly denominator=a.multiply(b);
        AdvancedPolynomialCas.Division division=p.divide(denominator);
        String polynomial=division.quotient.antiderivative().format();
        AdvancedPolynomialCas.Poly remainder=division.remainder;
        if(remainder.zero())return polynomial+" + C  [exact rational integral]";
        AdvancedPolynomialCas.Q a1=a.coefficient(1),a0=a.coefficient(0);
        AdvancedPolynomialCas.Q b1=b.coefficient(1),b0=b.coefficient(0);
        AdvancedPolynomialCas.Q r1=remainder.coefficient(1),r0=remainder.coefficient(0);
        AdvancedPolynomialCas.Q det=b1.mul(a0).sub(a1.mul(b0));
        if(!det.zero()){
            // R=A*(b1*x+b0)+B*(a1*x+a0).
            AdvancedPolynomialCas.Q A=r1.mul(a0).sub(a1.mul(r0)).div(det);
            AdvancedPolynomialCas.Q B=b1.mul(r0).sub(b0.mul(r1)).div(det);
            StringBuilder result=new StringBuilder(polynomial);
            if(!A.zero())result.append(" + (").append(A.div(a1)).append(")*ln(abs(").append(a.format()).append("))");
            if(!B.zero())result.append(" + (").append(B.div(b1)).append(")*ln(abs(").append(b.format()).append("))");
            return result+" + C  (both linear denominators nonzero)";
        }
        // Proportional linear factors, b=k*a: P/(k*a^2).
        AdvancedPolynomialCas.Q k=b1.div(a1);
        AdvancedPolynomialCas.Q scaled1=r1.div(k),scaled0=r0.div(k);
        AdvancedPolynomialCas.Q A=scaled1.div(a1);
        AdvancedPolynomialCas.Q B=scaled0.sub(A.mul(a0));
        StringBuilder result=new StringBuilder(polynomial);
        if(!A.zero())result.append(" + (").append(A.div(a1)).append(")*ln(abs(").append(a.format()).append("))");
        if(!B.zero())result.append(" + (").append(B.neg().div(a1)).append(")/(").append(a.format()).append(")");
        return result+" + C  (repeated linear denominator nonzero)";
    }

    /** Divide exact rational polynomials and integrate if denominator linear.
     * Works for any bounded degree numerator, not just proper fractions. */
    public static String integrateOverLinear(String numerator,String denominator){
        AdvancedPolynomialCas.Poly n=AdvancedPolynomialCas.parse(numerator);
        AdvancedPolynomialCas.Poly d=AdvancedPolynomialCas.parse(denominator);
        if(d.degree()!=1)throw new IllegalArgumentException("Denominator must be nonconstant linear a*x+b");
        AdvancedPolynomialCas.Division parts=n.divide(d);
        AdvancedPolynomialCas.Q coefficient=parts.remainder.coefficient(0).div(d.coefficient(1));
        String polynomial=parts.quotient.antiderivative().format();
        if(coefficient.zero())return polynomial+" + C  [exact rational polynomial integral]";
        return polynomial+" + ("+coefficient+")*ln(abs("+d.format()+")) + C  (denominator nonzero)";
    }
}
