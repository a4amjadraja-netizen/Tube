const fs=require('fs'),vm=require('vm'),assert=require('assert');
const script=fs.readFileSync(require('path').join(__dirname, '../../main/assets/desktop-watch.js'),'utf8');
let meta=null, clicks=0, styles=0, scroll=0, resized=0, theater=false, playlistCount=0, relatedCount=0;
function node(){let attrs={};return {isConnected:true, getAttribute(k){return attrs[k]??null},setAttribute(k,v){attrs[k]=v},removeAttribute(k){delete attrs[k]},getClientRects(){return [1]},remove(){this.isConnected=false;meta=null}}}
const docEl=node();const v={paused:false,ended:false,readyState:3,currentTime:12.5};const player={querySelector(){return v}};
const secondary={querySelectorAll(){return Array(relatedCount)},dispatchEvent(){scroll++}};
const playlist={...node(),querySelectorAll(){return Array(playlistCount)}};
const watch={hasAttribute(k){return k==='theater'&&theater},querySelector(k){return k.includes('playlist')?playlist:secondary}};
const ctx={location:{hostname:'www.youtube.com',pathname:'/watch'},document:{documentElement:docEl,head:{appendChild(e){if(e.name==='viewport')meta=e;else styles++}},createElement(){return node()},querySelector(k){if(k.includes('meta'))return meta;if(k.includes('size-button'))return {click(){clicks++;theater=!theater}};if(k==='#movie_player')return player;if(k==='ytd-watch-flexy')return watch;if(k.includes('#secondary-inner'))return secondary}},getComputedStyle(){return {visibility:'visible'}},Event:function(){},window:{dispatchEvent(){resized++}}};
vm.createContext(ctx);vm.runInContext(script,ctx);const h=ctx.window.__mytubeWatchR9;
h.configure(true);assert.equal(meta.getAttribute('content'),'width=1280, user-scalable=yes');assert.equal(h.status(),'1|12500|ready|waiting|0|standard');
relatedCount=9;assert.equal(h.status(),'1|12500|ready|related|9|standard');ctx.location.search='?v=abc&list=PL123';assert.equal(h.status(),'1|12500|ready|waiting|0|standard');playlistCount=5;assert.equal(h.status(),'1|12500|ready|playlist|5|standard');
h.toggleMode();assert.equal(clicks,1);assert(h.status().endsWith('theater'));for(let i=0;i<8;i++){h.configure(true);h.status()};assert.equal(clicks,1);h.retry();assert.equal(scroll,1);assert.equal(resized,1);assert.equal(v.currentTime,12.5);h.configure(false);assert.equal(meta,null);vm.runInContext(script,ctx);assert.equal(styles,1);ctx.location.pathname='/';assert.equal(h.status().split('|')[2],'none');
// original viewport content restored, rather than lost
meta=node();meta.setAttribute('content','width=device-width, initial-scale=1');h.configure(true);h.configure(false);assert.equal(meta.getAttribute('content'),'width=device-width, initial-scale=1');
console.log('PASS desktop helper: viewport restoration, readiness, queue counts, explicit theater toggle, idempotency, non-disruptive retry');
