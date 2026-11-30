// ROME TRIP 2026 — cache hors-ligne
const V="rome-v11",SHELL=["./","./index.html","./manifest.webmanifest","./icon-192.png","./icon-512.png","./apple-touch-icon.png","https://unpkg.com/leaflet@1.9.4/dist/leaflet.css","https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"];
self.addEventListener("install",e=>{e.waitUntil(caches.open(V).then(c=>Promise.all(SHELL.map(u=>c.add(u).catch(()=>{})))).then(()=>self.skipWaiting()))});
self.addEventListener("activate",e=>{e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==V&&x!=="rome-rt").map(x=>caches.delete(x)))).then(()=>self.clients.claim()))});
async function trim(c,max){const k=await c.keys();if(k.length>max)for(const r of k.slice(0,k.length-max))await c.delete(r)}
self.addEventListener("fetch",e=>{
 const r=e.request;if(r.method!=="GET")return;const u=new URL(r.url);
 // Calcul d'itinéraire : toujours en direct (pas de cache)
 if(/routing\.openstreetmap|valhalla/.test(u.host))return;
 // Météo / géocodage : réseau d'abord, cache en secours
 if(/open-meteo|nominatim|wikipedia\.org/.test(u.host+u.pathname)){
  e.respondWith(fetch(r).then(res=>{const cp=res.clone();caches.open("rome-rt").then(c=>c.put(r,cp));return res}).catch(()=>caches.match(r)));return}
 // Tuiles OSM et photos : cache d'abord (déjà vues = dispo hors-ligne)
 if(/tile\.openstreetmap|upload\.wikimedia|openfreemap/.test(u.host)){
  e.respondWith(caches.open("rome-rt").then(async c=>{const hit=await c.match(r);if(hit)return hit;try{const res=await fetch(r);c.put(r,res.clone());trim(c,900);return res}catch(_){return hit||Response.error()}}));return}
 // Appli : cache d'abord puis mise à jour en arrière-plan
 e.respondWith(caches.match(r).then(hit=>{const net=fetch(r).then(res=>{if(res.ok){const cp=res.clone();caches.open(V).then(c=>c.put(r,cp))}return res}).catch(()=>hit);return hit||net}));
});
