let usuarios = [];
let ligas = [];
let inscricoes = [];

async function initPlayers() {
  [usuarios, ligas, inscricoes] = await Promise.all([
    api("/api/usuarios"),
    api("/api/ligas"),
    api("/api/inscricoes")
  ]);

  const ligaSel = document.getElementById("filtro-player-liga");
  ligaSel.innerHTML = `<option value="">Todas as ligas</option>` + ligas.map(l =>
    `<option value="${l.id}">${l.nome}</option>`
  ).join("");

  const jogosUnicos = Array.from(new Set(ligas.map(l => l.jogo).filter(Boolean)));
  const jogoSel = document.getElementById("filtro-player-jogo");
  jogoSel.innerHTML = `<option value="">Todos os jogos</option>` + jogosUnicos.map(j =>
    `<option value="${j}">${j}</option>`
  ).join("");

  renderPlayers();
}

function renderPlayers() {
  const nomeBusca = document.getElementById("filtro-player-nome").value.trim().toLowerCase();
  const ligaFiltro = document.getElementById("filtro-player-liga").value;
  const jogoFiltro = document.getElementById("filtro-player-jogo").value;

  const filtrados = usuarios.filter(u => {
    const matchNome = u.nome.toLowerCase().includes(nomeBusca);
    const inscsUser = inscricoes.filter(i => i.usuario && i.usuario.id === u.id);

    const matchLiga = !ligaFiltro || inscsUser.some(i => i.liga && String(i.liga.id) === ligaFiltro);
    const matchJogo = !jogoFiltro || inscsUser.some(i => i.liga && i.liga.jogo === jogoFiltro);
    return matchNome && matchLiga && matchJogo;
  });

  document.getElementById("tabela-players").innerHTML = filtrados.map(u => {
    const inscsUser = inscricoes.filter(i => i.usuario && i.usuario.id === u.id);
    const nomesLigas = inscsUser.map(i => i.liga?.nome).filter(Boolean);
    const jogosPlayer = Array.from(new Set(inscsUser.map(i => i.liga?.jogo).filter(Boolean)));

    return `
      <tr>
        <td><a href="jogador.html?id=${u.id}"><strong>${u.nome}</strong></a></td>
        <td>${nomesLigas.length ? nomesLigas.join(", ") : '<span class="muted">Nenhuma liga</span>'}</td>
        <td>${jogosPlayer.length ? jogosPlayer.join(", ") : '<span class="muted">-</span>'}</td>
        <td><span class="badge ${u.perfilPrivado ? "PRIVADA" : "PUBLICA"}">${u.perfilPrivado ? "Privado" : "Público"}</span></td>
      </tr>
    `;
  }).join("") || `<tr><td colspan="4" class="muted">Nenhum player encontrado.</td></tr>`;
}

document.getElementById("filtro-player-nome").addEventListener("input", renderPlayers);
document.getElementById("filtro-player-liga").addEventListener("change", renderPlayers);
document.getElementById("filtro-player-jogo").addEventListener("change", renderPlayers);

initPlayers();
