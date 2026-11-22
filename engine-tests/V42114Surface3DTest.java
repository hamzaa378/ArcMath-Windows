import com.novacalc.app.math.*;
import com.novacalc.app.ui.AdvancedSurfaceCanvas;
import java.util.*;

public final class V42114Surface3DTest {
    private static int assertions;
    static void check(boolean good,String msg){assertions++;if(!good)throw new AssertionError(msg);}
    static void near(double a,double b,double eps,String msg){check(Double.isFinite(a)&&Math.abs(a-b)<=eps,msg+" actual="+a);}
    static void bad(Runnable action,String msg){boolean failed=false;try{action.run();}catch(RuntimeException expected){failed=true;}check(failed,msg);}
    public static void main(String[] args){
        AdvancedSurface3D saddle=AdvancedSurface3D.sample("x^2-y^2",-2,2,-2,2,21,Expression.Angle.RAD,Collections.emptyMap());
        check(saddle.size==21,"resolution respected");
        check(saddle.validCount==441,"saddle fully defined");
        near(saddle.z(10,10),0,1e-12,"origin saddle");
        near(saddle.z(10,20),4,1e-10,"saddle x boundary");
        near(saddle.z(20,10),-4,1e-10,"saddle y boundary");
        check(saddle.summary().contains("441/441"),"surface summary");
        check(saddle.csv().startsWith("x,y,z\n"),"XYZ export");
        check(saddle.csv().trim().split("\\n").length==442,"all points exported");
        AdvancedSurface3D domain=AdvancedSurface3D.sample("sqrt(x)",-1,2,-1,1,25,Expression.Angle.RAD,Collections.emptyMap());
        check(domain.validCount<625&&domain.validCount>25,"partial-domain gaps" );
        check(Double.isNaN(domain.z(0,0)),"unreal negative domain not faked");
        check(Double.isFinite(domain.z(12,24)),"valid positive domain preserved");
        AdvancedSurfaceCanvas view=new AdvancedSurfaceCanvas(new android.content.Context(),saddle);
        view.rotate(30);view.tilt(25);view.magnify(1.4);
        near(view.yawDegrees(),65,1e-8,"rotation state");
        near(view.pitchDegrees(),60,1e-8,"tilt state");
        near(view.zoom(),1.4,1e-10,"zoom state");
        view.tilt(80);check(view.pitchDegrees()<=82.00001,"tilt clamped");
        bad(()->view.magnify(10),"zoom bounds");
        try{
            java.lang.reflect.Method render=AdvancedSurfaceCanvas.class.getDeclaredMethod("onDraw",android.graphics.Canvas.class);
            render.setAccessible(true);view.setSizeForTest(700,500);
            render.invoke(view,new android.graphics.Canvas());
            check(true,"real wireframe Canvas path draws under API stubs");
            view.dispatchTouchEvent(android.view.MotionEvent.obtain(0,1,android.view.MotionEvent.ACTION_DOWN,100,100,0));
            view.dispatchTouchEvent(android.view.MotionEvent.obtain(0,2,android.view.MotionEvent.ACTION_MOVE,150,80,0));
            view.dispatchTouchEvent(android.view.MotionEvent.obtain(0,3,android.view.MotionEvent.ACTION_UP,150,80,0));
            check(view.yawDegrees()>65,"touch rotation updates viewport");
        }catch(Exception e){throw new AssertionError("3D Canvas drawing / touch dispatch failed",e);}

        bad(()->AdvancedSurface3D.sample("x+y",0,0,0,1,13,Expression.Angle.RAD,Collections.emptyMap()),"bad X interval");
        bad(()->AdvancedSurface3D.sample("x+y",-1,1,-1,1,400,Expression.Angle.RAD,Collections.emptyMap()),"bad grid count");
        bad(()->AdvancedSurface3D.sample("sqrt(-x^2-4)",-2,2,-2,2,21,Expression.Angle.RAD,Collections.emptyMap()),"non-real surface rejected");
        System.out.println("PASS: "+assertions+" v4.21.14 3D surfaces, domain gaps, CSV and viewport assertions");
    }
}
