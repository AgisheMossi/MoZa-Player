const $=s=>document.querySelector(s),$$=s=>[...document.querySelectorAll(s)];
const P={search:'<circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/>',sort:'<path d="M4 6h12M4 12h8M4 18h4M17 10v10m0 0l-3-3m3 3l3-3"/>',plus:'<path d="M12 5v14M5 12h14"/>',home:'<path d="M3 11l9-8 9 8v9a1 1 0 01-1 1h-5v-6H9v6H4a1 1 0 01-1-1z"/>',music:'<path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/>',video:'<rect x="3" y="5" width="18" height="14" rx="3"/><path d="M10 9l5 3-5 3z"/>',list:'<path d="M4 6h12M4 12h12M4 18h7M18 15v6M15 18h6"/>',gear:'<circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M5 5l2 2M17 17l2 2M19 5l-2 2M7 17l-2 2"/>',down:'<path d="M6 9l6 6 6-6"/>',heart:'<path d="M12 21s-8-5.2-8-11a4.5 4.5 0 018-2.8A4.5 4.5 0 0120 10c0 5.8-8 11-8 11z"/>',shuf:'<path d="M16 3h5v5M4 20L21 3M21 16v5h-5M15 15l6 6M4 4l5 5"/>',prev:'<path d="M6 5h2v14H6zM20 5v14L9 12z"/>',next:'<path d="M16 5h2v14h-2zM4 5l11 7L4 19z"/>',play:'<path d="M7 4l13 8-13 8z"/>',pause:'<path d="M6 4h4v16H6zM14 4h4v16h-4z"/>',rep:'<path d="M17 2l4 4-4 4M3 11V9a3 3 0 013-3h15M7 22l-4-4 4-4M21 13v2a3 3 0 01-3 3H3"/>',more:'<circle cx="12" cy="5" r="1.8"/><circle cx="12" cy="12" r="1.8"/><circle cx="12" cy="19" r="1.8"/>',back:'<path d="M15 5l-7 7 7 7"/>',fs:'<path d="M4 9V4h5M20 9V4h-5M4 15v5h5M20 15v5h-5"/>',rot:'<path d="M4 12a8 8 0 0113-6l3 3M20 4v5h-5M20 12a8 8 0 01-13 6l-3-3M4 20v-5h5"/>',eq:'<path d="M5 4v16M12 4v16M19 4v16"/><circle cx="5" cy="14" r="2"/><circle cx="12" cy="8" r="2"/><circle cx="19" cy="15" r="2"/>',moon:'<path d="M20 14A8 8 0 019.5 4a8 8 0 1010.5 10z"/>',folder:'<path d="M3 6a2 2 0 012-2h4l2 2h8a2 2 0 012 2v9a2 2 0 01-2 2H5a2 2 0 01-2-2z"/>',vol:'<path d="M4 9v6h4l5 4V5L8 9zM16 9a4 4 0 010 6"/>',close:'<path d="M5 5l14 14M19 5L5 19"/>',pip:'<rect x="3" y="5" width="18" height="14" rx="2"/><rect x="12" y="11" width="7" height="5" rx="1"/>',cc:'<rect x="3" y="5" width="18" height="14" rx="3"/><path d="M10 10a2.500 2.500 0 100 4M17 10a2.500 2.500 0 100 4"/>',lyr:'<path d="M4 6h16M4 11h10M4 16h16M4 21h8"/>',bell:'<path d="M6 16v-5a6 6 0 0112 0v5l2 2H4zM10 21h4"/>'};

const LOGOP='<rect width="100" height="100" style="fill:var(--b)"/><path d="M24 72V32l26 24 26-24v40" fill="none" stroke="#fff" stroke-width="9" stroke-linecap="round" stroke-linejoin="round"/>';
const LOGO=`<svg class="lg" viewBox="0 0 100 100">${LOGOP}</svg>`;
const LOGOURL=URL.createObjectURL(new Blob([`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><rect width="100" height="100" fill="#2f5be0"/><path d="M24 72V32l26 24 26-24v40" fill="none" stroke="#fff" stroke-width="9" stroke-linecap="round" stroke-linejoin="round"/></svg>`],{type:'image/svg+xml'}));
const F=['play','pause','prev','next','more'];
const svg=n=>`<svg class="${F.includes(n)?'f':''}" viewBox="0 0 24 24">${P[n]||''}</svg>`;

const LS={get:(k,d)=>{try{return JSON.parse(localStorage.getItem(k))??d}catch(e){return d}},set:(k,x)=>{try{localStorage.setItem(k,JSON.stringify(x))}catch(e){}}};
let S=Object.assign({accent:'#2f5be0',typ:{},clipMax:15,seen:0,news:true,skip:10,resume:true,bg:true,pre:'Normal',bands:[0,0,0,0,0],bass:0,echo:false},LS.get('mz_set',{}));
let favs=LS.get('mz_fav',[]),pls=LS.get('mz_pl',[]),hist=LS.get('mz_hist',[]),pos=LS.get('mz_pos',{}),cnt=LS.get('mz_cnt',{});
const save=()=>{LS.set('mz_set',S);LS.set('mz_fav',favs);LS.set('mz_pl',pls);LS.set('mz_hist',hist);LS.set('mz_cnt',cnt);LS.set('mz_pos',pos)};
let vsub='all',items=[],queue=[],cur=null,view='home',sub='titres',drill=null,sort={k:'name',asc:true},term='',shuffle=false,rep=0,shown=[],secs={},uid=0,sleepT=null,ctx=null,fl=[],bf=null,wet=null,nmcb=null,bri=1,lastSave=0,ht=null,rt=null;
const a=$('#a'),v=$('#v'),cm=()=>cur&&cur.kind==='video'?v:a;
const fmt=s=>isFinite(s)&&s>0?Math.floor(s/60)+':'+String(Math.floor(s%60)).padStart(2,'0'):'0:00';
const esc=s=>String(s).replace(/[&<>"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
const byId=id=>items.find(i=>i.id===id),byKey=k=>items.find(i=>i.key===k),isFav=i=>favs.includes(i.key);
const isClip=i=>{
 if(!i||i.kind!=='video')return false;
 const choice=S.typ[i.key];
 if(choice==='clip')return true;
 if(choice==='film')return false;
 const text=[i.title,i.base,i.folder].filter(Boolean).join(' ').toLowerCase();
 return /\bmv\b|music[ _-]?video|official[ _-]?(music[ _-]?)?video|clip[ _-]?(musical|officiel)?|lyric[ _-]?video|visualizer/i.test(text);
};
const toggleFav=i=>{favs=isFav(i)?favs.filter(k=>k!==i.key):[...favs,i.key];save()};
const toast=m=>{const t=$('#toast');t.textContent=m;t.classList.add('on');clearTimeout(rt);rt=setTimeout(()=>t.classList.remove('on'),2200)};

$('[data-i]')&&$$('[data-i]').forEach(e=>e.innerHTML=svg(e.dataset.i));

/* ---------- Bibliothèque Android automatique ---------- */
let nativePermissionAsked=false,nativeScanBusy=false;
function loadNativeLibrary(){
 if(!window.MoZaNative||nativeScanBusy)return;
 nativeScanBusy=true;
 try{
  const data=JSON.parse(window.MoZaNative.getMediaLibrary()||'{}');
  if(!data.success)throw new Error(data.error||'Lecture impossible');
  if(!data.authorizedAudio&&!data.authorizedVideo){nativeScanBusy=false;if(!nativePermissionAsked){nativePermissionAsked=true;window.MoZaNative.requestMediaAccess()}return}
  const previous=new Map(items.map(i=>[i.key,i]));
  const found=Array.isArray(data.items)?data.items:[];
  items=found.map(m=>{
   const key=m.key||m.uri||m.id,name=m.name||'Média sans nom',base=(m.title||name.replace(/\.[^.]+$/,'')).trim(),old=previous.get(key)||{};
   return Object.assign(old,{id:m.id||old.id||('native_'+key),key,kind:m.kind==='video'?'video':'audio',url:m.uri||m.key,title:base||'Sans titre',artist:m.artist&&m.artist!=='<unknown>'?m.artist:(m.kind==='video'?'Vidéo':'Artiste inconnu'),album:m.album&&m.album!=='<unknown>'?m.album:(m.kind==='video'?'Vidéos':'Singles'),folder:old.folder||'Appareil',date:(Number(m.dateAdded)||0)*1000,added:old.added||((Number(m.dateAdded)||0)*1000)||Date.now(),dur:(Number(m.duration)||0)/1000,base:name.replace(/\.[^.]+$/,'')});
  });
  if(cur){const refreshed=items.find(i=>i.key===cur.key);if(refreshed)cur=refreshed}
  nativeScanBusy=false;render();if(cur)info();
  if(!found.length)toast('Aucun média trouvé sur cet appareil');else toast(found.length+' média'+(found.length>1?'s':'')+' détecté'+(found.length>1?'s':''));
 }catch(e){nativeScanBusy=false;console.error('MoZa bibliothèque Android:',e);toast('Impossible de lire les médias Android')}
}
window.addEventListener('mozaMediaPermission',e=>{const p=e.detail||{};if(p.audio||p.video)loadNativeLibrary()});
document.addEventListener('visibilitychange',()=>{if(!document.hidden)setTimeout(loadNativeLibrary,250)});
/* ---------- Tags ID3 et pochettes ---------- */
async function readTags(f,it){try{if(it.kind!=='audio')return;
  const h=new Uint8Array(await f.slice(0,10).arrayBuffer());if(h[0]!==73||h[1]!==68||h[2]!==51||h[3]<3)return;
  const ver=h[3],sz=(h[6]<<21)|(h[7]<<14)|(h[8]<<7)|h[9],d=new Uint8Array(await f.slice(10,10+Math.min(sz,4e6)).arrayBuffer());
  const dec=(b,e)=>b.length?new TextDecoder(e===1?'utf-16':e===2?'utf-16be':e===3?'utf-8':'iso-8859-1').decode(b).replace(/\0+$/,'').replace(/^\uFEFF/,''):'',tx=b=>dec(b.slice(1),b[0]);
  let p=0;while(p+10<d.length){const id=String.fromCharCode(d[p],d[p+1],d[p+2],d[p+3]);if(!/^[A-Z0-9]{4}$/.test(id))break;
    const fs=ver===4?((d[p+4]<<21)|(d[p+5]<<14)|(d[p+6]<<7)|d[p+7]):(d[p+4]*16777216+(d[p+5]<<16)+(d[p+6]<<8)+d[p+7]),b=d.slice(p+10,p+10+fs);p+=10+fs;
    if(id==='TIT2'){const t=tx(b);if(t)it.title=t}else if(id==='TPE1'){const t=tx(b);if(t)it.artist=t}else if(id==='TALB'){const t=tx(b);if(t)it.album=t}
    else if(id==='APIC'&&!it.cover){const e=b[0];let i=1;while(b[i])i++;const mime=dec(b.slice(1,i),0);i+=2;
      if(e===1||e===2){while(i<b.length&&!(b[i]===0&&b[i+1]===0))i+=2;i+=2}else{while(b[i])i++;i++}
      if(b.length-i>100)it.cover=URL.createObjectURL(new Blob([b.slice(i)],{type:mime.includes('/')?mime:'image/jpeg'}))}}
}catch(e){}}

/* ---------- Affichage ---------- */
function filt(l,nos){let r=l;if(term){const t=term.toLowerCase();r=r.filter(i=>(i.title+i.artist+i.album).toLowerCase().includes(t))}
  if(nos)return r;const k=sort.k,d=sort.asc?1:-1;return r.slice().sort((x,y)=>k==='date'?(x.date-y.date)*d:k==='dur'?(x.dur-y.dur)*d:k==='artist'?x.artist.localeCompare(y.artist)*d:x.title.localeCompare(y.title)*d)}
const rowH=(i,s)=>`<div class="row${cur===i?' cur':''}" data-id="${i.id}"${s?` data-s="${s}"`:''}><div class="th">${i.cover?`<img src="${i.cover}" alt="">`:i.kind==='video'?svg('video'):LOGO}</div><div class="tx"><div class="t">${esc(i.title)}</div><div class="s"><span class="tag">${i.kind==='video'?(isClip(i)?'MV':'FILM'):'MP3'}</span><span>${esc(i.kind==='video'&&pos[i.key]>5?'Reprendre à '+fmt(pos[i.key]):i.artist)}${i.dur?' – '+fmt(i.dur):''}</span></div></div><button class="ico mo" data-a="menu" data-v="${i.id}" aria-label="Options">${svg('more')}</button></div>`;
const grp=(at,ic,n,sT)=>`<div class="grp" ${at}><div class="th">${svg(ic)}</div><div class="tx"><div class="t">${esc(n)}</div><div class="s">${sT}</div></div></div>`;
function render(){
  bell();const M=$('#main'),st=M.scrollTop;$$('#nav button').forEach(b=>b.classList.toggle('on',b.dataset.v===view));
  const aud=items.filter(i=>i.kind==='audio'||isClip(i)),songs=items.filter(i=>i.kind==='audio'),vids=items.filter(i=>i.kind==='video');let h='',t=null;shown=[];secs={};
  const empty=m=>`<div class="empty">${m}</div>`;
  const list=(l,nos)=>(shown=filt(l,nos)).length?shown.map(i=>rowH(i)).join(''):'<div class="empty">Aucun résultat.</div>';
  const sec=(n,l,k)=>{if(!l.length)return'';secs[k]=l;return`<h2>${n}</h2>`+l.map(i=>rowH(i,k)).join('')};
  if(view==='home'){
    const rec=items.slice().sort((x,y)=>y.added-x.added).slice(0,6),hs=hist.map(byKey).filter(Boolean).slice(0,6),fv=items.filter(isFav).slice(0,6);
    h=`<div class="hero"><div><b>${songs.length}</b>chansons</div><div><b>${vids.length}</b>vidéos</div><div><b>${pls.length}</b>playlists</div></div>`+(items.length?sec('Ajoutés récemment',rec,'r')+sec('Lus récemment',hs,'h')+sec('Favoris',fv,'f'):empty('Votre bibliothèque est vide.<br>Autorisez les médias pour détecter automatiquement les fichiers.'));
  }else if(view==='music'){
    if(drill){t=drill.n;h=list(aud.filter(i=>i[drill.f]===drill.n))}
    else{h=`<div class="chips">${[['titres','Titres'],['album','Albums'],['artist','Artistes'],['folder','Dossiers']].map(([k,l])=>`<button data-sub="${k}" class="${sub===k?'on':''}">${l}</button>`).join('')}</div>`;
      if(!aud.length)h+=empty('Aucune chanson détectée sur cet appareil.');else if(sub==='titres')h+=list(aud);
      else{const g={};aud.forEach(i=>g[i[sub]]=(g[i[sub]]||0)+1);h+=Object.keys(g).filter(n=>!term||n.toLowerCase().includes(term.toLowerCase())).sort().map(n=>grp(`data-f="${sub}" data-n="${esc(n)}"`,sub==='folder'?'folder':'music',n,g[n]+' titre'+(g[n]>1?'s':''))).join('')}}
  }else if(view==='video'){h=`<div class="chips">${[['all','Tous'],['clip','Clips'],['film','Films']].map(([k,l])=>`<button data-vsub="${k}" class="${vsub===k?'on':''}">${l}</button>`).join('')}</div>`+(vids.length?list(vids.filter(i=>vsub==='all'||(vsub==='clip')===isClip(i))):empty('Aucune vidéo détectée sur cet appareil.'))}
  else if(view==='pl'){
    if(!drill){h=grp('data-sp="hist"','rep','Historique de lecture',hist.length+' titres')+grp('data-sp="fav"','heart','Favoris',favs.length+' titres')+grp('data-sp="top"','music','Les plus écoutés',Object.keys(cnt).length+' titres')+pls.map(p=>grp(`data-p="${p.id}"`,'list',p.name,p.keys.length+' titres')).join('')+'<button class="btn" data-a="newpl">Nouvelle playlist</button><button class="chip" style="display:block;margin:12px auto 0" data-a="impl">Importer une playlist</button>'}
    else{const p=pls.find(x=>x.id===drill.pl),sp=drill.sp,src=sp==='hist'?hist.map(byKey).filter(Boolean):sp==='fav'?items.filter(isFav):sp==='top'?items.filter(i=>cnt[i.key]).sort((x,y)=>cnt[y.key]-cnt[x.key]):p?p.keys.map(byKey).filter(Boolean):[];
      t=sp==='hist'?'Historique':sp==='fav'?'Favoris':sp==='top'?'Les plus écoutés':p?p.name:'Playlist';
      h=`<div class="chips"><button data-a="playall">Tout lire</button>${p?'<button data-a="renpl">Renommer</button><button data-a="expl">Partager</button><button data-a="delpl">Supprimer</button>':sp==='hist'?'<button data-a="clearh">Effacer</button>':''}</div>`+list(src,sp==='hist'||sp==='top')}
  }else{
    const folds=[...new Set(items.map(i=>i.folder))],tg=k=>`<button class="tg ${S[k]?'on':''}" data-a="tg" data-v="${k}" aria-label="Activer"></button>`;
    h=`<div class="set"><h3>Thème</h3><div class="srow"><span>Noir charbon et bleu royal</span><i class="sw"></i></div><div class="srow"><span>Couleur d'accent</span><div class="dots">${['#2f5be0','#7a4be0','#1fa96b','#e0443a','#e08a1f'].map(c=>`<button style="background:${c}" class="${S.accent===c?'on':''}" data-a="acc" data-v="${c}" aria-label="Couleur"></button>`).join('')}</div></div>
<h3>Dossiers analysés</h3>${folds.map(f=>`<div class="srow"><span>${esc(f)}</span><button class="ico" data-a="rmfold" data-v="${esc(f)}" aria-label="Retirer">${svg('close')}</button></div>`).join('')||'<div class="srow"><small>Aucun dossier</small></div>'}
<h3>Autorisations</h3><div class="srow"><span>Accès aux fichiers<br><small>Détection automatique des fichiers audio et vidéo de l'appareil</small></span></div><div class="srow"><span>Notifications</span><button class="chip" data-a="notif">Autoriser</button></div>
<h3>Lecteur</h3><div class="srow"><span>Saut avant et arrière</span><button class="chip" data-a="skip">${S.skip} s</button></div><div class="srow"><span>Reprise de lecture</span>${tg('resume')}</div><div class="srow"><span>Lecture en arrière-plan</span>${tg('bg')}</div><div class="srow"><span>Égaliseur et effets</span><button class="chip" data-a="eq">Ouvrir</button></div><div class="srow"><span>Minuteur de sommeil</span><button class="chip" data-a="timer">Régler</button></div><div class="srow"><span>Durée maximale d'un clip<br><small>Au-delà, une vidéo est un film</small></span><button class="chip" data-a="clipmax">${S.clipMax} min</button></div><div class="srow"><span>Notifications des nouveautés</span>${tg('news')}</div><div class="srow"><span>Historique de lecture</span><button class="chip" data-a="clearh">Effacer</button></div>
<h3>À propos</h3><div class="srow"><span>MoZa Player 1.3<br><small>Lecteur de chansons et de vidéos</small></span></div></div>`}
  if(t){
  $('#ht').textContent=t;
  $('#ht').removeAttribute('style');
}else if(view==='home'){
  $('#ht').innerHTML='<img src="file:///android_res/drawable/player.jpg" alt="" style="width:36px;height:36px;object-fit:contain;border-radius:9px;flex:none"><span>Mo<b>Za</b> Player</span>';
  $('#ht').style.cssText='display:flex;align-items:center;gap:9px;min-width:0';
}else{
  $('#ht').innerHTML=({music:'Musique',video:'Vidéos',pl:'Playlists',set:'Réglages'})[view];
  $('#ht').removeAttribute('style');
}
  $('#hb').style.display=drill?'inline-flex':'none';$('#sbtn').style.visibility=$('#sortb').style.visibility=(view==='home'||view==='set')?'hidden':'visible';
  M.innerHTML=h;M.scrollTop=st}

/* ---------- Lecture ---------- */
function info(){if(!cur)return;lyr();const im=cur.cover?`<img src="${cur.cover}" alt="">`:null;$('#mth').innerHTML=im||LOGO;$('.art div').innerHTML=im||LOGO;$('#mt').textContent=$('#ft').textContent=cur.title;$('#ms').textContent=$('#fs').textContent=cur.artist+(cur.album!=='Singles'?' – '+cur.album:'');$('#ffav').classList.toggle('on',isFav(cur))}
function sync(){const p=cm().paused;$$('.pi').forEach(e=>e.innerHTML=svg(p?'play':'pause'));if('mediaSession' in navigator)navigator.mediaSession.playbackState=p?'paused':'playing'}
function play(id,list){const i=typeof id==='string'?byId(id):id;if(!i)return;
  if(list)queue=list.filter(x=>x.kind===i.kind).map(x=>x.id);if(!queue.includes(i.id))queue=[i.id];
  cur=i;cnt[i.key]=(cnt[i.key]||0)+1;hist=[i.key,...hist.filter(k=>k!==i.key)].slice(0,50);save();
  if(i.kind==='video'){a.pause();openVid(i)}else{initAudio();v.pause();a.src=i.url;a.play().catch(()=>{})}
  info();setMS(i);render();sync()}
function step(d,auto){if(!cur||!queue.length)return;let n;
  if(shuffle&&d>0)n=queue[Math.floor(Math.random()*queue.length)];
  else{const p=queue.indexOf(cur.id)+d;if(auto&&rep===0&&p>=queue.length)return;n=queue[(p+queue.length)%queue.length]}play(n)}
const prev=()=>{if(!cur)return;if(cm().currentTime>3)cm().currentTime=0;else step(-1)};
const seek=s=>{if(cur)cm().currentTime=Math.max(0,cm().currentTime+s)};
function setMS(i){if(!('mediaSession' in navigator))return;try{navigator.mediaSession.metadata=new MediaMetadata({title:i.title,artist:i.artist,album:i.album,artwork:[{src:i.cover||LOGOURL,sizes:'512x512'}]});
  const h={play:()=>cm().play(),pause:()=>cm().pause(),previoustrack:prev,nexttrack:()=>step(1),seekbackward:()=>seek(-S.skip),seekforward:()=>seek(S.skip)};
  for(const k in h)try{navigator.mediaSession.setActionHandler(k,h[k])}catch(e){}}catch(e){}}
[a,v].forEach(m=>{
  m.onplay=m.onpause=()=>{if(m===cm())sync()};
  m.ontimeupdate=()=>{if(m!==cm())return;const p=m.duration?m.currentTime/m.duration:0;$('#fill').style.width=p*100+'%';
    if(m===a){lyr();$('#fr').value=p*1000;$('#fc').textContent=fmt(m.currentTime);$('#fd').textContent=fmt(m.duration)}
    else{$('#vr').value=p*1000;$('#vc').textContent=fmt(m.currentTime);$('#vd').textContent=fmt(m.duration);if(Date.now()-lastSave>2000){pos[cur.key]=m.currentTime;lastSave=Date.now();LS.set('mz_pos',pos)}}};
  m.onended=()=>{if(m===v&&cur){delete pos[cur.key];save()}if(rep===2){m.currentTime=0;m.play()}else step(1,true)}});
$('#pp').onclick=$('#fpp').onclick=$('#vpp').onclick=()=>{if(!cur){if(shown.length)play(shown[0],shown);else if(items.length)play(items[0],items);return}const m=cm();m.paused?m.play():m.pause()};
$('#fnext').onclick=()=>step(1);$('#fprev').onclick=prev;
$('#fshuf').onclick=()=>{shuffle=!shuffle;$('#fshuf').classList.toggle('on',shuffle)};
$('#frep').onclick=()=>{rep=(rep+1)%3;$('#frep').dataset.r=rep;$('#frep').classList.toggle('on',rep>0)};
$('#fr').oninput=e=>{if(cur&&a.duration)a.currentTime=e.target.value/1000*a.duration};
$('#fvol').oninput=e=>{a.volume=v.volume=e.target.value/100};
const open=()=>{if(!cur)return;cur.kind==='video'?$('#vid').classList.add('on'):$('#full').classList.add('on')};
$('#mtx').onclick=$('#mth').onclick=open;$('#fclose').onclick=()=>$('#full').classList.remove('on');
document.addEventListener('visibilitychange',()=>{if(document.hidden&&!S.bg){a.pause();v.pause()}});

/* ---------- Lecteur vidéo ---------- */
function showUI(){const d=$('#vid');d.classList.remove('hide');clearTimeout(ht);ht=setTimeout(()=>{if(!v.paused)d.classList.add('hide')},3000)}
function openVid(i){v.querySelectorAll('track').forEach(x=>x.remove());v.src=i.url;v.playbackRate=1;$('#vsp').textContent='1×';$('#vt').textContent=i.title;$('#vid').classList.add('on');
  const p=pos[i.key];v.onloadedmetadata=()=>{if(S.resume&&p>5&&p<v.duration-10){v.currentTime=p;toast('Reprise à '+fmt(p))}v.play().catch(()=>{})};
  try{$('#vid').requestFullscreen().then(()=>screen.orientation.lock('landscape').catch(()=>{})).catch(()=>{})}catch(e){}
  $('#vr1').textContent='-'+S.skip;$('#vf1').textContent='+'+S.skip;showUI()}
function closeVid(){if(cur&&cur.kind==='video'){pos[cur.key]=v.currentTime;save()}v.pause();$('#vid').classList.remove('on');try{document.fullscreenElement&&document.exitFullscreen();screen.orientation.unlock()}catch(e){}render()}
$('#vback').onclick=closeVid;
$('#vrew').onclick=()=>{seek(-S.skip);showUI()};$('#vfwd').onclick=()=>{seek(S.skip);showUI()};
$('#vr').oninput=e=>{if(v.duration)v.currentTime=e.target.value/1000*v.duration;showUI()};
$('#vsp').onclick=()=>{const L=[1,1.25,1.5,2,.75];v.playbackRate=L[(L.indexOf(v.playbackRate)+1)%L.length];$('#vsp').textContent=v.playbackRate+'×'};
$('#vfs').onclick=()=>{try{document.fullscreenElement?document.exitFullscreen():$('#vid').requestFullscreen()}catch(e){}};
$('#vrot').onclick=()=>{try{screen.orientation.lock(screen.orientation.type.startsWith('landscape')?'portrait':'landscape').catch(()=>toast('Rotation non disponible'))}catch(e){toast('Rotation non disponible')}};
$('#vpip').onclick=()=>{try{(document.pictureInPictureElement?document.exitPictureInPicture():v.requestPictureInPicture()).catch(()=>hud('Mode flottant indisponible'))}catch(e){hud('Mode flottant indisponible')}};
$('#vcc').onclick=()=>{const t=v.textTracks[0];if(t){t.mode=t.mode==='showing'?'hidden':'showing';hud(t.mode==='showing'?'Sous-titres activés':'Sous-titres masqués')}else $('#subf').click()};
$('#subf').onchange=async e=>{const f=e.target.files[0];e.target.value='';if(!f)return;let t=(await f.text()).replace(/\r/g,'');
  if(!/^\uFEFF?WEBVTT/.test(t))t='WEBVTT\n\n'+t.replace(/(\d+:\d+:\d+),(\d+)/g,'$1.$2');
  v.querySelectorAll('track').forEach(x=>x.remove());const k=document.createElement('track');k.kind='subtitles';k.label='Sous-titres';k.default=true;k.src=URL.createObjectURL(new Blob([t],{type:'text/vtt'}));v.appendChild(k);
  if(v.textTracks[0])v.textTracks[0].mode='showing';hud('Sous-titres chargés')};
const hud=m=>{const h=$('#hud');h.textContent=m;h.classList.add('on');clearTimeout(h._t);h._t=setTimeout(()=>h.classList.remove('on'),700)};
let g=null,lastTap=0;const vt=$('#vtap');
vt.onpointerdown=e=>{g={x:e.clientX,y:e.clientY,m:false,b:bri,vo:v.volume,side:e.clientX<innerWidth/2}};
vt.onpointermove=e=>{if(!g)return;const dy=g.y-e.clientY;if(Math.abs(dy)>14)g.m=true;if(!g.m)return;const d=dy/(innerHeight*.6);
  if(g.side){bri=Math.min(1,Math.max(.15,g.b+d));$('#vfx').style.opacity=(1-bri)*.85;hud('Luminosité '+Math.round(bri*100)+' %')}
  else{v.volume=Math.min(1,Math.max(0,g.vo+d));hud('Volume '+Math.round(v.volume*100)+' %')}};
vt.onpointerup=()=>{if(!g)return;if(!g.m){const n=Date.now();if(n-lastTap<300){seek(g.side?-S.skip:S.skip);hud((g.side?'-':'+')+S.skip+' s')}else $('#vid').classList.toggle('hide');lastTap=n}g=null};

/* ---------- Audio : égaliseur et effets ---------- */
const BANDS=[60,230,910,3600,14000],PRE={Normal:[0,0,0,0,0],Rock:[5,3,-2,3,5],Pop:[-1,2,4,2,-1],Jazz:[3,2,-2,2,4],Classique:[4,2,-1,3,4],Voix:[-3,0,5,4,-1],'Basses+':[7,4,0,0,0]};
function apply(){if(!ctx)return;fl.forEach((f,n)=>f.gain.value=S.bands[n]);bf.gain.value=S.bass;wet.gain.value=S.echo?.3:0}
function initAudio(){if(ctx){ctx.resume();return}try{ctx=new(window.AudioContext||window.webkitAudioContext)();let n=ctx.createMediaElementSource(a);
  fl=BANDS.map(f=>{const b=ctx.createBiquadFilter();b.type='peaking';b.frequency.value=f;b.Q.value=1;n.connect(b);n=b;return b});
  bf=ctx.createBiquadFilter();bf.type='lowshelf';bf.frequency.value=120;n.connect(bf);bf.connect(ctx.destination);
  const d=ctx.createDelay();d.delayTime.value=.28;const fb=ctx.createGain();fb.gain.value=.35;wet=ctx.createGain();bf.connect(d);d.connect(fb);fb.connect(d);d.connect(wet);wet.connect(ctx.destination);apply();ctx.resume()}catch(e){ctx=null}}
function eqSheet(){sheet(`<h4>Égaliseur et effets</h4><div class="chips">${Object.keys(PRE).map(k=>`<button data-a="eqp" data-v="${k}" class="${S.pre===k?'on':''}">${k}</button>`).join('')}</div>${BANDS.map((f,n)=>`<label class="eqr"><span>${f<1000?f:f/1000+'k'} Hz</span><input type="range" min="-12" max="12" value="${S.bands[n]}" data-b="${n}"></label>`).join('')}<label class="eqr"><span>Basses</span><input type="range" min="0" max="12" value="${S.bass}" id="bass"></label><div class="srow"><span>Écho</span><button class="tg ${S.echo?'on':''}" data-a="echo" aria-label="Écho"></button></div>`)}
function setSleep(m){clearTimeout(sleepT);if(m){sleepT=setTimeout(()=>{a.pause();v.pause();$('#ftm').classList.remove('on');toast('Minuteur terminé')},m*6e4);toast('Pause dans '+m+' min')}else toast('Minuteur désactivé');$('#ftm').classList.toggle('on',!!m)}

/* ---------- Feuilles et actions ---------- */
function sheet(h){$('#sh').innerHTML='<div class="box">'+h+'</div>';$('#sh').classList.add('on')}
const closeSh=()=>$('#sh').classList.remove('on');
const nameSheet=(t,val,cb)=>{nmcb=cb;sheet(`<h4>${t}</h4><input id="nm" value="${esc(val)}" maxlength="40" placeholder="Nom de la playlist"><button class="btn" data-a="nmok">Enregistrer</button>`);setTimeout(()=>$('#nm').focus(),60)};
function act(k,x){const pl=drill&&drill.pl?pls.find(p=>p.id===drill.pl):null;switch(k){
  case'add':loadNativeLibrary();toast('Actualisation de la bibliothèque…');break;
  case'menu':{const i=byId(x);sheet(`<h4>${esc(i.title)}</h4><div class="sh"><button data-a="play" data-v="${i.id}">Lire</button><button data-a="next" data-v="${i.id}">Lire ensuite</button>${i.kind==='video'?`<button data-a="typ" data-v="${i.id}">${isClip(i)?'Marquer comme film':'Marquer comme clip'}</button>`:''}<button data-a="fav" data-v="${i.id}">${isFav(i)?'Retirer des favoris':'Ajouter aux favoris'}</button><button data-a="addpl" data-v="${i.id}">Ajouter à une playlist</button>${pl?`<button data-a="rmpl" data-v="${i.id}">Retirer de la playlist</button>`:''}</div>`);break}
  case'play':closeSh();play(x,shown);break;
  case'fav':toggleFav(byId(x));closeSh();render();info();break;
  case'favcur':if(cur){toggleFav(cur);info();render()}break;
  case'addpl':sheet(`<h4>Ajouter à</h4><div class="sh">${pls.map(p=>`<button data-a="addto" data-v="${p.id}|${x}">${esc(p.name)}</button>`).join('')}<button data-a="newpl" data-v="${x}">Nouvelle playlist</button></div>`);break;
  case'addto':{const[p,id]=x.split('|'),q=pls.find(y=>y.id===p),i=byId(id);if(!q.keys.includes(i.key))q.keys.push(i.key);save();closeSh();toast('Ajouté à '+q.name);break}
  case'newpl':nameSheet('Nouvelle playlist','',n=>{const q={id:'p'+Date.now(),name:n,keys:[]},i=x&&byId(x);if(i)q.keys.push(i.key);pls.push(q);save();render();toast('Playlist créée')});break;
  case'nmok':{const n=$('#nm').value.trim();if(n){closeSh();nmcb(n)}break}
  case'rmpl':pl.keys=pl.keys.filter(y=>y!==byId(x).key);save();closeSh();render();break;
  case'renpl':nameSheet('Renommer',pl.name,n=>{pl.name=n;save();render()});break;
  case'delpl':pls=pls.filter(y=>y!==pl);drill=null;save();render();break;
  case'playall':if(shown.length)play(shown[0],shown);break;
  case'clearh':hist=[];save();render();toast('Historique effacé');break;
  case'sort':sheet(`<h4>Trier par</h4><div class="sh">${[['name','Nom'],['date','Date'],['dur','Durée'],['artist','Artiste']].map(([y,l])=>`<button data-a="sortk" data-v="${y}">${l}${sort.k===y?(sort.asc?' ↑':' ↓'):''}</button>`).join('')}</div>`);break;
  case'sortk':if(sort.k===x)sort.asc=!sort.asc;else{sort.k=x;sort.asc=true}closeSh();render();break;
  case'eq':eqSheet();break;
  case'eqp':S.pre=x;S.bands=[...PRE[x]];apply();save();eqSheet();break;
  case'echo':S.echo=!S.echo;apply();save();eqSheet();break;
  case'timer':sheet(`<h4>Minuteur de sommeil</h4><div class="sh">${[15,30,45,60].map(m=>`<button data-a="sl" data-v="${m}">${m} minutes</button>`).join('')}<button data-a="sl" data-v="0">Désactiver</button></div>`);break;
  case'sl':setSleep(+x);closeSh();break;
  case'rmfold':items=items.filter(i=>i.folder!==x||i===cur);render();break;
  case'notif':try{Notification.requestPermission().then(r=>toast(r==='granted'?'Notifications autorisées':'Notifications refusées'))}catch(e){toast('Non pris en charge ici')}break;
  case'skip':S.skip=S.skip===10?15:S.skip===15?30:10;save();render();break;
  case'next':if(!cur){play(x,shown)}else{queue=queue.filter(y=>y!==x);queue.splice(queue.indexOf(cur.id)+1,0,x);toast('Ajouté à la suite')}closeSh();break;
  case'typ':{const i=byId(x);S.typ[i.key]=isClip(i)?'film':'clip';save();closeSh();render();break}
  case'news':sheet(`<h4>Nouveautés</h4>${NEWS.map(n=>`<div class="srow"><span><b>${n.t}</b><br><small>${n.v} – ${n.x}</small></span></div>`).join('')}`);S.seen=NEWS.length;save();bell();break;
  case'clipmax':S.clipMax=S.clipMax===10?15:S.clipMax===15?20:S.clipMax===20?30:10;save();render();break;
  case'lyr':$('#lrcf').click();break;
  case'expl':{const j=JSON.stringify({moza:1,name:pl.name,tracks:pl.keys.map(k=>({key:k,title:(byKey(k)||{}).title||''}))});sheet(`<h4>Partager la playlist</h4><textarea id="shr" readonly>${esc(j)}</textarea><button class="btn" data-a="cp">Copier</button>`);break}
  case'cp':{const t=$('#shr');t.select();try{navigator.clipboard.writeText(t.value).then(()=>toast('Copié'))}catch(e){document.execCommand('copy')}break}
  case'impl':sheet('<h4>Importer une playlist</h4><textarea id="imp" placeholder="Collez le code de la playlist"></textarea><button class="btn" data-a="impok">Importer</button>');break;
  case'impok':try{const d=JSON.parse($('#imp').value);if(!d.moza||!Array.isArray(d.tracks))throw 0;const q={id:'p'+Date.now(),name:d.name||'Playlist importée',keys:d.tracks.map(t=>t.key)};pls.push(q);save();closeSh();render();toast(q.keys.filter(byKey).length+' titre(s) retrouvé(s)')}catch(e){toast('Code invalide')}break;
  case'queue':queueSheet();break;
  case'qplay':closeSh();play(x);break;
  case'qrm':queue=queue.filter(y=>y!==x);queueSheet();break;
  case'acc':S.accent=x;document.documentElement.style.setProperty('--b',x);save();render();break;
  case'tg':S[x]=!S[x];save();render();break}}

function parseLRC(t){
  const o=[];
  t.split(/\r?\n/).forEach(l=>{
    const ts=[...l.matchAll(/\[(\d+):(\d+(?:\.\d+)?)\]/g)];
    const x=l.replace(/\[[^\]]*\]/g,'').trim();
    ts.forEach(m=>o.push({t:+m[1]*60+ +m[2],x}));
  });
  return o.sort((p,q)=>p.t-q.t)
}
function lyr(){const e=$('#fly'),L=cur&&cur.lrc;if(!L||!L.length){e.innerHTML='<small>Aucune parole. Touchez l\'icône de texte pour charger un fichier .lrc.</small>';return}
  let n=-1;for(let k=0;k<L.length;k++){if(L[k].t<=a.currentTime)n=k;else break}
  e.innerHTML=`<small>${esc(n>0?L[n-1].x:'')}</small><b>${esc(n>=0?L[n].x:'…')}</b><small>${esc(L[n+1]?L[n+1].x:'')}</small>`}
$('#lrcf').onchange=async e=>{const f=e.target.files[0];e.target.value='';if(!f||!cur)return;cur.lrc=parseLRC(await f.text());lyr();toast('Paroles chargées')};
const NEWS=[{v:'1.3',t:'Clips et films',x:'Les clips apparaissent dans Musique et Vidéos, les films seulement dans Vidéos.'},{v:'1.3',t:'Pochettes MoZa Player',x:'Les pochettes intégrées sont lues, sinon le logo MoZa Player s\'affiche.'},{v:'1.2',t:'Paroles et playlists partagées',x:'Paroles .lrc synchronisées, export et import de playlists.'},{v:'1.1',t:'Sous-titres et mode flottant',x:'Sous-titres .srt/.vtt et vidéo en fenêtre flottante.'}];
const bell=()=>$('#bell').classList.toggle('n',S.news&&S.seen<NEWS.length);
function queueSheet(){const p=cur?queue.indexOf(cur.id):-1,l=queue.slice(p+1).map(byId).filter(Boolean);
  sheet(`<h4>À suivre</h4>${cur?`<div class="srow"><span><small>En lecture</small><br>${esc(cur.title)}</span></div>`:''}${l.map(i=>`<div class="srow"><span data-a="qplay" data-v="${i.id}" style="min-width:0;flex:1">${esc(i.title)}<br><small>${esc(i.artist)}</small></span><button class="ico" data-a="qrm" data-v="${i.id}" aria-label="Retirer">${svg('close')}</button></div>`).join('')||'<div class="empty">La file est vide.</div>'}`)}
document.addEventListener('click',e=>{const t=e.target;
  const b=t.closest('[data-a]');if(b){act(b.dataset.a,b.dataset.v);return}
  if(t.id==='sh'){closeSh();return}
  const n=t.closest('#nav button');if(n){view=n.dataset.v;drill=null;term='';$('#q').value='';render();return}
  const vs=t.closest('[data-vsub]');if(vs){vsub=vs.dataset.vsub;render();return}
  const c=t.closest('[data-sub]');if(c){sub=c.dataset.sub;render();return}
  const gp=t.closest('.grp');if(gp){const d=gp.dataset;drill=d.p?{pl:d.p}:d.sp?{sp:d.sp}:{f:d.f,n:d.n};term='';$('#q').value='';render();return}
  const r=t.closest('#main .row');if(r)play(r.dataset.id,secs[r.dataset.s]||shown)});
document.addEventListener('input',e=>{const t=e.target;
  if(t.dataset.b!==undefined){S.bands[+t.dataset.b]=+t.value;S.pre='';apply();save()}
  else if(t.id==='bass'){S.bass=+t.value;apply();save()}
  else if(t.id==='q'){term=t.value;render()}});
$('#hb').onclick=()=>{drill=null;term='';$('#q').value='';render()};
$('#sbtn').onclick=()=>{$('#q').classList.toggle('on');if($('#q').classList.contains('on'))$('#q').focus();else{term='';$('#q').value='';render()}};
document.documentElement.style.setProperty('--b',S.accent);
render();sync();
setTimeout(()=>{if(window.MoZaNative){try{if(window.MoZaNative.hasMediaAccess())loadNativeLibrary();else if(!nativePermissionAsked){nativePermissionAsked=true;window.MoZaNative.requestMediaAccess()}}catch(e){console.error(e)}}},350);
