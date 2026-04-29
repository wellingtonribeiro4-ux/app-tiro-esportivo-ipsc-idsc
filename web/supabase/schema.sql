-- ============================================================
-- Schema do banco de dados - Tiro Esportivo IPSC/IDSC
-- Cole este SQL no editor do Supabase (SQL Editor > New query)
-- ============================================================

-- ========================
-- TABELAS IPSC
-- ========================

CREATE TABLE IF NOT EXISTS competicoes (
  id          BIGSERIAL PRIMARY KEY,
  nome        TEXT NOT NULL,
  data        TEXT NOT NULL DEFAULT '',
  local       TEXT NOT NULL DEFAULT '',
  modalidades TEXT NOT NULL DEFAULT '[]',
  observacoes TEXT NOT NULL DEFAULT '',
  created_at  TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS atletas (
  id            BIGSERIAL PRIMARY KEY,
  nome          TEXT NOT NULL,
  telefone      TEXT NOT NULL DEFAULT '',
  sigma         TEXT NOT NULL DEFAULT '',
  cr            TEXT NOT NULL DEFAULT '',
  numero_serie  TEXT NOT NULL DEFAULT '',
  modelo        TEXT NOT NULL DEFAULT '',
  competicao_id BIGINT NOT NULL REFERENCES competicoes(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS pontuacoes (
  id               BIGSERIAL PRIMARY KEY,
  atleta_id        BIGINT NOT NULL REFERENCES atletas(id) ON DELETE CASCADE,
  competicao_id    BIGINT NOT NULL REFERENCES competicoes(id) ON DELETE CASCADE,
  modalidade       TEXT NOT NULL DEFAULT '',
  target_a         INTEGER NOT NULL DEFAULT 0,
  target_c         INTEGER NOT NULL DEFAULT 0,
  target_d         INTEGER NOT NULL DEFAULT 0,
  metais_acertados INTEGER NOT NULL DEFAULT 0,
  misses           INTEGER NOT NULL DEFAULT 0,
  no_shoots        INTEGER NOT NULL DEFAULT 0,
  extra_penalties  INTEGER NOT NULL DEFAULT 0,
  tempo            DOUBLE PRECISION NOT NULL DEFAULT 0.0,
  pontos_totais    INTEGER NOT NULL DEFAULT 0,
  fator            DOUBLE PRECISION NOT NULL DEFAULT 0.0,
  data_registro    TEXT NOT NULL DEFAULT ''
);

-- ========================
-- TABELAS IDSC
-- ========================

CREATE TABLE IF NOT EXISTS competicoes_idsc (
  id          BIGSERIAL PRIMARY KEY,
  nome        TEXT NOT NULL,
  data        TEXT NOT NULL DEFAULT '',
  local       TEXT NOT NULL DEFAULT '',
  tipo        TEXT NOT NULL DEFAULT 'NACIONAL',
  nivel       TEXT NOT NULL DEFAULT 'NIVEL_1',
  pistas      TEXT NOT NULL DEFAULT '[]',
  observacoes TEXT NOT NULL DEFAULT '',
  created_at  TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS atletas_idsc (
  id               BIGSERIAL PRIMARY KEY,
  nome             TEXT NOT NULL,
  telefone         TEXT NOT NULL DEFAULT '',
  divisao          TEXT NOT NULL,
  calibre          TEXT NOT NULL DEFAULT '',
  numero_arma      TEXT NOT NULL DEFAULT '',
  modelo           TEXT NOT NULL DEFAULT '',
  fabricante       TEXT NOT NULL DEFAULT '',
  fator_declarado  INTEGER NOT NULL DEFAULT 0,
  fator_verificado INTEGER NOT NULL DEFAULT 0,
  competicao_id    BIGINT NOT NULL REFERENCES competicoes_idsc(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS pontuacoes_idsc (
  id              BIGSERIAL PRIMARY KEY,
  atleta_id       BIGINT NOT NULL REFERENCES atletas_idsc(id) ON DELETE CASCADE,
  competicao_id   BIGINT NOT NULL REFERENCES competicoes_idsc(id) ON DELETE CASCADE,
  pista           TEXT NOT NULL DEFAULT '',
  tempo_base      DOUBLE PRECISION NOT NULL DEFAULT 0.0,
  zona0           INTEGER NOT NULL DEFAULT 0,
  zona2           INTEGER NOT NULL DEFAULT 0,
  zona5           INTEGER NOT NULL DEFAULT 0,
  misses          INTEGER NOT NULL DEFAULT 0,
  eps             INTEGER NOT NULL DEFAULT 0,
  refens          INTEGER NOT NULL DEFAULT 0,
  antidesportiva  INTEGER NOT NULL DEFAULT 0,
  tempo_excedido  DOUBLE PRECISION NOT NULL DEFAULT 0.0,
  penalidades     DOUBLE PRECISION NOT NULL DEFAULT 0.0,
  tempo_final     DOUBLE PRECISION NOT NULL DEFAULT 0.0,
  data_registro   TEXT NOT NULL DEFAULT '',
  observacoes     TEXT NOT NULL DEFAULT ''
);

-- ========================
-- ROW LEVEL SECURITY (RLS)
-- ========================
-- Por padrão, desative o RLS para uso simples (sem autenticação)
-- Se quiser proteger com login, ative o RLS e configure as políticas

ALTER TABLE competicoes      ENABLE ROW LEVEL SECURITY;
ALTER TABLE atletas          ENABLE ROW LEVEL SECURITY;
ALTER TABLE pontuacoes       ENABLE ROW LEVEL SECURITY;
ALTER TABLE competicoes_idsc ENABLE ROW LEVEL SECURITY;
ALTER TABLE atletas_idsc     ENABLE ROW LEVEL SECURITY;
ALTER TABLE pontuacoes_idsc  ENABLE ROW LEVEL SECURITY;

-- Políticas: acesso público de leitura e escrita (sem autenticação)
CREATE POLICY "public_all" ON competicoes      FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "public_all" ON atletas          FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "public_all" ON pontuacoes       FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "public_all" ON competicoes_idsc FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "public_all" ON atletas_idsc     FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "public_all" ON pontuacoes_idsc  FOR ALL USING (true) WITH CHECK (true);
