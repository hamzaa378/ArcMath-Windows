package com.novacalc.desktop;
import java.awt.image.BufferedImage;
/** App icon must be present in the runnable JAR, not only the installer. */
public final class DesktopBrandingResourceAudit {
 public static void main(String[] args){
  var icons=DesktopBranding.icons();
  if(icons.size()!=7)throw new AssertionError("seven taskbar/window resolutions required");
  int[] sizes={16,24,32,48,64,128,256};
  for(int i=0;i<sizes.length;i++){
   BufferedImage image=(BufferedImage)icons.get(i);if(image.getWidth()!=sizes[i]||image.getHeight()!=sizes[i])throw new AssertionError("wrong icon size");
   if((image.getRGB(0,0)>>>24)!=0||(image.getRGB(sizes[i]/2,sizes[i]/2)>>>24)==0)throw new AssertionError("icon content/transparency");
  }
  System.out.println("PASS: desktop branding resource, seven icon resolutions");
 }
}
