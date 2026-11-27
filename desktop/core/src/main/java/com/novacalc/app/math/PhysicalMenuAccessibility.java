package com.novacalc.app.math;

/** Short, deterministic accessibility summaries for a painted LCD menu. */
public final class PhysicalMenuAccessibility {
    private PhysicalMenuAccessibility() {}
    public static String summary(String title,String[] labels,boolean[] submenus,int selected){
        if(title==null||labels==null||labels.length==0||selected<0||selected>=labels.length)
            throw new IllegalArgumentException("Invalid visible menu selection");
        if(submenus==null||submenus.length!=labels.length)
            throw new IllegalArgumentException("Menu/submenu mismatch");
        String name=labels[selected]==null?"":labels[selected].trim();
        return title+" menu. Item "+(selected+1)+" of "+labels.length+": "+name+". "
                +(submenus[selected]?"Opens submenu.":"Selects item.")
                +" Use arrows to navigate, then OK or EXE to select.";
    }
}
