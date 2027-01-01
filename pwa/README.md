# ClipSpark Web / PWA

Standalone static website & installable Progressive Web App for **YouTube Shorts**, **Instagram Reels**, and **TikTok** clip SEO.

## Run Locally

Serve this `pwa/` folder over HTTP (required for service worker caching & install prompt):

```bash
python3 -m http.server 8080 --directory pwa
```

Then open `http://localhost:8080`.

## Host as a Live Website

Deploy the `pwa/` folder directly on any static host—no build step required:

- **GitHub Pages:** Set the publishing source to the `pwa/` folder (or upload its contents to a repo root).
- **Netlify / Vercel / Cloudflare Pages:** Drag and drop the `pwa/` folder or set the publish/output directory to `pwa`.

> Note: Offline mode and the **Install App** prompt require HTTPS (or `localhost`). Pack generation runs in Sample Preview Mode without a connected AI backend.
