import com.novacalc.app.math.*;

/** Source-point-dependent geometric constructions and recovery checks. */
public final class V42113DynamicGeometryTest {
    static int count;
    static void near(double a,double b,String msg){count++;if(Math.abs(a-b)>1e-9)throw new AssertionError(msg+": "+a+" != "+b);}
    static void yes(boolean b,String msg){count++;if(!b)throw new AssertionError(msg);}
    static void reject(Runnable r,String msg){boolean bad=false;try{r.run();}catch(RuntimeException expected){bad=true;}yes(bad,msg);}
    public static void main(String[] args){
        AdvancedGeometryScene scene=new AdvancedGeometryScene();
        scene.putPoint("A",0,0);scene.putPoint("B",4,0);scene.putPoint("C",1,3);
        scene.constructTranslation("A",2,3,"T");
        scene.constructRotation("C","A",90,"R");
        scene.constructOnSegment("A","B",.25,"P");
        scene.constructPerpendicularFoot("C","A","B","F");
        scene.constructReflection("C","A","B","Q");
        near(scene.point("T").x,2,"translate x");near(scene.point("T").y,3,"translate y");
        near(scene.point("R").x,-3,"rotate x");near(scene.point("R").y,1,"rotate y");
        near(scene.point("P").x,1,"on segment fraction");
        near(scene.point("F").x,1,"foot x");near(scene.point("F").y,0,"foot y");
        near(scene.point("Q").x,1,"reflect x");near(scene.point("Q").y,-3,"reflect y");
        scene.putPoint("A",0,1);scene.putPoint("B",4,1);
        near(scene.point("T").y,4,"dependent translation follows A");
        near(scene.point("P").y,1,"dependent point follows segment");
        near(scene.point("F").y,1,"dependent foot follows line");
        near(scene.point("Q").y,-1,"dependent reflection follows line");
        String snapshot=scene.save();
        AdvancedGeometryScene loaded=AdvancedGeometryScene.load(snapshot);
        yes(loaded.save().equals(snapshot),"AGG2 round-trip of new rules");
        loaded.putPoint("C",2,5);
        near(loaded.point("F").x,2,"loaded projection stays linked");
        near(loaded.point("Q").y,-3,"loaded reflection stays linked");
        yes(!loaded.isEditablePoint("P"),"derived interpolation cannot be dragged directly");
        String before=loaded.save();
        reject(()->loaded.putPoint("F",99,12),"derived source guarded");
        yes(before.equals(loaded.save()),"invalid derived move preserved geometry");
        reject(()->loaded.constructOnSegment("A","B",1.5,"X"),"invalid segment fraction");
        reject(()->loaded.constructPerpendicularFoot("A","A","A","Z"),"degenerate line projection");
        yes(before.equals(loaded.save()),"invalid construction leaves scene untouched");
        loaded.removePoint("B");
        for(String id:new String[]{"P","F","Q"}){
            reject(()->loaded.point(id),"dependent "+id+" removed with source B");
        }
        near(loaded.point("T").y,4,"unrelated dependent construction retained");
        System.out.println("PASS: "+count+" v4.21.13 dynamic geometric constructions, dependencies, invariants and save/load assertions");
    }
}
