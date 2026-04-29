'use client'

import { useEffect, useState } from "react";
import { Plus, Trash2, Trophy, CalendarDays, MapPin } from "lucide-react";
import PageLayout from "@/components/PageLayout";
import Button from "@/components/Button";
import Modal from "@/components/Modal";
import { Input, Select, Textarea } from "@/components/FormFields";
import { supabase } from "@/lib/supabase";
import { CompeticaoIDSC, TIPOS_COMPETICAO, NIVEIS_COMPETICAO, PISTAS_IDSC } from "@/lib/types";

export default function CompeticoesIDSCPage() {
  const [competicoes, setCompeticoes] = useState<CompeticaoIDSC[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);

  const [nome, setNome] = useState("");
  const [data, setData] = useState("");
  const [local, setLocal] = useState("");
  const [tipo, setTipo] = useState(TIPOS_COMPETICAO[0]);
  const [nivel, setNivel] = useState(NIVEIS_COMPETICAO[0]);
  const [observacoes, setObservacoes] = useState("");
  const [pistasSel, setPistasSel] = useState<string[]>([]);
  const [errors, setErrors] = useState<Record<string, string>>({});

  async function carregar() {
    setLoading(true);
    const { data: rows } = await supabase.from("competicoes_idsc").select("*").order("created_at", { ascending: false });
    setCompeticoes(rows || []);
    setLoading(false);
  }

  useEffect(() => { carregar(); }, []);

  function togglePista(p: string) {
    setPistasSel((prev) => prev.includes(p) ? prev.filter((x) => x !== p) : [...prev, p]);
  }

  function resetForm() {
    setNome(""); setData(""); setLocal(""); setObservacoes("");
    setTipo(TIPOS_COMPETICAO[0]); setNivel(NIVEIS_COMPETICAO[0]);
    setPistasSel([]); setErrors({});
  }

  async function salvar() {
    const errs: Record<string, string> = {};
    if (!nome.trim() || nome.length < 3) errs.nome = "Nome deve ter pelo menos 3 caracteres";
    if (!data) errs.data = "Data é obrigatória";
    if (pistasSel.length < 3) errs.pistas = "Selecione pelo menos 3 pistas";
    if (Object.keys(errs).length > 0) { setErrors(errs); return; }

    setSaving(true);
    const { error } = await supabase.from("competicoes_idsc").insert({
      nome: nome.trim(), data, local: local.trim(),
      tipo, nivel, pistas: JSON.stringify(pistasSel), observacoes: observacoes.trim(),
    });
    setSaving(false);
    if (!error) { resetForm(); setModalOpen(false); carregar(); }
    else alert("Erro: " + error.message);
  }

  async function deletar(id: number) {
    if (!confirm("Excluir esta competição IDSC?")) return;
    await supabase.from("competicoes_idsc").delete().eq("id", id);
    carregar();
  }

  const tipoOptions = TIPOS_COMPETICAO.map((t) => ({ value: t, label: t }));
  const nivelOptions = NIVEIS_COMPETICAO.map((n) => ({ value: n, label: n }));

  return (
    <PageLayout
      title="Competições IDSC"
      backHref="/idsc"
      actions={
        <Button icon={<Plus size={16} />} onClick={() => setModalOpen(true)}>Nova Competição</Button>
      }
    >
      {loading ? (
        <div className="text-center text-gray-500 py-20">Carregando...</div>
      ) : competicoes.length === 0 ? (
        <div className="text-center text-gray-500 py-20">
          <Trophy size={48} className="mx-auto mb-4 opacity-30" />
          <p>Nenhuma competição cadastrada</p>
        </div>
      ) : (
        <div className="grid gap-3">
          {competicoes.map((c) => {
            const pistas: string[] = JSON.parse(c.pistas || "[]");
            return (
              <div key={c.id} className="bg-gray-900 border border-gray-700 rounded-xl p-5 flex items-start justify-between gap-4">
                <div className="flex-1 min-w-0">
                  <h3 className="text-white font-semibold truncate">{c.nome}</h3>
                  <div className="flex flex-wrap gap-3 mt-2 text-sm text-gray-400">
                    {c.data && <span className="flex items-center gap-1"><CalendarDays size={14} /> {c.data}</span>}
                    {c.local && <span className="flex items-center gap-1"><MapPin size={14} /> {c.local}</span>}
                  </div>
                  <div className="flex flex-wrap gap-1 mt-2">
                    <span className="text-xs bg-orange-600/20 text-orange-300 px-2 py-0.5 rounded-full">{c.tipo}</span>
                    <span className="text-xs bg-gray-700 text-gray-300 px-2 py-0.5 rounded-full">{c.nivel}</span>
                    <span className="text-xs bg-gray-700 text-gray-400 px-2 py-0.5 rounded-full">{pistas.length} pistas</span>
                  </div>
                </div>
                <button onClick={() => deletar(c.id)} className="text-gray-600 hover:text-red-400 transition-colors shrink-0">
                  <Trash2 size={18} />
                </button>
              </div>
            );
          })}
        </div>
      )}

      <Modal isOpen={modalOpen} onClose={() => { setModalOpen(false); resetForm(); }} title="Nova Competição IDSC" size="lg">
        <div className="flex flex-col gap-4">
          <Input label="Nome *" value={nome} onChange={(e) => setNome(e.target.value)} error={errors.nome} placeholder="Ex: Copa IDSC 2025" />
          <Input label="Data *" type="date" value={data} onChange={(e) => setData(e.target.value)} error={errors.data} />
          <Input label="Local" value={local} onChange={(e) => setLocal(e.target.value)} placeholder="Ex: Clube de Tiro SP" />
          <div className="grid grid-cols-2 gap-3">
            <Select label="Tipo" options={tipoOptions} value={tipo} onChange={(e) => setTipo(e.target.value)} />
            <Select label="Nível" options={nivelOptions} value={nivel} onChange={(e) => setNivel(e.target.value)} />
          </div>

          <div>
            <p className="text-sm font-medium text-gray-300 mb-2">
              Pistas * <span className="text-gray-500 font-normal">({pistasSel.length} selecionadas — mín. 3)</span>
            </p>
            <div className="space-y-2 max-h-48 overflow-y-auto pr-1">
              {PISTAS_IDSC.map((p) => (
                <label key={p} className="flex items-center gap-2 cursor-pointer group">
                  <input type="checkbox" checked={pistasSel.includes(p)} onChange={() => togglePista(p)} className="w-4 h-4 accent-orange-500" />
                  <span className="text-sm text-gray-300 group-hover:text-white">{p}</span>
                </label>
              ))}
            </div>
            {errors.pistas && <p className="text-xs text-red-400 mt-1">{errors.pistas}</p>}
          </div>

          <Textarea label="Observações" value={observacoes} onChange={(e) => setObservacoes(e.target.value)} />

          <div className="flex gap-3 pt-2">
            <Button variant="ghost" className="flex-1" onClick={() => { setModalOpen(false); resetForm(); }}>Cancelar</Button>
            <Button className="flex-1" loading={saving} onClick={salvar}>Salvar</Button>
          </div>
        </div>
      </Modal>
    </PageLayout>
  );
}
