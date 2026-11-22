package com.novacalc.app.math;

/** Viewport bounds used only by the Enhanced renderer, not the physical CW. */
public final class EnhancedGraphViewport {
    public final double minX,maxX,minY,maxY;
    private EnhancedGraphViewport(double minX,double maxX,double minY,double maxY){
        this.minX=minX;this.maxX=maxX;this.minY=minY;this.maxY=maxY;
    }
    public static EnhancedGraphViewport of(EnhancedGraphWorkspace.Scene scene,double width,double height){
        if(scene==null||!Double.isFinite(width)||!Double.isFinite(height)||width<=0||height<=0)
            throw new IllegalArgumentException("Valid graph scene and viewport required");
        double lo=scene.minY,hi=scene.maxY;
        if(scene.equalAxes){
            // One mathematical unit spans the same number of physical pixels
            // in X and Y. The Y midpoint is retained; cropping is intentional.
            double span=(scene.maxX-scene.minX)*(height/width);
            if(!Double.isFinite(span)||span<=0)
                throw new IllegalArgumentException("Invalid equal-axis viewport");
            double mid=lo/2+hi/2;
            lo=mid-span/2;hi=mid+span/2;
        }
        return new EnhancedGraphViewport(scene.minX,scene.maxX,lo,hi);
    }
    public double xPixelsPerUnit(double width){return width/(maxX-minX);}
    public double yPixelsPerUnit(double height){return height/(maxY-minY);}
}
