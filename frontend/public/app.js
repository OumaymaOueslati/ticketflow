// ===== Etat : token JWT et utilisateur connecte =====
let token = null;
let utilisateur = null;

const $ = (id) => document.getElementById(id);
const esc = (v) => String(v ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const dt = (v) => (v ? new Date(v).toLocaleString('fr-FR') : '');

// ===== Appel API : ajoute le token et renvoie le message d'erreur du backend =====
async function api(url, options = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = 'Bearer ' + token;
  const rep = await fetch(url, { ...options, headers });
  const texte = await rep.text();
  const data = texte ? JSON.parse(texte) : null;
  if (!rep.ok) {
    const msg = (data && data.message) || rep.statusText;
    throw new Error(rep.status + ' : ' + msg);
  }
  return data;
}

function afficherMessage(texte, type = 'ok') {
  const m = $('message');
  m.textContent = texte;
  m.className = type;
  m.hidden = false;
  clearTimeout(afficherMessage.t);
  afficherMessage.t = setTimeout(() => (m.hidden = true), 6000);
}

function montrer(vue) {
  document.querySelectorAll('.vue').forEach((s) => (s.hidden = s.id !== 'vue-' + vue));
  document.querySelectorAll('#menu button').forEach((b) => b.classList.toggle('actif', b.dataset.vue === vue));
  if (vue === 'evenements') chargerEvenements();
  if (vue === 'reservations') chargerReservations();
  if (vue === 'stats') chargerStats();
  if (vue === 'services') chargerNotifications();
}

// ===== Connexion (POST /api/auth/login -> ms-utilisateur) =====
$('formLogin').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const rep = await api('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email: $('email').value, motDePasse: $('mdp').value }),
    });
    token = rep.token;
    utilisateur = rep.utilisateur;
    $('userNom').textContent = utilisateur.nom;
    $('userRole').textContent = utilisateur.role;
    $('user').hidden = false;
    $('menu').hidden = false;
    // Onglets selon le role
    document.querySelectorAll('#menu button[data-role]').forEach((b) => (b.hidden = b.dataset.role !== utilisateur.role));
    afficherMessage('Connecté : ' + utilisateur.email + ' (token JWT reçu)');
    montrer('evenements');
  } catch (err) {
    afficherMessage('Connexion impossible : ' + err.message, 'erreur');
  }
});

document.querySelectorAll('.comptes button').forEach((b) =>
  b.addEventListener('click', () => {
    $('email').value = b.dataset.email;
    $('mdp').value = b.dataset.mdp;
  })
);

$('deco').addEventListener('click', () => {
  token = null;
  utilisateur = null;
  $('user').hidden = true;
  $('menu').hidden = true;
  document.querySelectorAll('.vue').forEach((s) => (s.hidden = s.id !== 'vue-login'));
});

document.querySelectorAll('#menu button').forEach((b) => b.addEventListener('click', () => montrer(b.dataset.vue)));

// ===== Evenements (GET /api/evenements, public) =====
async function chargerEvenements() {
  try {
    const evenements = await api('/api/evenements');
    const estClient = utilisateur && utilisateur.role === 'CLIENT';
    $('listeEvenements').innerHTML = evenements.map((e) => `
      <div class="carte evt">
        <h3>${esc(e.titre)}</h3>
        <div class="info">${esc(e.lieu)}, ${esc(e.ville)} · ${dt(e.date)} · ${esc(e.categorie)}</div>
        ${e.categories.map((c) => `
          <div class="cat">
            <span><b>${esc(c.nom)}</b> · ${esc(c.prix)} DT</span>
            <span>${esc(c.placesRestantes)} / ${esc(c.capacite)} places</span>
          </div>`).join('')}
        ${estClient ? `
          <form class="ligne reserver" data-evt="${esc(e.id)}">
            <label>Catégorie
              <select name="categorie">${e.categories.map((c) => `<option value="${esc(c.id)}">${esc(c.nom)} (${esc(c.prix)} DT)</option>`).join('')}</select>
            </label>
            <label>Quantité <input name="quantite" type="number" min="1" value="1" style="width:80px"></label>
            <button type="submit" class="vert">Réserver</button>
          </form>` : ''}
      </div>`).join('');

    document.querySelectorAll('form.reserver').forEach((f) => f.addEventListener('submit', reserver));
  } catch (err) {
    afficherMessage(err.message, 'erreur');
  }
}

// ===== Reserver (POST /api/reservations -> billetterie, Feign vers ms-evenement) =====
async function reserver(e) {
  e.preventDefault();
  const f = e.target;
  try {
    const r = await api('/api/reservations', {
      method: 'POST',
      body: JSON.stringify({
        evenementId: Number(f.dataset.evt),
        categorieId: Number(f.categorie.value),
        quantite: Number(f.quantite.value),
      }),
    });
    afficherMessage(`Réservation n°${r.id} créée (${r.montant} DT), à payer avant ${dt(r.dateExpiration)}`);
    montrer('reservations');
  } catch (err) {
    afficherMessage('Réservation refusée : ' + err.message, 'erreur');
  }
}

// ===== Mes reservations (GET /api/reservations) =====
async function chargerReservations() {
  try {
    const liste = await api('/api/reservations');
    $('listeReservations').innerHTML = liste.length === 0
      ? '<tr><td colspan="7">Aucune réservation</td></tr>'
      : liste.map((r) => `
        <tr>
          <td>${esc(r.id)}</td>
          <td>${esc(r.evenementTitre)}</td>
          <td>${esc(r.categorieNom)}</td>
          <td>${esc(r.quantite)}</td>
          <td>${esc(r.montant)} DT</td>
          <td><span class="statut ${esc(r.statut)}">${esc(r.statut)}</span></td>
          <td>
            ${r.statut === 'EN_ATTENTE' ? `<select id="mode-${esc(r.id)}" style="display:inline-block;width:auto;padding:4px"><option>CARTE</option><option>E_DINAR</option><option>PAYPAL</option></select><button class="petit vert" data-payer="${esc(r.id)}">Payer</button>` : ''}
            ${r.statut === 'CONFIRMEE' ? `<button class="petit" data-billet="${esc(r.id)}">Billet</button>` : ''}
            ${r.statut === 'EN_ATTENTE' || r.statut === 'CONFIRMEE' ? `<button class="petit rouge" data-annuler="${esc(r.id)}">Annuler</button>` : ''}
          </td>
        </tr>`).join('');

    document.querySelectorAll('[data-payer]').forEach((b) => b.addEventListener('click', () => payer(b.dataset.payer)));
    document.querySelectorAll('[data-billet]').forEach((b) => b.addEventListener('click', () => voirBillet(b.dataset.billet)));
    document.querySelectorAll('[data-annuler]').forEach((b) => b.addEventListener('click', () => annuler(b.dataset.annuler)));
  } catch (err) {
    afficherMessage(err.message, 'erreur');
  }
}

// ===== Payer (POST /api/reservations/{id}/paiement -> ms-paiement + Kafka -> ms-notification) =====
async function payer(id) {
  const mode = $('mode-' + id).value;
  try {
    const rep = await api(`/api/reservations/${id}/paiement`, { method: 'POST', body: JSON.stringify({ mode }) });
    afficherMessage(rep.message);
    await chargerReservations();
    afficherBillet(rep.billet);
  } catch (err) {
    // 503 = fallback du Circuit Breaker (ms-paiement ne repond pas en 2 s)
    afficherMessage('Paiement impossible : ' + err.message, 'erreur');
    chargerReservations();
  }
}

// ===== Billet avec QR code (GET /api/reservations/{id}/billet) =====
async function voirBillet(id) {
  try {
    afficherBillet(await api(`/api/reservations/${id}/billet`));
  } catch (err) {
    afficherMessage(err.message, 'erreur');
  }
}

function afficherBillet(b) {
  if (!b) return;
  $('billet').innerHTML = `
    <h3>Billet ${esc(b.codeQR)}</h3>
    <p>${esc(b.evenementTitre)} · ${esc(b.categorieNom)} · ${esc(b.quantite)} place(s)</p>
    <img src="${esc(b.qrCodeImage)}" alt="QR code du billet">
    <p class="aide">Émis le ${dt(b.dateEmission)}</p>`;
  $('billet').hidden = false;
}

// ===== Annuler (DELETE /api/reservations/{id} -> remboursement par ms-paiement si payee) =====
async function annuler(id) {
  if (!confirm(`Annuler la réservation n°${id} ?`)) return;
  try {
    const r = await api(`/api/reservations/${id}`, { method: 'DELETE' });
    afficherMessage(`Réservation n°${r.id} : ${r.statut}`);
    $('billet').hidden = true;
    chargerReservations();
  } catch (err) {
    afficherMessage('Annulation impossible : ' + err.message, 'erreur');
  }
}

// ===== Statistiques (GET /api/reservations/statistiques, ADMINISTRATEUR) =====
async function chargerStats() {
  try {
    const s = await api('/api/reservations/statistiques');
    const cases = [
      ['Réservations', s.totalReservations], ['Confirmées', s.confirmees], ['En attente', s.enAttente],
      ['Annulées', s.annulees], ['Expirées', s.expirees], ['Billets vendus', s.billetsVendus],
      ["Chiffre d'affaires (DT)", s.chiffreAffaires],
    ];
    $('stats').innerHTML = cases.map(([t, v]) => `<div class="carte stat"><b>${esc(v)}</b>${esc(t)}</div>`).join('');
  } catch (err) {
    afficherMessage(err.message, 'erreur');
  }
}

// ===== Mes services : ms-paiement (GET /paiements?reservationId=) =====
$('formPaiements').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const liste = await api('/paiements?reservationId=' + $('resaId').value);
    $('listePaiements').innerHTML = liste.length === 0
      ? '<tr><td colspan="7">Aucun paiement pour cette réservation</td></tr>'
      : liste.map((p) => `
        <tr>
          <td>${esc(p.id)}</td><td>${esc(p.reservationId)}</td><td>${esc(p.montant)} DT</td><td>${esc(p.mode)}</td>
          <td><span class="statut ${esc(p.statut)}">${esc(p.statut)}</span></td><td>${esc(p.motif)}</td><td>${dt(p.date)}</td>
        </tr>`).join('');
  } catch (err) {
    afficherMessage(err.message, 'erreur');
  }
});

// ===== Mes services : ms-notification (GET /notifications, POST /notifications/{id}/renvoi) =====
async function chargerNotifications() {
  try {
    const liste = await api('/notifications');
    $('listeNotifications').innerHTML = liste.length === 0
      ? '<p class="aide">Aucune notification (elles arrivent par Kafka après un paiement)</p>'
      : liste.map((n) => `
        <div class="carte" style="margin-bottom:12px">
          <b>${esc(n.sujet)}</b> <span class="statut ${esc(n.statut)}">${esc(n.statut)}</span>
          <div class="aide">À : ${esc(n.destinataire)} · ${esc(n.canal)} · envoyée ${esc(n.nombreEnvois)} fois · ${dt(n.date)}</div>
          <pre>${esc(n.contenu)}</pre>
          <button class="petit" data-renvoi="${esc(n.id)}">Renvoyer</button>
        </div>`).join('');
    document.querySelectorAll('[data-renvoi]').forEach((b) => b.addEventListener('click', () => renvoyer(b.dataset.renvoi)));
  } catch (err) {
    afficherMessage(err.message, 'erreur');
  }
}

async function renvoyer(id) {
  try {
    await api(`/notifications/${id}/renvoi`, { method: 'POST' });
    afficherMessage('Notification renvoyée');
    chargerNotifications();
  } catch (err) {
    afficherMessage(err.message, 'erreur');
  }
}

$('majNotif').addEventListener('click', chargerNotifications);
