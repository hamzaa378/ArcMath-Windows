package com.novacalc.app.math;

import java.util.Arrays;

/** Calculator-style statistics data editor, with the ES/CW row limits and weighted results. */
public final class StatisticsTable {
    public static final String[] REGRESSIONS={"LINEAR","QUADRATIC","LOG","EXP","ABX","POWER","INVERSE"};
    public final boolean cw,paired,frequency;
    private final Double[][] cells;
    private final boolean hardwareDefaults;
    private int row,col;
    public StatisticsTable(boolean cw,boolean paired,boolean frequency){
        this(cw,paired,frequency,false);
    }
    public StatisticsTable(boolean cw,boolean paired,boolean frequency,boolean hardwareDefaults){
        this.cw=cw;this.paired=paired;this.frequency=frequency;this.hardwareDefaults=hardwareDefaults;
        cells=new Double[maxRows(cw,paired,frequency)][columns()];
    }
    public static int maxRows(boolean cw,boolean paired,boolean frequency){
        if(cw)return paired?(frequency?53:80):(frequency?80:160);
        return paired?(frequency?26:40):(frequency?40:80);
    }
    public int rows(){return cells.length;}
    public int columns(){return 1+(paired?1:0)+(frequency?1:0);}
    public String heading(int col){if(col<0||col>=columns())throw new IndexOutOfBoundsException();
        return col==0?"x":paired&&col==1?"y":"Freq";
    }
    public int row(){return row;}
    public int col(){return col;}
    public void select(int r,int c){row=Math.max(0,Math.min(rows()-1,r));col=Math.max(0,Math.min(columns()-1,c));}
    public void move(String direction){
        if(direction.equals("UP"))select(row-1,col);
        else if(direction.equals("DOWN"))select(row+1,col);
        else if(direction.equals("LEFT"))select(row,col-1);
        else if(direction.equals("RIGHT"))select(row,col+1);
    }
    public void advance(){select(row+1,col);}
    public void set(int r,int c,double v){
        checkCell(r,c);if(!Double.isFinite(v))throw new IllegalArgumentException("Finite value required");
        if(c==columns()-1&&frequency){if(v<0||v!=Math.rint(v)||v>1000000)throw new IllegalArgumentException("Freq must be a whole number from 0 to 1000000");}
        if(hardwareDefaults){
            if(cells[r][0]==null)cells[r][0]=0.0;
            if(paired&&cells[r][1]==null)cells[r][1]=0.0;
        }
        cells[r][c]=v;
    }
    public void clear(int r,int c){checkCell(r,c);cells[r][c]=null;}
    public void insertRow(){for(int i=rows()-1;i>row;i--)cells[i]=cells[i-1];cells[row]=new Double[columns()];}
    public void deleteRow(){for(int i=row;i<rows()-1;i++)cells[i]=cells[i+1];cells[rows()-1]=new Double[columns()];}
    /** CW Sort preserves complete (x,y,Freq) observation rows. Empty rows remain last. */
    public void sortBy(int column,boolean ascending){
        if(column<0||column>=columns())throw new IllegalArgumentException("Invalid STAT sort column");
        Arrays.sort(cells,(a,b)->{
            if(a[0]==null&&b[0]!=null)return 1;
            if(b[0]==null&&a[0]!=null)return -1;
            Double av=a[column],bv=b[column];
            if(frequency&&column==columns()-1){if(av==null&&a[0]!=null)av=1.0;
                if(bv==null&&b[0]!=null)bv=1.0;}
            if(av==null&&bv==null)return 0;
            if(av==null)return 1;
            if(bv==null)return -1;
            return ascending?Double.compare(av,bv):Double.compare(bv,av);
        });
        select(0,column);
    }
    public Double value(int r,int c){checkCell(r,c);return cells[r][c];}
    public String text(int r,int c){Double d=value(r,c);if(d==null)return frequency&&c==columns()-1&&(!hardwareDefaults||cells[r][0]!=null)?"1":"";
        if(d==Math.rint(d)&&Math.abs(d)<1e12)return Long.toString(d.longValue());return Double.toString(d);}
    private void checkCell(int r,int c){if(r<0||r>=rows()||c<0||c>=columns())throw new IndexOutOfBoundsException("STAT cell");}
    private static final class Data {
        final double[] x,y,w;final int length;final double n;
        Data(double[] x,double[] y,double[] w,int length,double n){this.x=x;this.y=y;this.w=w;this.length=length;this.n=n;}
    }
    private Data data(){
        double[] x=new double[rows()],y=new double[rows()],w=new double[rows()];int len=0;double total=0;
        for(int r=0;r<rows();r++){
            Double xv=cells[r][0],yv=paired?cells[r][1]:null,fv=frequency?cells[r][columns()-1]:null;
            if(xv==null&&yv==null&&fv==null)continue;
            if(xv==null||(paired&&yv==null))throw new IllegalArgumentException("STAT row "+(r+1)+": enter both x and y");
            x[len]=xv;y[len]=paired?yv:0;w[len]=fv==null?1:fv;
            total+=w[len];len++;
        }
        if(total<=0)throw new IllegalArgumentException("Enter at least one observation with Freq > 0");
        return new Data(Arrays.copyOf(x,len),Arrays.copyOf(y,len),Arrays.copyOf(w,len),len,total);
    }
    /** Weighted order statistics operate on compressed integer frequencies, never expanded arrays. */
    private static final class OrderStats {
        final double[] sortedValues;final long[] counts;final long n;
        OrderStats(Data data){
            double[][] pairs=new double[data.length][2];int used=0;long total=0;
            for(int i=0;i<data.length;i++)if(data.w[i]>0){
                pairs[used][0]=data.x[i];pairs[used][1]=data.w[i];total+=(long)data.w[i];used++;
            }
            Arrays.sort(pairs,0,used,(a,b)->Double.compare(a[0],b[0]));
            sortedValues=new double[used];counts=new long[used];
            for(int i=0;i<used;i++){sortedValues[i]=pairs[i][0];counts[i]=(long)pairs[i][1];}
            n=total;
        }
        double at(long index){
            if(index<0||index>=n)throw new IllegalArgumentException("STAT rank out of range");
            long cursor=0;
            for(int i=0;i<counts.length;i++){cursor+=counts[i];if(index<cursor)return sortedValues[i];}
            throw new IllegalStateException("STAT frequency ranks inconsistent");
        }
        double median(long first,long length){
            if(length<1)throw new IllegalArgumentException("No STAT observations");
            long middle=first+(length-1)/2;
            return length%2==1?at(middle):at(middle)/2.0+at(middle+1)/2.0;
        }
    }
    public static final class Summary {
        public final double n,sumX,sumX2,sumX3,sumX4,meanX,popSdX,sampleSdX,popVarX,sampleVarX,minX,maxX;
        public final double sumY,sumY2,sumXY,sumX2Y,meanY,popSdY,sampleSdY,popVarY,sampleVarY,minY,maxY,r;
        public final double q1,median,q3;
        Summary(double n,double sx,double sx2,double sx3,double sx4,double mx,double vx,double min,double max,
                double sy,double sy2,double sxy,double sx2y,double my,double vy,double minY,double maxY,
                double r,double q1,double med,double q3){
            this.n=n;sumX=sx;sumX2=sx2;sumX3=sx3;sumX4=sx4;
            meanX=mx;popVarX=vx/n;sampleVarX=n>1?vx/(n-1):Double.NaN;
            popSdX=Math.sqrt(popVarX);sampleSdX=Math.sqrt(sampleVarX);minX=min;maxX=max;
            sumY=sy;sumY2=sy2;sumXY=sxy;sumX2Y=sx2y;meanY=my;
            popVarY=vy/n;sampleVarY=n>1?vy/(n-1):Double.NaN;
            popSdY=Math.sqrt(popVarY);sampleSdY=Math.sqrt(sampleVarY);this.minY=minY;this.maxY=maxY;
            this.r=r;this.q1=q1;median=med;this.q3=q3;
        }
    }
    public Summary summary(){
        Data d=data();double sx=0,sy=0,sx2=0,sx3=0,sx4=0,sy2=0,sxy=0,sx2y=0;
        double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
        double minY=Double.POSITIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
        for(int i=0;i<d.length;i++){
            double w=d.w[i],x=d.x[i],y=d.y[i];sx+=w*x;sy+=w*y;
            sx2+=w*x*x;sx3+=w*x*x*x;sx4+=w*x*x*x*x;
            sy2+=w*y*y;sxy+=w*x*y;sx2y+=w*x*x*y;
            if(w>0){min=Math.min(min,x);max=Math.max(max,x);
                if(paired){minY=Math.min(minY,y);maxY=Math.max(maxY,y);}}
        }
        double mx=sx/d.n,my=sy/d.n,varX=0,varY=0,cov=0;
        for(int i=0;i<d.length;i++){
            double dx=d.x[i]-mx,dy=d.y[i]-my,w=d.w[i];
            varX+=w*dx*dx;varY+=w*dy*dy;cov+=w*dx*dy;
        }
        double rr=varX>0&&varY>0?cov/Math.sqrt(varX*varY):Double.NaN;
        double q1=Double.NaN,med=Double.NaN,q3=Double.NaN;
        if(!paired){
            OrderStats ranked=new OrderStats(d);
            med=ranked.median(0,ranked.n);
            long lower=ranked.n/2;
            q1=lower==0?med:ranked.median(0,lower);
            q3=lower==0?med:ranked.median((ranked.n+1)/2,lower);
        }
        return new Summary(d.n,sx,sx2,sx3,sx4,mx,varX,min,max,
                sy,sy2,sxy,sx2y,my,varY,minY,maxY,rr,q1,med,q3);
    }
    private record RegressionFit(double[] coefficients, QuadraticFit quadratic) {}
    /** Keep the well-conditioned fit for predictions; expanded coefficients are for display. */
    private record QuadraticFit(double center,double scale,double offset,double a,double b,double c){
        double value(double x){
            double u=(x-center)/scale;
            return offset+Math.fma(Math.fma(c,u,b),u,a);
        }
        double[] coefficients(){
            double u=-center/scale;
            return new double[]{offset+Math.fma(Math.fma(c,u,b),u,a),Math.fma(2*c,u,b)/scale,(c/scale)/scale};
        }
        double[] roots(double y){
            double constant=a+(offset-y);
            double shape=Math.max(Math.abs(b),Math.abs(c));
            double rounding=16*Math.ulp(Math.max(shape,Math.max(Math.abs(a),Math.abs(offset))));
            if(Math.abs(c)<=rounding){
                if(Math.abs(b)<=rounding)throw new IllegalArgumentException("Cannot invert constant fit");
                return new double[]{toX(-constant/b)};
            }
            double magnitude=Math.max(Math.abs(constant),shape);
            double qa=c/magnitude,qb=b/magnitude,qc=constant/magnitude;
            double square=qb*qb,cross=4*qa*qc;
            double delta=Math.fma(qb,qb,-cross);
            // An exactly repeated root may round to a small signed residual.
            double uncertainty=32*Math.ulp(Math.max(square,Math.abs(cross)));
            if(delta < -uncertainty)throw new IllegalArgumentException("No real estimated x for this y");
            if(Math.abs(delta)<=uncertainty)return new double[]{toX(-qb/(2*qa))};
            double q=-0.5*(qb+Math.copySign(Math.sqrt(delta),qb));
            double x1=toX(q/qa), x2=toX(qc/q);
            if(x1==x2)return new double[]{x1};
            return new double[]{Math.min(x1,x2),Math.max(x1,x2)};
        }
        private double toX(double u){
            double x=Math.fma(u,scale,center);
            if(!Double.isFinite(x))throw new IllegalArgumentException("Regression estimate undefined");
            return x;
        }
    }
    public double[] regression(String type){return regressionFit(type).coefficients();}
    private RegressionFit regressionFit(String type){
        if(!paired)throw new IllegalArgumentException("2-variable STAT required");
        Data d=data();int k=type.equals("QUADRATIC")?3:2;
        if(d.length<k)throw new IllegalArgumentException("Insufficient independent data rows");
        double[] xx=new double[d.length],yy=new double[d.length];
        for(int i=0;i<d.length;i++){
            double x=d.x[i],y=d.y[i];
            if(type.equals("LOG")||type.equals("POWER")){
                if(x<=0)throw new IllegalArgumentException("x must be positive");x=Math.log(x);
            }
            if(type.equals("INVERSE")){
                if(x==0)throw new IllegalArgumentException("x must be nonzero");x=1/x;
            }
            if(type.equals("EXP")||type.equals("ABX")||type.equals("POWER")){
                if(y<=0)throw new IllegalArgumentException("y must be positive");y=Math.log(y);
            }
            xx[i]=x;yy[i]=y;
        }
        double cx=0,cy=0;
        for(int i=0;i<d.length;i++){cx+=d.w[i]*xx[i];cy+=d.w[i]*yy[i];}
        cx/=d.n;cy/=d.n;
        double scale=0;
        for(int i=0;i<d.length;i++)if(d.w[i]>0)scale=Math.max(scale,Math.abs(xx[i]-cx));
        if(!(scale>0)||!Double.isFinite(scale))throw new IllegalArgumentException("Regression coefficients are not unique");
        double sxx=0,syy=0,sxy=0;
        for(int i=0;i<d.length;i++){
            if(d.w[i]==0)continue;
            double u=(xx[i]-cx)/scale,v=yy[i]-cy;
            sxx+=d.w[i]*u*u;syy+=d.w[i]*v*v;sxy+=d.w[i]*u*v;
        }
        if(k==3){
            double[][] a=new double[3][3];double[] b=new double[3];
            for(int i=0;i<d.length;i++){
                if(d.w[i]==0)continue;
                double u=(xx[i]-cx)/scale;double[] row={1,u,u*u};
                for(int j=0;j<3;j++){
                    b[j]+=d.w[i]*row[j]*(yy[i]-cy);
                    for(int l=0;l<3;l++)a[j][l]+=d.w[i]*row[j]*row[l];
                }
            }
            EquationMath.Solution solved=EquationMath.solve(a,b);
            if(solved.type!=EquationMath.Solution.Type.UNIQUE)throw new IllegalArgumentException("Regression coefficients are not unique");
            double[] z=solved.values;
            QuadraticFit fit=new QuadraticFit(cx,scale,cy,z[0],z[1],z[2]);
            return new RegressionFit(fit.coefficients(),fit);
        }
        double slope=(sxy/sxx)/scale,intercept=Math.fma(-slope,cx,cy);
        if(type.equals("EXP")||type.equals("ABX")||type.equals("POWER"))intercept=Math.exp(intercept);
        if(type.equals("ABX"))slope=Math.exp(slope);
        double r=syy>0?(sxy/Math.sqrt(sxx))/Math.sqrt(syy):Double.NaN;
        if(!Double.isNaN(r))r=Math.max(-1,Math.min(1,r));
        return new RegressionFit(new double[]{intercept,slope,r},null);
    }
    /** Predicted y for the selected Casio regression family. */
    public double estimateY(String type,double x){
        RegressionFit fit=regressionFit(type);
        double[] p=fit.coefficients();double a=p[0],b=p[1];
        double y;
        switch(type){
            case "QUADRATIC":y=fit.quadratic().value(x);break;
            case "LOG":if(x<=0)throw new IllegalArgumentException("x must be positive");y=a+b*Math.log(x);break;
            case "EXP":y=a*Math.exp(b*x);break;
            case "ABX":y=a*Math.pow(b,x);break;
            case "POWER":if(x<=0)throw new IllegalArgumentException("x must be positive");y=a*Math.pow(x,b);break;
            case "INVERSE":if(x==0)throw new IllegalArgumentException("x cannot be zero");y=a+b/x;break;
            default:y=a+b*x;break;
        }
        if(!Double.isFinite(y))throw new IllegalArgumentException("Regression prediction undefined");
        return y;
    }
    /** Estimated x values: quadratic regression may have two distinct real roots. */
    public double[] estimateX(String type,double y){
        RegressionFit fit=regressionFit(type);
        double[] p=fit.coefficients();double a=p[0],b=p[1];
        double x;
        switch(type){
            case "QUADRATIC":return fit.quadratic().roots(y);
            case "LOG":if(b==0)throw new IllegalArgumentException("Cannot invert constant fit");x=Math.exp((y-a)/b);break;
            case "EXP":if(b==0||y/a<=0)throw new IllegalArgumentException("No real regression estimate");x=Math.log(y/a)/b;break;
            case "ABX":if(b<=0||b==1||y/a<=0)throw new IllegalArgumentException("No real regression estimate");x=Math.log(y/a)/Math.log(b);break;
            case "POWER":if(b==0||y/a<0)throw new IllegalArgumentException("No real regression estimate");x=Math.pow(y/a,1/b);break;
            case "INVERSE":if(y==a)throw new IllegalArgumentException("Cannot invert at asymptote");x=b/(y-a);break;
            default:if(b==0)throw new IllegalArgumentException("Cannot invert constant fit");x=(y-a)/b;break;
        }
        if(!Double.isFinite(x))throw new IllegalArgumentException("Regression estimate undefined");
        return new double[]{x};
    }

}
