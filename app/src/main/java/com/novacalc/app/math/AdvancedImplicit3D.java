package com.novacalc.app.math;
import java.util.*;

/** Bounded implicit F(x,y,z)=level isosurface via marching tetrahedra.
 * Deterministic sampling; undefined cells remain gaps. This is numerical mesh
 * extraction, not a complete implicit 3D CAS or topologically exact mesher. */
public final class AdvancedImplicit3D {
    public static final class Triangle {
        public final double[] a,b,c;
        Triangle(double[] a,double[] b,double[] c){this.a=a;this.b=b;this.c=c;}
        public double[] normal(){double[] u={b[0]-a[0],b[1]-a[1],b[2]-a[2]},v={c[0]-a[0],c[1]-a[1],c[2]-a[2]};
          double[] n={u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0]};
          double length=Math.hypot(Math.hypot(n[0],n[1]),n[2]);
          return length>1e-15?new double[]{n[0]/length,n[1]/length,n[2]/length}:new double[]{0,0,0};}
    }
    private static final int[][] CUBE_TET={{0,5,1,6},{0,1,2,6},{0,2,3,6},{0,3,7,6},{0,7,4,6},{0,4,5,6}};
    private static final int[][] EDGE={{0,1},{0,2},{0,3},{1,2},{1,3},{2,3}};
    public final String expression;public final double level,x0,x1,y0,y1,z0,z1;
    public final int grid,validSamples;
    private final List<Triangle> triangles;
    private final Expression.Angle angleUnit;
    private final Map<String,Complex> variables;
    private AdvancedImplicit3D(String expr,double level,double x0,double x1,double y0,double y1,
        double z0,double z1,int grid,int valid,List<Triangle> triangles,
        Expression.Angle angle,Map<String,Complex> vars){
        expression=expr;this.level=level;this.x0=x0;this.x1=x1;this.y0=y0;this.y1=y1;this.z0=z0;this.z1=z1;
        this.grid=grid;validSamples=valid;this.triangles=Collections.unmodifiableList(triangles);
        angleUnit=angle;variables=Collections.unmodifiableMap(new HashMap<>(vars));
    }
    public List<Triangle> triangles(){return triangles;}
    public Expression.Angle angleUnit(){return angleUnit;}
    public Map<String,Complex> variablesSnapshot(){return variables;}
    private static void window(double lo,double hi){if(!Double.isFinite(lo)||!Double.isFinite(hi)||hi<=lo||hi-lo>1e4||hi-lo<1e-8)
        throw new IllegalArgumentException("Each 3D interval must be finite and increasing");}
    private static double read(MathIODocument ast,Expression.Angle angle,Map<String,Complex> vars,double x,double y,double z){
      vars.put("x",Complex.real(x));vars.put("y",Complex.real(y));vars.put("z",Complex.real(z));
      try{Complex out=MathIOEvaluator.eval(ast,angle,vars,Collections.emptyMap());
          if(out!=null&&out.finite()&&Math.abs(out.im)<1e-10*Math.max(1,Math.abs(out.re))&&Math.abs(out.re)<1e12)return out.re;
      }catch(RuntimeException ignored){/* domain hole */}
      return Double.NaN;
    }
    private static double[] edge(double[] a,double[] b,double va,double vb){
      double t=va/(va-vb);return new double[]{a[0]+t*(b[0]-a[0]),a[1]+t*(b[1]-a[1]),a[2]+t*(b[2]-a[2])};
    }
    private static void tetra(List<Triangle> result,double[][] pts,double[] values){
      ArrayList<double[]> intersections=new ArrayList<>(4);
      for(int[] pair:EDGE){int i=pair[0],j=pair[1];if((values[i]>0)==(values[j]>0))continue;
        intersections.add(edge(pts[i],pts[j],values[i],values[j]));}
      if(intersections.size()==3)addTriangle(result,intersections.get(0),intersections.get(1),intersections.get(2));
      else if(intersections.size()==4){
        // A four-edge cut is a convex planar quad. Sort around its centroid
        // before splitting; raw tetrahedron edge ordering can self-cross.
        final double[] center={0,0,0};for(double[] p:intersections)for(int i=0;i<3;i++)center[i]+=p[i]/4;
        double[] u=intersections.get(0),v=intersections.get(1),w=intersections.get(2);
        double[] a={v[0]-u[0],v[1]-u[1],v[2]-u[2]},b={w[0]-u[0],w[1]-u[1],w[2]-u[2]};
        double[] normal={a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};
        double length=Math.hypot(Math.hypot(normal[0],normal[1]),normal[2]);
        if(length<1e-12)return;
        for(int i=0;i<3;i++)normal[i]/=length;
        final double[] axisU=a.clone();double axisLength=Math.hypot(Math.hypot(axisU[0],axisU[1]),axisU[2]);
        if(axisLength<1e-12)return;
        for(int i=0;i<3;i++)axisU[i]/=axisLength;
        final double[] axisV={normal[1]*axisU[2]-normal[2]*axisU[1],
            normal[2]*axisU[0]-normal[0]*axisU[2],normal[0]*axisU[1]-normal[1]*axisU[0]};
        intersections.sort((p,q)->Double.compare(phase(p,center,axisU,axisV),phase(q,center,axisU,axisV)));
        addTriangle(result,intersections.get(0),intersections.get(1),intersections.get(2));
        addTriangle(result,intersections.get(0),intersections.get(2),intersections.get(3));
      }
    }
    private static double phase(double[] p,double[] center,double[] u,double[] v){
      double alongU=0,alongV=0;for(int i=0;i<3;i++){
        alongU+=(p[i]-center[i])*u[i];alongV+=(p[i]-center[i])*v[i];}
      return Math.atan2(alongV,alongU);
    }
    private static void addTriangle(List<Triangle> out,double[] a,double[] b,double[] c){
      Triangle triangle=new Triangle(a,b,c);double[] n=triangle.normal();
      if(Math.hypot(Math.hypot(n[0],n[1]),n[2])>0)out.add(triangle);
    }
    public static AdvancedImplicit3D sample(String expr,double iso,double x0,double x1,double y0,double y1,
        double z0,double z1,int grid,Expression.Angle angle,Map<String,Complex> memory){
      window(x0,x1);window(y0,y1);window(z0,z1);
      if(!Double.isFinite(iso)||expr==null||expr.trim().isEmpty()||expr.length()>180||expr.contains("="))
        throw new IllegalArgumentException("Enter F(x,y,z) and a finite level separately");
      if(grid<9||grid>25)throw new IllegalArgumentException("Implicit mesh grid must be 9..25");
      String lower=expr.toLowerCase(Locale.ROOT);
      if(lower.contains("random")||lower.contains("ran#")||lower.contains("ranint"))
        throw new IllegalArgumentException("Implicit surface must be deterministic");
      MathIODocument ast=MathIODocument.parse(expr);
      Map<String,Complex> vars=new HashMap<>(memory==null?Collections.emptyMap():memory);
      Expression.Angle unit=angle==null?Expression.Angle.RAD:angle;
      double[][][] v=new double[grid][grid][grid];int valid=0;
      for(int k=0;k<grid;k++)for(int j=0;j<grid;j++)for(int i=0;i<grid;i++){
        double x=x0+(x1-x0)*i/(grid-1.),y=y0+(y1-y0)*j/(grid-1.),z=z0+(z1-z0)*k/(grid-1.);
        v[k][j][i]=read(ast,unit,vars,x,y,z)-iso;if(Double.isFinite(v[k][j][i]))valid++;
      }
      List<Triangle> triangles=new ArrayList<>();
      for(int k=0;k<grid-1;k++)for(int j=0;j<grid-1;j++)for(int i=0;i<grid-1;i++){
        int[][] offset={{0,0,0},{1,0,0},{1,1,0},{0,1,0},{0,0,1},{1,0,1},{1,1,1},{0,1,1}};
        double[][] coordinates=new double[8][3];double[] levels=new double[8];boolean validCell=true;
        for(int vertex=0;vertex<8;vertex++){
          int a=i+offset[vertex][0],b=j+offset[vertex][1],c=k+offset[vertex][2];
          coordinates[vertex]=new double[]{x0+(x1-x0)*a/(grid-1.),y0+(y1-y0)*b/(grid-1.),z0+(z1-z0)*c/(grid-1.)};
          levels[vertex]=v[c][b][a];if(!Double.isFinite(levels[vertex]))validCell=false;
        }
        if(!validCell)continue;
        for(int[] tetra:CUBE_TET){double[][] pts=new double[4][3];double[] lv=new double[4];
          for(int t=0;t<4;t++){pts[t]=coordinates[tetra[t]];lv[t]=levels[tetra[t]];}
          tetra(triangles,pts,lv);
        }
        if(triangles.size()>30000)throw new IllegalArgumentException("Implicit mesh exceeds 30,000 triangles; reduce grid/window complexity");
      }
      if(triangles.isEmpty())throw new IllegalArgumentException("No iso-surface crosses sampled window; adjust level or bounds");
      return new AdvancedImplicit3D(expr,iso,x0,x1,y0,y1,z0,z1,grid,valid,triangles,unit,memory==null?Collections.emptyMap():memory);
    }
    public String summary(){return String.format(Locale.ROOT,
       "F(x,y,z) = %s = %.8g | grid %d³ | %d valid voxels | %d mesh triangles",
       expression,level,grid,validSamples,triangles.size());}
    public String verticesCsv(){StringBuilder b=new StringBuilder("triangle,vertex,x,y,z\n");
      int n=0;for(Triangle t:triangles){n++;double[][] pts={t.a,t.b,t.c};for(int k=0;k<3;k++){
        b.append(n).append(',').append(k+1);for(double x:pts[k])b.append(',').append(x);b.append('\n');}}
      return b.toString();}
}
