package com.novacalc.desktop;

import com.novacalc.app.math.CalculatorProfile;
import java.awt.*;
import java.nio.file.*;
import javax.swing.*;
import static com.novacalc.desktop.StudioHardwareUseTest.*;
import static com.novacalc.desktop.ResolutionAudit.*;

/** Single-pointer press/release via the real Swing event route, rotating the
 * same app instance by exchanging logical client dimensions; no hardware touch
 * or accelerometer claim. Report target size separately from click success. */
public final class RotationPointerAudit {
    static int pass,fail;
    static void require(boolean ok,String label){if(!ok)throw new AssertionError(label);}
    static void report(String name,CalculatorProfile p,int w,int h,double dpi,double min){
        System.out.printf(java.util.Locale.ROOT,"GEOMETRY,%s,%s,%dx%d,%.2f,min-target-logical=%.1f,rendered=%.1f%n",name,p,w,h,dpi,min,min*dpi);
    }
    static double minPhysical(PhysicalFacePanel f){
        double min=Double.POSITIVE_INFINITY;
        for(var k:f.physicalKeys()){
            require(keyFits(f,k.action),"clipped "+k.action);
            min=Math.min(min,keySize(f,k.action));
        }return min;
    }
    static double minCommercial(CommercialDesktopPanel q){
        var keys=new java.util.ArrayList<AbstractButton>();CompactKeyAudit.keys(q,keys);
        double min=Double.POSITIVE_INFINITY;
        for(var b:keys){require(frac(b)>.95,"clipped "+b.getName());min=Math.min(min,Math.min(b.getWidth(),b.getHeight()));}
        return min;
    }
    static void commercialKey(SwingLauncher a,String k){clickButton(find(a.commercialFace(),"arcmath.business.key."+k,null));}
    static void shotIf(SwingLauncher a,Path out,String name,int w,int h,double dpi)throws Exception{
        if(out==null)return;
        javax.imageio.ImageIO.write(render(a,new C(name,w,h,dpi,false)),"png",out.resolve(name+".png").toFile());
    }
    static void scenario(String name,int w,int h,double dpi,CalculatorProfile p,Path out)throws Exception{
        var a=SwingLauncher.offscreen(new DesktopModel());size(a,w,h);select(a,p);size(a,w,h);
        boolean commercial=p.isCommercial(),advanced=p==CalculatorProfile.ENHANCED;
        if(commercial){
            commercialKey(a,"AC");commercialKey(a,"7");commercialKey(a,"2");commercialKey(a,"÷");
            report(name+"-landscape",p,w,h,dpi,minCommercial(a.commercialFace()));
            size(a,h,w);report(name+"-portrait",p,h,w,dpi,minCommercial(a.commercialFace()));
            commercialKey(a,"2");commercialKey(a,"=");
            require(a.commercialFace().calculator().value().intValue()==36,"72/2 lost state");
            size(a,w,h);commercialKey(a,"▲");
            require(a.commercialFace().calculator().reviewIndex()>=0,"review after rotation");
        }else if(!advanced){
            var f=a.physicalFace();boolean cw=p==CalculatorProfile.CW;
            cap(a,"AC","7","2","÷");
            report(name+"-landscape",p,w,h,dpi,minPhysical(f));
            size(a,h,w);report(name+"-portrait",p,h,w,dpi,minPhysical(f));
            cap(a,"2",cw?"EXE":"=");
            require(Math.abs(a.model().answer().re-36)<1e-10,"72/2 lost state");
            cap(a,cw?"HOME":"MODE");
            size(a,w,h);
            if(cw){click(f,94,147);}else click(f,97,120);
            require(a.model().mode().equals(cw?"Calculate":"COMP"),"menu hit after rotate");
        }else{
            var f=a.physicalFace();var g=a.graphWorkbench();
            click(f,97,161);cap(a,"AC","x","x²");report(name+"-landscape",p,w,h,dpi,minPhysical(f));
            size(a,h,w);report(name+"-portrait",p,h,w,dpi,minPhysical(f));
            var plot=find(g,null,"Plot curve");require(plot!=null&&frac(plot)>.95,"plot control clipped after rotation");
            clickButton(plot);require(g.workspace().plotCount()==1,"graph draft lost / graph not plotted");
            size(a,w,h);require(g.workspace().plotCount()==1,"graph lost after return");
        }
        if(name.equals("fullhd-150")&&out!=null){size(a,h,w);shotIf(a,out,name+"-"+p+"-portrait",h,w,dpi);}
    }
    public static void main(String[] args)throws Exception{
        final Path out=args.length==0?null:Files.createDirectories(Path.of(args[0]));
        System.setProperty("arcmath.userDataDir",Files.createTempDirectory("arcmath-rotation-test").toString());
        SwingUtilities.invokeAndWait(()->{
            int[][] sizes={{764,379},{895,442},{1077,537},{1264,644},{1518,786},{1888,1002}};
            double[] scales={1.75,1.5,1.25,1.5,2.5,1};
            String[] names={"768p-175","768p-150","768p-125","fullhd-150","4k-250","fullhd-100"};
            for(int i=0;i<sizes.length;i++)for(var profile:StudioShell.PROFILES){
                try{scenario(names[i],sizes[i][0],sizes[i][1],scales[i],profile,out);pass++;System.out.println("PASS,"+names[i]+","+profile);}
                catch(Throwable t){fail++;System.out.println("FAIL,"+names[i]+","+profile+","+t);}
            }
        });
        System.out.println("ROTATION POINTER "+pass+"/"+(pass+fail));System.exit(fail==0?0:1);
    }
}
