package com.novacalc.app.math;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Advanced-only persisted bounded checkpoints. Snapshots are complete AWS archives.
 * Import remains the caller's validated atomic operation, so cursor moves only after
 * a successful import. Never shared with any hardware calculator profile. */
public final class AdvancedWorkspaceHistory {
    public static final int MAX_CHECKPOINTS=12, MAX_SNAPSHOT_CHARS=200000, MAX_ARCHIVE_CHARS=1800000;
    private final ArrayList<String> snapshots=new ArrayList<>();
    private int cursor=-1;
    public int count(){return snapshots.size();}
    public int selectedIndex(){return cursor;}
    public boolean canUndo(){return cursor>0;}
    public boolean canRedo(){return cursor>=0&&cursor<snapshots.size()-1;}
    private static void validate(String snapshot){
        if(snapshot==null||snapshot.length()==0||snapshot.length()>MAX_SNAPSHOT_CHARS)
            throw new IllegalArgumentException("Workspace checkpoint must be nonempty and under 200K characters");
        AdvancedWorkspaceArchive.unpack(snapshot); // validate all checksums before keeping it
    }
    public boolean checkpoint(String snapshot){
        validate(snapshot);
        if(cursor>=0&&snapshots.get(cursor).equals(snapshot))return false;
        while(snapshots.size()>cursor+1)snapshots.remove(snapshots.size()-1);
        snapshots.add(snapshot);cursor=snapshots.size()-1;
        if(snapshots.size()>MAX_CHECKPOINTS){snapshots.remove(0);cursor--;}
        // Bound actual encoded SharedPreferences payload as well as count.
        // Prune old checkpoints first, never fail after mutating the index.
        while(snapshots.size()>1&&encodedLength()>MAX_ARCHIVE_CHARS){
            snapshots.remove(0);cursor--;
        }
        if(encodedLength()>MAX_ARCHIVE_CHARS){snapshots.clear();cursor=-1;
            throw new IllegalArgumentException("Current snapshot exceeds history storage budget");}
        return true;
    }
    public String previewUndo(){if(!canUndo())throw new IllegalStateException("No earlier checkpoint");return snapshots.get(cursor-1);}
    public String previewRedo(){if(!canRedo())throw new IllegalStateException("No later checkpoint");return snapshots.get(cursor+1);}
    public void confirmUndo(){if(!canUndo())throw new IllegalStateException("No earlier checkpoint");cursor--;}
    public void confirmRedo(){if(!canRedo())throw new IllegalStateException("No later checkpoint");cursor++;}
    private static String digest(String data){
        try{byte[] bytes=MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder s=new StringBuilder();for(byte b:bytes)s.append(String.format("%02x",b&255));return s.toString();}
        catch(Exception ex){throw new IllegalStateException("SHA-256 unavailable",ex);}
    }
    private int encodedLength(){
        int length=80;for(String snapshot:snapshots){
            length+=4*((snapshot.getBytes(StandardCharsets.UTF_8).length+2)/3)+1;
        }
        return length;
    }
    public String save(){
        StringBuilder content=new StringBuilder("AWH1\n").append(cursor).append('\n').append(snapshots.size()).append('\n');
        for(String snapshot:snapshots)content.append(Base64.getEncoder().encodeToString(snapshot.getBytes(StandardCharsets.UTF_8))).append('\n');
        String text=content.toString();if(text.length()>MAX_ARCHIVE_CHARS)throw new IllegalArgumentException("Checkpoint history storage limit");
        return text+digest(text);
    }
    public static AdvancedWorkspaceHistory load(String value){
        AdvancedWorkspaceHistory history=new AdvancedWorkspaceHistory();
        if(value==null||value.isEmpty())return history;
        if(value.length()>MAX_ARCHIVE_CHARS+64||!value.startsWith("AWH1\n")||value.length()<66)
            throw new IllegalArgumentException("Unknown or oversized Advanced history");
        String payload=value.substring(0,value.length()-64),checksum=value.substring(value.length()-64);
        if(!digest(payload).equals(checksum))throw new IllegalArgumentException("Checkpoint history checksum mismatch");
        String[] lines=payload.split("\n",-1);
        if(lines.length<4)throw new IllegalArgumentException("Truncated checkpoint history");
        int index,count;
        try{index=Integer.parseInt(lines[1]);count=Integer.parseInt(lines[2]);}
        catch(NumberFormatException bad){throw new IllegalArgumentException("Corrupted history index",bad);}
        if(count<0||count>MAX_CHECKPOINTS||index<-1||index>=count||lines.length!=count+4||
            (count==0&&index!=-1)||!lines[lines.length-1].isEmpty())
            throw new IllegalArgumentException("Invalid checkpoint history structure");
        for(int i=0;i<count;i++){
            String snapshot;
            try{snapshot=new String(Base64.getDecoder().decode(lines[i+3]),StandardCharsets.UTF_8);}
            catch(IllegalArgumentException bad){throw new IllegalArgumentException("Corrupted checkpoint "+(i+1),bad);}
            validate(snapshot);history.snapshots.add(snapshot);
        }
        history.cursor=index;return history;
    }
    public List<String> summaries(){
        ArrayList<String> result=new ArrayList<>();for(int i=0;i<snapshots.size();i++)
            result.add((i==cursor?"● ":"  ")+"Checkpoint "+(i+1)+" / "+snapshots.size());
        return result;
    }
}
