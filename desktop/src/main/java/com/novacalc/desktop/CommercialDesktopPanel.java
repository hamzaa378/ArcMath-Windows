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
    private final JLabel lcd=new SegmentLcd();
    private final JLabel info=new JLabel("",SwingConstants.CENTER);
    private final Consumer<String> handler;
    private final JTextArea tape=new JTextArea(5,28);
    private final JScrollPane tapeScroll=new JScrollPane(tape);
    private final Timer autoReview=new Timer(500,e->autoTick());
    private final Timer heldReview=new Timer(120,e->heldTick());
    private int autoIndex,heldDirection;
    private final java.util.List<Timer> pressTimers=new java.util.ArrayList<>();
    private boolean tapeVisible;
    private Runnable displayChanged=()->{};
    void onDisplayChanged(Runnable callback){displayChanged=callback;}
    private JPanel housing;
    public void shutdown(){autoReview.stop();heldReview.stop();for(Timer timer:pressTimers)timer.stop();}
    @Override public void removeNotify(){shutdown();super.removeNotify();}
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
    public void startHeldReview(int direction){shutdown();if(!calculator().canReview())return;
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
                    g.setColor(new Color(23,24,30));g.fillRoundRect(x,y+4,26,6,6,6);
                    g.setColor(new Color(91,95,107));g.drawLine(x+2,y+3,x+24,y+3);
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
    private JPanel djSelectors(){
        JPanel panel=new JPanel(new java.awt.GridLayout(2,1));panel.setOpaque(false);
        JPanel round=new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER,4,0));round.setOpaque(false);
        JPanel dec=new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER,4,0));dec.setOpaque(false);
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
    private static final String[] DECIMAL_LABELS={"Floating (F)","ADD2","0","1","2","3","4"};
    private static final int[] DECIMAL_VALUES={-1,-2,0,1,2,3,4};
    public CommercialDesktopPanel(CommercialCalculator.Model model,
            CommercialDesktopSession sessions,Runnable chooseProfile) {
        super(new java.awt.GridBagLayout());
        this.model=model;this.sessions=sessions;
        this.handler=this::press;
        boolean djModel=model==CommercialCalculator.Model.DJ_120D;
        setBackground(StudioTheme.CANVAS);
        housing=new JPanel(new BorderLayout(0,7)){
            @Override protected void paintComponent(java.awt.Graphics raw){
                java.awt.Graphics2D g=(java.awt.Graphics2D)raw.create();
                StudioTheme.antialias(g);StudioTheme.body(g,6,3,getWidth()-12,getHeight()-15,26);g.dispose();
            }
        };
        housing.setOpaque(false);housing.setBorder(BorderFactory.createEmptyBorder(13,20,20,20));
        JPanel display=new JPanel(new BorderLayout(2,4)){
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
        display.setPreferredSize(new Dimension(10,djModel?96:83));
        JPanel keyboard=new JPanel(new GridBagLayout()){
            @Override public void doLayout(){
                super.doLayout();
                for(java.awt.Component component:getComponents()){
                    if(!(component instanceof JButton b))continue;
                    String full=(String)b.getClientProperty("arcmath.fullCap");
                    String shortCap=(String)b.getClientProperty("arcmath.shortCap");
                    if(full==null||shortCap==null)continue;
                    Font normal=(Font)b.getClientProperty("arcmath.capFont");
                    int usable=b.getWidth()-b.getInsets().left-b.getInsets().right-2;
                    boolean wide=b.getFontMetrics(normal).stringWidth(full)<=usable;
                    String label=wide?full:shortCap;
                    Font font=wide?normal:normal.deriveFont(Math.min(normal.getSize2D(),9f));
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
                case "AUTO REVIEW" -> "AUTO RVW";case "▲" -> "◂ CHECK";case "▼" -> "CHECK ▸";
                case "C" -> "C";case "▶" -> "▸";case "+/-" -> "+/−";case "M-" -> "M−";case "-" -> "−";default -> key;
            };
            boolean numeric=key.matches("[0-9.]+")||java.util.Set.of("+","-","×","÷","%","+/-").contains(key);
            StudioTheme.Key style=java.util.Set.of("AC","C").contains(key)?StudioTheme.Key.ALPHA:
                "=".equals(key)?StudioTheme.Key.ACCENT:
                java.util.Set.of("GT","MU").contains(key)?StudioTheme.Key.SECONDARY:
                numeric?StudioTheme.Key.NUMERIC:StudioTheme.Key.FUNCTION;
            JButton button=StudioTheme.button(faceLabel,style);
            button.setName("arcmath.business.key."+key);
            button.getAccessibleContext().setAccessibleName(key);
            button.setForeground(StudioTheme.TEXT);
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
                case "AUTO REVIEW" -> "AUTO";case "CORRECT" -> "CORR";case "GO TO" -> "GOTO";
                case "▲" -> "◂ CHK";case "▼" -> "CHK ▸";default -> faceLabel;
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
            keyboard.add(button,c);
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
        if(model==CommercialCalculator.Model.DJ_120D){
            JPanel displayWithSelectors=new JPanel(new BorderLayout());displayWithSelectors.setOpaque(false);
            displayWithSelectors.add(display,BorderLayout.CENTER);displayWithSelectors.add(djSelectors(),BorderLayout.SOUTH);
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
        bottom.add(info,BorderLayout.NORTH);bottom.add(tools,BorderLayout.CENTER);
        tape.setEditable(false);tape.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        tape.setBackground(StudioTheme.PANEL);tape.setForeground(StudioTheme.TEXT);
        tapeScroll.setPreferredSize(new Dimension(310,100));
        bottom.add(tapeScroll,BorderLayout.SOUTH);
        housing.add(top,BorderLayout.NORTH);housing.add(keyboard,BorderLayout.CENTER);
        // Body size is based on Casio's front footprints, not a width and height
        // independently clamped to preferred Swing component sizes.
        setLayout(new java.awt.LayoutManager(){
            public void addLayoutComponent(String name,java.awt.Component c){}
            public void removeLayoutComponent(java.awt.Component c){}
            public Dimension preferredLayoutSize(java.awt.Container parent){return djModel?new Dimension(520,680):new Dimension(455,550);}
            public Dimension minimumLayoutSize(java.awt.Container parent){return new Dimension(325,420);}
            public void layoutContainer(java.awt.Container parent){
                int footer=Math.min(bottom.getPreferredSize().height,parent.getHeight()/3);
                int available=Math.max(1,parent.getHeight()-footer-5);
                Dimension body=fittedBody(parent.getWidth(),available,djModel);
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
        if("AUTO REVIEW".equals(translated)){if(calculator().canReview()){autoIndex=0;autoReview.setInitialDelay(100);autoReview.start();}return;}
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
        String shown=calc.display();
        lcd.setText(shown);
        // Fit the 12-digit LCD under Windows font scaling without changing
        // the stored commercial result or hiding a trailing digit.
        int size=shown.length()>19?18:shown.length()>15?22:shown.length()>12?27:32;
        lcd.setFont(new Font(Font.MONOSPACED,Font.BOLD,size));
        lcd.setToolTipText(shown);lcd.getAccessibleContext().setAccessibleName("Calculator display: "+shown);
        CommercialCalculator.Step active=calc.activeStep();
        info.setText(calc.isDisplaySetup()?"Select "+(calc.displaySetupSlot()==0?"first":"second")+" format with ▲ / ▼; DISP saves; C cancels":
            active!=null?"Review: "+active:calc.error()?calc.errorMessage():calc.awaitingGoTo()?"Enter step number, then GO TO; C cancels":
            "Format: "+calc.grouping()+" • Memory: "+calc.memory().stripTrailingZeros().toPlainString()+" • GT: "+calc.grandTotal().stripTrailingZeros().toPlainString());
        info.setToolTipText(info.getText());
        StringBuilder text=new StringBuilder();if(tapeVisible){text.append("REVIEW TAPE (first 150 steps)\n");int i=0;
            for(CommercialCalculator.Step step:calc.reviewableSteps())text.append(String.format(java.util.Locale.US,"%03d  %s%n",++i,step));}
        if(!tape.getText().contentEquals(text))tape.setText(text.toString());
        if(tapeScroll.isVisible()!=tapeVisible){tapeScroll.setVisible(tapeVisible);revalidate();}
        displayChanged.run();
    }
}
