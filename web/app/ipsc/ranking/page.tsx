'use client'

import { useEffect, useState } from "react";
import { Trophy, RefreshCw } from "lucide-react";
import PageLayout from "@/components/PageLayout";
import Button from "@/components/Button";
import { Select } from "@/components/FormFields";
import { supabase } from "@/lib/supabase";
import { Atleta, Competicao, Pontuacao, MODALIDADES_IPSC } from "@/lib/types";
import { formatarFator } from "@/lib/calculators";

interface RankingRow {
  posicao: number;
  atleta: Atleta;
  pontuacao: Pontuacao;
}

export default function RankingIPSCPage() {
  const [competicoes, setCompeticoes] = useState<Competicao[]>([]);
  const [atletas, setAtletas] = useState<Map<number, Atleta>>(new Map());
  const [ranking, setRanking] = useState<RankingRow[]>([]);
  const [compSel, setCompSel] = useState("");
  const [divisaoSel, setDivisaoSel] = useState("TODOS");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    supabase.from("competicoes").select("*").order("nome").then(({ data }) => setCompeticoes(data || []));
  }, []);

  async function carregar() {
    if (!compSel) return;
    setLoading(true);

    const [{ data: ponts }, { data: atls }] = await Promise.all([
      supabase.from("pontuacoes").select("*").eq("competicao_id", compSel).order("fator", { ascending: false }),
      supabase.from("atletas").select("*").eq("competicao_id", compSel),
    ]);

    const atletaMap = new Map<number, Atleta>();
    (atls || []).forEach((a) => atletaMap.set(a.id, a));
    setAtletas(atletaMap);

    let filtered = ponts || [];
    if (divisaoSel !== "TODOS") {
      filtered = filtered.filter((p) => p.modalidade === divisaoSel);
    }

    const rows: RankingRow[] = filtered.map((p, i) => ({
      posicao: i + 1,
      atleta: atletaMap.get(p.atleta_id)!,
      pontuacao: p,
    })).filter((r) => r.atleta);

    setRanking(rows);
    setLoading(false);
  }

  useEffect(() => { carregar(); }, [compSel, divisaoSel]);

  const compOptions = [{ value: "", label: "-- Selecione --" }, ...competicoes.map((c) => ({ value: String(c.id), label: c.nome }))];
  const divisaoOptions = [{ value: "TODOS", label: "Todas as Divisões" }, ...MODALIDADES_IPSC.map((m) => ({ value: m, label: m }))];

  const medalClass = (pos: number) =>
    pos === 1 ? "text-yellow-400 font-bold" :
    pos === 2 ? "text-gray-300 font-bold" :
    pos === 3 ? "text-amber-600 font-bold" : "text-gray-500";

  return (
    <PageLayout
      title="Ranking IPSC"
      backHref="/ipsc"
      actions={
        <Button variant="ghost" icon={<RefreshCw size={16} />} onClick={carregar} disabled={!compSel}>
          Atualizar
        </Button>
      }
    >
      <div className="flex flex-col sm:flex-row gap-3 mb-6">
        <div className="flex-1">
          <Select options={compOptions} value={compSel} onChange={(e) => setCompSel(e.target.value)} label="Competição" />
        </div>
        <div className="flex-1">
          <Select options={divisaoOptions} value={divisaoSel} onChange={(e) => setDivisaoSel(e.target.value)} label="Divisão" />
        </div>
      </div>

      {!compSel ? (
        <div className="text-center text-gray-500 py-20">
          <Trophy size={48} className="mx-auto mb-4 opacity-30" />
          <p>Selecione uma competição para ver o ranking</p>
        </div>
      ) : loading ? (
        <div className="text-center text-gray-500 py-20">Carregando...</div>
      ) : ranking.length === 0 ? (
        <div className="text-center text-gray-500 py-20">
          <Trophy size={48} className="mx-auto mb-4 opacity-30" />
          <p>Nenhuma pontuação registrada</p>
        </div>
      ) : (
        <>
          <p className="text-sm text-gray-500 mb-3">Total: {ranking.length} participante(s)</p>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-gray-700 text-gray-400 text-left">
                  <th className="pb-3 pr-4 w-12">#</th>
                  <th className="pb-3 pr-4">Atleta</th>
                  <th className="pb-3 pr-4">Divisão</th>
                  <th className="pb-3 pr-4 text-right">Pontos</th>
                  <th className="pb-3 pr-4 text-right">Tempo</th>
                  <th className="pb-3 text-right">Fator</th>
                </tr>
              </thead>
              <tbody>
                {ranking.map((r) => (
                  <tr key={r.pontuacao.id} className="border-b border-gray-800 hover:bg-gray-900/50 transition-colors">
                    <td className={`py-3 pr-4 text-lg ${medalClass(r.posicao)}`}>
                      {r.posicao === 1 ? "🥇" : r.posicao === 2 ? "🥈" : r.posicao === 3 ? "🥉" : r.posicao}
                    </td>
                    <td className="py-3 pr-4 text-white font-medium">{r.atleta.nome}</td>
                    <td className="py-3 pr-4">
                      <span className="text-xs bg-blue-600/20 text-blue-300 px-2 py-0.5 rounded-full">
                        {r.pontuacao.modalidade}
                      </span>
                    </td>
                    <td className="py-3 pr-4 text-right text-white font-semibold">{r.pontuacao.pontos_totais}</td>
                    <td className="py-3 pr-4 text-right text-gray-300">{r.pontuacao.tempo.toFixed(2)}s</td>
                    <td className="py-3 text-right font-mono text-green-400 font-semibold">
                      {formatarFator(r.pontuacao.fator)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </PageLayout>
  );
}
