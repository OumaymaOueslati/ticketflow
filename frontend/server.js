// Front-end leger TicketFlow : sert la page web et transmet les appels aux microservices.
// Le navigateur appelle toujours localhost:3000 -> pas de probleme de CORS.
const express = require('express');
const { createProxyMiddleware } = require('http-proxy-middleware');

const app = express();
const PORT = process.env.PORT || 3000;

// Adresses des services (localhost sur le PC, noms des conteneurs dans Docker)
const GATEWAY = process.env.GATEWAY_URL || 'http://localhost:8080';
const PAIEMENT = process.env.PAIEMENT_URL || 'http://localhost:8084';
const NOTIFICATION = process.env.NOTIFICATION_URL || 'http://localhost:8085';

// Toutes les routes publiques et securisees passent par la Gateway (JWT)
app.use(createProxyMiddleware({ pathFilter: '/api', target: GATEWAY, changeOrigin: true }));

// Services internes (pas de route Gateway) : consultation seulement, pour la demo
app.use(createProxyMiddleware({ pathFilter: '/paiements', target: PAIEMENT, changeOrigin: true }));
app.use(createProxyMiddleware({ pathFilter: '/notifications', target: NOTIFICATION, changeOrigin: true }));

// La page web
app.use(express.static('public'));

app.listen(PORT, () => {
  console.log(`TicketFlow front : http://localhost:${PORT}`);
  console.log(`Gateway : ${GATEWAY}`);
});
