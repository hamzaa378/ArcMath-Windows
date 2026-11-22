package android.content;
public class ClipboardManager {
    private ClipData clip;
    public void setPrimaryClip(ClipData data){clip=data;}
    public boolean hasPrimaryClip(){return clip!=null;}
    public ClipData getPrimaryClip(){return clip;}
}
