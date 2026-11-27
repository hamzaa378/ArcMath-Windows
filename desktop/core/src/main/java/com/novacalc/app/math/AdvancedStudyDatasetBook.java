package com.novacalc.app.math;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/** Advanced-only portable, authenticated catalog of small, finite XY datasets.
 * This never writes CW Spreadsheet, calculator memories, or physical keymaps. */
public final class AdvancedStudyDatasetBook {
    public static final int MAX_DATASETS=8, MAX_ROWS=63;
    private static final int MAX_BYTES=150000;
    private final LinkedHashMap<String,String> data=new LinkedHashMap<>();
    public List<String> names(){return new ArrayList<>(data.keySet());}
    public int count(){return data.size();}
    private static String name(String name){
        if(name==null||!name.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,29}"))
            throw new IllegalArgumentException("Dataset name must be 1–30 safe characters");
        return name;
    }
    public static String canonicalCsv(String csv){
        if(csv==null||csv.length()>25000)throw new IllegalArgumentException("XY CSV is empty or too large");
        String[] raw=csv.replace("\r","").trim().split("\n",-1);
        int first=0;
        if(raw.length>0&&(raw[0].trim().equalsIgnoreCase("x,y")||raw[0].trim().equalsIgnoreCase("A,B")))first=1;
        int rows=raw.length-first;
        if(rows<2||rows>MAX_ROWS)throw new IllegalArgumentException("XY data requires 2–63 rows");
        StringBuilder b=new StringBuilder("x,y\n");
        for(int i=first;i<raw.length;i++){
            String[] pair=raw[i].split(",",-1);
            if(pair.length!=2)throw new IllegalArgumentException("Exactly two numeric columns required on row "+(i+1));
            double x,y;
            try{x=Double.parseDouble(pair[0].trim());y=Double.parseDouble(pair[1].trim());}
            catch(NumberFormatException e){throw new IllegalArgumentException("Non-numeric data on row "+(i+1));}
            if(!Double.isFinite(x)||!Double.isFinite(y)||Math.abs(x)>1e12||Math.abs(y)>1e12)
                throw new IllegalArgumentException("Nonfinite or out-of-range data on row "+(i+1));
            b.append(Double.toString(x)).append(',').append(Double.toString(y)).append('\n');
        }
        return b.toString();
    }
    public void put(String key,String csv){
        name(key);String normalized=canonicalCsv(csv);
        if(!data.containsKey(key)&&data.size()>=MAX_DATASETS)throw new IllegalArgumentException("Dataset library is full (8)");
        data.put(key,normalized);
    }
    public String get(String key){String found=data.get(name(key));if(found==null)throw new IllegalArgumentException("Dataset not found");return found;}
    public void remove(String key){if(data.remove(name(key))==null)throw new IllegalArgumentException("Dataset not found");}
    public static String fromWorkbook(AdvancedLinkedWorkbook sheet,int rows){
        if(sheet==null||rows<2||rows>MAX_ROWS)throw new IllegalArgumentException("2–63 worksheet rows required");
        StringBuilder csv=new StringBuilder("x,y\n");
        for(int i=2;i<rows+2;i++){
            String a="A"+i,b="B"+i;
            if(sheet.raw(a).isEmpty()||sheet.raw(b).isEmpty())
                throw new IllegalArgumentException("Incomplete XY row "+i);
            double x=sheet.evaluate(a),y=sheet.evaluate(b);
            if(!Double.isFinite(x)||!Double.isFinite(y))throw new IllegalArgumentException("Invalid XY row "+i);
            csv.append(x).append(',').append(y).append('\n');
        }
        return canonicalCsv(csv.toString());
    }
    public String save(){
        try{
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);
            out.writeInt(1);out.writeInt(data.size());
            for(Map.Entry<String,String> item:data.entrySet()){
                out.writeUTF(item.getKey());out.writeUTF(item.getValue());
            }out.flush();byte[] raw=bytes.toByteArray();if(raw.length>MAX_BYTES)throw new IllegalArgumentException("Dataset library too large");
            return "ADSB1:"+Base64.getEncoder().encodeToString(raw)+":"+hex(raw);
        }catch(IOException e){throw new IllegalStateException("Cannot save datasets",e);}
    }
    public static AdvancedStudyDatasetBook load(String snapshot){
        AdvancedStudyDatasetBook result=new AdvancedStudyDatasetBook();
        if(snapshot==null||snapshot.isEmpty())return result;
        if(snapshot.length()>MAX_BYTES*2||!snapshot.startsWith("ADSB1:"))throw new IllegalArgumentException("Unsupported dataset bundle");
        try{
            String[] parts=snapshot.substring(6).split(":",-1);
            if(parts.length!=2)throw new IllegalArgumentException("Invalid dataset envelope");
            byte[] raw=Base64.getDecoder().decode(parts[0]);
            if(raw.length>MAX_BYTES||!hex(raw).equals(parts[1]))throw new IllegalArgumentException("Dataset integrity check failed");
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(raw));
            if(in.readInt()!=1)throw new IllegalArgumentException("Unsupported dataset version");
            int count=in.readInt();if(count<0||count>MAX_DATASETS)throw new IllegalArgumentException("Invalid dataset count");
            for(int i=0;i<count;i++){
                String key=in.readUTF(),csv=in.readUTF();
                if(result.data.containsKey(key))throw new IllegalArgumentException("Duplicate dataset name");
                if(!canonicalCsv(csv).equals(csv))throw new IllegalArgumentException("Noncanonical dataset");
                result.put(key,csv);
            }
            if(in.available()!=0)throw new IllegalArgumentException("Trailing dataset bytes");
            return result;
        }catch(IOException|IllegalArgumentException e){throw new IllegalArgumentException("Invalid dataset bundle: "+e.getMessage());}
    }
    private static String hex(byte[] bytes){
        try{byte[] hash=MessageDigest.getInstance("SHA-256").digest(bytes);StringBuilder b=new StringBuilder();
            for(byte part:hash)b.append(String.format(Locale.ROOT,"%02x",part&255));return b.toString();}
        catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
}
