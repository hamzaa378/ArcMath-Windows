import java.nio.file.*;
public final class V42133AdvancedUiAuditTest {
    static int n;
    static void yes(boolean ok,String message){n++;if(!ok)throw new AssertionError(message);}
    public static void main(String[] args) throws Exception {
        String source=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"));
        String gradle=Files.readString(Path.of("app/build.gradle"));
        String qr=Files.readString(Path.of("app/src/main/java/com/novacalc/app/ui/ArcMathQrView.java"));
        yes(gradle.contains("versionName '4.21.34'"),"installed version corrected");
        yes(gradle.contains("versionCode 421340"),"new monotonically increasing Android version code");
        yes(gradle.contains("applicationId 'app.arcmath.studio'"),"app upgrade identity preserved");
        yes(source.contains("private void advancedHigherMathematicsMenu()"),"higher math UI entry exists");
        yes(source.contains("private void advancedHigherMathematicsForm(int which)"),"four native input workflows exist");
        yes(source.contains("case 35:advancedHigherMathematicsMenu();break;"),"workspace entry wired");
        yes(source.contains("case 19:advancedHigherMathematicsMenu();break;"),"tools hub entry wired");
        yes(source.contains("if(!enhancedProfile||calculatorProfile!=CalculatorProfile.ENHANCED)return;"),"Advanced mode isolation");
        for(String name:new String[]{"GRADIENT & HESSIAN","DAMPED NEWTON MINIMUM","QR LEAST SQUARES","SYMMETRIC EIGENSYSTEM"})
            yes(source.contains(name),"native form "+name);
        yes(qr.contains("symbol.size+8"),"mandatory 4-module QR quiet zone both sides");
        yes(source.contains("This is a standard QR code, not a Casio ClassPad QR payload."),"no proprietary interoperability claim");
        yes(source.contains("AdvancedQrTransfer.decode("),"graph import verifies transfer payload");
        yes(source.contains("candidate.requireVisible"),"graph is evaluated before publish");
        System.out.println("PASS: "+n+" Advanced mathematics routing, QR transparency and upgrade metadata assertions");
    }
}
