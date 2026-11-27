package com.novacalc.desktop;

import com.novacalc.app.math.AdvancedSurface3D;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import javax.swing.*;

/** Swing wireframe of the ORIGINAL Android AST-sampled 3D surface.
 * Only camera projection is desktop-specific; no expression evaluator here. */
public final class AdvancedSurfacePanel extends JPanel {
    private AdvancedSurface3D surface;
    private double yaw=Math.toRadians(40),pitch=Math.toRadians(50),zoom=1;
    private int dragX,dragY;
    private final JLabel status=new JLabel("Drag to rotate · Mouse wheel to zoom",SwingConstants.CENTER);
    private final JPanel canvas=new JPanel(){
        @Override protected void paintComponent(Graphics g){super.paintComponent(g);paintSurface((Graphics2D)g);}
    };
    public AdvancedSurfacePanel(Runnable onClose){
        super(new BorderLayout(4,6));
        if(onClose==null)throw new IllegalArgumentException("Close action required");
        setPreferredSize(new Dimension(570,520));setBackground(new Color(16,26,40));
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT,5,3));
        JButton left=new JButton("↶"),right=new JButton("↷"),up=new JButton("Tilt +"),down=new JButton("Tilt −"),
            zin=new JButton("Zoom +"),zout=new JButton("Zoom −"),close=new JButton("Back to Studio");
        left.addActionListener(e->rotate(-15,0));right.addActionListener(e->rotate(15,0));
        up.addActionListener(e->rotate(0,8));down.addActionListener(e->rotate(0,-8));
        zin.addActionListener(e->scale(1.2));zout.addActionListener(e->scale(1/1.2));
        close.addActionListener(e->onClose.run());
        for(JButton b:new JButton[]{left,right,up,down,zin,zout,close})bar.add(b);
        add(bar,BorderLayout.NORTH);
        canvas.setBackground(new Color(9,17,31));add(canvas,BorderLayout.CENTER);
        status.setForeground(new Color(219,231,242));add(status,BorderLayout.SOUTH);
        MouseAdapter mouse=new MouseAdapter(){
            public void mousePressed(MouseEvent e){dragX=e.getX();dragY=e.getY();}
            public void mouseDragged(MouseEvent e){
                int dx=e.getX()-dragX,dy=e.getY()-dragY;dragX=e.getX();dragY=e.getY();rotate(dx*0.65,-dy*0.5);
            }
            public void mouseWheelMoved(MouseWheelEvent e){scale(Math.pow(1.12,-e.getPreciseWheelRotation()));}
        };
        canvas.addMouseListener(mouse);canvas.addMouseMotionListener(mouse);canvas.addMouseWheelListener(mouse);
    }
    public void setSurface(AdvancedSurface3D updated){surface=updated;updateStatus();canvas.repaint();}
    public AdvancedSurface3D surface(){return surface;}
    public double zoom(){return zoom;}
    public void scale(double factor){zoom=Math.max(.35,Math.min(4,zoom*factor));updateStatus();canvas.repaint();}
    public void rotate(double yawDegrees,double pitchDegrees){
        yaw+=Math.toRadians(yawDegrees);pitch=Math.max(Math.toRadians(9),Math.min(Math.toRadians(80),pitch+Math.toRadians(pitchDegrees)));
        updateStatus();canvas.repaint();
    }
    private void updateStatus(){status.setText(surface==null?"Create an Android-compatible surface in the LCD":
        "z="+surface.expression+"   ·   "+surface.validCount+" real samples   ·   zoom "+String.format(java.util.Locale.ROOT,"%.2f",zoom));}
    private int[] project(double x,double y,double z,int w,int h){
        // x,y,z are already bounded in [-1,1]. No recomputation of the math AST.
        double rx=x*Math.cos(yaw)-y*Math.sin(yaw);
        double ry=x*Math.sin(yaw)+y*Math.cos(yaw);
        double vertical=z*Math.cos(pitch)-ry*Math.sin(pitch);
        double depth=z*Math.sin(pitch)+ry*Math.cos(pitch);
        double persp=1/(1+Math.max(-.75,depth*.15));
        double size=Math.min(w,h)*.29*zoom*persp;
        return new int[]{(int)(w/2+rx*size),(int)(h/2-vertical*size)};
    }
    private void paintSurface(Graphics2D g){
        int w=canvas.getWidth(),h=canvas.getHeight();if(w<4||h<4)return;
        Graphics2D a=(Graphics2D)g.create();try{
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            if(surface==null){a.setColor(Color.LIGHT_GRAY);a.drawString("Create a 3D surface with the calculator keys",18,32);return;}
            int n=surface.size;
            int[][][] p=new int[n][n][];
            for(int r=0;r<n;r++)for(int c=0;c<n;c++){
                double z=surface.z(r,c);if(!Double.isFinite(z))continue;
                p[r][c]=project(-1+2*c/(n-1.0),-1+2*r/(n-1.0),
                    -1+2*surface.normalizedHeight(r,c),w,h);
            }
            a.setStroke(new BasicStroke(1.1f));
            for(int r=0;r<n;r++)for(int c=0;c<n;c++){
                if(p[r][c]==null)continue;
                double t=surface.normalizedHeight(r,c);
                a.setColor(new Color((int)(60+140*t),(int)(145+75*t),(int)(220-75*t)));
                if(c+1<n&&p[r][c+1]!=null&&surface.connected(r,c,r,c+1))
                    a.drawLine(p[r][c][0],p[r][c][1],p[r][c+1][0],p[r][c+1][1]);
                if(r+1<n&&p[r+1][c]!=null&&surface.connected(r,c,r+1,c))
                    a.drawLine(p[r][c][0],p[r][c][1],p[r+1][c][0],p[r+1][c][1]);
            }
            a.setColor(new Color(203,216,230));a.drawString("X",w-28,h-25);
            a.drawString("Drag: rotate    Scroll: zoom",18,h-22);
        }finally{a.dispose();}
    }
}
