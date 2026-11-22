package com.novacalc.app.math;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.zip.CRC32;

/** Advanced-only constraint-aware scene. Rules persist and are re-solved after
 * a constrained drag. Operations are immutable and all failures are atomic.
 * This is local Gauss-Newton, not a global geometric solver. */
public final class AdvancedPersistentConstraints {
    public final AdvancedGeometryScene scene;
    public final String rules;
    // Snapshot prevents external in-place scene mutations from silently
    // invalidating previously verified persistent constraints.
    private final String solvedSnapshot;
    public String sceneSnapshot(){return solvedSnapshot;}
    public AdvancedPersistentConstraints rollback(){return new AdvancedPersistentConstraints(
        AdvancedGeometryScene.load(solvedSnapshot),rules);}
    private static final String PREFIX = "AGCP1:";
    private AdvancedPersistentConstraints(AdvancedGeometryScene s,String r){scene=s;rules=r;solvedSnapshot=s.save();}
    public static AdvancedPersistentConstraints create(AdvancedGeometryScene source,String rules){
        if(source==null||rules==null||rules.trim().isEmpty()||rules.length()>5000)
            throw new IllegalArgumentException("Enter nonempty geometry constraints (up to 5000 characters)");
        AdvancedGeometryConstraints.Solution result=AdvancedGeometryConstraints.solve(source,rules);
        return new AdvancedPersistentConstraints(result.scene,rules.trim());
    }
    public AdvancedPersistentConstraints move(String point,double x,double y){
        if(!scene.isEditablePoint(point))throw new IllegalArgumentException("Only independent points can be moved");
        if(!Double.isFinite(x)||!Double.isFinite(y))throw new IllegalArgumentException("Finite coordinates required");
        AdvancedGeometryScene candidate=AdvancedGeometryScene.load(scene.save());
        candidate.putPoint(point,x,y);
        // The dragged point must remain at the requested location; every other
        // adjustable point may move to maintain the saved constraints.
        String augmented=rules+"\nFIX "+point+" "+Double.toString(x)+" "+Double.toString(y);
        AdvancedGeometryConstraints.Solution solved=AdvancedGeometryConstraints.solve(candidate,augmented);
        AdvancedGeometryScene.Point moved=solved.scene.point(point);
        if(Math.hypot(moved.x-x,moved.y-y)>3e-5)
            throw new IllegalArgumentException("The requested drag conflicts with a fixed constraint");
        return new AdvancedPersistentConstraints(solved.scene,rules);
    }
    public AdvancedPersistentConstraints reapply(AdvancedGeometryScene changed){return create(changed,rules);}
    public String summary(){return "Active geometry rules:\n"+rules+"\n"+scene.report();}
    public String save(){
        if(!solvedSnapshot.equals(scene.save()))
            throw new IllegalArgumentException("Construction changed without resolving saved constraints");
        try{
            ByteArrayOutputStream stream=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(stream);
            out.writeUTF("AGCP1");write(out,scene.save(),50000);write(out,rules,5000);out.flush();
            byte[] bytes=stream.toByteArray();CRC32 crc=new CRC32();crc.update(bytes);
            return PREFIX+Long.toHexString(crc.getValue())+":"+Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        }catch(IOException ex){throw new IllegalStateException(ex);}
    }
    private static void write(DataOutputStream out,String content,int limit)throws IOException{
        byte[] data=content.getBytes(StandardCharsets.UTF_8);
        if(data.length>limit)throw new IllegalArgumentException("Constraint snapshot too large");
        out.writeInt(data.length);out.write(data);
    }
    private static String read(DataInputStream in,int limit)throws IOException{
        int n=in.readInt();if(n<0||n>limit||n>in.available())throw new IllegalArgumentException("Invalid snapshot section");
        byte[] data=new byte[n];in.readFully(data);return new String(data,StandardCharsets.UTF_8);
    }
    public static AdvancedPersistentConstraints load(String text){
        if(text==null||text.length()>82000||!text.startsWith(PREFIX))throw new IllegalArgumentException("Invalid constraint project");
        try{
            String[] parts=text.split(":",3);if(parts.length!=3)throw new IllegalArgumentException("Truncated project");
            byte[] bytes=Base64.getUrlDecoder().decode(parts[2]);CRC32 crc=new CRC32();crc.update(bytes);
            if(crc.getValue()!=Long.parseUnsignedLong(parts[1],16))throw new IllegalArgumentException("Constraint project checksum mismatch");
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
            if(!"AGCP1".equals(in.readUTF()))throw new IllegalArgumentException("Unsupported constraint version");
            AdvancedGeometryScene geometry=AdvancedGeometryScene.load(read(in,50000));String spec=read(in,5000);
            if(in.available()!=0)throw new IllegalArgumentException("Trailing project data");
            // Re-solve to reject a snapshot that cannot satisfy its own rules.
            AdvancedPersistentConstraints checked=create(geometry,spec);
            return checked;
        }catch(IOException|IllegalArgumentException fail){throw new IllegalArgumentException("Invalid geometry project: "+fail.getMessage(),fail);}
    }
}
