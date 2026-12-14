package com.rankbase.scoring;

public interface EstrategiaPontuacao {
    ResultadoCalculo calcular(int pontosA, int pontosB, double placarA);

    record ResultadoCalculo(int novosPontosA, int novosPontosB) {}
}
