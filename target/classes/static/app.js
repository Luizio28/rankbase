let usuarios = [];
let equipes = [];
let ligas = [];
let classificacaoAtual = [];
let usuarioAtivo = null;

document.querySelectorAll(".tab").forEach(btn => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab, .tab-panel").forEach(el => el.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(btn.dataset.tab).classList.add("active");
  });
});

document.getElementById("liga-usar-ranks").addEventListener("change", (e) => {
  document.getElementById("config-ranks-box").hidden = !e.target.checked;
});
document.getElementById("liga-usar-temporadas").addEventListener("change", (e) => {
  document.getElementById("config-temporadas-box").hidden = !e.target.checked;
});

async function api(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options
  });
  if (!res.ok) {
    let msg = "Erro na requisição";
    try {
      const err = await res.json();
      msg = err.message || JSON.stringify(err);
    } catch (_) {
      msg = await res.text();
    }
    alert(msg);
    throw new Error(msg);
  }
  return res.status === 204 ? null : res.json();
}

async function carregarTudo() {
  [usuarios, equipes, ligas] = await Promise.all([
    api("/api/usuarios"),
    api("/api/equipes"),
    api("/api/ligas")
  ]);

  atualizarSeletorSessao();
  renderizarUsuarios();
  renderizarEquipes();
  renderizarSeletorLigas();
}

function atualizarSeletorSessao() {
  const sel = document.getElementById("sessao-usuario-select");
  const prevId = usuarioAtivo ? usuarioAtivo.id : (usuarios[0] ? usuarios[0].id : null);
  sel.innerHTML = usuarios.map(u => `<option value="${u.id}">${u.nome} (${u.papel})</option>`).join("");
  if (prevId) sel.value = String(prevId);
  usuarioAtivo = usuarios.find(u => String(u.id) === sel.value) || usuarios[0] || null;

  if (usuarioAtivo) {
    const badge = document.getElementById("sessao-papel-badge");
    badge.textContent = usuarioAtivo.papel;
    badge.className = "badge " + usuarioAtivo.papel;
    const isMod = usuarioAtivo.papel === "STAFF" || usuarioAtivo.papel === "ADMIN";
    document.getElementById("equipe-staff-flag-box").hidden = !isMod;
  }
}

document.getElementById("sessao-usuario-select").addEventListener("change", () => {
  const id = document.getElementById("sessao-usuario-select").value;
  usuarioAtivo = usuarios.find(u => String(u.id) === id);
  atualizarSeletorSessao();
  renderizarUsuarios();
  renderizarEquipes();
  carregarDetalhesLiga();
});

function renderizarUsuarios() {
  const isAdmin = usuarioAtivo && usuarioAtivo.papel === "ADMIN";
  document.getElementById("usuarios-body").innerHTML = usuarios.map(u => `
    <tr>
      <td>${u.nome}</td>
      <td>${u.email}</td>
      <td><span class="badge ${u.papel}">${u.papel}</span></td>
      <td>
        ${isAdmin && u.papel === "USUARIO" ? `<button class="sm secondary" onclick="promover(${u.id}, 'STAFF')">Promover a Staff</button>` : ""}
        ${isAdmin && u.papel !== "ADMIN" ? `<button class="sm warning" onclick="promover(${u.id}, 'ADMIN')">Promover a Admin</button>` : ""}
        ${!isAdmin ? `<span class="muted">Requer Admin</span>` : ""}
      </td>
    </tr>
  `).join("");

  document.getElementById("equipe-membros").innerHTML = usuarios.map(u =>
    `<option value="${u.id}">${u.nome} (${u.papel})</option>`
  ).join("");
}

window.promover = async (alvoId, papel) => {
  await api(`/api/usuarios/${alvoId}/promover`, {
    method: "PUT",
    body: JSON.stringify({ adminId: usuarioAtivo.id, papel })
  });
  carregarTudo();
};

document.getElementById("form-usuario").addEventListener("submit", async (e) => {
  e.preventDefault();
  const novo = await api("/api/usuarios/registrar", {
    method: "POST",
    body: JSON.stringify({
      nome: document.getElementById("usuario-nome").value.trim(),
      email: document.getElementById("usuario-email").value.trim(),
      senha: document.getElementById("usuario-senha").value
    })
  });
  usuarioAtivo = novo;
  e.target.reset();
  carregarTudo();
});

document.getElementById("form-login").addEventListener("submit", async (e) => {
  e.preventDefault();
  const logado = await api("/api/usuarios/login", {
    method: "POST",
    body: JSON.stringify({
      email: document.getElementById("login-email").value.trim(),
      senha: document.getElementById("login-senha").value
    })
  });
  usuarioAtivo = logado;
  e.target.reset();
  atualizarSeletorSessao();
  renderizarUsuarios();
  renderizarEquipes();
});

function renderizarEquipes() {
  const isMod = usuarioAtivo && (usuarioAtivo.papel === "STAFF" || usuarioAtivo.papel === "ADMIN");
  document.getElementById("equipes-body").innerHTML = equipes.map(eq => `
    <tr>
      <td>${eq.nome} ${eq.criadaPorStaff ? '<span class="badge STAFF">Oficial</span>' : ''}</td>
      <td>${(eq.membros || []).map(m => m.nome).join(", ")}</td>
      <td><span class="badge ${eq.status}">${eq.status}</span></td>
      <td>
        ${isMod && eq.status === "PENDENTE" ? `
          <button class="sm success" onclick="avaliarEquipe(${eq.id}, true)">Aprovar</button>
          <button class="sm danger" onclick="avaliarEquipe(${eq.id}, false)">Rejeitar</button>
        ` : "-"}
      </td>
    </tr>
  `).join("");
}

window.avaliarEquipe = async (equipeId, aprovar) => {
  await api(`/api/equipes/${equipeId}/avaliar`, {
    method: "PUT",
    body: JSON.stringify({ moderadorId: usuarioAtivo.id, aprovar })
  });
  carregarTudo();
};

document.getElementById("form-equipe").addEventListener("submit", async (e) => {
  e.preventDefault();
  const membrosIds = Array.from(document.getElementById("equipe-membros").selectedOptions).map(o => Number(o.value));
  await api("/api/equipes", {
    method: "POST",
    body: JSON.stringify({
      solicitanteId: usuarioAtivo.id,
      nome: document.getElementById("equipe-nome").value.trim(),
      membrosIds,
      criadaPorStaff: document.getElementById("equipe-oficial-staff").checked
    })
  });
  e.target.reset();
  carregarTudo();
});

function renderizarSeletorLigas() {
  const sel = document.getElementById("liga-ativa-select");
  const prev = sel.value;
  sel.innerHTML = ligas.map(l =>
    `<option value="${l.id}">${l.nome} — ${l.jogo} (${l.visibilidade} | ${l.modoParticipante})</option>`
  ).join("");
  if (prev && ligas.some(l => String(l.id) === prev)) sel.value = prev;
  carregarDetalhesLiga();
}

document.getElementById("liga-ativa-select").addEventListener("change", carregarDetalhesLiga);

async function carregarDetalhesLiga() {
  const ligaId = document.getElementById("liga-ativa-select").value;
  const liga = ligas.find(l => String(l.id) === ligaId);
  if (!liga) return;

  document.getElementById("liga-detalhes-box").innerHTML = `
    <strong>Jogo:</strong> ${liga.jogo} | <strong>Pontuação:</strong> ${liga.tipoCalculoPontos} (Inicial: ${liga.pontosIniciais})<br/>
    <strong>Visibilidade:</strong> ${liga.visibilidade} ${liga.visibilidade === "CONVITE" ? `(Código: <code>${liga.codigoConvite}</code>)` : ""}<br/>
    <strong>Ranks:</strong> ${liga.usarRanks ? `Ativo (${liga.modoPromocaoRank}, mín. ${liga.partidasMinimasRank} partidas)` : "Desativado"}<br/>
    <strong>API Key (Match Resolver):</strong> <code>${liga.apiKeyExterna}</code>
  `;

  document.getElementById("inscricao-convite").hidden = liga.visibilidade !== "CONVITE";

  const tempBox = document.getElementById("temporada-acoes-box");
  tempBox.hidden = !liga.usarTemporadas;
  if (liga.usarTemporadas) {
    document.getElementById("temporada-status-texto").textContent =
      `Temporada #${liga.numeroTemporadaAtual} (${liga.duracaoTemporadaDias} dias) — Fim previsto: ${new Date(liga.fimTemporadaAtual).toLocaleDateString("pt-BR")}` +
      (liga.ultimoVencedorTemporada ? ` | Último Campeão: ${liga.ultimoVencedorTemporada}` : "");
  }

  const pool = liga.modoParticipante === "SOLO"
    ? usuarios
    : equipes.filter(eq => eq.status === "APROVADA");
  document.getElementById("inscricao-competidor-select").innerHTML = pool.map(p =>
    `<option value="${p.id}">${p.nome}</option>`
  ).join("");

  const [classificacao, partidas] = await Promise.all([
    api(`/api/ligas/${ligaId}/classificacao`),
    api(`/api/ligas/${ligaId}/partidas`)
  ]);
  classificacaoAtual = classificacao;

  document.getElementById("classificacao-body").innerHTML = classificacao.map((c, idx) => `
    <tr>
      <td>${idx + 1}º</td>
      <td>${c.nomeCompetidor}</td>
      <td><strong>${c.pontos}</strong></td>
      <td><span class="badge">${liga.usarRanks ? c.rankAtual : "N/A"}</span></td>
      <td>${c.partidasJogadas}</td>
      <td>${c.vitorias}V / ${c.empates}E / ${c.derrotas}D</td>
    </tr>
  `).join("");

  const opts = classificacao.map(c => `<option value="${c.id}">${c.nomeCompetidor} (${c.pontos} pts)</option>`).join("");
  ["parear-a", "parear-b", "ext-a", "ext-b"].forEach(id => {
    document.getElementById(id).innerHTML = opts;
  });
  if (classificacao.length > 1) {
    document.getElementById("parear-b").selectedIndex = 1;
    document.getElementById("ext-b").selectedIndex = 1;
  }

  document.getElementById("api-curl-exemplo").textContent =
`POST /api/external/match-resolver
Header: X-API-KEY: ${liga.apiKeyExterna}
Body: { "inscricaoAId": ${classificacao[0]?.id || 1}, "inscricaoBId": ${classificacao[1]?.id || 2}, "vencedorInscricaoId": ${classificacao[0]?.id || 1} }`;

  const isMod = usuarioAtivo && (usuarioAtivo.papel === "STAFF" || usuarioAtivo.papel === "ADMIN");
  document.getElementById("partidas-body").innerHTML = partidas.map(p => `
    <tr>
      <td>${p.competidorA.nomeCompetidor} <strong>vs</strong> ${p.competidorB.nomeCompetidor}</td>
      <td><span class="badge ${p.status}">${p.status}</span></td>
      <td>${p.origemResolucao || "-"}</td>
      <td>
        ${p.status === "PENDENTE" ? `
          <button class="sm success" onclick="resolverPartida(${p.id}, ${p.competidorA.id}, '${isMod ? 'STAFF' : 'MANUAL'}')">Vitória ${p.competidorA.nomeCompetidor}</button>
          <button class="sm success" onclick="resolverPartida(${p.id}, ${p.competidorB.id}, '${isMod ? 'STAFF' : 'MANUAL'}')">Vitória ${p.competidorB.nomeCompetidor}</button>
          <button class="sm secondary" onclick="resolverPartida(${p.id}, null, '${isMod ? 'STAFF' : 'MANUAL'}')">Empate</button>
        ` : p.resumo}
      </td>
    </tr>
  `).join("");
}

document.getElementById("form-liga").addEventListener("submit", async (e) => {
  e.preventDefault();
  const faixasTexto = document.getElementById("liga-faixas").value;
  const faixasRank = faixasTexto.split(",").map(item => {
    const [nome, pts] = item.split(":");
    return { nomeRank: (nome || "").trim(), pontosMinimos: Number((pts || "0").trim()) };
  }).filter(f => f.nomeRank);

  await api("/api/ligas", {
    method: "POST",
    body: JSON.stringify({
      criadorId: usuarioAtivo.id,
      nome: document.getElementById("liga-nome").value.trim(),
      jogo: document.getElementById("liga-jogo").value.trim(),
      visibilidade: document.getElementById("liga-visibilidade").value,
      modoParticipante: document.getElementById("liga-participante").value,
      tipoCalculoPontos: document.getElementById("liga-calculo").value,
      pontosIniciais: Number(document.getElementById("liga-pontos-iniciais").value),
      usarRanks: document.getElementById("liga-usar-ranks").checked,
      partidasMinimasRank: Number(document.getElementById("liga-min-partidas").value),
      nomeRankInicial: document.getElementById("liga-rank-inicial").value.trim(),
      modoPromocaoRank: document.getElementById("liga-modo-promocao").value,
      faixasRank,
      usarTemporadas: document.getElementById("liga-usar-temporadas").checked,
      duracaoTemporadaDias: Number(document.getElementById("liga-dias-temporada").value)
    })
  });
  e.target.reset();
  document.getElementById("config-ranks-box").hidden = true;
  document.getElementById("config-temporadas-box").hidden = true;
  carregarTudo();
});

document.getElementById("form-inscricao").addEventListener("submit", async (e) => {
  e.preventDefault();
  const ligaId = document.getElementById("liga-ativa-select").value;
  await api(`/api/ligas/${ligaId}/inscrever`, {
    method: "POST",
    body: JSON.stringify({
      competidorId: Number(document.getElementById("inscricao-competidor-select").value),
      codigoConvite: document.getElementById("inscricao-convite").value
    })
  });
  document.getElementById("inscricao-convite").value = "";
  carregarDetalhesLiga();
});

document.getElementById("btn-encerrar-temporada").addEventListener("click", async () => {
  const ligaId = document.getElementById("liga-ativa-select").value;
  await api(`/api/ligas/${ligaId}/encerrar-temporada`, { method: "POST" });
  carregarTudo();
});

document.getElementById("form-parear").addEventListener("submit", async (e) => {
  e.preventDefault();
  const ligaId = document.getElementById("liga-ativa-select").value;
  await api(`/api/ligas/${ligaId}/partidas/parear`, {
    method: "POST",
    body: JSON.stringify({
      inscricaoAId: Number(document.getElementById("parear-a").value),
      inscricaoBId: Number(document.getElementById("parear-b").value)
    })
  });
  carregarDetalhesLiga();
});

document.getElementById("btn-parear-auto").addEventListener("click", async () => {
  const ligaId = document.getElementById("liga-ativa-select").value;
  await api(`/api/ligas/${ligaId}/partidas/parear`, { method: "POST", body: "{}" });
  carregarDetalhesLiga();
});

window.resolverPartida = async (partidaId, vencedorInscricaoId, origem) => {
  await api(`/api/partidas/${partidaId}/resolver`, {
    method: "POST",
    body: JSON.stringify({
      vencedorInscricaoId,
      origem,
      moderadorId: usuarioAtivo ? usuarioAtivo.id : null
    })
  });
  carregarDetalhesLiga();
};

document.getElementById("form-api-externa").addEventListener("submit", async (e) => {
  e.preventDefault();
  const ligaId = document.getElementById("liga-ativa-select").value;
  const liga = ligas.find(l => String(l.id) === ligaId);
  const aId = Number(document.getElementById("ext-a").value);
  const bId = Number(document.getElementById("ext-b").value);
  const res = document.getElementById("ext-vencedor").value;
  const vencedorInscricaoId = res === "A" ? aId : (res === "B" ? bId : null);

  await api("/api/external/match-resolver", {
    method: "POST",
    headers: { "X-API-KEY": liga.apiKeyExterna },
    body: JSON.stringify({ inscricaoAId: aId, inscricaoBId: bId, vencedorInscricaoId })
  });
  carregarDetalhesLiga();
});

carregarTudo();
