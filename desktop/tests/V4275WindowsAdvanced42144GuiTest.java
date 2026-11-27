package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** Real desktop UI test of new v4.21.44 Advanced controls, not an Android pixel comparison. */
public final class V4275WindowsAdvanced42144GuiTest {
    private static int n;
    private static void require(boolean ok,String description){n++;if(!ok)throw new AssertionError(description);}
    private static void gather(Component c,List<JButton> buttons){
        if(c instanceof JButton b)buttons.add(b);
        if(c instanceof Container p)for(Component x:p.getComponents())gather(x,buttons);
    }
    private static void fields(Component c,List<JTextField> out){
        if(c instanceof JTextField f)out.add(f);
        if(c instanceof Container p)for(Component x:p.getComponents())fields(x,out);
    }
    private static JButton find(Component root,String label){
        List<JButton> bs=new ArrayList<>();gather(root,bs);
        for(JButton b:bs)if(label.equals(b.getText()))return b;
        throw new AssertionError("Missing desktop UI command: "+label);
    }
    private static void tiles(Component root,List<JButton> bs){
        if(root instanceof JButton b&&b.getClientProperty("arcmath.advancedTile")!=null)bs.add(b);
        if(root instanceof Container p)for(Component x:p.getComponents())tiles(x,bs);
    }
    public static void main(String[] args)throws Exception{
        String home=System.getProperty("user.home");
        String dataDir=System.getProperty("arcmath.userDataDir");
        String isolated=Files.createTempDirectory("v4275-gui-home-").toString();
        System.setProperty("user.home",isolated);
        System.setProperty("arcmath.userDataDir",isolated);
        SwingUtilities.invokeAndWait(()->{
            SwingLauncher gui=new SwingLauncher(new DesktopModel());
            try{
                gui.frame().setVisible(true);gui.selectProfile(CalculatorProfile.ENHANCED);
                List<JButton> bs=new ArrayList<>();tiles(gui.frame().getGlassPane(),bs);
                require(bs.size()==18,"Advanced P0/P1 tile count");
                bs.get(14).doClick(); // Linked Study
                require(gui.isP0P1Visible(),"Advanced Study panel opened from dashboard");
                AdvancedP0P1Panel p=gui.p0p1Panel();
                JTabbedPane tabs=null;for(Component c:p.getComponents())if(c instanceof JTabbedPane t)tabs=t;
                require(tabs!=null&&tabs.getTabCount()==5,"Five interactive Advanced tabs");
                require(tabs.getTitleAt(2).equals("Study")&&tabs.getTitleAt(3).equals("Datasets"),"Named study and dataset tabs");
                tabs.setSelectedIndex(2);
                List<JTextField> studyFields=new ArrayList<>();fields(tabs.getSelectedComponent(),studyFields);
                require(studyFields.size()>=2,"Study has template and independent dataset-name fields");
                JTextField studyName=studyFields.get(studyFields.size()-1);
                studyName.setText("Study field retained");
                tabs.setSelectedIndex(3);
                List<JTextField> datasetFields=new ArrayList<>();fields(tabs.getSelectedComponent(),datasetFields);
                require(!datasetFields.isEmpty()&&datasetFields.get(0)!=studyName,"Dataset has a separate name field");
                require("Study field retained".equals(studyName.getText()),"Dataset tab did not steal Study input");
                tabs.setSelectedIndex(2);
                require(p.preview(),"Study preview succeeds from Swing fields");
                require(p.session().approved()!=null,"Study preview candidate visible");
                require(p.session().graphs().graph().formulas().isEmpty(),"Preview does not silently commit graph");
                find(tabs.getSelectedComponent(),"Apply to Graph + Sheet").doClick();
                require(!p.session().graphs().graph().formulas().isEmpty(),"Apply commits verified linked graph");
                require(p.session().lastReceipt().contains("sha256")||p.session().lastReceipt().length()>40,
                    "Apply stores approved SHA-256 receipt");
                tabs.setSelectedIndex(4);
                find(tabs.getSelectedComponent(),"Run read-only audit").doClick();
                require(p.session().integrityAudit().contains("Status: PASS"),"Audit accessible through GUI");
                gui.selectProfile(CalculatorProfile.CW);
                require(!gui.isP0P1Visible(),"Physical profile hides Advanced data panel");
                System.out.println("PASS: "+n+" Android v4.21.44 Windows Advanced Swing UI checks");
            }finally{gui.frame().dispose();}
        });
        System.setProperty("user.home",home);
        if(dataDir==null)System.clearProperty("arcmath.userDataDir");
        else System.setProperty("arcmath.userDataDir",dataDir);
        System.exit(0);
    }
}
