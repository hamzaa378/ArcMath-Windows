#!/usr/bin/env python3
"""Independent original-model correctness and intentional UI-only diff gate.
Unlike the old historical checker, v4.21.27 permits restored model-name text in
CommercialCalculatorScreen, while all protected math engines/key maps remain the
exact previously audited bytes. Internal IDs are unchanged to preserve saves.
"""
from pathlib import Path
import hashlib
ROOT=Path(__file__).resolve().parent.parent
expected={}
for row in (ROOT/'docs/V4219_PHYSICAL_MODE_HASHES.sha256').read_text(encoding='utf-8').splitlines():
    if row.strip():
        sha,rel=row.split('  ',1); expected[rel]=sha
commercial_ui='app/src/main/java/com/novacalc/app/ui/CommercialCalculatorScreen.java'
for rel,sha in expected.items():
    if rel==commercial_ui:continue
    actual=hashlib.sha256((ROOT/rel).read_bytes()).hexdigest()
    if actual!=sha:raise SystemExit('FAIL: protected physical engine/keymap changed: '+rel)
s=(ROOT/commercial_ui).read_text(encoding='utf-8')
# Roll back exactly the eight approved UI label substitutions, then exactly
# the previously approved v4.21.25 app-feedback patch; compare to immutable
# historical commercial screen hash. No key/action/engine change is allowed.
labels=[
    ('modelTitle=text(djModel?"DJ-120D":"MJ-12D"','modelTitle=text(djModel?"Business Review":"Business Compact"'),
    ('Jump to a review step. DJ-120D only','Jump to a review step. Business Review only'),
    ('djModel?"DJ-120D options":"MJ-12D options"','djModel?"Business Review options":"Business Compact options"'),
    ('DJ-120D includes GO TO','Business Review includes GO TO'),
    ('MJ-12D has a smaller keypad','Business Compact has a smaller keypad'),
    ('final String modelName=engine.model()==CommercialCalculator.Model.DJ_120D?"DJ-120D":"MJ-12D"',
     'final String modelName=engine.model()==CommercialCalculator.Model.DJ_120D?"Business Review":"Business Compact"'),
    ('"MJ-12D display"','"Business Compact display"'),
    ('"DJ-120D • rounding / decimal selector"','"Business Review • rounding / decimal selector"'),
    ('"DJ-120D":"MJ-12D");','"Business Review":"Business Compact");'),
]
for newer,older in labels:
    if s.count(newer)!=1:raise SystemExit('FAIL: expected model-label-only change missing/duplicated: '+newer)
    s=s.replace(newer,older,1)
changes=[
 ('Button b=new FeedbackButton(activity);','Button b=new Button(activity);'),
 ('final String[] core=djModel?', 'final String[] items=djModel?'),
 ('''        final String[] items=java.util.Arrays.copyOf(core,core.length+2);
        items[core.length]="App touch vibration: "+(activity.getPreferences(0).getBoolean("haptic",true)?"On":"Off");
        items[core.length+1]="App key sound: "+(activity.getPreferences(0).getBoolean("keySound",false)?"On":"Off");
''',''),
 ('''                    if(which==core.length){
                        boolean enabled=!activity.getPreferences(0).getBoolean("haptic",true);
                        activity.getPreferences(0).edit().putBoolean("haptic",enabled).apply();
                        showOptions();return;
                    }
                    if(which==core.length+1){
                        boolean enabled=!activity.getPreferences(0).getBoolean("keySound",false);
                        activity.getPreferences(0).edit().putBoolean("keySound",enabled).apply();
                        showOptions();return;
                    }
''','')]
for newer,older in changes:
    if s.count(newer)!=1:raise SystemExit('FAIL: commercial feedback patch changed: '+newer[:55])
    s=s.replace(newer,older,1)
if hashlib.sha256(s.encode('utf-8')).hexdigest()!=expected[commercial_ui]:
    raise SystemExit('FAIL: commercial screen has changes beyond approved feedback and model text')
main=(ROOT/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text(encoding='utf-8')
skin=(ROOT/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text(encoding='utf-8')
if 'if(!enhancedProfile || calculatorProfile!=CalculatorProfile.ENHANCED)return;' not in main:
    raise SystemExit('FAIL: Advanced-only boundary missing')
if 'esSetupSecondPage()' not in main or '"CMPLX".equals(mode)' not in main:
    raise SystemExit('FAIL: ES setup/result fix missing')
if not all(x in skin for x in ['fx-991ES • CLASSIC','fx-991CW • MENU','DJ-120D • REVIEW','MJ-12D • COMPACT']):
    raise SystemExit('FAIL: original model names not on chooser')
if (ROOT/'app/src/main/res/values/strings.xml').read_text(encoding='utf-8').count('ArcMath Studio')!=1:
    raise SystemExit('FAIL: public app label is inconsistent')
print('PASS: five protected physical engines/keymaps/source contracts unchanged')
print('PASS: commercial screen changes restricted to model-name text and approved app feedback')
print('PASS: Advanced feature isolation, restored ES setup, and canonical app branding')
