package com.novacalc.desktop;

/**
 * Desktop CW HOME cursor, matched against Android CalculatorSkin.homeMove.
 * The 13 app slots form a three-column grid with six visible slots per page.
 * The navigation logic intentionally retains Android's irregular final row.
 */
public final class CwHomeNavigation {
    private final int count;
    private int index;
    public CwHomeNavigation(int count) {
        if (count<1) throw new IllegalArgumentException("App count");
        this.count=count;
    }
    public int selected(){return index;}
    public int page(){return index/6;}
    public int pageStart(){return page()*6;}
    public int pageCount(){return (count+5)/6;}
    public void reset(){index=0;}
    public void choose(int value){
        if(value<0||value>=count)throw new IllegalArgumentException("Invalid HOME slot");
        index=value;
    }
    public void move(String key){
        if("LEFT".equals(key))index=Math.floorMod(index-1,count);
        else if("RIGHT".equals(key))index=(index+1)%count;
        else if("UP".equals(key)){
            if(index<3){
                int last=((count-1)/3)*3+index;
                index=last<count?last:last-3;
            }else index-=3;
        }else if("DOWN".equals(key))index=index+3<count?index+3:index%3;
    }
}
