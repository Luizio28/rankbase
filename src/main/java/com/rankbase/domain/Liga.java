package com.rankbase.domain;

import com.rankbase.domain.Enums.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "ligas")
public class Liga extends EntidadeBase {

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String jogo;

    @ManyToOne(optional = false)
    private Usuario criador;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "liga_organizadores",
        joinColumns = @JoinColumn(name = "liga_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private List<Usuario> organizadores = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisibilidadeLiga visibilidade = VisibilidadeLiga.PUBLICA;

    private String codigoConvite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModoParticipante modoParticipante = ModoParticipante.SOLO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCalculoPontos tipoCalculoPontos = TipoCalculoPontos.ELO;

    private int pontosIniciais = 1000;

    private boolean usarRanks = false;
    private int partidasMinimasRank = 3;
    private String nomeRankInicial = "Sem Rank";

    @Enumerated(EnumType.STRING)
    private ModoPromocaoRank modoPromocaoRank = ModoPromocaoRank.AUTOMATICA;

    private boolean usarTemporadas = false;
    private int duracaoTemporadaDias = 30;
    private int numeroTemporadaAtual = 1;
    private LocalDateTime fimTemporadaAtual;
    private String ultimoVencedorTemporada;

    @Column(nullable = false, unique = true)
    private String apiKeyExterna = "rb_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);

    @PrePersist
    public void inicializarPadroes() {
        if (criador != null && organizadores.stream().noneMatch(u -> u.getId() != null && u.getId().equals(criador.getId()))) {
            organizadores.add(criador);
        }
        if (visibilidade == VisibilidadeLiga.PRIVADA && (codigoConvite == null || codigoConvite.isBlank())) {
            codigoConvite = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (usarTemporadas && fimTemporadaAtual == null) {
            fimTemporadaAtual = LocalDateTime.now().plusDays(duracaoTemporadaDias > 0 ? duracaoTemporadaDias : 30);
        }
    }

    public boolean isCriador(Long usuarioId) {
        return usuarioId != null && criador != null && criador.getId() != null && criador.getId().equals(usuarioId);
    }

    public boolean isOrganizador(Long usuarioId) {
        if (usuarioId == null) return false;
        if (isCriador(usuarioId)) return true;
        return organizadores.stream().anyMatch(u -> u.getId() != null && u.getId().equals(usuarioId));
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getJogo() { return jogo; }
    public void setJogo(String jogo) { this.jogo = jogo; }
    public Usuario getCriador() { return criador; }
    public void setCriador(Usuario criador) { this.criador = criador; }
    public List<Usuario> getOrganizadores() { return organizadores; }
    public void setOrganizadores(List<Usuario> organizadores) { this.organizadores = organizadores; }
    public VisibilidadeLiga getVisibilidade() { return visibilidade; }
    public void setVisibilidade(VisibilidadeLiga visibilidade) { this.visibilidade = visibilidade; }
    public String getCodigoConvite() { return codigoConvite; }
    public void setCodigoConvite(String codigoConvite) { this.codigoConvite = codigoConvite; }
    public ModoParticipante getModoParticipante() { return modoParticipante; }
    public void setModoParticipante(ModoParticipante modoParticipante) { this.modoParticipante = modoParticipante; }
    public TipoCalculoPontos getTipoCalculoPontos() { return tipoCalculoPontos; }
    public void setTipoCalculoPontos(TipoCalculoPontos tipoCalculoPontos) { this.tipoCalculoPontos = tipoCalculoPontos; }
    public int getPontosIniciais() { return pontosIniciais; }
    public void setPontosIniciais(int pontosIniciais) { this.pontosIniciais = pontosIniciais; }
    public boolean isUsarRanks() { return usarRanks; }
    public void setUsarRanks(boolean usarRanks) { this.usarRanks = usarRanks; }
    public int getPartidasMinimasRank() { return partidasMinimasRank; }
    public void setPartidasMinimasRank(int partidasMinimasRank) { this.partidasMinimasRank = partidasMinimasRank; }
    public String getNomeRankInicial() { return nomeRankInicial; }
    public void setNomeRankInicial(String nomeRankInicial) { this.nomeRankInicial = nomeRankInicial; }
    public ModoPromocaoRank getModoPromocaoRank() { return modoPromocaoRank; }
    public void setModoPromocaoRank(ModoPromocaoRank modoPromocaoRank) { this.modoPromocaoRank = modoPromocaoRank; }
    public boolean isUsarTemporadas() { return usarTemporadas; }
    public void setUsarTemporadas(boolean usarTemporadas) { this.usarTemporadas = usarTemporadas; }
    public int getDuracaoTemporadaDias() { return duracaoTemporadaDias; }
    public void setDuracaoTemporadaDias(int duracaoTemporadaDias) { this.duracaoTemporadaDias = duracaoTemporadaDias; }
    public int getNumeroTemporadaAtual() { return numeroTemporadaAtual; }
    public void setNumeroTemporadaAtual(int numeroTemporadaAtual) { this.numeroTemporadaAtual = numeroTemporadaAtual; }
    public LocalDateTime getFimTemporadaAtual() { return fimTemporadaAtual; }
    public void setFimTemporadaAtual(LocalDateTime fimTemporadaAtual) { this.fimTemporadaAtual = fimTemporadaAtual; }
    public String getUltimoVencedorTemporada() { return ultimoVencedorTemporada; }
    public void setUltimoVencedorTemporada(String ultimoVencedorTemporada) { this.ultimoVencedorTemporada = ultimoVencedorTemporada; }
    public String getApiKeyExterna() { return apiKeyExterna; }
    public void setApiKeyExterna(String apiKeyExterna) { this.apiKeyExterna = apiKeyExterna; }
}
