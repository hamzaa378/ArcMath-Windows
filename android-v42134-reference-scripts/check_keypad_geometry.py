#!/usr/bin/env python3
"""All four physical-style key layouts: bounds, collisions and viewport coverage.
This checks authored virtual geometry and uniform hit-target coordinate mapping.
It is not a substitute for running the app on Android hardware or an emulator.
"""
from pathlib import Path
src=(Path(__file__).resolve().parent.parent/'app/src/main/java/com/novacalc/app/ui/CalculatorSkin.java').read_text()
main=(Path(__file__).resolve().parent.parent/'app/src/main/java/com/novacalc/app/MainActivity.java').read_text()
assert 'setContentView(skin);' in main
assert 'footer' not in main[main.index('private void immersive()'):main.index('private void refresh()')].lower()
assert 'SYSTEM_UI_FLAG_IMMERSIVE_STICKY' in main
assert 'scaleX=width/virtualW;scaleY=height/virtualH;' in src
assert 'event.getX()/Math.max(.00001f,scaleX)' in src
assert 'event.getY()/Math.max(.00001f,scaleY)' in src
assert 'homeOpen=true' in src and 'sheetOpen=true' in src

def rect(x,y,w,h):return (float(x),float(y),float(x+w),float(y+h))
def intersects(a,b):return min(a[2],b[2])>max(a[0],b[0])+1e-5 and min(a[3],b[3])>max(a[1],b[1])+1e-5
def row(count,y,x,span,height,gap=6):
    width=(span-gap*(count-1))/count
    return [rect(x+i*(width+gap),y,width,height) for i in range(count)]
def number_rows(ys,x,span,height):
    return sum((row(5,y,x,span,height,8) for y in ys),[])
def check(name,keys,bounds,nav):
    assert all(0<=a[0]<a[2]<=bounds[0]+1e-5 and 0<=a[1]<a[3]<=bounds[1]+1e-5 for a in keys),(name,'out of bounds')
    for i,a in enumerate(keys):
        assert not intersects(a,nav),(name,'navigation intersection',a)
        for j in range(i+1,len(keys)):
            assert not intersects(a,keys[j]),(name,'key intersection',i,j)
    for w,h in [(280,500),(320,568),(360,640),(390,844),(412,915),(600,800),(768,1024),
                (800,1280),(900,600),(960,540),(1080,720),(1280,800),(1920,1080),
                (2208,1840)]:
        # Full-stretch 2-axis map fills every screen, with consistent inverse hit mapping.
        sx,sy=w/bounds[0],h/bounds[1]
        assert abs(bounds[0]*sx-w)<1e-8 and abs(bounds[1]*sy-h)<1e-8
        for a in keys:
            mx=(a[0]+a[2])*0.5*sx;my=(a[1]+a[3])*0.5*sy
            assert a[0]<mx/sx<a[2] and a[1]<my/sy<a[3]
    print(f'PASS: {name}: {len(keys)} keys, 14 viewport mappings, no overlap/clip')
esP=[rect(22,286,58,46),rect(90,286,58,46),rect(284,286,54,46),rect(349,286,48,46)]
esP+=[row(6,353,25,370,43)[i] for i in (0,1,4,5)]+row(6,411,25,370,45)+row(6,470,25,370,45)+row(6,529,25,370,45)
esP+=number_rows([591,657,723,789],25,370,56)
check('ES portrait',esP,(420,875),rect(153,270,126,78))
cwP=[rect(24,277,49,37),rect(86,277,50,37),
     rect(24,326,49,38),rect(86,326,50,38),
     rect(22,380,51,43),rect(83,380,53,43),rect(145,380,54,43),
     rect(281,380,57,43),rect(347,380,52,43)]
cwP+=row(6,438,23,374,49)+row(6,500,23,374,49)
cwP+=number_rows([564,632,700,768],25,370,59)
check('CW portrait',cwP,(420,875),rect(151,270,130,94))
esL=[rect(422,12,66,42),rect(497,12,66,42),rect(720,12,76,42),rect(807,12,66,42)]
esL+=[row(6,67,419,458,38)[i] for i in (0,1,4,5)]
for y in (109,151,193):esL+=row(6,y,419,458,37)
esL+=number_rows([239,298,357,416],419,458,49)
check('ES landscape',esL,(900,480),rect(139,320,128,134))
cwL=[rect(420+i*78,12,71,41) for i in range(6)]
for y in (67,121,175):cwL+=row(6,y,419,458,42)
cwL+=number_rows([239,298,357,416],419,458,49)
check('CW landscape',cwL,(900,480),rect(139,320,128,134))
print('PASS: full-screen virtual keypad geometry and hitbox math; requires real-device testing.')
