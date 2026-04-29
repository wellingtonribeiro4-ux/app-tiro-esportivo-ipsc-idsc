'use client'

import { useEffect, useState } from "react";
import { Save, RotateCcw } from "lucide-react";
import PageLayout from "@/components/PageLayout";
import Button from "@/components/Button";
import { Input, Select } from "@/components/FormFields";
import { supabase } from "@/lib/supabase";
import { Atleta, Competicao, MODALIDADES_IPSC } from "@/lib/types";
import { IPSC, formatarFator, parseTempo } from "@/lib/calculators";

export default function PontuacaoIPSCPage() {
  const [competicoes, setCompeticoes] = useState<Competicao[]>([]);
  const [atletas, setAtletas] = useState<Atleta[]>([]);
  const [compSel, setCompSel] = useState("");
  const [atletaSel, setAtletaSel] = useState("");
  const [modalidade, setModalidade] = useState(MODALIDADES_IPSC[0]);
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState<{ type: "success" | "error"; text: string } | null>(null);

  const [targetA, setTargetA] = useState("0");
  const [targetC, setTargetC] = useState("0");
  const [targetD, setTargetD] = useState("0");
  const [metais, setMetais] = useState("0");
  const [misses, setMisses] = useState("0");
  const [noShoots, setNoShoots] = useState("0");
  const [extra, setExtra] = useState("0");
  const [tempo, setTempo] = useState("");

  useEffect(() => {
    supabase.from("competicoes").select("*").order("nome").then(({ data }) => setCompeticoes(data || []));
  }, []);

  useEffect(() => {
    if (!compSel) return;
    supabase.from("atletas").select("*").eq("competicao_id", compSel).order("nome").then(({ data }) => {
      setAtletas(data || []);
      setAtletaSel("");
    });
  }, [compSel]);

  const pontos = IPSC.calcularPontos(
    Number(targetA), Number(targetC), Number(targetD),
    Math.min(Number(metais), 10), Number(misses), Number(noShoots), Number(extra)
  );
  const tempoNum = parseTempo(tempo);
  const fator = IPSC.calcularFator(pontos, tempoNum);

  const corPontos = pontos <= 0 ? "text-red-400" : pontos < 30 ? "text-yellow-400" : "text-green-400";

  function limpar() {
    setTargetA("0"); setTargetC("0"); setTargetD("0");
    setMetais("0"); setMisses("0"); setNoShoots("0"); setExtra("0"); setTempo("");
  }

  async function salvar() {
    if (!atletaSel) { setMsg({ type: "error", text: "Selecione um atleta" }); return; }
    if (!compSel) { setMsg({ type: "error", text: "Selecione uma competição" }); return; }
    if (tempoNum <= 0) { setMsg({ type: "error", text: "Informe o tempo (> 0)" }); return; }

    setSaving(true);
    const { error } = await supabase.from("pontuacoes").insert({
      atleta_id: Number(atletaSel),
      competicao_id: Number(compSel),
      modalidade,
      target_a: Number(targetA),
      target_c: Number(targetC),
      target_d: Number(targetD),
      metais_acertados: Math.min(Number(metais), 10),
      misses: Number(misses),
      no_shoots: Number(noShoots),
      extra_penalties: Number(extra),
      tempo: tempoNum,
      pontos_totais: pontos,
      fator,
      data_registro: new Date().toISOString().split("T")[0],
    });
    setSaving(false);
    if (!error) { setMsg({ type: "success", text: "Pontuação salva com sucesso!" }); limpar(); }
    else setMsg({ type: "error", text: "Erro: " + error.message });
    setTimeout(() => setMsg(null), 4000);
  }

  const compOptions = competicoes.map((c) => ({ value: String(c.id), label: c.nome }));
  const atletaOptions = [{ value: "", label: "-- Selecione --" }, ...atletas.map((a) => ({ value: String(a.id), label: a.nome }))];
  const modalOptions = MODALIDADES_IPSC.map((m) => ({ value: m, label: m }));

  return (
    <PageLayout title="Pontuação IPSC" subtitle="Registrar resultado por pista" backHref="/ipsc">
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Formulário */}
        <div className="lg:col-span-2 space-y-4">
          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 space-y-4">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider">Seleção</h2>
            <Select label="Competição *" options={[{ value: "", label: "-- Selecione --" }, ...compOptions]} value={compSel} onChange={(e) => setCompSel(e.target.value)} />
            <Select label="Atleta *" options={atletaOptions} value={atletaSel} onChange={(e) => setAtletaSel(e.target.value)} />
            <Select label="Modalidade *" options={modalOptions} value={modalidade} onChange={(e) => setModalidade(e.target.value)} />
          </div>

          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 space-y-4">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider">Acertos</h2>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
              <Input label="Target A" type="number" min="0" value={targetA} onChange={(e) => setTargetA(e.target.value)} />
              <Input label="Target C" type="number" min="0" value={targetC} onChange={(e) => setTargetC(e.target.value)} />
              <Input label="Target D" type="number" min="0" value={targetD} onChange={(e) => setTargetD(e.target.value)} />
              <Input label="Metais (máx 10)" type="number" min="0" max="10" value={metais} onChange={(e) => setMetais(e.target.value)} />
            </div>
          </div>

          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 space-y-4">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider">Penalidades</h2>
            <div className="grid grid-cols-3 gap-3">
              <Input label="Misses (-10)" type="number" min="0" value={misses} onChange={(e) => setMisses(e.target.value)} />
              <Input label="No-Shoots (-10)" type="number" min="0" value={noShoots} onChange={(e) => setNoShoots(e.target.value)} />
              <Input label="Extra (-5)" type="number" min="0" value={extra} onChange={(e) => setExtra(e.target.value)} />
            </div>
            <Input label="Tempo (segundos) *" type="number" min="0.01" step="0.01" value={tempo} onChange={(e) => setTempo(e.target.value)} placeholder="Ex: 12.34" />
          </div>

          {msg && (
            <div className={`rounded-lg px-4 py-3 text-sm ${msg.type === "success" ? "bg-green-900/50 text-green-300 border border-green-700" : "bg-red-900/50 text-red-300 border border-red-700"}`}>
              {msg.text}
            </div>
          )}

          <div className="flex gap-3">
            <Button variant="ghost" icon={<RotateCcw size={16} />} onClick={limpar}>Limpar</Button>
            <Button icon={<Save size={16} />} loading={saving} onClick={salvar} className="flex-1">Salvar Pontuação</Button>
          </div>
        </div>

        {/* Preview de cálculo */}
        <div className="space-y-4">
          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 sticky top-6">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider mb-4">Resultado Prévia</h2>
            <div className="space-y-3">
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">Target A ({Number(targetA)} × 5)</span>
                <span className="text-white">+{Number(targetA) * 5}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">Target C ({Number(targetC)} × 3)</span>
                <span className="text-white">+{Number(targetC) * 3}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">Target D ({Number(targetD)} × 1)</span>
                <span className="text-white">+{Number(targetD) * 1}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">Metais ({Math.min(Number(metais), 10)} × 5)</span>
                <span className="text-white">+{Math.min(Number(metais), 10) * 5}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">Misses ({Number(misses)} × -10)</span>
                <span className="text-red-400">{Number(misses) * -10}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">No-Shoots ({Number(noShoots)} × -10)</span>
                <span className="text-red-400">{Number(noShoots) * -10}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">Extra ({Number(extra)} × -5)</span>
                <span className="text-red-400">{Number(extra) * -5}</span>
              </div>
              <hr className="border-gray-700" />
              <div className="flex justify-between font-bold">
                <span className="text-gray-300">Pontos Totais</span>
                <span className={`text-xl ${corPontos}`}>{pontos}</span>
              </div>
              <div className="flex justify-between text-sm">
                <span className="text-gray-400">Tempo</span>
                <span className="text-white">{tempoNum > 0 ? `${tempoNum.toFixed(2)}s` : "—"}</span>
              </div>
              <div className="flex justify-between font-bold mt-1">
                <span className="text-gray-300">Fator</span>
                <span className={`text-lg ${corPontos}`}>{formatarFator(fator)}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </PageLayout>
  );
}
