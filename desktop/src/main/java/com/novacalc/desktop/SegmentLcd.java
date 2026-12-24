package com.novacalc.desktop;
import java.awt.*;
import javax.swing.*;
/** Desktop numeric display painter. The original text remains accessible. */
final class SegmentLcd extends JLabel {
    private static final int[] MASK={63,6,91,79,102,109,125,7,127,111};
    private static final int[][] POLY={{5,0,25,0,29,4,25,8,5,8,1,4},{26,6,30,10,30,28,26,32,22,28,22,10},{26,34,30,38,30,56,26,60,22,56,22,38},{5,58,25,58,29,62,25,66,5,66,1,62},{4,34,8,38,8,56,4,60,0,56,0,38},{4,6,8,10,8,28,4,32,0,28,0,10},{5,29,25,29,29,33,25,37,5,37,1,33}};
    SegmentLcd(){super("",SwingConstants.RIGHT);}
    private boolean blinkHidden;
    void setBlinkHidden(boolean value){if(blinkHidden!=value){blinkHidden=value;repaint();}}
    private static int advance(char c){return c=='.'||c==','||c=='\''?10:c==' '?12:36;}
    @Override protected void paintComponent(Graphics raw){
        if(blinkHidden)return;
        String value=getText();if(value==null||value.isEmpty()||!value.matches("[0-9.,\' E−-]+")){super.paintComponent(raw);return;}
        int width=0;for(char c:value.toCharArray())width+=advance(c);
        Insets in=getInsets();double scale=Math.min((getWidth()-in.left-in.right-4.0)/Math.max(1,width),(getHeight()-in.top-in.bottom-4.0)/70.0);
        if(scale<=0)return;
        Graphics2D g=(Graphics2D)raw.create();try{
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.translate(getWidth()-in.right-2-width*scale,(getHeight()-70*scale)/2);g.scale(scale,scale);g.setColor(getForeground());
            for(char c:value.toCharArray()){
                if(c=='\''){g.fillRect(1,5,5,9);g.fillPolygon(new int[]{1,6,1},new int[]{14,14,20},3);}
                else if(c=='.'||c==','){g.fillRect(1,61,6,6);if(c==',')g.fillPolygon(new int[]{4,8,2},new int[]{65,65,70},3);}
                else if(c!=' '){int mask=c=='-'||c=='−'?64:c=='E'?121:MASK[c-'0'];for(int j=0;j<7;j++)if((mask&(1<<j))!=0){int[] a=POLY[j],x=new int[a.length/2],y=x.clone();for(int k=0;k<x.length;k++){x[k]=a[2*k];y[k]=a[2*k+1];}g.fillPolygon(x,y,x.length);}}
                g.translate(advance(c),0);
            }
        }finally{g.dispose();}
    }
}
