package com.novacalc.app.math;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Advanced-only 2D contours of an existing explicit 3D surface. Marching
 * squares uses a cell-center asymptotic choice in saddle cells and refuses
 * to cross cells with undefined corners or disconnected sample edges. */
public final class AdvancedSurfaceContours {
  private AdvancedSurfaceContours() {}
  public static final class Segment {
    public final double level,x1,y1,x2,y2;
    Segment(double z,double ax,double ay,double bx,double by){level=z;x1=ax;y1=ay;x2=bx;y2=by;}
    public double length(){return Math.hypot(x2-x1,y2-y1);}
  }
  public static final class Map {
    public final double minX,maxX,minY,maxY;
    public final double[] levels;
    public final List<Segment> segments;
    Map(AdvancedSurface3D source,double[] heights,List<Segment> lines){minX=source.minX;maxX=source.maxX;
      minY=source.minY;maxY=source.maxY;levels=heights.clone();segments=Collections.unmodifiableList(lines);}
    public String report(){double length=0;for(Segment s:segments)length+=s.length();
      return String.format(Locale.ROOT,"Surface contours: %d level(s), %d line segments\n"+
        "Level values: %s\nTotal sampled contour length ≈ %.8g\n"+
        "Boundaries are piecewise-linear approximations on the current surface mesh; " +
        "domain gaps are not bridged and saddle topology is estimated.",
        levels.length,segments.size(),java.util.Arrays.toString(levels),length);
    }
    public String csv(){StringBuilder b=new StringBuilder("level,x1,y1,x2,y2\n");for(Segment s:segments)
      b.append(s.level).append(',').append(s.x1).append(',').append(s.y1).append(',')
       .append(s.x2).append(',').append(s.y2).append('\n');return b.toString();}
  }
  private static double[] cross(double[] a,double[] b,double va,double vb,double h){
    double t=(h-va)/(vb-va);if(!Double.isFinite(t))throw new IllegalArgumentException("Invalid contour crossing");
    t=Math.max(0,Math.min(1,t));return new double[]{a[0]+t*(b[0]-a[0]),a[1]+t*(b[1]-a[1])};
  }
  private static void connect(List<Segment> results,double level,double[][] points,int a,int b,double eps){
    if(points[a]==null||points[b]==null)return;
    double length=Math.hypot(points[a][0]-points[b][0],points[a][1]-points[b][1]);
    if(length>eps)results.add(new Segment(level,points[a][0],points[a][1],points[b][0],points[b][1]));
  }
  public static Map generate(AdvancedSurface3D source,double... levels){
    if(source==null||levels==null||levels.length<1||levels.length>8)
      throw new IllegalArgumentException("Supply one to eight contour heights");
    double[] sorted=levels.clone();java.util.Arrays.sort(sorted);
    for(int i=0;i<sorted.length;i++)if(!Double.isFinite(sorted[i])||
      (i>0&&sorted[i]-sorted[i-1]<1e-10*Math.max(1,Math.abs(sorted[i]))))
      throw new IllegalArgumentException("Contour heights must be finite and distinct");
    ArrayList<Segment> segments=new ArrayList<>();double eps=1e-10*Math.max(source.maxX-source.minX,source.maxY-source.minY);
    for(double height:sorted)for(int row=0;row<source.size-1;row++)for(int col=0;col<source.size-1;col++){
      // Clockwise corners: bottom left, bottom right, top right, top left.
      double[] z={source.z(row,col),source.z(row,col+1),source.z(row+1,col+1),source.z(row+1,col)};
      boolean okay=true;for(double value:z)if(!Double.isFinite(value))okay=false;
      if(!okay||!source.connected(row,col,row,col+1)||
         !source.connected(row,col+1,row+1,col+1)||
         !source.connected(row+1,col,row+1,col+1)||
         !source.connected(row,col,row+1,col))continue;
      double xl=source.x(col),xr=source.x(col+1),yb=source.y(row),yt=source.y(row+1);
      double[][] corners={{xl,yb},{xr,yb},{xr,yt},{xl,yt}};
      double[][] crossings=new double[4][];int count=0;
      for(int k=0;k<4;k++){int nxt=(k+1)%4;
        if((z[k]>height)!=(z[nxt]>height)){
          crossings[k]=cross(corners[k],corners[nxt],z[k],z[nxt],height);count++;
        }
      }
      if(count==2){int first=-1,second=-1;
        for(int k=0;k<4;k++)if(crossings[k]!=null){if(first<0)first=k;else second=k;}
        connect(segments,height,crossings,first,second,eps);
      }else if(count==4){
        // The center sign selects which diagonal pair of same-sign corners
        // belongs to the connected region; no arbitrary diagonal bridge.
        boolean c0=z[0]>height;boolean center=(z[0]+z[1]+z[2]+z[3])*.25>height;
        if(center==c0){connect(segments,height,crossings,0,1,eps);
          connect(segments,height,crossings,2,3,eps);
        }else{connect(segments,height,crossings,0,3,eps);
          connect(segments,height,crossings,1,2,eps);}
      }
      if(segments.size()>65000)throw new IllegalArgumentException("Contour output exceeds mobile safety cap");
    }
    return new Map(source,sorted,segments);
  }
  public static double[] parseLevels(String input){
    if(input==null||input.trim().isEmpty()||input.length()>160)
      throw new IllegalArgumentException("Provide 1..8 numeric contour levels");
    String[] fields=input.trim().split("[,;\\s]+",-1);
    if(fields.length<1||fields.length>8)throw new IllegalArgumentException("Provide 1..8 contour levels");
    double[] heights=new double[fields.length];
    for(int i=0;i<fields.length;i++){
      try{heights[i]=Double.parseDouble(fields[i]);}
      catch(NumberFormatException e){throw new IllegalArgumentException("Invalid contour level: "+fields[i]);}
      if(!Double.isFinite(heights[i]))throw new IllegalArgumentException("Contour levels must be finite");
    }return heights;
  }
  public static Map automatic(AdvancedSurface3D source,int levels){
    if(source==null||levels<2||levels>8)throw new IllegalArgumentException("Use 2 to 8 contour levels");
    double[] z=new double[levels];for(int i=0;i<levels;i++)z[i]=source.minZ+
      (source.maxZ-source.minZ)*(i+1)/(levels+1.0);
    return generate(source,z);
  }
}
