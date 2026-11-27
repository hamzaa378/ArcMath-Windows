package com.novacalc.app.math;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Locale;

/** Final P0/P1 gate: an Advanced study is committed only if every selected
 * worksheet cell reproduces the already-approved, finite numerical preview.
 * No writes to worksheets, graphs, calculator registers or preferences. */
public final class AdvancedStudyCommitGate {
    private AdvancedStudyCommitGate(){}
    public static final class Receipt {
        public final int slot, rows;
        public final String sha256;
        private Receipt(int slot,int rows,String sha){this.slot=slot;this.rows=rows;sha256=sha;}
        public String summary(){return "Verified graph slot "+slot+", "+rows+
            " linked XY rows\nSource CSV SHA-256: "+sha256;}
    }
    public static Receipt verify(AdvancedStudyExperiment.Result approved,
                                 AdvancedLinkedWorkbook worksheet,int zeroBasedSlot){
        if(approved==null||worksheet==null||zeroBasedSlot<0||zeroBasedSlot>=4)
            throw new IllegalArgumentException("Missing approved study, worksheet or valid graph slot");
        String csv=AdvancedStudyDatasetBook.canonicalCsv(approved.csv);
        if(!csv.equals(approved.csv))throw new IllegalArgumentException("Noncanonical approved study");
        String[] records=csv.trim().split("\n",-1);
        if(records.length-1!=approved.rows)throw new IllegalArgumentException("Study row count changed");
        int slot=zeroBasedSlot+1;
        for(int i=0;i<approved.rows;i++){
            String[] pair=records[i+1].split(",",-1);
            double expectedX=Double.parseDouble(pair[0]),expectedY=Double.parseDouble(pair[1]);
            String row=String.valueOf(i+2);
            String yAddress=String.valueOf((char)('B'+zeroBasedSlot))+row;
            String formula="=graphf("+slot+",A"+row+")";
            if(!worksheet.raw(yAddress).equalsIgnoreCase(formula))
                throw new IllegalArgumentException("Missing live selected graph formula at "+yAddress);
            checkNear(worksheet.evaluate("A"+row),expectedX,"X at row "+row);
            checkNear(worksheet.evaluate(yAddress),expectedY,"Y at "+yAddress);
        }
        return new Receipt(slot,approved.rows,sha256(csv));
    }
    private static void checkNear(double actual,double expected,String label){
        if(!Double.isFinite(actual)||!Double.isFinite(expected)||
            Math.abs(actual-expected)>2e-9*Math.max(1.0,Math.max(Math.abs(actual),Math.abs(expected))))
            throw new IllegalArgumentException("Linked study differs from approved preview: "+label);
    }
    /** Validation-only report. Flags malformed live cells but does not edit any. */
    public static String audit(AdvancedStudyDatasetBook datasets,AdvancedLinkedWorkbook worksheet,
                               EnhancedGraphWorkspace graph){
        if(datasets==null)throw new IllegalArgumentException("Dataset library unavailable");
        StringBuilder report=new StringBuilder("# ArcMath Advanced integrity audit\n\n");
        List<String> names=datasets.names();int total=0;
        report.append("Saved datasets: ").append(names.size()).append(" / 8\n");
        for(String name:names){
            String csv=AdvancedStudyDatasetBook.canonicalCsv(datasets.get(name));
            String[] lines=csv.trim().split("\n");int rows=lines.length-1;total+=rows;
            report.append("- ").append(name).append(": ").append(rows)
                .append(" rows, SHA-256 ").append(sha256(csv)).append("\n");
        }
        report.append("Verified saved XY rows: ").append(total).append("\n");
        if(worksheet==null){report.append("Linked worksheet: not loaded\n");return report.toString();}
        int formulas=0,errors=0;
        for(int row=2;row<=64;row++)for(char col='A';col<='E';col++){
            String addr=""+col+row;
            String raw=worksheet.raw(addr);
            if(raw.isEmpty())continue;
            if(raw.startsWith("="))formulas++;
            try{double value=worksheet.evaluate(addr);if(!Double.isFinite(value))errors++;}
            catch(RuntimeException invalid){errors++;}
        }
        report.append("Linked worksheet formulas (A2:E64): ").append(formulas).append("\n");
        report.append("Worksheet cells with invalid results: ").append(errors).append("\n");
        report.append("Graph functions: ").append(graph==null?0:graph.formulas().size()).append("\n");
        report.append("Status: ").append(errors==0?"PASS for checked values":"REVIEW flagged cells").append("\n");
        report.append("Scope: offline source/runtime consistency; NOT Casio hardware or desktop GUI parity.\n");
        return report.toString();
    }
    public static String sha256(String text){
        try{
            byte[] hash=MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder out=new StringBuilder();for(byte part:hash)out.append(String.format(Locale.ROOT,"%02x",part&255));
            return out.toString();
        }catch(NoSuchAlgorithmException e){throw new IllegalStateException("SHA-256 unavailable",e);}
    }
}
