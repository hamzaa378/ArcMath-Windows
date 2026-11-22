package com.novacalc.app.math;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.CRC32;

/** Portable, bounded, integrity-checked Advanced-only workspace snapshot.
 * All three mathematical views are committed by the Activity only AFTER
 * all parts have been decoded and validated against temporary instances.
 * No physical calculator state, Ans, key history or hardware settings. */
public final class AdvancedWorkspaceArchive {
    private static final int MAGIC=0x41575331; // AWS1
    private static final int MAGIC2=0x41575332; // AWS2, adds persistent geometric constraints
    private static final int MAX_ARCHIVE=650000;
    public final String graph,geometry,worksheet,script,lastResult,geometryRules;
    private AdvancedWorkspaceArchive(String graph,String geometry,String worksheet,String script,String lastResult){
        this.graph=graph;this.geometry=geometry;this.worksheet=worksheet;
        this.script=script;this.lastResult=lastResult;this.geometryRules="";
    }
    private AdvancedWorkspaceArchive(String graph,String geometry,String worksheet,String script,String lastResult,String rules){
        this.graph=graph;this.geometry=geometry;this.worksheet=worksheet;
        this.script=script;this.lastResult=lastResult;geometryRules=rules;
    }
    private static void write(DataOutputStream out,String text,int limit)throws IOException{
        if(text==null)text="";
        byte[] bytes=text.getBytes(StandardCharsets.UTF_8);
        if(bytes.length>limit)throw new IllegalArgumentException("Advanced workspace section too large");
        out.writeInt(bytes.length);out.write(bytes);
    }
    private static String read(DataInputStream in,int limit)throws IOException{
        int length=in.readInt();if(length<0||length>limit||length>in.available())
            throw new IllegalArgumentException("Workspace section length invalid");
        byte[] bytes=new byte[length];in.readFully(bytes);
        return new String(bytes,StandardCharsets.UTF_8);
    }
    public static String pack(String graph,String geometry,String worksheet,String script,String lastResult){
        return packVersion(graph,geometry,worksheet,script,lastResult,"",false);
    }
    public static String pack(String graph,String geometry,String worksheet,String script,String lastResult,String geometryRules){
        if(geometryRules==null||geometryRules.isEmpty())return pack(graph,geometry,worksheet,script,lastResult);
        return packVersion(graph,geometry,worksheet,script,lastResult,geometryRules,true);
    }
    private static String packVersion(String graph,String geometry,String worksheet,String script,String lastResult,
                                      String geometryRules,boolean newer){
        try{
            ByteArrayOutputStream buffer=new ByteArrayOutputStream();
            DataOutputStream out=new DataOutputStream(buffer);out.writeInt(newer?MAGIC2:MAGIC);
            write(out,graph,24000);write(out,geometry,45000);
            write(out,worksheet,500000);write(out,script,16000);write(out,lastResult,4000);
            if(newer)write(out,geometryRules,65000);
            out.flush();byte[] bytes=buffer.toByteArray();
            if(bytes.length>MAX_ARCHIVE)throw new IllegalArgumentException("Workspace too large");
            CRC32 crc=new CRC32();crc.update(bytes);
            return (newer?"AWS2:":"AWS1:")+Long.toHexString(crc.getValue())+":"+
                    Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        }catch(IOException failure){throw new IllegalStateException("Cannot encode workspace",failure);}
    }
    public static AdvancedWorkspaceArchive unpack(String text){
        if(text==null||text.length()>920000||!(text.startsWith("AWS1:")||text.startsWith("AWS2:")))
            throw new IllegalArgumentException("Unknown Advanced workspace snapshot");
        try{
            String[] parts=text.split(":",3);
            if(parts.length!=3)throw new IllegalArgumentException("Truncated workspace snapshot");
            byte[] bytes=Base64.getUrlDecoder().decode(parts[2]);
            if(bytes.length>MAX_ARCHIVE)throw new IllegalArgumentException("Workspace too large");
            CRC32 crc=new CRC32();crc.update(bytes);
            if(crc.getValue()!=Long.parseUnsignedLong(parts[1],16))
                throw new IllegalArgumentException("Workspace checksum mismatch");
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
            int magic=in.readInt();boolean newer=magic==MAGIC2;
            if(magic!=MAGIC&&!newer)throw new IllegalArgumentException("Unsupported workspace version");
            if(newer!=text.startsWith("AWS2:"))throw new IllegalArgumentException("Workspace prefix/version mismatch");
            String graph=read(in,24000),geometry=read(in,45000),sheet=read(in,500000),
                script=read(in,16000),last=read(in,4000);
            AdvancedWorkspaceArchive result=new AdvancedWorkspaceArchive(graph,geometry,sheet,script,last,
                newer?read(in,65000):"");
            if(in.available()!=0)throw new IllegalArgumentException("Trailing workspace bytes");
            return result;
        }catch(IOException|IllegalArgumentException error){
            throw new IllegalArgumentException("Invalid Advanced archive: "+error.getMessage(),error);
        }
    }
}
