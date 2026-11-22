package android.widget;
import android.content.*;
public class SeekBar extends android.view.View {
  public SeekBar(Context c){super(c);}private int max=100,value;private OnSeekBarChangeListener listener;
  public void setMax(int m){max=m;}public int getMax(){return max;}
  public void setProgress(int n){value=n;if(listener!=null)listener.onProgressChanged(this,n,false);}
  public int getProgress(){return value;}
  public void setOnSeekBarChangeListener(OnSeekBarChangeListener l){listener=l;}
  public interface OnSeekBarChangeListener {
    void onProgressChanged(SeekBar bar,int value,boolean fromUser);
    void onStartTrackingTouch(SeekBar bar);void onStopTrackingTouch(SeekBar bar);
  }
}
