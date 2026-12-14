package com.rankbase.scoring;

public class CalculoPontosFixos implements EstrategiaPontuacao {

    @Override
    public ResultadoCalculo calcular(int pontosA, int pontosB, double placarA) {
        int deltaA = placarA == 1.0 ? 50 : (placarA == 0.5 ? 15 : -25);
        int deltaB = placarA == 0.0 ? 50 : (placarA == 0.5 ? 15 : -25);
        return new ResultadoCalculo(Math.max(0, pontosA + deltaA), Math.max(0, pontosB + deltaB));
    }
}
