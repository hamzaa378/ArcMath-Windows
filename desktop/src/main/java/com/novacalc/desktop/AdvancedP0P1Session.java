package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Desktop counterpart of Android 4.21.40-44 P0/P1 actions.
 * Uses the unchanged Android numerical engines, validates a preview before
 * committing an Advanced-only graph/workbook/dataset transaction and stores
 * an authenticated snapshot. Physical-mode registers are never touched. */
public final class AdvancedP0P1Session {
    private static final String PREFIX="APST1:";
    private static final int LIMIT=500_000;
    private final AdvancedStudioGraphSession graphs;
    private final Path stateFile;
    private AdvancedStudyDatasetBook datasets=new AdvancedStudyDatasetBook();
    private AdvancedStudyExperiment.Result approved;
    private String template="a*x^2", datasetName="Study 1", recoveryWarning="",receipt="";
    private double parameter=2,start=-3,end=3;
    private int rows=21,slot=1;

    public AdvancedP0P1Session(AdvancedStudioGraphSession graphs,Path file){
        if(graphs==null||file==null)throw new IllegalArgumentException("Advanced session and path required");
        this.graphs=graphs;stateFile=file;
        if(Files.isRegularFile(file)){
            try{restore(Files.readString(file,StandardCharsets.UTF_8));}
            catch(IOException|RuntimeException invalid){
                recoveryWarning="Saved Advanced studies failed integrity validation; old data remains in " +file.getFileName()+". " +invalid.getMessage();
                // Never delete, truncate or overwrite untrusted persisted data during recovery.
            }
        }
    }
    public String recoveryWarning(){return recoveryWarning;}
    public String lastReceipt(){return receipt;}
    public AdvancedStudioGraphSession graphs(){return graphs;}
    public AdvancedStudyDatasetBook datasets(){return datasets;}
    public AdvancedStudyExperiment.Result approved(){return approved;}
    public AdvancedStudyExperiment.Result preview(String function,double a,double from,double to,int count,int graphSlot,String name){
        if(graphSlot<1||graphSlot>4)throw new IllegalArgumentException("Graph slot must be 1–4");
        AdvancedStudyExperiment.Result candidate=AdvancedStudyExperiment.sample(function,a,from,to,count,graphs.angle(),graphs.variables());
        AdvancedStudyDatasetBook clone=AdvancedStudyDatasetBook.load(datasets.save());
        clone.put(name,candidate.csv); // enforce library space and safe name before Apply
        template=function;parameter=a;start=from;end=to;rows=count;slot=graphSlot;datasetName=name;
        approved=candidate;return candidate;
    }
    public AdvancedStudyExperiment.Result slide(double nextParameter){
        if(approved==null)throw new IllegalStateException("Preview a study before changing its parameter");
        return preview(template,nextParameter,start,end,rows,slot,datasetName);
    }
    public AdvancedStudyCommitGate.Receipt apply(){
        if(approved==null)throw new IllegalStateException("Preview must be approved before Apply");
        EnhancedGraphWorkspace current=graphs.graph();
        EnhancedGraphWorkspace candidate=current.formulas().isEmpty()&&current.extraPlotLabels().isEmpty()?
            new EnhancedGraphWorkspace(graphs.angle(),graphs.variables()):
            EnhancedGraphWorkspace.restoreState(current.saveState(),graphs.variables());
        if(slot-1>candidate.formulas().size())
            throw new IllegalArgumentException("Select an existing graph slot or the next empty one");
        if(slot-1==candidate.formulas().size())candidate.add(approved.expression);
        else candidate.replace(slot-1,approved.expression);
        candidate.requireVisible(slot-1);candidate.scene();
        AdvancedLinkedWorkbook sheet=new AdvancedLinkedWorkbook(candidate);
        sheet.sampleGraph(start,end,rows);
        AdvancedStudyCommitGate.Receipt verified=AdvancedStudyCommitGate.verify(approved,sheet,slot-1);
        AdvancedStudyDatasetBook newData=AdvancedStudyDatasetBook.load(datasets.save());
        newData.put(datasetName,approved.csv);
        String nextReceipt=verified.summary();
        // Durable candidate is written before changing the active graph or workbook.
        String snapshot=encode(candidate,sheet,newData,nextReceipt);
        atomicWrite(snapshot);
        graphs.installLinkedStudy(candidate,sheet);
        datasets=newData;receipt=nextReceipt;recoveryWarning="";
        return verified;
    }
    public String integrityAudit(){return AdvancedStudyCommitGate.audit(datasets,graphs.notebook(),graphs.graph());}
    public AdvancedBatchEvaluator.Result batch(String function,String values){
        return AdvancedBatchEvaluator.evaluate(function,values,graphs.angle(),graphs.variables());
    }
    public void saveDataset(String name,String csv){
        AdvancedStudyDatasetBook next=AdvancedStudyDatasetBook.load(datasets.save());next.put(name,csv);
        atomicWrite(encode(graphs.graph(),graphs.notebook(),next,receipt));datasets=next;recoveryWarning="";
    }
    public void removeDataset(String name){
        AdvancedStudyDatasetBook next=AdvancedStudyDatasetBook.load(datasets.save());next.remove(name);
        atomicWrite(encode(graphs.graph(),graphs.notebook(),next,receipt));datasets=next;recoveryWarning="";
    }
    public String exportDataset(String name){return datasets.get(name);}
    public String exportBundle(){return datasets.save();}
    public void importBundle(String bundle){
        AdvancedStudyDatasetBook checked=AdvancedStudyDatasetBook.load(bundle);
        atomicWrite(encode(graphs.graph(),graphs.notebook(),checked,receipt));datasets=checked;recoveryWarning="";
    }
    public void saveWorksheetDataset(String name,int count){saveDataset(name,AdvancedStudyDatasetBook.fromWorkbook(graphs.notebook(),count));}
    private static String hex(byte[] data){
        try{
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder sb=new StringBuilder();for(byte b:digest)sb.append(String.format(Locale.ROOT,"%02x",b&255));return sb.toString();
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    // DataOutputStream.writeUTF truncates the maximum payload for one field to
    // 65,535 bytes. A supported 63-row linked workbook may exceed that limit.
    // APST1 envelope v2 uses explicit bounded UTF-8 fields. Reading v1 keeps
    // any test/development snapshots created before the improvement usable.
    private static void writeField(DataOutputStream out,String value)throws IOException{
        byte[] bytes=value.getBytes(StandardCharsets.UTF_8);
        if(bytes.length>LIMIT)throw new IllegalArgumentException("Study field exceeds safe limit");
        out.writeInt(bytes.length);out.write(bytes);
    }
    private static String readField(DataInputStream in)throws IOException{
        int n=in.readInt();
        if(n<0||n>LIMIT||n>in.available())throw new IllegalArgumentException("Invalid snapshot field length");
        byte[] bytes=new byte[n];in.readFully(bytes);return new String(bytes,StandardCharsets.UTF_8);
    }
    private static String encode(EnhancedGraphWorkspace graph,AdvancedLinkedWorkbook sheet,AdvancedStudyDatasetBook book,String receipt){
        try{
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);
            out.writeInt(2);writeField(out,graph.saveState());writeField(out,sheet.save());
            writeField(out,book.save());writeField(out,receipt);out.flush();
            byte[] binary=bytes.toByteArray();if(binary.length>LIMIT)throw new IllegalArgumentException("Study snapshot too large");
            return PREFIX+Base64.getEncoder().encodeToString(binary)+":"+hex(binary);
        }catch(IOException ex){throw new IllegalStateException("Cannot encode Advanced study",ex);}
    }
    private void restore(String saved){
        if(saved==null||saved.length()>LIMIT*2||!saved.startsWith(PREFIX))throw new IllegalArgumentException("Unsupported Advanced study snapshot");
        String[] chunks=saved.substring(PREFIX.length()).split(":",-1);
        if(chunks.length!=2)throw new IllegalArgumentException("Invalid Advanced study envelope");
        try{
            byte[] bytes=Base64.getDecoder().decode(chunks[0]);
            if(bytes.length>LIMIT||!hex(bytes).equals(chunks[1]))throw new IllegalArgumentException("Advanced study checksum mismatch");
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
            int version=in.readInt();
            if(version!=1&&version!=2)throw new IllegalArgumentException("Unknown Advanced study version");
            String rawGraph=version==1?in.readUTF():readField(in);
            String rawSheet=version==1?in.readUTF():readField(in);
            String rawData=version==1?in.readUTF():readField(in);
            String storedReceipt=version==1?in.readUTF():readField(in);
            if(in.available()!=0)throw new IllegalArgumentException("Trailing bytes in study snapshot");
            EnhancedGraphWorkspace next=EnhancedGraphWorkspace.restoreState(rawGraph,graphs.variables());
            AdvancedLinkedWorkbook sheet=AdvancedLinkedWorkbook.load(rawSheet,next);
            AdvancedStudyDatasetBook book=AdvancedStudyDatasetBook.load(rawData);
            // Validate all occupied data before altering live graph/sheet.
            AdvancedStudyCommitGate.audit(book,sheet,next);
            graphs.installLinkedStudy(next,sheet);datasets=book;receipt=storedReceipt;
        }catch(IOException invalid){throw new IllegalArgumentException("Cannot decode saved Advanced study",invalid);}
    }
    private void atomicWrite(String content){
        if(!recoveryWarning.isEmpty())throw new IllegalStateException("Back up or repair the corrupt Advanced study snapshot before saving");
        try{
            Path parent=stateFile.toAbsolutePath().getParent();Files.createDirectories(parent);
            Path tmp=Files.createTempFile(parent,".arcmath-study-",".tmp");
            try{
                Files.writeString(tmp,content,StandardCharsets.UTF_8);
                try{Files.move(tmp,stateFile,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
                catch(AtomicMoveNotSupportedException ignored){Files.move(tmp,stateFile,StandardCopyOption.REPLACE_EXISTING);}
            }finally{Files.deleteIfExists(tmp);}
        }catch(IOException ex){throw new IllegalStateException("Could not persist Advanced study",ex);}
    }
}
