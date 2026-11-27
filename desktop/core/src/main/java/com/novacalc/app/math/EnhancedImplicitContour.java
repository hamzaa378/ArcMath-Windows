package com.novacalc.app.math;

import java.util.ArrayList;

/** Marching-squares zero contour. Bounded, deterministic, skips undefined cells. */
public final class EnhancedImplicitContour {
    public interface ScalarField { double evaluate(double x,double y); }
    public static final class Result {
        public final double[] x,y;
        public final boolean[] connect;
        Result(double[] x,double[] y,boolean[] connected){this.x=x;this.y=y;this.connect=connected;}
        public int segmentCount(){return x.length/2;}
    }
    private EnhancedImplicitContour(){}
    private static void appendSegment(ArrayList<Double> xs,ArrayList<Double> ys,
                                      double x0,double y0,double x1,double y1){
        double d=Math.hypot(x1-x0,y1-y0);
        if(!Double.isFinite(d)||d<=1e-13)return;
        xs.add(x0);xs.add(x1);ys.add(y0);ys.add(y1);
    }
    public static Result sample(ScalarField field,double x0,double x1,double y0,double y1,int grid){
        if(field==null||grid<12||grid>90||!Double.isFinite(x0+x1+y0+y1)||
                !(x1>x0)||!(y1>y0))throw new IllegalArgumentException("Invalid contour window/grid");
        double[][] z=new double[grid+1][grid+1];
        for(int j=0;j<=grid;j++)for(int i=0;i<=grid;i++)
            z[j][i]=field.evaluate(x0+(x1-x0)*i/grid,y0+(y1-y0)*j/grid);
        ArrayList<Double> xs=new ArrayList<>(),ys=new ArrayList<>();
        for(int j=0;j<grid;j++)for(int i=0;i<grid;i++){
            double[] xx={x0+(x1-x0)*i/grid,x0+(x1-x0)*(i+1)/grid,
                    x0+(x1-x0)*(i+1)/grid,x0+(x1-x0)*i/grid};
            double[] yy={y0+(y1-y0)*j/grid,y0+(y1-y0)*j/grid,
                    y0+(y1-y0)*(j+1)/grid,y0+(y1-y0)*(j+1)/grid};
            double[] v={z[j][i],z[j][i+1],z[j+1][i+1],z[j+1][i]};
            boolean finite=true;for(double a:v)if(!Double.isFinite(a))finite=false;
            if(!finite)continue;
            double[] ix=new double[4],iy=new double[4];boolean[] crossing=new boolean[4];
            int count=0;
            for(int e=0;e<4;e++){
                int k=(e+1)%4;
                // A zero is assigned to the non-negative side consistently;
                // zero plateaus must not create four phantom segments.
                if((v[e]<0)==(v[k]<0))continue;
                double denominator=v[e]-v[k];
                if(denominator==0)continue;
                double t=v[e]/denominator;
                if(!Double.isFinite(t)||t<0||t>1)continue;
                ix[e]=xx[e]+t*(xx[k]-xx[e]);
                iy[e]=yy[e]+t*(yy[k]-yy[e]);
                crossing[e]=true;count++;
            }
            if(count==2){
                int first=-1;
                for(int e=0;e<4;e++)if(crossing[e]){
                    if(first<0)first=e;
                    else appendSegment(xs,ys,ix[first],iy[first],ix[e],iy[e]);
                }
            }else if(count==4){
                // Asymptotic/topological disambiguation: four crossings belong
                // to two separate branches. Pick the pairing from the bilinear
                // center sign, instead of blindly matching crossing order.
                double center=(v[0]+v[1]+v[2]+v[3])*.25;
                if(center==0){
                    double determinant=v[0]*v[2]-v[1]*v[3];
                    center=determinant==0?v[0]:determinant;
                }
                if((v[0]<0)!=(center<0)){
                    appendSegment(xs,ys,ix[3],iy[3],ix[0],iy[0]);
                    appendSegment(xs,ys,ix[1],iy[1],ix[2],iy[2]);
                }else{
                    appendSegment(xs,ys,ix[0],iy[0],ix[1],iy[1]);
                    appendSegment(xs,ys,ix[2],iy[2],ix[3],iy[3]);
                }
            }
        }
        double[] xa=new double[xs.size()],ya=new double[ys.size()];boolean[] connected=new boolean[xa.length];
        for(int i=0;i<xa.length;i++){
            xa[i]=xs.get(i);ya[i]=ys.get(i);connected[i]=i%2==1;
        }
        return new Result(xa,ya,connected);
    }
}
