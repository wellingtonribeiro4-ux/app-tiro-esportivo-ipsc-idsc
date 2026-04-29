// Tipos IPSC
export interface Competicao {
  id: number
  nome: string
  data: string
  local: string
  modalidades: string // JSON string de array
  observacoes: string
  created_at?: string
}

export interface Atleta {
  id: number
  nome: string
  telefone: string
  sigma: string
  cr: string
  numero_serie: string
  modelo: string
  competicao_id: number
}

export interface Pontuacao {
  id: number
  atleta_id: number
  competicao_id: number
  modalidade: string
  target_a: number
  target_c: number
  target_d: number
  metais_acertados: number
  misses: number
  no_shoots: number
  extra_penalties: number
  tempo: number
  pontos_totais: number
  fator: number
  data_registro: string
}

// Tipos IDSC
export interface CompeticaoIDSC {
  id: number
  nome: string
  data: string
  local: string
  tipo: string
  nivel: string
  pistas: string // JSON string de array
  observacoes: string
  created_at?: string
}

export interface AtletaIDSC {
  id: number
  nome: string
  telefone: string
  divisao: string
  calibre: string
  numero_arma: string
  modelo: string
  fabricante: string
  fator_declarado: number
  fator_verificado: number
  competicao_id: number
}

export interface PontuacaoIDSC {
  id: number
  atleta_id: number
  competicao_id: number
  pista: string
  tempo_base: number
  zona0: number
  zona2: number
  zona5: number
  misses: number
  eps: number
  refens: number
  antidesportiva: number
  tempo_excedido: number
  penalidades: number
  tempo_final: number
  data_registro: string
  observacoes: string
}

// Tipos de ranking
export interface RankingIPSC {
  atleta_id: number
  atleta_nome: string
  pontuacao: Pontuacao
  posicao: number
}

export interface RankingIDSC {
  atleta_id: number
  atleta_nome: string
  divisao: string
  pontuacao: PontuacaoIDSC
  posicao: number
}

export const DIVISOES_IDSC = [
  'Hard Pistol',
  'Soft Pistol',
  'Mini Pistol',
  'Hard Revolver',
  'Soft Revolver',
  'Mini Revolver',
]

export const TIPOS_COMPETICAO = [
  'NACIONAL',
  'REGIONAL',
  'ESTADUAL',
  'LOCAL',
  'TREINAMENTO',
]

export const NIVEIS_COMPETICAO = ['NIVEL_1', 'NIVEL_2', 'NIVEL_3']

export const PISTAS_IDSC = [
  'Pista 1 - Cenário Conhecido',
  'Pista 2 - Cenário Desconhecido',
  'Pista 3 - Exercício de Precisão',
  'Pista 4 - Cenário Conhecido',
  'Pista 5 - Cenário Desconhecido',
  'Pista 6 - Exercício de Velocidade',
  'Pista 7 - Cenário Final',
  'Pista Extra - Desempate',
]

export const MODALIDADES_IPSC = [
  'Open',
  'Standard',
  'Production',
  'Production Optics',
  'Single Stack',
  'Revolver',
  'PCC',
]
