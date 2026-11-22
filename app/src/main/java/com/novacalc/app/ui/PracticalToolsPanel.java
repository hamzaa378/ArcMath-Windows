package com.novacalc.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.novacalc.app.math.PracticalMath;
import java.util.ArrayList;
import java.util.List;

/** Optional Android-native tools available ONLY inside ArcMath Advanced.
 * They never dispatch simulated key presses, overwrite Ans/GT/M, or modify
 * settings/history/graph workspaces. A physical calculator remains a physical
 * calculator when this sheet is closed. */
public final class PracticalToolsPanel {
    private final Activity activity;
    private final String profileName;
    private static final String[] CATEGORIES={
        "Shopping & bills", "Finance", "Travel & home", "Engineering"
    };
    private PracticalToolsPanel(Activity activity,String profile){
        this.activity=activity;this.profileName=profile;
    }
    public static void open(Activity activity,String profileName){
        if(activity==null)throw new IllegalArgumentException("Activity required");
        new PracticalToolsPanel(activity,profileName==null?"Calculator":profileName).showCategories();
    }
    private void showCategories(){
        new AlertDialog.Builder(activity)
            .setTitle(profileName+" • Practical tools")
            .setItems(CATEGORIES,(dialog,index)->showCategory(CATEGORIES[index]))
            .setNegativeButton("Close",null).show();
    }
    private void showCategory(String category){
        final List<PracticalMath.Tool> items=new ArrayList<>();
        for(PracticalMath.Tool tool:PracticalMath.Tool.values())
            if(category.equals(tool.category))items.add(tool);
        String[] names=new String[items.size()];
        for(int i=0;i<items.size();i++)names[i]=items.get(i).label;
        new AlertDialog.Builder(activity).setTitle("Practical • "+category)
            .setItems(names,(d,index)->{
                PracticalMath.Tool tool=items.get(index);
                if(tool==PracticalMath.Tool.CONVERT)showConversions();
                else showForm(tool,null);
            })
            .setNegativeButton("Back",(d,w)->showCategories()).show();
    }
    private void showConversions(){
        PracticalMath.Conversion[] variants=PracticalMath.Conversion.values();
        String[] labels=new String[variants.length];
        for(int i=0;i<variants.length;i++)labels[i]=variants[i].label;
        new AlertDialog.Builder(activity).setTitle("Choose conversion direction")
            .setItems(labels,(d,index)->showForm(PracticalMath.Tool.CONVERT,variants[index]))
            .setNegativeButton("Back",(d,w)->showCategory("Engineering")).show();
    }
    private int dp(int value){
        return (int)(value*activity.getResources().getDisplayMetrics().density+0.5f);
    }
    private void showForm(PracticalMath.Tool tool,PracticalMath.Conversion conversion){
        ScrollView scroll=new ScrollView(activity);
        LinearLayout box=new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18),dp(8),dp(18),dp(12));
        TextView description=new TextView(activity);
        description.setText("Enter values using the units shown. Monetary amounts use the same currency throughout. " +
            "These tools are exclusive to Advanced, not physical calculator functions.");
        description.setTextSize(13);
        box.addView(description);
        final EditText[] fields=new EditText[tool.fields.length];
        for(int i=0;i<fields.length;i++){
            TextView label=new TextView(activity);
            label.setText(tool.fields[i]);label.setTextSize(15);
            label.setPadding(0,dp(12),0,0);
            box.addView(label);
            EditText input=new EditText(activity);
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_NUMBER|
                InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED);
            input.setHint("Required");
            input.setContentDescription(tool.fields[i]);
            box.addView(input,new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
            fields[i]=input;
        }
        scroll.addView(box);
        final AlertDialog dialog=new AlertDialog.Builder(activity)
            .setTitle(conversion==null?tool.label:conversion.label)
            .setView(scroll)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Calculate",null).create();
        if(dialog==null)return; // Android stub tests do not instantiate dialogs
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v->{
                String[] inputValues=new String[fields.length];
                for(int i=0;i<fields.length;i++)inputValues[i]=fields[i].getText().toString();
                try{
                    PracticalMath.Result result=PracticalMath.calculate(tool,conversion,inputValues);
                    showResult(result,dialog);
                }catch(IllegalArgumentException err){
                    Toast.makeText(activity,err.getMessage(),Toast.LENGTH_LONG).show();
                }
            }));
        dialog.show();
    }
    private void showResult(PracticalMath.Result result,AlertDialog entry){
        // Keep the filled input form underneath. Edit returns to the original
        // values rather than forcing the user to re-enter every field.
        new AlertDialog.Builder(activity).setTitle(result.title+" • Result")
            .setMessage(result.display())
            .setPositiveButton("Copy result",(d,w)->{
                try{
                    ClipboardManager clip=(ClipboardManager)activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if(clip==null)throw new IllegalArgumentException("Clipboard unavailable");
                    clip.setPrimaryClip(ClipData.newPlainText("Practical result",result.title+"\n"+result.display()));
                    Toast.makeText(activity,"Result copied",Toast.LENGTH_SHORT).show();
                }catch(RuntimeException err){
                    Toast.makeText(activity,"Unable to copy result",Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Edit inputs",(d,w)->{})
            .setNeutralButton("All tools",(d,w)->{entry.dismiss();showCategories();})
            .show();
    }
}
