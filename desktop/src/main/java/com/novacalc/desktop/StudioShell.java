package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.*;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.*;

/** Desktop chrome around the original calculator/workflow components. */
final class StudioShell extends JPanel {
    static final CalculatorProfile[] PROFILES={CalculatorProfile.CW,CalculatorProfile.ES,
        CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D,CalculatorProfile.ENHANCED};
    private static final String[] COMPACT={"CW","ES","DJ","MJ","Adv."};
    static final int[] PROFILE_DIGITS={2,1,4,5,3};
    static final String[] NAMES={"Scientific Menu","Scientific Classic","Business Review","Business Compact","Advanced"};
    private static final String[][] NOTES={
        {"Textbook notation", "and menu-driven", "functions."},
        {"Direct access with","SHIFT and ALPHA."},
        {"Check and correct","entries, with a","running grand total."},
        {"A compact keypad","for totals and","memory."},
        {"Graphing, symbolic","math and engineering","tools."}};
    record Entry(String expression,String result){}
    private final JPanel strip=new JPanel(new BorderLayout(10,0));
    private final JPanel stripControls=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));
    private final JButton settingsButton=StudioTheme.button("Settings",StudioTheme.Key.FUNCTION);
    private final JButton touchButton=StudioTheme.button("Touch",StudioTheme.Key.FUNCTION);
    private Runnable touchToggle=()->{};
    private final JPanel stage=new JPanel(new BorderLayout(12,0));
    private final JPanel intro=new JPanel();
    private final JPanel history=new JPanel(new BorderLayout(0,12));
    private final JPanel rows=new JPanel();
    private final JLabel count=StudioTheme.label("",11,StudioTheme.MUTED,false,false);
    private final JToggleButton[] tabs=new JToggleButton[PROFILES.length];
    private final JScrollPane scroll;
    private final JPanel content;
    private TouchViewport touchViewport;
    private List<Entry> displayed=List.of();
    private int selected=-1;
    private boolean immersive,expanded,historyEnabled=true;
    StudioShell(JPanel content,java.util.function.Consumer<CalculatorProfile> choose,
                BiConsumer<JButton,java.awt.event.ActionEvent> settings){
        super(new BorderLayout());
        this.content=content;
        setName("arcmath.studioShell");setBackground(StudioTheme.CANVAS);
        strip.setBackground(StudioTheme.PANEL);strip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,StudioTheme.LINE),BorderFactory.createEmptyBorder(8,14,8,14)));
        JPanel tabRow=new JPanel(new GridLayout(1,5,5,0));tabRow.setOpaque(false);
        ButtonGroup group=new ButtonGroup();
        for(int i=0;i<tabs.length;i++){
            final int index=i;
            JToggleButton b=new JToggleButton("0"+PROFILE_DIGITS[i]+"   "+NAMES[i]);
            b.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI(){
                @Override public void paint(Graphics raw,JComponent component){
                    var tab=(JToggleButton)component;Graphics2D g=(Graphics2D)raw.create();StudioTheme.antialias(g);
                    int w=tab.getWidth(),h=tab.getHeight();
                    if(tab.isSelected()||tab.getModel().isRollover()){
                        g.setColor(tab.isSelected()?new Color(42,47,48):new Color(36,41,42));
                        g.fillRoundRect(0,0,w,h,10,10);
                        g.setColor(StudioTheme.LINE);g.drawRoundRect(0,0,w-1,h-1,10,10);
                    }
                    if(tab.isSelected()){
                        g.setColor(StudioTheme.GOLD);g.fillRoundRect(0,7,2,h-14,2,2);
                    }
                    if(tab.hasFocus()){
                        g.setColor(StudioTheme.GOLD);g.drawRoundRect(3,3,w-7,h-7,8,8);
                    }
                    super.paint(g,component);g.dispose();
                }
            });
            b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);b.setOpaque(false);b.setRolloverEnabled(true);
            b.setName("arcmath.profile."+PROFILES[i].name());b.setToolTipText(NAMES[i]+" (Ctrl+"+PROFILE_DIGITS[i]+")");
            b.getAccessibleContext().setAccessibleName(NAMES[i]);
            b.setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));b.setMargin(new Insets(4,4,4,4));
            b.addActionListener(e->choose.accept(PROFILES[index]));
            tabs[i]=b;group.add(b);tabRow.add(b);
        }
        settingsButton.setName("arcmath.settings");settingsButton.setPreferredSize(new Dimension(101,36));
        settingsButton.addActionListener(e->settings.accept(settingsButton,e));
        touchButton.setName("arcmath.touchToggle");touchButton.setPreferredSize(new Dimension(72,36));
        touchButton.addActionListener(e->touchToggle.run());updateTouchButton();
        stripControls.setOpaque(false);
        stripControls.add(touchButton);stripControls.add(settingsButton);
        strip.add(tabRow,BorderLayout.CENTER);strip.add(stripControls,BorderLayout.EAST);
        stage.setOpaque(false);stage.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        intro.setOpaque(false);intro.setLayout(new BoxLayout(intro,BoxLayout.Y_AXIS));intro.setPreferredSize(new Dimension(145,1));
        history.setName("arcmath.history");history.setBackground(StudioTheme.PANEL);
        history.setPreferredSize(new Dimension(234,1));
        history.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(StudioTheme.LINE,1,true),
            BorderFactory.createEmptyBorder(15,13,14,13)));
        JPanel header=new JPanel();header.setOpaque(false);header.setLayout(new BoxLayout(header,BoxLayout.Y_AXIS));
        header.add(StudioTheme.label("CALCULATION LOG",10,StudioTheme.GOLD,true,false));
        header.add(Box.createVerticalStrut(5));header.add(StudioTheme.label("History",24,StudioTheme.TEXT,false,true));
        history.add(header,BorderLayout.NORTH);
        rows.setOpaque(false);rows.setLayout(new BoxLayout(rows,BoxLayout.Y_AXIS));
        scroll=new JScrollPane(rows,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createMatteBorder(1,0,0,0,StudioTheme.LINE));
        scroll.setOpaque(false);scroll.getViewport().setOpaque(false);scroll.getVerticalScrollBar().setUnitIncrement(16);
        history.add(scroll,BorderLayout.CENTER);
        count.setBorder(BorderFactory.createMatteBorder(1,0,0,0,StudioTheme.LINE));history.add(count,BorderLayout.SOUTH);
        stage.add(content,BorderLayout.CENTER);stage.add(intro,BorderLayout.WEST);stage.add(history,BorderLayout.EAST);
        add(strip,BorderLayout.NORTH);add(stage,BorderLayout.CENTER);
        adapt();
    }
    @Override public void doLayout(){
        adapt();super.doLayout();strip.doLayout();
        // Allocate labels from the actual responsive tab-row width after the
        // Touch/Fit and Settings controls receive their own minimum targets.
        tabs[0].getParent().doLayout();
        int slot=Math.max(1,tabs[0].getWidth());
        for(int i=0;i<tabs.length;i++){
            String numbered="0"+PROFILE_DIGITS[i]+"   "+NAMES[i], caption=COMPACT[i];
            var metrics=tabs[i].getFontMetrics(tabs[i].getFont());
            if(metrics.stringWidth(numbered)+12<=slot)caption=numbered;
            else if(metrics.stringWidth(NAMES[i])+12<=slot)caption=NAMES[i];
            if(!tabs[i].getText().equals(caption))tabs[i].setText(caption);
        }
    }
    void setImmersive(boolean value){immersive=value;adapt();revalidate();}
    void toggleHistory(){historyEnabled=!historyEnabled;adapt();}
    boolean canDockHistory(){return !isLargeKeys()&&(getWidth()==0||getWidth()>=(expanded?1260:930));}
    void showHistory(Component parent){
        if(canDockHistory()){toggleHistory();return;}
        JTextArea text=new JTextArea(15,30);text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);
        StringBuilder lines=new StringBuilder();
        for(Entry e:displayed)lines.append(e.expression()).append(" = ").append(e.result()).append('\n').append('\n');
        text.setText(lines.length()==0?"No entries in this profile yet.":lines.toString());text.setCaretPosition(0);
        JOptionPane.showMessageDialog(parent,new JScrollPane(text),"Calculation history",JOptionPane.PLAIN_MESSAGE);
    }
    void setExpanded(boolean value){if(expanded!=value){expanded=value;adapt();}updateTouchMinimum();}
    boolean isLargeKeys(){return touchViewport!=null;}
    void setTouchToggleAction(Runnable toggle){touchToggle=java.util.Objects.requireNonNull(toggle);}
    private void updateTouchButton(){
        touchButton.setText(isLargeKeys()?"Fit":"Touch");
        String purpose=isLargeKeys()?"Fit calculator to window":"Large keys / touch view";
        touchButton.setToolTipText(purpose);touchButton.getAccessibleContext().setAccessibleName(purpose);
    }
    TouchViewport touchViewport(){return touchViewport;}
    void setLargeKeys(boolean enabled,java.util.function.Supplier<Component> face,java.util.function.Supplier<Component> panel,Runnable fit){
        if(enabled==isLargeKeys())return;
        if(enabled){
            stage.remove(content);
            touchViewport=new TouchViewport(content,face,panel,fit);
            stage.add(touchViewport,BorderLayout.CENTER);updateTouchMinimum();
        }else{
            stage.remove(touchViewport);touchViewport.release();touchViewport=null;
            stage.add(content,BorderLayout.CENTER);
        }
        updateTouchButton();adapt();revalidate();repaint();
    }
    private void updateTouchMinimum(){
        if(touchViewport==null)return;
        CalculatorProfile profile=selected>=0?PROFILES[selected]:CalculatorProfile.CW;
        Dimension min=expanded?new Dimension(1080,900):
            profile==CalculatorProfile.DJ_120D?new Dimension(520,730):
            profile==CalculatorProfile.MJ_12D?new Dimension(465,650):new Dimension(440,900);
        touchViewport.minimumCanvas(min,expanded);
    }
    private void adapt(){
        int w=getWidth()>0?getWidth():1150;
        Dimension touchSize=new Dimension(w<650?54:72,36);
        Dimension settingsSize=new Dimension(w<650?76:101,36);
        if(!touchButton.getPreferredSize().equals(touchSize))touchButton.setPreferredSize(touchSize);
        if(!settingsButton.getPreferredSize().equals(settingsSize))settingsButton.setPreferredSize(settingsSize);
        strip.setVisible(!immersive);intro.setVisible(!immersive&&!expanded&&!isLargeKeys()&&w>=1150);
        history.setVisible(!immersive&&!isLargeKeys()&&historyEnabled&&canDockHistory());
        int vertical=immersive?0:10,horizontal=immersive?0:14;
        Insets existing=stage.getInsets();
        if(existing.top!=vertical||existing.left!=horizontal)
            stage.setBorder(BorderFactory.createEmptyBorder(vertical,horizontal,vertical,horizontal));
    }
    void select(CalculatorProfile profile,List<Entry> items){
        int index=java.util.Arrays.asList(PROFILES).indexOf(profile);
        if(index<0)return;
        boolean changed=index!=selected;
        if(changed){
            selected=index;tabs[index].setSelected(true);updateTouchMinimum();
            for(int i=0;i<tabs.length;i++){
                boolean active=i==index;
                tabs[i].setForeground(active?StudioTheme.TEXT:StudioTheme.MUTED);
                tabs[i].setBorder(BorderFactory.createEmptyBorder(2,3,2,3));
            }
            intro.removeAll();intro.add(Box.createVerticalStrut(40));
            intro.add(StudioTheme.label("PROFILE  /  0"+(index+1),11,StudioTheme.GOLD,true,false));
            intro.add(Box.createVerticalStrut(10));
            for(String part:NAMES[index].split(" "))intro.add(StudioTheme.label(part,25,StudioTheme.TEXT,false,true));
            intro.add(Box.createVerticalStrut(13));
            intro.add(StudioTheme.label(index<2?"SCIENTIFIC SERIES":index<4?"BUSINESS SERIES":"TECHNICAL WORKSPACE",
                9,StudioTheme.MUTED,true,false));
            intro.add(Box.createVerticalStrut(8));
            for(String line:NOTES[index])intro.add(StudioTheme.label(line,12,StudioTheme.MUTED,false,false));
            intro.revalidate();intro.repaint();
        }
        if(!changed&&items.equals(displayed))return;
        displayed=List.copyOf(items);rows.removeAll();rows.add(Box.createVerticalStrut(10));
        if(items.isEmpty()){
            JLabel empty=StudioTheme.label("No entries in this profile yet",11,StudioTheme.MUTED,false,false);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);rows.add(empty);
        }
        for(int i=0;i<items.size();i++){
            Entry entry=items.get(i);
            JPanel row=new JPanel(new BorderLayout(0,4));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);row.setMaximumSize(new Dimension(Integer.MAX_VALUE,56));
            row.setBorder(BorderFactory.createCompoundBorder(
                i==0?BorderFactory.createLineBorder(StudioTheme.LINE,1,true):BorderFactory.createMatteBorder(0,0,1,0,StudioTheme.LINE),
                BorderFactory.createEmptyBorder(8,7,8,7)));
            row.setBackground(i==0?new Color(40,45,46):StudioTheme.PANEL);
            JLabel expr=StudioTheme.label(String.format(java.util.Locale.ROOT,"%02d  %s",i+1,entry.expression()),11,StudioTheme.MUTED,true,false);
            JLabel ans=StudioTheme.label(entry.result(),17,StudioTheme.TEXT,false,true);
            expr.setToolTipText(plainTooltip(entry.expression()));ans.setToolTipText(plainTooltip(entry.result()));
            row.add(expr,BorderLayout.NORTH);row.add(ans,BorderLayout.CENTER);
            rows.add(row);rows.add(Box.createVerticalStrut(4));
        }
        count.setText(" "+items.size()+(items.size()==1?" entry":" entries")+"   /   This profile");
        scroll.getVerticalScrollBar().setValue(0);rows.revalidate();rows.repaint();
    }
    private static String plainTooltip(String value){return " "+value;}
}
