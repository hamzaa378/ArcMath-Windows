package com.novacalc.desktop;

import com.novacalc.app.math.AdvancedLinkedWorkbook;
import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.AbstractTableModel;

/** The native Android Advanced Linked Notebook, adapted as an in-window sheet.
 * A1..L64, formula evaluation, graph linkage and undo/redo come directly from
 * Android's AdvancedLinkedWorkbook, not from the CW Spreadsheet emulator.
 */
public final class AdvancedNotebookPanel extends JPanel {
    private final AdvancedStudioGraphSession session;
    private final AdvancedLinkedWorkbook notebook;
    private final JTable table;
    private final JLabel selected=new JLabel("A1");
    private final JLabel status=new JLabel("64 rows × 12 columns · live Android graph formulas");
    private final NotebookTableModel data=new NotebookTableModel();
    public AdvancedNotebookPanel(AdvancedStudioGraphSession session,Runnable onClose){
        super(new BorderLayout(4,6));
        if(session==null||onClose==null)throw new IllegalArgumentException("Notebook session and close action required");
        this.session=session;notebook=session.notebook();
        setPreferredSize(new Dimension(665,610));
        setBorder(BorderFactory.createEmptyBorder(7,7,7,7));
        JPanel toolbar=new JPanel(new FlowLayout(FlowLayout.LEFT,5,2));
        JButton undo=new JButton("Undo"),redo=new JButton("Redo"),close=new JButton("Back to Studio");
        undo.addActionListener(e->{try{notebook.undo();saveAndRefresh("Undid cell edit");}catch(RuntimeException bad){status.setText(bad.getMessage());}});
        redo.addActionListener(e->{try{notebook.redo();saveAndRefresh("Redid cell edit");}catch(RuntimeException bad){status.setText(bad.getMessage());}});
        close.addActionListener(e->onClose.run());
        toolbar.add(undo);toolbar.add(redo);toolbar.add(close);
        JLabel label=new JLabel("ARCMATH ADVANCED · LINKED NOTEBOOK",SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD,14f));
        JPanel north=new JPanel(new BorderLayout());north.add(label,BorderLayout.NORTH);north.add(toolbar,BorderLayout.SOUTH);
        add(north,BorderLayout.NORTH);
        table=new JTable(data);
        table.setCellSelectionEnabled(true);table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(29);table.setFont(table.getFont().deriveFont(13f));
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this::updateSelection);
        table.getColumnModel().getSelectionModel().addListSelectionListener(this::updateSelection);
        for(int c=0;c<table.getColumnCount();c++)table.getColumnModel().getColumn(c).setPreferredWidth(c==0?48:105);
        JScrollPane scroll=new JScrollPane(table);
        scroll.setRowHeaderView(rowNumbers());
        add(scroll,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout(4,3));
        footer.add(selected,BorderLayout.NORTH);footer.add(status,BorderLayout.SOUTH);
        add(footer,BorderLayout.SOUTH);
        table.changeSelection(0,1,false,false);
        updateSelection(null);
    }
    public JTable table(){return table;}
    public String raw(String address){return notebook.raw(address);}
    private JList<String> rowNumbers(){
        String[] rows=new String[AdvancedLinkedWorkbook.ROWS];
        for(int i=0;i<rows.length;i++)rows[i]=Integer.toString(i+1);
        JList<String> list=new JList<>(rows);
        list.setFixedCellHeight(table.getRowHeight());list.setFixedCellWidth(42);
        list.setBackground(new Color(234,237,241));return list;
    }
    private static String address(int row,int col){return ""+(char)('A'+col)+(row+1);}
    private void updateSelection(ListSelectionEvent e){
        if(table==null||table.getSelectedRow()<0||table.getSelectedColumn()<0)return;
        String at=address(table.getSelectedRow(),table.getSelectedColumn());
        selected.setText(at+"  •  "+notebook.raw(at));
    }
    private void saveAndRefresh(String message){
        try{session.saveNotebook();status.setText(message);}
        catch(IOException e){status.setText("Saved in memory; disk save failed: "+e.getMessage());}
        data.fireTableDataChanged();updateSelection(null);
    }
    public boolean edit(String at,String value){
        try{
            notebook.put(at,value);
            saveAndRefresh(at+" saved");return true;
        }catch(RuntimeException ex){status.setText("ERROR: "+ex.getMessage());return false;}
    }
    public boolean paste(String at,String tsv){
        try{int count=notebook.paste(at,tsv);saveAndRefresh(count+" cells pasted");return true;}
        catch(RuntimeException ex){status.setText("ERROR: "+ex.getMessage());return false;}
    }
    public String read(String at){
        try{return Double.toString(notebook.evaluate(at));}
        catch(RuntimeException invalid){return "ERROR: "+invalid.getMessage();}
    }
    public void undo(){notebook.undo();saveAndRefresh("Undid edit");}
    public void redo(){notebook.redo();saveAndRefresh("Redid edit");}
    private final class NotebookTableModel extends AbstractTableModel {
        public int getRowCount(){return AdvancedLinkedWorkbook.ROWS;}
        public int getColumnCount(){return AdvancedLinkedWorkbook.COLS;}
        public String getColumnName(int col){return ""+(char)('A'+col);}
        public Object getValueAt(int row,int col){
            String value=notebook.raw(address(row,col));
            if(value.isEmpty())return "";
            if(value.startsWith("=")){
                try{return Double.toString(notebook.evaluate(address(row,col)));}
                catch(RuntimeException ignored){return "#ERROR";}
            }
            return value;
        }
        public boolean isCellEditable(int row,int col){return true;}
        public void setValueAt(Object value,int row,int col){edit(address(row,col),value==null?"":value.toString());}
    }
}
