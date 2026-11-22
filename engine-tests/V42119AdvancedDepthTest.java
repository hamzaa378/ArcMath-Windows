import com.novacalc.app.math.*;
import java.util.*;

/** v4.21.19 mathematical regressions; this is source-level verification. */
public final class V42119AdvancedDepthTest {
    private static int checks;
    private static void ok(boolean result,String why){checks++;if(!result)throw new AssertionError(why);}
    private static void near(double a,double b,double eps,String label){ok(Double.isFinite(a)&&Math.abs(a-b)<=eps,label+" ("+a+" expected "+b+")");}
    private static void rejects(Runnable r,String why){boolean rejected=false;try{r.run();}catch(IllegalArgumentException x){rejected=true;}ok(rejected,why);}
    public static void main(String[] args){
        AdvancedGeometryScene scene=new AdvancedGeometryScene();scene.putPoint("A",0,0);scene.putPoint("B",5,0);
        AdvancedPersistentConstraints project=AdvancedPersistentConstraints.create(scene,"DIST A B 5\nHORIZ A B");
        near(project.scene.distance("A","B"),5,2e-5,"constraint distance");
        AdvancedPersistentConstraints moved=project.move("A",1,1);
        near(moved.scene.point("A").x,1,3e-5,"dragged point x");
        near(moved.scene.point("A").y,1,3e-5,"dragged point y");
        near(moved.scene.point("B").y,1,3e-5,"dependent y");
        near(moved.scene.distance("A","B"),5,3e-5,"distance maintained after drag");
        String serialized=moved.save();
        AdvancedPersistentConstraints recovered=AdvancedPersistentConstraints.load(serialized);
        ok(recovered.rules.equals(project.rules),"constraints round-trip");
        near(recovered.scene.point("B").y,1,3e-5,"scene round-trip");
        rejects(()->AdvancedPersistentConstraints.load(serialized.substring(0,serialized.length()-2)+"AA"),"checksum mismatch");
        AdvancedGeometryScene fix=new AdvancedGeometryScene();fix.putPoint("A",0,0);fix.putPoint("B",5,0);
        AdvancedPersistentConstraints locked=AdvancedPersistentConstraints.create(fix,"FIX A 0 0\nDIST A B 5");
        rejects(()->locked.move("A",1,1),"conflicting FIX and drag is rejected");
        near(locked.scene.point("A").x,0,0,"rejected move source unchanged");
        // A legacy in-place scene edit must not silently corrupt saved constraints.
        locked.scene.putPoint("B",10,0);
        rejects(()->locked.save(),"out-of-band geometry change detected before serialization");
        AdvancedPersistentConstraints restoredOriginal=locked.rollback();
        near(restoredOriginal.scene.distance("A","B"),5,0,"geometry rollback uses immutable snapshot");
        String unique=AdvancedCasExpansion.solveExactSystem("2,1,5\n1,-1,1");
        ok(unique.contains("x1 = 2")&&unique.contains("x2 = 1"),"exact 2-variable solution");
        String unique3=AdvancedCasExpansion.solveExactSystem("1,0,0,2\n0,1,0,3\n0,0,1,5");
        ok(unique3.contains("x3 = 5"),"exact 3-variable solution");
        String diagonal6=AdvancedCasExpansion.solveExactSystem("1,0,0,0,0,0,1\n0,1,0,0,0,0,2\n0,0,1,0,0,0,3\n0,0,0,1,0,0,4\n0,0,0,0,1,0,5\n0,0,0,0,0,1,6");
        ok(diagonal6.contains("x6 = 6"),"exact 6-variable solution");
        ok(AdvancedCasExpansion.solveExactSystem("1,1,2\n2,2,4").contains("Infinitely"),"dependent system");
        ok(AdvancedCasExpansion.solveExactSystem("1,1,2\n2,2,5").contains("No solution"),"inconsistent system");
        rejects(()->AdvancedCasExpansion.solveExactSystem("1,2\n3,4"),"invalid augmented matrix width");
        ok(AdvancedCasExpansion.integrateOverLinear("x^2+1","x+1").contains("ln(abs("),"polynomial division log primitive");
        ok(AdvancedCasExpansion.integrateOverLinear("x+1","x+1").contains("x + C"),"exact trivial quotient integral");
        rejects(()->AdvancedCasExpansion.integrateOverLinear("x","x^2+1"),"nonlinear denominator rejected");
        AdvancedSurface3D smooth=AdvancedSurface3D.sample("sin(x)*cos(y)",-3,3,-3,3,17,Expression.Angle.RAD,Collections.emptyMap());
        AdvancedAdaptiveSurface mesh=AdvancedAdaptiveSurface.build(smooth,.015);
        ok(mesh.triangles().size()>100&&mesh.triangles().size()<=9000,"bounded adaptive mesh");
        ok(mesh.sampledPoints()<=6001,"bounded adaptive samples");
        for(AdvancedAdaptiveSurface.Triangle t:mesh.triangles()){
            near(t.az,Math.sin(t.ax)*Math.cos(t.ay),1e-8,"adaptive vertex A original value");
            ok(Double.isFinite(t.bz)&&Double.isFinite(t.cz),"mesh finite triangles");
        }
        AdvancedSurface3D pole=AdvancedSurface3D.sample("1/x+y",-2,2,-2,2,17,Expression.Angle.RAD,Collections.emptyMap());
        AdvancedAdaptiveSurface gap=AdvancedAdaptiveSurface.build(pole,.02);
        ok(gap.rejectedCells()>0,"pole crossing cells excluded");
        for(AdvancedAdaptiveSurface.Triangle t:gap.triangles())
            ok(!(Math.min(t.ax,Math.min(t.bx,t.cx))<0&&Math.max(t.ax,Math.max(t.bx,t.cx))>0),"no triangle across pole");
        rejects(()->AdvancedAdaptiveSurface.build(smooth,0),"adaptive tolerance validated");
        AdvancedLinkedWorkbook book=new AdvancedLinkedWorkbook(null);
        for(int i=0;i<6;i++){book.put("A"+(i+2),Double.toString(i+1));book.put("B"+(i+2),Double.toString(2*(i+1)+3));}
        book.put("F2","=statmean(A2:A7)");book.put("F3","=statsd(A2:A7)");
        book.put("F4","=correl(A2:A7,B2:B7)");book.put("F5","=slope(A2:A7,B2:B7)");
        book.put("F6","=intercept(A2:A7,B2:B7)");
        book.put("F7","=statcount(A2:A7)");
        near(book.evaluate("F2"),3.5,1e-12,"live mean");
        near(book.evaluate("F3"),Math.sqrt(3.5),1e-12,"live sample SD");
        near(book.evaluate("F4"),1,1e-12,"live correlation");
        near(book.evaluate("F5"),2,1e-12,"live slope");
        near(book.evaluate("F6"),3,1e-12,"live intercept");
        near(book.evaluate("F7"),6,0,"live count");
        book.put("B7","19");
        ok(book.evaluate("F5")>2,"editing dependent data recalculates slope");
        rejects(()->book.put("A2","=F2"),"range-induced cyclic formula rolls back");
        near(book.evaluate("A2"),1,0,"cyclic input left previous cell untouched");
        rejects(()->book.put("G2","=statmean(A2:B7)"),"cross-column range rejected");
        ok(book.dependencies("F4").contains("live-statistical-range"),"dependency inspector identifies statistical range");
        String worksheet=book.save();AdvancedLinkedWorkbook restored=AdvancedLinkedWorkbook.load(worksheet,null);
        near(restored.evaluate("F2"),3.5,1e-12,"statistical formula survives save/reload");
        String aws1=AdvancedWorkspaceArchive.pack("",scene.save(),book.save(),"","");
        ok(aws1.startsWith("AWS1:"),"legacy AWS1 export unchanged");
        String aws2=AdvancedWorkspaceArchive.pack("",moved.scene.save(),book.save(),"","",moved.save());
        ok(aws2.startsWith("AWS2:"),"constraints included in AWS2");
        AdvancedWorkspaceArchive unpacked=AdvancedWorkspaceArchive.unpack(aws2);
        ok(unpacked.geometryRules.startsWith("AGCP1:"),"AWS2 recovered constraint project");
        ok(AdvancedWorkspaceArchive.unpack(aws1).geometryRules.isEmpty(),"AWS1 imports with empty rules");
        rejects(()->AdvancedWorkspaceArchive.unpack(aws2.substring(0,aws2.length()-4)+"AAAA"),"corrupt AWS2 rejected");
        System.out.println("PASS: "+checks+" v4.21.19 exact CAS, persistent geometric constraints, adaptive 3D and live worksheet statistics checks");
    }
}
