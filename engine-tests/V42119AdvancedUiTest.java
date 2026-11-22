import com.novacalc.app.MainActivity;
import com.novacalc.app.math.*;
import com.novacalc.app.ui.*;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

/** v4.21.19 source-level Android UI/isolation checks; NOT a phone test. */
public final class V42119AdvancedUiTest {
    static int checks;
    static void ok(boolean check,String label){checks++;if(!check)throw new AssertionError(label);}
    static Object call(Object subject,String name,Class<?>[] params,Object...args)throws Exception{
        Method fn=subject.getClass().getDeclaredMethod(name,params);fn.setAccessible(true);return fn.invoke(subject,args);
    }
    static Object field(Object subject,String key)throws Exception{
        Field f=subject.getClass().getDeclaredField(key);f.setAccessible(true);return f.get(subject);
    }
    static void set(Object subject,String key,Object value)throws Exception{
        Field f=subject.getClass().getDeclaredField(key);f.setAccessible(true);f.set(subject,value);
    }
    static class CountingCanvas extends Canvas{int paths,lines;
        @Override public void drawPath(Path p,Paint color){paths++;}
        @Override public void drawLine(float x,float y,float z,float w,Paint color){lines++;}
    }
    public static void main(String[] args)throws Exception{
        AdvancedSurface3D surface=AdvancedSurface3D.sample("sin(x)+cos(y)",-3,3,-3,3,25,Expression.Angle.RAD,Collections.emptyMap());
        AdvancedSurfaceCanvas canvas=new AdvancedSurfaceCanvas(new android.content.Context(),surface);
        canvas.setSizeForTest(720,480);
        Method draw=AdvancedSurfaceCanvas.class.getDeclaredMethod("onDraw",Canvas.class);draw.setAccessible(true);
        CountingCanvas baseline=new CountingCanvas();draw.invoke(canvas,baseline);
        ok(baseline.paths>100,"baseline shaded mesh visible");
        String status=canvas.toggleAdaptive();ok(canvas.adaptiveEnabled()&&status.contains("triangles"),"adaptive mode activated");
        CountingCanvas adaptive=new CountingCanvas();draw.invoke(canvas,adaptive);
        ok(adaptive.paths>100&&adaptive.paths<9001,"adaptive faces drawn");
        canvas.rotate(13);canvas.tilt(9);canvas.magnify(1.2);
        CountingCanvas rotated=new CountingCanvas();draw.invoke(canvas,rotated);
        ok(rotated.paths==adaptive.paths,"camera operations reuse cached tessellation");
        canvas.toggleAdaptive();ok(!canvas.adaptiveEnabled(),"uniform mesh restored");
        AdvancedGeometryScene geometry=new AdvancedGeometryScene();geometry.putPoint("A",0,0);geometry.putPoint("B",5,0);
        final AdvancedPersistentConstraints[] state={AdvancedPersistentConstraints.create(geometry,"DIST A B 5\nHORIZ A B")};
        AdvancedGeometryCanvas geomCanvas=new AdvancedGeometryCanvas(new android.content.Context(),state[0].scene);
        geomCanvas.setSizeForTest(800,800);
        geomCanvas.onMove((point,x,y)->{state[0]=state[0].move(point,x,y);return state[0].scene;});
        geomCanvas.dispatchTouchEvent(MotionEvent.obtain(0,0,MotionEvent.ACTION_DOWN,400,400,0));
        geomCanvas.dispatchTouchEvent(MotionEvent.obtain(0,100,MotionEvent.ACTION_MOVE,440,360,0));
        geomCanvas.dispatchTouchEvent(MotionEvent.obtain(0,120,MotionEvent.ACTION_UP,440,360,0));
        ok(Math.abs(state[0].scene.point("A").x-1)<1e-4,"drag updates constrained point");
        ok(Math.abs(state[0].scene.point("B").y-1)<1e-4,"drag updates dependent point");
        MainActivity app=new MainActivity();call(app,"onCreate",new Class[]{android.os.Bundle.class},(Object)null);
        call(app,"onKey",new Class[]{String.class},"PROFILE:ENHANCED");
        EnhancedGraphWorkspace workspace=new EnhancedGraphWorkspace(Expression.Angle.RAD,Collections.emptyMap());
        workspace.add("x^2");set(app,"enhancedGraph",workspace);
        String snapshot=workspace.saveState();
        call(app,"advancedCasExtended",new Class[]{});
        call(app,"advancedLinkedInteractive",new Class[]{});
        call(app,"advancedGeometryConstraintSolver",new Class[]{});
        ok(snapshot.equals(workspace.saveState()),"opening labs preserves plot");
        String source=Files.readString(java.nio.file.Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
        for(String phrase:new String[]{"AdvancedPersistentConstraints.create","advancedConstraints.move",
            "ADVANCED_CONSTRAINTS_PREF","canvas.toggleAdaptive","solveExactSystem",
            "integrateOverLinear","Linked worksheet statistics","AWS1/AWS2 snapshot text"})
            ok(source.contains(phrase),"new Advanced integration: "+phrase);
        for(String profile:new String[]{"ES","CW","DJ-120D","MJ-12D"}){
            call(app,"onKey",new Class[]{String.class},"PROFILE:"+profile);
            call(app,"advancedCasExtended",new Class[]{});
            call(app,"advancedGeometryConstraintSolver",new Class[]{});
            call(app,"advancedLinkedInteractive",new Class[]{});
            ok(snapshot.equals(workspace.saveState()),"hardware mode isolated "+profile);
        }
        System.out.println("PASS: "+checks+" v4.21.19 Adaptive Canvas, touch constraint drag, Advanced UI and hardware isolation checks");
    }
}
