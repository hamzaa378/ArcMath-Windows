package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.nio.file.*;
import java.util.*;

/** Executes Android 4.21.44 Advanced P0/P1 engines through Windows session code. */
public final class V4275Android42144IntegrationTest {
    private static int checks;
    private static void check(boolean condition,String description){checks++;if(!condition)throw new AssertionError(description);}
    private static void bad(Runnable action,String description){checks++;try{action.run();throw new AssertionError("Accepted invalid: "+description);}catch(IllegalArgumentException|IllegalStateException accepted){}}
    public static void main(String[] args)throws Exception {
        Path temp=Files.createTempDirectory("arcmath-42144-integration-");
        DesktopModel model=new DesktopModel();model.switchCalculatorProfile(CalculatorProfile.ENHANCED);
        AdvancedStudioGraphSession graph=new AdvancedStudioGraphSession(model,temp.resolve("graph.properties"));
        AdvancedP0P1Session session=new AdvancedP0P1Session(graph,temp.resolve("study.state"));
        check(session.datasets().count()==0,"empty library");
        check(session.recoveryWarning().isEmpty(),"empty storage clean");
        AdvancedBatchEvaluator.Result batch=session.batch("x^2","-2,-1,0,1,2,wrong");
        check(batch.rows.size()==6,"all batch entries preserved");
        check(batch.success==5&&batch.failed==1,"per-row errors");
        check(batch.csv().startsWith("row,x,result,status,error\n"),"canonical csv header");
        check(batch.fingerprint.length()==64,"input fingerprint");
        bad(()->session.batch("x"," "),"blank batch");
        bad(()->session.preview("a*x",2,-1,1,1,1,"Trial"),"one row");
        bad(()->session.preview("a*x",2,-1,1,4,5,"Trial"),"slot five");
        AdvancedStudyExperiment.Result preview=session.preview("a*x^2",2,-3,3,21,1,"Trial");
        check(preview.rows==21,"21 samples");
        check(preview.expression.contains("x^2"),"exact preview expression");
        check(graph.graph().formulas().isEmpty(),"preview does not change graph");
        check(graph.notebook().raw("A2").isEmpty(),"preview does not alter sheet");
        AdvancedStudyExperiment.Result moved=session.slide(3);
        check(moved.parameter==3,"slider preview updates parameter");
        check(graph.graph().formulas().isEmpty(),"slider does not commit");
        AdvancedStudyCommitGate.Receipt receipt=session.apply();
        check(receipt.rows==21&&receipt.slot==1,"receipt coordinates");
        check(receipt.sha256.length()==64,"receipt SHA256");
        check(graph.graph().formulas().size()==1,"graph committed");
        check(graph.notebook().raw("B2").equalsIgnoreCase("=graphf(1,A2)"),"live graph formula");
        check(Math.abs(graph.notebook().evaluate("B2")-27)<1e-8,"live numeric evaluation");
        check(session.datasets().count()==1,"named dataset installed");
        check(Files.exists(temp.resolve("study.state")),"atomic snapshot saved");
        String audit=session.integrityAudit();
        check(audit.contains("Trial")&&audit.contains("Status: PASS"),"read-only audit");
        check(audit.contains(receipt.sha256),"audit CSV fingerprint");
        String bytes=Files.readString(temp.resolve("study.state"));
        AdvancedStudioGraphSession otherGraph=new AdvancedStudioGraphSession(model,temp.resolve("graph-other.properties"));
        AdvancedP0P1Session restored=new AdvancedP0P1Session(otherGraph,temp.resolve("study.state"));
        check(restored.recoveryWarning().isEmpty(),"restored checksum");
        check(restored.datasets().count()==1,"restored named data");
        check(otherGraph.graph().formulas().size()==1,"restored graph");
        check(Math.abs(otherGraph.notebook().evaluate("B2")-27)<1e-8,"restored linked worksheet");
        check(restored.lastReceipt().equals(session.lastReceipt()),"restored receipt");
        String fromWorkbook=AdvancedStudyDatasetBook.fromWorkbook(otherGraph.notebook(),21);
        restored.saveDataset("From sheet",fromWorkbook);
        check(restored.datasets().count()==2,"manual workbook dataset");
        check(restored.exportDataset("From sheet").equals(fromWorkbook),"dataset byte equality");
        String backup=restored.exportBundle();
        restored.removeDataset("From sheet");
        check(restored.datasets().count()==1,"remove dataset");
        restored.importBundle(backup);
        check(restored.datasets().count()==2,"restore dataset backup");
        String before=restored.exportBundle();
        bad(()->restored.importBundle(backup.substring(0,backup.length()-1)+(backup.endsWith("0")?"1":"0")),"tampered library backup");
        check(restored.exportBundle().equals(before),"tampered backup did not replace library");
        // Android v4.21.44 integrity gate must reject overwritten graph cells.
        AdvancedLinkedWorkbook invalid=AdvancedLinkedWorkbook.load(otherGraph.notebook().save(),otherGraph.graph());
        invalid.put("B2","=graphf(1,A3)");
        bad(()->AdvancedStudyCommitGate.verify(moved,invalid,0),"wrong graph reference");
        // And a stale selected x value must be rejected, not silently accepted.
        AdvancedLinkedWorkbook stale=AdvancedLinkedWorkbook.load(otherGraph.notebook().save(),otherGraph.graph());
        stale.put("A2","100");
        bad(()->AdvancedStudyCommitGate.verify(moved,stale,0),"stale x");
        // Faulty snapshots are left on disk untouched for manual recovery.
        Path corrupt=temp.resolve("corrupt.state");Files.writeString(corrupt,bytes.substring(0,bytes.length()-1)+(bytes.endsWith("0")?"1":"0"));
        AdvancedP0P1Session quarantine=new AdvancedP0P1Session(
            new AdvancedStudioGraphSession(model,temp.resolve("graph-corrupt.properties")),corrupt);
        check(!quarantine.recoveryWarning().isEmpty(),"corrupt persisted state warning");
        check(Files.size(corrupt)>0,"bad state never erased");
        bad(()->quarantine.saveDataset("XX","x,y\n0,1\n1,2\n"),"refuse overwrite corrupt state");
        // Preview + library persistence must never change an ES or CW register.
        model.switchCalculatorProfile(CalculatorProfile.CW);
        check(restored.datasets().count()==2,"library isolated from CW profile switch");
        System.out.println("PASS: v4.26.15 Android v4.21.44 Advanced integration "+checks+" assertions");
    }
}
