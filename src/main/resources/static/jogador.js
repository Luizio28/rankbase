const params = new URLSearchParams(location.search);
const usuarioLogado = getUsuarioLogado();
const alvoId = params.get("id") || (usuarioLogado ? String(usuarioLogado.id) : null);

async function initJogador() {
  if (!alvoId) {
    location.href = "players.html";
    return;
  }

  const queryVisitante = usuarioLogado ? `?visitanteId=${usuarioLogado.id}` : "";
  const perfil = await api(`/api/usuarios/${alvoId}/perfil${queryVisitante}`);

  document.getElementById("jogador-nome").textContent = perfil.nome;
  document.getElementById("jogador-meta").innerHTML =
    `Cargo: <span class="badge ${perfil.papel}">${perfil.papel}</span> • ` +
    `Perfil: <span class="badge ${perfil.perfilPrivado ? "PRIVADA" : "PUBLICA"}">${perfil.perfilPrivado ? "Privado" : "Público"}</span>`;

  const isDono = usuarioLogado && String(usuarioLogado.id) === String(perfil.id);
  const privBox = document.getElementById("jogador-privacidade-box");
  if (isDono) {
    privBox.hidden = false;
    const chk = document.getElementById("toggle-perfil-privado");
    chk.checked = perfil.perfilPrivado;
    chk.addEventListener("change", async () => {
      await api(`/api/usuarios/${perfil.id}/privacidade`, {
        method: "PUT",
        body: JSON.stringify({ perfilPrivado: chk.checked })
      });
      await initJogador();
    });
  }

  document.getElementById("jogador-privado-aviso").hidden = !perfil.oculto;

  const container = document.getElementById("jogador-ligas-container");
  if (!perfil.ligas || !perfil.ligas.length) {
    container.innerHTML = `<div class="card"><p class="muted">Este jogador ainda não participa de nenhuma liga.</p></div>`;
    return;
  }

  container.innerHTML = perfil.ligas.map(l => {
    const histHtml = perfil.oculto
      ? `<p class="muted">Histórico oculto por privacidade do perfil.</p>`
      : (l.historico && l.historico.length
          ? `<table>
               <thead>
                 <tr>
                   <th>Adversário</th>
                   <th>Resultado</th>
                   <th>Detalhes</th>
                 </tr>
               </thead>
               <tbody>
                 ${l.historico.map(h => `
                   <tr>
                     <td>${h.adversario}</td>
                     <td><span class="badge ${h.resultado}">${h.resultado}</span></td>
                     <td class="muted">${h.resumo}</td>
                   </tr>
                 `).join("")}
               </tbody>
             </table>`
          : `<p class="muted">Nenhuma partida finalizada nesta liga ainda.</p>`);

    return `
      <div class="card">
        <div class="card-header">
          <div>
            <h3><a href="ligas.html?ligaId=${l.ligaId}">${l.nomeLiga}</a> <span class="badge ${l.visibilidade}">${l.visibilidade}</span></h3>
            <span class="muted">Jogo: ${l.jogo}</span>
          </div>
          <div>
            <span class="badge">Pontos na liga: ${perfil.oculto ? "Oculto" : l.pontos}</span>
            <span class="badge">Rank: ${l.rankAtual}</span>
          </div>
        </div>
        <div class="muted" style="margin-bottom: 0.75rem;">
          Partidas: <strong>${perfil.oculto ? "-" : l.partidasJogadas}</strong> •
          Vitórias: <strong>${perfil.oculto ? "-" : l.vitorias}</strong> •
          Empates: <strong>${perfil.oculto ? "-" : l.empates}</strong> •
          Derrotas: <strong>${perfil.oculto ? "-" : l.derrotas}</strong>
        </div>
        ${histHtml}
      </div>
    `;
  }).join("");
}

initJogador();
