#!/usr/bin/env python3
"""Run independent desktop regression programs in fresh JVMs, without mobile SDKs."""
import argparse, os, pathlib, shutil, subprocess, sys
ROOT = pathlib.Path(__file__).resolve().parent.parent
BASE = ROOT / 'desktop/build/classes'
TEST = ROOT / 'desktop/build/hf8-tests'
TARGETS = [
    'HF6PhysicalCorrectionsTest', 'HF7DeepFunctionalityTest', 'HF8PhysicalWorkflowTest',
    'V423ScalarWorkflowTest', 'V4272WindowsMatrixVectorGridTest',
    'V4274InequalityBoundaryMathTest', 'V4278HardwareCoreTest',
    'V4273WindowsCoefficientParityTest', 'V4266AndroidTableStatisticsCatalogTest',
    'V4269WindowsTableStateParityTest', 'HF9KeyboardMenuTest', 'V4233WindowsMenuTest',
]
GUI = ['V4277CommercialScreenParityTest', 'V4276PhysicalInputParityTest', 'HF9NativeKeyboardOnlyTest']
def main():
    p=argparse.ArgumentParser(); p.add_argument('--jdk-home', default=os.environ.get('JAVA_HOME','')); p.add_argument('--gui',action='store_true'); p.add_argument('--compile-all',action='store_true'); p.add_argument('--legacy-cross-profile',action='store_true'); a=p.parse_args()
    def tool(name):
        return str(pathlib.Path(a.jdk_home)/'bin'/(name+('.exe' if os.name=='nt' else ''))) if a.jdk_home else name
    if not (BASE/'com/novacalc/desktop/SwingLauncher.class').is_file(): raise SystemExit('Build the desktop first using build_desktop.sh or build_desktop.ps1.')
    shutil.rmtree(TEST,ignore_errors=True); TEST.mkdir(parents=True)
    names=TARGETS+(GUI if a.gui else [])+(['CrossProfileAndroidFlowTest'] if a.legacy_cross_profile else [])
    files=sorted((ROOT/'desktop/tests').glob('*.java')) if a.compile_all else [ROOT/'desktop/tests'/f'{n}.java' for n in names]
    subprocess.run([tool('javac'),'--release','17','-encoding','UTF-8','-cp',str(BASE),'-d',str(TEST),*map(str,files)],check=True,timeout=180)
    failures=[]
    for n in names:
        try:
            subprocess.run([tool('java'),'-Dfile.encoding=UTF-8',f'-Djava.awt.headless={str(n not in GUI and n != "CrossProfileAndroidFlowTest").lower()}','-cp',os.pathsep.join(map(str,[BASE,TEST])),f'com.novacalc.desktop.{n}'],check=True,timeout=90)
        except (subprocess.CalledProcessError,subprocess.TimeoutExpired) as e:
            failures.append(n); print(f'FAIL: {n}: {e}',flush=True)
    print(f'Programs passed: {len(names)-len(failures)}/{len(names)}',flush=True)
    if failures: raise SystemExit('FAIL: '+', '.join(failures))
    if not a.legacy_cross_profile: print('KNOWN OPEN: CrossProfileAndroidFlowTest (legacy inequality and Vector menu assertions); not in targeted gate.')
    print('PASS: desktop targeted regression gate. Full physical hardware acceptance not established.')
if __name__=='__main__': main()
