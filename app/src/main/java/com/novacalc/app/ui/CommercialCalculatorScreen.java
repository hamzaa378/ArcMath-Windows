package com.novacalc.app.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.novacalc.app.math.CommercialCalculator;

/** Native Android screen for independent DJ-120D and MJ-12D top-level modes.
 * Approximate physical desk key arrangement; no scientific/Enhanced input paths.
 */
public final class CommercialCalculatorScreen extends LinearLayout {
    private final Activity activity;
    private final Runnable leave;
    private CommercialCalculator dj;
    private CommercialCalculator mj;
    private CommercialCalculator engine;
    private TextView modelTitle,indicator,lcd,activityLabel,tape;
    private int keyHeightDp=57;
    private LinearLayout keys;
    private boolean autoReviewRunning=false;
    // Physical DJ/MJ review arrows repeat while held, not just on each tap.
    private boolean heldReviewRunning=false;
    private int heldReviewDirection=0;
    private final Runnable heldReviewRunner=new Runnable(){@Override public void run(){
        if(!heldReviewRunning||!engine.canReview()){stopHeldReview();return;}
        int current=engine.reviewIndex();
        engine.reviewStep(heldReviewDirection);
        update();
        if(current==engine.reviewIndex()&&current>=0){stopHeldReview();return;}
        if(heldReviewRunning)postDelayed(this,120);
    }};
    private boolean tapeVisible=false;
    private int autoIndex=0;
    private final Runnable autoReviewRunner=new Runnable(){@Override public void run(){
        if(!autoReviewRunning)return;
        if(autoIndex>=engine.reviewableSteps().size()){autoReviewRunning=false;return;}
        if(autoIndex==0)engine.reviewFromFirst();
        else engine.reviewStep(1);
        autoIndex++;update();
        if(autoReviewRunning)postDelayed(this,500);
    }};
    public CommercialCalculatorScreen(Activity activity,CommercialCalculator.Model initial,Runnable leave){
        this(activity,initial,leave,new CommercialCalculator(CommercialCalculator.Model.DJ_120D),
                new CommercialCalculator(CommercialCalculator.Model.MJ_12D));
    }
    public CommercialCalculatorScreen(Activity activity,CommercialCalculator.Model initial,Runnable leave,
                                      CommercialCalculator djEngine,CommercialCalculator mjEngine){
        super(activity);this.activity=activity;this.leave=leave;
        dj=djEngine;mj=mjEngine;
        engine=initial==CommercialCalculator.Model.DJ_120D?dj:mj;
        setOrientation(VERTICAL);setBackgroundColor(Color.rgb(19,26,35));
        build();
    }
    public CommercialCalculator activeEngine(){return engine;}
    public void shutdown(){
        autoReviewRunning=false;removeCallbacks(autoReviewRunner);
        stopHeldReview();
    }
    private void stopHeldReview(){heldReviewRunning=false;removeCallbacks(heldReviewRunner);}
    private void beginHeldReview(int direction){
        shutdown();
        if(!engine.canReview())return;
        heldReviewDirection=direction;
        heldReviewRunning=true;
        engine.reviewStep(direction);
        update();
        postDelayed(heldReviewRunner,180);
    }
    private int dp(float n){return (int)(n*activity.getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String label,int size,int color){
        TextView v=new TextView(activity);v.setText(label);v.setTextColor(color);v.setTextSize(size);
        v.setPadding(dp(8),dp(6),dp(8),dp(6));return v;
    }
    private Button button(String label,int size,int background,final Runnable action){
        Button b=new FeedbackButton(activity);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(size);
        b.setTextColor(Color.WHITE);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(2),0,dp(2),0);
        b.setBackground(rounded(background,dp(9),Color.rgb(109,125,143)));
        b.setContentDescription(label);
        b.setOnClickListener(v->action.run());
        return b;
    }
    private GradientDrawable rounded(int fill,int radius,int border){
        GradientDrawable d=new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radius);
        d.setStroke(dp(1),border);
        return d;
    }
    /** Keep six real calculator columns aligned, but do not stretch the keys
     * across a tablet or landscape display.  Width is in Android dp. */
    static int fittedKeypadWidthDp(int screenPixels,float density){
        float safeDensity=density>0?density:1;
        int widthDp=screenPixels>0?(int)(screenPixels/safeDensity):360;
        return Math.min(480,Math.max(220,widthDp-20));
    }
    private int fittedKeypadHeightDp(){
        DisplayMetrics dm=activity.getResources().getDisplayMetrics();
        float density=dm.density>0?dm.density:1;
        int heightDp=dm.heightPixels>0?(int)(dm.heightPixels/density):750;
        return heightDp<630?49:(heightDp<750?54:59);
    }
    private void build(){
        removeAllViews();
        boolean djModel=engine.model()==CommercialCalculator.Model.DJ_120D;
        DisplayMetrics metrics=activity.getResources().getDisplayMetrics();
        int keypadDp=fittedKeypadWidthDp(metrics.widthPixels,metrics.density);
        // Two unmistakable model identities, one compact navigation row.
        LinearLayout header=new LinearLayout(activity);
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(10),dp(7),dp(10),dp(7));
        Button back=button("‹ Modes",13,Color.rgb(47,66,86),()->{shutdown();leave.run();});
        back.setContentDescription("Return to calculator mode selection");
        header.addView(back,new LayoutParams(dp(88),dp(44)));
        modelTitle=text(djModel?"DJ-120D":"MJ-12D",19,Color.WHITE);
        modelTitle.setTypeface(Typeface.DEFAULT_BOLD);
        modelTitle.setGravity(Gravity.CENTER);
        header.addView(modelTitle,new LayoutParams(0,dp(44),1));
        Button options=button("Options",13,Color.rgb(47,66,86),this::showOptions);
        options.setContentDescription("Commercial calculator options, history, display formats, and help");
        header.addView(options,new LayoutParams(dp(88),dp(44)));
        addView(header,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(58)));

        LinearLayout displayBox=new LinearLayout(activity);
        displayBox.setOrientation(VERTICAL);
        displayBox.setPadding(dp(9),dp(8),dp(9),dp(8));
        displayBox.setBackground(rounded(Color.rgb(38,48,58),dp(13),Color.rgb(79,99,111)));
        LinearLayout displayHost=new LinearLayout(activity);
        displayHost.setOrientation(HORIZONTAL);
        displayHost.setGravity(Gravity.CENTER_HORIZONTAL);
        displayHost.setPadding(0,dp(1),0,dp(6));
        displayHost.addView(displayBox,new LayoutParams(dp(keypadDp),ViewGroup.LayoutParams.WRAP_CONTENT));
        addView(displayHost,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView label=text("12 DIGITS     ·     150 STEPS CHECK",10,Color.rgb(198,210,218));
        label.setGravity(Gravity.CENTER);
        label.setPadding(0,0,0,dp(5));
        displayBox.addView(label,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(23)));
        indicator=text("",12,Color.rgb(39,62,48));
        indicator.setBackgroundColor(Color.rgb(207,227,208));
        indicator.setPadding(dp(9),dp(4),dp(9),0);
        indicator.setSingleLine(true);
        displayBox.addView(indicator,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(26)));
        lcd=text("0",36,Color.rgb(19,47,30));
        lcd.setTypeface(Typeface.MONOSPACE);
        lcd.setBackgroundColor(Color.rgb(207,227,208));
        lcd.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        lcd.setSingleLine(true);
        lcd.setHorizontallyScrolling(true);
        lcd.setPadding(dp(6),0,dp(9),dp(3));
        lcd.setContentDescription("12-digit commercial calculator display");
        displayBox.addView(lcd,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(70)));
        activityLabel=text("",11,Color.rgb(203,217,226));
        activityLabel.setPadding(dp(9),dp(3),dp(9),dp(3));
        LinearLayout statusHost=new LinearLayout(activity);
        statusHost.setOrientation(HORIZONTAL);
        statusHost.setGravity(Gravity.CENTER_HORIZONTAL);
        statusHost.addView(activityLabel,new LayoutParams(dp(keypadDp),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        addView(statusHost,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll=new ScrollView(activity);
        scroll.setFillViewport(false);
        LinearLayout content=new LinearLayout(activity);
        content.setOrientation(VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(0,dp(4),0,dp(14));
        TextView hint=text("▲ ▼ Review   ·   CORRECT Edit   ·   Hold DISP: formats",10,Color.rgb(165,187,204));
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(dp(4),dp(3),dp(4),dp(5));
        keyHeightDp=fittedKeypadHeightDp();
        content.addView(hint,new LayoutParams(dp(keypadDp),ViewGroup.LayoutParams.WRAP_CONTENT));
        keys=new LinearLayout(activity);
        keys.setOrientation(VERTICAL);
        keys.setPadding(dp(3),dp(4),dp(3),dp(4));
        keys.setBackground(rounded(Color.rgb(37,44,57),dp(12),Color.rgb(84,96,114)));
        content.addView(keys,new LayoutParams(dp(keypadDp),ViewGroup.LayoutParams.WRAP_CONTENT));
        tape=text("",12,Color.rgb(206,226,234));
        content.addView(tape,new LayoutParams(dp(keypadDp),ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.addView(content);
        addView(scroll,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1));
        rebuildKeys();update();
    }
    /** Visual geometry comes from the two actual six-column key layouts.
     * The tall + is ONE button spanning rows 5 and 6, never two overlays. */
    private void rebuildKeys(){
        keys.removeAllViews();
        boolean djModel=engine.model()==CommercialCalculator.Model.DJ_120D;
        CommercialKeypadLayout spec=CommercialKeypadLayout.forModel(engine.model());
        int gap=dp(1);
        int h=dp(keyHeightDp);
        int topH=dp(Math.max(45,keyHeightDp-5));
        for(int row=0;row<4;row++){
            LinearLayout line=new LinearLayout(activity);
            line.setOrientation(HORIZONTAL);
            for(int col=0;col<6;col++){
                String key=spec.keyAt(row,col);
                LayoutParams params=new LayoutParams(0,row==0?topH:h,1);
                params.setMargins(gap,gap,gap,gap);
                if(key==null){
                    View spacer=new View(activity);
                    line.addView(spacer,params);
                }else line.addView(keyButton(key),params);
            }
            keys.addView(line,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    (row==0?topH:h)+2*gap));
        }
        LinearLayout bottom=new LinearLayout(activity);
        bottom.setOrientation(HORIZONTAL);
        for(int col=0;col<6;col++){
            String first=spec.keyAt(4,col);
            if("+".equals(first)){
                LayoutParams tall=new LayoutParams(0,2*h+2*gap,1);
                tall.setMargins(gap,gap,gap,gap);
                bottom.addView(keyButton("+"),tall);
            }else{
                LinearLayout column=new LinearLayout(activity);
                column.setOrientation(VERTICAL);
                for(int row=4;row<6;row++){
                    String key=spec.keyAt(row,col);
                    LayoutParams params=new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,h);
                    params.setMargins(gap,gap,gap,gap);
                    if(key!=null)column.addView(keyButton(key),params);
                    else column.addView(new View(activity),params);
                }
                bottom.addView(column,new LayoutParams(0,2*(h+2*gap),1));
            }
        }
        keys.addView(bottom,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,2*(h+2*gap)));
    }
    private String description(String key){
        switch(key){
            case "AC":return "All clear. Clears the current calculation, not independent memory";
            case "C":return "Clear current entry";
            case "M+":return "Add to memory";
            case "M-":return "Subtract from memory";
            case "MRC":return "Recall memory; press twice to clear memory";
            case "GT":return "Grand total; press twice to clear grand total";
            case "MU":return "Markup and profit calculations";
            case "CORRECT":return "Correct the selected calculation step";
            case "AUTO REVIEW":return "Replay completed calculation steps automatically";
            case "GO TO":return "Jump to a review step. DJ-120D only";
            case "▶":return "Delete last input digit";
            case "DISP":return "Switch number grouping; hold after AC to configure formats";
            case "▲":case "▼":return "Review calculation steps; hold to scroll continuously";
            case "00":return "Enter two zeros";
            case "000":return "Enter three zeros";
            case "√":return "Square root";
            case "+/-":return "Change sign";
            default:return key;
        }
    }
    private Button keyButton(String key){
        boolean djModel=engine.model()==CommercialCalculator.Model.DJ_120D;
        boolean digit=key.matches("[0-9]+")||".".equals(key);
        boolean clear="AC".equals(key)||"C".equals(key);
        // Match the two control hierarchies: Review has a light AC cap and
        // a rose C cap; Compact has violet C/AC. Keys stay independent.
        int bg=clear?(djModel? ("AC".equals(key)?Color.rgb(216,218,222):Color.rgb(157,67,96)):
                Color.rgb(122,57,104)):
                "=".equals(key)?Color.rgb(62,67,77):
                digit?(djModel?Color.rgb(113,119,137):Color.rgb(91,96,106)):
                    Color.rgb(51,55,66);
        if("+".equals(key))bg=Color.rgb(51,56,66);
        if("DISP".equals(key))bg=djModel?Color.rgb(211,214,219):Color.rgb(140,134,145);
        String face="AUTO REVIEW".equals(key)?"AUTO\nREVIEW":
                "GO TO".equals(key)?"GO\nTO":key;
        int size=digit?21:
                "+".equals(key)||"-".equals(key)||"×".equals(key)||"÷".equals(key)||"=".equals(key)?21:
                "AUTO REVIEW".equals(key)?9:
                "CORRECT".equals(key)?10:
                "GO TO".equals(key)?11:
                "DISP".equals(key)||"MRC".equals(key)?12:15;
        Button btn=button(face,size,bg,()->press(key));
        if(digit)btn.setTextColor(Color.rgb(253,253,252));
        if(djModel&&("AC".equals(key)||"DISP".equals(key)))
            btn.setTextColor(Color.rgb(30,35,46));
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setContentDescription(description(key));
        if("DISP".equals(key))btn.setOnLongClickListener(v->{
            shutdown();engine.press("DISP HOLD");update();return true;
        });
        if("▲".equals(key)||"▼".equals(key)){
            final int direction="▲".equals(key)?-1:1;
            btn.setOnLongClickListener(v->{beginHeldReview(direction);return true;});
            btn.setOnTouchListener((v,event)->{
                if(event.getAction()==MotionEvent.ACTION_UP||event.getAction()==MotionEvent.ACTION_CANCEL)
                    stopHeldReview();
                return false;
            });
        }
        return btn;
    }
    private void showOptions(){
        final boolean djModel=engine.model()==CommercialCalculator.Model.DJ_120D;
        final String[] core=djModel?
                new String[]{"Display formats (DISP)","Rounding / decimal selectors",tapeVisible?"Hide calculation tape":"Show calculation tape",
                        "Key guide", "Rear memory clear…"}:
                new String[]{"Display formats (DISP)",tapeVisible?"Hide calculation tape":"Show calculation tape",
                        "Key guide", "Rear memory clear…"};
        final String[] items=java.util.Arrays.copyOf(core,core.length+2);
        items[core.length]="App touch vibration: "+(activity.getPreferences(0).getBoolean("haptic",true)?"On":"Off");
        items[core.length+1]="App key sound: "+(activity.getPreferences(0).getBoolean("keySound",false)?"On":"Off");
        new AlertDialog.Builder(activity)
                .setTitle(djModel?"DJ-120D options":"MJ-12D options")
                .setItems(items,(dialog,which)->{
                    if(which==core.length){
                        boolean enabled=!activity.getPreferences(0).getBoolean("haptic",true);
                        activity.getPreferences(0).edit().putBoolean("haptic",enabled).apply();
                        showOptions();return;
                    }
                    if(which==core.length+1){
                        boolean enabled=!activity.getPreferences(0).getBoolean("keySound",false);
                        activity.getPreferences(0).edit().putBoolean("keySound",enabled).apply();
                        showOptions();return;
                    }
                    if(which==0){chooseGrouping();return;}
                    if(djModel&&which==1){chooseRounding();return;}
                    int shifted=djModel?which-1:which;
                    if(shifted==1){tapeVisible=!tapeVisible;update();}
                    else if(shifted==2)showKeyGuide();
                    else if(shifted==3)confirmRearReset();
                })
                .setNegativeButton("Close",null).show();
    }
    private void showKeyGuide(){
        new AlertDialog.Builder(activity)
                .setTitle("Commercial calculator key guide")
                .setMessage("AC clears the current calculation; C clears the entry.\n\n"+
                        "▲ / ▼ review completed steps; hold an arrow to scroll. " +
                        "AUTO REVIEW replays the steps. CORRECT edits a selected step.\n\n"+
                        "M+ and M− update independent memory. MRC recalls memory, GT recalls grand total. " +
                        "MU performs markup calculations.\n\n"+
                        "DISP swaps number formats. After AC, hold DISP to configure them. " +
                        (engine.model()==CommercialCalculator.Model.DJ_120D?
                            "DJ-120D includes GO TO, triple zero, and rounding/decimal selectors.":
                            "MJ-12D has a smaller keypad without GO TO or triple zero.")+
                        "\n\nOn-screen History and Rear Reset are optional aids, not extra physical keys.")
                .setPositiveButton("OK",null).show();
    }
    private void press(String key){
        boolean wasReviewing=autoReviewRunning;
        shutdown();
        if(wasReviewing&&("AUTO REVIEW".equals(key)||"▲".equals(key)||"▼".equals(key))){update();return;}
        try{
            if("AUTO REVIEW".equals(key)){startAutoReview();return;}
            engine.press(key);
        }catch(RuntimeException ex){
            activityLabel.setText("Key unavailable: "+key);
        }
        update();
    }
    private void startAutoReview(){
        if(!engine.canReview())return;
        autoIndex=0;autoReviewRunning=true;postDelayed(autoReviewRunner,100);
    }
    private void confirmRearReset(){
        final String modelName=engine.model()==CommercialCalculator.Model.DJ_120D?"DJ-120D":"MJ-12D";
        new AlertDialog.Builder(activity).setTitle(modelName+" • rear memory clear")
                .setMessage("This is the on-screen equivalent of the recessed rear Memory Clear button, NOT the AC key. " +
                        "It erases this model's calculation steps, independent memory, grand total and display presets. " +
                        "The other calculator modes are unaffected.")
                .setPositiveButton("Clear this model",(dialog,which)->{
                    shutdown();engine.resetRearMemoryButton();tapeVisible=false;update();
                })
                .setNegativeButton("Cancel",null).show();
    }
    private void chooseGrouping(){
        new AlertDialog.Builder(activity).setTitle("Localized display presets")
                .setItems(new String[]{"Choose first (default) display format",
                        "Choose second (DISP alternate) format"},(d,index)->chooseDisplayPreset(index==1))
                .setNegativeButton("Cancel",null).show();
    }
    private void chooseDisplayPreset(boolean alternate){
        CommercialCalculator.Grouping[] values=CommercialCalculator.Grouping.values();
        String[] labels={"A • 1,234,567.89","B • 1.234.567,89","C • 1 234 567.89","Indian • 12,34,567.89"};
        new AlertDialog.Builder(activity).setTitle(alternate?"Second DISP format":"First DISP format")
                .setItems(labels,(d,index)->{
                    if(alternate)engine.setAlternateGrouping(values[index]);else engine.setGrouping(values[index]);
                    update();
                }).setNegativeButton("Cancel",null).show();
    }
    private void chooseRounding(){
        if(engine.model()!=CommercialCalculator.Model.DJ_120D){
            new AlertDialog.Builder(activity).setTitle("MJ-12D display")
                .setMessage("This model has no dedicated decimal/rounding selector. Use DISP to switch localized number displays.")
                .setPositiveButton("OK",null).show();return;
        }
        String[] choices={"F • Floating", "CUT • Truncate","UP • Round up","5/4 • Half up",
                "Decimals 4","Decimals 3","Decimals 2","Decimals 1","Decimals 0","ADD2 • Currency entry"};
        new AlertDialog.Builder(activity).setTitle("DJ-120D • rounding / decimal selector")
                .setItems(choices,(d,which)->{
                    if(which<4){engine.setRounding(new CommercialCalculator.Round[]{
                            CommercialCalculator.Round.F,CommercialCalculator.Round.CUT,
                            CommercialCalculator.Round.UP,CommercialCalculator.Round.NEAREST}[which]);}
                    else engine.setDecimals(which==9?-2:8-which);
                    update();
                }).setNegativeButton("Cancel",null).show();
    }
    private void update(){
        modelTitle.setText(engine.model()==CommercialCalculator.Model.DJ_120D?
                "DJ-120D":"MJ-12D");
        indicator.setText(engine.indicator());
        lcd.setText(engine.display());
        // Numeric entry remains right-aligned at a fixed LCD font size.
        // Long values use the platform's horizontal text scrolling.
        CommercialCalculator.Step active=engine.activeStep();
        String status=engine.isDisplaySetup()?"Select "+(engine.displaySetupSlot()==0?"first":"second")+
                " number format with ▲ / ▼, press DISP to save • C cancels":
                active!=null?"Review: "+active.toString():
                engine.error()?engine.errorMessage():
                engine.awaitingGoTo()?"Enter step number, then press GO TO again • C cancels":
                "Format: "+engine.grouping()+"   •   Memory: "+engine.memory().stripTrailingZeros().toPlainString()+
                "   •   GT: "+engine.grandTotal().stripTrailingZeros().toPlainString();
        activityLabel.setText(status);
        StringBuilder s=new StringBuilder();
        if(tapeVisible){
            s.append("REVIEW TAPE (first 150 steps)\n");
            int i=0;for(CommercialCalculator.Step step:engine.reviewableSteps()){
                s.append(String.format(java.util.Locale.US,"%03d  %s\n",++i,step));
            }
        }
        tape.setText(s.toString());
    }
}
