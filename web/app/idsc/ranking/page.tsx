'use client'

import { useEffect, useState } from "react";
import { Trophy, RefreshCw } from "lucide-react";
import PageLayout from "@/components/PageLayout";
import Button from "@/components/Button";
import { Select } from "@/components/FormFields";
import { supabase } from "@/lib/supabase";
import { AtletaIDSC, CompeticaoIDSC, PontuacaoIDSC, DIVISOES_IDSC } from "@/lib/types";

interface RankingRow {
  posicao: number;
  atleta: AtletaIDSC;
  pontuacao: PontuacaoIDSC;
}

export default function RankingIDSCPage() {
  const [competicoes, setCompeticoes] = useState<CompeticaoIDSC[]>([]);
  const [ranking, setRanking] = useState<RankingRow[]>([]);
  const [compSel, setCompSel] = useState("");
  const [divisaoSel, setDivisaoSel] = useState("TODAS");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    supabase.from("competicoes_idsc").select("*").order("nome").then(({ data }) => setCompeticoes(data || []));
  }, []);

  async function carregar() {
    if (!compSel) return;
    setLoading(true);

    const [{ data: ponts }, { data: atls }] = await Promise.all([
      supabase.from("pontuacoes_idsc").select("*").eq("competicao_id", compSel).order("tempo_final", { ascending: true }),
      supabase.from("atletas_idsc").select("*").eq("competicao_id", compSel),
    ]);

    const atletaMap = new Map<number, AtletaIDSC>();
    (atls || []).forEach((a) => atletaMap.set(a.id, a));

    let filtered = ponts || [];
    if (divisaoSel !== "TODAS") {
      const idsNaDivisao = new Set(
        Array.from(atletaMap.values()).filter((a) => a.divisao === divisaoSel).map((a) => a.id)
      );
      filtered = filtered.filter((p) => idsNaDivisao.has(p.atleta_id));
    }

    const rows: RankingRow[] = filtered
      .map((p, i) => ({ posicao: i + 1, atleta: atletaMap.get(p.atleta_id)!, pontuacao: p }))
      .filter((r) => r.atleta);

    setRanking(rows);
    setLoading(false);
  }

  useEffect(() => { carregar(); }, [compSel, divisaoSel]);

  const compOptions = [{ value: "", label: "-- Selecione --" }, ...competicoes.map((c) => ({ value: String(c.id), label: c.nome }))];
  const divisaoOptions = [{ value: "TODAS", label: "Todas as Divisões" }, ...DIVISOES_IDSC.map((d) => ({ value: d, label: d }))];

  const medalEmoji = (pos: number) => pos === 1 ? "🥇" : pos === 2 ? "🥈" : pos === 3 ? "🥉" : String(pos);
  const posClass = (pos: number) =>
    pos === 1 ? "text-yellow-400 font-bold" :
    pos === 2 ? "text-gray-300 font-bold" :
    pos === 3 ? "text-amber-600 font-bold" : "text-gray-500";

  const tempoColor = (pos: number) =>
    pos === 1 ? "text-green-400" : pos <= 3 ? "text-green-500" : "text-white";

  return (
    <PageLayout
      title="Ranking IDSC"
      subtitle="Menor tempo = melhor colocação"
      backHref="/idsc"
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
                  <th className="pb-3 pr-4">Pista</th>
                  <th className="pb-3 pr-4 text-right">Tempo Base</th>
                  <th className="pb-3 pr-4 text-right">Penalidades</th>
                  <th className="pb-3 text-right">Tempo Final</th>
                </tr>
              </thead>
              <tbody>
                {ranking.map((r) => (
                  <tr key={r.pontuacao.id} className="border-b border-gray-800 hover:bg-gray-900/50 transition-colors">
                    <td className={`py-3 pr-4 text-lg ${posClass(r.posicao)}`}>
                      {medalEmoji(r.posicao)}
                    </td>
                    <td className="py-3 pr-4 text-white font-medium">{r.atleta.nome}</td>
                    <td className="py-3 pr-4">
                      <span className="text-xs bg-orange-600/20 text-orange-300 px-2 py-0.5 rounded-full">
                        {r.atleta.divisao}
                      </span>
                    </td>
                    <td className="py-3 pr-4 text-gray-400 text-xs max-w-[120px] truncate">{r.pontuacao.pista}</td>
                    <td className="py-3 pr-4 text-right text-gray-300">{r.pontuacao.tempo_base.toFixed(2)}s</td>
                    <td className="py-3 pr-4 text-right text-orange-400">+{r.pontuacao.penalidades.toFixed(2)}s</td>
                    <td className={`py-3 text-right font-bold text-lg ${tempoColor(r.posicao)}`}>
                      {r.pontuacao.tempo_final.toFixed(2)}s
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
