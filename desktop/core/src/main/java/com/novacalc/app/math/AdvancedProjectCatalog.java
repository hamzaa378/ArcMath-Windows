package com.novacalc.app.math;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Checksummed, bounded named Advanced workspace snapshots. Loading and editing
 * the catalog never modifies the running workspace: the UI must validate and
 * confirm AdvancedWorkspaceImport before replacing any current state. */
public final class AdvancedProjectCatalog {
    public static final int MAX_PROJECTS=6, MAX_SNAPSHOT_LENGTH=200000;
    public static final int MAX_CATALOG_LENGTH=1800000;
    private final LinkedHashMap<String,String> projects=new LinkedHashMap<>();
    public int count(){return projects.size();}
    public List<String> names(){return new ArrayList<>(projects.keySet());}
    private static String checkedName(String name){
        if(name==null||!name.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,39}"))
            throw new IllegalArgumentException("Project name: 1–40 letters, digits, spaces, '_' or '-'");
        return name;
    }
    private static void checkedSnapshot(String state){
        if(state==null||state.isEmpty()||state.length()>MAX_SNAPSHOT_LENGTH)
            throw new IllegalArgumentException("Project snapshot exceeds the 200K limit");
        AdvancedWorkspaceArchive.unpack(state);
    }
    /** Transactional save: validates and size-checks a candidate copy. */
    public void put(String name,String snapshot){
        name=checkedName(name);checkedSnapshot(snapshot);
        LinkedHashMap<String,String> candidate=new LinkedHashMap<>(projects);
        if(!candidate.containsKey(name)&&candidate.size()>=MAX_PROJECTS)
            throw new IllegalArgumentException("Maximum six named projects");
        candidate.put(name,snapshot);
        if(serialize(candidate).length()>MAX_CATALOG_LENGTH)
            throw new IllegalArgumentException("Named projects exceed the storage budget");
        projects.clear();projects.putAll(candidate);
    }
    public String get(String name){
        String s=projects.get(checkedName(name));
        if(s==null)throw new IllegalArgumentException("Named project not found");
        return s;
    }
    public void remove(String name){
        if(projects.remove(checkedName(name))==null)
            throw new IllegalArgumentException("Named project not found");
    }
    public void rename(String existing,String newer){
        existing=checkedName(existing);newer=checkedName(newer);
        if(!projects.containsKey(existing))throw new IllegalArgumentException("Named project not found");
        if(!existing.equals(newer)&&projects.containsKey(newer))throw new IllegalArgumentException("Name already exists");
        LinkedHashMap<String,String> next=new LinkedHashMap<>();
        for(Map.Entry<String,String> item:projects.entrySet())
            next.put(item.getKey().equals(existing)?newer:item.getKey(),item.getValue());
        projects.clear();projects.putAll(next);
    }
    private static String digest(String data){
        try{
            byte[] bytes=MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder b=new StringBuilder();
            for(byte value:bytes)b.append(String.format(java.util.Locale.ROOT,"%02x",value&255));
            return b.toString();
        }catch(Exception e){throw new IllegalStateException("SHA-256 missing",e);}
    }
    private static String serialize(Map<String,String> map){
        StringBuilder b=new StringBuilder("APC1\n").append(map.size()).append('\n');
        for(Map.Entry<String,String> entry:map.entrySet()){
            b.append(Base64.getEncoder().encodeToString(entry.getKey().getBytes(StandardCharsets.UTF_8)));
            b.append(':').append(Base64.getEncoder().encodeToString(entry.getValue().getBytes(StandardCharsets.UTF_8)));
            b.append('\n');
        }
        String payload=b.toString();return payload+digest(payload);
    }
    public String save(){String state=serialize(projects);
        if(state.length()>MAX_CATALOG_LENGTH)throw new IllegalArgumentException("Catalog too large");
        return state;
    }
    public static AdvancedProjectCatalog load(String text){
        AdvancedProjectCatalog catalog=new AdvancedProjectCatalog();
        if(text==null||text.isEmpty())return catalog;
        if(text.length()>MAX_CATALOG_LENGTH||!text.startsWith("APC1\n")||text.length()<70)
            throw new IllegalArgumentException("Unknown project catalog");
        String payload=text.substring(0,text.length()-64);
        if(!digest(payload).equals(text.substring(text.length()-64)))
            throw new IllegalArgumentException("Named project catalog checksum mismatch");
        String[] lines=payload.split("\n",-1);
        int count;
        try{count=Integer.parseInt(lines[1]);}catch(NumberFormatException ex){throw new IllegalArgumentException("Corrupted project count",ex);}
        if(count<0||count>MAX_PROJECTS||lines.length!=count+3||!lines[count+2].isEmpty())
            throw new IllegalArgumentException("Invalid project catalog structure");
        for(int i=0;i<count;i++){
            String[] parts=lines[2+i].split(":",-1);
            if(parts.length!=2)throw new IllegalArgumentException("Corrupted project entry");
            try{
                String name=new String(Base64.getDecoder().decode(parts[0]),StandardCharsets.UTF_8);
                String snapshot=new String(Base64.getDecoder().decode(parts[1]),StandardCharsets.UTF_8);
                name=checkedName(name);checkedSnapshot(snapshot);
                if(catalog.projects.putIfAbsent(name,snapshot)!=null)
                    throw new IllegalArgumentException("Duplicate named project");
            }catch(IllegalArgumentException bad){throw new IllegalArgumentException("Invalid project "+(i+1),bad);}
        }
        return catalog;
    }
}
