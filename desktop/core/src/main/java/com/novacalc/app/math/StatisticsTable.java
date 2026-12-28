package com.novacalc.app.math;

import java.util.Arrays;
import java.math.BigDecimal;
import java.math.MathContext;

/** Calculator-style statistics data editor, with the ES/CW row limits and weighted results. */
public final class StatisticsTable {
    public static final String[] REGRESSIONS={"LINEAR","QUADRATIC","LOG","EXP","ABX","POWER","INVERSE"};
    public final boolean cw,paired,frequency;
    private final BigDecimal[][] cells;
    private static final MathContext STAT_CONTEXT = MathContext.DECIMAL128;
    private final boolean hardwareDefaults;
    private int row,col;
    public StatisticsTable(boolean cw,boolean paired,boolean frequency){
        this(cw,paired,frequency,false);
    }
    public StatisticsTable(boolean cw,boolean paired,boolean frequency,boolean hardwareDefaults){
        this.cw=cw;this.paired=paired;this.frequency=frequency;this.hardwareDefaults=hardwareDefaults;
        cells=new BigDecimal[maxRows(cw,paired,frequency)][columns()];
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
        if(!Double.isFinite(v))throw new IllegalArgumentException("Finite value required");
        setDecimal(r,c,BigDecimal.valueOf(v));
    }
    /** Keep the original physical decimal value even when the display shows six digits. */
    public void setDecimal(int r,int c,BigDecimal v){
        checkCell(r,c);if(v==null||!Double.isFinite(v.doubleValue()))throw new IllegalArgumentException("Finite value required");
        if(c==columns()-1&&frequency){
            if(v.signum()<0||v.stripTrailingZeros().scale()>0||v.compareTo(BigDecimal.valueOf(1000000))>0)
                throw new IllegalArgumentException("Freq must be a whole number from 0 to 1000000");
        }
        if(hardwareDefaults){
            if(cells[r][0]==null)cells[r][0]=BigDecimal.ZERO;
            if(paired&&cells[r][1]==null)cells[r][1]=BigDecimal.ZERO;
        }
        cells[r][c]=v;
    }
    public void clear(int r,int c){checkCell(r,c);cells[r][c]=null;}
    public void insertRow(){for(int i=rows()-1;i>row;i--)cells[i]=cells[i-1];cells[row]=new BigDecimal[columns()];}
    public void deleteRow(){for(int i=row;i<rows()-1;i++)cells[i]=cells[i+1];cells[rows()-1]=new BigDecimal[columns()];}
    /** CW Sort preserves complete (x,y,Freq) observation rows. Empty rows remain last. */
    public void sortBy(int column,boolean ascending){
        if(column<0||column>=columns())throw new IllegalArgumentException("Invalid STAT sort column");
        Arrays.sort(cells,(a,b)->{
            if(a[0]==null&&b[0]!=null)return 1;
            if(b[0]==null&&a[0]!=null)return -1;
            BigDecimal av=a[column],bv=b[column];
            if(frequency&&column==columns()-1){if(av==null&&a[0]!=null)av=BigDecimal.ONE;
                if(bv==null&&b[0]!=null)bv=BigDecimal.ONE;}
            if(av==null&&bv==null)return 0;
            if(av==null)return 1;
            if(bv==null)return -1;
            return ascending?av.compareTo(bv):bv.compareTo(av);
        });
        select(0,column);
    }
    public BigDecimal decimalValue(int r,int c){checkCell(r,c);return cells[r][c];}
    public Double value(int r,int c){BigDecimal d=decimalValue(r,c);return d==null?null:d.doubleValue();}
    public String text(int r,int c){BigDecimal d=decimalValue(r,c);if(d==null)return frequency&&c==columns()-1&&(!hardwareDefaults||cells[r][0]!=null)?"1":"";
        BigDecimal compact=d.stripTrailingZeros();
        return compact.scale()<=0&&compact.precision()-compact.scale()<12?compact.toPlainString():compact.toString();}
    private void checkCell(int r,int c){if(r<0||r>=rows()||c<0||c>=columns())throw new IndexOutOfBoundsException("STAT cell");}
    private static final class Data {
        final double[] x,y,w; final BigDecimal[] dx,dy;final int length;final double n;
        Data(double[] x,double[] y,double[] w,BigDecimal[] dx,BigDecimal[] dy,int length,double n){this.x=x;this.y=y;this.w=w;this.dx=dx;this.dy=dy;this.length=length;this.n=n;}
    }
    private Data data(){
        double[] x=new double[rows()],y=new double[rows()],w=new double[rows()];BigDecimal[] dx=new BigDecimal[rows()],dy=new BigDecimal[rows()];int len=0;double total=0;
        for(int r=0;r<rows();r++){
            BigDecimal xv=cells[r][0],yv=paired?cells[r][1]:null,fv=frequency?cells[r][columns()-1]:null;
            if(xv==null&&yv==null&&fv==null)continue;
            if(xv==null||(paired&&yv==null))throw new IllegalArgumentException("STAT row "+(r+1)+": enter both x and y");
            dx[len]=xv;dy[len]=paired?yv:BigDecimal.ZERO; x[len]=dx[len].doubleValue();y[len]=dy[len].doubleValue();w[len]=fv==null?1:fv.doubleValue();
            if(w[len]==0)continue;
            total+=w[len];len++;
        }
        if(total<=0)throw new IllegalArgumentException("Enter at least one observation with Freq > 0");
        return new Data(Arrays.copyOf(x,len),Arrays.copyOf(y,len),Arrays.copyOf(w,len),Arrays.copyOf(dx,len),Arrays.copyOf(dy,len),len,total);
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
    // Exact sums first, then one rounded division, so large offsets and opposing
    // terms cannot erase small variance or a small residual sum.
    private record Moments(BigDecimal n,BigDecimal sx,BigDecimal sy,BigDecimal sx2,
                           BigDecimal sy2,BigDecimal sxy,BigDecimal sx3,BigDecimal sx4,BigDecimal sx2y) {
        BigDecimal meanX(){return sx.divide(n,STAT_CONTEXT);}
        BigDecimal meanY(){return sy.divide(n,STAT_CONTEXT);}
        BigDecimal centeredX(){return n.multiply(sx2).subtract(sx.multiply(sx));}
        BigDecimal centeredY(){return n.multiply(sy2).subtract(sy.multiply(sy));}
        BigDecimal centeredXY(){return n.multiply(sxy).subtract(sx.multiply(sy));}
        double correlation(){
            BigDecimal x=centeredX(),y=centeredY();
            if(x.signum()<=0||y.signum()<=0)return Double.NaN;
            return Math.max(-1,Math.min(1,centeredXY().divide(x.multiply(y).sqrt(STAT_CONTEXT),STAT_CONTEXT).doubleValue()));
        }
    }
    private static Moments moments(Data d){
        BigDecimal sx=BigDecimal.ZERO,sy=sx,sx2=sx,sy2=sx,sxy=sx,sx3=sx,sx4=sx,sx2y=sx;
        for(int i=0;i<d.length;i++){
            BigDecimal w=BigDecimal.valueOf((long)d.w[i]),x=d.dx[i],y=d.dy[i];
            BigDecimal xx=x.multiply(x),wx=w.multiply(x),wy=w.multiply(y);
            sx=sx.add(wx);sy=sy.add(wy);sx2=sx2.add(w.multiply(xx));sy2=sy2.add(wy.multiply(y));
            sxy=sxy.add(wx.multiply(y));sx3=sx3.add(wx.multiply(xx));sx4=sx4.add(w.multiply(xx).multiply(xx));sx2y=sx2y.add(wy.multiply(xx));
        }
        return new Moments(BigDecimal.valueOf((long)d.n),sx,sy,sx2,sy2,sxy,sx3,sx4,sx2y);
    }
    public Summary summary(){
        Data d=data();Moments m=moments(d);
        double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
        double minY=Double.POSITIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
        for(int i=0;i<d.length;i++){
            min=Math.min(min,d.x[i]);max=Math.max(max,d.x[i]);
            if(paired){minY=Math.min(minY,d.y[i]);maxY=Math.max(maxY,d.y[i]);}
        }
        double mx=m.meanX().doubleValue(),my=m.meanY().doubleValue();
        double varX=m.centeredX().divide(m.n(),STAT_CONTEXT).doubleValue(),varY=m.centeredY().divide(m.n(),STAT_CONTEXT).doubleValue();
        double rr=m.correlation();
        double q1=Double.NaN,med=Double.NaN,q3=Double.NaN;
        if(!paired){
            OrderStats ranked=new OrderStats(d);
            med=ranked.median(0,ranked.n);
            long lower=ranked.n/2;
            q1=lower==0?med:ranked.median(0,lower);
            q3=lower==0?med:ranked.median((ranked.n+1)/2,lower);
        }
        return new Summary(d.n,m.sx().doubleValue(),m.sx2().doubleValue(),m.sx3().doubleValue(),m.sx4().doubleValue(),mx,varX,min,max,
                m.sy().doubleValue(),m.sy2().doubleValue(),m.sxy().doubleValue(),m.sx2y().doubleValue(),my,varY,minY,maxY,rr,q1,med,q3);
    }
    /** Physical statistical tokens keep internal decimal precision, independent
     * of the rounded result list and the legacy double-only Summary API. */
    public boolean physicalPrecision(){return hardwareDefaults;}
    public java.util.Map<String,BigDecimal> decimalStatistics(){
        Data d=data();Moments m=moments(d);
        java.util.Map<String,BigDecimal> out=new java.util.LinkedHashMap<>();
        out.put("n",m.n());out.put("sumX",m.sx());out.put("sumX2",m.sx2());
        out.put("sumX3",m.sx3());out.put("sumX4",m.sx4());out.put("meanX",m.meanX());
        BigDecimal vx=m.centeredX().divide(m.n().pow(2),STAT_CONTEXT);
        out.put("sigma2X",vx);out.put("sigmaX",vx.sqrt(STAT_CONTEXT));
        if(m.n().compareTo(BigDecimal.ONE)>0){
            BigDecimal sample=m.centeredX().divide(m.n().multiply(m.n().subtract(BigDecimal.ONE)),STAT_CONTEXT);
            out.put("s2X",sample);out.put("sx",sample.sqrt(STAT_CONTEXT));
        }
        BigDecimal minX=d.dx[0],maxX=d.dx[0],minY=d.dy[0],maxY=d.dy[0];
        for(int i=1;i<d.length;i++){
            minX=minX.min(d.dx[i]);maxX=maxX.max(d.dx[i]);minY=minY.min(d.dy[i]);maxY=maxY.max(d.dy[i]);
        }
        out.put("minX",minX);out.put("maxX",maxX);
        if(paired){
            out.put("sumY",m.sy());out.put("sumY2",m.sy2());out.put("sumXY",m.sxy());out.put("sumX2Y",m.sx2y());
            out.put("meanY",m.meanY());BigDecimal vy=m.centeredY().divide(m.n().pow(2),STAT_CONTEXT);
            out.put("sigma2Y",vy);out.put("sigmaY",vy.sqrt(STAT_CONTEXT));
            if(m.n().compareTo(BigDecimal.ONE)>0){
                BigDecimal sample=m.centeredY().divide(m.n().multiply(m.n().subtract(BigDecimal.ONE)),STAT_CONTEXT);
                out.put("s2Y",sample);out.put("sy",sample.sqrt(STAT_CONTEXT));
            }
            out.put("minY",minY);out.put("maxY",maxY);
        }else if(cw){
            Integer[] order=new Integer[d.length];for(int i=0;i<order.length;i++)order[i]=i;
            Arrays.sort(order,(a,b)->d.dx[a].compareTo(d.dx[b]));
            long n=m.n().longValueExact(),half=n/2;
            BigDecimal med=weightedDecimalMedian(d,order,0,n);
            out.put("Q1",half==0?med:weightedDecimalMedian(d,order,0,half));
            out.put("Med",med);out.put("Q3",half==0?med:weightedDecimalMedian(d,order,(n+1)/2,half));
        }
        return java.util.Collections.unmodifiableMap(out);
    }
    private static BigDecimal weightedDecimalRank(Data d,Integer[] order,long rank){
        long pos=0;
        for(int i:order){pos+=(long)d.w[i];if(rank<pos)return d.dx[i];}
        throw new IllegalArgumentException("STAT rank out of range");
    }
    private static BigDecimal weightedDecimalMedian(Data d,Integer[] order,long start,long length){
        long rank=start+(length-1)/2;BigDecimal a=weightedDecimalRank(d,order,rank);
        return length%2==1?a:a.add(weightedDecimalRank(d,order,rank+1)).divide(BigDecimal.valueOf(2));
    }
    public java.util.Map<String,BigDecimal> decimalRegression(String type){
        if(!hardwareDefaults)throw new IllegalStateException("Physical statistics only");
        var fit=physicalFit(type);java.util.Map<String,BigDecimal> out=new java.util.LinkedHashMap<>();
        String[] name={"regA","regB",type.equals("QUADRATIC")?"regC":"regR"};
        for(int i=0;i<name.length;i++){
            BigDecimal value=fit.coefficientDecimal(i);
            if(value!=null)out.put(name[i],value);
        }
        return java.util.Collections.unmodifiableMap(out);
    }
    private record RegressionFit(double[] coefficients, QuadraticFit quadratic, LinearFit linear) {}
    private record LinearFit(Moments m){
        BigDecimal numerator(){return m.centeredXY();}
        BigDecimal denominator(){return m.centeredX();}
        BigDecimal slope(){return numerator().divide(denominator(),STAT_CONTEXT);}
        BigDecimal intercept(){return m.sy().multiply(denominator()).subtract(numerator().multiply(m.sx()))
            .divide(m.n().multiply(denominator()),STAT_CONTEXT);}
        double y(double x){
            // (Σy·D + N·(n·x−Σx))/(n·D), exact until final division.
            BigDecimal delta=m.n().multiply(BigDecimal.valueOf(x)).subtract(m.sx());
            return m.sy().multiply(denominator()).add(numerator().multiply(delta))
                .divide(m.n().multiply(denominator()),STAT_CONTEXT).doubleValue();
        }
        double x(double y){
            BigDecimal num=numerator();
            if(num.signum()==0)throw new IllegalArgumentException("Cannot invert constant fit");
            BigDecimal delta=m.n().multiply(BigDecimal.valueOf(y)).subtract(m.sy());
            return m.sx().multiply(num).add(denominator().multiply(delta))
                .divide(m.n().multiply(num),STAT_CONTEXT).doubleValue();
        }
    }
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
    private PhysicalStatisticsRegression physicalFit(String type){
        if(!paired)throw new IllegalArgumentException("2-variable STAT required");
        Data d=data();return new PhysicalStatisticsRegression(type,d.dx,d.dy,d.w);
    }
    public double[] regression(String type){return hardwareDefaults?physicalFit(type).coefficients():regressionFit(type).coefficients();}
    public BigDecimal estimateYDecimal(String type,BigDecimal x){return hardwareDefaults?physicalFit(type).estimateY(x):BigDecimal.valueOf(estimateY(type,x.doubleValue()));}
    public BigDecimal[] estimateXDecimal(String type,BigDecimal y){
        if(hardwareDefaults)return physicalFit(type).estimateX(y);
        return Arrays.stream(estimateX(type,y.doubleValue())).mapToObj(BigDecimal::valueOf).toArray(BigDecimal[]::new);
    }
    public BigDecimal normalizedDecimal(BigDecimal x){
        Moments m=moments(data());BigDecimal spread=m.centeredX();
        if(spread.signum()<=0)throw new IllegalArgumentException("Population SD must be nonzero");
        return m.n().multiply(x).subtract(m.sx()).divide(spread.sqrt(STAT_CONTEXT),STAT_CONTEXT);
    }
    private RegressionFit regressionFit(String type){
        if(!paired)throw new IllegalArgumentException("2-variable STAT required");
        Data d=data();int k=type.equals("QUADRATIC")?3:2;
        if(d.length<k)throw new IllegalArgumentException("Insufficient independent data rows");
        if(type.equals("LINEAR")){
            Moments m=moments(d);BigDecimal xx=m.centeredX();
            if(xx.signum()==0)throw new IllegalArgumentException("Regression coefficients are not unique");
            LinearFit fit=new LinearFit(m);
            return new RegressionFit(new double[]{fit.intercept().doubleValue(),fit.slope().doubleValue(),m.correlation()},null,fit);
        }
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
            return new RegressionFit(fit.coefficients(),fit,null);
        }
        double slope=(sxy/sxx)/scale,intercept=Math.fma(-slope,cx,cy);
        if(type.equals("EXP")||type.equals("ABX")||type.equals("POWER"))intercept=Math.exp(intercept);
        if(type.equals("ABX"))slope=Math.exp(slope);
        double r=syy>0?(sxy/Math.sqrt(sxx))/Math.sqrt(syy):Double.NaN;
        if(!Double.isNaN(r))r=Math.max(-1,Math.min(1,r));
        return new RegressionFit(new double[]{intercept,slope,r},null,null);
    }
    /** Predicted y for the selected Casio regression family. */
    public double estimateY(String type,double x){
        if(hardwareDefaults)return estimateYDecimal(type,BigDecimal.valueOf(x)).doubleValue();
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
            default:y=fit.linear()!=null?fit.linear().y(x):Math.fma(b,x,a);break;
        }
        if(!Double.isFinite(y))throw new IllegalArgumentException("Regression prediction undefined");
        return y;
    }
    /** Estimated x values: quadratic regression may have two distinct real roots. */
    public double[] estimateX(String type,double y){
        if(hardwareDefaults)return Arrays.stream(estimateXDecimal(type,BigDecimal.valueOf(y))).mapToDouble(BigDecimal::doubleValue).toArray();
        RegressionFit fit=regressionFit(type);
        double[] p=fit.coefficients();double a=p[0],b=p[1];
        double x;
        switch(type){
            case "QUADRATIC":return fit.quadratic().roots(y);
            case "LOG":if(b==0)throw new IllegalArgumentException("Cannot invert constant fit");x=Math.exp((y-a)/b);break;
            case "EXP":if(b==0||y/a<=0)throw new IllegalArgumentException("No real regression estimate");x=Math.log(y/a)/b;break;
            case "ABX":if(b<=0||b==1||y/a<=0)throw new IllegalArgumentException("No real regression estimate");x=Math.log(y/a)/Math.log(b);break;
            case "POWER":if(b==0||y/a<=0)throw new IllegalArgumentException("No real regression estimate");x=Math.pow(y/a,1/b);break;
            case "INVERSE":if(b==0||y==a)throw new IllegalArgumentException("Cannot invert at asymptote");x=b/(y-a);break;
            default:if(b==0)throw new IllegalArgumentException("Cannot invert constant fit");x=fit.linear()!=null?fit.linear().x(y):(y-a)/b;break;
        }
        if(!Double.isFinite(x))throw new IllegalArgumentException("Regression estimate undefined");
        return new double[]{x};
    }

}
