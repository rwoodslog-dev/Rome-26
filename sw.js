// Hors ligne : la page est prise sur le réseau d'abord, les décors dans le cache d'abord.
// À chaque mise à jour du dossier a/, change le numéro de version ci-dessous.
const V='plein-travers-1';
self.addEventListener('install',()=>self.skipWaiting());
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(n=>(n.startsWith('plein-travers-')&&n!==V)||n.startsWith('rome-')).map(n=>caches.delete(n)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{const u=new URL(e.request.url);if(e.request.method!=='GET'||u.origin!==location.origin)return;
 const put=r=>{if(r.ok&&r.status===200){const c=r.clone();e.waitUntil(caches.open(V).then(k=>k.put(e.request,c)))}return r};
 e.respondWith(/\/(a|lib)\//.test(u.pathname)?caches.match(e.request).then(r=>r||fetch(e.request).then(put)):fetch(e.request).then(put).catch(()=>caches.match(e.request)))});
