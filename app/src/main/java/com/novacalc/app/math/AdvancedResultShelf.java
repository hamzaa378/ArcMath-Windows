package com.novacalc.app.math;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Bounded in-session results from Advanced editors; physical calculators never write here. */
public final class AdvancedResultShelf {
    private final ArrayDeque<String> recent=new ArrayDeque<>();
    public void add(String label,String value){
        if(value==null||value.trim().isEmpty())return;
        String safeLabel=label==null?"Result":label.replace('\n',' ').trim();
        String entry=safeLabel+"\n"+value;
        if(entry.length()>4000)entry=entry.substring(0,4000)+"…";
        if(recent.size()==12)recent.removeFirst();recent.addLast(entry);
    }
    public String latest(){return recent.isEmpty()?"":recent.peekLast();}
    public List<String> entries(){return new ArrayList<>(recent);}
    public int size(){return recent.size();}
    public void clear(){recent.clear();}
}
