import express from 'express';
const app=express(); app.use(express.json({limit:'32kb'}));
const PORT=process.env.PORT||3000;
const API_KEY=process.env.SERPAPI_API_KEY;
const MAX=10;
app.get('/health',(_req,res)=>res.json({ok:true,service:'HOKBENTOTO detector scanner',provider:'SerpApi Google Search'}));
function hostOf(raw){try{const u=new URL(raw); if(!['http:','https:'].includes(u.protocol))return ''; return u.hostname.toLowerCase().replace(/^www\./,'');}catch{return '';}}
function normalizeDomain(s){return String(s||'').trim().toLowerCase().replace(/^https?:\/\//,'').replace(/^www\./,'').split('/')[0].split(':')[0];}
function editDistance(a,b){const d=Array.from({length:a.length+1},(_,i)=>[i]); for(let j=1;j<=b.length;j++)d[0][j]=j; for(let i=1;i<=a.length;i++)for(let j=1;j<=b.length;j++)d[i][j]=Math.min(d[i-1][j]+1,d[i][j-1]+1,d[i-1][j-1]+(a[i-1]===b[j-1]?0:1)); return d[a.length][b.length];}
function classify(host,official){if(!host)return {verdict:'URL TIDAK VALID',reason:'URL hasil tidak valid'}; if(official.some(d=>host===d||host.endsWith('.'+d)))return {verdict:'DOMAIN RESMI',reason:'Domain cocok dengan daftar domain resmi'}; const labels=host.split('.'); const brand='hokbentoto'; const compact=labels.join(''); if(compact.includes(brand))return {verdict:'PERLU DITINJAU',reason:'Nama merek muncul pada domain yang tidak ada dalam daftar resmi'}; let best=99; for(const l of labels){if(l.length>=7)best=Math.min(best,editDistance(l,brand));} if(best<=2)return {verdict:'PERLU DITINJAU',reason:'Ada kemiripan ejaan domain dengan nama merek'}; return {verdict:'BELUM TERINDIKASI',reason:'Tidak ditemukan kemiripan sederhana; ini bukan jaminan situs aman'};}
app.post('/scan',async(req,res)=>{try{
 if(!API_KEY)return res.status(503).json({error:'Server belum memiliki SERPAPI_API_KEY.'});
 const query=String(req.body?.query||'HOKBENTOTO').slice(0,100); const limit=Math.min(MAX,Math.max(1,Number(req.body?.limit)||10));
 const official=(Array.isArray(req.body?.officialDomains)?req.body.officialDomains: String(req.body?.officialDomains||'').split(',')).map(normalizeDomain).filter(Boolean);
 if(!official.length)return res.status(400).json({error:'Masukkan minimal satu domain resmi.'});
 const u=new URL('https://serpapi.com/search.json'); u.searchParams.set('engine','google');u.searchParams.set('q',query);u.searchParams.set('num',String(limit));u.searchParams.set('api_key',API_KEY);u.searchParams.set('google_domain','google.com');u.searchParams.set('gl','id');u.searchParams.set('hl','id');
 const r=await fetch(u,{signal:AbortSignal.timeout(30000)}); const payload=await r.json(); if(!r.ok||payload.error)return res.status(502).json({error:payload.error||`Search provider HTTP ${r.status}`});
 const organic=Array.isArray(payload.organic_results)?payload.organic_results.slice(0,limit):[];
 const results=organic.map((x,i)=>{const url=String(x.link||'');const domain=hostOf(url);const c=classify(domain,official);return {rank:Number(x.position)||i+1,title:String(x.title||''),domain,url,finalUrl:url,verdict:c.verdict,reason:c.reason,snippet:String(x.snippet||'')};});
 res.json({query,provider:'Google Search via SerpApi',count:results.length,results,notice:'Automated heuristic only. PERLU DITINJAU is not a definitive phishing verdict. URL akhir currently mirrors the search-result URL; redirect resolution is not enabled in this safe initial build.'});
 }catch(e){res.status(500).json({error:e.message||'Internal scanner error'});}});
app.listen(PORT,()=>console.log(`Scanner API listening on ${PORT}`));
