package com.novacalc.desktop;

import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.ui.CommercialKeypadLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Standalone, in-window DJ-120D and MJ-12D faces; NOT an Enhanced subtool.
 * The six-by-six geometry is read directly from Android's CommercialKeypadLayout. */
public final class CommercialDesktopPanel extends JPanel {
    private final CommercialCalculator.Model model;
    private final CommercialDesktopSession sessions;
    private final JLabel indicator=new JLabel("",SwingConstants.RIGHT);
    private final SegmentLcd lcd=new SegmentLcd();
    private final JLabel info=new JLabel("",SwingConstants.CENTER);
    private final Consumer<String> handler;
    private final JTextArea tape=new JTextArea(5,28);
    private final JScrollPane tapeScroll=new JScrollPane(tape);
    // DJ-120D guide: about 6 min; use the same family interval for MJ-12D.
    private final Timer idlePower=new Timer(360_000,e->expireIdle());
    private boolean sleeping;
    void expireIdle(){sleeping=true;shutdown();idlePower.stop();refresh();}
    private void restartIdle(){if(isShowing()&&!sleeping){
        idlePower.setRepeats(false);idlePower.restart();
    }}
    private final Timer autoReview=new Timer(500,e->autoTick());
    private final Timer heldReview=new Timer(120,e->heldTick());
    private boolean correctionBlinkOn=true;
    private final Timer correctionBlink=new Timer(500,e->blinkCorrection());
    private int autoIndex,heldDirection;
    private final java.util.List<Timer> pressTimers=new java.util.ArrayList<>();
    private boolean tapeVisible;
    private Runnable displayChanged=()->{};
    void onDisplayChanged(Runnable callback){displayChanged=callback;}
    private JPanel housing;
    public void shutdown(){autoReview.stop();heldReview.stop();correctionBlink.stop();correctionBlinkOn=true;lcd.setBlinkHidden(false);for(Timer timer:pressTimers)timer.stop();}
    private void blinkCorrection(){
        var calc=calculator();
        if(!isShowing()||sleeping||!calc.correcting()||calc.correctionFocus()==CommercialCalculator.CorrectionFocus.NONE){
            correctionBlink.stop();lcd.setBlinkHidden(false);indicator.setText(sleeping?"":calc.indicator());return;
        }
        correctionBlinkOn=!correctionBlinkOn;
        lcd.setBlinkHidden(!correctionBlinkOn&&calc.correctionFocus()==CommercialCalculator.CorrectionFocus.VALUE);
        indicator.setText(calc.indicator(correctionBlinkOn||calc.correctionFocus()!=CommercialCalculator.CorrectionFocus.COMMAND));
    }
    @Override public void addNotify(){super.addNotify();restartIdle();}
    @Override public void removeNotify(){idlePower.stop();shutdown();super.removeNotify();}
    public boolean autoReviewRunning(){return autoReview.isRunning();}
    private void autoTick(){
        if(!calculator().canReview()||autoIndex>=calculator().reviewableSteps().size()){autoReview.stop();return;}
        if(autoIndex++==0)calculator().reviewFromFirst();else calculator().reviewStep(1);
        sessions.persist(model);refresh();
    }
    private void heldTick(){
        if(!calculator().canReview()){heldReview.stop();return;}
        int previous=calculator().reviewIndex();calculator().reviewStep(heldDirection);
        sessions.persist(model);refresh();
        if(previous>=0&&previous==calculator().reviewIndex())heldReview.stop();
    }
    public void startHeldReview(int direction){shutdown();if(!calculator().canReview()||calculator().correcting())return;
        heldDirection=direction;heldTick();heldReview.setInitialDelay(180);heldReview.start();}
    public void stopHeldReview(){heldReview.stop();}
    public void setTapeVisible(boolean visible){tapeVisible=visible;refresh();}
    public String tapeText(){return tape.getText();}
    public String lcdText(){return lcd.getText();}
    public String statusText(){return info.getText();}
    public void setDisplayPreset(boolean alternate,CommercialCalculator.Grouping grouping){
        shutdown();if(alternate)calculator().setAlternateGrouping(grouping);else calculator().setGrouping(grouping);
        sessions.persist(model);refresh();
    }
    // DJ settings use the calculator LCD and existing keys, not Swing input dialogs.
    private JPanel djSelectorPanel;
    private boolean djSelectorsCompact;
    private final javax.swing.JRadioButton[] roundingButtons=new javax.swing.JRadioButton[4];
    private final javax.swing.JRadioButton[] decimalButtons=new javax.swing.JRadioButton[6];
    private static final int[] PHYSICAL_DECIMALS={4,3,2,1,0,-2};
    /** Original vector artwork: a horizontal mechanical track, one selected thumb.
     * Keep accessible radio controls and their existing stable names. */
    private static void sliderDetent(javax.swing.JRadioButton b){
        javax.swing.Icon track=new javax.swing.Icon(){
            public int getIconWidth(){return 26;}
            public int getIconHeight(){return 13;}
            public void paintIcon(java.awt.Component c,java.awt.Graphics raw,int x,int y){
                java.awt.Graphics2D g=(java.awt.Graphics2D)raw.create();
                try{
                    g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    if(((javax.swing.JRadioButton)c).isSelected()){
                        g.setColor(new Color(42,43,50));g.fillRoundRect(x+6,y+1,14,11,5,5);
                        g.setColor(new Color(143,146,157));g.drawRoundRect(x+6,y+1,14,11,5,5);
                        g.drawLine(x+13,y+3,x+13,y+9);
                    }
                }finally{g.dispose();}
            }
        };
        b.setIcon(track);b.setSelectedIcon(track);
        b.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,9));b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setVerticalTextPosition(SwingConstants.TOP);b.setIconTextGap(0);
        b.setMargin(new Insets(0,1,0,1));b.setBorderPainted(false);
    }
    private static final javax.swing.Icon COMPACT_DETENT=new javax.swing.Icon(){
        public int getIconWidth(){return 1;}
        public int getIconHeight(){return 1;}
        public void paintIcon(java.awt.Component c,java.awt.Graphics g,int x,int y){}
    };
    private static JPanel mechanicalTrack(){
        JPanel p=new JPanel(new java.awt.GridLayout(1,0,0,0)){
            @Override protected void paintComponent(java.awt.Graphics raw){
                super.paintComponent(raw);
                if(getHeight()<25||getWidth()<80)return;
                java.awt.Graphics2D g=(java.awt.Graphics2D)raw.create();
                StudioTheme.antialias(g);
                int y=getHeight()/2+4,w=getWidth()-getWidth()/Math.max(2,getComponentCount()),x=(getWidth()-w)/2;
                g.setColor(new Color(18,20,24));g.fillRoundRect(x,y,w,7,8,8);
                g.setColor(new Color(99,102,110));g.drawLine(x+2,y,x+w-2,y);
                g.dispose();
            }
        };p.setOpaque(false);return p;
    }
    private JPanel djSelectors(){
        JPanel panel=new JPanel(new java.awt.GridLayout(1,2,13,0));panel.setOpaque(false);
        JPanel round=mechanicalTrack();
        JPanel dec=mechanicalTrack();
        javax.swing.ButtonGroup rg=new javax.swing.ButtonGroup(),dg=new javax.swing.ButtonGroup();
        String[] rl={"F","CUT","UP","5/4"};String[] dl={"4","3","2","1","0","ADD₂"};
        for(int i=0;i<rl.length;i++){
            final int index=i;javax.swing.JRadioButton b=new javax.swing.JRadioButton(rl[i]);
            b.setName("DJ_ROUND_"+rl[i]);b.setOpaque(false);b.setForeground(Color.WHITE);rg.add(b);sliderDetent(b);round.add(b);roundingButtons[i]=b;
            b.addActionListener(e->{shutdown();settingsStep=0;calculator().setRounding(CommercialCalculator.Round.values()[index]);sessions.persist(model);refresh();});
        }
        for(int i=0;i<dl.length;i++){
            final int index=i;javax.swing.JRadioButton b=new javax.swing.JRadioButton(dl[i]);
            b.setName("DJ_DECIMAL_"+PHYSICAL_DECIMALS[i]);b.setOpaque(false);b.setForeground(Color.WHITE);dg.add(b);sliderDetent(b);dec.add(b);decimalButtons[i]=b;
            b.addActionListener(e->{shutdown();settingsStep=0;calculator().setDecimals(PHYSICAL_DECIMALS[index]);sessions.persist(model);refresh();});
        }
        panel.add(round);panel.add(dec);return panel;
    }
    private int settingsStep; // 0 normal, 1 rounding, 2 decimal precision
    private int settingsChoice;
    private static final String[] DECIMAL_LABELS={"4","3","2","1","0","ADD2"};
    private static final int[] DECIMAL_VALUES={4,3,2,1,0,-2};
    public CommercialDesktopPanel(CommercialCalculator.Model model,
            CommercialDesktopSession sessions,Runnable chooseProfile) {
        super(new java.awt.GridBagLayout());
        this.model=model;this.sessions=sessions;
        this.handler=this::press;
        boolean djModel=model==CommercialCalculator.Model.DJ_120D;
        setBackground(StudioTheme.CANVAS);
        addHierarchyListener(e->{
            if((e.getChangeFlags()&java.awt.event.HierarchyEvent.SHOWING_CHANGED)!=0){
                if(isShowing())restartIdle();else idlePower.stop();
            }
        });
        housing=new JPanel(new BorderLayout(0,7)){
            @Override protected void paintComponent(java.awt.Graphics raw){
                java.awt.Graphics2D g=(java.awt.Graphics2D)raw.create();
                StudioTheme.antialias(g);StudioTheme.body(g,6,3,getWidth()-12,getHeight()-15,26);g.dispose();
            }
        };
        housing.setOpaque(false);housing.setBorder(BorderFactory.createEmptyBorder(13,20,20,20));
        JPanel display=new JPanel(new BorderLayout(2,4)){
            @Override public void doLayout(){super.doLayout();fitLcd();}
            @Override protected void paintComponent(java.awt.Graphics raw){
                java.awt.Graphics2D g=(java.awt.Graphics2D)raw.create();StudioTheme.antialias(g);
                StudioTheme.gradient(g,0,0,getWidth(),getHeight(),10,new Color(16,22,21),new Color(67,77,74));
                StudioTheme.gradient(g,5,5,getWidth()-10,getHeight()-10,6,new Color(203,217,190),StudioTheme.LCD);
                g.dispose();
            }
        };
        display.setOpaque(false);
        display.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(5,5,5,5),
            BorderFactory.createEmptyBorder(5,9,8,9)));
        JLabel heading=new JLabel(model==CommercialCalculator.Model.DJ_120D ?
            "ArcMath Studio · DJ-120D" : "ArcMath Studio · MJ-12D",SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF,Font.BOLD,19));
        heading.setForeground(new Color(237,243,247));
        indicator.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        indicator.setForeground(new Color(44,52,42));
        lcd.setFont(new Font(Font.MONOSPACED,Font.BOLD,32));
        lcd.setForeground(new Color(22,42,34));
        display.add(indicator,BorderLayout.NORTH);
        display.add(lcd,BorderLayout.CENTER);
        display.addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent event){fitLcd();}
        });
        display.setPreferredSize(new Dimension(10,djModel?96:83));
        JPanel keyboard=new JPanel(null){
            @Override public void doLayout(){
                int gap=getHeight()<145?1:2;
                for(java.awt.Component component:getComponents()){
                    if(!(component instanceof JButton b))continue;
                    int[] cell=(int[])b.getClientProperty("arcmath.keyCell");
                    int x=getWidth()*cell[0]/6,y=getHeight()*cell[1]/6;
                    int right=getWidth()*(cell[0]+1)/6,bottom=getHeight()*(cell[1]+cell[2])/6;
                    b.setBounds(x+gap,y+gap,Math.max(1,right-x-2*gap),Math.max(1,bottom-y-2*gap));
                    String full=(String)b.getClientProperty("arcmath.fullCap");
                    String shortCap=(String)b.getClientProperty("arcmath.shortCap");
                    if(full==null||shortCap==null)continue;
                    boolean tight=b.getWidth()<36||b.getHeight()<16;
                    Insets want=tight?new Insets(0,0,1,0):new Insets(2,3,5,3);
                    if(!want.equals(b.getInsets()))b.setBorder(BorderFactory.createEmptyBorder(want.top,want.left,want.bottom,want.right));
                    Font normal=(Font)b.getClientProperty("arcmath.capFont");
                    int usable=b.getWidth()-b.getInsets().left-b.getInsets().right-2;
                    boolean wide=b.getFontMetrics(normal).stringWidth(full)<=usable;
                    String label=wide?full:shortCap;
                    Font font=normal.deriveFont(Math.max(7f,Math.min(wide?normal.getSize2D():9f,b.getHeight()-6f)));
                    while(font.getSize2D()>7f&&b.getFontMetrics(font).stringWidth(label)>usable)
                        font=font.deriveFont(font.getSize2D()-1f);
                    if(!label.equals(b.getText()))b.setText(label);
                    if(!font.equals(b.getFont()))b.setFont(font);
                }
            }
        };
        keyboard.setOpaque(false);
        CommercialKeypadLayout layout=CommercialKeypadLayout.forModel(model);
        for(int row=0;row<6;row++)for(int col=0;col<6;col++){
            String key=layout.keyAt(row,col);
            if(key==null)continue;
            GridBagConstraints c=new GridBagConstraints();
            c.gridx=col;c.gridy=row;
            c.gridheight="+".equals(key)?2:1;
            c.weightx=1;c.weighty=c.gridheight;
            c.fill=GridBagConstraints.BOTH;c.insets=new Insets(2,3,2,3);
            String faceLabel=switch(key){
                case "AUTO REVIEW" -> "AUTO RVW";case "▲" -> "▲";case "▼" -> "▼";
                case "C" -> "C";case "▶" -> "▸";case "+/-" -> "+/−";case "M-" -> "M−";case "-" -> "−";default -> key;
            };
            boolean numeric=key.matches("[0-9.]+")||java.util.Set.of("+","-","×","÷","%","+/-").contains(key);
            boolean digit=key.matches("[0-9.]+");
            StudioTheme.Key style="DISP".equals(key)?StudioTheme.Key.PROFILE_WHITE:
                "C".equals(key)?(djModel?StudioTheme.Key.PROFILE_ROSE:StudioTheme.Key.PROFILE_PURPLE):
                "AC".equals(key)&&!djModel?StudioTheme.Key.PROFILE_PURPLE:
                digit?(djModel?StudioTheme.Key.PROFILE_LIGHT:StudioTheme.Key.PROFILE_GRAY):StudioTheme.Key.PROFILE_DARK;
            JButton button=StudioTheme.button(faceLabel,style);
            button.setName("arcmath.business.key."+key);
            button.getAccessibleContext().setAccessibleName(key);
            button.setForeground("DISP".equals(key)?new Color(29,31,32):StudioTheme.TEXT);
            button.setToolTipText(switch(key){
                case "DISP" -> "DISP: change format; hold after AC to set formats";
                case "▲" -> "CHECK back; hold to move through the review";
                case "▼" -> "CHECK forward; hold to move through the review";
                case "▶" -> "Shift entry digits (delete the last digit)";
                case "MRC" -> "Memory recall; press twice to clear memory";
                default -> "Commercial key "+key;
            });
            button.setFont(new Font(Font.SANS_SERIF,Font.BOLD,numeric?18:faceLabel.length()>6?10:12));
            String shortCap=switch(key){
                case "AUTO REVIEW" -> "AUTO";case "CORRECT" -> "CORR";case "GO TO" -> "GO";
                case "▲" -> "▲";case "▼" -> "▼";default -> faceLabel;
            };
            button.putClientProperty("arcmath.fullCap",faceLabel);
            button.putClientProperty("arcmath.shortCap",shortCap);
            button.putClientProperty("arcmath.capFont",button.getFont());
            button.setPreferredSize(new Dimension(56,c.gridheight*(djModel?33:34)));
            button.setMinimumSize(new Dimension(38,c.gridheight*27));
            final boolean[] longPressed={false};
            Timer hold=new Timer(500,e->{longPressed[0]=true;
                if("DISP".equals(key))press("DISP HOLD");else startHeldReview("▲".equals(key)?-1:1);});
            hold.setRepeats(false);pressTimers.add(hold);
            if("DISP".equals(key)||"▲".equals(key)||"▼".equals(key))button.addMouseListener(new MouseAdapter(){
                @Override public void mousePressed(MouseEvent e){longPressed[0]=false;if(javax.swing.SwingUtilities.isLeftMouseButton(e))hold.start();}
                @Override public void mouseReleased(MouseEvent e){hold.stop();stopHeldReview();}
                @Override public void mouseExited(MouseEvent e){hold.stop();stopHeldReview();}
            });
            button.addActionListener(e->{if(!longPressed[0])handler.accept(key);longPressed[0]=false;});
            button.putClientProperty("arcmath.keyCell",new int[]{col,row,c.gridheight});
            keyboard.add(button);
        }
        JPanel top=new JPanel(new BorderLayout(4,8));top.setOpaque(false);
        JButton chooser=StudioTheme.button("‹ Profiles",StudioTheme.Key.FUNCTION);
        chooser.addActionListener(e->chooseProfile.run());
        JButton options=StudioTheme.button("Options",StudioTheme.Key.FUNCTION);options.addActionListener(e->showOptions());
        JPanel faceHeader=new JPanel(new BorderLayout(8,2));faceHeader.setOpaque(false);
        heading.setText("ArcMath");
        heading.setFont(new Font(Font.SANS_SERIF,Font.BOLD,22));
        JPanel solar=new JPanel(){
            @Override protected void paintComponent(java.awt.Graphics raw){
                java.awt.Graphics2D g=(java.awt.Graphics2D)raw.create();StudioTheme.antialias(g);
                StudioTheme.solar(g,0,5,getWidth(),Math.max(1,getHeight()-12));g.dispose();
            }
        };solar.setPreferredSize(new Dimension(djModel?103:88,27));solar.setOpaque(false);
        solar.getAccessibleContext().setAccessibleName("Decorative solar panel");
        JPanel mark=new JPanel(new BorderLayout());mark.setOpaque(false);
        mark.add(heading,BorderLayout.NORTH);
        mark.add(StudioTheme.label(djModel?"BUSINESS  /  REVIEW":"BUSINESS  /  COMPACT",9,StudioTheme.MUTED,true,false),BorderLayout.CENTER);
        faceHeader.add(mark,BorderLayout.WEST);faceHeader.add(solar,BorderLayout.EAST);
        top.add(faceHeader,BorderLayout.CENTER);
        int naturalHeaderHeight=faceHeader.getPreferredSize().height;
        if(model==CommercialCalculator.Model.DJ_120D){
            JPanel displayWithSelectors=new JPanel(new BorderLayout());displayWithSelectors.setOpaque(false);
            displayWithSelectors.add(display,BorderLayout.CENTER);djSelectorPanel=djSelectors();displayWithSelectors.add(djSelectorPanel,BorderLayout.SOUTH);
            top.add(displayWithSelectors,BorderLayout.SOUTH);
        }else top.add(display,BorderLayout.SOUTH);
        JPanel bottom=new JPanel(new BorderLayout(4,5));bottom.setOpaque(false);
        info.setForeground(StudioTheme.MUTED);info.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,10));
        JButton reset=StudioTheme.button("Memory reset…",StudioTheme.Key.FUNCTION);
        reset.addActionListener(e->{
            int ok=JOptionPane.showConfirmDialog(this,
                "Clear this model's memory, grand total and review?", "Rear memory reset",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
            if(ok==JOptionPane.YES_OPTION){shutdown();sessions.forModel(model).resetRearMemoryButton();sessions.persist(model);setTapeVisible(false);}
        });
        JPanel tools=new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER,5,0));tools.setOpaque(false);
        tools.add(chooser);tools.add(options);tools.add(reset);
        if(model==CommercialCalculator.Model.DJ_120D){
            JButton precision=StudioTheme.button("Rounding…",StudioTheme.Key.FUNCTION);
            precision.addActionListener(e->showDjSettings());tools.add(precision);
        }
        JPanel bottomBar=new JPanel(new BorderLayout());bottomBar.setOpaque(false);
        bottomBar.add(info,BorderLayout.NORTH);bottomBar.add(tools,BorderLayout.CENTER);
        bottom.add(bottomBar,BorderLayout.NORTH);
        tape.setEditable(false);tape.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        tape.setBackground(StudioTheme.PANEL);tape.setForeground(StudioTheme.TEXT);
        tapeScroll.setPreferredSize(new Dimension(310,100));
        bottom.add(tapeScroll,BorderLayout.CENTER);
        housing.add(top,BorderLayout.NORTH);housing.add(keyboard,BorderLayout.CENTER);
        // Body size is based on Casio's front footprints, not a width and height
        // independently clamped to preferred Swing component sizes.
        setLayout(new java.awt.LayoutManager(){
            public void addLayoutComponent(String name,java.awt.Component c){}
            public void removeLayoutComponent(java.awt.Component c){}
            public Dimension preferredLayoutSize(java.awt.Container parent){return djModel?new Dimension(520,680):new Dimension(455,550);}
            public Dimension minimumLayoutSize(java.awt.Container parent){return new Dimension(325,420);}
            public void layoutContainer(java.awt.Container parent){
                
                int footer=Math.min(bottom.getPreferredSize().height,
                    tapeVisible?Math.max(bottomBar.getPreferredSize().height+18,parent.getHeight()/4):parent.getHeight()/5);
                int available=Math.max(1,parent.getHeight()-footer-5);
                Dimension body=fittedBody(parent.getWidth(),available,djModel);
                double density=Math.max(0,Math.min(1,(body.height-300)/245.0));
                int header=(int)Math.round(naturalHeaderHeight*Math.max(0,Math.min(1,(body.height-410)/110.0)));
                faceHeader.setVisible(header>=14);
                faceHeader.setPreferredSize(new Dimension(1,header));
                boolean compact=body.height<425||body.width<270;
                if(djSelectorPanel!=null){
                    boolean stack=body.width<330||compact;
                    if(stack!=djSelectorsCompact){djSelectorsCompact=stack;
                        djSelectorPanel.setLayout(new java.awt.GridLayout(stack?2:1,stack?1:2,stack?0:13,0));
                    }
                    djSelectorPanel.setPreferredSize(new Dimension(1,stack?32+(int)Math.round(17*density):28+(int)Math.round(8*density)));
                    for(var group:java.util.List.of(roundingButtons,decimalButtons)){
                        for(var choice:group){
                            boolean icons=!compact;
                            if((choice.getIcon()!=COMPACT_DETENT)!=icons){
                                if(icons){sliderDetent(choice);choice.setOpaque(false);}
                                else{
                                    choice.setIcon(COMPACT_DETENT);choice.setSelectedIcon(COMPACT_DETENT);
                                    choice.setBorderPainted(true);
                                    choice.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
                                    choice.setOpaque(choice.isSelected());
                                    choice.setBackground(new Color(82,87,97));
                                }
                            }
                            if(compact)choice.setOpaque(choice.isSelected());
                        }
                    }
                }
                int edge=7+(int)Math.round(13*density);
                Insets bodyInsets=new Insets(5+(int)Math.round(8*density),edge,8+(int)Math.round(12*density),edge);
                if(!bodyInsets.equals(housing.getInsets()))
                    housing.setBorder(BorderFactory.createEmptyBorder(bodyInsets.top,edge,bodyInsets.bottom,edge));
                Dimension targetDisplay=new Dimension(10,48+(int)Math.round((djModel?48:35)*density));
                if(!targetDisplay.equals(display.getPreferredSize()))display.setPreferredSize(targetDisplay);
                int displayV=3+(int)Math.round(7*density),displayH=6+(int)Math.round(8*density);
                int displayBottom=3+(int)Math.round(10*density);
                if(!new Insets(displayV,displayH,displayBottom,displayH).equals(display.getInsets()))
                    display.setBorder(BorderFactory.createEmptyBorder(displayV,displayH,displayBottom,displayH));
                int topInset=(available-body.height)/2;
                housing.setBounds((parent.getWidth()-body.width)/2,topInset,body.width,body.height);
                bottom.setBounds(0,topInset+body.height+5,parent.getWidth(),footer);
            }
        });
        add(housing);add(bottom);refresh();
    }
    static Dimension fittedBody(int width,int height,boolean review){
        double ratio=review?191.0/140:140.0/123;
        int w=Math.max(1,(int)Math.floor(Math.min(Math.min(width-8,(height-15)/ratio+12),review?500:445)));
        return new Dimension(w,Math.max(1,(int)Math.round((w-12)*ratio+15)));
    }
    private void fitLcd(){
        int indicatorWidth=indicator.getWidth()-2;
        if(indicatorWidth>0){
            Font flags=new Font(Font.MONOSPACED,Font.PLAIN,12);
            String text=indicator.getText();
            while(text!=null&&flags.getSize()>6&&indicator.getFontMetrics(flags).stringWidth(text)>indicatorWidth)
                flags=flags.deriveFont(flags.getSize2D()-1f);
            if(!flags.equals(indicator.getFont()))indicator.setFont(flags);
        }
        int width=Math.max(1,lcd.getWidth()-2), height=Math.max(1,lcd.getHeight());
        if(width<=1||height<=1)return;
        Font f=new Font(Font.MONOSPACED,Font.BOLD,Math.min(32,Math.max(8,height-2)));
        String value=lcd.getText()==null?"":lcd.getText();
        while(f.getSize()>7&&lcd.getFontMetrics(f).stringWidth(value)>width)f=f.deriveFont(f.getSize2D()-1);
        if(!f.equals(lcd.getFont()))lcd.setFont(f);
    }
    Dimension caseSize(){return new Dimension(Math.max(1,housing.getWidth()-12),Math.max(1,housing.getHeight()-15));}
    void showOptions(){
        shutdown();boolean dj=model==CommercialCalculator.Model.DJ_120D;
        String[] choices=dj?new String[]{"Display formats (DISP)","Rounding / decimal selectors",tapeVisible?"Hide calculation tape":"Show calculation tape","Key guide"}:
            new String[]{"Display formats (DISP)",tapeVisible?"Hide calculation tape":"Show calculation tape","Key guide"};
        int n=JOptionPane.showOptionDialog(this,"Commercial calculator options",model.name(),JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,choices,choices[0]);
        if(n<0)return;
        if(n==0){
            Object slot=JOptionPane.showInputDialog(this,"Choose display format slot","Localized display presets",JOptionPane.PLAIN_MESSAGE,null,new String[]{"First (default)","Second (alternate)"},"First (default)");
            if(slot==null)return;
            String[] formats={"1'234'567.89","1,234,567.89","12'34'567.89","12,34,567.89","1'234'567,89","1.234.567,89"};
            Object choice=JOptionPane.showInputDialog(this,"Choose format","Display preset",JOptionPane.PLAIN_MESSAGE,null,formats,formats[0]);
            if(choice!=null)setDisplayPreset(slot.toString().startsWith("Second"),CommercialCalculator.physicalFormats()[java.util.Arrays.asList(formats).indexOf(choice)]);
        }else if(dj&&n==1){
            String[] selectors={"F • Floating","CUT • Truncate","UP • Round up","5/4 • Half up","Decimals 4","Decimals 3","Decimals 2","Decimals 1","Decimals 0","ADD2 • Currency entry"};
            Object picked=JOptionPane.showInputDialog(this,"DJ-120D rounding / decimal selector","DJ-120D",JOptionPane.PLAIN_MESSAGE,null,selectors,selectors[0]);
            if(picked!=null){int index=java.util.Arrays.asList(selectors).indexOf(picked);
                if(index<4)calculator().setRounding(CommercialCalculator.Round.values()[index]);else calculator().setDecimals(index==9?-2:8-index);
                sessions.persist(model);refresh();}
        }
        else if(n==(dj?2:1))setTapeVisible(!tapeVisible);
        else JOptionPane.showMessageDialog(this,"AC clears calculation; C clears entry. ▲ / ▼ review; hold to scroll. AUTO REVIEW replays. CORRECT edits. M+/M−, MRC and GT manage memory. DISP swaps formats; after AC hold DISP to configure.","Key guide",JOptionPane.INFORMATION_MESSAGE);
    }
    private void showDjSettings(){
        if(model!=CommercialCalculator.Model.DJ_120D)return;
        shutdown();settingsStep=1;settingsChoice=calculator().rounding().ordinal();refresh();
    }
    public void openPhysicalSettings(){showDjSettings();}
    public boolean settingsOnLcd(){return settingsStep!=0;}
    private void settingsKey(String key){
        if("C".equals(key)||"AC".equals(key)||"BACK".equals(key)){
            settingsStep=0;refresh();return;
        }
        int count=settingsStep==1?CommercialCalculator.Round.values().length:DECIMAL_LABELS.length;
        if("▲".equals(key)||"UP".equals(key))settingsChoice=Math.floorMod(settingsChoice-1,count);
        else if("▼".equals(key)||"DOWN".equals(key))settingsChoice=(settingsChoice+1)%count;
        else if("=".equals(key)||"EXE".equals(key)||"OK".equals(key)){
            CommercialCalculator calc=calculator();
            if(settingsStep==1){
                calc.setRounding(CommercialCalculator.Round.values()[settingsChoice]);
                settingsStep=2;settingsChoice=0;
                for(int i=0;i<DECIMAL_VALUES.length;i++)if(DECIMAL_VALUES[i]==calc.decimalPlaces())settingsChoice=i;
            }else{
                calc.setDecimals(DECIMAL_VALUES[settingsChoice]);
                settingsStep=0;
            }
            sessions.persist(model);
        }else if(key.length()==1&&Character.isDigit(key.charAt(0))){
            int choice=key.charAt(0)-'0';if(choice<count)settingsChoice=choice;
        }
        refresh();
    }
    public void press(String key){
        if(key==null)return;
        if(sleeping){if(!"AC".equals(key))return;sleeping=false;}
        restartIdle();
        if(settingsStep!=0){settingsKey(key);return;}
        String translated=key;
        if("UP".equals(key))translated="▲";
        else if("DOWN".equals(key))translated="▼";
        else if("BACK".equals(key))translated="C";
        else if("DEL".equals(key))translated="▶";
        else if("*".equals(key))translated="×";
        else if("/".equals(key))translated="÷";
        else if("ENTER".equals(key)||"EXE".equals(key))translated="=";
        else if("HOME".equals(key))return;
        if(!"DISP HOLD".equals(translated)&&!isPhysicalKey(translated))return;
        boolean reviewing=autoReview.isRunning();shutdown();
        // During playback a key stops replay; it must not also change the calculation.
        if(reviewing){refresh();return;}
        if("AUTO REVIEW".equals(translated)){if(calculator().canReview()&&!calculator().correcting()){autoIndex=0;autoReview.setInitialDelay(100);autoReview.start();}return;}
        sessions.press(model,translated);refresh();
    }
    private boolean isPhysicalKey(String key){
        CommercialKeypadLayout layout=CommercialKeypadLayout.forModel(model);
        for(int r=0;r<6;r++)for(int c=0;c<6;c++)if(key.equals(layout.keyAt(r,c)))return true;
        return false;
    }
    public CommercialCalculator calculator(){return sessions.forModel(model);}
    public void refresh(){
        CommercialCalculator calc=calculator();
        if(roundingButtons[0]!=null){
            roundingButtons[calc.rounding().ordinal()].setSelected(true);
            for(int i=0;i<PHYSICAL_DECIMALS.length;i++)decimalButtons[i].setSelected(calc.decimalPlaces()==PHYSICAL_DECIMALS[i]);
        }
        if(settingsStep!=0){
            indicator.setText(settingsStep==1?"DJ-120D ROUNDING":"DJ-120D DECIMAL PLACES");
            lcd.setText(settingsStep==1?CommercialCalculator.Round.values()[settingsChoice].name():DECIMAL_LABELS[settingsChoice]);
            info.setText("▲▼ choose · = confirm · C cancel · calculator keypad controls this setting");
            return;
        }
        indicator.setText(calc.indicator());
        if(isShowing()&&!sleeping&&calc.correcting()&&calc.correctionFocus()!=CommercialCalculator.CorrectionFocus.NONE){
            if(!correctionBlink.isRunning()){correctionBlinkOn=true;correctionBlink.start();}
        }else {correctionBlink.stop();lcd.setBlinkHidden(false);}
        String shown=sleeping?"":calc.display();
        if(sleeping)indicator.setText("");
        lcd.setText(shown);
        // Fit the 12-digit LCD under Windows font scaling without changing
        // the stored commercial result or hiding a trailing digit.
        int size=shown.length()>19?18:shown.length()>15?22:shown.length()>12?27:32;
        lcd.setFont(new Font(Font.MONOSPACED,Font.BOLD,size));
        lcd.setToolTipText(shown);lcd.getAccessibleContext().setAccessibleName("Calculator display: "+shown);
        CommercialCalculator.Step active=calc.activeStep();
        info.setText(calc.isDisplaySetup()?"Select "+(calc.displaySetupSlot()==0?"first":"second")+" format with ▲ / ▼; DISP saves; C cancels":
            active!=null?"Review: "+active+(calc.correcting()?" • "+(calc.correctionFocus()==CommercialCalculator.CorrectionFocus.COMMAND?"operator":calc.correctionFocus()==CommercialCalculator.CorrectionFocus.VALUE?"value":"edit"):""):calc.error()?calc.errorMessage():calc.awaitingGoTo()?"Enter step number, then GO TO; C cancels":
            "Format: "+calc.grouping()+" • Memory: "+calc.memory().stripTrailingZeros().toPlainString()+" • GT: "+calc.grandTotal().stripTrailingZeros().toPlainString());
        info.setToolTipText(info.getText());
        StringBuilder text=new StringBuilder();if(tapeVisible){text.append(calc.model()==CommercialCalculator.Model.MJ_12D&&calc.totalRecordedSteps()>150?"REVIEW UNAVAILABLE (over 150 steps)\n":"REVIEW TAPE (first 150 steps)\n");int i=0;
            for(CommercialCalculator.Step step:calc.reviewableSteps())text.append(String.format(java.util.Locale.US,"%03d  %s%n",++i,step));}
        if(!tape.getText().contentEquals(text))tape.setText(text.toString());
        fitLcd();
        if(tapeScroll.isVisible()!=tapeVisible){tapeScroll.setVisible(tapeVisible);revalidate();}
        displayChanged.run();
    }
}
