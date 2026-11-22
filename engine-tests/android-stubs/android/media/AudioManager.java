package android.media;
public class AudioManager {
 public static final int RINGER_MODE_SILENT=0,RINGER_MODE_VIBRATE=1,RINGER_MODE_NORMAL=2;
 private static int ringer=RINGER_MODE_NORMAL;
 public static int calls=0;
 public int getRingerMode(){return ringer;}
 public static void setRingerForTest(int r){ringer=r;}
 public void playSoundEffect(int effect){calls++;}
}
