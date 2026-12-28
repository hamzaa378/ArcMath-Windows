package com.novacalc.desktop;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** One project-authored calculator icon, shared by the packaged native
 * launchers, desktop menu and window/taskbar, not the generic Java icon. */
final class DesktopBranding {
    private DesktopBranding(){}
    static List<Image> icons(){
        try(InputStream input=DesktopBranding.class.getResourceAsStream("arcmathstudio.png")){
            if(input==null)return List.of();
            BufferedImage source=ImageIO.read(input);
            if(source==null)return List.of();
            List<Image> images=new ArrayList<>();
            for(int size:new int[]{16,24,32,48,64,128,256}){
                BufferedImage image=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
                Graphics2D g=image.createGraphics();
                try{g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(source,0,0,size,size,null);}
                finally{g.dispose();}
                images.add(image);
            }
            return List.copyOf(images);
        }catch(IOException invalid){return List.of();}
    }
}
