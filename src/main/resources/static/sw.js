const CACHE = 'mendoplant-static-v2';
const RECURSOS = [
  '/css/styles.css?v=193',
  '/js/app.js?v=83',
  '/images/logo.png',
  '/manifest.webmanifest'
];

self.addEventListener('install', function (event) {
  event.waitUntil(caches.open(CACHE).then(function (cache) {
    return cache.addAll(RECURSOS).catch(function () { return undefined; });
  }));
  self.skipWaiting();
});

self.addEventListener('activate', function (event) {
  event.waitUntil(caches.keys().then(function (claves) {
    return Promise.all(claves.filter(function (clave) { return clave !== CACHE; })
      .map(function (clave) { return caches.delete(clave); }));
  }));
  self.clients.claim();
});

// Estrategia "network-first": siempre intenta traer la versión actual del
// servidor y solo usa la caché como respaldo si no hay conexión. Así los
// cambios de CSS/JS se ven de inmediato y no quedan versiones viejas pegadas.
self.addEventListener('fetch', function (event) {
  var req = event.request;
  if (req.method !== 'GET' || new URL(req.url).origin !== self.location.origin) {
    return;
  }
  if (req.mode === 'navigate') {
    return;
  }
  event.respondWith(
    fetch(req).then(function (response) {
      if (response.ok && (response.type === 'basic' || response.type === 'opaque')) {
        var copia = response.clone();
        caches.open(CACHE).then(function (cache) { cache.put(req, copia); });
      }
      return response;
    }).catch(function () {
      return caches.match(req);
    })
  );
});
