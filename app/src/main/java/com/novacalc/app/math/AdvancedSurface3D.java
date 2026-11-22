package com.novacalc.app.math;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/** Bounded Advanced-only z=f(x,y) sampler for a rotatable wireframe viewport.
 * The same Expression AST is used for graphing; no physical calculator state
 * is changed. Non-real or undefined points are represented as gaps. */
public final class AdvancedSurface3D {
    public static final int MIN_GRID=9, MAX_GRID=65;
    public final String expression;
    public final double minX,maxX,minY,maxY,minZ,maxZ;
    public final int size,validCount,connectedEdges;
    private final double[][] z;
    private final boolean[][] across,down;
    private final MathIODocument compiled;
    private final Expression.Angle angleUnit;
    private final Map<String,Complex> variables;
    private AdvancedSurface3D(String expr,double x0,double x1,double y0,double y1,
                              double z0,double z1,double[][] data,int valid,boolean[][] horizontal,boolean[][] vertical,int edges,
                              MathIODocument ast,Expression.Angle angle,Map<String,Complex> memory){
        expression=expr;minX=x0;maxX=x1;minY=y0;maxY=y1;
        minZ=z0;maxZ=z1;z=data;size=data.length;validCount=valid;
        across=horizontal;down=vertical;connectedEdges=edges;
        compiled=ast;angleUnit=angle;variables=new HashMap<>(memory);
    }
    private static void range(double a,double b){
        if(!Double.isFinite(a)||!Double.isFinite(b)||!Double.isFinite(b-a)||
           !(b>a)||b-a>1e6||b-a<1e-8)
            throw new IllegalArgumentException("Use a finite increasing surface window");
    }
    private static double read(MathIODocument ast,Expression.Angle angle,Map<String,Complex> variables,double x,double y){
        variables.put("x",Complex.real(x));variables.put("y",Complex.real(y));
        try{
            Complex out=MathIOEvaluator.eval(ast,angle,variables,Collections.emptyMap());
            if(out!=null&&out.finite()&&Math.abs(out.im)<=1e-10*Math.max(1,Math.abs(out.re))&&
                    Double.isFinite(out.re)&&Math.abs(out.re)<1e12)return out.re;
        }catch(ArithmeticException|IllegalArgumentException ignored){/* domain gap */}
        return Double.NaN;
    }
    /** Detect unrepresented poles/domain holes between two finite samples.
     * A midpoint evaluation prevents drawing a misleading bridge across
     * 1/x, sqrt, log and many tan poles. This is conservative, not a proof
     * of continuity for arbitrary rapidly oscillating functions. */
    private static boolean continuous(MathIODocument ast,Expression.Angle angle,Map<String,Complex> variables,
                                      double x1,double y1,double a,double x2,double y2,double b){
        if(!Double.isFinite(a)||!Double.isFinite(b))return false;
        double middle=read(ast,angle,variables,x1+(x2-x1)*.5,y1+(y2-y1)*.5);
        if(!Double.isFinite(middle))return false;
        double linear=.5*a+.5*b;
        double allowance=4*Math.abs(a-b)+.05*Math.max(1,Math.max(Math.abs(a),Math.abs(b)));
        return Double.isFinite(linear)&&Math.abs(middle-linear)<=allowance;
    }
    public static AdvancedSurface3D sample(String expression,double x0,double x1,double y0,double y1,
                                            int grid,Expression.Angle angle,Map<String,Complex> memory){
        range(x0,x1);range(y0,y1);
        if(expression==null||expression.trim().isEmpty()||expression.length()>160||expression.contains("=")||
                expression.toLowerCase(Locale.ROOT).contains("random")||
                expression.toLowerCase(Locale.ROOT).contains("ran#")||
                expression.toLowerCase(Locale.ROOT).contains("ranint"))
            throw new IllegalArgumentException("Provide a deterministic z expression (no '='), up to 160 characters");
        if(grid<MIN_GRID||grid>MAX_GRID)throw new IllegalArgumentException("3D grid needs 9 to 65 samples per axis");
        String expr=expression.trim();MathIODocument ast=MathIODocument.parse(expr);
        Map<String,Complex> bindings=new HashMap<>(memory==null?Collections.emptyMap():memory);
        double[][] data=new double[grid][grid];double lo=Double.POSITIVE_INFINITY,hi=Double.NEGATIVE_INFINITY;
        int valid=0;
        for(int row=0;row<grid;row++){
            double y=row==grid-1?y1:y0+(y1-y0)*row/(grid-1.0);
            for(int col=0;col<grid;col++){
                double x=col==grid-1?x1:x0+(x1-x0)*col/(grid-1.0);
                double value=read(ast,angle==null?Expression.Angle.RAD:angle,bindings,x,y);
                data[row][col]=value;
                if(Double.isFinite(value)){valid++;lo=Math.min(lo,value);hi=Math.max(hi,value);}
            }
        }
        if(valid<grid)throw new IllegalArgumentException("Surface has too few real samples in the current X/Y window");
        if(!(hi>lo)){double pad=Math.max(1,Math.abs(lo)*.1);lo-=pad;hi+=pad;}
        boolean[][] horizontal=new boolean[grid][grid-1],vertical=new boolean[grid-1][grid];
        int edges=0;
        Expression.Angle unit=angle==null?Expression.Angle.RAD:angle;
        for(int row=0;row<grid;row++){
            double y=y0+(y1-y0)*row/(grid-1.0);
            for(int col=0;col<grid-1;col++){
                double xa=x0+(x1-x0)*col/(grid-1.0),xb=x0+(x1-x0)*(col+1)/(grid-1.0);
                horizontal[row][col]=continuous(ast,unit,bindings,xa,y,data[row][col],xb,y,data[row][col+1]);
                if(horizontal[row][col])edges++;
            }
        }
        for(int row=0;row<grid-1;row++){
            double ya=y0+(y1-y0)*row/(grid-1.0),yb=y0+(y1-y0)*(row+1)/(grid-1.0);
            for(int col=0;col<grid;col++){
                double x=x0+(x1-x0)*col/(grid-1.0);
                vertical[row][col]=continuous(ast,unit,bindings,x,ya,data[row][col],x,yb,data[row+1][col]);
                if(vertical[row][col])edges++;
            }
        }
        return new AdvancedSurface3D(expr,x0,x1,y0,y1,lo,hi,data,valid,horizontal,vertical,edges,ast,unit,memory);
    }
    /** A live cross-section rather than an interpolated mesh trace.
     * Re-evaluates the original expression with a fixed coordinate, so a
     * changed angle setting or variable snapshot cannot silently affect it. */
    public static final class Section {
        public final String axis;
        public final double fixed;
        private final double[][] pairs;
        Section(String variable,double coordinate,double[][] data){axis=variable;fixed=coordinate;pairs=data;}
        public int size(){return pairs.length;}
        public double at(int row,int column){if(row<0||row>=pairs.length||column<0||column>1)
            throw new IllegalArgumentException("Section table index");return pairs[row][column];}
        public String csv(){StringBuilder out=new StringBuilder(axis+",z\n");
            for(double[] pair:pairs)out.append(pair[0]).append(',').append(pair[1]).append('\n');return out.toString();}
        /** Source column goes in A; surface height z goes in B. */
        public String xyCsv(){StringBuilder out=new StringBuilder("x,y\n");
            for(double[] pair:pairs)out.append(pair[0]).append(',').append(pair[1]).append('\n');return out.toString();}
        public String summary(){return axis+" section at fixed "+(axis.equals("x")?"y":"x")+"="+fixed+
            " | "+pairs.length+" finite values\n"+csv();}
    }
    private Section slice(boolean varyX,double fixed,int samples){
        double fixedLower=varyX?minY:minX,fixedUpper=varyX?maxY:maxX;
        if(!Double.isFinite(fixed)||fixed<fixedLower||fixed>fixedUpper)
            throw new IllegalArgumentException("Fixed coordinate must be inside the sampled surface window");
        if(samples<2||samples>63)throw new IllegalArgumentException("Use 2 to 63 section points");
        double from=varyX?minX:minY,to=varyX?maxX:maxY;
        java.util.ArrayList<double[]> values=new java.util.ArrayList<>();
        Map<String,Complex> memory=new HashMap<>(variables);
        for(int k=0;k<samples;k++){
            double variable=k==samples-1?to:from+(to-from)*k/(samples-1.0);
            double zValue=read(compiled,angleUnit,memory,varyX?variable:fixed,varyX?fixed:variable);
            if(Double.isFinite(zValue))values.add(new double[]{variable,zValue});
        }
        if(values.size()<2)throw new IllegalArgumentException("Section needs at least two real sample points");
        return new Section(varyX?"x":"y",fixed,values.toArray(new double[0][]));
    }
    /** Probe the original AST at a point, not a mesh interpolation. */
    public static final class Probe {
        public final double x,y,z,dzdx,dzdy;
        Probe(double x,double y,double z,double dx,double dy){this.x=x;this.y=y;this.z=z;dzdx=dx;dzdy=dy;}
        public String report(){return String.format(Locale.ROOT,
            "x = %.9g\ny = %.9g\nz = %.9g\n∂z/∂x ≈ %.9g\n∂z/∂y ≈ %.9g\n|∇z| ≈ %.9g\nTangent plane: z ≈ %.9g + (%.9g)(x - %.9g) + (%.9g)(y - %.9g)",
            x,y,z,dzdx,dzdy,Math.hypot(dzdx,dzdy),z,dzdx,x,dzdy,y);}
    }
    private double derivativeAt(double x,double y,boolean varyX,double base){
        double range=varyX?maxX-minX:maxY-minY;
        double step=Math.max(1e-7,range*1e-5);
        Map<String,Complex> bindings=new HashMap<>(variables);
        double left=varyX?read(compiled,angleUnit,bindings,x-step,y):read(compiled,angleUnit,bindings,x,y-step);
        double right=varyX?read(compiled,angleUnit,bindings,x+step,y):read(compiled,angleUnit,bindings,x,y+step);
        if(Double.isFinite(left)&&Double.isFinite(right))return (right-left)/(2*step);
        if(Double.isFinite(right))return (right-base)/step;
        if(Double.isFinite(left))return (base-left)/step;
        return Double.NaN;
    }
    public Probe probe(double x,double y){
        if(!Double.isFinite(x)||!Double.isFinite(y)||x<minX||x>maxX||y<minY||y>maxY)
            throw new IllegalArgumentException("Probe must be inside 3D surface window");
        double value=read(compiled,angleUnit,new HashMap<>(variables),x,y);
        if(!Double.isFinite(value))throw new IllegalArgumentException("Surface is undefined at this coordinate");
        return new Probe(x,y,value,derivativeAt(x,y,true,value),derivativeAt(x,y,false,value));
    }
    /** Evaluates the original AST without finite-difference probes for adaptive rendering. */
    public double heightAt(double x,double y){
        if(!Double.isFinite(x)||!Double.isFinite(y)||x<minX||x>maxX||y<minY||y>maxY)
            throw new IllegalArgumentException("Point outside surface window");
        return read(compiled,angleUnit,new HashMap<>(variables),x,y);
    }
    public Expression.Angle angleUnit(){return angleUnit;}
    public Map<String,Complex> variablesSnapshot(){return Collections.unmodifiableMap(new HashMap<>(variables));}
    public Section sectionAtY(double y,int samples){return slice(true,y,samples);}
    public Section sectionAtX(double x,int samples){return slice(false,x,samples);}
    public double x(int col){if(col<0||col>=size)throw new IllegalArgumentException("X grid index");
        return col==size-1?maxX:minX+(maxX-minX)*col/(size-1.0);}
    public double y(int row){if(row<0||row>=size)throw new IllegalArgumentException("Y grid index");
        return row==size-1?maxY:minY+(maxY-minY)*row/(size-1.0);}
    public double z(int row,int col){if(row<0||row>=size||col<0||col>=size)
        throw new IllegalArgumentException("Surface grid index");return z[row][col];}
    public boolean connected(int row1,int col1,int row2,int col2){
        if(row1<0||row1>=size||row2<0||row2>=size||col1<0||col1>=size||col2<0||col2>=size||
                Math.abs(row1-row2)+Math.abs(col1-col2)!=1)
            throw new IllegalArgumentException("Request two neighboring surface samples");
        if(row1==row2)return across[row1][Math.min(col1,col2)];
        return down[Math.min(row1,row2)][col1];
    }
    public double normalizedHeight(int row,int col){
        double value=z(row,col);return Double.isFinite(value)?Math.max(0,Math.min(1,(value-minZ)/(maxZ-minZ))):Double.NaN;
    }
    public String summary(){return String.format(Locale.ROOT,
        "z = %s\nx: [%.8g, %.8g]  y: [%.8g, %.8g]\nz: [%.8g, %.8g]\n%d/%d finite samples  |  %d/%d connected edges",
        expression,minX,maxX,minY,maxY,minZ,maxZ,validCount,size*size,connectedEdges,2*size*(size-1));}
    public String csv(){StringBuilder out=new StringBuilder("x,y,z\n");
        for(int r=0;r<size;r++)for(int c=0;c<size;c++)if(Double.isFinite(z[r][c]))
            out.append(x(c)).append(',').append(y(r)).append(',').append(z[r][c]).append('\n');
        return out.toString();}
}
