import {inspectPayload,compileGraph} from './interop-core.mjs';
const byId=id=>document.getElementById(id);
const captures=[];let current=null,stream=null,scanTimer=null,lastScanned='';
const setStatus=(text,error=false)=>{const s=byId('status');s.textContent=text;s.className='status'+(error?' error':'');};
function displayInfo(object){
  const target=byId('inspection');target.replaceChildren();
  const dl=document.createElement('dl');
  const entries=object.type==='casio-url' ?
    [['Type','Captured Casio URL'],['Service route',object.path],['Recognized fields',Object.keys(object.fields).join(', ')],
     ['Conventional envelope',object.hasCommonFields?'Present':'Incomplete / unknown'],['Transport',object.transport.toUpperCase()],
     ['Payload integrity','NOT VERIFIED'],['ClassPad acceptance','NOT VERIFIED']] :
    [['Type','Native ArcMath graph'],['Function',object.formula],['Angle unit',object.angle],['CRC32 check','PASS'],
     ['Casio compatibility','Not a proprietary Casio payload']];
  for(const [k,v] of entries){const dt=document.createElement('dt'),dd=document.createElement('dd');dt.textContent=k;dd.textContent=v;dl.append(dt,dd);}
  target.append(dl);
}
function plotGraph(obj){
  const canvas=byId('graph'),ctx=canvas.getContext('2d');
  const W=canvas.width,H=canvas.height;ctx.clearRect(0,0,W,H);ctx.fillStyle='#f9fbfe';ctx.fillRect(0,0,W,H);
  if(obj.type!=='arcmath-graph') {byId('graphStatus').textContent='Only native ArcMath graph payloads can be previewed locally.';return;}
  try{
    const fn=compileGraph(obj.formula,obj.angle);
    const ox=W/2,oy=H/2,scaleX=W/20,scaleY=H/20;
    ctx.strokeStyle='#dce4ed';ctx.lineWidth=1;
    for(let i=-10;i<=10;i++){const X=ox+i*scaleX,Y=oy+i*scaleY;
      ctx.beginPath();ctx.moveTo(X,0);ctx.lineTo(X,H);ctx.stroke();ctx.beginPath();ctx.moveTo(0,Y);ctx.lineTo(W,Y);ctx.stroke();}
    ctx.strokeStyle='#718399';ctx.lineWidth=1.5;ctx.beginPath();ctx.moveTo(ox,0);ctx.lineTo(ox,H);ctx.moveTo(0,oy);ctx.lineTo(W,oy);ctx.stroke();
    ctx.strokeStyle='#1660b7';ctx.lineWidth=2.2;ctx.beginPath();let started=false;
    for(let px=0;px<=W;px++){const x=(px-ox)/scaleX,y=fn(x),py=oy-y*scaleY;
      if(!Number.isFinite(py)||Math.abs(py)>H*5){started=false;continue;}
      if(!started){ctx.moveTo(px,py);started=true;}else ctx.lineTo(px,py);
    }ctx.stroke();byId('graphStatus').textContent=`Preview: y = ${obj.formula} (${obj.angle}); x from -10 to +10.`;
  }catch(e){byId('graphStatus').textContent='Local preview unavailable for this expression: '+e.message;}
}
function inspect(){const raw=byId('payload').value;
  try{current=inspectPayload(raw);displayInfo(current);plotGraph(current);
    byId('official').disabled=current.type!=='casio-url';setStatus('Payload inspected. Proprietary mathematical decoding is not claimed.');}
  catch(e){current=null;byId('official').disabled=true;byId('inspection').textContent='Unsupported or invalid QR payload.';
    setStatus(e.message,true);plotGraph({type:'unknown'});}}
function updateCaptureList(){const list=byId('captures');list.replaceChildren();
  captures.forEach((item,i)=>{const li=document.createElement('li');li.textContent=`${i+1}. ${item.slice(0,160)}${item.length>160?'…':''}`;list.append(li);});}
function addCapture(){let raw=byId('payload').value.trim();if(!raw||raw.length>8192)return setStatus('Enter a valid QR text under 8193 characters first.',true);
  if(captures.length>=64)return setStatus('Capture ledger limit reached (64). Export first.',true);
  if(captures.includes(raw))return setStatus('Duplicate QR already captured.');
  captures.push(raw);updateCaptureList();setStatus(`Stored ${captures.length} raw QR capture(s) locally; no proprietary sequence reassembly attempted.`);}
function downloadJson(){const data={schema:'arcmath-interop-ledger/1',createdAt:new Date().toISOString(),inspection:current,captured:captures,
  disclaimer:'No proprietary payload or Casio authentication verified'};
  const blob=new Blob([JSON.stringify(data,null,2)],{type:'application/json'}),url=URL.createObjectURL(blob);
  const a=document.createElement('a');a.href=url;a.download='arcmath-classwiz-captures.json';a.click();URL.revokeObjectURL(url);}
async function startCamera(){if(!navigator.mediaDevices?.getUserMedia||!('BarcodeDetector' in window)){
  return setStatus('Camera QR decoding unsupported here. Use a QR scanner app and paste decoded text.',true);}
  try{stream=await navigator.mediaDevices.getUserMedia({video:{facingMode:{ideal:'environment'}},audio:false});
    const video=byId('camera');video.srcObject=stream;byId('cameraArea').hidden=false;byId('start').disabled=true;byId('stop').disabled=false;
    const detector=new BarcodeDetector({formats:['qr_code']});
    scanTimer=setInterval(async()=>{if(!stream||video.readyState<2)return;
      try{const results=await detector.detect(video);if(results.length&&results[0].rawValue!==lastScanned){lastScanned=results[0].rawValue;
        byId('payload').value=lastScanned;addCapture();inspect();}}catch{}},500);
  }catch(e){setStatus('Camera permission unavailable: '+e.message,true);stopCamera();}}
function stopCamera(){if(scanTimer)clearInterval(scanTimer);scanTimer=null;
  if(stream)stream.getTracks().forEach(t=>t.stop());stream=null;byId('cameraArea').hidden=true;
  byId('start').disabled=false;byId('stop').disabled=true;}
byId('inspect').addEventListener('click',inspect);
byId('add').addEventListener('click',addCapture);
byId('download').addEventListener('click',downloadJson);
byId('official').addEventListener('click',()=>{if(current?.type!=='casio-url')return;
  if(window.confirm('Open the captured official Casio URL? Your browser will send its payload to Casio.'))
    window.open(current.url,'_blank','noopener,noreferrer');});
byId('clear').addEventListener('click',()=>{captures.length=0;current=null;byId('payload').value='';
  byId('official').disabled=true;byId('inspection').textContent='No result yet.';updateCaptureList();plotGraph({type:'unknown'});setStatus('Capture ledger cleared.');});
byId('start').addEventListener('click',startCamera);byId('stop').addEventListener('click',stopCamera);
window.addEventListener('pagehide',stopCamera);
