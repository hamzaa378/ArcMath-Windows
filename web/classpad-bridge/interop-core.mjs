/** ArcMath Web Companion: URL envelope inspector and native ArcMath graph transfer.
 * No third-party decoder code; no network; does not reproduce the Casio QR protocol.
 */
export function inspectCasioUrl(input) {
  if (typeof input !== 'string' || input.length < 16 || input.length > 8192 || /[\x00-\x1f\x7f]/.test(input))
    throw new Error('Invalid QR URL length or characters');
  let u;
  try { u = new URL(input.trim()); } catch { throw new Error('Malformed URL'); }
  if (!['http:', 'https:'].includes(u.protocol) || u.hostname.toLowerCase() !== 'wes.casio.com' ||
      u.username || u.password || u.port || u.hash)
    throw new Error('Only the exact official Casio URL host is accepted');
  if (!['/math/index.php', '/calc/index.php', '/ncal/index.php'].includes(u.pathname))
    throw new Error('Unsupported ClassWiz service path');
  if ([...u.searchParams.keys()].length !== 1 || !u.searchParams.has('q'))
    throw new Error('Expected a single q= parameter');
  const q = u.searchParams.get('q');
  if (!q || q.length > 7000 || /[\x00-\x1f\x7f]/.test(q))
    throw new Error('Invalid ClassWiz payload');
  const fields = {};
  const tokens = q.trim().split(/[+\s]+/);
  if (tokens.length > 24) throw new Error('Too many ClassWiz field tokens');
  for (const token of tokens) {
    if (!/^[A-Z]-[A-Z0-9-]{1,6500}$/.test(token)) throw new Error('Unrecognized ClassWiz field');
    const key = token[0];
    if (Object.hasOwn(fields, key)) throw new Error('Duplicate field');
    fields[key] = token.slice(2);
  }
  if (!Object.hasOwn(fields, 'I')) throw new Error('Missing I- model field');
  return {
    type: 'casio-url', validEnvelope: true, manufacturerPayloadVerified: false,
    url: u.href, path: u.pathname, fields,
    hasCommonFields: ['I', 'M', 'S'].every(x => Object.hasOwn(fields, x)),
    transport: u.protocol.slice(0, -1), chars: q.length,
  };
}

function crc32(bytes) {
  let crc = 0xffffffff;
  for (const b of bytes) {
    crc ^= b;
    for (let i = 0; i < 8; i++) crc = (crc >>> 1) ^ ((crc & 1) ? 0xedb88320 : 0);
  }
  return (crc ^ 0xffffffff) >>> 0;
}
export function inspectArcMathGraph(text) {
  if (typeof text !== 'string' || text.length > 390 || !text.startsWith('ARCMATH-GRAPH-1|'))
    throw new Error('Not an ArcMath Graph v1 payload');
  const parts = text.split('|');
  if (parts.length !== 4 || !['DEG', 'RAD', 'GRAD'].includes(parts[1]) || !/^[0-9A-F]{8}$/.test(parts[3]))
    throw new Error('Malformed ArcMath graph transfer');
  const source = parts.slice(0, 3).join('|');
  const actual = crc32(new TextEncoder().encode(source)).toString(16).toUpperCase().padStart(8, '0');
  if (actual !== parts[3]) throw new Error('ArcMath checksum mismatch');
  let formula;
  try { formula = decodeURIComponent(parts[2].replace(/\+/g, ' ')); } catch { throw new Error('Malformed expression encoding'); }
  if (!formula.trim() || formula.length > 190 || /[\x00-\x1f\x7f]/.test(formula))
    throw new Error('Invalid graph expression');
  return {type: 'arcmath-graph', version: 1, formula, angle: parts[1], checksum: actual};
}
export function inspectPayload(raw) {
  if (typeof raw !== 'string') throw new Error('QR must decode to text');
  const text = raw.trim();
  if (text.startsWith('ARCMATH-GRAPH-1|')) return inspectArcMathGraph(text);
  if (/^https?:\/\//i.test(text)) return inspectCasioUrl(text);
  throw new Error('Unsupported payload; capture raw QR text without changing it');
}
// Restrained local graph parser; no eval, external imports, or arbitrary functions.
// + - * / ^ parentheses, x pi e, and selected unary functions.
export function compileGraph(expression, angle='RAD') {
  if (typeof expression !== 'string' || expression.length > 190) throw new Error('Graph expression too long');
  let source = expression.trim().replace(/π/g, 'pi').replace(/×/g, '*').replace(/÷/g, '/').replace(/−/g,'-');
  if (source.startsWith('y=')) source = source.slice(2);
  let matches = source.match(/(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?|[a-zA-Z]+|[+*\-\/^(),]/g);
  if (!matches || matches.join('').replace(/\s/g,'') !== source.replace(/\s/g,''))
    throw new Error('Unsupported expression syntax');
  let at=0, depth=0;
  const peek=()=>matches[at];
  const take=()=>matches[at++];
  const functions={sin:Math.sin,cos:Math.cos,tan:Math.tan,asin:Math.asin,acos:Math.acos,atan:Math.atan,
    sqrt:Math.sqrt,abs:Math.abs,ln:Math.log,log:Math.log10,exp:Math.exp};
  function parse(min=0) {
    if (++depth>80) throw new Error('Expression is too deep');
    let token=take(), left;
    if(token === '('){left=parse();if(take()!==')')throw new Error('Missing closing bracket');}
    else if(token==='+'||token==='-'){const child=parse(4);left=(x)=>token==='-'?-child(x):child(x);}
    else if(token==='x'){left=(x)=>x;}
    else if(token==='pi'){left=()=>Math.PI;}
    else if(token==='e'){left=()=>Math.E;}
    else if(token in functions){
      if(take()!=='(')throw new Error('Function needs parentheses');
      const arg=parse();if(take()!==')')throw new Error('Unclosed function argument');
      left=(x)=>{const v=arg(x);const convert=['sin','cos','tan'].includes(token) ?
        (angle==='DEG'?Math.PI/180:angle==='GRAD'?Math.PI/200:1) : 1;
        const raw=functions[token](v*convert);return ['asin','acos','atan'].includes(token)?
          raw/(angle==='DEG'?Math.PI/180:angle==='GRAD'?Math.PI/200:1):raw;};
    } else if(token!==undefined && /^(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?$/.test(token)) {
      const n=Number(token);left=()=>n;
    } else throw new Error('Unexpected token: '+token);
    while(['+','-','*','/','^'].includes(peek()) && ({'+':1,'-':1,'*':2,'/':2,'^':4}[peek()])>=min){
      const op=take(), prec={'+':1,'-':1,'*':2,'/':2,'^':4}[op];
      const right=parse(op==='^'?prec:prec+1), prior=left;
      left=(x)=>{let a=prior(x),b=right(x);
        if(op==='+')return a+b;if(op==='-')return a-b;if(op==='*')return a*b;
        if(op==='/')return a/b;return Math.pow(a,b);};
    }
    depth--;return left;
  }
  const fn=parse();if(at!==matches.length)throw new Error('Unexpected trailing expression');
  return (x)=>{const y=fn(x);return Number.isFinite(y)?y:NaN;};
}
