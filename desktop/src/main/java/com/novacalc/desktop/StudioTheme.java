package com.novacalc.desktop;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

/** Shared vector materials for ArcMath's desktop console; no artwork dependencies. */
final class StudioTheme {
    static final Color CANVAS=new Color(24,27,28), PANEL=new Color(32,36,37),
        LINE=new Color(55,61,62), TEXT=new Color(233,234,227), MUTED=new Color(174,183,179),
        GOLD=new Color(223,181,119), LCD=new Color(179,196,169), INK=new Color(29,49,39);
    private StudioTheme(){}
    enum Key { FUNCTION, NUMERIC, ACCENT, SECONDARY, ALPHA, PROFILE_DARK, PROFILE_GRAY, PROFILE_LIGHT, PROFILE_GREEN, PROFILE_ROSE, PROFILE_PURPLE, PROFILE_SILVER, PROFILE_GOLD, PROFILE_WHITE }
    static void antialias(Graphics2D g){
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
    static void gradient(Graphics2D g,int x,int y,int w,int h,int arc,Color top,Color bottom){
        if(w<=0||h<=0)return;
        g.setPaint(new GradientPaint(x,y,top,x,y+h,bottom));
        g.fillRoundRect(x,y,w,h,arc,arc);
    }
    static void body(Graphics2D g,int x,int y,int w,int h,int radius){
        if(w<12||h<12)return;
        for(int i=9;i>0;i--){
            g.setColor(new Color(0,0,0,15));
            g.fillRoundRect(x-i/2,y+3,w+i,h+i/2,radius+i,radius+i);
        }
        gradient(g,x,y,w,h,radius,new Color(60,68,69),new Color(33,39,40));
        g.setColor(new Color(108,119,118,130));g.drawRoundRect(x,y,w-1,h-1,radius,radius);
        g.setColor(new Color(20,24,25,180));g.drawRoundRect(x+5,y+5,w-11,h-11,radius-4,radius-4);
    }
    static void solar(Graphics2D g,int x,int y,int w,int h){
        gradient(g,x,y,w,h,6,new Color(24,23,21),new Color(56,45,36));
        g.setColor(new Color(103,82,63));
        for(int i=1;i<5;i++)g.drawLine(x+w*i/5,y+3,x+w*i/5,y+h-4);
    }
    static void key(Graphics2D g,int x,int y,int w,int h,int radius,Key kind,boolean down){
        if(w<4||h<8)return;
        Color top,bottom;
        switch(kind){
            case PROFILE_DARK -> {top=new Color(67,68,70);bottom=new Color(33,34,36);}
            case PROFILE_GRAY -> {top=new Color(95,96,98);bottom=new Color(62,63,65);}
            case PROFILE_LIGHT -> {top=new Color(139,142,153);bottom=new Color(94,96,106);}
            case PROFILE_GREEN -> {top=new Color(163,195,69);bottom=new Color(104,140,34);}
            case PROFILE_ROSE -> {top=new Color(183,93,113);bottom=new Color(126,52,73);}
            case PROFILE_PURPLE -> {top=new Color(152,72,137);bottom=new Color(94,39,86);}
            case PROFILE_SILVER -> {top=new Color(218,222,222);bottom=new Color(110,115,117);}
            case PROFILE_GOLD -> {top=new Color(238,226,172);bottom=new Color(147,134,82);}
            case PROFILE_WHITE -> {top=new Color(242,244,239);bottom=new Color(190,191,188);}
            case ACCENT -> {top=new Color(173,128,83);bottom=new Color(111,76,45);}
            case NUMERIC -> {top=new Color(107,114,114);bottom=new Color(58,65,66);}
            case SECONDARY -> {top=new Color(85,81,67);bottom=new Color(51,48,39);}
            case ALPHA -> {top=new Color(83,69,77);bottom=new Color(53,44,52);}
            default -> {top=new Color(67,75,76);bottom=new Color(43,50,52);}
        }
        g.setColor(new Color(13,17,18));g.fillRoundRect(x,y+3,w,h-2,radius,radius);
        int lift=down?3:0;
        gradient(g,x,y+lift,w,h-4-lift,radius,down?top.darker():top,bottom);
        g.setColor(new Color(255,255,244,kind==Key.ACCENT?65:35));
        g.drawRoundRect(x,y+lift,w-1,h-5-lift,radius,radius);
    }
    static JButton button(String label,Key style){
        JButton b=new JButton(label);
        b.setUI(new BasicButtonUI(){
            @Override public void paint(Graphics raw,JComponent c){
                Graphics2D g=(Graphics2D)raw.create();
                antialias(g);
                AbstractButton key=(AbstractButton)c;
                boolean down=key.getModel().isPressed()&&key.getModel().isArmed();
                StudioTheme.key(g,1,1,c.getWidth()-2,c.getHeight()-2,9,style,down);
                if(key.isFocusOwner()||key.getModel().isRollover()){
                    g.setColor(key.isFocusOwner()?GOLD:new Color(255,255,255,70));
                    g.drawRoundRect(3,3,c.getWidth()-7,c.getHeight()-9,7,7);
                }
                if(down)g.translate(0,1);
                super.paint(g,c);g.dispose();
            }
        });
        b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);
        b.setOpaque(false);b.setRolloverEnabled(true);b.setBorder(BorderFactory.createEmptyBorder(2,3,5,3));
        b.setForeground(style==Key.SECONDARY?GOLD:TEXT);
        b.setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));
        return b;
    }
    static JLabel label(String value,int size,Color color,boolean mono,boolean bold){
        JLabel l=new JLabel(value);
        l.putClientProperty("html.disable",Boolean.TRUE);
        l.setFont(new Font(mono?Font.MONOSPACED:Font.SANS_SERIF,bold?Font.BOLD:Font.PLAIN,size));
        l.setForeground(color);return l;
    }
}
