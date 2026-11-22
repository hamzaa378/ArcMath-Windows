import com.novacalc.app.math.AdvancedUncertaintyDistribution;
import com.novacalc.app.ui.AdvancedUncertaintyCanvas;
import android.content.Context;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public final class V42130UiAndRecoveryTest {
    static int checks;
    static void ok(boolean pass,String reason){checks++;if(!pass)throw new AssertionError(reason);}
    public static void main(String[] ignored)throws Exception{
        String s=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"),StandardCharsets.UTF_8);
        String routing=s.substring(s.indexOf("private void advancedIntegratedWorkspace()"),s.indexOf("private AdvancedWorkspaceHistory advancedHistory()"));
        ok(routing.contains("case 33:advancedCorrelatedUncertaintyMenu()"),"correlated lab in workspace");
        ok(routing.contains("case 34:advancedRecoveryVaultMenu()"),"vault in workspace");
        String lab=s.substring(s.indexOf("private void advancedUncertaintyStudio(boolean correlated)"),s.indexOf("private void advancedRecoveryVaultMenu()"));
        ok(lab.contains("AdvancedSensitivityLab.analyze"),"1d inherited engine reused");
        ok(lab.contains("AdvancedCorrelatedUncertainty.analyze"),"joint input engine invoked");
        ok(lab.contains("new AdvancedUncertaintyCanvas"),"native chart connected");
        ok(lab.contains("canvas.setCdf(true)"),"chart mode switch");
        ok(lab.contains("canvas.setOnSelection"),"touch-inspection handler");
        ok(lab.contains("advancedSameInput(inputs,calculated[0])"),"stale-input CSV guard");
        ok(lab.contains("Copy samples CSV")&&lab.contains("Copy bins CSV"),"two export paths");
        String importer=s.substring(s.indexOf("private void advancedWorkspaceImport(String snapshot)"),s.indexOf("private void advancedNativeToolsHub()"));
        int validation=importer.indexOf("AdvancedLinkedWorkbook.load");
        int backup=importer.indexOf("putString(ADVANCED_PREIMPORT_PREF,before).commit()");
        int assign=importer.indexOf("enhancedGraph=nextGraph");
        ok(validation>=0&&backup>validation&&assign>backup,"validate then durable backup then mutate");
        ok(importer.contains("throw new IllegalStateException"),"backup failure aborts replacement");
        String vault=s.substring(s.indexOf("private void advancedRecoveryVaultMenu()"),s.indexOf("private void advancedWorkspaceImport(String snapshot)"));
        ok(vault.contains("AdvancedSnapshotFingerprint.description"),"backup and active fingerprinting");
        ok(vault.contains("advancedWorkspaceReviewAndConfirm(backup)"),"recovery restoration is reviewed");
        ok(vault.contains("Clear recovery backup?")&&vault.contains("Cancel"),"clear requires consent");
        ok(s.contains("case 17:advancedCorrelatedUncertaintyMenu()"),"tools entry correlated");
        ok(s.contains("case 18:advancedRecoveryVaultMenu()"),"tools entry vault");
        double[] data=new double[200];for(int i=0;i<data.length;i++)data[i]=i;
        AdvancedUncertaintyCanvas view=new AdvancedUncertaintyCanvas(new Context(),new AdvancedUncertaintyDistribution(data,20));
        ok(view.selectAt(42,300)==0,"tap left selects first bin");
        ok(view.selectAt(1000,300)==19,"tap right clamps last bin");
        ok(view.selectAt(-99,300)==0,"tap outside left clamps first bin");
        view.setCdf(true);ok(view.isCdf(),"switch to CDF");
        view.setCdf(false);ok(!view.isCdf(),"switch to histogram");
        final int[] callback={-1};view.setOnSelection((bin,msg)->callback[0]=bin);
        view.selectAt(170,300);ok(callback[0]>=0&&callback[0]<20,"touch callback bounded");
        // Exercise both new navigation paths under lightweight Android UI signatures.
        com.novacalc.app.MainActivity activity=new com.novacalc.app.MainActivity();
        java.lang.reflect.Method created=com.novacalc.app.MainActivity.class.getDeclaredMethod("onCreate",android.os.Bundle.class);
        created.setAccessible(true);created.invoke(activity,(android.os.Bundle)null);
        java.lang.reflect.Method key=com.novacalc.app.MainActivity.class.getDeclaredMethod("onKey",String.class);
        key.setAccessible(true);key.invoke(activity,"PROFILE:ENHANCED");
        java.lang.reflect.Method action=com.novacalc.app.MainActivity.class.getDeclaredMethod("advancedWorkspaceAction",int.class);
        action.setAccessible(true);action.invoke(activity,33);action.invoke(activity,34);
        ok(true,"Advanced correlated and recovery menus construct in Android stub environment");
        System.out.println("PASS: "+checks+" v4.21.30 source UI routing, recovery ordering, touch inspector assertions");
    }
}
