#!/usr/bin/env python3
"""HF10 independent gates; historical diagnostics run separately and retain exit codes."""
import argparse, os, pathlib, subprocess, tempfile
ROOT = pathlib.Path(__file__).resolve().parent.parent
BASE = ROOT / 'desktop/build/classes'
MODEL = ['HF10ModelRegressionTest','HF10RenderedGeometryTest','StudioSkinTest','StudioHardwareUseTest','CommercialStateParityNormalized','DisplayAndArtworkAudit']
GUI = 'HF10NativeFidelityTest'
LEGACY = 'CrossProfileAndroidFlowTest'
def main():
    p=argparse.ArgumentParser(); p.add_argument('--jdk-home',default=os.environ.get('JAVA_HOME','')); p.add_argument('--gui',action='store_true'); p.add_argument('--legacy',action='store_true'); p.add_argument('--evidence-dir'); a=p.parse_args()
    if not (BASE/'com/novacalc/desktop/SwingLauncher.class').exists(): raise SystemExit('Build desktop first.')
    def tool(n): return str(pathlib.Path(a.jdk_home)/'bin'/(n+('.exe' if os.name=='nt' else ''))) if a.jdk_home else n
    names=[LEGACY] if a.legacy else MODEL+([GUI] if a.gui else [])
    with tempfile.TemporaryDirectory(prefix='hf10-tests-') as tmp:
        files=sorted((ROOT/'desktop/tests').glob('*.java'))
        subprocess.run([tool('javac'),'--release','17','-encoding','UTF-8','-cp',str(BASE),'-d',tmp,*map(str,files)],check=True,timeout=180)
        failures=[]
        for n in names:
            cmd=[tool('java'),'-Dfile.encoding=UTF-8',f'-Djava.awt.headless={str(n in MODEL).lower()}','-cp',os.pathsep.join([str(BASE),tmp]),'com.novacalc.desktop.'+n]
            if n==GUI and a.evidence_dir: cmd.append(str(pathlib.Path(a.evidence_dir).resolve()))
            try: subprocess.run(cmd,check=True,timeout=180)
            except (subprocess.CalledProcessError,subprocess.TimeoutExpired) as e: failures.append(n); print(f'FAIL {n}: {e}',flush=True)
        print(f'Programs passed: {len(names)-len(failures)}/{len(names)}',flush=True)
        if failures: raise SystemExit(1)
if __name__=='__main__': main()
