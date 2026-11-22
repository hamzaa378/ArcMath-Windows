package com.novacalc.app.math;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Small offline interactive geometry construction. Geometric objects reference
 * point IDs: moving a point updates dependent segments/circles immediately.
 * Coordinates are cartesian and all mutators validate before committing. */
public final class AdvancedGeometryScene {
    public static final int MAX_POINTS=40,MAX_SEGMENTS=48,MAX_CIRCLES=24;
    public static final class Point {
        public final String id;public final double x,y;
        Point(String id,double x,double y){this.id=id;this.x=x;this.y=y;}
    }
    public static final class Segment {
        public final String start,end;
        Segment(String a,String b){start=a;end=b;}
    }
    public static final class Circle {
        public final String center;public final double radius;
        Circle(String id,double r){center=id;radius=r;}
    }
    private static final class Construction {
        final String name,kind;final String[] sources;
        Construction(String target,String kind,String[] sources){this.name=target;this.kind=kind;this.sources=sources;}
    }
    private final ArrayList<Construction> constructions=new ArrayList<>();
    private final ArrayList<Point> points=new ArrayList<>();
    private final ArrayList<Segment> segments=new ArrayList<>();
    private final ArrayList<Circle> circles=new ArrayList<>();
    private static void finite(double...values){for(double v:values)if(!Double.isFinite(v)||Math.abs(v)>1e8)
        throw new IllegalArgumentException("Geometry coordinates must be finite and within ±100 million");}
    private static String id(String s){if(s==null||!s.matches("[A-Za-z][A-Za-z0-9_]{0,11}"))
        throw new IllegalArgumentException("Point name: letter followed by up to 11 letters/digits/_");return s;}
    public boolean isEditablePoint(String name){point(name);return !isDerived(name);}
    public List<Point> points(){return Collections.unmodifiableList(points);}
    public List<Segment> segments(){return Collections.unmodifiableList(segments);}
    public List<Circle> circles(){return Collections.unmodifiableList(circles);}
    public Point point(String name){for(Point p:points)if(p.id.equals(name))return p;throw new IllegalArgumentException("Unknown point: "+name);}
    private boolean isDerived(String name){for(Construction c:constructions)if(c.name.equals(name))return true;return false;}
    private void rawPoint(String name,double x,double y){for(int i=0;i<points.size();i++)if(points.get(i).id.equals(name)){
        points.set(i,new Point(name,x,y));return;}
        if(points.size()>=MAX_POINTS)throw new IllegalArgumentException("Maximum 40 points");points.add(new Point(name,x,y));}
    public void putPoint(String name,double x,double y){
        id(name);finite(x,y);
        if(isDerived(name))throw new IllegalArgumentException("Derived point "+name+" follows its parents; move the parents instead");
        ArrayList<Point> backup=new ArrayList<>(points);
        try{rawPoint(name,x,y);recalculateConstructions();}
        catch(RuntimeException ex){points.clear();points.addAll(backup);throw ex;}
    }
    private Point constructed(Construction rule){
        if(rule.kind.equals("MID"))return midpoint(rule.sources[0],rule.sources[1],rule.name);
        if(rule.kind.equals("CENT"))return centroid(rule.sources[0],rule.sources[1],rule.sources[2],rule.name);
        if(rule.kind.equals("INTER"))return lineIntersection(rule.sources[0],rule.sources[1],rule.sources[2],rule.sources[3],rule.name);
        if(rule.kind.equals("MOVE"))return translate(rule.sources[0],
            Double.parseDouble(rule.sources[1]),Double.parseDouble(rule.sources[2]),rule.name);
        if(rule.kind.equals("ROTATE"))return rotate(rule.sources[0],rule.sources[1],
            Double.parseDouble(rule.sources[2]),rule.name);
        if(rule.kind.equals("ON")){
            Point a=point(rule.sources[0]),b=point(rule.sources[1]);
            double t=Double.parseDouble(rule.sources[2]);finite(t);
            if(t<0||t>1)throw new IllegalArgumentException("Segment parameter must be between 0 and 1");
            double x=a.x+(b.x-a.x)*t,y=a.y+(b.y-a.y)*t;finite(x,y);
            return new Point(rule.name,x,y);
        }
        if(rule.kind.equals("FOOT")||rule.kind.equals("REFLECT")){
            Point p=point(rule.sources[0]),a=point(rule.sources[1]),b=point(rule.sources[2]);
            double dx=b.x-a.x,dy=b.y-a.y,denominator=dx*dx+dy*dy;
            if(denominator<=1e-24)throw new IllegalArgumentException("Line endpoints are coincident");
            double t=((p.x-a.x)*dx+(p.y-a.y)*dy)/denominator;
            double fx=a.x+t*dx,fy=a.y+t*dy;
            double x=rule.kind.equals("REFLECT")?2*fx-p.x:fx;
            double y=rule.kind.equals("REFLECT")?2*fy-p.y:fy;finite(x,y);
            return new Point(rule.name,x,y);
        }
        if(rule.kind.equals("ONC")){
            Point center=point(rule.sources[0]),through=point(rule.sources[1]);
            double radius=distance(center.id,through.id),degrees=Double.parseDouble(rule.sources[2]);finite(degrees);
            if(radius<=1e-12)throw new IllegalArgumentException("Circle must have nonzero radius");
            double radians=Math.toRadians(degrees);
            double nx=center.x+radius*Math.cos(radians),ny=center.y+radius*Math.sin(radians);finite(nx,ny);
            return new Point(rule.name,nx,ny);
        }
        if(rule.kind.equals("PAR")||rule.kind.equals("PERP")){
            Point origin=point(rule.sources[0]),a=point(rule.sources[1]),b=point(rule.sources[2]);
            double factor=Double.parseDouble(rule.sources[3]);finite(factor);
            double dx=(b.x-a.x)*factor,dy=(b.y-a.y)*factor;
            if(Math.hypot(dx,dy)<1e-12)throw new IllegalArgumentException("Reference segment is degenerate");
            double nx=origin.x+(rule.kind.equals("PAR")?dx:-dy);
            double ny=origin.y+(rule.kind.equals("PAR")?dy:dx);finite(nx,ny);
            return new Point(rule.name,nx,ny);
        }
        if(rule.kind.equals("CLINT"))return circleLineIntersection(rule.sources[0],rule.sources[1],
            rule.sources[2],Double.parseDouble(rule.sources[3]),Integer.parseInt(rule.sources[4]),rule.name);
        if(rule.kind.equals("CCINT"))return circleCircleIntersection(rule.sources[0],rule.sources[1],
            Double.parseDouble(rule.sources[2]),Double.parseDouble(rule.sources[3]),
            Integer.parseInt(rule.sources[4]),rule.name);
        throw new IllegalArgumentException("Unknown construction rule");
    }
    private void recalculateConstructions(){for(Construction rule:constructions){
        Point p=constructed(rule);rawPoint(rule.name,p.x,p.y);
    }}
    private void defineDerived(String name,String kind,String...sources){
        id(name);if(points.size()>=MAX_POINTS&&!isDerived(name))throw new IllegalArgumentException("Maximum points");
        if(isDerived(name))throw new IllegalArgumentException("Derived point already exists: "+name);
        for(Point p:points)if(p.id.equals(name))throw new IllegalArgumentException("Point name already in use: "+name);
        for(String source:sources)point(source);
        Construction c=new Construction(name,kind,sources.clone());
        Point p=constructed(c);constructions.add(c);rawPoint(name,p.x,p.y);
    }
    public void constructMidpoint(String a,String b,String result){defineDerived(result,"MID",a,b);}
    public void constructCentroid(String a,String b,String c,String result){defineDerived(result,"CENT",a,b,c);}
    public void constructIntersection(String a,String b,String c,String d,String result){defineDerived(result,"INTER",a,b,c,d);}
    private void defineParameterized(String name,String kind,int referenceCount,String...sources){
        id(name);
        if(points.size()>=MAX_POINTS)throw new IllegalArgumentException("Maximum 40 points");
        for(Point p:points)if(p.id.equals(name))throw new IllegalArgumentException("Point name already in use");
        for(int i=0;i<referenceCount;i++)point(sources[i]);
        Construction rule=new Construction(name,kind,sources.clone());
        Point computed=constructed(rule);constructions.add(rule);rawPoint(name,computed.x,computed.y);
    }
    public void constructTranslation(String source,double dx,double dy,String name){
        finite(dx,dy);defineParameterized(name,"MOVE",1,source,Double.toString(dx),Double.toString(dy));}
    public void constructRotation(String source,String center,double degrees,String name){
        finite(degrees);defineParameterized(name,"ROTATE",2,source,center,Double.toString(degrees));}
    public void constructOnSegment(String a,String b,double fraction,String name){
        finite(fraction);defineParameterized(name,"ON",2,a,b,Double.toString(fraction));}
    public void constructPerpendicularFoot(String point,String a,String b,String name){
        defineParameterized(name,"FOOT",3,point,a,b);}
    public void constructReflection(String point,String a,String b,String name){
        defineParameterized(name,"REFLECT",3,point,a,b);}
    /** Line/circle intersections are indexed by branch (-1 or +1) and are
     * dependent on all parent points. Tangency returns the same point for both
     * branches; disjoint and degenerate configurations reject atomically. */
    public Point circleLineIntersection(String center,String lineA,String lineB,double radius,int branch,String result){
        finite(radius);if(radius<=0||Math.abs(branch)!=1)throw new IllegalArgumentException("Positive radius and branch ±1 required");
        Point p=point(center),a=point(lineA),b=point(lineB);
        double vx=b.x-a.x,vy=b.y-a.y,den=vx*vx+vy*vy;
        if(den<=1e-24)throw new IllegalArgumentException("Line endpoints coincide");
        double t=((p.x-a.x)*vx+(p.y-a.y)*vy)/den;
        double footX=a.x+t*vx,footY=a.y+t*vy;
        double distance=Math.hypot(footX-p.x,footY-p.y);
        double slack=radius*radius-distance*distance;
        if(slack<-1e-11*Math.max(1,radius*radius))throw new IllegalArgumentException("Line does not meet circle");
        double shift=Math.sqrt(Math.max(0,slack)/den);
        double x=footX+branch*shift*vx,y=footY+branch*shift*vy;finite(x,y);
        return new Point(id(result),x,y);
    }
    public Point circleCircleIntersection(String centerA,String centerB,double radiusA,double radiusB,
                                          int branch,String result){
        finite(radiusA,radiusB);
        if(radiusA<=0||radiusB<=0||Math.abs(branch)!=1)
            throw new IllegalArgumentException("Two positive radii and branch ±1 required");
        Point p=point(centerA),q=point(centerB);
        double dx=q.x-p.x,dy=q.y-p.y,d=Math.hypot(dx,dy);
        if(d<=1e-12)throw new IllegalArgumentException("Concentric circles have no unique intersection");
        double tol=1e-11*Math.max(1,Math.max(d,Math.max(radiusA,radiusB)));
        if(d>radiusA+radiusB+tol||d+Math.min(radiusA,radiusB)+tol<Math.max(radiusA,radiusB))
            throw new IllegalArgumentException("Circles do not meet");
        double along=(radiusA*radiusA-radiusB*radiusB+d*d)/(2*d);
        double height2=radiusA*radiusA-along*along;
        if(height2<-tol*Math.max(1,radiusA))throw new IllegalArgumentException("Circles do not meet");
        double height=Math.sqrt(Math.max(0,height2));
        double x=p.x+along*dx/d-branch*height*dy/d;
        double y=p.y+along*dy/d+branch*height*dx/d;finite(x,y);
        return new Point(id(result),x,y);
    }
    public void constructCircleLineIntersection(String center,String a,String b,double radius,
                                                int branch,String result){
        finite(radius);defineParameterized(result,"CLINT",3,center,a,b,Double.toString(radius),Integer.toString(branch));
    }
    public void constructCircleCircleIntersection(String centerA,String centerB,double radiusA,
                                                  double radiusB,int branch,String result){
        finite(radiusA,radiusB);defineParameterized(result,"CCINT",2,centerA,centerB,
            Double.toString(radiusA),Double.toString(radiusB),Integer.toString(branch));
    }
    /** Radius follows a second moving point; direction is a fixed angle. */
    public void constructOnCircle(String center,String through,double angleDegrees,String name){
        finite(angleDegrees);defineParameterized(name,"ONC",2,center,through,Double.toString(angleDegrees));
    }
    /** Construct a vector parallel or perpendicular to a moving segment. */
    public void constructVectorConstraint(String origin,String a,String b,double factor,boolean perpendicular,String name){
        finite(factor);defineParameterized(name,perpendicular?"PERP":"PAR",3,origin,a,b,Double.toString(factor));
    }
    public int derivedCount(){return constructions.size();}
    public void addSegment(String a,String b){point(a);point(b);
        if(a.equals(b))throw new IllegalArgumentException("Segment endpoints must differ");
        if(segments.size()>=MAX_SEGMENTS)throw new IllegalArgumentException("Maximum 48 segments");
        segments.add(new Segment(a,b));}
    public void addCircle(String center,double radius){point(center);finite(radius);
        if(radius<=0)throw new IllegalArgumentException("Circle radius must be positive");
        if(circles.size()>=MAX_CIRCLES)throw new IllegalArgumentException("Maximum 24 circles");
        circles.add(new Circle(center,radius));}
    public void removePoint(String name){point(name);
        java.util.HashSet<String> deleted=new java.util.HashSet<>();deleted.add(name);
        boolean changed=true;while(changed){changed=false;
            for(Construction rule:constructions)if(!deleted.contains(rule.name))
                for(String source:rule.sources)if(deleted.contains(source)){
                    deleted.add(rule.name);changed=true;break;
                }
        }
        points.removeIf(p->deleted.contains(p.id));
        constructions.removeIf(c->deleted.contains(c.name));
        segments.removeIf(s->deleted.contains(s.start)||deleted.contains(s.end));
        circles.removeIf(c->deleted.contains(c.center));
    }
    public double distance(String a,String b){Point p=point(a),q=point(b);return Math.hypot(p.x-q.x,p.y-q.y);}
    public Point midpoint(String a,String b,String name){Point p=point(a),q=point(b);finite((p.x+q.x)/2,(p.y+q.y)/2);
        return new Point(id(name),(p.x+q.x)/2,(p.y+q.y)/2);}
    public double slope(String a,String b){Point p=point(a),q=point(b);double dx=q.x-p.x;
        if(dx==0)throw new ArithmeticException("Vertical line: slope is undefined");return (q.y-p.y)/dx;}
    public double angle(String a,String vertex,String b){Point p=point(a),v=point(vertex),q=point(b);
        double ax=p.x-v.x,ay=p.y-v.y,bx=q.x-v.x,by=q.y-v.y;
        double norm=Math.hypot(ax,ay)*Math.hypot(bx,by);
        if(norm==0)throw new IllegalArgumentException("Angle needs three distinct-position points");
        return Math.toDegrees(Math.atan2(Math.abs(ax*by-ay*bx),ax*bx+ay*by));}
    public double triangleArea(String a,String b,String c){Point p=point(a),q=point(b),r=point(c);
        return Math.abs((q.x-p.x)*(r.y-p.y)-(q.y-p.y)*(r.x-p.x))/2;}
    public Point centroid(String a,String b,String c,String name){Point p=point(a),q=point(b),r=point(c);
        return new Point(id(name),(p.x+q.x+r.x)/3,(p.y+q.y+r.y)/3);}
    public Point lineIntersection(String a,String b,String c,String d,String name){Point p=point(a),q=point(b),r=point(c),s=point(d);
        double ux=q.x-p.x,uy=q.y-p.y,vx=s.x-r.x,vy=s.y-r.y;
        double determinant=ux*vy-uy*vx;
        double scale=Math.hypot(ux,uy)*Math.hypot(vx,vy);
        if(scale==0)throw new IllegalArgumentException("Lines must use distinct-position points");
        if(Math.abs(determinant)<=1e-12*scale)throw new IllegalArgumentException("Lines are parallel or coincident");
        double t=((r.x-p.x)*vy-(r.y-p.y)*vx)/determinant;
        double x=p.x+t*ux,y=p.y+t*uy;finite(x,y);return new Point(id(name),x,y);}
    public Point rotate(String source,String center,double degrees,String name){Point p=point(source),c=point(center);
        finite(degrees);double angle=Math.toRadians(degrees),cos=Math.cos(angle),sin=Math.sin(angle);
        double x=p.x-c.x,y=p.y-c.y;double nx=c.x+x*cos-y*sin,ny=c.y+x*sin+y*cos;
        finite(nx,ny);return new Point(id(name),nx,ny);}
    public Point translate(String source,double dx,double dy,String name){Point p=point(source);finite(dx,dy,p.x+dx,p.y+dy);
        return new Point(id(name),p.x+dx,p.y+dy);}
    /** Append independent point; caller explicitly chooses whether to commit a derived construction. */
    public void addConstructed(Point point){putPoint(point.id,point.x,point.y);}
    public String report(){StringBuilder b=new StringBuilder("GEOMETRY • "+points.size()+" points, "+segments.size()+" segments, "+circles.size()+" circles");
        for(Point p:points)b.append(String.format(Locale.US,"\n%s = (%.8g, %.8g)",p.id,p.x,p.y));
        for(Segment s:segments)b.append("\nSegment ").append(s.start).append("–").append(s.end);
        for(Circle c:circles)b.append("\nCircle ").append(c.center).append(" r=").append(c.radius);
        for(Construction c:constructions)b.append("\nDerived ").append(c.name).append(" = ").append(c.kind)
                .append(java.util.Arrays.toString(c.sources));
        return b.toString();}
    public String csv(){StringBuilder b=new StringBuilder("name,x,y\n");for(Point p:points)
        b.append(p.id).append(',').append(p.x).append(',').append(p.y).append('\n');return b.toString();}
    public String save(){boolean expanded=false,modern=false;for(Construction c:constructions){if(c.kind.equals("CLINT")||c.kind.equals("CCINT"))expanded=true;
            if(c.kind.equals("ONC")||c.kind.equals("PAR")||c.kind.equals("PERP"))modern=true;}
        StringBuilder b=new StringBuilder(modern?"AGG4\n":expanded?"AGG3\n":"AGG2\n");for(Point p:points)b.append("P,").append(p.id).append(',').append(p.x).append(',').append(p.y).append('\n');
        for(Segment s:segments)b.append("S,").append(s.start).append(',').append(s.end).append('\n');
        for(Circle c:circles)b.append("C,").append(c.center).append(',').append(c.radius).append('\n');
        for(Construction c:constructions){
            b.append("D,").append(c.name).append(',').append(c.kind);
            for(String source:c.sources)b.append(',').append(source);
            b.append('\n');
        }
        return b.toString();}
    public static AdvancedGeometryScene load(String text){
        if(text==null||text.length()>20000||!(text.startsWith("AGG1\n")||text.startsWith("AGG2\n")||text.startsWith("AGG3\n")||text.startsWith("AGG4\n")))
            throw new IllegalArgumentException("Invalid geometry snapshot");
        AdvancedGeometryScene scene=new AdvancedGeometryScene();
        String[] lines=text.split("\n",-1);
        for(int pass=0;pass<3;pass++)for(int i=1;i<lines.length;i++){
            if(lines[i].isEmpty())continue;
            String[] part=lines[i].split(",",-1);String type=part[0];
            if(type.equals("P")&&pass==0&&part.length==4){
                for(Point existing:scene.points)if(existing.id.equals(part[1]))throw new IllegalArgumentException("Duplicate point");
                scene.rawPoint(id(part[1]),Double.parseDouble(part[2]),Double.parseDouble(part[3]));
                finite(scene.point(part[1]).x,scene.point(part[1]).y);
            }else if(type.equals("S")&&pass==1&&part.length==3)scene.addSegment(part[1],part[2]);
            else if(type.equals("C")&&pass==1&&part.length==3)scene.addCircle(part[1],Double.parseDouble(part[2]));
            else if(type.equals("D")&&pass==2&&part.length>=5&&part.length<=8){
                String[] refs=java.util.Arrays.copyOfRange(part,3,part.length);
                String kind=part[2];
                if(!(kind.equals("MID")&&refs.length==2||kind.equals("CENT")&&refs.length==3||
                        kind.equals("INTER")&&refs.length==4||kind.equals("MOVE")&&refs.length==3||
                        kind.equals("ROTATE")&&refs.length==3||kind.equals("ON")&&refs.length==3||
                        kind.equals("FOOT")&&refs.length==3||kind.equals("REFLECT")&&refs.length==3||
                        kind.equals("CLINT")&&refs.length==5||kind.equals("CCINT")&&refs.length==5||
                        kind.equals("ONC")&&refs.length==3||kind.equals("PAR")&&refs.length==4||
                        kind.equals("PERP")&&refs.length==4))
                    throw new IllegalArgumentException("Invalid derived rule");
                if(scene.isDerived(part[1]))throw new IllegalArgumentException("Duplicate derived point");
                Point existing=scene.point(part[1]);
                Construction c=new Construction(existing.id,kind,refs);
                Point computed=scene.constructed(c);
                scene.constructions.add(c);scene.rawPoint(existing.id,computed.x,computed.y);
            }else if(type.equals("P")||type.equals("S")||type.equals("C")||type.equals("D")){
                if((type.equals("P")&&pass!=0)||(type.equals("S")&&pass!=1)||
                   (type.equals("C")&&pass!=1)||(type.equals("D")&&pass!=2))continue;
                throw new IllegalArgumentException("Invalid geometry record at line "+(i+1));
            }else throw new IllegalArgumentException("Unknown geometry record at line "+(i+1));
        }
        return scene;
    }
}
