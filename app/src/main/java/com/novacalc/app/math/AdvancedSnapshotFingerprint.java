package com.novacalc.app.math;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/** Human-readable read-only provenance for an Advanced workspace snapshot.
 * Unlike AWS CRC32, SHA-256 is for comparing saved snapshots, not signature verification. */
public final class AdvancedSnapshotFingerprint {
    private AdvancedSnapshotFingerprint() {}
    public static String sha256(String archive){
        AdvancedWorkspaceArchive.unpack(archive); // Reject malformed snapshots first.
        try{
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(archive.getBytes(StandardCharsets.UTF_8));
            StringBuilder s=new StringBuilder(64);
            for(byte b:digest)s.append(String.format(Locale.ROOT,"%02x",b&255));return s.toString();
        }catch(NoSuchAlgorithmException impossible){throw new IllegalStateException("SHA-256 unavailable",impossible);}
    }
    public static String description(String archive){
        AdvancedWorkspaceArchive a=AdvancedWorkspaceArchive.unpack(archive);
        return "Snapshot type: "+(archive.startsWith("AWS2:")?"AWS2":"AWS1")+"\n"+
            "Snapshot length: "+archive.length()+" chars\n"+
            "Graph payload: "+a.graph.length()+" chars\n"+
            "Geometry payload: "+a.geometry.length()+" chars\n"+
            "Linked worksheet payload: "+a.worksheet.length()+" chars\n"+
            "Script payload: "+a.script.length()+" chars\n"+
            "Construction rules: "+a.geometryRules.length()+" chars\n"+
            "SHA-256: "+sha256(archive)+"\n"+
            "Fingerprint identifies these exact bytes; it is not an authenticity signature.";
    }
}
