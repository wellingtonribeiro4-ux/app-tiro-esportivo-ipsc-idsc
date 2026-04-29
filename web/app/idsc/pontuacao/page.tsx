'use client'

import { useEffect, useState } from "react";
import { Save, RotateCcw } from "lucide-react";
import PageLayout from "@/components/PageLayout";
import Button from "@/components/Button";
import { Input, Select } from "@/components/FormFields";
import { supabase } from "@/lib/supabase";
import { AtletaIDSC, CompeticaoIDSC } from "@/lib/types";
import { IDSC, parseTempo } from "@/lib/calculators";

export default function PontuacaoIDSCPage() {
  const [competicoes, setCompeticoes] = useState<CompeticaoIDSC[]>([]);
  const [atletas, setAtletas] = useState<AtletaIDSC[]>([]);
  const [pistas, setPistas] = useState<string[]>([]);
  const [compSel, setCompSel] = useState("");
  const [atletaSel, setAtletaSel] = useState("");
  const [pistaSel, setPistaSel] = useState("");
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState<{ type: "success" | "error"; text: string } | null>(null);

  const [tempoBase, setTempoBase] = useState("");
  const [zona0, setZona0] = useState("0");
  const [zona2, setZona2] = useState("0");
  const [zona5, setZona5] = useState("0");
  const [misses, setMisses] = useState("0");
  const [eps, setEps] = useState("0");
  const [refens, setRefens] = useState("0");
  const [antidesportiva, setAntidesportiva] = useState("0");
  const [tempoExcedido, setTempoExcedido] = useState("0");

  useEffect(() => {
    supabase.from("competicoes_idsc").select("*").order("nome").then(({ data }) => setCompeticoes(data || []));
  }, []);

  useEffect(() => {
    if (!compSel) return;
    const comp = competicoes.find((c) => String(c.id) === compSel);
    if (comp) setPistas(JSON.parse(comp.pistas || "[]"));
    supabase.from("atletas_idsc").select("*").eq("competicao_id", compSel).order("nome").then(({ data }) => {
      setAtletas(data || []);
      setAtletaSel("");
      setPistaSel("");
    });
  }, [compSel]);

  const tempoBaseNum = parseTempo(tempoBase);
  const tempoExcedidoNum = parseTempo(tempoExcedido);

  const penalidades = IDSC.calcularPenalidades(
    Number(zona2), Number(zona5), Number(misses),
    Number(eps), Number(refens), Number(antidesportiva), tempoExcedidoNum
  );
  const tempoFinal = IDSC.calcularTempoFinal(tempoBaseNum, penalidades);

  const corTempo =
    tempoFinal <= 10 ? "text-green-400" :
    tempoFinal <= 20 ? "text-yellow-400" : "text-red-400";

  function limpar() {
    setTempoBase(""); setZona0("0"); setZona2("0"); setZona5("0");
    setMisses("0"); setEps("0"); setRefens("0"); setAntidesportiva("0"); setTempoExcedido("0");
  }

  async function salvar() {
    if (!atletaSel) { setMsg({ type: "error", text: "Selecione um atleta" }); return; }
    if (!compSel)   { setMsg({ type: "error", text: "Selecione uma competição" }); return; }
    if (!pistaSel)  { setMsg({ type: "error", text: "Selecione uma pista" }); return; }
    if (tempoBaseNum <= 0) { setMsg({ type: "error", text: "Tempo base deve ser maior que zero" }); return; }

    setSaving(true);
    const { error } = await supabase.from("pontuacoes_idsc").insert({
      atleta_id: Number(atletaSel),
      competicao_id: Number(compSel),
      pista: pistaSel,
      tempo_base: tempoBaseNum,
      zona0: Number(zona0),
      zona2: Number(zona2),
      zona5: Number(zona5),
      misses: Number(misses),
      eps: Number(eps),
      refens: Number(refens),
      antidesportiva: Number(antidesportiva),
      tempo_excedido: tempoExcedidoNum,
      penalidades,
      tempo_final: tempoFinal,
      data_registro: new Date().toISOString().split("T")[0],
      observacoes: "",
    });
    setSaving(false);
    if (!error) { setMsg({ type: "success", text: "Pontuação IDSC salva!" }); limpar(); }
    else setMsg({ type: "error", text: "Erro: " + error.message });
    setTimeout(() => setMsg(null), 4000);
  }

  const compOptions = [{ value: "", label: "-- Selecione --" }, ...competicoes.map((c) => ({ value: String(c.id), label: c.nome }))];
  const atletaOptions = [{ value: "", label: "-- Selecione --" }, ...atletas.map((a) => ({ value: String(a.id), label: `${a.nome} (${a.divisao})` }))];
  const pistaOptions = [{ value: "", label: "-- Selecione --" }, ...pistas.map((p) => ({ value: p, label: p }))];

  return (
    <PageLayout title="Pontuação IDSC" subtitle="Registrar tempo por pista" backHref="/idsc">
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Formulário */}
        <div className="lg:col-span-2 space-y-4">
          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 space-y-4">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider">Seleção</h2>
            <Select label="Competição *" options={compOptions} value={compSel} onChange={(e) => setCompSel(e.target.value)} />
            <Select label="Atleta *" options={atletaOptions} value={atletaSel} onChange={(e) => setAtletaSel(e.target.value)} />
            <Select label="Pista *" options={pistaOptions} value={pistaSel} onChange={(e) => setPistaSel(e.target.value)} />
          </div>

          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 space-y-4">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider">Tempo e Zonas</h2>
            <Input label="Tempo Base (segundos) *" type="number" min="0.01" step="0.01" value={tempoBase} onChange={(e) => setTempoBase(e.target.value)} placeholder="Ex: 12.34" />
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
              <Input label="Zona 0 (+0s)" type="number" min="0" value={zona0} onChange={(e) => setZona0(e.target.value)} />
              <Input label="Zona 2 (+2s)" type="number" min="0" value={zona2} onChange={(e) => setZona2(e.target.value)} />
              <Input label="Zona 5 (+5s)" type="number" min="0" value={zona5} onChange={(e) => setZona5(e.target.value)} />
              <Input label="Tempo Exc." type="number" min="0" step="0.01" value={tempoExcedido} onChange={(e) => setTempoExcedido(e.target.value)} />
            </div>
          </div>

          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 space-y-4">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider">Penalidades</h2>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
              <Input label="Misses (+10s)" type="number" min="0" value={misses} onChange={(e) => setMisses(e.target.value)} />
              <Input label="EPs (+4s)" type="number" min="0" value={eps} onChange={(e) => setEps(e.target.value)} />
              <Input label="Reféns (+10s)" type="number" min="0" value={refens} onChange={(e) => setRefens(e.target.value)} />
              <Input label="Antidesp. (+25s)" type="number" min="0" value={antidesportiva} onChange={(e) => setAntidesportiva(e.target.value)} />
            </div>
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

        {/* Preview */}
        <div>
          <div className="bg-gray-900 border border-gray-700 rounded-xl p-5 sticky top-6">
            <h2 className="text-sm font-semibold text-gray-300 uppercase tracking-wider mb-4">Resultado Prévia</h2>
            <div className="space-y-2 text-sm">
              <div className="flex justify-between">
                <span className="text-gray-400">Tempo Base</span>
                <span className="text-white">{tempoBaseNum > 0 ? `${tempoBaseNum.toFixed(2)}s` : "—"}</span>
              </div>
              <hr className="border-gray-800" />
              <div className="flex justify-between text-xs">
                <span className="text-gray-500">Zona 2 ({zona2} × 2)</span>
                <span className="text-orange-400">+{Number(zona2) * 2}s</span>
              </div>
              <div className="flex justify-between text-xs">
                <span className="text-gray-500">Zona 5 ({zona5} × 5)</span>
                <span className="text-orange-400">+{Number(zona5) * 5}s</span>
              </div>
              <div className="flex justify-between text-xs">
                <span className="text-gray-500">Misses ({misses} × 10)</span>
                <span className="text-red-400">+{Number(misses) * 10}s</span>
              </div>
              <div className="flex justify-between text-xs">
                <span className="text-gray-500">EPs ({eps} × 4)</span>
                <span className="text-orange-400">+{Number(eps) * 4}s</span>
              </div>
              <div className="flex justify-between text-xs">
                <span className="text-gray-500">Reféns ({refens} × 10)</span>
                <span className="text-red-400">+{Number(refens) * 10}s</span>
              </div>
              <div className="flex justify-between text-xs">
                <span className="text-gray-500">Antidesp. ({antidesportiva} × 25)</span>
                <span className="text-red-400">+{Number(antidesportiva) * 25}s</span>
              </div>
              <div className="flex justify-between text-xs">
                <span className="text-gray-500">Tempo Exc.</span>
                <span className="text-orange-400">+{tempoExcedidoNum.toFixed(2)}s</span>
              </div>
              <hr className="border-gray-700" />
              <div className="flex justify-between">
                <span className="text-gray-400">Penalidades</span>
                <span className="text-orange-300">+{penalidades.toFixed(2)}s</span>
              </div>
              <hr className="border-gray-700" />
              <div className="flex justify-between font-bold mt-1">
                <span className="text-gray-200">TEMPO FINAL</span>
                <span className={`text-2xl ${corTempo}`}>{tempoFinal.toFixed(2)}s</span>
              </div>
              <p className="text-xs text-gray-600 text-center pt-1">Menor tempo = melhor colocação</p>
            </div>
          </div>
        </div>
      </div>
    </PageLayout>
  );
}
