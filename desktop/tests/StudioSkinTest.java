package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.app.math.CommercialCalculator;
import com.novacalc.app.ui.CommercialKeypadLayout;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;

public final class StudioSkinTest {
    private static int checks;
    private static void ok(boolean value,String name){
        checks++;if(!value)throw new AssertionError(name);
    }
    private static void layout(Container c){
        c.doLayout();
        for(Component child:c.getComponents())if(child instanceof Container next)layout(next);
    }
    private static java.util.List<Component> tree(Component component){
        var out=new ArrayList<Component>();out.add(component);
        if(component instanceof Container c)for(Component child:c.getComponents())out.addAll(tree(child));
        return out;
    }
    private static Component named(Component c,String name){
        return tree(c).stream().filter(part->name.equals(part.getName())).findFirst().orElseThrow();
    }
    private static BufferedImage render(JComponent c){
        layout(c);
        var image=new BufferedImage(c.getWidth(),c.getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();c.paint(g);g.dispose();return image;
    }
    private static void shot(JComponent c,Path shots,String name)throws Exception{
        var image=render(c);
        if(shots!=null)ImageIO.write(image,"png",shots.resolve(name+".png").toFile());
    }
    private static void click(PhysicalFacePanel face,double x,double y){
        var point=face.faceTransform().componentPoint(x,y);
        long when=System.currentTimeMillis();
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_PRESSED,when,MouseEvent.BUTTON1_DOWN_MASK,point.x,point.y,1,false,MouseEvent.BUTTON1));
        face.dispatchEvent(new MouseEvent(face,MouseEvent.MOUSE_RELEASED,when+5,0,point.x,point.y,1,false,MouseEvent.BUTTON1));
    }
    private static void run(Path state,Path shots)throws Exception{
        DesktopModel model=new DesktopModel();
        var actions=new ArrayList<String>();
        PhysicalFacePanel face=new PhysicalFacePanel(model,k->{actions.add(k);model.press(k);});
        face.setStudioSkin(true);
        var content=new JPanel(new BorderLayout(8,0));content.setBackground(StudioTheme.CANVAS);content.add(face);
        var selected=new ArrayList<CalculatorProfile>();
        var shell=new StudioShell(content,selected::add,(button,event)->{});
        shell.setSize(1150,690);
        for(CalculatorProfile type:new CalculatorProfile[]{CalculatorProfile.CW,CalculatorProfile.ES,CalculatorProfile.ENHANCED}){
            model.switchCalculatorProfile(type);face.refreshProfile();shell.select(type,java.util.List.of());layout(shell);
            for(var size:new Dimension[]{new Dimension(350,590),new Dimension(610,650),new Dimension(540,420)}){
                face.setSize(size);
                for(var key:face.physicalKeys()){
                    actions.clear();click(face,key.x+key.w/2.0,key.y+key.h/2.0);
                    ok(actions.size()==1&&actions.get(0).equals(key.action),type+" "+size+" "+key.action);
                }
                // Original ES PLUS 2nd edition has a four-direction REPLAY pad,
                // unlike the CW OK-centered selector and Advanced workspace.
                actions.clear();click(face,216,317);ok(actions.equals(type==CalculatorProfile.ES?java.util.List.of():java.util.List.of("OK")),type+" pad center");
                actions.clear();click(face,260,318);ok(actions.equals(java.util.List.of("RIGHT")),type+" pad right");
            }
            model.setInput("2+3");model.evaluate();
            ok(model.answer().re==5&&model.studioLog().get(0).formattedResult.equals("5"),type+" arithmetic and history");
            if(type!=CalculatorProfile.ENHANCED){
                shell.select(type,java.util.List.of(new StudioShell.Entry("2+3","5")));
                shot(shell,shots,type.name());
            }
        }
        model.switchCalculatorProfile(CalculatorProfile.CW);
        ok(model.studioLog().stream().anyMatch(i->i.expression.equals("2+3")),"CW log after switching profiles");
        for(CalculatorProfile type:StudioShell.PROFILES){
            ((AbstractButton)named(shell,"arcmath.profile."+type.name())).doClick();
            ok(selected.get(selected.size()-1)==type,"profile strip routes "+type);
        }
        var sessions=new CommercialDesktopSession(state);
        for(CommercialCalculator.Model device:CommercialCalculator.Model.values()){
            var commercial=new CommercialDesktopPanel(device,sessions,()->{});
            var original=CommercialKeypadLayout.forModel(device);
            var expected=new HashSet<String>();
            for(int r=0;r<6;r++)for(int c=0;c<6;c++)if(original.keyAt(r,c)!=null)expected.add(original.keyAt(r,c));
            var actual=new HashSet<String>();
            for(Component key:tree(commercial))if(key.getName()!=null&&key.getName().startsWith("arcmath.business.key."))
                ok(actual.add(key.getName().substring("arcmath.business.key.".length())),"no duplicated key");
            ok(actual.equals(expected),"all original "+device+" keys present");
            for(String key:new String[]{"1","2","+","3","="})
                ((JButton)named(commercial,"arcmath.business.key."+key)).doClick();
            ok(commercial.calculator().value().intValueExact()==15,"commercial buttons use live engine");
            content.removeAll();content.add(commercial,BorderLayout.CENTER);
            shell.select(device==CommercialCalculator.Model.DJ_120D?CalculatorProfile.DJ_120D:CalculatorProfile.MJ_12D,
                java.util.List.of(new StudioShell.Entry("12 + 3","15")));
            shot(shell,shots,device.name());
        }
        model.switchCalculatorProfile(CalculatorProfile.ENHANCED);face.refreshProfile();
        var graph=new EnhancedGraphWorkbenchPanel(model,()->{});
        graph.setStudioActions(()->{},()->{},()->{},()->{},()->{},()->{});
        JButton plot=(JButton)tree(graph).stream().filter(c->c instanceof JButton b&&b.getText().equals("Plot curve")).findFirst().orElseThrow();
        plot.doClick();
        ok(graph.workspace().plotCount()==1,"graph button uses original graph engine");
        ok(graph.graphValueTable(-2,2,5).get(0).value(0)==4,"graph samples actual expression");
        face.setHardwareView(graph.keypadView());
        content.removeAll();content.add(graph,BorderLayout.CENTER);face.setPreferredSize(new Dimension(310,540));content.add(face,BorderLayout.EAST);
        shell.setExpanded(true);shell.select(CalculatorProfile.ENHANCED,java.util.List.of());shot(shell,shots,"Enhanced");
        shell.setImmersive(true);ok(!named(shell,"arcmath.history").isVisible(),"immersive history hides");
        shell.setSize(1300,690);shell.setImmersive(false);ok(named(shell,"arcmath.history").isVisible(),"desktop history restored");
    }
    public static void main(String[] args)throws Exception{
        Path state=Files.createTempDirectory("arcmath-studio-test");
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->{try{run(state,shots);}catch(Exception ex){throw new RuntimeException(ex);}});
        System.out.println("PASS: "+checks+" Studio skin assertions");
    }
}
