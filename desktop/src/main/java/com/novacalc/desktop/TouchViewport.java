package com.novacalc.desktop;

import java.awt.*;
import java.util.function.Supplier;
import javax.swing.*;

/** Desktop accessibility layer: preserve replica proportions and hit testing.
 * Large-key mode allows scrolling rather than compressing the hardware face.
 * Single-pointer touch promoted by the OS to mouse input follows the same
 * Swing event path. No assumptions about a native rotation sensor.
 */
final class TouchViewport extends JPanel {
    private final Canvas canvas;
    private final JScrollPane scroll;
    private final JPanel content;
    private final Supplier<Component> face,panel;
    private final JButton panels,lcd,keys,fitButton;
    private final JPanel tools;
    TouchViewport(JPanel content,Supplier<Component> face,Supplier<Component> panel,Runnable fit){
        super(new BorderLayout(0,5));
        this.content=content;this.face=face;this.panel=panel;
        setName("arcmath.touchViewport");setBackground(StudioTheme.CANVAS);
        canvas=new Canvas();canvas.add(content,BorderLayout.CENTER);
        scroll=new JScrollPane(canvas,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setName("arcmath.touchScroll");scroll.setBorder(BorderFactory.createLineBorder(StudioTheme.LINE));
        scroll.getViewport().setBackground(StudioTheme.CANVAS);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(28,48));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(48,28));
        for(JScrollBar bar:new JScrollBar[]{scroll.getVerticalScrollBar(),scroll.getHorizontalScrollBar()}){
            bar.setUnitIncrement(36);bar.setBlockIncrement(180);
            bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI(){
                @Override protected void configureScrollBarColors(){
                    trackColor=StudioTheme.PANEL;thumbColor=new Color(112,124,124);
                }
                @Override protected JButton createDecreaseButton(int direction){return new javax.swing.plaf.basic.BasicArrowButton(direction,StudioTheme.PANEL,StudioTheme.LINE,StudioTheme.MUTED,StudioTheme.PANEL);}
                @Override protected JButton createIncreaseButton(int direction){return createDecreaseButton(direction);}
                @Override protected void paintTrack(Graphics g,JComponent c,Rectangle r){g.setColor(StudioTheme.PANEL);g.fillRect(r.x,r.y,r.width,r.height);}
                @Override protected void paintThumb(Graphics raw,JComponent c,Rectangle r){
                    if(r.isEmpty()||!c.isEnabled())return;
                    var g=(Graphics2D)raw.create();StudioTheme.antialias(g);g.setColor(isThumbRollover()?StudioTheme.GOLD:thumbColor);
                    g.fillRoundRect(r.x+3,r.y+3,Math.max(1,r.width-6),Math.max(1,r.height-6),8,8);g.dispose();
                }
            });
        }
        tools=new JPanel(new GridLayout(1,0,5,0));tools.setOpaque(false);
        lcd=button("LCD","arcmath.touch.lcd",()->jump(face.get(),false));
        keys=button("Keys","arcmath.touch.keys",()->jump(face.get(),true));
        panels=button("Panels","arcmath.touch.panels",()->jump(panel.get(),false));
        fitButton=button("Fit","arcmath.touch.fit",fit);
        tools.add(lcd);tools.add(keys);tools.add(fitButton);
        tools.setPreferredSize(new Dimension(1,38));
        add(tools,BorderLayout.NORTH);add(scroll,BorderLayout.CENTER);
    }
    private static JButton button(String label,String name,Runnable run){
        JButton b=StudioTheme.button(label,StudioTheme.Key.FUNCTION);b.setName(name);
        b.setToolTipText(label.equals("Fit")?"Return to fit-to-window view":"Scroll to "+label);
        b.setMargin(new Insets(2,3,2,3));b.addActionListener(e->run.run());return b;
    }
    void minimumCanvas(Dimension min,boolean expanded){
        if(!min.equals(canvas.minimum)){canvas.minimum=new Dimension(min);canvas.revalidate();scroll.revalidate();}
        boolean show=expanded&&panel.get()!=null;
        if(show!=(panels.getParent()==tools)){
            tools.removeAll();tools.add(lcd);tools.add(keys);if(show)tools.add(panels);tools.add(fitButton);tools.revalidate();tools.repaint();
        }
    }
    JScrollPane scrollPane(){return scroll;}
    void release(){canvas.remove(content);}
    void jump(Component target,boolean bottom){
        if(target==null||!SwingUtilities.isDescendingFrom(target,canvas))return;
        Rectangle rect=SwingUtilities.convertRectangle(target,new Rectangle(0,0,target.getWidth(),target.getHeight()),canvas);
        Dimension extent=scroll.getViewport().getExtentSize(),size=canvas.getSize();
        // Center a wide calculator in the viewport. For a fully visible
        // component no horizontal scrolling is needed.
        int x=rect.x+(rect.width-extent.width)/2;
        int y=bottom?rect.y+rect.height-extent.height:rect.y;
        if(!bottom&&target instanceof PhysicalFacePanel physical){
            // With a short landscape viewport, show the complete LCD rather
            // than spending the first 70 logical pixels on the case header.
            Point lcdTop=physical.faceTransform().componentPoint(31,80);
            y=rect.y+Math.max(0,lcdTop.y-4);
        }
        scroll.getViewport().setViewPosition(new Point(
            Math.max(0,Math.min(Math.max(0,size.width-extent.width),x)),
            Math.max(0,Math.min(Math.max(0,size.height-extent.height),y))));
    }
    private static final class Canvas extends JPanel implements Scrollable {
        Dimension minimum=new Dimension(440,900);
        Canvas(){super(new BorderLayout());setBackground(StudioTheme.CANVAS);}
        @Override public Dimension getPreferredSize(){return new Dimension(minimum);}
        @Override public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        @Override public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 36;}
        @Override public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(36,(o==SwingConstants.VERTICAL?r.height:r.width)-52);}
        @Override public boolean getScrollableTracksViewportWidth(){return getParent() instanceof JViewport&&getParent().getWidth()>=minimum.width;}
        @Override public boolean getScrollableTracksViewportHeight(){return getParent() instanceof JViewport&&getParent().getHeight()>=minimum.height;}
    }
}
