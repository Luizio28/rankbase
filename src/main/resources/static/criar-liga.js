const usuario = exigirLogin("criar-liga.html");

document.getElementById("liga-visibilidade").addEventListener("change", (e) => {
  document.getElementById("liga-convite-box").hidden = e.target.value !== "PRIVADA";
});
document.getElementById("liga-usar-ranks").addEventListener("change", (e) => {
  document.getElementById("config-ranks-box").hidden = !e.target.checked;
});
document.getElementById("liga-usar-temporadas").addEventListener("change", (e) => {
  document.getElementById("config-temporadas-box").hidden = !e.target.checked;
});

document.getElementById("form-liga").addEventListener("submit", async (e) => {
  e.preventDefault();
  if (!usuario) return;

  const faixasRank = document.getElementById("liga-faixas").value.split(",").map(item => {
    const [nome, pts] = item.split(":");
    return { nomeRank: (nome || "").trim(), pontosMinimos: Number((pts || "0").trim()) };
  }).filter(f => f.nomeRank);

  const criada = await api("/api/ligas", {
    method: "POST",
    body: JSON.stringify({
      criadorId: usuario.id,
      nome: document.getElementById("liga-nome").value.trim(),
      jogo: document.getElementById("liga-jogo").value.trim(),
      visibilidade: document.getElementById("liga-visibilidade").value,
      codigoConvite: document.getElementById("liga-codigo-convite").value.trim() || null,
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

  location.href = `ligas.html?ligaId=${criada.id}`;
});
