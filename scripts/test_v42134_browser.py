#!/usr/bin/env python3
"""Optional Chromium/Playwright smoke test. Requires playwright and Chromium.
Tests website UX, malicious URLs, capture/export, and ArcMath graph preview.
Does not test a real phone camera or official Casio ClassPad acceptance.
"""
from pathlib import Path
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from threading import Thread
from functools import partial
import json

root=Path(__file__).resolve().parent.parent
site=root/'web/classpad-bridge'
class Quiet(SimpleHTTPRequestHandler):
    def log_message(self,*args):pass
server=ThreadingHTTPServer(('127.0.0.1',0),partial(Quiet,directory=str(site)))
Thread(target=server.serve_forever,daemon=True).start()
try:
    from playwright.sync_api import sync_playwright
    with sync_playwright() as p:
        browser=p.chromium.launch(executable_path='/usr/bin/chromium',headless=True,args=['--no-sandbox'])
        context=browser.new_context(accept_downloads=True,viewport={'width':1280,'height':860})
        page=context.new_page()
        external=[]
        page.on('request',lambda req:external.append(req.url) if not req.url.startswith('http://127.0.0.1:') else None)
        page.goto('http://127.0.0.1:%s/'%server.server_port)
        assert page.title()=='ArcMath • ClassWiz Interoperability Lab'
        good='http://wes.casio.com/math/index.php?q=I-234F+U-000000000000+M-X100000000+S-05099'
        page.locator('#payload').fill(good)
        page.locator('#inspect').click()
        assert page.locator('#official').is_enabled()
        assert 'NOT VERIFIED' in page.locator('#inspection').inner_text()
        page.screenshot(path=str(root/'evidence/V42134_WEB_CASIO_URL_INSPECTION.png'))
        page.locator('#add').click()
        assert page.locator('#captures li').count()==1
        with page.expect_download() as event:page.locator('#download').click()
        data=json.loads(event.value.path().read_text(encoding='utf-8'))
        assert data['captured']==[good]
        page.locator('#payload').fill('https://wes.casio.com.attacker.example/math/index.php?q=I-234F')
        page.locator('#inspect').click()
        assert page.locator('#official').is_disabled()
        assert 'Only the exact official' in page.locator('#status').inner_text()
        graph='ARCMATH-GRAPH-1|RAD|sin%28x%29%2Bx%5E2|18578BF3'
        page.locator('#payload').fill(graph)
        page.locator('#inspect').click()
        assert 'CRC32 check' in page.locator('#inspection').inner_text()
        assert 'sin(x)+x^2' in page.locator('#graphStatus').inner_text()
        page.screenshot(path=str(root/'evidence/V42134_WEB_ARCMATH_GRAPH_PREVIEW.png'))
        page.locator('#clear').click()
        assert page.locator('#captures li').count()==0
        assert page.locator('#official').is_disabled()
        assert not external,external
        context.close();browser.close()
        print('PASS: v4.21.34 Chromium browser smoke: inspection, malicious host, evidence export, graph preview, clearing and no remote requests')
finally:
    server.shutdown();server.server_close()
