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

/** Standalone, in-window DJ-120D and MJ-12D faces; NOT an Enhanced subtool.
 * The six-by-six geometry is read directly from Android's CommercialKeypadLayout. */
public final class CommercialDesktopPanel extends JPanel {
    private final CommercialCalculator.Model model;
    private final CommercialDesktopSession sessions;
    private final JLabel indicator=new JLabel("",SwingConstants.RIGHT);
    private final JLabel lcd=new JLabel("",SwingConstants.RIGHT);
    private final JLabel info=new JLabel("",SwingConstants.CENTER);
    private final Consumer<String> handler;
    // DJ settings use the calculator LCD and existing keys, not Swing input dialogs.
    private int settingsStep; // 0 normal, 1 rounding, 2 decimal precision
    private int settingsChoice;
    private static final String[] DECIMAL_LABELS={"Floating (F)","ADD2","0","1","2","3","4"};
    private static final int[] DECIMAL_VALUES={-1,-2,0,1,2,3,4};
    public CommercialDesktopPanel(CommercialCalculator.Model model,
            CommercialDesktopSession sessions,Runnable chooseProfile) {
        super(new BorderLayout(4,10));
        this.model=model;this.sessions=sessions;
        this.handler=this::press;
        setBackground(new Color(35,41,48));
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
        display.setPreferredSize(new Dimension(430,118));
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
            JButton button=new JButton(key);
            button.setFocusPainted(false);
            button.setFont(new Font(Font.SANS_SERIF,Font.BOLD,key.length()>9?11:15));
            button.setBackground(special(key)?new Color(168,206,224):new Color(219,228,233));
            button.setForeground(new Color(22,35,48));
            button.addActionListener(e->handler.accept(key));
            keyboard.add(button,c);
        }
        JPanel top=new JPanel(new BorderLayout(4,8));top.setOpaque(false);
        JButton chooser=new JButton("‹ Calculator modes");
        chooser.addActionListener(e->chooseProfile.run());
        top.add(chooser,BorderLayout.NORTH);top.add(heading,BorderLayout.CENTER);
        top.add(display,BorderLayout.SOUTH);
        JPanel bottom=new JPanel(new BorderLayout(4,5));bottom.setOpaque(false);
        info.setForeground(Color.WHITE);info.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,12));
        JButton reset=new JButton("Rear memory reset (confirmation)");
        reset.addActionListener(e->{
            int ok=JOptionPane.showConfirmDialog(this,
                "Clear this model's memory, grand total and review?", "Rear memory reset",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
            if(ok==JOptionPane.YES_OPTION){sessions.forModel(model).resetRearMemoryButton();sessions.persist(model);refresh();}
        });
        JPanel tools=new JPanel();tools.setOpaque(false);
        tools.add(reset);
        if(model==CommercialCalculator.Model.DJ_120D){
            JButton precision=new JButton("Rounding / Decimal");
            precision.addActionListener(e->showDjSettings());tools.add(precision);
        }
        bottom.add(info,BorderLayout.NORTH);bottom.add(tools,BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);add(keyboard,BorderLayout.CENTER);add(bottom,BorderLayout.SOUTH);
        refresh();
    }
    private static boolean special(String key){
        return key.equals("AC")||key.equals("C")||key.equals("=")||key.equals("GT")||key.equals("MU");
    }
    private void showDjSettings(){
        if(model!=CommercialCalculator.Model.DJ_120D)return;
        settingsStep=1;settingsChoice=calculator().rounding().ordinal();refresh();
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
        else if("BACK".equals(key)||"DEL".equals(key))translated="C";
        else if("*".equals(key))translated="×";
        else if("/".equals(key))translated="÷";
        else if("ENTER".equals(key)||"EXE".equals(key))translated="=";
        else if("HOME".equals(key))return;
        sessions.press(model,translated);refresh();
    }
    public CommercialCalculator calculator(){return sessions.forModel(model);}
    public void refresh(){
        CommercialCalculator calc=calculator();
        if(settingsStep!=0){
            indicator.setText(settingsStep==1?"DJ-120D ROUNDING":"DJ-120D DECIMAL PLACES");
            lcd.setText(settingsStep==1?CommercialCalculator.Round.values()[settingsChoice].name():DECIMAL_LABELS[settingsChoice]);
            info.setText("▲▼ choose · = confirm · C cancel · calculator keypad controls this setting");
            return;
        }
        indicator.setText(calc.indicator());
        lcd.setText(calc.error()?"ERROR: "+calc.errorMessage():calc.display());
        info.setText("12 digits · 150-step review · model-specific memory/GT · independent session");
    }
}
