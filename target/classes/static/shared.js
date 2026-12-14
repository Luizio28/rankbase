const SESSION_KEY = "rankbase_usuario_logado";

function getUsuarioLogado() {
  try {
    const raw = localStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch (_) {
    return null;
  }
}

function setUsuarioLogado(user) {
  if (user) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(user));
  } else {
    localStorage.removeItem(SESSION_KEY);
  }
}

function logoutUsuario() {
  setUsuarioLogado(null);
  location.href = "index.html";
}

function podeModerar(user) {
  return !!user && (user.papel === "STAFF" || user.papel === "ADMIN");
}

function exigirLogin(destinoAtual) {
  const u = getUsuarioLogado();
  if (!u) {
    const red = encodeURIComponent(destinoAtual || location.pathname.split("/").pop() || "ligas.html");
    location.href = `login.html?motivo=auth&redirect=${red}`;
    return null;
  }
  return u;
}

function exigirStaffOuAdmin() {
  const u = exigirLogin("admin.html");
  if (!u) return null;
  if (!podeModerar(u)) {
    location.href = "index.html";
    return null;
  }
  return u;
}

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

function renderTopbar() {
  const page = location.pathname.split("/").pop() || "index.html";
  const user = getUsuarioLogado();
  const isStaff = podeModerar(user);
  const isAdminPage = ["admin.html", "admin-contas.html", "admin-ligas.html"].includes(page);
  const isLigasPage = ["ligas.html", "criar-liga.html"].includes(page);

  const links = [
    { href: "index.html", label: "Início", active: page === "index.html", show: true },
    { href: "players.html", label: "Players", active: ["players.html", "jogador.html"].includes(page), show: true },
    { href: "ligas.html", label: "Ligas", active: isLigasPage, show: true },
    { href: "resolver.html", label: "Match Resolver", active: page === "resolver.html", show: !!user },
    { href: "equipes.html", label: "Equipes", active: page === "equipes.html", show: !!user },
    { href: "admin.html", label: "Staff / Admin", active: isAdminPage, show: isStaff }
  ];

  const navHtml = links
    .filter(l => l.show)
    .map(l => `<a class="nav-link ${l.active ? "active" : ""}" href="${l.href}">${l.label}</a>`)
    .join("");

  const sessionHtml = user
    ? `<a class="nav-link ${page === "jogador.html" ? "active" : ""}" href="jogador.html?id=${user.id}">Meu Perfil</a>
       <span><strong>${user.nome}</strong> <span class="badge ${user.papel}">${user.papel}</span></span>
       <button class="sm secondary" type="button" onclick="logoutUsuario()">Sair</button>`
    : `<a class="nav-link ${page === "login.html" ? "active" : ""}" href="login.html">Login</a>
       <a class="nav-link ${page === "registro.html" ? "active" : ""}" href="registro.html">Registro</a>`;

  document.getElementById("topbar").innerHTML = `
    <header>
      <div class="brand">
        <a href="index.html"><h1>RankBase</h1></a>
      </div>
      <nav class="nav-links">${navHtml}</nav>
      <div class="session-bar">${sessionHtml}</div>
    </header>
  `;
}

renderTopbar();
