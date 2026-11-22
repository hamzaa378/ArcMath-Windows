package com.novacalc.app.math;
import java.io.*;
import java.util.*;
import java.util.zip.CRC32;
/** Portable Advanced-only 3D scene state: expression, window, variables and camera.
 * Deserialize into a NEW scene; caller replaces active scene only on success. */
public final class AdvancedSurfaceProject {
    public final AdvancedSurface3D surface;
    public final double yaw,pitch,zoom;
    public final boolean altitudeColors;
    public final int probeRow,probeCol;
    public AdvancedSurfaceProject(AdvancedSurface3D s,double yaw,double pitch,double zoom,boolean colors,int row,int col){
        if(s==null)throw new IllegalArgumentException("3D surface required");
        if(!Double.isFinite(yaw)||!Double.isFinite(pitch)||!Double.isFinite(zoom)||yaw < -36000||yaw > 36000||
            pitch<8||pitch>82||zoom<.3||zoom>4)throw new IllegalArgumentException("Invalid 3D camera values");
        if((row==-1)!=(col==-1)||row>=s.size||col>=s.size||row< -1||col< -1)
            throw new IllegalArgumentException("Invalid selected 3D point");
        surface=s;this.yaw=yaw;this.pitch=pitch;this.zoom=zoom;altitudeColors=colors;probeRow=row;probeCol=col;
    }
    public String save(){try{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);
        out.writeUTF("AS3D1");out.writeUTF(surface.expression);
        out.writeDouble(surface.minX);out.writeDouble(surface.maxX);out.writeDouble(surface.minY);out.writeDouble(surface.maxY);
        out.writeInt(surface.size);out.writeUTF(surface.angleUnit().name());
        Map<String,Complex> memory=surface.variablesSnapshot();
        if(memory.size()>80)throw new IllegalArgumentException("Too many saved 3D variables");
        ArrayList<String> keys=new ArrayList<>(memory.keySet());Collections.sort(keys);out.writeInt(keys.size());
        for(String key:keys){Complex c=memory.get(key);if(c==null||!c.finite()||key.length()>64)
            throw new IllegalArgumentException("Invalid saved 3D variable");
            out.writeUTF(key);out.writeDouble(c.re);out.writeDouble(c.im);}
        out.writeDouble(yaw);out.writeDouble(pitch);out.writeDouble(zoom);out.writeBoolean(altitudeColors);
        out.writeInt(probeRow);out.writeInt(probeCol);out.flush();
        byte[] binary=bytes.toByteArray();CRC32 crc=new CRC32();crc.update(binary);
        return "AS3D1:"+Long.toHexString(crc.getValue())+":"+Base64.getEncoder().encodeToString(binary);
    }catch(IOException ex){throw new IllegalStateException(ex);}}
    public static AdvancedSurfaceProject load(String text){
        if(text==null||text.length()>100000||!text.startsWith("AS3D1:"))throw new IllegalArgumentException("Invalid 3D project format");
        try{
            String[] parts=text.split(":",3);if(parts.length!=3)throw new IllegalArgumentException("Truncated 3D project");
            byte[] bytes=Base64.getDecoder().decode(parts[2]);CRC32 crc=new CRC32();crc.update(bytes);
            if(crc.getValue()!=Long.parseUnsignedLong(parts[1],16))throw new IllegalArgumentException("3D project checksum mismatch");
            DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
            if(!"AS3D1".equals(in.readUTF()))throw new IllegalArgumentException("3D project version mismatch");
            String expr=in.readUTF();double x0=in.readDouble(),x1=in.readDouble(),y0=in.readDouble(),y1=in.readDouble();
            int grid=in.readInt();Expression.Angle unit=Expression.Angle.valueOf(in.readUTF());int count=in.readInt();
            if(count<0||count>80)throw new IllegalArgumentException("3D variable count invalid");
            HashMap<String,Complex> vars=new HashMap<>();for(int k=0;k<count;k++){
                String key=in.readUTF();double re=in.readDouble(),im=in.readDouble();
                if(key.length()>64||!Double.isFinite(re)||!Double.isFinite(im)||vars.put(key,new Complex(re,im))!=null)
                    throw new IllegalArgumentException("Invalid or duplicate 3D variable");
            }
            double yaw=in.readDouble(),pitch=in.readDouble(),zoom=in.readDouble();boolean colors=in.readBoolean();
            int row=in.readInt(),col=in.readInt();if(in.available()!=0)throw new IllegalArgumentException("Trailing 3D project data");
            AdvancedSurface3D surface=AdvancedSurface3D.sample(expr,x0,x1,y0,y1,grid,unit,vars);
            return new AdvancedSurfaceProject(surface,yaw,pitch,zoom,colors,row,col);
        }catch(IOException|IllegalArgumentException ex){throw new IllegalArgumentException("Cannot restore 3D project: "+ex.getMessage(),ex);}
    }
}
