import java.nio.file.*;
import java.nio.charset.StandardCharsets;
public final class V42129SafeImportUiTest {
  static int checks=0;
  static void ok(boolean cond,String msg){checks++;if(!cond)throw new AssertionError(msg);}
  public static void main(String[] args)throws Exception{
    String s=Files.readString(Path.of("app/src/main/java/com/novacalc/app/MainActivity.java"),StandardCharsets.UTF_8);
    String segment=s.substring(s.indexOf("private void advancedWorkspaceImportPreview()"),s.indexOf("private void advancedSensitivityMenu()"));
    ok(segment.contains("advancedWorkspaceReviewAndConfirm(text.toString())"),"clipboard review avoids giant text widgets");
    ok(segment.contains("AdvancedWorkspaceArchive.unpack(snapshot)"),"checksum before preview");
    ok(segment.contains("EnhancedGraphWorkspace.restoreState"),"graph parsed before preview");
    ok(segment.contains("AdvancedGeometryScene.load"),"geometry parsed before preview");
    ok(segment.contains("AdvancedLinkedWorkbook.load"),"worksheet parsed before preview");
    ok(segment.contains("rules.scene.save().equals(geometry.save())"),"persistent geometry validated");
    ok(segment.contains("Confirm Advanced import"),"review confirmation");
    ok(segment.contains("Keep current"),"non-destructive cancel");
    ok(segment.contains("Replace workspace"),"explicit destructive action");
    ok(segment.indexOf("advancedWorkspaceImport(snapshot)")>segment.indexOf("Replace workspace"),"commit follows consent");
    ok(s.contains("case 9:advancedWorkspaceImportPreview()"),"import entry uses preview");
    ok(s.contains("case 31:advancedSensitivityMenu()"),"Advanced sensitivity accessible");
    ok(s.contains("case 32:advancedWorkspaceImportPreview()"),"Advanced preview accessible");
    ok(s.contains("case 15:advancedSensitivityMenu()"),"tools hub entry accessible");
    String sensitivity=s.substring(s.indexOf("private void advancedSensitivityMenu()"),s.indexOf("private void advancedWorkspaceImport(String snapshot)"));
    ok(sensitivity.contains("CalculatorProfile.ENHANCED"),"sensitivity mode-isolated");
    ok(sensitivity.contains("AdvancedSensitivityLab.analyze"),"UI calls tested engine");
    ok(sensitivity.contains("report.csv()"),"CSV copy uses same report");
    String importer=s.substring(s.indexOf("private void advancedWorkspaceImport(String snapshot)"),s.indexOf("private void advancedNativeToolsHub()"));
    ok(importer.indexOf("AdvancedLinkedWorkbook.load")<importer.indexOf("enhancedGraph=nextGraph"),"transactional import preserved");
    ok(importer.contains("advancedBeforeImport=before"),"one-step import undo preserved");
    System.out.println("PASS: "+checks+" v4.21.29 Advanced navigation and safe preview source assertions");
  }
}
