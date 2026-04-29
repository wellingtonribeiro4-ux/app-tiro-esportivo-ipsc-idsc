// Calculadora IPSC
export const IPSC = {
  PONTOS_A: 5,
  PONTOS_C: 3,
  PONTOS_D: 1,
  PONTOS_METAL: 5,
  PENALIDADE_MISS: -10,
  PENALIDADE_NO_SHOOT: -10,
  PENALIDADE_EXTRA: -5,

  calcularPontos(
    targetA: number,
    targetC: number,
    targetD: number,
    metaisAcertados: number,
    misses: number,
    noShoots: number,
    extraPenalties: number
  ): number {
    const positivos =
      targetA * this.PONTOS_A +
      targetC * this.PONTOS_C +
      targetD * this.PONTOS_D +
      metaisAcertados * this.PONTOS_METAL
    const negativos =
      misses * this.PENALIDADE_MISS +
      noShoots * this.PENALIDADE_NO_SHOOT +
      extraPenalties * this.PENALIDADE_EXTRA
    return Math.max(0, positivos + negativos)
  },

  calcularFator(pontosTotais: number, tempo: number): number {
    if (tempo <= 0) return 0
    return parseFloat((pontosTotais / tempo).toFixed(4))
  },
}

// Calculadora IDSC
export const IDSC = {
  calcularPenalidades(
    zona2: number,
    zona5: number,
    misses: number,
    eps: number,
    refens: number,
    antidesportiva: number,
    tempoExcedido: number
  ): number {
    return (
      zona2 * 2.0 +
      zona5 * 5.0 +
      misses * 10.0 +
      eps * 4.0 +
      refens * 10.0 +
      antidesportiva * 25.0 +
      tempoExcedido
    )
  },

  calcularTempoFinal(tempoBase: number, penalidades: number): number {
    return parseFloat((tempoBase + penalidades).toFixed(2))
  },

  formatarTempo(tempo: number): string {
    return `${tempo.toFixed(2)}s`
  },

  obterFatorMinimo(divisao: string): number {
    const mapa: Record<string, number> = {
      'Hard Pistol': 125000,
      'Soft Pistol': 90000,
      'Hard Revolver': 105000,
      'Soft Revolver': 45000,
      'Mini Pistol': 45000,
      'Mini Revolver': 45000,
    }
    return mapa[divisao] ?? 45000
  },
}

export function formatarFator(fator: number): string {
  return fator.toFixed(4)
}

export function formatarTempo(tempo: number): string {
  return `${tempo.toFixed(2)}s`
}

export function parseTempo(value: string): number {
  return parseFloat(value.replace(',', '.')) || 0
}
