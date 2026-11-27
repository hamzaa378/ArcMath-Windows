package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.OriginalModelIdentity;
import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.math.DisplayFormat;
import com.novacalc.app.math.Expression;
import com.novacalc.app.math.CwFormatMenu;
import com.novacalc.app.math.CWMath;
import com.novacalc.app.math.CwCatalogData;
import com.novacalc.app.math.FractionMath;
import com.novacalc.app.math.SexagesimalMath;
import com.novacalc.app.math.EngineeringSymbols;
import com.novacalc.app.math.GraphMath;
import com.novacalc.app.math.Complex;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** v4.21 illustrated hardware face, backed by the unchanged Android AST engine. */
public final class SwingLauncher {
    private final DesktopModel model;
    private final DesktopStateStore stateStore=new DesktopStateStore(DesktopStateStore.defaultPath());
    private final boolean persistenceEnabled;
    private final DesktopModeService modeService;
    private final JFrame window;
    private final PhysicalFacePanel face;
    private final JPanel content;
    // Commercial profiles are independent top-level calculators with distinct state.
    private final CommercialDesktopSession commercialSessions =
        new CommercialDesktopSession(CommercialDesktopSession.defaultDirectory());
    private CommercialDesktopPanel commercialFace;
    private CalculatorProfile commercialProfile;

    private HardwareModeSession hardwareSession;
    private ScalarWorkflow scalarWorkflow;
    private CatalogFormWorkflow catalogForm;
    private EnhancedGraphWorkflow graphWorkflow;
    private AdvancedWorkbenchWorkflow advancedWorkflow;
    private AdvancedStudioGraphSession advancedGraphSession;
    private AdvancedStudioParityWorkflow studioWorkflow;
    private AdvancedStudioExtendedWorkflow extendedWorkflow;
    private AdvancedSurfacePanel surfacePanel;
    private AdvancedNotebookPanel advancedNotebook;
    private AdvancedP0P1Panel p0p1Panel;
    private AdvancedP0P1Session p0p1Session;
    private EnhancedGraphWorkbenchPanel graphWorkbench;
    private boolean graphWorkbenchVisible;
    private ModeWorkspace workspace;
    private boolean workspaceVisible;
    private int regularWidth;
    private final JLabel status=new JLabel(" ");
    private String overlayKind=null;
    private String overlayHeading="";
    private String[] overlayItems=new String[0];
    private int selection=0;
    private final CwHomeNavigation cwHomeCursor=new CwHomeNavigation(DesktopModel.CW_APPS.length);
    private boolean pendingFormat;
    private int selectedEnhancedHistoryIndex;
    private final DeviceMenuController deviceMenus;
    private static DesktopModel restoredDesktopModel(){
        DesktopModel m=new DesktopModel();
        try{
            DesktopStateStore state=new DesktopStateStore(DesktopStateStore.defaultPath());
            // One-time read-only migration; never rewrite the previous NovaCalc baseline.
            if(!state.load(m))new DesktopStateStore(DesktopStateStore.legacyPath()).load(m);
        }catch(IOException ex){System.err.println("ArcMath Studio: saved state not loaded: "+ex.getMessage());}
        return m;
    }
    public SwingLauncher(){this(restoredDesktopModel(),true);}
    private void saveUserState(){
        if(!persistenceEnabled)return;
        try{stateStore.save(model);}
        catch(IOException ex){System.err.println("ArcMath Studio: unable to save user state: "+ex.getMessage());}
    }
    public SwingLauncher(DesktopModel initial){this(initial,false);}
    private SwingLauncher(DesktopModel initial,boolean persist){
        persistenceEnabled=persist;
        model=initial;modeService=new DesktopModeService(model);
        deviceMenus=new DeviceMenuController(model,this::physicalMenuAction);
        window=new JFrame("ArcMath Studio v4.26.18 · HF8 · desktop hardware-fidelity candidate");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.addWindowListener(new WindowAdapter(){
            @Override public void windowClosing(WindowEvent e){saveUserState();}
        });
        window.setMinimumSize(new Dimension(350,700));
        Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
        int height=Math.min(950,Math.max(700,screen.height-65));
        int width=(int)(height*420.0/910.0)+20;
        regularWidth=width;window.setSize(width,height);window.setLocationByPlatform(true);
        face=new PhysicalFacePanel(model,this::handleKey);
        applyEnhancedDisplay();
        content=new JPanel(new BorderLayout());content.setBackground(new Color(28,30,34));
        content.add(face,BorderLayout.CENTER);
        status.setForeground(new Color(197,208,218));
        status.setBorder(BorderFactory.createEmptyBorder(5,12,5,10));
        status.setFont(status.getFont().deriveFont(11f));
        content.add(status,BorderLayout.SOUTH);
        window.setContentPane(content);window.setJMenuBar(createMenu());
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e->{
            if(e.getID()!=KeyEvent.KEY_PRESSED||!window.isActive())return false;
            if(e.getKeyCode()==KeyEvent.VK_F11){setApkView(!apkView);return true;}
            if(studioOverlay!=null&&studioOverlay.isVisible()&&e.getKeyCode()==KeyEvent.VK_ESCAPE){
                studioOverlay.setVisible(false);studioOverlay=null;profileChooser();return true;
            }
            if(isProfileSelectorVisible() && e.getKeyCode()==KeyEvent.VK_ESCAPE){
                window.getGlassPane().setVisible(false);profileOverlay=null;return true;
            }
            if(extendedWorkflow!=null && !extendedWorkflow.closed() &&
                (e.getModifiersEx()&KeyEvent.CTRL_DOWN_MASK)!=0){
                if(e.getKeyCode()==KeyEvent.VK_V&&
                    extendedWorkflow.stage()==AdvancedStudioExtendedWorkflow.Stage.FORM){
                    try{
                        java.awt.datatransfer.Transferable data=Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
                        if(data!=null&&data.isDataFlavorSupported(java.awt.datatransfer.DataFlavor.stringFlavor)){
                            String text=(String)data.getTransferData(java.awt.datatransfer.DataFlavor.stringFlavor);
                            extendedWorkflow.pasteField(text);
                        }else extendedWorkflow.pasteField(null);
                    }catch(Exception ex){extendedWorkflow.pasteField(null);}
                    face.setHardwareView(extendedWorkflow.view());refresh();return true;
                }
                if(e.getKeyCode()==KeyEvent.VK_C&&
                    extendedWorkflow.stage()==AdvancedStudioExtendedWorkflow.Stage.RESULT){
                    try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                        new java.awt.datatransfer.StringSelection(extendedWorkflow.result()),null);
                    }catch(IllegalStateException ex){System.err.println("Clipboard unavailable: "+ex.getMessage());}
                    return true;
                }
            }
            if((e.getModifiersEx() & KeyEvent.CTRL_DOWN_MASK)!=0){
                switch(e.getKeyCode()){
                    case KeyEvent.VK_1:chooseProfile(CalculatorProfile.ES);return true;
                    case KeyEvent.VK_2:chooseProfile(CalculatorProfile.CW);return true;
                    case KeyEvent.VK_3:chooseProfile(CalculatorProfile.ENHANCED);return true;
                    case KeyEvent.VK_4:chooseProfile(CalculatorProfile.DJ_120D);return true;
                    case KeyEvent.VK_5:chooseProfile(CalculatorProfile.MJ_12D);return true;
                    case KeyEvent.VK_L:fullResultInspector();return true;
                    case KeyEvent.VK_M:openModes();return true;
                    case KeyEvent.VK_E:if(model.enhanced())enhancedTools();return true;
                    case KeyEvent.VK_G:if(hardwareSession!=null&&"Spreadsheet".equals(model.mode())){
                        hardwareSession.press("SHEET_GRAB");refresh();return true;
                    }break;
                    default:break;
                }
            }
            if(isP0P1Visible() && javax.swing.SwingUtilities.isDescendingFrom(e.getComponent(),p0p1Panel)){
            if(e.getKeyCode()==KeyEvent.VK_ESCAPE){closeP0P1ToStudio();return true;}
            return false;
        }
        if(isAdvancedNotebookVisible() && javax.swing.SwingUtilities.isDescendingFrom(e.getComponent(),advancedNotebook)){
                if(e.getKeyCode()==KeyEvent.VK_ESCAPE){closeAdvancedNotebookToStudio();return true;}
                return false; // Android Advanced sheet owns its cell keyboard editing
            }
            // Graph parameters are edited on the calculator LCD using the same
            // physical keys, even when a graph action button owns keyboard focus.
            // Swing text editors must receive ordinary typing, deletion, Enter and caret movement.
            // Without this check the global physical-key listener consumes mode input.
            if(workspaceVisible && javax.swing.SwingUtilities.isDescendingFrom(e.getComponent(),workspace)){
                if(e.getKeyCode()==KeyEvent.VK_F1){openModes();return true;}
                if(e.getKeyCode()==KeyEvent.VK_F5){workspace.focusForEdit();return true;}
                if(e.getKeyCode()==KeyEvent.VK_ESCAPE){closeWorkspace();return true;}
                return false;
            }
            if(commercialProfile!=null && e.getKeyCode()==KeyEvent.VK_F1){profileChooser();return true;}
            String key=keyboardToken(e,commercialProfile==null&&model.cwLayout());
            if("-".equals(key)&&commercialProfile==null&&hardwareSession!=null&&hardwareSession.screen()==HardwareModeSession.Screen.ANDROID_TABLE)key="−";
            if(key==null&&commercialProfile==null&&hardwareSession!=null&&"Base-N".equalsIgnoreCase(hardwareSession.mode())&&e.getKeyChar()!=KeyEvent.CHAR_UNDEFINED&&"ABCDEFabcdef".indexOf(e.getKeyChar())>=0)key=Character.toString(Character.toUpperCase(e.getKeyChar()));
            if(key==null&&extendedWorkflow!=null&&
                extendedWorkflow.stage()==AdvancedStudioExtendedWorkflow.Stage.FORM&&
                e.getKeyChar()!=KeyEvent.CHAR_UNDEFINED&&
                Character.isLetter(e.getKeyChar()))key=Character.toString(e.getKeyChar());
            if(key==null)return false;
            handleKey(key);return true;
        });
        refresh();
    }
    public JFrame frame(){return window;}
    public JPanel desktopSurface(){return content;}
    public void selectProfile(CalculatorProfile profile){chooseProfile(profile);}
    public DesktopModel model(){return model;}
    public PhysicalFacePanel physicalFace(){return face;}
    public boolean isCommercialProfile(){return commercialProfile!=null;}
    public CalculatorProfile selectedProfile(){return commercialProfile!=null?commercialProfile:model.calculatorProfile();}
    public CommercialDesktopPanel commercialFace(){return commercialFace;}
    public boolean isGraphWorkbenchVisible(){return graphWorkbenchVisible;}
    public EnhancedGraphWorkbenchPanel graphWorkbench(){return graphWorkbench;}
    public boolean isWorkspaceVisible(){return workspaceVisible;}
    public ModeWorkspace currentWorkspace(){return workspaceVisible?workspace:null;}
    public HardwareModeSession hardwareSession(){return hardwareSession;}
    public void show(){
        window.setVisible(true);
        // Match the Android v4.18.3 entry flow: five independent profile choices.
        SwingUtilities.invokeLater(this::profileChooser);
    }
    /** Entry point for the optional JavaFX SwingNode front end, no duplicated parser. */
    public void pressKey(String action){handleKey(action);}
    private JMenuItem item(String text,Runnable action){
        JMenuItem i=new JMenuItem(text);i.addActionListener(e->action.run());return i;
    }
    private JMenuBar createMenu(){
        JMenuBar bar=new JMenuBar();
        JMenu profile=new JMenu("Profile");
        profile.add(item("Choose calculator…",this::profileChooser));
        profile.add(item("fx-991ES  (Ctrl+1)",()->chooseProfile(CalculatorProfile.ES)));
        profile.add(item("fx-991CW  (Ctrl+2)",()->chooseProfile(CalculatorProfile.CW)));
        profile.add(item("ArcMath Advanced  (Ctrl+3)",()->chooseProfile(CalculatorProfile.ENHANCED)));
        profile.add(item("DJ-120D  (Ctrl+4)",()->chooseProfile(CalculatorProfile.DJ_120D)));
        profile.add(item("MJ-12D  (Ctrl+5)",()->chooseProfile(CalculatorProfile.MJ_12D)));
        JMenu modes=new JMenu("Modes / Apps");
        modes.add(item("Hardware MODE / HOME  (Ctrl+M)",this::openModes));
        modes.add(item("Device mode screen",this::openHardwareSession));
        modes.add(item("Edit in the calculator LCD",()->{
            if(hardwareSession!=null)face.setHardwareView(hardwareSession.view());refresh();}));
        JMenu display=new JMenu("Display");
        display.add(item("Android-style immersive view (F11)",()->setApkView(!apkView)));
        display.add(item("Full result (Ctrl+L)",this::fullResultInspector));
        display.add(item("Larger LCD text",()->{face.setTypeScale(face.typeScale()+.1f);refresh();}));
        display.add(item("Smaller LCD text",()->{face.setTypeScale(face.typeScale()-.1f);refresh();}));
        for(Expression.Angle a:Expression.Angle.values())display.add(item("Angle: "+a,()->{model.setAngle(a);refresh();}));
        for(DisplayFormat.Mode f:DisplayFormat.Mode.values()){
            display.add(item("Format: "+f,()->setFormat(f)));
        }
        JMenu tools=new JMenu("Tools");
        tools.add(item("Save calculator state",this::saveUserState));
        tools.add(item("Spreadsheet: Grab cell reference (Ctrl+G)",()->{
            if(hardwareSession!=null&&"Spreadsheet".equals(model.mode())){
                hardwareSession.press("SHEET_GRAB");refresh();
            }
        }));
        tools.add(item("Use physical keypad for mode inputs",()->{
            if(hardwareSession!=null)face.setHardwareView(hardwareSession.view());refresh();}));
        tools.add(item("Enhanced graph workbench (Android v4.21.1)",()->{
            if(model.enhanced())openGraphWorkbench();
            else JOptionPane.showMessageDialog(window,"Graph workbench is Enhanced-only.");
        }));
        tools.add(item("Advanced P0/P1 Workspace (Android 4.21.44)",()->{if(model.enhanced())openP0P1Panel(0);else JOptionPane.showMessageDialog(window,"Select Advanced mode first.");}));
        tools.add(item("Enhanced tools… (Ctrl+E)",()->{if(model.enhanced())enhancedTools();else JOptionPane.showMessageDialog(window,"Select ArcMath Advanced to use extension tools.");}));
        JMenu help=new JMenu("Help");
        help.add(item("Keyboard shortcuts",()->JOptionPane.showMessageDialog(window,
             "Digits/operators: type normally   Enter: EXE/=   Backspace: DEL   Escape: AC/BACK\n"+
             "Arrows: REPLAY navigation   F1: HOME/MODE   F2: SHIFT   F3: ALPHA\n"+
             "F4: SETTINGS   F11: Android-style view   Ctrl+L: complete result\n"+
             "Spreadsheet formula Grab: CATALOG > Spreadsheet > Grab or Ctrl+G\n"+
             "Ctrl+1/2/3: ES/CW/Enhanced   Ctrl+M: app menu   Ctrl+E: Enhanced tools\n"+
             "All modes use the physical calculator keypad and its LCD.\n"+
             "Enhanced graph: ▲▼ selects input; EXE advances; TOOLS shows graph actions.","ArcMath Studio v4.26.18",JOptionPane.INFORMATION_MESSAGE)));
        help.add(item("Parity / verification status",()->JOptionPane.showMessageDialog(window,
             "v4.21: Original Android v4.18.3 AST math classes, and model-derived physical key geometry.\n"+
             "The hardware-inspired face, app chooser, keyboard and in-LCD mode navigation are usable.\n"+
             "Not verified as a pixel-exact hardware emulator; some native device menus remain incomplete.\n"+
             "Windows installer and Linux packaging each require native validation.","ArcMath Studio",JOptionPane.INFORMATION_MESSAGE)));
        bar.add(profile);bar.add(modes);bar.add(display);bar.add(tools);bar.add(help);
        return bar;
    }
    private void chooseProfile(CalculatorProfile choice){
        if(profileOverlay!=null){profileOverlay.setVisible(false);profileOverlay=null;}
        if(studioOverlay!=null){studioOverlay.setVisible(false);studioOverlay=null;}
        if(choice==null)throw new IllegalArgumentException("Profile required");
        closeWorkspace();closeGraphWorkbench();closeAdvancedNotebook();closeAdvancedSurface();closeP0P1Panel();extendedWorkflow=null;
        // Preserve graph state within Enhanced HOME, but isolate calculator profiles.
        graphWorkbench=null;
        studioWorkflow=null;extendedWorkflow=null;
        if(choice.isCommercial()){
            // Do not switch the scientific model, clear its registers, or open Enhanced Tools.
            commercialProfile=choice;
            CommercialCalculator.Model selected=choice==CalculatorProfile.DJ_120D ?
                CommercialCalculator.Model.DJ_120D : CommercialCalculator.Model.MJ_12D;
            if(commercialFace!=null)content.remove(commercialFace);
            content.remove(face);
            commercialFace=new CommercialDesktopPanel(selected,commercialSessions,this::profileChooser);
            content.add(commercialFace,BorderLayout.CENTER);
            commercialFace.refresh();content.revalidate();content.repaint();refresh();return;
        }
        if(commercialFace!=null){content.remove(commercialFace);commercialFace=null;}
        commercialProfile=null;content.add(face,BorderLayout.CENTER);
        content.revalidate();content.repaint();workspace=null;hardwareSession=null;scalarWorkflow=null;graphWorkflow=null;advancedWorkflow=null;face.clearHardwareView();closeOverlay();deviceMenus.close();model.switchCalculatorProfile(choice);face.clearGraphOrCirclePreview();face.refreshProfile();applyEnhancedDisplay();refresh();
        if(choice==CalculatorProfile.ENHANCED){
            if(advancedGraphSession==null)advancedGraphSession=new AdvancedStudioGraphSession(model,
                DesktopStateStore.defaultPath().resolveSibling("advanced-graph-slots.properties"));
            advancedStudioHome();
        }
    }
    /** Android-inspired in-window profile cards; unlike a JDialog this never opens a second window. */
    private JPanel profileOverlay;
    private JPanel studioOverlay;
    private boolean apkView;
    /** Hide desktop chrome without replacing the existing physical-key UI. */
    public void setApkView(boolean enabled){
        if(apkView==enabled)return;
        apkView=enabled;
        window.setJMenuBar(enabled?null:createMenu());
        status.setVisible(!enabled);
        window.revalidate();window.repaint();
    }
    public boolean isApkView(){return apkView;}

    /** Android v4.21.1 portrait chooser: five VERTICALLY stacked profile cards.
     * The original APK also has a five-across landscape layout, but the
     * desktop's portrait calculator face retains portrait navigation.
     */
    private void profileChooser(){
        if(studioOverlay!=null){studioOverlay.setVisible(false);studioOverlay=null;}
        if(profileOverlay!=null&&profileOverlay.isVisible())return;
        final Color dark=new Color(28,33,44);
        JPanel scrim=new JPanel(new java.awt.GridBagLayout());
        scrim.setOpaque(true);scrim.setBackground(dark);
        JPanel container=new JPanel(new BorderLayout(0,14));
        container.setOpaque(false);
        container.setPreferredSize(new Dimension(376,618));
        container.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        JPanel headings=new JPanel(new java.awt.GridLayout(2,1,0,3));
        headings.setOpaque(false);
        JLabel name=new JLabel("A R C M A T H   S T U D I O",SwingConstants.CENTER);
        name.setForeground(new Color(243,246,246));
        name.setFont(new Font(Font.SANS_SERIF,Font.BOLD,26));
        JLabel title=new JLabel("SELECT CALCULATOR MODE",SwingConstants.CENTER);
        title.setForeground(new Color(195,216,216));
        title.setFont(new Font(Font.SANS_SERIF,Font.BOLD,16));
        headings.add(name);headings.add(title);container.add(headings,BorderLayout.NORTH);
        JPanel cards=new JPanel(new java.awt.GridLayout(5,1,0,10));
        cards.setOpaque(false);
        String[] names={"fx-991ES • CLASSIC","fx-991CW • CLASSWIZ","ARCMATH • ADVANCED",
                        "DJ-120D","MJ-12D"};
        String[] captions={"Scientific • ES","Scientific • CW","Graphing and scientific tools",
                           "12-digit shop calculator","12-digit commercial calculator"};
        Color[] colors={new Color(193,199,212),new Color(56,61,73),new Color(29,97,106),
                        new Color(79,82,111),new Color(84,78,54)};
        CalculatorProfile[] profiles={CalculatorProfile.ES,CalculatorProfile.CW,
                CalculatorProfile.ENHANCED,CalculatorProfile.DJ_120D,CalculatorProfile.MJ_12D};
        for(int i=0;i<profiles.length;i++){
            final CalculatorProfile profile=profiles[i];
            JButton card=new JButton("<html><center><span style='font-size:15px'><b>"+names[i]+
                    "</b></span><br>"+captions[i]+"</center></html>");
            card.putClientProperty("novacalc.profile",profile.name());
            card.setPreferredSize(new Dimension(360,88));
            card.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,13));
            card.setFocusPainted(false);card.setOpaque(true);
            card.setBackground(colors[i]);
            card.setForeground(i==0?new Color(38,42,60):new Color(243,246,246));
            card.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
            card.addActionListener(e->{
                window.getGlassPane().setVisible(false);profileOverlay=null;
                chooseProfile(profile);
            });
            cards.add(card);
        }
        container.add(cards,BorderLayout.CENTER);
        JLabel footer=new JLabel("Independent app • not affiliated with original manufacturers",SwingConstants.CENTER);
        footer.setForeground(new Color(211,220,225));
        footer.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,14));
        container.add(footer,BorderLayout.SOUTH);
        java.awt.GridBagConstraints gbc=new java.awt.GridBagConstraints();
        gbc.fill=java.awt.GridBagConstraints.NONE;
        scrim.add(container,gbc);
        profileOverlay=scrim;
        window.setGlassPane(scrim);
        scrim.setVisible(true);scrim.requestFocusInWindow();
    }
    private static final String[] STUDIO_TITLES={
        "GRAPH","GALLERY","FUNCTIONS","SYMBOLIC","ANALYZE","3D SURFACE",
        "DATA","NOTEBOOK","TOOLS","EXAMPLES","FILES","SCIENTIFIC",
        "WORKSPACE","BATCH","STUDY","DATASETS","INTEGRITY","DIAGNOSTIC"};
    private static final String[] STUDIO_CAPTIONS={
        "Live graphing","32 plot families","Edit functions","Exact polynomial plots",
        "Roots and calculus","3D surfaces","Statistics and XY","Linked workbooks",
        "CAS, geometry and scripts","Starter projects","Save and restore","Expression input",
        "Task search & pins","500-value evaluations","Linked parameter preview","Eight named XY datasets",
        "Read-only data audit","Opt-in state report"};
    /** Mirrors the v4.21.27 Android Advanced Studio dashboard rather than CW HOME. */
    private void advancedStudioHome(){
        if(!model.enhanced()||commercialProfile!=null)return;
        if(profileOverlay!=null){profileOverlay.setVisible(false);profileOverlay=null;}
        if(studioOverlay!=null&&studioOverlay.isVisible())return;
        closeOverlay();deviceMenus.close();
        JPanel screen=new JPanel(new BorderLayout(8,12));
        screen.setBackground(new Color(12,22,35));
        screen.setBorder(BorderFactory.createEmptyBorder(14,13,14,13));
        JLabel head=new JLabel("<html><b>ARCMATH / ADVANCED</b><br>Graph • Algebra • Geometry • Data</html>",SwingConstants.CENTER);
        head.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,19));
        head.setForeground(new Color(244,247,254));screen.add(head,BorderLayout.NORTH);
        JPanel tiles=new JPanel(new java.awt.GridLayout(9,2,7,7));
        tiles.setOpaque(false);
        for(int i=0;i<STUDIO_TITLES.length;i++){
            final int tile=i;
            JButton card=new JButton("<html><center><b>"+STUDIO_TITLES[i]+"</b><br><small>"+STUDIO_CAPTIONS[i]+"</small></center></html>");
            card.setForeground(new Color(244,247,254));card.setBackground(new Color(29,47,69));
            card.setOpaque(true);card.setFocusPainted(false);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(i==0?new Color(92,224,189):new Color(125,169,226),2),
                BorderFactory.createEmptyBorder(4,3,4,3)));
            card.putClientProperty("arcmath.advancedTile",STUDIO_TITLES[i]);
            card.addActionListener(e->{studioOverlay.setVisible(false);studioOverlay=null;advancedStudioAction(tile);});
            tiles.add(card);
        }
        screen.add(tiles,BorderLayout.CENTER);
        JButton back=new JButton("BACK  •  Select calculator profile");
        back.addActionListener(e->{studioOverlay.setVisible(false);studioOverlay=null;profileChooser();});
        screen.add(back,BorderLayout.SOUTH);
        studioOverlay=screen;window.setGlassPane(screen);screen.setVisible(true);
    }
    public boolean isAdvancedStudioHomeVisible(){return studioOverlay!=null&&studioOverlay.isVisible();}
    public boolean isAdvancedWorkbenchOpen(){return advancedWorkflow!=null&&!advancedWorkflow.closed();}
    public boolean isStudioWorkflowOpen(){return studioWorkflow!=null&&!studioWorkflow.closed();}
    public String studioWorkflowStage(){return studioWorkflow==null?"":studioWorkflow.stage().name();}
    public AdvancedStudioGraphSession advancedGraphSession(){return advancedGraphSession;}
    public String advancedWorkbenchStage(){return advancedWorkflow==null?"":advancedWorkflow.stage().name();}
    private void advancedStudioAction(int index){
        switch(index){
            case 0:openGraphWorkbench();break;
            case 2:openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area.PLOTS);break;
            case 1:openStudioWorkflow(AdvancedStudioParityWorkflow.Stage.GALLERY);break;
            case 3:openStudioWorkflow(AdvancedStudioParityWorkflow.Stage.SYMBOLIC_MENU);break;
            case 4:openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area.ANALYZE);break;
            case 5:openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area.SURFACE);break;
            case 6:openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area.DATA);break;
            case 7:openAdvancedNotebook();break;
            case 9:openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area.EXAMPLES);break;
            case 10:openStudioWorkflow(AdvancedStudioParityWorkflow.Stage.FILES_MENU);break;
            case 8:openAdvancedWorkbench();break;
            case 12:openP0P1Panel(0);break;
            case 13:openP0P1Panel(1);break;
            case 14:openP0P1Panel(2);break;
            case 15:openP0P1Panel(3);break;
            case 16:openP0P1Panel(4);break;
            case 17:showPhysicalDiagnostic();break;
            case 11:
                model.quickSwitch("Calculate");hardwareSession=null;
                closeOverlay();face.clearHardwareView();refresh();break;
            default:
                model.presentResult("Android Advanced tile: "+STUDIO_TITLES[index]+
                    "\nDesktop workspace not ported yet. Mathematical source available.");
                face.repaint();refresh();break;
        }
    }
    private void openP0P1Panel(int tab){
        if(!model.enhanced()||commercialProfile!=null)return;
        if(advancedGraphSession==null)advancedGraphSession=new AdvancedStudioGraphSession(model,
            DesktopStateStore.defaultPath().resolveSibling("advanced-graph-slots.properties"));
        if(p0p1Session==null)p0p1Session=new AdvancedP0P1Session(advancedGraphSession,
            DesktopStateStore.defaultPath().resolveSibling("advanced-p0p1-study.state"));
        closeWorkspace();closeGraphWorkbench();closeAdvancedNotebook();closeAdvancedSurface();closeOverlay();deviceMenus.close();
        if(p0p1Panel==null)p0p1Panel=new AdvancedP0P1Panel(p0p1Session,this::p0p1Task,this::closeP0P1ToStudio,
            DesktopStateStore.defaultPath().resolveSibling("advanced-tasks.properties"));
        if(p0p1Panel.getParent()!=content){
            content.add(p0p1Panel,BorderLayout.EAST);
            Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
            window.setSize(Math.min(Math.max(1040,regularWidth+670),Math.max(1040,screen.width-40)),window.getHeight());
            content.revalidate();content.repaint();
        }
        p0p1Panel.showTab(tab);face.clearHardwareView();refresh();
    }
    public boolean isP0P1Visible(){return p0p1Panel!=null&&p0p1Panel.getParent()==content;}
    public AdvancedP0P1Panel p0p1Panel(){return p0p1Panel;}
    private void closeP0P1Panel(){
        if(isP0P1Visible()){
            content.remove(p0p1Panel);window.setSize(regularWidth,window.getHeight());
            content.revalidate();content.repaint();
        }
    }
    private void closeP0P1ToStudio(){closeP0P1Panel();advancedStudioHome();}
    private void p0p1Task(int id){
        // Existing Android task IDs remain stable. Dispatch only to the
        // corresponding existing desktop route; do not fabricate implemented tools.
        switch(id){
            case 0:case 12:case 27:case 28:case 30:closeP0P1Panel();openGraphWorkbench();break;
            case 1:case 14:closeP0P1Panel();openAdvancedNotebook();break;
            case 3:case 18:closeP0P1Panel();openStudioWorkflow(AdvancedStudioParityWorkflow.Stage.SYMBOLIC_MENU);break;
            case 13:case 15:case 16:case 22:closeP0P1Panel();openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area.SURFACE);break;
            case 19:case 20:case 21:case 26:case 31:case 33:closeP0P1Panel();openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area.DATA);break;
            case 6:case 7:case 8:case 9:case 10:case 23:case 24:case 25:case 29:case 32:case 34:
                closeP0P1Panel();openStudioWorkflow(AdvancedStudioParityWorkflow.Stage.FILES_MENU);break;
            case 2:case 17:case 35:closeP0P1Panel();openAdvancedWorkbench();break;
            case 11:case 4:closeP0P1Panel();openAdvancedWorkbench();break;
            default:JOptionPane.showMessageDialog(window,
                "This Advanced task still requires a specific desktop workflow.\nAndroid action ID: "+id,
                "Parity remaining",JOptionPane.INFORMATION_MESSAGE);break;
        }
    }
    private void showPhysicalDiagnostic(){
        // Explicit opt-in; diagnostic data never leaves the local clipboard unless copied.
        String report=com.novacalc.app.math.PhysicalDiagnosticReport.create(
            "4.21.44",model.calculatorProfile().name(),model.mode(),model.angle().name(),
            "Desktop MathIO",model.input(),0,model.result(),"","");
        JTextArea text=new JTextArea(report,18,58);text.setEditable(false);text.setLineWrap(true);
        Object[] options={"Copy report","Close"};
        if(JOptionPane.showOptionDialog(window,new JScrollPane(text),"Opt-in calculator diagnostic",
            JOptionPane.DEFAULT_OPTION,JOptionPane.INFORMATION_MESSAGE,null,options,options[1])==0)
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                new java.awt.datatransfer.StringSelection(report),null);
    }
    private void openAdvancedNotebook(){
        closeP0P1Panel();
        if(!model.enhanced()||commercialProfile!=null)return;
        if(advancedGraphSession==null)advancedGraphSession=new AdvancedStudioGraphSession(model,
            DesktopStateStore.defaultPath().resolveSibling("advanced-graph-slots.properties"));
        closeWorkspace();closeGraphWorkbench();closeAdvancedNotebook();closeAdvancedSurface();closeP0P1Panel();extendedWorkflow=null;closeOverlay();deviceMenus.close();
        advancedNotebook=new AdvancedNotebookPanel(advancedGraphSession,this::closeAdvancedNotebookToStudio);
        if(advancedNotebook.getParent()!=content){
            content.add(advancedNotebook,BorderLayout.EAST);
            Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
            window.setSize(Math.min(Math.max(970,regularWidth+690),Math.max(970,screen.width-40)),window.getHeight());
            content.revalidate();content.repaint();
        }
        face.clearHardwareView();refresh();
    }
    private void closeAdvancedNotebook(){
        if(advancedNotebook!=null&&advancedNotebook.getParent()==content){
            content.remove(advancedNotebook);window.setSize(regularWidth,window.getHeight());
            content.revalidate();content.repaint();
        }
    }
    private void closeAdvancedNotebookToStudio(){closeAdvancedNotebook();advancedStudioHome();}
    private void closeAdvancedSurface(){
        if(surfacePanel!=null && surfacePanel.getParent()==content){
            content.remove(surfacePanel);window.setSize(regularWidth,window.getHeight());
            content.revalidate();content.repaint();
        }
    }
    private void closeAdvancedSurfaceToStudio(){
        closeAdvancedSurface();extendedWorkflow=null;face.clearHardwareView();advancedStudioHome();
    }
    private void displayAdvancedSurface(){
        if(advancedGraphSession==null||advancedGraphSession.surface()==null)return;
        if(surfacePanel==null)surfacePanel=new AdvancedSurfacePanel(this::closeAdvancedSurfaceToStudio);
        surfacePanel.setSurface(advancedGraphSession.surface());
        if(surfacePanel.getParent()!=content){
            closeGraphWorkbench();closeAdvancedNotebook();
            content.add(surfacePanel,BorderLayout.EAST);
            Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
            window.setSize(Math.min(Math.max(940,regularWidth+580),Math.max(940,screen.width-45)),window.getHeight());
            content.revalidate();content.repaint();
        }
    }
    public boolean isAdvancedSurfaceVisible(){return surfacePanel!=null&&surfacePanel.getParent()==content;}
    public AdvancedSurfacePanel surfacePanel(){return surfacePanel;}
    public boolean isExtendedWorkflowOpen(){return extendedWorkflow!=null&&!extendedWorkflow.closed();}
    public AdvancedStudioExtendedWorkflow extendedWorkflow(){return extendedWorkflow;}
    private void openExtendedWorkflow(AdvancedStudioExtendedWorkflow.Area area){
        closeP0P1Panel();
        if(!model.enhanced()||commercialProfile!=null)return;
        if(advancedGraphSession==null)advancedGraphSession=new AdvancedStudioGraphSession(model,
            DesktopStateStore.defaultPath().resolveSibling("advanced-graph-slots.properties"));
        closeWorkspace();closeGraphWorkbench();closeAdvancedSurface();closeOverlay();deviceMenus.close();
        advancedWorkflow=null;studioWorkflow=null;
        extendedWorkflow=new AdvancedStudioExtendedWorkflow(advancedGraphSession,area);
        face.setHardwareView(extendedWorkflow.view());refresh();
    }
    public boolean isAdvancedNotebookVisible(){return advancedNotebook!=null&&advancedNotebook.getParent()==content;}
    public AdvancedNotebookPanel advancedNotebook(){return advancedNotebook;}
    private void openStudioWorkflow(AdvancedStudioParityWorkflow.Stage stage){
        closeP0P1Panel();
        if(!model.enhanced()||commercialProfile!=null)return;
        if(advancedGraphSession==null)advancedGraphSession=new AdvancedStudioGraphSession(model,
            DesktopStateStore.defaultPath().resolveSibling("advanced-graph-slots.properties"));
        closeWorkspace();closeGraphWorkbench();closeAdvancedSurface();extendedWorkflow=null;closeOverlay();deviceMenus.close();
        advancedWorkflow=null;studioWorkflow=new AdvancedStudioParityWorkflow(advancedGraphSession,stage);
        face.setHardwareView(studioWorkflow.view());refresh();
    }
    private void studioGraphUpdated(){
        if(graphWorkbench!=null)graphWorkbench.adoptWorkspace(advancedGraphSession.graph());
        // Draw the same mathematical graph inside the main window; the LCD still
        // owns gallery/symbolic navigation and keypad input.
        if(!graphWorkbenchVisible)openGraphWorkbench();
        face.setHardwareView(studioWorkflow.view());refresh();
    }
    /** Exposed for GUI acceptance tests; this is an in-window surface, not a modal dialog. */
    public boolean isProfileSelectorVisible(){return profileOverlay!=null&&profileOverlay.isVisible();}
    private void setOverlay(String kind,String title,String... items){
        deviceMenus.close();
        overlayKind=kind;overlayHeading=title;overlayItems=items.clone();selection=0;
        face.clearGraphOrCirclePreview();face.setOverlay(title,overlayItems,selection);refresh();
    }
    private void closeOverlay(){overlayKind=null;overlayHeading="";overlayItems=new String[0];selection=0;face.clearOverlay();}
    private void openModes(){
        if(commercialProfile!=null){profileChooser();return;}
        if(model.enhanced()){advancedStudioHome();return;}
        deviceMenus.close();scalarWorkflow=null;graphWorkflow=null;face.clearHardwareView();
        if(model.cwLayout()){
            // CW HOME is not a scrolling menu. The Android skin always reopens
            // at the first of thirteen icons, arranged three columns per row.
            model.home();cwHomeCursor.reset();
            setOverlay("MODE","HOME  •  Apps",model.modes());
            face.setHomeGrid(true);
        }else{
            // Android ES MODE is a numbered 1–8 selector, not an EXE menu.
            setOverlay("MODE","MODE  •  1–8",model.modes());
            face.setEsModeGrid(true);
        }
        refresh();
    }
    /** All normal mode selection happens in the LCD; the side batch editor is optional. */
    private void openHardwareSession(){
        if(modeService.operations(model.mode()).length==0){
            hardwareSession=null;face.clearHardwareView();refresh();return;
        }
        closeWorkspace();closeOverlay();deviceMenus.close();scalarWorkflow=null;graphWorkflow=null;
        hardwareSession=new HardwareModeSession(model,modeService);
        face.setHardwareView(hardwareSession.view());refresh();
    }
    /** Native Android v4.21.1 graph session, embedded in the existing window. */
    private void openGraphWorkbench(){
        if(!model.enhanced()||commercialProfile!=null)return;
        closeWorkspace();closeOverlay();
        if(graphWorkbench==null)graphWorkbench=new EnhancedGraphWorkbenchPanel(model,this::closeGraphWorkbench,this::refresh);
        if(advancedGraphSession!=null&&graphWorkbench.workspace()!=advancedGraphSession.graph())
            graphWorkbench.adoptWorkspace(advancedGraphSession.graph());
        if(!graphWorkbenchVisible){
            content.add(graphWorkbench,BorderLayout.EAST);graphWorkbenchVisible=true;
            Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
            int target=Math.min(Math.max(970,regularWidth+595),Math.max(970,screen.width-40));
            window.setSize(target,window.getHeight());content.revalidate();
        }
        face.setHardwareView(graphWorkbench.keypadView());refresh();
    }
    private void closeGraphWorkbench(){
        if(!graphWorkbenchVisible)return;
        content.remove(graphWorkbench);graphWorkbenchVisible=false;
        window.setSize(regularWidth,window.getHeight());
        if(hardwareSession==null && scalarWorkflow==null)face.clearHardwareView();
        content.revalidate();content.repaint();refresh();
    }
    /** Optional desktop batch tool, never the default calculator-mode workflow. */
    private void openWorkspace(){
        closeGraphWorkbench();
        if(modeService.operations(model.mode()).length==0){
            closeWorkspace();refresh();return; // Scalar and Complex modes use the calculator LCD.
        }
        closeOverlay();hardwareSession=null;scalarWorkflow=null;graphWorkflow=null;face.clearHardwareView();
        if(workspace==null||!workspace.belongsToMode(model.mode())){
            if(workspaceVisible)content.remove(workspace);
            workspaceVisible=false;
            workspace=new ModeWorkspace(model,modeService,this::closeWorkspace,preview->{
                int separator=preview.indexOf('|');
                face.setWorkspacePreview(separator<0?preview:preview.substring(0,separator),
                    separator<0?"":preview.substring(separator+1));
                refresh();
            });
        }
        if(!workspaceVisible){
            content.add(workspace,BorderLayout.EAST);
            workspaceVisible=true;
            Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
            int target=Math.min(Math.max(780,regularWidth+450),Math.max(780,screen.width-40));
            window.setMinimumSize(new Dimension(Math.min(target,750),620));
            window.setSize(target,window.getHeight());
            content.revalidate();
        }
        refresh();
        SwingUtilities.invokeLater(workspace::focusForEdit);
    }
    private void closeWorkspace(){
        if(!workspaceVisible)return;
        content.remove(workspace);workspaceVisible=false;
        face.clearWorkspacePreview();
        window.setMinimumSize(new Dimension(350,620));
        window.setSize(regularWidth,window.getHeight());
        content.revalidate();content.repaint();refresh();
    }
    /** The nine original v4.18.3 Android Enhanced-only tool categories. */
    private void openAdvancedWorkbench(){
        if(!model.enhanced())return;
        closeOverlay();deviceMenus.close();
        advancedWorkflow=new AdvancedWorkbenchWorkflow(model);
        face.setHardwareView(advancedWorkflow.view());refresh();
    }
    private void enhancedTools(){
        if(!model.enhanced())return;
        setOverlay("ENHANCED","ARCMATH ADVANCED • TOOLS",EnhancedTools.ROOT);
    }
    private void applyEnhancedDisplay(){
        if(!model.enhanced()){
            face.setTypeScale(1.0f);face.setShiftLabelChoice(2);return;
        }
        face.setTypeScale(new float[]{1f,1.08f,1.16f}[model.enhancedLcdFontChoice()]);
        face.setShiftLabelChoice(model.enhancedShiftLegendChoice());
    }
    private void enhancedPage(String kind,String title,String[] entries){
        if(!model.enhanced())return;
        setOverlay(kind,title,entries);
    }
    private void enhancedSettingsSelection(int index){
        switch(index){
            case 0:enhancedPage("ENHANCED_LCD_SIZE","ENHANCED • LCD FONT",EnhancedTools.LCD_SIZE);break;
            case 1:enhancedPage("ENHANCED_TABLE_ROWS","ENHANCED • TABLE ROWS",EnhancedTools.TABLE_ROWS);break;
            case 2:enhancedPage("ENHANCED_CAPACITY","ENHANCED • TABLE CAPACITY",EnhancedTools.TABLE_CAPACITY);break;
            case 3:enhancedPage("ENHANCED_SHIFT","ENHANCED • SHIFT LABELS",EnhancedTools.SHIFT_LABELS);break;
            case 4:closeOverlay();deviceMenus.settings();break;
            default:break;
        }
    }
    private void enhancedCalculatorAction(int index){
        closeOverlay();
        if(index==0||index==1){
            if(!model.supportsScalarEntry() || !"Calculate".equals(model.mode())){
                model.quickSwitch("Calculate");hardwareSession=null;face.clearHardwareView();
            }
            scalarWorkflow=new ScalarWorkflow(model,index==1);
            face.setHardwareView(scalarWorkflow.view());return;
        }
        if(index==2){
            Complex z=model.answer();
            if(Math.abs(z.im)>1e-12||!Double.isFinite(z.re)||Math.abs(z.re)>1000000000000.0||z.re!=Math.rint(z.re)){
                model.presentResult("ERROR: Factorization requires an integer result");return;
            }
            model.presentResult(CWMath.primeFactorization((long)z.re));return;
        }
        if(index==3){
            closeWorkspace();
            graphWorkflow=new EnhancedGraphWorkflow(model);
            face.clearGraphOrCirclePreview();
            face.setHardwareView(graphWorkflow.view());
        }
    }
    private void enhancedSpreadsheetAction(int index){
        if(!"Spreadsheet".equals(model.mode())){
            model.quickSwitch("Spreadsheet");openHardwareSession();
        }
        if(hardwareSession==null)openHardwareSession();
        closeOverlay();
        if(index==0){
            if(!hardwareSession.beginEnhancedSheetCopyFill())
                model.presentResult("Enhanced Spreadsheet required");
            face.setHardwareView(hardwareSession.view());
        }
        else if(index==1){
            if(!hardwareSession.deleteSelectedSpreadsheetCell())
                model.presentResult("Select a Spreadsheet cell before deleting");
            face.setHardwareView(hardwareSession.view());
        }else{
            enhancedPage("ENHANCED_SHEET_HELP","SPREADSHEET GUIDE",new String[]{
                "A1–E45; 170 nonempty cells maximum","EXE edit selected cell","TOOLS copy/cut",
                "CATALOG inserts or grabs references","BACK returns to sheet"});
        }
    }
    private void enhancedComplexAction(int index){
        closeOverlay();
        if(index==2){model.clearEntry();return;}
        model.setComplexPolar(index==1);
        if(index==1){
            Complex z=model.answer();double angle=z.arg();
            double theta=model.angle()==Expression.Angle.DEG?Math.toDegrees(angle):
                  model.angle()==Expression.Angle.GRAD?angle*200/Math.PI:angle;
            model.presentResult(model.format().format(z.abs())+"∠"+model.format().format(theta));
        }else model.reformatResult();
    }
    private void enhancedMathBoxAction(int index){
        closeOverlay();
        if(index==0){model.quickSwitch("Inequality");openHardwareSession();return;}
        double a=model.answer().re;
        if(!Double.isFinite(a)){model.presentResult("Unit circle angle must be finite");return;}
        double r=model.angle()==Expression.Angle.DEG?Math.toRadians(a):
                 model.angle()==Expression.Angle.GRAD?a*Math.PI/200:a;
        face.setCirclePreview(r,a,model.angle().name());
    }
    private void selectEnhancedTableCapacity(){
        if(!model.enhanced())return;
        enhancedPage("ENHANCED_CAPACITY","ENHANCED • TABLE CAPACITY",EnhancedTools.TABLE_CAPACITY);
    }
    private void fullResultInspector(){
        JTextArea area=new JTextArea(9,64);
        area.setEditable(false);area.setLineWrap(false);
        area.setFont(new Font(Font.MONOSPACED,Font.PLAIN,17));
        area.setText(advancedWorkflow!=null?advancedWorkflow.result():scalarWorkflow!=null?scalarWorkflow.fullText():hardwareSession!=null?hardwareSession.fullText():
            workspaceVisible && !workspace.outputText().isEmpty()?
            "Mode: "+model.mode()+"\nOperation: "+workspace.operation()+"\nResult:\n"+workspace.outputText():
            "Mode: "+model.mode()+"\nExpression: "+model.input()+"\nResult:\n"+model.fullResult());
        area.setCaretPosition(0);
        JScrollPane scroll=new JScrollPane(area,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setPreferredSize(new Dimension(640,260));
        JOptionPane.showMessageDialog(window,scroll,"ArcMath Studio • Complete result (no digits omitted)",JOptionPane.PLAIN_MESSAGE);
    }
    /** Android-like on-LCD selection instead of a separate history dialog. */
    private void showHistory(){
        if(!model.enhanced())return;
        List<DesktopModel.HistoryItem> records=model.history();
        if(records.isEmpty()){
            enhancedPage("ENHANCED_EMPTY_HISTORY","ENHANCED • HISTORY",new String[]{"No calculations yet"});return;
        }
        String[] labels=new String[Math.min(20,records.size())];
        for(int i=0;i<labels.length;i++){
            String value=records.get(i).expression.replace('\n',' ');
            labels[i]=(i+1)+"  "+(value.length()>30?value.substring(0,29)+"…":value);
        }
        enhancedPage("ENHANCED_HISTORY","ENHANCED • HISTORY",labels);
    }
    /** Display precision is chosen on the calculator LCD, not in a Swing input box. */
    private void setFormat(DisplayFormat.Mode mode){
        if(mode==DisplayFormat.Mode.FIX||mode==DisplayFormat.Mode.SCI){
            String[] entries=mode==DisplayFormat.Mode.SCI?
                new String[]{"1","2","3","4","5","6","7","8","9","10"}:
                new String[]{"0","1","2","3","4","5","6","7","8","9"};
            setOverlay(mode==DisplayFormat.Mode.SCI?"PRECISION_SCI":"PRECISION_FIX",
                mode==DisplayFormat.Mode.SCI?"SCIENTIFIC • DIGITS":"FIXED • DECIMALS",entries);
            return;
        }
        model.setFormat(mode,4);model.reformatResult();refresh();
    }
    private void menuPick(int index){
        if(index<0||index>=overlayItems.length)return;
        String label=overlayItems[index],kind=overlayKind;
        if("ES_COMPLEX".equals(kind)){
            closeOverlay();
            if(index<2)model.insertCatalogToken(index==0?"arg(":"conj(");
            else {model.setComplexPolar(index==2);model.reformatResult();}
            refresh();return;
        }
        if("PRECISION_SCI".equals(kind)||"PRECISION_FIX".equals(kind)){
            model.setFormat("PRECISION_SCI".equals(kind)?DisplayFormat.Mode.SCI:DisplayFormat.Mode.FIX,
                Integer.parseInt(label));
            model.reformatResult();closeOverlay();refresh();return;
        }
        if("MODE".equals(kind)){
            if(model.cwLayout())model.quickSwitch(label);else model.selectMode(label);
            closeOverlay();
            if(modeService.operations(model.mode()).length>0){openHardwareSession();}
            else {hardwareSession=null;face.clearHardwareView();closeWorkspace();}
            refresh();return;
        }
        if("ENHANCED".equals(kind)){
            closeOverlay();
            switch(index){
                case 0:openModes();break;
                case 1:showHistory();break;
                case 2:fullResultInspector();break;
                case 3:enhancedPage("ENHANCED_DISPLAY","ENHANCED • DISPLAY",EnhancedTools.DISPLAY);break;
                case 4:enhancedPage("ENHANCED_CALCULATE","ENHANCED • CALC EXTRAS",EnhancedTools.CALCULATE);break;
                case 5:enhancedPage("ENHANCED_SPREADSHEET","ENHANCED • SHEET EXTRAS",EnhancedTools.SPREADSHEET);break;
                case 6:enhancedPage("ENHANCED_COMPLEX","ENHANCED • COMPLEX EXTRAS",EnhancedTools.COMPLEX);break;
                case 7:enhancedPage("ENHANCED_MATHBOX","ENHANCED • MATH BOX",EnhancedTools.MATHBOX);break;
                case 8:openGraphWorkbench();break;
                case 9:profileChooser();break;
                case 10:openAdvancedWorkbench();break;
                default:break;
            }
        }else if(kind.startsWith("ENHANCED_")){
            switch(kind){
                case "ENHANCED_DISPLAY":enhancedSettingsSelection(index);break;
                case "ENHANCED_LCD_SIZE":
                    model.setEnhancedLcdFontChoice(index);applyEnhancedDisplay();closeOverlay();saveUserState();break;
                case "ENHANCED_TABLE_ROWS":
                    model.setEnhancedTableVisibleRows(new int[]{0,4,6,8,10}[index]);closeOverlay();saveUserState();break;
                case "ENHANCED_CAPACITY":
                    model.setEnhancedTableLimit(new int[]{0,100,250,500}[index]);closeOverlay();saveUserState();break;
                case "ENHANCED_SHIFT":
                    model.setEnhancedShiftLegendChoice(index);applyEnhancedDisplay();closeOverlay();saveUserState();break;
                case "ENHANCED_CALCULATE":enhancedCalculatorAction(index);break;
                case "ENHANCED_SPREADSHEET":enhancedSpreadsheetAction(index);break;
                case "ENHANCED_COMPLEX":enhancedComplexAction(index);saveUserState();break;
                case "ENHANCED_MATHBOX":enhancedMathBoxAction(index);break;
                case "ENHANCED_HISTORY":
                    selectedEnhancedHistoryIndex=index;
                    enhancedPage("ENHANCED_HISTORY_ENTRY","ENHANCED • HISTORY ENTRY",
                        new String[]{"Edit previous expression","View full stored result"});break;
                case "ENHANCED_HISTORY_ENTRY":
                    DesktopModel.HistoryItem entry=model.history().get(selectedEnhancedHistoryIndex);
                    closeOverlay();
                    if(index==0){
                        hardwareSession=null;scalarWorkflow=null;face.clearHardwareView();
                        model.restoreHistoryExpression(selectedEnhancedHistoryIndex);
                    }else model.presentResult(entry.formattedResult);
                    break;
                default:closeOverlay();break;
            }
        }else if("SETTINGS".equals(kind)){
            closeOverlay();
            switch(index){
                case 0:model.setAngle(Expression.Angle.DEG);break;
                case 1:model.setAngle(Expression.Angle.RAD);break;
                case 2:model.setAngle(Expression.Angle.GRAD);break;
                case 3:setFormat(DisplayFormat.Mode.NORM1);break;
                case 4:setFormat(DisplayFormat.Mode.FIX);break;
                case 5:setFormat(DisplayFormat.Mode.SCI);break;
                case 6:model.setDigitSeparator(!model.format().digitSeparator());break;
                default:break;
            }
        }else if("FORMAT".equals(kind)){
            closeOverlay();
            switch(index){case 0:setFormat(DisplayFormat.Mode.NORM1);break;
                case 1:setFormat(DisplayFormat.Mode.NORM2);break;
                case 2:setFormat(DisplayFormat.Mode.FIX);break;
                case 3:setFormat(DisplayFormat.Mode.SCI);break;
                default:break;}
        }else if("VARIABLE".equals(kind)){
            closeOverlay();model.append(label); 
        }else if("FUNCTION".equals(kind)){
            closeOverlay();model.append(label+"(");
        }else if("TOOLS".equals(kind)){
            closeOverlay();
            if(index==0){if(hardwareSession!=null)face.setHardwareView(hardwareSession.view());}
            else if(index==1)fullResultInspector();
            else if(index==2)openModes();
        }else if("CATALOG".equals(kind)){
            closeOverlay();
            String[] tokens={"π","i","sqrt(","abs(","log(","ln(","sin(","cos(","tan("};
            if(index<tokens.length)model.append(tokens[index]);
        }
        refresh();
    }
    /** Execute Android CatalogModel action codes without creating another parser. */
    private void physicalMenuAction(String command){
        try{
            // Context-sensitive STAT Catalog entries must target the live
            // observation table and Statistics Calc, not the scalar editor.
            if(hardwareSession!=null && hardwareSession.isStatistics() &&
                    hardwareSession.executeStatisticsCatalogAction(command)){
                refresh();return;
            }
            if(command.startsWith("INSERT:")){
                String token=command.substring(7);
                if(catalogForm!=null)catalogForm.insert(token);
                else if(hardwareSession!=null)hardwareSession.insertCatalogText(token);
                else model.insertCatalogToken(token);
            }else if(command.startsWith("CONVERT:")){
                String[] parts=command.substring(8).split(":");
                String input=model.input();
                model.insertCwConversion(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]));
            }else if(command.startsWith("ES_CONVERT:")){
                model.insertEsConversion(Integer.parseInt(command.substring(11)));
            }else if(command.startsWith("FORMAT:")){
                int kind=Integer.parseInt(command.substring(7));
                double n=model.answer().re;
                switch(kind){
                    case CwFormatMenu.STANDARD:
                    case CwFormatMenu.IMPROPER:
                        model.presentResult(FractionMath.format(n,false,model.format().complex(model.answer())));break;
                    case CwFormatMenu.MIXED:
                        model.presentResult(FractionMath.format(n,true,model.format().complex(model.answer())));break;
                    case CwFormatMenu.DECIMAL:
                    case CwFormatMenu.RECTANGULAR: model.reformatResult();break;
                    case CwFormatMenu.PRIME_FACTOR: model.presentResult(CWMath.primeFactorization((long)n));break;
                    case CwFormatMenu.POLAR:
                        double angle=model.answer().arg();
                        double theta=model.angle()==Expression.Angle.DEG?Math.toDegrees(angle):
                            model.angle()==Expression.Angle.GRAD?angle*200/Math.PI:angle;
                        model.presentResult(model.format().format(model.answer().abs())+"∠"+model.format().format(theta));break;
                    case CwFormatMenu.ENGINEERING:
                        model.presentResult(EngineeringSymbols.format(n,model.format()));break;
                    case CwFormatMenu.SEXAGESIMAL:
                        model.presentResult(SexagesimalMath.format(n,model.angle()));break;
                    default:throw new IllegalArgumentException("FORMAT action");
                }
            }else if(command.equals("RANDOM_INTEGER")||command.equals("ROUND_OFF")){
                // Android CatalogModel uses semantic action codes, not menu text.
                model.insertCatalogToken(command.equals("RANDOM_INTEGER")?"ranint(":"rnd(");
            }else if(command.equals("DERIVATIVE")||command.equals("INTEGRAL")||command.equals("SUMMATION")){
                if(!model.insertCatalogCalculus(command))
                    JOptionPane.showMessageDialog(window,
                        "Linear-input calculus form is not yet ported. Switch to MathIO to use the Android template.",
                        "Catalog form pending",JOptionPane.INFORMATION_MESSAGE);
            }else if(command.equals("DEFINE_F")||command.equals("DEFINE_G")||
                     command.equals("RECT_TO_POLAR")||command.equals("POLAR_TO_RECT")||
                     command.equals("SEXAGESIMAL")||command.equals("STAT_NORM")||
                     command.equals("STAT_STANDARDIZE")||command.equals("STAT_ESTIMATE")){
                catalogForm=new CatalogFormWorkflow(model,command,
                    hardwareSession==null?null:hardwareSession.statisticsTable(),"LINEAR");
                face.setHardwareView(catalogForm.view());
            }else if(command.equals("SHEET_GRAB")){
                if(hardwareSession!=null)hardwareSession.press("SHEET_GRAB");
                else throw new IllegalArgumentException("Spreadsheet Grab needs the Spreadsheet editor");
            }else if(command.equals("MATRIX_TOOLS")||command.equals("VECTOR_TOOLS")){
                if(hardwareSession!=null)hardwareSession.press("TOOLS");
                else throw new IllegalArgumentException("Open Matrix/Vector to use its Tools");
            }else if(command.startsWith("MATRIX_")||command.startsWith("VECTOR_")){
                String prefix=command.startsWith("MATRIX_")?"Mat":"Vct";
                String id=command.substring(command.indexOf('_')+1);
                String token=prefix+("ANS".equals(id)?"Ans":id);
                if(hardwareSession!=null)hardwareSession.insertCatalogText(token);
                else model.insertCatalogToken(token);
            }else{
                // Do not imply parity for unsupported contextual catalog commands.
                JOptionPane.showMessageDialog(window,"This catalog action still requires Android workflow porting: "+command,
                    "Unported physical command",JOptionPane.INFORMATION_MESSAGE);
            }
        }catch(RuntimeException e){
            JOptionPane.showMessageDialog(window,e.getMessage(),"Input error",JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }
    private void handleKey(String key){
        if(catalogForm!=null){
            if(deviceMenus.isOpen()){
                if(key.startsWith("LCD_MENU_PICK:")){
                    try{deviceMenus.choose(Integer.parseInt(key.substring("LCD_MENU_PICK:".length())));}
                    catch(NumberFormatException ignored){}
                }else deviceMenus.press(key);
                refresh();return;
            }
            if(key.startsWith("LCD_MENU_PICK:")){
                try{catalogForm.selectMenuRow(Integer.parseInt(key.substring("LCD_MENU_PICK:".length())));}
                catch(NumberFormatException ignored){}
                face.setHardwareView(catalogForm.view());refresh();return;
            }
            if("FUNCTION".equals(key)&&catalogForm.editingFunction()){
                deviceMenus.functionsInsideDefinition(catalogForm.editingF());refresh();return;
            }
            catalogForm.press(key);
            if(catalogForm.committedFunction()&&hardwareSession!=null)
                hardwareSession.synchronizeDefinedFunctions(catalogForm.editingF());
            if(catalogForm.closed()){
                catalogForm=null;face.clearHardwareView();saveUserState();
            }else face.setHardwareView(catalogForm.view());
            refresh();return;
        }
        if(commercialProfile!=null){
            if("HEADER".equals(key)||"HOME".equals(key)||"MODE".equals(key)){
                profileChooser();return;
            }
            if(commercialFace!=null){
                if("=".equals(key)||"EXE".equals(key)||"OK".equals(key))key="=";
                try{commercialFace.press(key);}catch(IllegalArgumentException ex){
                    // Unsupported scientific-only desktop shortcuts do not mutate commercial engines.
                    if(!"SHIFT".equals(key)&&!"ALPHA".equals(key)&&!"SETTINGS".equals(key))
                        System.err.println("ArcMath Studio commercial key: "+ex.getMessage());
                }
                refresh();
            }
            return;
        }
        if(isP0P1Visible()){
            if("HOME".equals(key)||"MODE".equals(key)||"BACK".equals(key))closeP0P1ToStudio();
            return;
        }
        if(isAdvancedNotebookVisible()){
            if("HOME".equals(key)||"MODE".equals(key)||"BACK".equals(key))closeAdvancedNotebookToStudio();
            return;
        }
        if(extendedWorkflow!=null){
            if(key.startsWith("LCD_LIST_PICK:")){
                try{
                    int index=Integer.parseInt(key.substring("LCD_LIST_PICK:".length()));
                    if(index>=0&&index<extendedWorkflow.choices().length){
                        long before=advancedGraphSession.revision();
                        extendedWorkflow.select(index);extendedWorkflow.press("EXE");
                        if(advancedGraphSession.revision()!=before){
                            if(extendedWorkflow.area()==AdvancedStudioExtendedWorkflow.Area.SURFACE)displayAdvancedSurface();
                            if(graphWorkbench!=null)graphWorkbench.adoptWorkspace(advancedGraphSession.graph());
                        }
                    }
                }catch(NumberFormatException ignored){}
                if(extendedWorkflow.closed()){
                    extendedWorkflow=null;closeAdvancedSurface();face.clearHardwareView();advancedStudioHome();return;
                }
                face.setHardwareView(extendedWorkflow.view());refresh();return;
            }
            if("MODE".equals(key)||"HOME".equals(key)){
                extendedWorkflow=null;closeAdvancedSurface();face.clearHardwareView();advancedStudioHome();return;
            }
            if("LCD".equals(key))key="EXE";
            long before=advancedGraphSession.revision();
            extendedWorkflow.press(key);
            if(extendedWorkflow.closed()){
                extendedWorkflow=null;closeAdvancedSurface();face.clearHardwareView();advancedStudioHome();return;
            }
            if(advancedGraphSession.revision()!=before){
                if(extendedWorkflow.area()==AdvancedStudioExtendedWorkflow.Area.SURFACE)displayAdvancedSurface();
                if(graphWorkbench!=null)graphWorkbench.adoptWorkspace(advancedGraphSession.graph());
            }
            face.setHardwareView(extendedWorkflow.view());refresh();return;
        }
        if(studioWorkflow!=null){
            if(key.startsWith("LCD_LIST_PICK:")){
                try{
                    int index=Integer.parseInt(key.substring("LCD_LIST_PICK:".length()));
                    if(index>=0&&index<studioWorkflow.choices().length){
                        long before=advancedGraphSession.revision();
                        studioWorkflow.select(index);studioWorkflow.press("EXE");
                        if(advancedGraphSession.revision()!=before)studioGraphUpdated();
                    }
                }catch(NumberFormatException ignored){}
                if(studioWorkflow.closed()){
                    studioWorkflow=null;closeGraphWorkbench();face.clearHardwareView();advancedStudioHome();return;
                }
                face.setHardwareView(studioWorkflow.view());refresh();return;
            }
            if("MODE".equals(key)||"HOME".equals(key)){
                studioWorkflow=null;closeGraphWorkbench();face.clearHardwareView();advancedStudioHome();return;
            }
            if("LCD".equals(key))key="EXE";
            long revisionBefore=advancedGraphSession.revision();
            studioWorkflow.press(key);
            if(studioWorkflow.closed()){
                studioWorkflow=null;closeGraphWorkbench();face.clearHardwareView();advancedStudioHome();return;
            }
            if(advancedGraphSession.revision()!=revisionBefore)studioGraphUpdated();
            else{face.setHardwareView(studioWorkflow.view());refresh();}
            return;
        }
        if(graphWorkbenchVisible&&graphWorkbench!=null){
            // Preserve universal hardware SHIFT+AC power-off from every screen.
            if("AC".equals(key)&&graphWorkbench.keypad().isShifted()){
                model.press("SHIFT");model.press("AC");closeGraphWorkbench();refresh();return;
            }
            if("BACK".equals(key)||"HOME".equals(key)||"MODE".equals(key)){
                closeGraphWorkbench();
                if(!"BACK".equals(key))openModes();
                return;
            }
            if("LCD".equals(key))key="EXE";
            graphWorkbench.pressKey(key);
            refresh();return;
        }
        if(isAdvancedStudioHomeVisible()){
            if("BACK".equals(key)||"HOME".equals(key)||"MODE".equals(key))profileChooser();
            else if("ADV_GRAPH".equals(key)){studioOverlay.setVisible(false);studioOverlay=null;advancedStudioAction(0);}
            else if("ADV_TOOLS".equals(key)){studioOverlay.setVisible(false);studioOverlay=null;advancedStudioAction(8);}
            return;
        }
        if(advancedWorkflow!=null){
            if(key.startsWith("LCD_LIST_PICK:")){
                try{
                    int wanted=Integer.parseInt(key.substring("LCD_LIST_PICK:".length()));
                    HardwareModeSession.View view=advancedWorkflow.view();
                    if(wanted>=0&&wanted<view.lines.length){
                        int current=view.selected;
                        while(current<wanted){advancedWorkflow.press("DOWN");current++;}
                        while(current>wanted){advancedWorkflow.press("UP");current--;}
                        if(view.title.startsWith("ADVANCED •")||view.title.startsWith("ARCMATH ADVANCED"))
                            advancedWorkflow.press("EXE");
                    }
                }catch(NumberFormatException ignored){}
                if(advancedWorkflow.closed()){
                    advancedWorkflow=null;face.clearHardwareView();refresh();return;
                }
                face.setHardwareView(advancedWorkflow.view());refresh();return;
            }
            if("MODE".equals(key)||"HOME".equals(key)){
                advancedWorkflow=null;face.clearHardwareView();openModes();return;
            }
            if("AC".equals(key) && advancedWorkflow.shifted()){
                model.press("SHIFT");model.press("AC");
                advancedWorkflow=null;face.clearHardwareView();refresh();return;
            }
            advancedWorkflow.press(key);
            if(advancedWorkflow.closed()){
                advancedWorkflow=null;face.clearHardwareView();
            }else face.setHardwareView(advancedWorkflow.view());
            refresh();return;
        }
        if(!model.isPowered() && !"ON".equals(key))return;
        // Older desktop builds opened a separate text editor here. Retired:
        // no calculator input should leave the LCD/keypad workflow.
        if("WORKSPACE".equals(key)){refresh();return;}
        // Android reserves SHIFT+AC for OFF in every context, including menus.
        if("AC".equals(key)&&model.shift()){
            model.press("AC");deviceMenus.close();closeOverlay();
            hardwareSession=null;scalarWorkflow=null;face.clearHardwareView();refresh();return;
        }
        if("2".equals(key)&&model.shift()&&!model.cwLayout()&&"CMPLX".equals(model.mode())&&hardwareSession==null&&scalarWorkflow==null&&overlayKind==null){
            model.press("SHIFT");setOverlay("ES_COMPLEX","CMPLX","arg","Conjg","r∠θ","a+bi");return;
        }
        if("8".equals(key)&&model.shift()&&!model.cwLayout()&&
           hardwareSession==null&&scalarWorkflow==null){
            model.press("SHIFT");deviceMenus.esConversions();refresh();return;
        }
        if("MODE".equals(key)&&model.shift()){
            model.press("SHIFT");deviceMenus.settings();refresh();return;
        }
        // In ES the SHIFT+1 key opens the physical Statistics category menu.
        if("1".equals(key)&&model.shift()&&!model.cwLayout()&&hardwareSession!=null&&hardwareSession.isStatistics()){
            model.press("SHIFT");hardwareSession.press("STAT_SHIFT1");refresh();return;
        }
        if("HEADER".equals(key)){
            face.clearGraphOrCirclePreview();
            if(model.enhanced())enhancedTools();else profileChooser();return;
        }
        if(key.startsWith("LCD_MENU_PICK:")){
            try{
                int at=Integer.parseInt(key.substring("LCD_MENU_PICK:".length()));
                if(deviceMenus.isOpen())deviceMenus.choose(at);
                else if(overlayKind!=null)menuPick(at);
                else if(extendedWorkflow!=null && !extendedWorkflow.closed() &&
                    at>=0&&at<extendedWorkflow.choices().length){
                    extendedWorkflow.select(at);extendedWorkflow.press("EXE");
                    if(extendedWorkflow.closed()){
                        extendedWorkflow=null;closeAdvancedSurface();face.clearHardwareView();advancedStudioHome();return;
                    }
                }else if(studioWorkflow!=null&&!studioWorkflow.closed()&&
                    at>=0&&at<studioWorkflow.choices().length){
                    studioWorkflow.select(at);studioWorkflow.press("EXE");
                }else if(hardwareSession!=null)hardwareSession.press("MENU_PICK:"+at);
                if(extendedWorkflow!=null)face.setHardwareView(extendedWorkflow.view());
                else if(studioWorkflow!=null)face.setHardwareView(studioWorkflow.view());
                else if(hardwareSession!=null)face.setHardwareView(hardwareSession.view());
            }catch(NumberFormatException ignored){}
            refresh();return;
        }
        if(key.startsWith("LCD_GRID_PICK:")&&hardwareSession!=null){
            try{
                String[] address=key.substring("LCD_GRID_PICK:".length()).split(":",-1);
                if(address.length==2)hardwareSession.touchGridCell(
                    Integer.parseInt(address[0]),Integer.parseInt(address[1]));
            }catch(NumberFormatException ignored){}
            face.setHardwareView(hardwareSession.view());refresh();return;
        }
        if(key.startsWith("LCD_STAT_RESULT:")&&hardwareSession!=null){
            try{hardwareSession.touchStatsResult(Integer.parseInt(key.substring("LCD_STAT_RESULT:".length())));}
            catch(NumberFormatException ignored){}
            face.setHardwareView(hardwareSession.view());refresh();return;
        }
        if(key.startsWith("TABLE_CELL:")&&hardwareSession!=null){
            try{
                String[] parts=key.substring("TABLE_CELL:".length()).split(":",-1);
                if(parts.length==2&&hardwareSession.touchTableCell(Integer.parseInt(parts[0]),Integer.parseInt(parts[1]))){
                    face.setHardwareView(hardwareSession.view());refresh();return;
                }
            }catch(NumberFormatException ignored){}
        }
        if(key.startsWith("TABLE_HEADER:")&&hardwareSession!=null){
            try{
                int col=Integer.parseInt(key.substring("TABLE_HEADER:".length()));
                if(hardwareSession.touchTableHeader(col)){
                    face.setHardwareView(hardwareSession.view());refresh();return;
                }
            }catch(NumberFormatException ignored){}
        }
        if("LCD".equals(key)){if(workspaceVisible)workspace.focusForEdit();
            else if(scalarWorkflow!=null)scalarWorkflow.press("EXE");
            else if(hardwareSession!=null)hardwareSession.press("EXE");
            else if(model.showingResult())fullResultInspector();refresh();return;}
        if("HOME_PICK:".equals(key.length()>10?key.substring(0,10):"")){
            if("MODE".equals(overlayKind)&&model.cwLayout()){
                try{int i=Integer.parseInt(key.substring(10));
                    if(i>=0&&i<overlayItems.length){selection=i;cwHomeCursor.choose(i);menuPick(i);}}
                catch(NumberFormatException ignored){}
            }
            return;
        }
        if("BACK".equals(key)&&hardwareSession!=null&&model.cwLayout()&&"Base-N".equalsIgnoreCase(hardwareSession.mode())&&hardwareSession.screen()==HardwareModeSession.Screen.ANDROID_EXPRESSION&&overlayKind==null&&!deviceMenus.isOpen()){
            openModes();return;
        }
        if("MODE".equals(key)||"HOME".equals(key)){
            if("MODE".equals(overlayKind)){
                if(model.cwLayout())openModes(); // Android CW HOME always resets page
                else{closeOverlay();refresh();} // ES MODE dismisses open selector
            }else{face.clearGraphOrCirclePreview();openModes();}
            return;
        }
        if("CALC".equals(key)&&scalarWorkflow==null&&model.supportsScalarEntry()&&!model.cwLayout()&&!model.alpha()){
            boolean solve=model.shift();
            if(solve)model.press("SHIFT");
            scalarWorkflow=new ScalarWorkflow(model,solve);
            hardwareSession=null;closeOverlay();deviceMenus.close();
            face.setHardwareView(scalarWorkflow.view());refresh();return;
        }
        if(graphWorkflow!=null){
            graphWorkflow.press(key);
            if(graphWorkflow.isClosed()){
                graphWorkflow=null;face.clearHardwareView();
            }else if(graphWorkflow.isReady()){
                face.setGraphPreview(graphWorkflow.graph(),graphWorkflow.value(0));
                graphWorkflow=null;face.clearHardwareView();saveUserState();
            }else face.setHardwareView(graphWorkflow.view());
            refresh();return;
        }
        if(scalarWorkflow!=null){
            scalarWorkflow.press(key);
            if(scalarWorkflow.isClosed()){scalarWorkflow=null;face.clearHardwareView();}
            else face.setHardwareView(scalarWorkflow.view());
            refresh();return;
        }
        // SETTINGS/FORMAT are global physical menus. Structured-mode TOOLS,
        // CATALOG and FUNCTION retain their mode-specific handlers.
        if("SETTINGS".equals(key)&&"MODE".equals(overlayKind)&&model.cwLayout()){
            // Android MainActivity handles SETTINGS while HOME is open as
            // an informational Get Started LCD, not the Calc Settings tree.
            setOverlay("HOME_INFO","CW • GET STARTED",
                "Select an app with arrows", "then press EXE.",
                "SETTINGS: app-specific", "Calc / System / Reset", "Enhanced tools stay separate");
            face.setHomeInfo(true);refresh();return;
        }
        if("SETTINGS".equals(key)&&"HOME_INFO".equals(overlayKind))return;
        if("SETTINGS".equals(key)){
            closeOverlay();deviceMenus.settings();refresh();return;
        }
        if("FORMAT".equals(key)&&model.cwLayout()&&hardwareSession==null){
            closeOverlay();deviceMenus.format();refresh();return;
        }
        if(deviceMenus.isOpen()){
            deviceMenus.press(key);refresh();return;
        }
        if(hardwareSession==null&&overlayKind==null&&"RCL".equals(key)){
            boolean store=model.shift();
            if(store)model.press("SHIFT");
            deviceMenus.memory(store);refresh();return;
        }
        if(hardwareSession==null&&overlayKind==null&&"TOOLS".equals(key)&&model.cwLayout()){
            deviceMenus.scalarTools();refresh();return;
        }
        if(hardwareSession==null&&overlayKind==null&&"M+".equals(key)){
            boolean subtract=model.shift();
            if(subtract)model.press("SHIFT");
            model.adjustMemory(subtract?-1:1);refresh();return;
        }
        if(hardwareSession==null&&overlayKind==null&&"CATALOG".equals(key)){
            deviceMenus.catalog(false);refresh();return;
        }
        if(hardwareSession==null&&overlayKind==null&&"FUNCTION".equals(key)){
            deviceMenus.functions();refresh();return;
        }
        if(hardwareSession==null&&overlayKind==null&&"VARIABLE".equals(key)){
            deviceMenus.variables();refresh();return;
        }
        // All active-mode keys (including TOOLS, CATALOG, DEL, EXE and arrows)
        // go to the dedicated LCD controller BEFORE generic calculator menus.
        // Previously TOOLS/CATALOG were intercepted here and STAT entries leaked
        // into the ordinary expression path or the unrelated batch editor.
        if(hardwareSession!=null&&overlayKind==null&&"FUNCTION".equals(key)&&model.cwLayout()&&
                com.novacalc.app.math.CatalogModel.functionAllowed(model.mode())){
            hardwareSession.prepareFunctionKey();
            deviceMenus.functions();refresh();return;
        }
        if(hardwareSession!=null&&overlayKind==null&&!"SETTINGS".equals(key)){
            if(model.shift()&&"AC".equals(key)){
                model.press("AC");hardwareSession=null;face.clearHardwareView();refresh();return;
            }
            hardwareSession.press(key);
            face.setHardwareView(hardwareSession.view());refresh();return;
        }
        if("SETTINGS".equals(key)){
            setOverlay("SETTINGS","SETTINGS", "Degrees", "Radians", "Gradians", "Norm 1", "Fix", "Sci", "Digit separator");return;
        }
        if("BACK".equals(key)){
            if(face.hasGraphOrCirclePreview()){face.clearGraphOrCirclePreview();refresh();return;}
            if(overlayKind!=null){
                if("ENHANCED_HISTORY_ENTRY".equals(overlayKind))showHistory();
                else if(overlayKind.startsWith("ENHANCED_") && !"ENHANCED_EMPTY_HISTORY".equals(overlayKind))enhancedTools();
                else closeOverlay();
            }else if(hardwareSession!=null)hardwareSession.back();else closeWorkspace();refresh();return;
        }
        if("FORMAT".equals(key)){
            setOverlay("FORMAT","FORMAT", "Standard (Norm1)", "Norm2", "Fixed", "Scientific");return;
        }
        if("CATALOG".equals(key)){
            setOverlay("CATALOG","CATALOG • basic token subset", "π", "i", "√", "Absolute value", "log", "ln", "sin", "cos", "tan");return;
        }
        if("TOOLS".equals(key)){
            setOverlay("TOOLS","TOOLS • desktop actions", "Use LCD editor", "Full result", "App list");return;
        }
        if("VARIABLE".equals(key)){
            setOverlay("VARIABLE","VARIABLE", "a", "b", "c", "d", "e", "f", "x", "y", "z", "ans");return;
        }
        if("FUNCTION".equals(key)){
            setOverlay("FUNCTION","FUNCTION", "sin", "cos", "tan", "sqrt", "log", "ln", "exp");return;
        }
        // Hardware power-off must win even when a menu overlay is displayed.
        if(model.shift()&&"AC".equals(key)){
            model.press("AC");closeOverlay();refresh();return;
        }
        if(overlayKind!=null){
            if("HOME_INFO".equals(overlayKind)){
                if("AC".equals(key)||"EXE".equals(key)||"=".equals(key))closeOverlay();
                refresh();return;
            }
            boolean home="MODE".equals(overlayKind)&&model.cwLayout();
            boolean esMode="MODE".equals(overlayKind)&&!model.cwLayout();
            if(home){
                // Android CalculatorSkin.homeMove, not linear scrolling.
                if("UP".equals(key)||"DOWN".equals(key)||"LEFT".equals(key)||"RIGHT".equals(key)){
                    cwHomeCursor.move(key);selection=cwHomeCursor.selected();
                }else if("EXE".equals(key)||"=".equals(key)||"OK".equals(key))menuPick(selection);
                else if("BACK".equals(key)||"AC".equals(key))closeOverlay();
                // HOME accepts neither digits nor general expression characters.
            }else if(esMode){
                // Android ES MODE waits for 1..8; EXE and arrows do not launch a mode.
                if(key.matches("[1-8]"))menuPick(Integer.parseInt(key)-1);
                else if("AC".equals(key))closeOverlay();
            }else{
                if("UP".equals(key)||(!model.cwLayout()&&"LEFT".equals(key)))selection=Math.floorMod(selection-1,overlayItems.length);
                else if("DOWN".equals(key)||(!model.cwLayout()&&"RIGHT".equals(key)))selection=(selection+1)%overlayItems.length;
                else if("OK".equals(key)||"EXE".equals(key)||"=".equals(key))menuPick(selection);
                else if(!model.cwLayout()&&key.matches("[1-9]")&&Integer.parseInt(key)<=overlayItems.length)menuPick(Integer.parseInt(key)-1);
                else if("AC".equals(key))closeOverlay();
            }
            if(overlayKind!=null){
                face.setOverlay(overlayTitle(),overlayItems,selection);
                if(home)face.setHomeGrid(true);
            }
            refresh();return;
        }
        if(workspaceVisible){
            workspace.applyPhysicalKey(key);refresh();return;
        }
        if("UP".equals(key)||"DOWN".equals(key)){
            if(model.showingResult())model.stepPage("UP".equals(key)?-1:1);refresh();return;
        }
        if("OK".equals(key)){model.press(model.cwLayout()?"EXE":"=");refresh();return;}
        model.press(key);refresh();
    }
    private String overlayTitle(){return overlayHeading;}
    private void refresh(){
        if(commercialProfile!=null){
            if(commercialFace!=null)commercialFace.refresh();
            status.setText("  "+(commercialProfile==CalculatorProfile.DJ_120D?"DJ-120D":"MJ-12D")+
                "   ·   independent 12-digit engine   ·   F1 / Ctrl+1–5: calculator modes");
            return;
        }
        if(catalogForm!=null)face.setHardwareView(catalogForm.view());
        else if(advancedWorkflow!=null)face.setHardwareView(advancedWorkflow.view());
        else if(graphWorkbenchVisible&&graphWorkbench!=null)face.setHardwareView(graphWorkbench.keypadView());
        else if(graphWorkflow!=null)face.setHardwareView(graphWorkflow.view());
        else if(scalarWorkflow!=null)face.setHardwareView(scalarWorkflow.view());
        else if(hardwareSession!=null)face.setHardwareView(hardwareSession.view());
        if(deviceMenus.isOpen()){
            DeviceMenuController.View menu=deviceMenus.view();
            face.setOverlay(menu.title,menu.entries,menu.selected,menu.children);
        }else if(overlayKind==null)face.clearOverlay();
        face.repaint();status.setText("  "+(model.enhanced()?"ArcMath Advanced":model.cwLayout()?"fx-991CW":"fx-991ES")+
             "   ·   "+model.mode()+"   ·   "+(hardwareSession!=null?"Physical LCD mode screen · BACK previous · TOOLS operations":workspaceVisible?"Batch editor in this window":model.status())+"   ·   Ctrl+L: complete digits");
    }
    public static String keyboardToken(KeyEvent e){return keyboardToken(e,false);}
    public static String keyboardToken(KeyEvent e,boolean cw){
        switch(e.getKeyCode()){
            case KeyEvent.VK_ENTER:return cw?"EXE":"=";
            case KeyEvent.VK_BACK_SPACE:return "DEL";
            case KeyEvent.VK_ESCAPE:return "AC";
            case KeyEvent.VK_LEFT:return "LEFT";
            case KeyEvent.VK_RIGHT:return "RIGHT";
            case KeyEvent.VK_UP:return "UP";
            case KeyEvent.VK_DOWN:return "DOWN";
            case KeyEvent.VK_PAGE_UP:return "LEFT";
            case KeyEvent.VK_PAGE_DOWN:return "RIGHT";
            case KeyEvent.VK_F1:return "HOME";
            case KeyEvent.VK_F2:return "SHIFT";
            case KeyEvent.VK_F3:return "ALPHA";
            case KeyEvent.VK_F4:return "SETTINGS";
            case KeyEvent.VK_F5:return null; // legacy side-input editor retired
            default:break;
        }
        char c=e.getKeyChar();
        if(Character.isDigit(c)||".,;:=+-*/()^xytθ".indexOf(c)>=0)return Character.toString(c);
        return null;
    }
    public static void main(String[] args){
        if(args.length>0&&"--self-test".equals(args[0])){
            DesktopModel m=new DesktopModel();m.setInput("2+3*4");m.evaluate();
            if(Math.abs(m.answer().re-14)>1e-12)throw new AssertionError("AST self-test");
            m.switchCalculatorProfile(CalculatorProfile.CW);
            if(m.modes().length!=13)throw new AssertionError("Missing CW apps");
            m.switchCalculatorProfile(CalculatorProfile.ENHANCED);
            m.setInput("2+2");m.evaluate();
            if(m.history().size()!=1)throw new AssertionError("Enhanced history");
            m.home();if(m.history().size()!=1)throw new AssertionError("Enhanced HOME history");
            if(CalculatorProfile.values().length!=5)throw new AssertionError("Five-profile baseline missing");
            CommercialCalculator dj=new CommercialCalculator(CommercialCalculator.Model.DJ_120D);
            for(String k:new String[]{"1","2","+","3","="})dj.press(k);
            if(dj.value().doubleValue()!=15)throw new AssertionError("DJ source engine");
            System.out.println("PASS: ArcMath Studio desktop v4.26.18 HF8 shared AST and commercial self-test");return;
        }
        SwingUtilities.invokeLater(()->new SwingLauncher().show());
    }
}
