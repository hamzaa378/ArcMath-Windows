package com.novacalc.app.math;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 * Genuine captured URL evidence, NOT a proprietary ClassPad assembler/decoder.
 * Symbols are numbered only when the observer entered their on-screen position.
 * Never infer QR sequence completeness from URL syntax or field names.
 */
public final class CasioCaptureLedger {
    public static final int MAX_CAPTURE_COUNT=64;
    public static final String SCHEMA="arcmath-cw-capture/1";
    public static final class Capture {
        public final String raw, mode, note, sha256;
        public final int index, total;
        private Capture(String raw, String mode, int index, int total, String note) {
            this.raw=raw;this.mode=mode;this.index=index;this.total=total;this.note=note;
            this.sha256=hash(raw);
        }
    }
    private final List<Capture> entries=new ArrayList<>();
    public List<Capture> captures(){return Collections.unmodifiableList(entries);}
    public void clear(){entries.clear();}
    public Capture add(String raw,String mode,int index,int total,String note){
        // Avoid silently changing the captured bytes, including URL-encoding differences.
        if(raw==null || raw.length()>CasioClassWizLink.MAX_URL_LENGTH)throw new IllegalArgumentException("Invalid raw QR length");
        CasioClassWizLink.inspect(raw);
        if(mode==null||mode.length()>80||hasControl(mode)||note==null||note.length()>300||hasControl(note))
            throw new IllegalArgumentException("Mode or note is invalid");
        if((index==0)!=(total==0) || index<0 || total<0 || total>64 || index>total)
            throw new IllegalArgumentException("Use 0/0 for unknown QR position, or a valid index/total");
        if(entries.size()>=MAX_CAPTURE_COUNT)throw new IllegalArgumentException("Capture limit (64) reached");
        for(Capture prior:entries){
            if(prior.raw.equals(raw))throw new IllegalArgumentException("Duplicate raw QR capture");
            if(index>0&&prior.index==index&&prior.total==total&&prior.index>0)
                throw new IllegalArgumentException("Conflicting QR position; start a new capture set for another calculation");
            if(index>0&&prior.index>0&&prior.total!=total)
                throw new IllegalArgumentException("Mixed observed QR totals; separate the capture sessions");
        }
        Capture item=new Capture(raw,mode,index,total,note);
        entries.add(item);return item;
    }
    public boolean positionCoverageOnly(){
        if(entries.isEmpty())return false;
        int total=entries.get(0).total;
        if(total==0||entries.size()!=total)return false;
        boolean[] positions=new boolean[total];
        for(Capture item:entries){if(item.total!=total||item.index<1||positions[item.index-1])return false;positions[item.index-1]=true;}
        return true;
    }
    public String summary(){
        StringBuilder out=new StringBuilder("Captured genuine-ClassWiz QR URLs: ").append(entries.size());
        out.append("\nObserved QR positions complete: ").append(positionCoverageOnly()?"yes":"not established");
        out.append("\nThis is NOT proof of Casio multi-symbol decoding or acceptance.");
        for(int i=0;i<entries.size();i++){
            Capture c=entries.get(i);
            out.append("\n").append(i+1).append(". ").append(c.index==0?"position unknown":c.index+"/"+c.total)
                .append(" • ").append(c.mode).append(" • SHA-256 ").append(c.sha256.substring(0,16)).append("…");
        }
        return out.toString();
    }
    /** One portable, versioned JSON schema used by Android and the companion website. */
    public String toJson(){
        StringBuilder b=new StringBuilder("{\n  \"schema\": \""+SCHEMA+"\",\n  \"verification\": \"envelope-only\",\n  \"captures\": [");
        for(int i=0;i<entries.size();i++){
            Capture c=entries.get(i);
            if(i>0)b.append(',');
            b.append("\n    {\"raw\":").append(quote(c.raw))
             .append(",\"type\":\"casio-url\"")
             .append(",\"index\":").append(c.index).append(",\"total\":").append(c.total)
             .append(",\"mode\":").append(quote(c.mode)).append(",\"note\":").append(quote(c.note))
             .append(",\"sha256\":").append(quote(c.sha256)).append('}');
        }
        return b.append("\n  ]\n}\n").toString();
    }
    /** Private Android preference snapshot. Base64 protects delimiters but is not encryption. */
    public String saveLocal(){
        StringBuilder b=new StringBuilder("ARC-CW-LOCAL-1\n");
        for(Capture c:entries){
            b.append(c.index).append('|').append(c.total).append('|')
             .append(b64(c.mode)).append('|').append(b64(c.note)).append('|').append(b64(c.raw)).append('|').append(c.sha256).append('\n');
        }
        return b.toString();
    }
    public static CasioCaptureLedger loadLocal(String source){
        CasioCaptureLedger ledger=new CasioCaptureLedger();
        if(source==null||source.isEmpty())return ledger;
        if(source.length()>800000||!source.startsWith("ARC-CW-LOCAL-1\n"))
            throw new IllegalArgumentException("Unsupported local ledger version");
        String[] rows=source.split("\n",-1);
        if(rows.length>MAX_CAPTURE_COUNT+2)throw new IllegalArgumentException("Local capture limit exceeded");
        for(int i=1;i<rows.length;i++){
            if(rows[i].isEmpty())continue;
            String[] v=rows[i].split("\\|",-1);
            if(v.length!=6)throw new IllegalArgumentException("Corrupt local capture row");
            try{Capture record=ledger.add(unb64(v[4]),unb64(v[2]),Integer.parseInt(v[0]),Integer.parseInt(v[1]),unb64(v[3]));
                if(!record.sha256.equals(v[5]))throw new IllegalArgumentException("Local evidence fingerprint mismatch");}
            catch(RuntimeException ex){throw new IllegalArgumentException("Invalid saved capture " + i,ex);}
        }
        return ledger;
    }
    private static String b64(String s){return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
    private static String unb64(String s){return new String(Base64.getDecoder().decode(s),StandardCharsets.UTF_8);}
    private static boolean hasControl(String s){for(int i=0;i<s.length();i++)if(s.charAt(i)<32||s.charAt(i)==127)return true;return false;}
    public static String hash(String raw){
        try{
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder b=new StringBuilder();for(byte c:digest)b.append(String.format(java.util.Locale.ROOT,"%02x",c&255));
            return b.toString();
        }catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
    }
    private static String quote(String s){
        StringBuilder b=new StringBuilder("\"");
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            switch(c){case '"':b.append("\\\"");break;case '\\':b.append("\\\\");break;
                case '\n':b.append("\\n");break;case '\r':b.append("\\r");break;case '\t':b.append("\\t");break;
                default:if(c<32)b.append(String.format(java.util.Locale.ROOT,"\\u%04x",(int)c));else b.append(c);}
        }
        return b.append('"').toString();
    }
}
