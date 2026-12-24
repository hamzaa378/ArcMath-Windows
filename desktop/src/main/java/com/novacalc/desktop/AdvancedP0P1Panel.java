package com.novacalc.desktop;

import com.novacalc.app.math.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Native Windows UI for Android v4.21.40-44 Advanced batch, study, data and audit.
 * All mathematical validation is performed by the Android source classes. */
public final class AdvancedP0P1Panel extends JPanel {
    private final AdvancedP0P1Session engine;
    private final IntConsumer taskAction;
    private final Path prefsFile;
    private final JTabbedPane tabs=new JTabbedPane();
    private final JLabel message=new JLabel("Advanced Studio only • no physical calculator memory changes");
    private final JTextArea batchOut=area(8), studyOut=area(9),datasetOut=area(8),auditOut=area(14);
    private final JTextField batchFormula=new JTextField("x^2"),template=new JTextField("a*x^2"),name=new JTextField("Study 1"),datasetName=new JTextField("Dataset 1");
    private final JTextArea batchValues=area(3),datasetCsv=area(6);
    private final JSpinner parameter=new JSpinner(new SpinnerNumberModel(2.0,-1000000.0,1000000.0,0.1));
    private final JSpinner from=new JSpinner(new SpinnerNumberModel(-3.0,-1000000.0,1000000.0,0.5));
    private final JSpinner to=new JSpinner(new SpinnerNumberModel(3.0,-1000000.0,1000000.0,0.5));
    private final JSpinner rows=new JSpinner(new SpinnerNumberModel(21,2,63,1)),slot=new JSpinner(new SpinnerNumberModel(1,1,4,1));
    private final JSlider slider=new JSlider(0,100,50);
    private final DefaultListModel<String> visibleNames=new DefaultListModel<>();
    private final JList<String> datasetList=new JList<>(visibleNames);
    private final JTextField search=new JTextField();
    private final JComboBox<String> categories=new JComboBox<>(AdvancedTaskCatalog.CATEGORIES);
    private final DefaultListModel<String> taskNames=new DefaultListModel<>();
    private final JList<String> taskList=new JList<>(taskNames);
    private final JCheckBox availableTasksOnly=new JCheckBox("Available on desktop only");
    private final JLabel routeDetail=new JLabel(" ");
    private final JButton openTask=new JButton("Open task");
    private List<AdvancedTaskCatalog.Task> visibleTasks=new ArrayList<>();
    private Set<Integer> pins=new LinkedHashSet<>();
    private List<Integer> recent=new ArrayList<>();
    private AdvancedBatchEvaluator.Result lastBatch;
    private double sliderMin,sliderMax;
    private boolean changingSlider;

    public AdvancedP0P1Panel(AdvancedP0P1Session session,IntConsumer taskAction,Runnable onClose,Path preferences){
        super(new BorderLayout(4,6));
        if(session==null||taskAction==null||onClose==null||preferences==null)throw new IllegalArgumentException("Panel arguments required");
        engine=session;this.taskAction=taskAction;prefsFile=preferences;
        setPreferredSize(new Dimension(650,665));
        setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        loadPreferences();
        JPanel top=new JPanel(new BorderLayout());
        JLabel title=new JLabel("ARCMATH ADVANCED · Android v4.21.44 P0/P1",SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD,15f));
        JButton back=new JButton("Back to Studio");back.addActionListener(e->onClose.run());
        top.add(title,BorderLayout.CENTER);top.add(back,BorderLayout.EAST);add(top,BorderLayout.NORTH);
        tabs.addTab("Tasks",browser());tabs.addTab("Batch",batch());tabs.addTab("Study",study());
        tabs.addTab("Datasets",datasets());tabs.addTab("Integrity",integrity());
        add(tabs,BorderLayout.CENTER);add(message,BorderLayout.SOUTH);
        if(!session.recoveryWarning().isEmpty())message.setText(session.recoveryWarning());
        refreshDatasets();refreshBrowser();
    }
    public AdvancedP0P1Session session(){return engine;}
    public int selectedTab(){return tabs.getSelectedIndex();}
    public void showTab(int tab){tabs.setSelectedIndex(Math.max(0,Math.min(tab,tabs.getTabCount()-1)));}
    private static JTextArea area(int rows){JTextArea t=new JTextArea(rows,52);t.setLineWrap(true);t.setWrapStyleWord(true);return t;}
    private static JPanel column(){JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    private static JPanel line(String label,JComponent component){
        JPanel p=new JPanel(new BorderLayout(5,4));p.setBorder(BorderFactory.createEmptyBorder(3,2,3,2));
        JLabel l=new JLabel(label);l.setPreferredSize(new Dimension(135,25));
        p.add(l,BorderLayout.WEST);p.add(component,BorderLayout.CENTER);return p;
    }
    private static void copy(String text){Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text),null);}
    private void reportError(RuntimeException e){message.setText("INPUT ERROR: "+e.getMessage());}
    private static double val(JSpinner s){return ((Number)s.getValue()).doubleValue();}
    private static int integer(JSpinner s){return ((Number)s.getValue()).intValue();}
    private void loadPreferences(){
        if(!Files.isRegularFile(prefsFile))return;
        try(InputStream in=Files.newInputStream(prefsFile)){
            Properties p=new Properties();p.load(in);
            pins=AdvancedTaskCatalog.parseFavorites(p.getProperty("pins",""));
            recent=AdvancedTaskCatalog.parseRecent(p.getProperty("recent",""));
        }catch(IOException ignored){message.setText("Could not load Advanced task favorites");}
    }
    private void savePreferences(){
        try{
            Files.createDirectories(prefsFile.toAbsolutePath().getParent());
            Properties p=new Properties();p.setProperty("pins",AdvancedTaskCatalog.encodeIds(pins,40));
            p.setProperty("recent",AdvancedTaskCatalog.encodeIds(recent,8));
            Path tmp=Files.createTempFile(prefsFile.toAbsolutePath().getParent(),".arcmath-tasks-",".tmp");
            try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"ArcMath Advanced task launch metadata");}
            try{Files.move(tmp,prefsFile,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException ignored){Files.move(tmp,prefsFile,StandardCopyOption.REPLACE_EXISTING);}
        }catch(IOException ex){message.setText("Task favorites could not be saved: "+ex.getMessage());}
    }
    private JPanel browser(){
        JPanel p=new JPanel(new BorderLayout(4,4));
        JPanel options=new JPanel(new BorderLayout(5,4));options.add(line("Search",search),BorderLayout.NORTH);
        options.add(line("Category",categories),BorderLayout.CENTER);options.add(availableTasksOnly,BorderLayout.SOUTH);p.add(options,BorderLayout.NORTH);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);p.add(new JScrollPane(taskList),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pin=new JButton("Pin / Unpin"),clear=new JButton("Clear search");
        openTask.addActionListener(e->{int i=taskList.getSelectedIndex();if(i<0)return;
            AdvancedTaskCatalog.Task task=visibleTasks.get(i);
            if(AdvancedDesktopRoutes.route(task.id).availability()==AdvancedDesktopRoutes.Availability.NOT_PORTED)return;
            recent=AdvancedTaskCatalog.pushRecent(recent,task.id);savePreferences();
            switch(task.id){case 36:showTab(1);return;case 37:showTab(2);return;
                case 38:showTab(3);return;case 39:showTab(4);return;
                default:taskAction.accept(task.id);return;}
        });
        pin.addActionListener(e->{int i=taskList.getSelectedIndex();if(i<0)return;
            int id=visibleTasks.get(i).id;if(!pins.add(id))pins.remove(id);savePreferences();refreshBrowser();});
        clear.addActionListener(e->{search.setText("");categories.setSelectedIndex(0);availableTasksOnly.setSelected(false);refreshBrowser();});
        actions.add(openTask);actions.add(pin);actions.add(clear);
        JPanel footer=new JPanel(new BorderLayout());footer.add(routeDetail,BorderLayout.NORTH);footer.add(actions,BorderLayout.SOUTH);p.add(footer,BorderLayout.SOUTH);
        taskList.addListSelectionListener(e->{if(!e.getValueIsAdjusting())updateRouteDetail();});
        availableTasksOnly.addActionListener(e->refreshBrowser());
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){refreshBrowser();}
            public void removeUpdate(DocumentEvent e){refreshBrowser();}public void changedUpdate(DocumentEvent e){refreshBrowser();}});
        categories.addActionListener(e->refreshBrowser());return p;
    }
    private void refreshBrowser(){
        int old=taskList.getSelectedIndex();
        visibleTasks=AdvancedTaskCatalog.find(search.getText(),(String)categories.getSelectedItem(),pins,recent);
        if(availableTasksOnly.isSelected())visibleTasks.removeIf(t->AdvancedDesktopRoutes.route(t.id).availability()==AdvancedDesktopRoutes.Availability.NOT_PORTED);
        taskNames.clear();for(AdvancedTaskCatalog.Task t:visibleTasks){
            var route=AdvancedDesktopRoutes.route(t.id);
            String badge=route.availability()==AdvancedDesktopRoutes.Availability.NOT_PORTED?" [Not ported]":route.availability()==AdvancedDesktopRoutes.Availability.LIMITED?" [Limited]":"";
            taskNames.addElement((pins.contains(t.id)?"★  ":"")+t.label+badge+"  ·  "+t.category);
        }
        if(!visibleTasks.isEmpty())taskList.setSelectedIndex(Math.min(Math.max(old,0),visibleTasks.size()-1));
        updateRouteDetail();
    }
    private void updateRouteDetail(){
        int i=taskList.getSelectedIndex();
        if(i<0||i>=visibleTasks.size()){openTask.setEnabled(false);routeDetail.setText("No matching tools");return;}
        var route=AdvancedDesktopRoutes.route(visibleTasks.get(i).id);
        openTask.setEnabled(route.availability()!=AdvancedDesktopRoutes.Availability.NOT_PORTED);
        routeDetail.setText("<html>"+route.detail()+"</html>");routeDetail.setToolTipText(route.detail());
    }
    private JPanel batch(){
        JPanel p=column();p.add(line("Function of x",batchFormula));
        batchValues.setText("-2,-1,0,1,2");p.add(line("x values (max 500)",new JScrollPane(batchValues)));
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton evaluate=new JButton("Evaluate"),csv=new JButton("Copy CSV"),export=new JButton("Save CSV file");
        evaluate.addActionListener(e->{try{lastBatch=engine.batch(batchFormula.getText(),batchValues.getText());
            batchOut.setText(lastBatch.preview(12));message.setText("Batch evaluated; results are Advanced-only");}
            catch(RuntimeException bad){lastBatch=null;reportError(bad);}});
        csv.addActionListener(e->{if(lastBatch!=null)copy(lastBatch.csv());else message.setText("Calculate first");});
        export.addActionListener(e->{if(lastBatch==null){message.setText("Calculate first");return;}
            JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new File("arcmath-batch.csv"));
            if(chooser.showSaveDialog(this)==JFileChooser.APPROVE_OPTION){
                try{Files.writeString(chooser.getSelectedFile().toPath(),lastBatch.csv());message.setText("Batch CSV exported");}
                catch(IOException bad){message.setText("Export failed: "+bad.getMessage());}}
        });
        buttons.add(evaluate);buttons.add(csv);buttons.add(export);p.add(buttons);
        batchOut.setEditable(false);p.add(new JScrollPane(batchOut));return p;
    }
    private JPanel study(){
        JPanel form=column();form.add(line("Template with a",template));form.add(line("Parameter a",parameter));
        form.add(line("Start x",from));form.add(line("End x",to));
        form.add(line("Rows 2–63",rows));form.add(line("Graph slot 1–4",slot));form.add(line("Dataset name",name));
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton preview=new JButton("Preview"),apply=new JButton("Apply to Graph + Sheet"),markdown=new JButton("Copy Markdown");
        preview.addActionListener(e->preview());apply.addActionListener(e->{try{
            AdvancedStudyCommitGate.Receipt receipt=engine.apply();studyOut.setText(receipt.summary()+"\n\n"+engine.integrityAudit());
            refreshDatasets();message.setText("Study applied and SHA-256 receipt persisted; prior physical modes untouched");}
            catch(RuntimeException bad){reportError(bad);}});
        markdown.addActionListener(e->{if(engine.approved()!=null)copy(engine.approved().markdown(name.getText()));});
        buttons.add(preview);buttons.add(apply);buttons.add(markdown);form.add(buttons);
        slider.setEnabled(false);slider.setMajorTickSpacing(25);slider.setPaintTicks(true);
        slider.addChangeListener(e->{if(!changingSlider&&slider.isEnabled()){
            double candidate=sliderMin+(sliderMax-sliderMin)*slider.getValue()/100.0;
            try{AdvancedStudyExperiment.Result result=engine.slide(candidate);
                studyOut.setText(result.summary()+"\n\n"+result.csv.substring(0,Math.min(500,result.csv.length())));
                message.setText("Preview only • move slider or click Apply");}
            catch(RuntimeException bad){reportError(bad);}}
        });
        form.add(line("Preview a (no commit)",slider));
        studyOut.setEditable(false);
        JPanel p=new JPanel(new BorderLayout(4,4));p.add(new JScrollPane(form),BorderLayout.NORTH);p.add(new JScrollPane(studyOut),BorderLayout.CENTER);
        return p;
    }
    public boolean preview(){
        try{AdvancedStudyExperiment.Result candidate=engine.preview(template.getText(),val(parameter),val(from),val(to),integer(rows),integer(slot),name.getText());
            sliderMin=Math.max(-1e6,val(parameter)-5);sliderMax=Math.min(1e6,val(parameter)+5);
            changingSlider=true;slider.setValue(50);slider.setEnabled(true);changingSlider=false;
            studyOut.setText(candidate.summary()+"\n\n"+candidate.csv.substring(0,Math.min(500,candidate.csv.length())));
            message.setText("Preview validated; Apply must be confirmed separately");return true;
        }catch(RuntimeException bad){slider.setEnabled(false);reportError(bad);return false;}
    }
    private JPanel datasets(){
        JPanel p=new JPanel(new BorderLayout(5,5));
        JPanel header=new JPanel(new BorderLayout());
        header.add(new JLabel("Named XY datasets (maximum eight)"),BorderLayout.NORTH);
        header.add(new JScrollPane(datasetList),BorderLayout.CENTER);p.add(header,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout());center.add(line("CSV name",datasetName),BorderLayout.NORTH);
        datasetCsv.setText("x,y\n0,0\n1,1\n");center.add(new JScrollPane(datasetCsv),BorderLayout.CENTER);
        JPanel ops=new JPanel(new java.awt.GridLayout(3,3,4,4));
        JButton save=new JButton("Save / replace CSV"),sheet=new JButton("Save from worksheet"),copy=new JButton("Copy CSV"),
            remove=new JButton("Remove"),backup=new JButton("Copy library backup"),restore=new JButton("Restore backup"),
            info=new JButton("Read selected"),refresh=new JButton("Refresh"),audit=new JButton("Integrity audit");
        save.addActionListener(e->{try{engine.saveDataset(datasetName.getText(),datasetCsv.getText());refreshDatasets();message.setText("Dataset saved with checksum");}catch(RuntimeException bad){reportError(bad);}});
        sheet.addActionListener(e->{try{engine.saveWorksheetDataset(datasetName.getText(),integer(rows));refreshDatasets();message.setText("Worksheet XY rows stored");}catch(RuntimeException bad){reportError(bad);}});
        copy.addActionListener(e->{String s=datasetList.getSelectedValue();if(s!=null)copy(engine.exportDataset(s));});
        remove.addActionListener(e->{String s=datasetList.getSelectedValue();if(s!=null&&JOptionPane.showConfirmDialog(this,"Delete dataset '"+s+"'?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{engine.removeDataset(s);refreshDatasets();}catch(RuntimeException bad){reportError(bad);}}});
        backup.addActionListener(e->copy(engine.exportBundle()));
        restore.addActionListener(e->{String in=JOptionPane.showInputDialog(this,"Paste the saved authenticated ADSB1 dataset bundle:");
            if(in!=null)try{engine.importBundle(in.trim());refreshDatasets();message.setText("Validated dataset backup restored");}
            catch(RuntimeException bad){reportError(bad);}});
        info.addActionListener(e->{String s=datasetList.getSelectedValue();if(s!=null){datasetName.setText(s);datasetCsv.setText(engine.exportDataset(s));}});
        refresh.addActionListener(e->refreshDatasets());
        audit.addActionListener(e->{showTab(4);auditOut.setText(engine.integrityAudit());});
        for(JButton b:new JButton[]{save,sheet,copy,remove,backup,restore,info,refresh,audit})ops.add(b);
        center.add(ops,BorderLayout.SOUTH);p.add(center,BorderLayout.CENTER);
        return p;
    }
    private void refreshDatasets(){visibleNames.clear();for(String s:engine.datasets().names())visibleNames.addElement(s);}
    private JPanel integrity(){
        JPanel p=new JPanel(new BorderLayout(4,4));auditOut.setEditable(false);p.add(new JScrollPane(auditOut),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton check=new JButton("Run read-only audit"),copy=new JButton("Copy full report"),receipt=new JButton("Copy last SHA-256 receipt");
        check.addActionListener(e->{try{auditOut.setText(engine.integrityAudit());message.setText("Read-only verification completed");}catch(RuntimeException bad){reportError(bad);}});
        copy.addActionListener(e->copy(auditOut.getText()));
        receipt.addActionListener(e->copy(engine.lastReceipt()));
        actions.add(check);actions.add(copy);actions.add(receipt);p.add(actions,BorderLayout.SOUTH);return p;
    }
}
