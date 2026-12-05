// Offline: answer from cache instantly, refresh the cache in the background.
// A new version is therefore picked up on the next launch, no version bump needed.
const FILES = ['./', 'index.html', 'i18n.js', 'manifest.json', 'icon-180.png', 'icon-192.png', 'icon-512.png'];
self.addEventListener('install', e => { self.skipWaiting(); e.waitUntil(caches.open('app').then(c => c.addAll(FILES))) });
self.addEventListener('fetch', e => {
  if (e.request.method != 'GET') return;
  e.respondWith(caches.open('app').then(c => c.match(e.request, {ignoreSearch: true}).then(hit => {
    const net = fetch(e.request).then(r => { if (r.ok) c.put(e.request, r.clone()); return r }).catch(() => hit);
    return hit || net;
  })));
});