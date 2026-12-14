const adminUser = exigirStaffOuAdmin();
let ligas = [];

async function carregarLigasAdmin() {
  if (!adminUser) return;
  ligas = await api("/api/ligas");
  renderLigasAdmin();
}

function renderLigasAdmin() {
  const busca = document.getElementById("busca-liga-admin").value.trim().toLowerCase();
  const sel = document.getElementById("admin-liga-select");
  const prev = sel.value;

  const filtradas = ligas.filter(l =>
    l.nome.toLowerCase().includes(busca) || l.jogo.toLowerCase().includes(busca)
  );

  sel.innerHTML = filtradas.map(l =>
    `<option value="${l.id}">${l.nome} — ${l.jogo} (${l.visibilidade})</option>`
  ).join("");

  if (prev && filtradas.some(l => String(l.id) === prev)) {
    sel.value = prev;
  }
  preencherEditorLiga();
}

async function preencherEditorLiga() {
  const ligaId = document.getElementById("admin-liga-select").value;
  const liga = ligas.find(l => String(l.id) === String(ligaId));
  const tbody = document.getElementById("admin-inscricoes-body");

  if (!liga) {
    tbody.innerHTML = "";
    return;
  }

  document.getElementById("edit-liga-nome").value = liga.nome;
  document.getElementById("edit-liga-jogo").value = liga.jogo;
  document.getElementById("edit-liga-visibilidade").value = liga.visibilidade;
  document.getElementById("edit-liga-codigo").value = liga.codigoConvite || "";
  document.getElementById("edit-liga-calculo").value = liga.tipoCalculoPontos;
  document.getElementById("edit-liga-pontos").value = liga.pontosIniciais;

  const inscricoes = await api(`/api/ligas/${liga.id}/classificacao`);
  tbody.innerHTML = inscricoes.map(i => `
    <tr>
      <td>${i.nomeCompetidor}</td>
      <td><strong>${i.pontos}</strong></td>
      <td>${i.rankAtual}</td>
      <td class="inline-form" style="border:0;">
        <input type="number" id="pts-input-${i.id}" value="${i.pontos}" min="0" style="width: 100px;" />
        <button class="sm" type="button" onclick="salvarPontos(${i.id})">Salvar Pontos</button>
      </td>
    </tr>
  `).join("");
}

window.salvarPontos = async (inscricaoId) => {
  const novosPontos = Number(document.getElementById(`pts-input-${inscricaoId}`).value);
  await api(`/api/inscricoes/${inscricaoId}/pontos`, {
    method: "PUT",
    body: JSON.stringify({ moderadorId: adminUser.id, novosPontos })
  });
  await preencherEditorLiga();
};

document.getElementById("form-editar-liga-admin").addEventListener("submit", async (e) => {
  e.preventDefault();
  const ligaId = document.getElementById("admin-liga-select").value;
  await api(`/api/ligas/${ligaId}/admin`, {
    method: "PUT",
    body: JSON.stringify({
      moderadorId: adminUser.id,
      nome: document.getElementById("edit-liga-nome").value.trim(),
      jogo: document.getElementById("edit-liga-jogo").value.trim(),
      visibilidade: document.getElementById("edit-liga-visibilidade").value,
      codigoConvite: document.getElementById("edit-liga-codigo").value.trim() || null,
      tipoCalculoPontos: document.getElementById("edit-liga-calculo").value,
      pontosIniciais: Number(document.getElementById("edit-liga-pontos").value)
    })
  });
  ligas = await api("/api/ligas");
  renderLigasAdmin();
});

document.getElementById("btn-excluir-liga-admin").addEventListener("click", async () => {
  const ligaId = document.getElementById("admin-liga-select").value;
  if (!ligaId) return;
  await api(`/api/ligas/${ligaId}?moderadorId=${adminUser.id}`, { method: "DELETE" });
  ligas = await api("/api/ligas");
  renderLigasAdmin();
});

document.getElementById("busca-liga-admin").addEventListener("input", renderLigasAdmin);
document.getElementById("admin-liga-select").addEventListener("change", preencherEditorLiga);

carregarLigasAdmin();
