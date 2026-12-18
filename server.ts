import express from 'express';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { createServer as createViteServer } from 'vite';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const ALLOWED_LYRICS_HOSTS = new Set([
  'lrclib.net',
  'api.lyrics.ovh',
  'lyrist.vercel.app',
  'genius.com',
  'www.azlyrics.com',
]);

async function startServer() {
  const app = express();
  const port = Number(process.env.PORT) || 3000;
  const isProd = process.env.NODE_ENV === 'production';

  app.get('/api/lyrics/proxy', async (req, res) => {
    const rawUrl = typeof req.query.url === 'string' ? req.query.url : '';
    if (!rawUrl) {
      res.status(400).json({ error: 'Missing url parameter' });
      return;
    }

    let parsed: URL;
    try {
      parsed = new URL(rawUrl);
    } catch {
      res.status(400).json({ error: 'Invalid url parameter' });
      return;
    }

    if (parsed.protocol !== 'https:' || !ALLOWED_LYRICS_HOSTS.has(parsed.hostname.toLowerCase())) {
      res.status(403).json({ error: 'Disallowed lyrics host' });
      return;
    }

    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 9500);

    try {
      const upstream = await fetch(parsed.toString(), {
        method: 'GET',
        headers: {
          'User-Agent': 'EchoXMusicPlayer/1.0 (Web)',
          Accept: 'application/json, text/html, text/plain;q=0.9, */*;q=0.8',
        },
        signal: controller.signal,
      });

      const body = await upstream.text();
      res.status(200).json({
        ok: upstream.ok,
        status: upstream.status,
        body,
      });
    } catch (error) {
      const message = error instanceof Error ? error.message : 'Network error';
      res.status(502).json({
        ok: false,
        status: 0,
        error: message,
      });
    } finally {
      clearTimeout(timeoutId);
    }
  });

  if (!isProd) {
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distPath = path.resolve(__dirname, 'dist');
    app.use(express.static(distPath));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distPath, 'index.html'));
    });
  }

  app.listen(port, '0.0.0.0', () => {
    console.log(`EchoX server listening on http://0.0.0.0:${port}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start EchoX server:', err);
  process.exit(1);
});
