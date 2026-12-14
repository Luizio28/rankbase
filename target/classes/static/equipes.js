const usuario = exigirLogin("equipes.html");

async function carregarEquipesPage() {
  if (!usuario) return;
  document.getElementById("equipe-staff-flag-box").hidden = !podeModerar(usuario);

  const [usuarios, equipes] = await Promise.all([
    api("/api/usuarios"),
    api("/api/equipes")
  ]);

  document.getElementById("equipe-membros").innerHTML = usuarios.map(u =>
    `<option value="${u.id}">${u.nome} (${u.papel})</option>`
  ).join("");

  const isMod = podeModerar(usuario);
  document.getElementById("equipes-body").innerHTML = equipes.map(eq => `
    <tr>
      <td>${eq.nome} ${eq.criadaPorStaff ? '<span class="badge STAFF">Oficial</span>' : ''}</td>
      <td>${(eq.membros || []).map(m => m.nome).join(", ")}</td>
      <td><span class="badge ${eq.status}">${eq.status}</span></td>
      <td class="inline-form" style="border:0;">
        ${isMod && eq.status === "PENDENTE" ? `
          <button class="sm success" onclick="avaliarEquipe(${eq.id}, true)">Aprovar</button>
          <button class="sm warning" onclick="avaliarEquipe(${eq.id}, false)">Rejeitar</button>
        ` : ""}
        ${isMod ? `<button class="sm danger" onclick="excluirEquipe(${eq.id})">Excluir</button>` : (!isMod ? "-" : "")}
      </td>
    </tr>
  `).join("");
}

window.avaliarEquipe = async (equipeId, aprovar) => {
  await api(`/api/equipes/${equipeId}/avaliar`, {
    method: "PUT",
    body: JSON.stringify({ moderadorId: usuario.id, aprovar })
  });
  await carregarEquipesPage();
};

window.excluirEquipe = async (equipeId) => {
  await api(`/api/equipes/${equipeId}?moderadorId=${usuario.id}`, { method: "DELETE" });
  await carregarEquipesPage();
};

document.getElementById("form-equipe").addEventListener("submit", async (e) => {
  e.preventDefault();
  const membrosIds = Array.from(document.getElementById("equipe-membros").selectedOptions).map(o => Number(o.value));
  await api("/api/equipes", {
    method: "POST",
    body: JSON.stringify({
      solicitanteId: usuario.id,
      nome: document.getElementById("equipe-nome").value.trim(),
      membrosIds,
      criadaPorStaff: document.getElementById("equipe-oficial-staff").checked
    })
  });
  e.target.reset();
  await carregarEquipesPage();
});

carregarEquipesPage();
