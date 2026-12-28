package com.novacalc.desktop;
import com.novacalc.app.math.CalculatorProfile;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.nio.file.*;
import static com.novacalc.desktop.DisplayAndArtworkAudit.*;
import static com.novacalc.desktop.ModeInputOutputAudit.*;
import static com.novacalc.desktop.StudioHardwareUseTest.cap;
import static com.novacalc.desktop.HF10RenderedGeometryTest.dark;
/** Original CW manual illustrations using_calc06_disp04 and disp05. */
public final class InequalityArtworkAudit {
    static BufferedImage image(SwingLauncher a,Path shots,String name)throws Exception{
        PhysicalFacePanel p=new PhysicalFacePanel(a.model(),key->{});
        p.setSize(420,875);p.setHardwareView(hw(a).view());
        BufferedImage b=HF10RenderedGeometryTest.render(p);
        if(shots!=null)ImageIO.write(b,"png",shots.resolve(name+".png").toFile());
        return b;
    }
    static void run(Path shots){
        test("CW inequality MathO original manual shape top-left, solution bottom-right",()->{
            var a=cw("Inequality");row(a,0);row(a,2);sequence(a,"EXE","1","2","-3");cap(a,"EXE");
            line(a,0,"x≤a, b≤x");line(a,1,"x≤-3, 1≤x");
            BufferedImage b=image(a,shots,"CW-inequality-math-output-manual");
            demand(dark(b,40,115,180,30)>60,"shape upper-left");
            demand(dark(b,200,215,176,27)>60,"value lower-right");
        });
        test("CW line output original named bounds both rendered, labels left and values right",()->{
            var a=cw("Inequality");a.model().selectInputOutput(2);row(a,0);row(a,2);
            sequence(a,"EXE","1","2","-3");cap(a,"EXE");
            line(a,0,"x≤a, b≤x");line(a,1,"a=-3");line(a,2,"b=1");
            BufferedImage b=image(a,shots,"CW-inequality-line-output-manual");
            for(int i=1;i<=2;i++){int y=137+22*i;
                demand(dark(b,40,y-17,35,20)>10,"bound "+i+" left label");
                demand(dark(b,335,y-17,40,20)>10,"bound "+i+" right value");
            }
        });
        test("CW line-output quartic all four named bounds rendered simultaneously",()->{
            var a=cw("Inequality");a.model().selectInputOutput(2);row(a,2);row(a,0);
            sequence(a,"EXE","1","0","-5","0","4");cap(a,"EXE");
            demand(hw(a).view().lines.length==5,"all roots listed");
            BufferedImage b=image(a,shots,"CW-inequality-four-bound-line-output");
            for(int i=1;i<=4;i++){int y=137+22*i;
                demand(dark(b,40,y-17,35,20)>10,"bound "+i+" left label");
                demand(dark(b,335,y-17,40,20)>10,"bound "+i+" right value");
            }
        });
        test("CW inequality MathO exact rational boundary and stacked fraction layout",()->{
            var a=cw("Inequality");row(a,0);row(a,1);sequence(a,"EXE","2","1","-1");cap(a,"EXE");
            line(a,0,"a<x<b");line(a,1,"-1<x<1/2");
            BufferedImage b=image(a,shots,"CW-inequality-fraction");
            demand(dark(b,200,190,175,48)>60,"fraction result bottom");
        });
    }
    public static void main(String[] args)throws Exception{
        Path shots=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        SwingUtilities.invokeAndWait(()->run(shots));
        System.out.println("Inequality artwork "+passed+"/"+(passed+failures.size()));System.exit(failures.isEmpty()?0:1);
    }
}
