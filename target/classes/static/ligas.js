const usuario = getUsuarioLogado();
let ligas = [];
let inscricoes = [];
let usuarios = [];
let equipes = [];
let ligaSelecionadaId = null;

function ehOrganizadorLiga(liga, user) {
  if (!liga || !user) return false;
  if (podeModerar(user)) return true;
  if (liga.criador && liga.criador.id === user.id) return true;
  return Array.isArray(liga.organizadores) && liga.organizadores.some(o => o.id === user.id);
}

function ehCriadorLiga(liga, user) {
  if (!liga || !user) return false;
  if (user.papel === "ADMIN") return true;
  return liga.criador && liga.criador.id === user.id;
}

async function initLigas() {
  const btnCriar = document.getElementById("btn-ir-criar-liga");
  if (!usuario) {
    btnCriar.href = "login.html?motivo=auth&redirect=criar-liga.html";
  }

  const requests = [api("/api/ligas"), api("/api/inscricoes")];
  if (usuario) {
    requests.push(api("/api/usuarios"), api("/api/equipes"));
  }

  const res = await Promise.all(requests);
  ligas = res[0];
  inscricoes = res[1];
  if (usuario) {
    usuarios = res[2];
    equipes = res[3];
  }

  const jogosUnicos = Array.from(new Set(ligas.map(l => l.jogo).filter(Boolean)));
  const jogoSel = document.getElementById("filtro-liga-jogo");
  const params = new URLSearchParams(location.search);
  const jogoQuery = params.get("jogo") || "";
  jogoSel.innerHTML = `<option value="">Todos os jogos</option>` + jogosUnicos.map(j =>
    `<option value="${j}" ${j === jogoQuery ? "selected" : ""}>${j}</option>`
  ).join("");

  renderListaLigas();

  const ligaQuery = params.get("ligaId");
  if (ligaQuery && ligas.some(l => String(l.id) === String(ligaQuery))) {
    await selecionarLiga(Number(ligaQuery));
  }
}

function renderListaLigas() {
  const nomeBusca = document.getElementById("filtro-liga-nome").value.trim().toLowerCase();
  const jogoBusca = document.getElementById("filtro-liga-jogo").value;
  const partBusca = document.getElementById("filtro-liga-participante").value.trim().toLowerCase();

  const filtradas = ligas.filter(l => {
    const matchNome = l.nome.toLowerCase().includes(nomeBusca);
    const matchJogo = !jogoBusca || l.jogo === jogoBusca;
    const partsLiga = inscricoes.filter(i => i.liga && i.liga.id === l.id);
    const matchPart = !partBusca || partsLiga.some(i => (i.nomeCompetidor || "").toLowerCase().includes(partBusca));
    return matchNome && matchJogo && matchPart;
  });

  const box = document.getElementById("lista-ligas-filtradas");
  if (!filtradas.length) {
    box.innerHTML = `<p class="muted">Nenhuma liga encontrada com os filtros atuais.</p>`;
    return;
  }

  box.innerHTML = filtradas.map(l => {
    const qtdParts = inscricoes.filter(i => i.liga && i.liga.id === l.id).length;
    return `
      <div class="liga-item">
        <div>
          <strong>${l.nome}</strong> <span class="badge ${l.visibilidade}">${l.visibilidade}</span>
          <div class="muted">Jogo: ${l.jogo} • Formato: ${l.modoParticipante} • Pontos: ${l.tipoCalculoPontos} • Participantes: ${qtdParts}</div>
        </div>
        <button class="sm" type="button" onclick="selecionarLiga(${l.id})">Ver Liga / Entrar</button>
      </div>
    `;
  }).join("");
}

window.selecionarLiga = async (ligaId) => {
  ligaSelecionadaId = ligaId;
  const liga = ligas.find(l => l.id === ligaId);
  if (!liga) return;

  const card = document.getElementById("detalhe-liga-card");
  card.hidden = false;
  document.getElementById("liga-selecionada-titulo").textContent = `${liga.nome} — ${liga.jogo}`;
  document.getElementById("liga-selecionada-badges").innerHTML =
    `<span class="badge ${liga.visibilidade}">${liga.visibilidade}</span> <span class="badge">${liga.modoParticipante}</span>`;

  const isPrivada = liga.visibilidade === "PRIVADA";
  const isOrg = ehOrganizadorLiga(liga, usuario);
  const isCriador = ehCriadorLiga(liga, usuario);
  const podeVerCodigo = usuario && isPrivada && isOrg;

  document.getElementById("liga-selecionada-info").innerHTML = `
    <strong>Criador:</strong> ${liga.criador ? liga.criador.nome : "-"} •
    <strong>Sistema de Pontos:</strong> ${liga.tipoCalculoPontos} (Inicial: ${liga.pontosIniciais}) •
    <strong>Ranks:</strong> ${liga.usarRanks ? `Ativo (${liga.modoPromocaoRank}, mín. ${liga.partidasMinimasRank} partidas)` : "Desativado"}
    ${podeVerCodigo ? `<br/><strong>Código de Convite:</strong> <code>${liga.codigoConvite}</code>` : ""}
  `;

  const orgBox = document.getElementById("organizadores-box");
  orgBox.hidden = false;
  const listaOrgs = Array.isArray(liga.organizadores) && liga.organizadores.length
    ? liga.organizadores
    : (liga.criador ? [liga.criador] : []);

  document.getElementById("lista-organizadores").innerHTML = listaOrgs.map(o => {
    const ehCriadorDeste = liga.criador && liga.criador.id === o.id;
    const podeRemover = isCriador && !ehCriadorDeste;
    return `
      <span class="chip">
        ${o.nome} ${ehCriadorDeste ? "<strong>(Criador)</strong>" : "(Organizador)"}
        ${podeRemover ? `<button type="button" class="sm danger" style="margin-left:0.4rem; padding:0.1rem 0.4rem;" onclick="removerOrganizador(${liga.id}, ${o.id})">×</button>` : ""}
      </span>
    `;
  }).join("");

  const formAddOrg = document.getElementById("form-add-organizador");
  if (isCriador && usuarios.length) {
    formAddOrg.hidden = false;
    const jaOrgIds = new Set(listaOrgs.map(o => o.id));
    const candidatos = usuarios.filter(u => !jaOrgIds.has(u.id));
    document.getElementById("novo-organizador-select").innerHTML = candidatos.length
      ? candidatos.map(u => `<option value="${u.id}">${u.nome} (${u.email})</option>`).join("")
      : `<option value="">Todos já são organizadores</option>`;
    formAddOrg.onsubmit = async (e) => {
      e.preventDefault();
      const selVal = document.getElementById("novo-organizador-select").value;
      if (!selVal) return;
      await api(`/api/ligas/${liga.id}/organizadores`, {
        method: "POST",
        body: JSON.stringify({ criadorId: usuario.id, usuarioId: Number(selVal) })
      });
      ligas = await api("/api/ligas");
      await selecionarLiga(liga.id);
    };
  } else {
    formAddOrg.hidden = true;
  }

  const formInsc = document.getElementById("form-inscricao");
  if (!usuario) {
    formInsc.innerHTML = `<a class="btn sm" href="login.html?motivo=auth&redirect=${encodeURIComponent("ligas.html?ligaId=" + liga.id)}">Faça login para entrar nesta liga</a>`;
  } else {
    formInsc.innerHTML = `
      <select id="inscricao-competidor-select" required></select>
      <input type="text" id="inscricao-convite" placeholder="Código de convite (liga privada)" ${isPrivada ? "" : "hidden"} />
      <button type="submit">Entrar na Liga</button>
    `;
    const pool = liga.modoParticipante === "SOLO"
      ? (podeModerar(usuario) ? usuarios : usuarios.filter(u => u.id === usuario.id))
      : equipes.filter(eq => eq.status === "APROVADA");
    document.getElementById("inscricao-competidor-select").innerHTML = pool.map(p =>
      `<option value="${p.id}">${p.nome}</option>`
    ).join("");
    formInsc.onsubmit = async (e) => {
      e.preventDefault();
      await api(`/api/ligas/${liga.id}/inscrever`, {
        method: "POST",
        body: JSON.stringify({
          competidorId: Number(document.getElementById("inscricao-competidor-select").value),
          codigoConvite: document.getElementById("inscricao-convite").value
        })
      });
      inscricoes = await api("/api/inscricoes");
      renderListaLigas();
      await selecionarLiga(liga.id);
    };
  }

  const tempBox = document.getElementById("temporada-acoes-box");
  tempBox.hidden = !liga.usarTemporadas;
  if (liga.usarTemporadas) {
    document.getElementById("temporada-status-texto").textContent =
      `Temporada #${liga.numeroTemporadaAtual} (${liga.duracaoTemporadaDias} dias)` +
      (liga.ultimoVencedorTemporada ? ` • Último Campeão: ${liga.ultimoVencedorTemporada}` : "");
    document.getElementById("btn-encerrar-temporada").onclick = async () => {
      if (!usuario) {
        location.href = `login.html?motivo=auth&redirect=${encodeURIComponent("ligas.html?ligaId=" + liga.id)}`;
        return;
      }
      await api(`/api/ligas/${liga.id}/encerrar-temporada`, { method: "POST" });
      ligas = await api("/api/ligas");
      await selecionarLiga(liga.id);
    };
  }

  document.getElementById("th-acoes-participante").hidden = !isOrg;
  const classificacao = await api(`/api/ligas/${liga.id}/classificacao`);
  const colspan = isOrg ? 7 : 6;
  document.getElementById("classificacao-body").innerHTML = classificacao.map((c, idx) => `
    <tr>
      <td>${idx + 1}º</td>
      <td>${c.usuario ? `<a href="jogador.html?id=${c.usuario.id}">${c.nomeCompetidor}</a>` : c.nomeCompetidor}</td>
      <td><strong>${c.pontos}</strong></td>
      <td><span class="badge">${liga.usarRanks ? c.rankAtual : "N/A"}</span></td>
      <td>${c.partidasJogadas}</td>
      <td>${c.vitorias}V / ${c.empates}E / ${c.derrotas}D</td>
      ${isOrg ? `<td><button type="button" class="sm danger" onclick="removerParticipante(${liga.id}, ${c.id})">Remover</button></td>` : ""}
    </tr>
  `).join("") || `<tr><td colspan="${colspan}" class="muted">Nenhum participante inscrito ainda.</td></tr>`;
};

window.removerOrganizador = async (ligaId, usuarioId) => {
  await api(`/api/ligas/${ligaId}/organizadores/${usuarioId}?criadorId=${usuario.id}`, {
    method: "DELETE"
  });
  ligas = await api("/api/ligas");
  await selecionarLiga(ligaId);
};

window.removerParticipante = async (ligaId, inscricaoId) => {
  await api(`/api/ligas/${ligaId}/inscricoes/${inscricaoId}?atorId=${usuario.id}`, {
    method: "DELETE"
  });
  inscricoes = await api("/api/inscricoes");
  renderListaLigas();
  await selecionarLiga(ligaId);
};

document.getElementById("filtro-liga-nome").addEventListener("input", renderListaLigas);
document.getElementById("filtro-liga-jogo").addEventListener("change", renderListaLigas);
document.getElementById("filtro-liga-participante").addEventListener("input", renderListaLigas);

initLigas();
