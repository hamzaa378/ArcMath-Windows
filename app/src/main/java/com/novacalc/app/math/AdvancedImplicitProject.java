package com.novacalc.app.math;
import java.io.*;
import java.util.*;
import java.util.zip.CRC32;

/** Checksum-validated implicit-3D project. Stores inputs, not a stale triangle
 * raster: re-sampling uses the original AST on restore. */
public final class AdvancedImplicitProject {
  public final AdvancedImplicit3D mesh;
  public final double yaw,pitch,zoom;
  public AdvancedImplicitProject(AdvancedImplicit3D mesh,double yaw,double pitch,double zoom){
    if(mesh==null||!Double.isFinite(yaw)||Math.abs(yaw)>36000||!Double.isFinite(pitch)||Math.abs(pitch)>80||
       !Double.isFinite(zoom)||zoom<.3||zoom>4)throw new IllegalArgumentException("Invalid implicit project camera");
    this.mesh=mesh;this.yaw=yaw;this.pitch=pitch;this.zoom=zoom;
  }
  public String save(){try{
    ByteArrayOutputStream buffer=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(buffer);
    out.writeUTF("AIMP1");out.writeUTF(mesh.expression);out.writeDouble(mesh.level);
    for(double value:new double[]{mesh.x0,mesh.x1,mesh.y0,mesh.y1,mesh.z0,mesh.z1})out.writeDouble(value);
    out.writeInt(mesh.grid);out.writeUTF(mesh.angleUnit().name());
    Map<String,Complex> variables=mesh.variablesSnapshot();if(variables.size()>80)
      throw new IllegalArgumentException("Too many 3D variables");
    ArrayList<String> names=new ArrayList<>(variables.keySet());Collections.sort(names);out.writeInt(names.size());
    for(String name:names){Complex c=variables.get(name);
      if(name.length()>64||c==null||!c.finite()||name.equals("x")||name.equals("y")||name.equals("z"))
        throw new IllegalArgumentException("Invalid implicit-3D variable snapshot");
      out.writeUTF(name);out.writeDouble(c.re);out.writeDouble(c.im);
    }
    out.writeDouble(yaw);out.writeDouble(pitch);out.writeDouble(zoom);out.flush();
    byte[] bytes=buffer.toByteArray();CRC32 crc=new CRC32();crc.update(bytes);
    return "AIMP1:"+Long.toHexString(crc.getValue())+":"+Base64.getEncoder().encodeToString(bytes);
  }catch(IOException bad){throw new IllegalStateException(bad);}}
  public static AdvancedImplicitProject load(String data){
    if(data==null||data.length()>120000||!data.startsWith("AIMP1:"))
      throw new IllegalArgumentException("Unrecognized implicit project");
    try{
      String[] parts=data.split(":",3);if(parts.length!=3)throw new IllegalArgumentException("Incomplete implicit project");
      byte[] bytes=Base64.getDecoder().decode(parts[2]);CRC32 crc=new CRC32();crc.update(bytes);
      if(crc.getValue()!=Long.parseUnsignedLong(parts[1],16))throw new IllegalArgumentException("Implicit project checksum mismatch");
      DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
      if(!"AIMP1".equals(in.readUTF()))throw new IllegalArgumentException("Implicit project header");
      String expr=in.readUTF();double iso=in.readDouble();double x0=in.readDouble(),x1=in.readDouble(),
          y0=in.readDouble(),y1=in.readDouble(),z0=in.readDouble(),z1=in.readDouble();
      int grid=in.readInt();Expression.Angle angle=Expression.Angle.valueOf(in.readUTF());
      int count=in.readInt();if(count<0||count>80)throw new IllegalArgumentException("Invalid variable count");
      Map<String,Complex> vars=new HashMap<>();
      for(int k=0;k<count;k++){String key=in.readUTF();double re=in.readDouble(),im=in.readDouble();
        if(key.length()>64||!Double.isFinite(re)||!Double.isFinite(im)||key.equals("x")||key.equals("y")||key.equals("z")||
           vars.put(key,new Complex(re,im))!=null)throw new IllegalArgumentException("Invalid or duplicate 3D variable");}
      double yaw=in.readDouble(),pitch=in.readDouble(),zoom=in.readDouble();
      if(in.available()!=0)throw new IllegalArgumentException("Trailing implicit project data");
      AdvancedImplicit3D mesh=AdvancedImplicit3D.sample(expr,iso,x0,x1,y0,y1,z0,z1,grid,angle,vars);
      return new AdvancedImplicitProject(mesh,yaw,pitch,zoom);
    }catch(IOException|IllegalArgumentException bad){throw new IllegalArgumentException("Cannot load implicit project: "+bad.getMessage(),bad);}
  }
}
