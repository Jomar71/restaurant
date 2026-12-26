const CACHE_NAME = "carta-postres-ar-v1";
const PRECACHE_URLS = [
  "./",
  "./index.html",
  "./styles.css",
  "./app.js",
  "./manifest.webmanifest",
  "./web-assets/icon.svg",
  "./web-assets/images/dessert_tarta_queso.jpg",
  "./web-assets/images/dessert_coulant.jpg",
  "./web-assets/images/dessert_tiramisu.jpg",
  "./web-assets/images/dessert_creme_brulee.jpg",
  "./web-assets/images/dessert_brownie.jpg",
  "./web-assets/images/dessert_churros.jpg",
  "./web-assets/models/tarta_queso.glb",
  "./web-assets/models/coulant_chocolate.glb",
  "./web-assets/models/tiramisu.glb",
  "./web-assets/models/creme_brulee.glb",
  "./web-assets/models/brownie.glb",
  "./web-assets/models/churros.glb"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(PRECACHE_URLS))
  );
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    )
  );
  self.clients.claim();
});

self.addEventListener("fetch", (event) => {
  if (event.request.method !== "GET") return;
  event.respondWith(
    caches.match(event.request).then((cached) => cached || fetch(event.request))
  );
});
