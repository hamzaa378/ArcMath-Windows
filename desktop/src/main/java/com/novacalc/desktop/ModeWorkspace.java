package com.novacalc.desktop;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.AbstractAction;
import java.awt.event.ActionEvent;
import com.novacalc.app.math.PhysicalKeyMap;

/** Inline editor for non-scalar modes. Never creates a desktop window or a second parser. */
public final class ModeWorkspace extends JPanel {
    private final DesktopModeService engine;
    private final DesktopModel model;
    private final Runnable onClose;
    private final Consumer<String> onResult;
    private int activeField;
    private final String workspaceMode;
    private final JComboBox<String> operation;
    private final JLabel[] labels=new JLabel[4];
    private final JTextArea[] inputs=new JTextArea[4];
    private final JTextArea output=new JTextArea(11,50);

    public ModeWorkspace(DesktopModel model,DesktopModeService engine,Runnable onClose,Consumer<String> onResult){
        this.model=model;this.engine=engine;this.onClose=onClose;this.onResult=onResult;this.workspaceMode=model.mode();
        if(!engine.supported(model.mode())||engine.operations(model.mode()).length==0)
            throw new IllegalArgumentException("Not a desktop workspace: "+model.mode());
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(450,640));
        setMinimumSize(new Dimension(350,440));
        setBackground(new Color(34,40,48));
        JPanel content=new JPanel(new BorderLayout(9,9));
        content.setBorder(BorderFactory.createEmptyBorder(13,13,13,13));
        content.setBackground(new Color(230,235,235));
        JLabel help=new JLabel("  "+model.mode()+"  ·  in-window mode editor");
        help.setFont(help.getFont().deriveFont(Font.BOLD,15f));
        content.add(help,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(0,1,4,4));
        operation=new JComboBox<>(engine.operations(model.mode()));
        JPanel selector=new JPanel(new BorderLayout(8,4));
        selector.add(new JLabel("Operation"),BorderLayout.WEST);selector.add(operation,BorderLayout.CENTER);
        form.add(selector);
        for(int i=0;i<4;i++){
            JPanel group=new JPanel(new BorderLayout(4,3));labels[i]=new JLabel();inputs[i]=new JTextArea(2,45);
            inputs[i].setFont(new Font(Font.MONOSPACED,Font.PLAIN,13));
            inputs[i].setLineWrap(false);
            JScrollPane scroller=new JScrollPane(inputs[i]);
            scroller.setPreferredSize(new Dimension(470,45));
            final int fieldIndex=i;
            inputs[i].addFocusListener(new FocusAdapter(){@Override public void focusGained(FocusEvent e){activeField=fieldIndex;}});
            group.add(labels[i],BorderLayout.NORTH);group.add(scroller,BorderLayout.CENTER);form.add(group);
        }
        center.add(form,BorderLayout.NORTH);
        output.setEditable(false);output.setLineWrap(false);
        output.setFont(new Font(Font.MONOSPACED,Font.PLAIN,15));
        output.setBackground(new Color(218,231,207));output.setForeground(new Color(27,44,33));
        JPanel results=new JPanel(new BorderLayout(4,4));
        results.add(new JLabel("Full results (scroll horizontally for all digits)"),BorderLayout.NORTH);
        results.add(new JScrollPane(output),BorderLayout.CENTER);
        center.add(results,BorderLayout.CENTER);
        content.add(center,BorderLayout.CENTER);
        JButton evaluate=new JButton("Calculate");evaluate.addActionListener(e->calculate());
        JButton close=new JButton("Back to calculator");close.addActionListener(e->onClose.run());
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));buttons.add(evaluate);buttons.add(close);
        content.add(buttons,BorderLayout.SOUTH);
        operation.addActionListener(e->configure());
        configure();add(content,BorderLayout.CENTER);
        // Ctrl+Enter is intentionally local to this editor, not the scalar AST entry.
        getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ctrl ENTER"),"mode-calculate");
        getActionMap().put("mode-calculate",new AbstractAction(){@Override public void actionPerformed(ActionEvent e){calculate();}});
        onResult.accept(model.mode()+" · "+operation.getSelectedItem()+"|Select an operation and enter data");
    }
    private void field(int index,String label,String defaultText){
        labels[index].setText(label);inputs[index].setText(defaultText);
        labels[index].setEnabled(true);inputs[index].setEnabled(true);
    }
    private void configure(){
        String mode=model.mode(),op=(String)operation.getSelectedItem();
        for(int i=0;i<4;i++){labels[i].setText("Unused");inputs[i].setText("");inputs[i].setEnabled(false);labels[i].setEnabled(false);}
        output.setText("");
        onResult.accept(mode+" · "+op+"|Enter values in the editor");
        switch(mode){
            case "STAT":case "Statistics":
                field(0,"X data (comma / space / newlines)","2, 4, 6, 8");
                if("Linear regression".equals(op))field(1,"Y data (matching X)","3, 7, 11, 15");break;
            case "Distribution":
                if("Normal PDF".equals(op)){field(0,"x","0");field(1,"Mean","0");field(2,"Std deviation","1");}
                else if("Normal CDF".equals(op)){field(0,"Lower bound","-1");field(1,"Upper bound","1");field(2,"Mean","0");field(3,"Std deviation","1");}
                else if("Inverse normal".equals(op)){field(0,"Area (0–1)","0.975");field(1,"Mean","0");field(2,"Std deviation","1");}
                else if(op.startsWith("Binomial")){field(0,"Trials n","10");field(1,"Successes x","3");field(2,"Probability p","0.5");}
                else {field(0,"Count x","3");field(1,"Mean λ","2");}break;
            case "TABLE":case "Table":
                field(0,"Function f(x) (original AST notation)","x^2+1");field(1,"Start","0");field(2,"End","5");field(3,"Step","1");break;
            case "Spreadsheet":
                if(!"Show sheet".equals(op)&&!"Clear sheet".equals(op))field(0,"Cell (A1–E45)","A1");
                if("Set cell".equals(op))field(1,"Value / formula, e.g. =2+3","=2+3");break;
            case "BASE-N":case "Base-N":
                field(0,"Expression in selected base (AND, OR, XOR, +, -, etc.)", "Hexadecimal".equals(op)?"FF+1": "Binary".equals(op)?"1010+1":"10+15");break;
            case "EQN":case "Equation":
                if("Linear system".equals(op)||"Solve linear system".equals(op)){
                    field(0,"Coefficient rows (semicolon separates rows)","2, 1; 1, -1");field(1,"Right-hand values","5, 1");
                }else if("Polynomial roots".equals(op))field(0,"Coefficients (highest power first)","1, -3, 2");
                else {field(0,"Equation (e.g. x^2=9)","x^2=9");field(1,"Variable","x");field(2,"Initial guess","2");}break;
            case "Inequality":field(0,"Polynomial coefficients (highest first)","1, 0, -4");break;
            case "MATRIX":case "Matrix":
                field(0,"Matrix A (semicolon separates rows)","1, 2; 3, 4");
                if("Add".equals(op)||"Multiply".equals(op))field(1,"Matrix B","2, 0; 0, 2");break;
            case "VECTOR":case "Vector":
                field(0,"Vector A (2 or 3 components)","1, 2, 3");
                if(!"Magnitude".equals(op)&&!"Unit".equals(op))field(1,"Vector B","4, 5, 6");break;
            case "Ratio":field(0,"A","2");field(1,"B","3");field(2,op.equals("A:B = X:D")?"D":"C","9");break;
            case "Math Box":field(0,"Number of coins/dice (1–3)","2");field(1,"Trials (1–250)","10");break;
            default:break;
        }
    }
    public void calculate(){
        try{
            String[] args=new String[4];for(int i=0;i<4;i++)args[i]=inputs[i].getText();
            output.setText(engine.run(model.mode(),(String)operation.getSelectedItem(),args[0],args[1],args[2],args[3]));
            output.setCaretPosition(0);
            onResult.accept(model.mode()+" · "+operation.getSelectedItem()+"|"+output.getText());
        }catch(RuntimeException error){
            output.setText("ERROR: "+error.getMessage());
            output.setCaretPosition(0);
            onResult.accept(model.mode()+" · "+operation.getSelectedItem()+"|"+output.getText());
        }
    }
    public boolean belongsToMode(String mode){return workspaceMode.equals(mode);}
    public String outputText(){return output.getText();}
    public String operation(){return (String)operation.getSelectedItem();}
    public void selectOperation(String choice){operation.setSelectedItem(choice);}
    public void setField(int index,String value){inputs[index].setText(value);}
    public String fieldText(int index){return inputs[index].getText();}
    public void focusFirstField(){
        for(int i=0;i<inputs.length;i++)if(inputs[i].isEnabled()){activeField=i;inputs[i].requestFocusInWindow();return;}
        operation.requestFocusInWindow();
    }
    public void focusForEdit(){
        if(activeField>=0&&activeField<inputs.length&&inputs[activeField].isEnabled())inputs[activeField].requestFocusInWindow();
        else focusFirstField();
    }
    private JTextArea currentField(){
        if(activeField>=0&&activeField<inputs.length&&inputs[activeField].isEnabled())return inputs[activeField];
        for(int i=0;i<inputs.length;i++)if(inputs[i].isEnabled()){activeField=i;return inputs[i];}
        return null;
    }
    private void insert(String value){
        JTextArea field=currentField();if(field==null)return;
        field.replaceSelection(value);field.requestFocusInWindow();
    }
    private void erase(){
        JTextArea field=currentField();if(field==null)return;
        int start=field.getSelectionStart(),end=field.getSelectionEnd();
        if(start==end && start>0)start=field.getText().offsetByCodePoints(start,-1);
        field.replaceRange("",start,end);field.requestFocusInWindow();
    }
    private void moveCaret(int direction){
        JTextArea field=currentField();if(field==null)return;
        int pos=field.getCaretPosition();
        if(direction<0&&pos>0)pos=field.getText().offsetByCodePoints(pos,-1);
        else if(direction>0&&pos<field.getText().length())pos=field.getText().offsetByCodePoints(pos,1);
        field.setCaretPosition(pos);field.requestFocusInWindow();
    }
    private void navigate(int direction){
        int index=activeField;
        for(int n=0;n<inputs.length;n++){index=(index+direction+inputs.length)%inputs.length;
            if(inputs[index].isEnabled()){activeField=index;inputs[index].requestFocusInWindow();return;}
        }
    }
    /** Routes mouse presses on the original calculator keys to the active inline field. */
    public void applyPhysicalKey(String key){
        switch(key){
            case "SHIFT":case "ALPHA":model.press(key);return;
            case "EXE":case "=":case "OK":calculate();return;
            case "AC":{JTextArea f=currentField();if(f!=null){f.setText("");f.requestFocusInWindow();}return;}
            case "DEL":erase();return;
            case "LEFT":moveCaret(-1);return;
            case "RIGHT":moveCaret(1);return;
            case "UP":navigate(-1);return;
            case "DOWN":navigate(1);return;
            case "ON":return;
            default:break;
        }
        if(model.shift()){
            String shifted=PhysicalKeyMap.shiftToken(model.cwLayout(),key);model.press("SHIFT");
            if(shifted!=null)insert(shifted);return;
        }
        if(model.alpha()){
            String alpha=model.cwLayout()?null:PhysicalKeyMap.alphaToken(key);model.press("ALPHA");
            if(alpha!=null)insert(alpha);return;
        }
        switch(key){
            case "×":insert("*");break;
            case "÷":insert("/");break;
            case "−":case "(-)":insert("-");break;
            case "x²":insert("^2");break;
            case "xʸ":insert("^");break;
            case "√":insert("sqrt(");break;
            case "log□":case "log":insert("log(");break;
            case "ln":insert("ln(");break;
            case "×10ˣ":insert("E");break;
            case "a b/c":insert("/");break;
            case "sin":case "cos":case "tan":insert(key+"(");break;
            case "Ans":insert("ans");break;
            case "π":insert("π");break;
            default:if(key.matches("[0-9.]|[+()^,]|[a-zA-Z]"))insert(key);
        }
    }
}

