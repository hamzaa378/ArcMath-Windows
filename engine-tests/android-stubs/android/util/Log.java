package android.util;
public final class Log {
  private Log(){}
  public static int e(String tag,String message,Throwable error){
    System.err.println(tag+": "+message+" / "+(error==null?"":error.getClass().getSimpleName()));
    if(error!=null)error.printStackTrace(System.err); return 0;
  }
}
