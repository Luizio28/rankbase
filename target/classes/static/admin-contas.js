const adminUser = exigirStaffOuAdmin();
let contas = [];

async function carregarContasAdmin() {
  if (!adminUser) return;
  contas = await api("/api/usuarios");
  renderContasAdmin();
}

function renderContasAdmin() {
  const busca = document.getElementById("busca-conta-admin").value.trim().toLowerCase();
  const papelFiltro = document.getElementById("filtro-papel-admin").value;
  const isAdmin = adminUser.papel === "ADMIN";

  const filtradas = contas.filter(c => {
    const matchTexto = c.nome.toLowerCase().includes(busca) || c.email.toLowerCase().includes(busca);
    const matchPapel = !papelFiltro || c.papel === papelFiltro;
    return matchTexto && matchPapel;
  });

  document.getElementById("admin-contas-body").innerHTML = filtradas.map(c => `
    <tr>
      <td>${c.id}</td>
      <td><a href="jogador.html?id=${c.id}">${c.nome}</a></td>
      <td>${c.email}</td>
      <td><span class="badge ${c.papel}">${c.papel}</span></td>
      <td class="inline-form" style="border:0;">
        ${isAdmin ? `
          <select onchange="alterarPapel(${c.id}, this.value)">
            <option value="USUARIO" ${c.papel === "USUARIO" ? "selected" : ""}>USUARIO</option>
            <option value="STAFF" ${c.papel === "STAFF" ? "selected" : ""}>STAFF</option>
            <option value="ADMIN" ${c.papel === "ADMIN" ? "selected" : ""}>ADMIN</option>
          </select>
          ${c.id !== adminUser.id ? `<button class="sm danger" onclick="excluirConta(${c.id})">Excluir</button>` : ""}
        ` : `<span class="muted">Visualização (Staff)</span>`}
      </td>
    </tr>
  `).join("");
}

window.alterarPapel = async (alvoId, papel) => {
  await api(`/api/usuarios/${alvoId}/papel`, {
    method: "PUT",
    body: JSON.stringify({ atorId: adminUser.id, papel })
  });
  if (alvoId === adminUser.id) {
    setUsuarioLogado({ ...adminUser, papel });
    location.reload();
    return;
  }
  await carregarContasAdmin();
};

window.excluirConta = async (alvoId) => {
  await api(`/api/usuarios/${alvoId}?atorId=${adminUser.id}`, { method: "DELETE" });
  await carregarContasAdmin();
};

document.getElementById("busca-conta-admin").addEventListener("input", renderContasAdmin);
document.getElementById("filtro-papel-admin").addEventListener("change", renderContasAdmin);

carregarContasAdmin();
