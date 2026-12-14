package com.rankbase.controller;

import com.rankbase.domain.*;
import com.rankbase.domain.Enums.*;
import com.rankbase.repository.*;
import com.rankbase.service.RankBaseService;
import com.rankbase.service.RankBaseService.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RankBaseController {

    private final UsuarioRepo usuarioRepo;
    private final EquipeRepo equipeRepo;
    private final LigaRepo ligaRepo;
    private final FaixaRankRepo faixaRankRepo;
    private final InscricaoLigaRepo inscricaoRepo;
    private final PartidaRepo partidaRepo;
    private final RankBaseService service;

    public RankBaseController(UsuarioRepo usuarioRepo, EquipeRepo equipeRepo, LigaRepo ligaRepo,
                              FaixaRankRepo faixaRankRepo, InscricaoLigaRepo inscricaoRepo,
                              PartidaRepo partidaRepo, RankBaseService service) {
        this.usuarioRepo = usuarioRepo;
        this.equipeRepo = equipeRepo;
        this.ligaRepo = ligaRepo;
        this.faixaRankRepo = faixaRankRepo;
        this.inscricaoRepo = inscricaoRepo;
        this.partidaRepo = partidaRepo;
        this.service = service;
    }

    public record RegistroReq(String nome, String email, String senha) {}
    public record LoginReq(String email, String senha) {}
    public record PapelReq(Long atorId, PapelUsuario papel) {}
    public record PrivacidadeReq(boolean perfilPrivado) {}

    @GetMapping("/usuarios")
    public List<Usuario> listarUsuarios() { return usuarioRepo.findAll(); }

    @GetMapping("/usuarios/{id}/perfil")
    public PerfilJogadorDTO obterPerfil(@PathVariable Long id, @RequestParam(required = false) Long visitanteId) {
        return service.obterPerfilJogador(id, visitanteId);
    }

    @PutMapping("/usuarios/{id}/privacidade")
    public Usuario atualizarPrivacidade(@PathVariable Long id, @RequestBody PrivacidadeReq req) {
        return service.atualizarPrivacidadePerfil(id, req.perfilPrivado());
    }

    @PostMapping("/usuarios/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registrar(@RequestBody RegistroReq req) {
        return service.registrarUsuario(req.nome(), req.email(), req.senha());
    }

    @PostMapping("/usuarios/login")
    public Usuario login(@RequestBody LoginReq req) {
        return service.autenticar(req.email(), req.senha());
    }

    @PutMapping("/usuarios/{id}/papel")
    public Usuario atualizarPapel(@PathVariable Long id, @RequestBody PapelReq req) {
        return service.atualizarPapelUsuario(req.atorId(), id, req.papel());
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirUsuario(@PathVariable Long id, @RequestParam Long atorId) {
        service.excluirUsuario(atorId, id);
    }

    public record CriarEquipeReq(Long solicitanteId, String nome, List<Long> membrosIds, boolean criadaPorStaff) {}
    public record AvaliarEquipeReq(Long moderadorId, boolean aprovar) {}

    @GetMapping("/equipes")
    public List<Equipe> listarEquipes() { return equipeRepo.findAll(); }

    @PostMapping("/equipes")
    @ResponseStatus(HttpStatus.CREATED)
    public Equipe criarEquipe(@RequestBody CriarEquipeReq req) {
        return service.criarEquipe(req.solicitanteId(), req.nome(), req.membrosIds(), req.criadaPorStaff());
    }

    @PutMapping("/equipes/{id}/avaliar")
    public Equipe avaliarEquipe(@PathVariable Long id, @RequestBody AvaliarEquipeReq req) {
        return service.avaliarEquipe(req.moderadorId(), id, req.aprovar());
    }

    @DeleteMapping("/equipes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirEquipe(@PathVariable Long id, @RequestParam Long moderadorId) {
        service.excluirEquipe(moderadorId, id);
    }

    public record CriarLigaReq(
        Long criadorId,
        String nome,
        String jogo,
        VisibilidadeLiga visibilidade,
        String codigoConvite,
        ModoParticipante modoParticipante,
        TipoCalculoPontos tipoCalculoPontos,
        int pontosIniciais,
        boolean usarRanks,
        int partidasMinimasRank,
        String nomeRankInicial,
        ModoPromocaoRank modoPromocaoRank,
        List<FaixaRankDTO> faixasRank,
        boolean usarTemporadas,
        int duracaoTemporadaDias
    ) {}

    public record EditarLigaReq(
        Long moderadorId,
        String nome,
        String jogo,
        VisibilidadeLiga visibilidade,
        String codigoConvite,
        TipoCalculoPontos tipoCalculoPontos,
        int pontosIniciais
    ) {}

    public record OrganizadorReq(Long criadorId, Long usuarioId) {}

    @GetMapping("/ligas")
    public List<Liga> listarLigas() { return ligaRepo.findAll(); }

    @GetMapping("/inscricoes")
    public List<InscricaoLiga> listarTodasInscricoes() { return inscricaoRepo.findAll(); }

    @PostMapping("/ligas")
    @ResponseStatus(HttpStatus.CREATED)
    public Liga criarLiga(@RequestBody CriarLigaReq req) {
        Usuario criador = service.buscarUsuario(req.criadorId());
        Liga liga = new Liga();
        liga.setCriador(criador);
        liga.setNome(req.nome());
        liga.setJogo(req.jogo());
        liga.setVisibilidade(req.visibilidade() != null ? req.visibilidade() : VisibilidadeLiga.PUBLICA);
        liga.setCodigoConvite(req.codigoConvite());
        liga.setModoParticipante(req.modoParticipante() != null ? req.modoParticipante() : ModoParticipante.SOLO);
        liga.setTipoCalculoPontos(req.tipoCalculoPontos() != null ? req.tipoCalculoPontos() : TipoCalculoPontos.ELO);
        liga.setPontosIniciais(req.pontosIniciais() >= 0 ? req.pontosIniciais() : 1000);
        liga.setUsarRanks(req.usarRanks());
        liga.setPartidasMinimasRank(req.partidasMinimasRank() >= 0 ? req.partidasMinimasRank() : 3);
        liga.setNomeRankInicial(req.nomeRankInicial() != null && !req.nomeRankInicial().isBlank() ? req.nomeRankInicial() : "Sem Rank");
        liga.setModoPromocaoRank(req.modoPromocaoRank() != null ? req.modoPromocaoRank() : ModoPromocaoRank.AUTOMATICA);
        liga.setUsarTemporadas(req.usarTemporadas());
        liga.setDuracaoTemporadaDias(req.duracaoTemporadaDias() > 0 ? req.duracaoTemporadaDias() : 30);
        return service.criarLiga(liga, req.faixasRank());
    }

    @PostMapping("/ligas/{id}/organizadores")
    public Liga adicionarOrganizador(@PathVariable Long id, @RequestBody OrganizadorReq req) {
        return service.adicionarOrganizador(req.criadorId(), id, req.usuarioId());
    }

    @DeleteMapping("/ligas/{id}/organizadores/{usuarioId}")
    public Liga removerOrganizador(@PathVariable Long id, @PathVariable Long usuarioId, @RequestParam Long criadorId) {
        return service.removerOrganizador(criadorId, id, usuarioId);
    }

    @DeleteMapping("/ligas/{id}/inscricoes/{inscricaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerParticipante(@PathVariable Long id, @PathVariable Long inscricaoId, @RequestParam Long atorId) {
        service.removerParticipanteLiga(atorId, id, inscricaoId);
    }

    @PutMapping("/ligas/{id}/admin")
    public Liga editarLiga(@PathVariable Long id, @RequestBody EditarLigaReq req) {
        return service.editarLigaStaff(req.moderadorId(), id, req.nome(), req.jogo(),
            req.visibilidade(), req.codigoConvite(), req.tipoCalculoPontos(), req.pontosIniciais());
    }

    @DeleteMapping("/ligas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirLiga(@PathVariable Long id, @RequestParam Long moderadorId) {
        service.excluirLigaStaff(moderadorId, id);
    }

    @GetMapping("/ligas/{id}/faixas")
    public List<FaixaRank> listarFaixas(@PathVariable Long id) {
        return faixaRankRepo.findByLigaIdOrderByOrdemAsc(id);
    }

    @GetMapping("/ligas/{id}/classificacao")
    public List<InscricaoLiga> listarClassificacao(@PathVariable Long id) {
        return inscricaoRepo.findByLigaIdOrderByPontosDesc(id);
    }

    public record InscreverReq(Long competidorId, String codigoConvite) {}
    public record AjustarPontosReq(Long moderadorId, int novosPontos) {}

    @PostMapping("/ligas/{id}/inscrever")
    @ResponseStatus(HttpStatus.CREATED)
    public InscricaoLiga inscrever(@PathVariable Long id, @RequestBody InscreverReq req) {
        return service.inscreverNaLiga(id, req.competidorId(), req.codigoConvite());
    }

    @PutMapping("/inscricoes/{id}/pontos")
    public InscricaoLiga ajustarPontos(@PathVariable Long id, @RequestBody AjustarPontosReq req) {
        return service.ajustarPontuacaoStaff(req.moderadorId(), id, req.novosPontos());
    }

    @PostMapping("/ligas/{id}/encerrar-temporada")
    public Liga encerrarTemporada(@PathVariable Long id) {
        return service.encerrarTemporada(id);
    }

    public record ParearReq(Long inscricaoAId, Long inscricaoBId, Long atorId) {}
    public record ResolverReq(Long vencedorInscricaoId, String origem, Long moderadorId) {}
    public record AnularReq(Long atorId, String motivo) {}

    @GetMapping("/ligas/{id}/partidas")
    public List<Partida> listarPartidas(@PathVariable Long id) {
        return partidaRepo.findByLigaIdOrderByCriadoEmDesc(id);
    }

    @PostMapping("/ligas/{id}/partidas/parear")
    @ResponseStatus(HttpStatus.CREATED)
    public Partida parear(@PathVariable Long id, @RequestBody(required = false) ParearReq req) {
        Long a = req != null ? req.inscricaoAId() : null;
        Long b = req != null ? req.inscricaoBId() : null;
        Long ator = req != null ? req.atorId() : null;
        return service.parearPartida(id, a, b, ator);
    }

    @PostMapping("/partidas/{id}/resolver")
    public Partida resolver(@PathVariable Long id, @RequestBody ResolverReq req) {
        return service.resolverPartida(id, req.vencedorInscricaoId(), req.origem(), req.moderadorId());
    }

    @PostMapping("/partidas/{id}/anular")
    public Partida anular(@PathVariable Long id, @RequestBody AnularReq req) {
        return service.anularPartida(id, req.atorId(), req.motivo());
    }
}
