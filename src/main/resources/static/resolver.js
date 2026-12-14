const usuario = exigirLogin("resolver.html");
let ligas = [];

function podeGerirLigaFront(liga, user) {
  if (!liga || !user) return false;
  if (podeModerar(user)) return true;
  if (liga.criador && liga.criador.id === user.id) return true;
  return Array.isArray(liga.organizadores) && liga.organizadores.some(o => o.id === user.id);
}

async function carregarResolverPage() {
  if (!usuario) return;
  ligas = await api("/api/ligas");
  const sel = document.getElementById("resolver-liga-select");
  const prev = sel.value;
  sel.innerHTML = ligas.map(l => {
    const tag = podeGerirLigaFront(l, usuario) ? " [Organizador]" : "";
    return `<option value="${l.id}">${l.nome} — ${l.jogo}${tag}</option>`;
  }).join("");
  if (prev && ligas.some(l => String(l.id) === prev)) sel.value = prev;
  await carregarPartidasLiga();
}

document.getElementById("resolver-liga-select").addEventListener("change", carregarPartidasLiga);

async function carregarPartidasLiga() {
  const ligaId = document.getElementById("resolver-liga-select").value;
  const liga = ligas.find(l => String(l.id) === String(ligaId));
  if (!liga) return;

  const isOrg = podeGerirLigaFront(liga, usuario);
  const orgNomes = (Array.isArray(liga.organizadores) && liga.organizadores.length
    ? liga.organizadores.map(o => o.nome).join(", ")
    : (liga.criador ? liga.criador.nome : "-"));

  document.getElementById("resolver-liga-info").innerHTML = `
    <strong>Jogo:</strong> ${liga.jogo} • <strong>Formato:</strong> ${liga.modoParticipante}<br/>
    <strong>Pontuação:</strong> ${liga.tipoCalculoPontos} (Inicial: ${liga.pontosIniciais})<br/>
    <strong>Organizadores:</strong> ${orgNomes}<br/>
    <strong>Sua permissão nesta liga:</strong> ${isOrg ? '<span class="badge PUBLICA">Organizador / Gestor</span>' : '<span class="badge PENDENTE">Somente leitura</span>'}
  `;

  const formParear = document.getElementById("form-parear");
  formParear.querySelectorAll("button, select").forEach(el => { el.disabled = !isOrg; });

  const [classificacao, partidas] = await Promise.all([
    api(`/api/ligas/${ligaId}/classificacao`),
    api(`/api/ligas/${ligaId}/partidas`)
  ]);

  const opts = classificacao.map(c => `<option value="${c.id}">${c.nomeCompetidor} (${c.pontos} pts)</option>`).join("");
  document.getElementById("parear-a").innerHTML = opts;
  document.getElementById("parear-b").innerHTML = opts;
  if (classificacao.length > 1) {
    document.getElementById("parear-b").selectedIndex = 1;
  }

  const origem = podeModerar(usuario) ? "STAFF" : "ORGANIZADOR";
  document.getElementById("partidas-body").innerHTML = partidas.map(p => {
    let acoesHtml = `<span class="muted">${p.resumo || "-"}</span>`;
    if (p.status === "PENDENTE") {
      acoesHtml = isOrg ? `
        <div class="inline-form">
          <button class="sm success" onclick="resolverPartida(${p.id}, ${p.competidorA.id}, '${origem}')">Vitória ${p.competidorA.nomeCompetidor}</button>
          <button class="sm success" onclick="resolverPartida(${p.id}, ${p.competidorB.id}, '${origem}')">Vitória ${p.competidorB.nomeCompetidor}</button>
          <button class="sm secondary" onclick="resolverPartida(${p.id}, null, '${origem}')">Empate</button>
        </div>
      ` : `<span class="muted">Aguardando organizador (${p.resumo})</span>`;
    } else if (p.status === "FINALIZADA") {
      acoesHtml = `
        <div class="inline-form">
          <span>${p.resumo}</span>
          ${isOrg ? `<button class="sm danger" onclick="anularPartida(${p.id})">Anular Resultado</button>` : ""}
        </div>
      `;
    } else if (p.status === "ANULADA") {
      acoesHtml = `<span class="muted">${p.resumo}</span>`;
    }

    return `
      <tr>
        <td>${p.competidorA.nomeCompetidor} <strong>vs</strong> ${p.competidorB.nomeCompetidor}</td>
        <td><span class="badge ${p.status}">${p.status}</span></td>
        <td>${acoesHtml}</td>
      </tr>
    `;
  }).join("") || `<tr><td colspan="3" class="muted">Nenhuma partida registrada nesta liga.</td></tr>`;
}

document.getElementById("form-parear").addEventListener("submit", async (e) => {
  e.preventDefault();
  const ligaId = document.getElementById("resolver-liga-select").value;
  await api(`/api/ligas/${ligaId}/partidas/parear`, {
    method: "POST",
    body: JSON.stringify({
      inscricaoAId: Number(document.getElementById("parear-a").value),
      inscricaoBId: Number(document.getElementById("parear-b").value),
      atorId: usuario.id
    })
  });
  await carregarPartidasLiga();
});

document.getElementById("btn-parear-auto").addEventListener("click", async () => {
  const ligaId = document.getElementById("resolver-liga-select").value;
  await api(`/api/ligas/${ligaId}/partidas/parear`, {
    method: "POST",
    body: JSON.stringify({ atorId: usuario.id })
  });
  await carregarPartidasLiga();
});

window.resolverPartida = async (partidaId, vencedorInscricaoId, origem) => {
  await api(`/api/partidas/${partidaId}/resolver`, {
    method: "POST",
    body: JSON.stringify({
      vencedorInscricaoId,
      origem,
      moderadorId: usuario.id
    })
  });
  await carregarPartidasLiga();
};

window.anularPartida = async (partidaId) => {
  const motivo = prompt("Motivo da anulação do resultado (opcional):") || "Resultado anulado pelo organizador";
  await api(`/api/partidas/${partidaId}/anular`, {
    method: "POST",
    body: JSON.stringify({
      atorId: usuario.id,
      motivo
    })
  });
  await carregarPartidasLiga();
};

carregarResolverPage();
