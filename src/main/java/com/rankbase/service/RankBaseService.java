package com.rankbase.service;

import com.rankbase.domain.*;
import com.rankbase.domain.Enums.*;
import com.rankbase.repository.*;
import com.rankbase.scoring.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class RankBaseService {

    private final UsuarioRepo usuarioRepo;
    private final EquipeRepo equipeRepo;
    private final LigaRepo ligaRepo;
    private final FaixaRankRepo faixaRankRepo;
    private final InscricaoLigaRepo inscricaoRepo;
    private final PartidaRepo partidaRepo;

    public RankBaseService(UsuarioRepo usuarioRepo, EquipeRepo equipeRepo, LigaRepo ligaRepo,
                           FaixaRankRepo faixaRankRepo, InscricaoLigaRepo inscricaoRepo,
                           PartidaRepo partidaRepo) {
        this.usuarioRepo = usuarioRepo;
        this.equipeRepo = equipeRepo;
        this.ligaRepo = ligaRepo;
        this.faixaRankRepo = faixaRankRepo;
        this.inscricaoRepo = inscricaoRepo;
        this.partidaRepo = partidaRepo;
    }

    public boolean podeGerirLiga(Liga liga, Usuario usuario) {
        if (liga == null || usuario == null) return false;
        return liga.isOrganizador(usuario.getId()) || usuario.podeModerar();
    }

    public void exigirGestaoLiga(Liga liga, Long atorId, String acao) {
        if (atorId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É necessário informar o usuário para " + acao + ".");
        }
        Usuario ator = buscarUsuario(atorId);
        if (!podeGerirLiga(liga, ator)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Apenas organizadores da liga, Staff ou Admin podem " + acao + ".");
        }
    }

    public void exigirCriadorLiga(Liga liga, Long atorId, String acao) {
        if (atorId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É necessário informar o usuário para " + acao + ".");
        }
        Usuario ator = buscarUsuario(atorId);
        if (!liga.isCriador(ator.getId()) && ator.getPapel() != PapelUsuario.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Apenas o criador da liga (ou Admin) pode " + acao + ".");
        }
    }

    public Usuario registrarUsuario(String nome, String email, String senha) {
        if (usuarioRepo.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail já cadastrado.");
        }
        return usuarioRepo.save(new Usuario(nome, email, senha, PapelUsuario.USUARIO));
    }

    public Usuario autenticar(String email, String senha) {
        Usuario u = usuarioRepo.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas."));
        if (!u.getSenha().equals(senha)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
        }
        return u;
    }

    @Transactional
    public Usuario atualizarPrivacidadePerfil(Long usuarioId, boolean perfilPrivado) {
        Usuario u = buscarUsuario(usuarioId);
        u.setPerfilPrivado(perfilPrivado);
        return usuarioRepo.save(u);
    }

    public record HistoricoPartidaLigaDTO(
        Long partidaId,
        String adversario,
        String resultado,
        String resumo,
        LocalDateTime finalizadaEm
    ) {}

    public record ParticipacaoLigaJogadorDTO(
        Long ligaId,
        String nomeLiga,
        String jogo,
        VisibilidadeLiga visibilidade,
        int pontos,
        String rankAtual,
        int partidasJogadas,
        int vitorias,
        int empates,
        int derrotas,
        List<HistoricoPartidaLigaDTO> historico
    ) {}

    public record PerfilJogadorDTO(
        Long id,
        String nome,
        PapelUsuario papel,
        boolean perfilPrivado,
        boolean oculto,
        List<ParticipacaoLigaJogadorDTO> ligas
    ) {}

    public PerfilJogadorDTO obterPerfilJogador(Long alvoId, Long visitanteId) {
        Usuario alvo = buscarUsuario(alvoId);
        Usuario visitante = visitanteId != null ? usuarioRepo.findById(visitanteId).orElse(null) : null;

        boolean donoOuMod = visitante != null && (visitante.getId().equals(alvo.getId()) || visitante.podeModerar());
        boolean oculto = alvo.isPerfilPrivado() && !donoOuMod;

        List<InscricaoLiga> inscricoes = inscricaoRepo.findByUsuarioId(alvoId);
        List<ParticipacaoLigaJogadorDTO> participacoes = new ArrayList<>();

        for (InscricaoLiga insc : inscricoes) {
            Liga liga = insc.getLiga();
            boolean podeVerRegistrosLiga = !oculto || (visitante != null && podeGerirLiga(liga, visitante));
            List<HistoricoPartidaLigaDTO> hist = new ArrayList<>();
            if (podeVerRegistrosLiga) {
                List<Partida> partidasLiga = partidaRepo.findByLigaIdOrderByCriadoEmDesc(liga.getId());
                for (Partida p : partidasLiga) {
                    if (p.getStatus() != StatusPartida.FINALIZADA) continue;
                    InscricaoLiga a = p.getCompetidorA();
                    InscricaoLiga b = p.getCompetidorB();
                    boolean participouA = a != null && a.getId().equals(insc.getId());
                    boolean participouB = b != null && b.getId().equals(insc.getId());
                    if (!participouA && !participouB) continue;

                    String adversario = participouA
                        ? (b != null ? b.getNomeCompetidor() : "-")
                        : (a != null ? a.getNomeCompetidor() : "-");

                    String resultado;
                    if (p.getVencedorInscricaoId() == null) {
                        resultado = "EMPATE";
                    } else if (p.getVencedorInscricaoId().equals(insc.getId())) {
                        resultado = "VITORIA";
                    } else {
                        resultado = "DERROTA";
                    }

                    hist.add(new HistoricoPartidaLigaDTO(
                        p.getId(), adversario, resultado, p.getResumo(), p.getFinalizadaEm()
                    ));
                }
            }

            participacoes.add(new ParticipacaoLigaJogadorDTO(
                liga.getId(),
                liga.getNome(),
                liga.getJogo(),
                liga.getVisibilidade(),
                podeVerRegistrosLiga ? insc.getPontos() : 0,
                podeVerRegistrosLiga ? insc.getRankAtual() : "Privado",
                podeVerRegistrosLiga ? insc.getPartidasJogadas() : 0,
                podeVerRegistrosLiga ? insc.getVitorias() : 0,
                podeVerRegistrosLiga ? insc.getEmpates() : 0,
                podeVerRegistrosLiga ? insc.getDerrotas() : 0,
                hist
            ));
        }

        return new PerfilJogadorDTO(
            alvo.getId(),
            alvo.getNome(),
            alvo.getPapel(),
            alvo.isPerfilPrivado(),
            oculto,
            participacoes
        );
    }

    @Transactional
    public Usuario atualizarPapelUsuario(Long atorId, Long alvoId, PapelUsuario novoPapel) {
        Usuario ator = buscarUsuario(atorId);
        if (ator.getPapel() != PapelUsuario.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas ADMIN pode alterar cargos de contas.");
        }
        Usuario alvo = buscarUsuario(alvoId);
        alvo.setPapel(novoPapel);
        return usuarioRepo.save(alvo);
    }

    @Transactional
    public void excluirUsuario(Long atorId, Long alvoId) {
        Usuario ator = buscarUsuario(atorId);
        if (ator.getPapel() != PapelUsuario.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas ADMIN pode excluir contas.");
        }
        if (atorId.equals(alvoId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível excluir a própria conta ativa.");
        }
        Usuario alvo = buscarUsuario(alvoId);
        usuarioRepo.delete(alvo);
    }

    @Transactional
    public Equipe criarEquipe(Long solicitanteId, String nome, List<Long> membrosIds, boolean criadaPorStaff) {
        Usuario solicitante = buscarUsuario(solicitanteId);
        if (criadaPorStaff && !solicitante.podeModerar()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas Staff ou Admin pode definir equipes oficiais.");
        }
        Equipe equipe = new Equipe();
        equipe.setNome(nome);
        equipe.setCapitao(solicitante);
        equipe.setMembros(membrosIds != null ? usuarioRepo.findAllById(membrosIds) : List.of(solicitante));
        equipe.setCriadaPorStaff(criadaPorStaff);
        equipe.setStatus(criadaPorStaff ? StatusEquipe.APROVADA : StatusEquipe.PENDENTE);
        return equipeRepo.save(equipe);
    }

    @Transactional
    public Equipe avaliarEquipe(Long moderadorId, Long equipeId, boolean aprovar) {
        Usuario mod = buscarUsuario(moderadorId);
        if (!mod.podeModerar()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas Staff ou Admin pode aprovar/rejeitar equipes.");
        }
        Equipe equipe = equipeRepo.findById(equipeId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe não encontrada."));
        equipe.setStatus(aprovar ? StatusEquipe.APROVADA : StatusEquipe.REJEITADA);
        return equipeRepo.save(equipe);
    }

    @Transactional
    public void excluirEquipe(Long moderadorId, Long equipeId) {
        Usuario mod = buscarUsuario(moderadorId);
        if (!mod.podeModerar()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas Staff ou Admin pode excluir equipes.");
        }
        Equipe equipe = equipeRepo.findById(equipeId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe não encontrada."));
        equipeRepo.delete(equipe);
    }

    public record FaixaRankDTO(String nomeRank, int pontosMinimos) {}

    @Transactional
    public Liga criarLiga(Liga liga, List<FaixaRankDTO> faixas) {
        if (liga.getCriador() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "É necessário estar logado para criar uma liga.");
        }
        if (liga.getOrganizadores().stream().noneMatch(u -> u.getId().equals(liga.getCriador().getId()))) {
            liga.getOrganizadores().add(liga.getCriador());
        }
        if (liga.getVisibilidade() == VisibilidadeLiga.PRIVADA && (liga.getCodigoConvite() == null || liga.getCodigoConvite().isBlank())) {
            liga.setCodigoConvite(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        Liga salva = ligaRepo.save(liga);
        if (salva.isUsarRanks()) {
            if (faixas == null || faixas.isEmpty()) {
                faixaRankRepo.save(new FaixaRank(salva, "Rank E", 0, 1));
                faixaRankRepo.save(new FaixaRank(salva, "Rank D", 950, 2));
                faixaRankRepo.save(new FaixaRank(salva, "Rank C", 1050, 3));
                faixaRankRepo.save(new FaixaRank(salva, "Rank B", 1200, 4));
                faixaRankRepo.save(new FaixaRank(salva, "Rank A", 1400, 5));
            } else {
                faixas.sort(Comparator.comparingInt(FaixaRankDTO::pontosMinimos));
                int ordem = 1;
                for (FaixaRankDTO dto : faixas) {
                    faixaRankRepo.save(new FaixaRank(salva, dto.nomeRank(), dto.pontosMinimos(), ordem++));
                }
            }
        }
        return salva;
    }

    @Transactional
    public Liga adicionarOrganizador(Long criadorId, Long ligaId, Long novoOrganizadorId) {
        Liga liga = buscarLiga(ligaId);
        exigirCriadorLiga(liga, criadorId, "adicionar organizadores à liga");
        Usuario alvo = buscarUsuario(novoOrganizadorId);
        boolean jaExiste = liga.getOrganizadores().stream().anyMatch(u -> u.getId().equals(alvo.getId()));
        if (!jaExiste) {
            liga.getOrganizadores().add(alvo);
        }
        return ligaRepo.save(liga);
    }

    @Transactional
    public Liga removerOrganizador(Long criadorId, Long ligaId, Long organizadorId) {
        Liga liga = buscarLiga(ligaId);
        exigirCriadorLiga(liga, criadorId, "remover organizadores da liga");
        if (liga.isCriador(organizadorId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível remover o criador original da liga.");
        }
        liga.getOrganizadores().removeIf(u -> u.getId().equals(organizadorId));
        return ligaRepo.save(liga);
    }

    @Transactional
    public void removerParticipanteLiga(Long atorId, Long ligaId, Long inscricaoId) {
        Liga liga = buscarLiga(ligaId);
        exigirGestaoLiga(liga, atorId, "remover participantes da liga");
        InscricaoLiga insc = buscarInscricao(inscricaoId);
        if (!insc.getLiga().getId().equals(ligaId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Inscrição não pertence a esta liga.");
        }
        inscricaoRepo.delete(insc);
    }

    @Transactional
    public Liga editarLigaStaff(Long moderadorId, Long ligaId, String nome, String jogo,
                                VisibilidadeLiga visibilidade, String codigoConvite,
                                TipoCalculoPontos tipoCalculoPontos, int pontosIniciais) {
        Liga liga = buscarLiga(ligaId);
        exigirGestaoLiga(liga, moderadorId, "editar ligas");
        if (nome != null && !nome.isBlank()) liga.setNome(nome.trim());
        if (jogo != null && !jogo.isBlank()) liga.setJogo(jogo.trim());
        if (visibilidade != null) liga.setVisibilidade(visibilidade);
        if (liga.getVisibilidade() == VisibilidadeLiga.PRIVADA) {
            if (codigoConvite != null && !codigoConvite.isBlank()) {
                liga.setCodigoConvite(codigoConvite.trim().toUpperCase());
            } else if (liga.getCodigoConvite() == null || liga.getCodigoConvite().isBlank()) {
                liga.setCodigoConvite(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            }
        }
        if (tipoCalculoPontos != null) liga.setTipoCalculoPontos(tipoCalculoPontos);
        if (pontosIniciais >= 0) liga.setPontosIniciais(pontosIniciais);
        return ligaRepo.save(liga);
    }

    @Transactional
    public void excluirLigaStaff(Long moderadorId, Long ligaId) {
        Liga liga = buscarLiga(ligaId);
        exigirGestaoLiga(liga, moderadorId, "excluir ligas");
        List<Partida> partidas = partidaRepo.findByLigaIdOrderByCriadoEmDesc(ligaId);
        partidaRepo.deleteAll(partidas);
        List<InscricaoLiga> inscricoes = inscricaoRepo.findByLigaIdOrderByPontosDesc(ligaId);
        inscricaoRepo.deleteAll(inscricoes);
        List<FaixaRank> faixas = faixaRankRepo.findByLigaIdOrderByOrdemAsc(ligaId);
        faixaRankRepo.deleteAll(faixas);
        ligaRepo.delete(liga);
    }

    @Transactional
    public InscricaoLiga inscreverNaLiga(Long ligaId, Long competidorId, String codigoConvite) {
        Liga liga = buscarLiga(ligaId);
        if (liga.getVisibilidade() == VisibilidadeLiga.PRIVADA) {
            if (codigoConvite == null || !codigoConvite.trim().equalsIgnoreCase(liga.getCodigoConvite())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Código de convite inválido para esta liga privada.");
            }
        }

        InscricaoLiga inscricao = new InscricaoLiga();
        inscricao.setLiga(liga);
        inscricao.setPontos(liga.getPontosIniciais());
        inscricao.setRankAtual(liga.isUsarRanks() ? liga.getNomeRankInicial() : "-");

        if (liga.getModoParticipante() == ModoParticipante.SOLO) {
            if (inscricaoRepo.findByLigaIdAndUsuarioId(ligaId, competidorId).isPresent()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jogador já inscrito nesta liga.");
            }
            inscricao.setUsuario(buscarUsuario(competidorId));
        } else {
            if (inscricaoRepo.findByLigaIdAndEquipeId(ligaId, competidorId).isPresent()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Equipe já inscrita nesta liga.");
            }
            Equipe equipe = equipeRepo.findById(competidorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipe não encontrada."));
            if (equipe.getStatus() != StatusEquipe.APROVADA) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A equipe precisa ser aprovada pela Staff antes de competir.");
            }
            inscricao.setEquipe(equipe);
        }

        return inscricaoRepo.save(inscricao);
    }

    @Transactional
    public InscricaoLiga ajustarPontuacaoStaff(Long moderadorId, Long inscricaoId, int novosPontos) {
        InscricaoLiga insc = buscarInscricao(inscricaoId);
        exigirGestaoLiga(insc.getLiga(), moderadorId, "ajustar pontuação");
        insc.setPontos(Math.max(0, novosPontos));
        Liga liga = insc.getLiga();
        if (liga.isUsarRanks()) {
            atualizarRankPorFaixas(liga, insc, faixaRankRepo.findByLigaIdOrderByOrdemAsc(liga.getId()));
        }
        return inscricaoRepo.save(insc);
    }

    @Transactional
    public Liga encerrarTemporada(Long ligaId) {
        Liga liga = buscarLiga(ligaId);
        if (!liga.isUsarTemporadas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta liga não utiliza sistema de temporadas.");
        }

        List<InscricaoLiga> classificacao = inscricaoRepo.findByLigaIdOrderByPontosDesc(ligaId);
        List<FaixaRank> faixas = faixaRankRepo.findByLigaIdOrderByOrdemAsc(ligaId);

        if (!classificacao.isEmpty()) {
            InscricaoLiga campeao = classificacao.get(0);
            liga.setUltimoVencedorTemporada(
                "Temporada #" + liga.getNumeroTemporadaAtual() + ": " + campeao.getNomeCompetidor() + " (" + campeao.getPontos() + " pts)"
            );
        }

        for (InscricaoLiga insc : classificacao) {
            if (liga.isUsarRanks() && liga.getModoPromocaoRank() == ModoPromocaoRank.TEMPORADA) {
                atualizarRankPorFaixas(liga, insc, faixas);
            }
            insc.setPontos(liga.getPontosIniciais());
            insc.setPartidasJogadas(0);
            insc.setVitorias(0);
            insc.setDerrotas(0);
            insc.setEmpates(0);
        }

        inscricaoRepo.saveAll(classificacao);
        liga.setNumeroTemporadaAtual(liga.getNumeroTemporadaAtual() + 1);
        liga.setFimTemporadaAtual(LocalDateTime.now().plusDays(liga.getDuracaoTemporadaDias()));
        return ligaRepo.save(liga);
    }

    @Transactional
    public Partida parearPartida(Long ligaId, Long inscricaoAId, Long inscricaoBId, Long atorId) {
        Liga liga = buscarLiga(ligaId);
        exigirGestaoLiga(liga, atorId, "parear partidas");
        List<InscricaoLiga> inscritos = inscricaoRepo.findByLigaIdOrderByPontosDesc(ligaId);

        InscricaoLiga a;
        InscricaoLiga b;

        if (inscricaoAId != null && inscricaoBId != null) {
            if (inscricaoAId.equals(inscricaoBId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione dois competidores diferentes.");
            }
            a = buscarInscricao(inscricaoAId);
            b = buscarInscricao(inscricaoBId);
        } else {
            if (inscritos.size() < 2) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "É necessário ter ao menos 2 inscritos na liga.");
            }
            int idx = new Random().nextInt(inscritos.size() - 1);
            a = inscritos.get(idx);
            b = inscritos.get(idx + 1);
        }

        Partida partida = new Partida();
        partida.setLiga(liga);
        partida.setCompetidorA(a);
        partida.setCompetidorB(b);
        partida.setStatus(StatusPartida.PENDENTE);
        partida.setResumo("Aguardando resultado: " + a.getNomeCompetidor() + " vs " + b.getNomeCompetidor());
        return partidaRepo.save(partida);
    }

    @Transactional
    public Partida resolverPartida(Long partidaId, Long vencedorInscricaoId, String origem, Long moderadorId) {
        Partida partida = partidaRepo.findById(partidaId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partida não encontrada."));
        if (partida.getStatus() != StatusPartida.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas partidas PENDENTES podem ser resolvidas.");
        }

        Liga liga = partida.getLiga();
        exigirGestaoLiga(liga, moderadorId, "resolver partidas");

        InscricaoLiga a = partida.getCompetidorA();
        InscricaoLiga b = partida.getCompetidorB();

        int antesA = a.getPontos();
        int antesB = b.getPontos();
        String rankAntesA = a.getRankAtual();
        String rankAntesB = b.getRankAtual();

        double placarA;
        String resultadoA;
        if (vencedorInscricaoId == null) {
            placarA = 0.5;
            resultadoA = "EMPATE";
            a.setEmpates(a.getEmpates() + 1);
            b.setEmpates(b.getEmpates() + 1);
        } else if (vencedorInscricaoId.equals(a.getId())) {
            placarA = 1.0;
            resultadoA = "VITORIA";
            a.setVitorias(a.getVitorias() + 1);
            b.setDerrotas(b.getDerrotas() + 1);
        } else if (vencedorInscricaoId.equals(b.getId())) {
            placarA = 0.0;
            resultadoA = "DERROTA";
            b.setVitorias(b.getVitorias() + 1);
            a.setDerrotas(a.getDerrotas() + 1);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vencedor inválido para esta partida.");
        }

        a.setPartidasJogadas(a.getPartidasJogadas() + 1);
        b.setPartidasJogadas(b.getPartidasJogadas() + 1);

        EstrategiaPontuacao estrategia = liga.getTipoCalculoPontos() == TipoCalculoPontos.ELO
            ? new CalculoElo(32)
            : new CalculoPontosFixos();

        EstrategiaPontuacao.ResultadoCalculo res = estrategia.calcular(antesA, antesB, placarA);
        a.setPontos(res.novosPontosA());
        b.setPontos(res.novosPontosB());

        if (liga.isUsarRanks() && liga.getModoPromocaoRank() == ModoPromocaoRank.AUTOMATICA) {
            List<FaixaRank> faixas = faixaRankRepo.findByLigaIdOrderByOrdemAsc(liga.getId());
            atualizarRankPorFaixas(liga, a, faixas);
            atualizarRankPorFaixas(liga, b, faixas);
        }

        inscricaoRepo.save(a);
        inscricaoRepo.save(b);

        partida.setPontosAntesA(antesA);
        partida.setPontosAntesB(antesB);
        partida.setRankAntesA(rankAntesA);
        partida.setRankAntesB(rankAntesB);
        partida.setResultadoAnteriorA(resultadoA);
        partida.setStatus(StatusPartida.FINALIZADA);
        partida.setVencedorInscricaoId(vencedorInscricaoId);
        partida.setOrigemResolucao(origem != null ? origem.toUpperCase() : "ORGANIZADOR");
        partida.setFinalizadaEm(LocalDateTime.now());
        partida.setResumo(String.format("[%s] %s (%d -> %d) vs %s (%d -> %d)",
            partida.getOrigemResolucao(),
            a.getNomeCompetidor(), antesA, a.getPontos(),
            b.getNomeCompetidor(), antesB, b.getPontos()));

        return partidaRepo.save(partida);
    }

    @Transactional
    public Partida anularPartida(Long partidaId, Long atorId, String motivo) {
        Partida partida = partidaRepo.findById(partidaId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partida não encontrada."));
        if (partida.getStatus() != StatusPartida.FINALIZADA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Apenas partidas FINALIZADAS podem ser anuladas.");
        }

        Liga liga = partida.getLiga();
        exigirGestaoLiga(liga, atorId, "anular o resultado de partidas");

        InscricaoLiga a = partida.getCompetidorA();
        InscricaoLiga b = partida.getCompetidorB();

        a.setPartidasJogadas(Math.max(0, a.getPartidasJogadas() - 1));
        b.setPartidasJogadas(Math.max(0, b.getPartidasJogadas() - 1));

        String resA = partida.getResultadoAnteriorA();
        if ("VITORIA".equals(resA)) {
            a.setVitorias(Math.max(0, a.getVitorias() - 1));
            b.setDerrotas(Math.max(0, b.getDerrotas() - 1));
        } else if ("DERROTA".equals(resA)) {
            a.setDerrotas(Math.max(0, a.getDerrotas() - 1));
            b.setVitorias(Math.max(0, b.getVitorias() - 1));
        } else if ("EMPATE".equals(resA)) {
            a.setEmpates(Math.max(0, a.getEmpates() - 1));
            b.setEmpates(Math.max(0, b.getEmpates() - 1));
        }

        if (partida.getPontosAntesA() != null) {
            a.setPontos(partida.getPontosAntesA());
        }
        if (partida.getPontosAntesB() != null) {
            b.setPontos(partida.getPontosAntesB());
        }
        if (partida.getRankAntesA() != null) {
            a.setRankAtual(partida.getRankAntesA());
        }
        if (partida.getRankAntesB() != null) {
            b.setRankAtual(partida.getRankAntesB());
        }

        inscricaoRepo.save(a);
        inscricaoRepo.save(b);

        String motivoLimpo = (motivo != null && !motivo.isBlank()) ? motivo.trim() : "Resultado anulado pela organização";
        partida.setStatus(StatusPartida.ANULADA);
        partida.setMotivoAnulacao(motivoLimpo);
        partida.setAnuladaEm(LocalDateTime.now());
        partida.setResumo("[ANULADA] " + a.getNomeCompetidor() + " vs " + b.getNomeCompetidor() + " — " + motivoLimpo);

        return partidaRepo.save(partida);
    }

    private void atualizarRankPorFaixas(Liga liga, InscricaoLiga insc, List<FaixaRank> faixas) {
        if (insc.getPartidasJogadas() < liga.getPartidasMinimasRank()) {
            insc.setRankAtual(liga.getNomeRankInicial());
            return;
        }
        String escolhido = liga.getNomeRankInicial();
        for (FaixaRank f : faixas) {
            if (insc.getPontos() >= f.getPontosMinimos()) {
                escolhido = f.getNomeRank();
            }
        }
        insc.setRankAtual(escolhido);
    }

    public Usuario buscarUsuario(Long id) {
        return usuarioRepo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    public Liga buscarLiga(Long id) {
        return ligaRepo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Liga não encontrada."));
    }

    public InscricaoLiga buscarInscricao(Long id) {
        return inscricaoRepo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada."));
    }
}
