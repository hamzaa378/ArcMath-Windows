import com.novacalc.app.*;
import java.nio.file.*;
public final class V42115AdvancedUiIsolationTest {
    private static int checks;
    static void yes(boolean ok,String name){checks++;if(!ok)throw new AssertionError(name);}
    public static void main(String[] a)throws Exception{
        String source=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
        yes(source.contains("FACTOR_RATIONAL"),"CAS rational factorization exposed");
        yes(source.contains("constructCircleLineIntersection"),"Advanced circle-line construction exposed");
        yes(source.contains("constructCircleCircleIntersection"),"Advanced circle-circle construction exposed");
        yes(source.contains("Toggle 3D surface height colors"),"3D colors exposed");
        yes(source.contains("Reset 3D camera"),"3D reset exposed");
        yes(source.contains("calculatorProfile!=CalculatorProfile.ENHANCED"),"Advanced-only dispatch guarded");
        yes(source.contains("Cross-section → table / graph"),"3D cross-sections exposed");
        yes(source.contains("importXYcsv(sampled.xyCsv())"),"3D sections link to Advanced worksheet");
        System.out.println("PASS: "+checks+" v4.21.15 Advanced CAS, geometry and 3D UI source assertions");
    }
}
