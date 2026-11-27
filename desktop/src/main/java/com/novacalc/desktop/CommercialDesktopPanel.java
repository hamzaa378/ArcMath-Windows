package com.novacalc.desktop;

import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.ui.CommercialKeypadLayout;
import com.novacalc.app.ui.PhysicalKeyPalette;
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
        super(new BorderLayout(4,10));
        this.model=model;this.sessions=sessions;
        this.handler=this::press;
        boolean djModel=model==CommercialCalculator.Model.DJ_120D;
        setBackground(djModel?new Color(57,58,74):new Color(46,44,46));
        setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JPanel display=new JPanel(new BorderLayout(2,7));
        display.setBackground(new Color(207,218,197));
        display.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(87,106,92),4),
            BorderFactory.createEmptyBorder(14,10,16,10)));
        JLabel heading=new JLabel(model==CommercialCalculator.Model.DJ_120D ?
            "ArcMath Studio · DJ-120D" : "ArcMath Studio · MJ-12D",SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF,Font.BOLD,19));
        heading.setForeground(new Color(237,243,247));
        indicator.setFont(new Font(Font.MONOSPACED,Font.PLAIN,15));
        indicator.setForeground(new Color(44,52,42));
        lcd.setFont(new Font(Font.MONOSPACED,Font.BOLD,32));
        lcd.setForeground(new Color(22,42,34));
        display.add(indicator,BorderLayout.NORTH);
        display.add(lcd,BorderLayout.CENTER);
        display.setPreferredSize(new Dimension(djModel?430:380,djModel?100:91));
        JPanel keyboard=new JPanel(new GridBagLayout());
        keyboard.setOpaque(false);
        CommercialKeypadLayout layout=CommercialKeypadLayout.forModel(model);
        for(int row=0;row<6;row++)for(int col=0;col<6;col++){
            String key=layout.keyAt(row,col);
            if(key==null)continue;
            GridBagConstraints c=new GridBagConstraints();
            c.gridx=col;c.gridy=row;
            c.gridheight="+".equals(key)?2:1;
            c.weightx=1;c.weighty=c.gridheight;
            c.fill=GridBagConstraints.BOTH;c.insets=new Insets(3,3,3,3);
            // Keep a uniform hardware matrix. Long Android-labelled keys must
            // not widen their columns and compress MU / GT into ellipses.
            String faceLabel=key;
            if("AUTO REVIEW".equals(key))faceLabel="<html><center>AUTO<br>REVIEW</center></html>";
            else if("GO TO".equals(key))faceLabel="<html><center>GO<br>TO</center></html>";
            JButton button=new JButton(faceLabel);
            button.setMargin(new Insets(1,1,1,1));
            button.setPreferredSize(new Dimension(48,58));
            button.setMinimumSize(new Dimension(32,36));
            button.setFocusPainted(true);
            button.setToolTipText("Commercial key " + key);
            button.setFont(new Font(Font.SANS_SERIF,Font.BOLD,key.equals("CORRECT")?9:key.length()>7?11:14));
            boolean dj=model==CommercialCalculator.Model.DJ_120D;
            button.setOpaque(true);
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(20,20,24),1,true),
                BorderFactory.createEmptyBorder(2,2,2,2)));
            button.setPreferredSize(new Dimension(48,djModel?52:43));
            button.setBackground(new Color(PhysicalKeyPalette.commercialFill(dj,key),true));
            button.setForeground(new Color(PhysicalKeyPalette.commercialInk(dj,key),true));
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
        JButton chooser=new JButton("‹ Calculator modes");
        chooser.addActionListener(e->chooseProfile.run());
        JButton options=new JButton("Options");options.addActionListener(e->showOptions());
        JPanel header=new JPanel(new BorderLayout(4,0));header.setOpaque(false);
        header.add(chooser,BorderLayout.WEST);header.add(options,BorderLayout.EAST);
        top.add(header,BorderLayout.NORTH);
        JPanel faceHeader=new JPanel(new BorderLayout(8,2));faceHeader.setOpaque(false);
        heading.setFont(new Font(Font.SANS_SERIF,Font.BOLD,15));
        JPanel solar=new JPanel();solar.setPreferredSize(new Dimension(djModel?110:88,24));
        solar.setBackground(new Color(55,38,33));solar.setBorder(BorderFactory.createLineBorder(new Color(27,23,25),2));
        solar.getAccessibleContext().setAccessibleName("Decorative solar panel");
        faceHeader.add(heading,BorderLayout.WEST);faceHeader.add(solar,BorderLayout.EAST);
        top.add(faceHeader,BorderLayout.CENTER);
        if(model==CommercialCalculator.Model.DJ_120D){
            JPanel displayWithSelectors=new JPanel(new BorderLayout());displayWithSelectors.setOpaque(false);
            displayWithSelectors.add(display,BorderLayout.CENTER);displayWithSelectors.add(djSelectors(),BorderLayout.SOUTH);
            top.add(displayWithSelectors,BorderLayout.SOUTH);
        }else top.add(display,BorderLayout.SOUTH);
        JPanel bottom=new JPanel(new BorderLayout(4,5));bottom.setOpaque(false);
        info.setForeground(Color.WHITE);info.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,12));
        JButton reset=new JButton("Rear memory reset (confirmation)");
        reset.addActionListener(e->{
            int ok=JOptionPane.showConfirmDialog(this,
                "Clear this model's memory, grand total and review?", "Rear memory reset",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
            if(ok==JOptionPane.YES_OPTION){shutdown();sessions.forModel(model).resetRearMemoryButton();sessions.persist(model);setTapeVisible(false);}
        });
        JPanel tools=new JPanel();tools.setOpaque(false);
        tools.add(reset);
        if(model==CommercialCalculator.Model.DJ_120D){
            JButton precision=new JButton("Rounding / Decimal");
            precision.addActionListener(e->showDjSettings());tools.add(precision);
        }
        bottom.add(info,BorderLayout.NORTH);bottom.add(tools,BorderLayout.SOUTH);
        tape.setEditable(false);tape.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
        bottom.add(tapeScroll,BorderLayout.CENTER);
        add(top,BorderLayout.NORTH);add(keyboard,BorderLayout.CENTER);add(bottom,BorderLayout.SOUTH);
        refresh();
    }
    private void showOptions(){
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
        if(reviewing&&("AUTO REVIEW".equals(translated)||"▲".equals(translated)||"▼".equals(translated))){refresh();return;}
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
        lcd.setToolTipText(shown);
        CommercialCalculator.Step active=calc.activeStep();
        info.setText(calc.isDisplaySetup()?"Select "+(calc.displaySetupSlot()==0?"first":"second")+" format with ▲ / ▼; DISP saves; C cancels":
            active!=null?"Review: "+active:calc.error()?calc.errorMessage():calc.awaitingGoTo()?"Enter step number, then GO TO; C cancels":
            "Format: "+calc.grouping()+" • Memory: "+calc.memory().stripTrailingZeros().toPlainString()+" • GT: "+calc.grandTotal().stripTrailingZeros().toPlainString());
        StringBuilder text=new StringBuilder();if(tapeVisible){text.append("REVIEW TAPE (first 150 steps)\n");int i=0;
            for(CommercialCalculator.Step step:calc.reviewableSteps())text.append(String.format(java.util.Locale.US,"%03d  %s%n",++i,step));}
        tape.setText(text.toString());tapeScroll.setVisible(tapeVisible);
    }
}
