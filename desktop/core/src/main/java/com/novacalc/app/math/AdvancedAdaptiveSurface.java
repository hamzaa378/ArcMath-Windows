package com.novacalc.app.math;

import java.util.*;

/** Bounded adaptive tessellation for the existing z=f(x,y) engine.
 * Refines high-curvature/domain-edge cells, and rejects cells that may join
 * across undefined samples. This is a numerical preview, not a topology proof. */
public final class AdvancedAdaptiveSurface {
    public static final class Triangle {
        public final double ax,ay,az,bx,by,bz,cx,cy,cz;
        Triangle(double[] a,double[] b,double[] c){ax=a[0];ay=a[1];az=a[2];
            bx=b[0];by=b[1];bz=b[2];cx=c[0];cy=c[1];cz=c[2];}
    }
    private static final int GRID=64,BASE=8,MAX_DEPTH=3,MAX_VERTICES=6000,MAX_TRIANGLES=9000;
    private final AdvancedSurface3D surface;
    private final Map<Long,double[]> cache=new HashMap<>();
    private final ArrayList<Triangle> triangles=new ArrayList<>();
    private final double tolerance;
    private final int refinementDepth;
    private int rejected;
    private AdvancedAdaptiveSurface(AdvancedSurface3D base,double tolerance,int depth){
        this.surface=base;this.tolerance=tolerance;this.refinementDepth=depth;
    }
    private double[] sample(int i,int j){
        long key=((long)i<<32)|(j&0xffffffffL);
        double[] value=cache.get(key);if(value!=null)return value;
        if(cache.size()>MAX_VERTICES)throw new IllegalArgumentException("Adaptive sampling budget exceeded");
        double x=surface.minX+(surface.maxX-surface.minX)*i/GRID;
        double y=surface.minY+(surface.maxY-surface.minY)*j/GRID;
        value=new double[]{x,y,surface.heightAt(x,y)};cache.put(key,value);return value;
    }
    private static boolean valid(double[] p){return Double.isFinite(p[2]);}
    private static double error(double[] point,double a,double b){
        return valid(point)?Math.abs(point[2]-(a+b)*.5):Double.POSITIVE_INFINITY;
    }
    private void add(double[] a,double[] b,double[] c){
        if(!valid(a)||!valid(b)||!valid(c))return;
        if(triangles.size()>=MAX_TRIANGLES)throw new IllegalArgumentException("Adaptive face budget exceeded");
        triangles.add(new Triangle(a,b,c));
    }
    private void cell(int x,int y,int step,int depth){
        double[] a=sample(x,y),b=sample(x+step,y),c=sample(x+step,y+step),d=sample(x,y+step);
        int h=step/2;
        double[] ab=sample(x+h,y),bc=sample(x+step,y+h),cd=sample(x+h,y+step),da=sample(x,y+h),mid=sample(x+h,y+h);
        int count=(valid(a)?1:0)+(valid(b)?1:0)+(valid(c)?1:0)+(valid(d)?1:0)+
            (valid(ab)?1:0)+(valid(bc)?1:0)+(valid(cd)?1:0)+(valid(da)?1:0)+(valid(mid)?1:0);
        if(count==0){rejected++;return;}
        double scale=Math.max(1e-8,surface.maxZ-surface.minZ);
        double deviation=Double.POSITIVE_INFINITY;
        if(count==9){
            deviation=Math.max(Math.max(error(ab,a[2],b[2]),error(bc,b[2],c[2])),
                Math.max(error(cd,c[2],d[2]),error(da,d[2],a[2])));
            deviation=Math.max(deviation,Math.abs(mid[2]-(a[2]+b[2]+c[2]+d[2])*.25));
        }
        boolean refine=depth<refinementDepth&&(depth==0||count!=9||deviation>tolerance*scale);
        if(refine){
            cell(x,y,h,depth+1);cell(x+h,y,h,depth+1);
            cell(x,y+h,h,depth+1);cell(x+h,y+h,h,depth+1);return;
        }
        if(count!=9||deviation>Math.max(tolerance*10*scale,0.15*scale)){
            rejected++;return;
        }
        add(a,b,mid);add(b,c,mid);add(c,d,mid);add(d,a,mid);
    }
    public static AdvancedAdaptiveSurface build(AdvancedSurface3D base,double tolerance){
        return build(base,tolerance,MAX_DEPTH);
    }
    /** Explicit bounded quality: depth 0 fast-preview, 1 balanced, 3 detailed.
     * A lower depth reduces peak CPU/memory cost on inexpensive phones while
     * retaining the same discontinuity rejection rules. */
    public static AdvancedAdaptiveSurface build(AdvancedSurface3D base,double tolerance,int maxDepth){
        if(base==null||!Double.isFinite(tolerance)||tolerance<.003||tolerance>.15||
            maxDepth<0||maxDepth>MAX_DEPTH)
            throw new IllegalArgumentException("Tolerance .003–.15 and refinement depth 0–3 required");
        AdvancedAdaptiveSurface result=new AdvancedAdaptiveSurface(base,tolerance,maxDepth);
        for(int y=0;y<BASE;y++)for(int x=0;x<BASE;x++)result.cell(x*8,y*8,8,0);
        if(result.triangles.isEmpty())throw new IllegalArgumentException("No valid adaptive faces in current window");
        return result;
    }
    public List<Triangle> triangles(){return Collections.unmodifiableList(triangles);}
    public int sampledPoints(){return cache.size();}
    public int rejectedCells(){return rejected;}
    public int refinementDepth(){return refinementDepth;}
    public String report(){return "Adaptive 3D: "+triangles.size()+" triangles, "+sampledPoints()+
        " vertices sampled, "+rejected+" skipped domain/unstable cells (depth "+refinementDepth+", tolerance "+tolerance+")";}
}
