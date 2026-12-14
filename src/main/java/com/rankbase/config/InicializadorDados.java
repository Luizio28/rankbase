package com.rankbase.config;

import com.rankbase.domain.*;
import com.rankbase.domain.Enums.*;
import com.rankbase.repository.*;
import com.rankbase.service.RankBaseService;
import com.rankbase.service.RankBaseService.FaixaRankDTO;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InicializadorDados implements CommandLineRunner {

    private final UsuarioRepo usuarioRepo;
    private final RankBaseService service;

    public InicializadorDados(UsuarioRepo usuarioRepo, RankBaseService service) {
        this.usuarioRepo = usuarioRepo;
        this.service = service;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() > 0) return;

        Usuario admin = usuarioRepo.save(new Usuario("Admin Principal", "admin@rankbase.com", "1234", PapelUsuario.ADMIN));
        Usuario staff = usuarioRepo.save(new Usuario("Juiz Carlos (Staff)", "staff@rankbase.com", "1234", PapelUsuario.STAFF));
        Usuario u1 = usuarioRepo.save(new Usuario("Lucas Silva", "lucas@rankbase.com", "1234", PapelUsuario.USUARIO));
        Usuario u2 = usuarioRepo.save(new Usuario("Mariana Costa", "mariana@rankbase.com", "1234", PapelUsuario.USUARIO));
        Usuario u3 = usuarioRepo.save(new Usuario("Rafael Mendes", "rafael@rankbase.com", "1234", PapelUsuario.USUARIO));

        Equipe eq1 = service.criarEquipe(staff.getId(), "Dragões de Fogo", List.of(u1.getId(), u2.getId()), true);
        Equipe eq2 = service.criarEquipe(u3.getId(), "Lobos da Noite", List.of(u3.getId(), staff.getId()), false);
        service.avaliarEquipe(staff.getId(), eq2.getId(), true);

        Liga xadrez = new Liga();
        xadrez.setCriador(admin);
        xadrez.setNome("Circuito Brasileiro de Xadrez");
        xadrez.setJogo("Xadrez");
        xadrez.setVisibilidade(VisibilidadeLiga.PUBLICA);
        xadrez.setModoParticipante(ModoParticipante.SOLO);
        xadrez.setTipoCalculoPontos(TipoCalculoPontos.ELO);
        xadrez.setPontosIniciais(1200);
        xadrez.setUsarRanks(false);
        xadrez.setUsarTemporadas(true);
        xadrez.setDuracaoTemporadaDias(30);
        xadrez = service.criarLiga(xadrez, null);

        service.inscreverNaLiga(xadrez.getId(), u1.getId(), null);
        service.inscreverNaLiga(xadrez.getId(), u2.getId(), null);
        service.inscreverNaLiga(xadrez.getId(), u3.getId(), null);

        Liga fightcade = new Liga();
        fightcade.setCriador(staff);
        fightcade.setNome("Arena Fightcade Brasil");
        fightcade.setJogo("Street Fighter III: 3rd Strike");
        fightcade.setVisibilidade(VisibilidadeLiga.PUBLICA);
        fightcade.setModoParticipante(ModoParticipante.SOLO);
        fightcade.setTipoCalculoPontos(TipoCalculoPontos.ELO);
        fightcade.setPontosIniciais(1000);
        fightcade.setUsarRanks(true);
        fightcade.setPartidasMinimasRank(2);
        fightcade.setNomeRankInicial("Desconhecido");
        fightcade.setModoPromocaoRank(ModoPromocaoRank.AUTOMATICA);
        fightcade.setUsarTemporadas(true);
        fightcade.setDuracaoTemporadaDias(30);
        fightcade = service.criarLiga(fightcade, List.of(
            new FaixaRankDTO("Rank E", 0),
            new FaixaRankDTO("Rank D", 960),
            new FaixaRankDTO("Rank C", 1020),
            new FaixaRankDTO("Rank B", 1100),
            new FaixaRankDTO("Rank A", 1250)
        ));

        service.inscreverNaLiga(fightcade.getId(), u1.getId(), null);
        service.inscreverNaLiga(fightcade.getId(), u2.getId(), null);

        Liga copaEquipes = new Liga();
        copaEquipes.setCriador(admin);
        copaEquipes.setNome("Copa Privada 2v2");
        copaEquipes.setJogo("Guilty Gear Strive");
        copaEquipes.setVisibilidade(VisibilidadeLiga.PRIVADA);
        copaEquipes.setCodigoConvite("VIP2026");
        copaEquipes.setModoParticipante(ModoParticipante.EQUIPE);
        copaEquipes.setTipoCalculoPontos(TipoCalculoPontos.PONTOS_FIXOS);
        copaEquipes.setPontosIniciais(500);
        copaEquipes.setUsarRanks(true);
        copaEquipes.setPartidasMinimasRank(1);
        copaEquipes.setNomeRankInicial("Calouro");
        copaEquipes.setModoPromocaoRank(ModoPromocaoRank.TEMPORADA);
        copaEquipes.setUsarTemporadas(true);
        copaEquipes.setDuracaoTemporadaDias(30);
        copaEquipes = service.criarLiga(copaEquipes, List.of(
            new FaixaRankDTO("Bronze", 0),
            new FaixaRankDTO("Prata", 550),
            new FaixaRankDTO("Ouro", 650)
        ));

        service.inscreverNaLiga(copaEquipes.getId(), eq1.getId(), "VIP2026");
        service.inscreverNaLiga(copaEquipes.getId(), eq2.getId(), "VIP2026");
    }
}
