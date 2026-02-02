const express = require('express');
const path = require('path');

const app = express();
app.use(express.json());

const BACKEND_URL = process.env.BACKEND_URL || 'http://localhost:8080';

app.use(express.static(path.join(__dirname, 'public')));

// Proxy backend so browser calls /api/* without CORS concerns
app.all('/api/*', async (req, res) => {
  const target = BACKEND_URL + req.originalUrl;
  try {
    const headers = { ...req.headers };
    delete headers.host;

    const response = await fetch(target, {
      method: req.method,
      headers,
      body: ['GET', 'HEAD'].includes(req.method) ? undefined : JSON.stringify(req.body)
    });

    const contentType = response.headers.get('content-type') || '';
    res.status(response.status);
    if (contentType.includes('application/json')) {
      res.json(await response.json());
    } else {
      res.send(await response.text());
    }
  } catch (e) {
    res.status(502).json({ status: "DOWN", error: e.message, target });
  }
});

app.get('/', (_req, res) => res.sendFile(path.join(__dirname, 'public', 'index.html')));

const port = process.env.PORT || 3000;
app.listen(port, () => console.log(`Demo UI: http://localhost:${port} -> ${BACKEND_URL}`));
