package com.novacalc.app.math;
import java.util.Locale;

/** Midpoint quadrature over an Advanced explicit 3D surface window. This is
 * deliberately a bounded numerical approximation, not a certified integral
 * or adaptive treatment of rapidly oscillating/singular functions. */
public final class AdvancedSurfaceMeasure {
  private AdvancedSurfaceMeasure(){}
  public static final class Result {
    public final double signedVolume,positiveVolume,negativeMagnitude,absoluteVolume;
    public final double approximateSurfaceArea,domainArea,domainCoverage,meanHeight;
    public final int validCells,totalCells,areaCells;
    Result(double signed,double positive,double negative,double absolute,double area,double domain,
           double coverage,double mean,int valid,int total,int areaCells){
      signedVolume=signed;positiveVolume=positive;negativeMagnitude=negative;absoluteVolume=absolute;
      approximateSurfaceArea=area;domainArea=domain;domainCoverage=coverage;meanHeight=mean;
      validCells=valid;totalCells=total;this.areaCells=areaCells;
    }
    public String report(){return String.format(Locale.ROOT,
      "Advanced 3D numerical measurement\nSigned ∫∫ z dxdy ≈ %.9g\nVolume above z=0 ≈ %.9g\n"+
      "Magnitude below z=0 ≈ %.9g\n∫∫ |z| dxdy ≈ %.9g\n"+
      "Surface area ∫∫ sqrt(1+zx²+zy²) dxdy ≈ %.9g\n"+
      "Mean z on sampled valid domain ≈ %.9g\nValid domain: %.4g area units (%.2f%% of window)\n"+
      "%d/%d quadrature cells valid; %d had reliable slope estimates.\n"+
      "Midpoint approximation; undefined and detected-discontinuous cells are omitted. " +
      "Refine the grid and compare values before relying on the estimate.",
      signedVolume,positiveVolume,negativeMagnitude,absoluteVolume,approximateSurfaceArea,
      meanHeight,domainArea,100*domainCoverage,validCells,totalCells,areaCells);
    }
  }
  public static Result integrate(AdvancedSurface3D surface,int subdivisions){
    if(surface==null||subdivisions<8||subdivisions>65)
      throw new IllegalArgumentException("Supply a surface and 8..65 subdivisions per axis");
    int n=subdivisions,total=n*n,valid=0,withArea=0;
    double dx=(surface.maxX-surface.minX)/n,dy=(surface.maxY-surface.minY)/n,cell=dx*dy;
    double signed=0,plus=0,minus=0,absolute=0,area=0;
    for(int row=0;row<n;row++)for(int col=0;col<n;col++){
      double x=surface.minX+(col+.5)*dx,y=surface.minY+(row+.5)*dy;
      try{
        AdvancedSurface3D.Probe p=surface.probe(x,y);
        if(!Double.isFinite(p.z))continue;
        // Reject obvious poles/domain jumps via four corner probes. The
        // corner-vs-center comparison is intentionally conservative.
        double sumCorners=0;boolean good=true;
        for(int sx=-1;sx<=1;sx+=2)for(int sy=-1;sy<=1;sy+=2){
          try{double z=surface.probe(x+sx*dx*.49,y+sy*dy*.49).z;
            if(!Double.isFinite(z))good=false;else sumCorners+=z;
          }catch(RuntimeException invalid){good=false;}
        }
        if(!good)continue;
        double approxAverage=sumCorners/4;
        double allowance=8*Math.max(1,Math.max(Math.abs(p.z),Math.abs(approxAverage)));
        if(Math.abs(p.z-approxAverage)>allowance)continue;
        valid++;signed+=p.z*cell;plus+=Math.max(p.z,0)*cell;
        minus+=Math.max(-p.z,0)*cell;absolute+=Math.abs(p.z)*cell;
        if(Double.isFinite(p.dzdx)&&Double.isFinite(p.dzdy)&&
            Math.abs(p.dzdx)<1e9&&Math.abs(p.dzdy)<1e9){
          area+=Math.hypot(1,Math.hypot(p.dzdx,p.dzdy))*cell;withArea++;
        }
      }catch(RuntimeException ignored){/* skip undefined cell */}
    }
    if(valid==0)throw new IllegalArgumentException("No valid cells for surface quadrature");
    double covered=valid*cell;
    return new Result(signed,plus,minus,absolute,area,covered,valid/(double)total,
      signed/covered,valid,total,withArea);
  }
}
