'use client'

import { useEffect, useState } from "react";
import { Plus, Trash2, Trophy, CalendarDays, MapPin } from "lucide-react";
import PageLayout from "@/components/PageLayout";
import Button from "@/components/Button";
import Modal from "@/components/Modal";
import { Input, Textarea } from "@/components/FormFields";
import { supabase } from "@/lib/supabase";
import { Competicao, MODALIDADES_IPSC } from "@/lib/types";

export default function CompeticoesIPSCPage() {
  const [competicoes, setCompeticoes] = useState<Competicao[]>([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);

  const [nome, setNome] = useState("");
  const [data, setData] = useState("");
  const [local, setLocal] = useState("");
  const [observacoes, setObservacoes] = useState("");
  const [modalidadesSel, setModalidadesSel] = useState<string[]>([]);
  const [errors, setErrors] = useState<Record<string, string>>({});

  async function carregar() {
    setLoading(true);
    const { data: rows } = await supabase
      .from("competicoes")
      .select("*")
      .order("created_at", { ascending: false });
    setCompeticoes(rows || []);
    setLoading(false);
  }

  useEffect(() => { carregar(); }, []);

  function toggleModalidade(m: string) {
    setModalidadesSel((prev) =>
      prev.includes(m) ? prev.filter((x) => x !== m) : [...prev, m]
    );
  }

  function resetForm() {
    setNome(""); setData(""); setLocal(""); setObservacoes("");
    setModalidadesSel([]); setErrors({});
  }

  async function salvar() {
    const errs: Record<string, string> = {};
    if (!nome.trim()) errs.nome = "Nome é obrigatório";
    if (!data) errs.data = "Data é obrigatória";
    if (modalidadesSel.length === 0) errs.modalidades = "Selecione ao menos uma modalidade";
    if (Object.keys(errs).length > 0) { setErrors(errs); return; }

    setSaving(true);
    const { error } = await supabase.from("competicoes").insert({
      nome: nome.trim(),
      data,
      local: local.trim(),
      modalidades: JSON.stringify(modalidadesSel),
      observacoes: observacoes.trim(),
    });
    setSaving(false);
    if (!error) { resetForm(); setModalOpen(false); carregar(); }
    else alert("Erro ao salvar: " + error.message);
  }

  async function deletar(id: number) {
    if (!confirm("Excluir esta competição e todos os dados vinculados?")) return;
    await supabase.from("competicoes").delete().eq("id", id);
    carregar();
  }

  return (
    <PageLayout
      title="Competições IPSC"
      backHref="/ipsc"
      actions={
        <Button icon={<Plus size={16} />} onClick={() => setModalOpen(true)}>
          Nova Competição
        </Button>
      }
    >
      {loading ? (
        <div className="text-center text-gray-500 py-20">Carregando...</div>
      ) : competicoes.length === 0 ? (
        <div className="text-center text-gray-500 py-20">
          <Trophy size={48} className="mx-auto mb-4 opacity-30" />
          <p>Nenhuma competição cadastrada</p>
          <p className="text-sm mt-1">Clique em "Nova Competição" para começar</p>
        </div>
      ) : (
        <div className="grid gap-3">
          {competicoes.map((c) => {
            const mods: string[] = JSON.parse(c.modalidades || "[]");
            return (
              <div key={c.id} className="bg-gray-900 border border-gray-700 rounded-xl p-5 flex items-start justify-between gap-4">
                <div className="flex-1 min-w-0">
                  <h3 className="text-white font-semibold text-base truncate">{c.nome}</h3>
                  <div className="flex flex-wrap gap-3 mt-2 text-sm text-gray-400">
                    {c.data && (
                      <span className="flex items-center gap-1">
                        <CalendarDays size={14} /> {c.data}
                      </span>
                    )}
                    {c.local && (
                      <span className="flex items-center gap-1">
                        <MapPin size={14} /> {c.local}
                      </span>
                    )}
                  </div>
                  <div className="flex flex-wrap gap-1 mt-2">
                    {mods.map((m) => (
                      <span key={m} className="text-xs bg-blue-600/20 text-blue-300 px-2 py-0.5 rounded-full">
                        {m}
                      </span>
                    ))}
                  </div>
                </div>
                <button
                  onClick={() => deletar(c.id)}
                  className="text-gray-600 hover:text-red-400 transition-colors shrink-0"
                >
                  <Trash2 size={18} />
                </button>
              </div>
            );
          })}
        </div>
      )}

      <Modal isOpen={modalOpen} onClose={() => { setModalOpen(false); resetForm(); }} title="Nova Competição IPSC" size="md">
        <div className="flex flex-col gap-4">
          <Input label="Nome da Competição *" value={nome} onChange={(e) => setNome(e.target.value)} placeholder="Ex: Campeonato Estadual 2025" error={errors.nome} />
          <Input label="Data *" type="date" value={data} onChange={(e) => setData(e.target.value)} error={errors.data} />
          <Input label="Local" value={local} onChange={(e) => setLocal(e.target.value)} placeholder="Ex: Clube de Tiro SP" />

          <div>
            <p className="text-sm font-medium text-gray-300 mb-2">Modalidades *</p>
            <div className="grid grid-cols-2 gap-2">
              {MODALIDADES_IPSC.map((m) => (
                <label key={m} className="flex items-center gap-2 cursor-pointer group">
                  <input
                    type="checkbox"
                    checked={modalidadesSel.includes(m)}
                    onChange={() => toggleModalidade(m)}
                    className="w-4 h-4 accent-blue-500"
                  />
                  <span className="text-sm text-gray-300 group-hover:text-white">{m}</span>
                </label>
              ))}
            </div>
            {errors.modalidades && <p className="text-xs text-red-400 mt-1">{errors.modalidades}</p>}
          </div>

          <Textarea label="Observações" value={observacoes} onChange={(e) => setObservacoes(e.target.value)} placeholder="Informações adicionais..." />

          <div className="flex gap-3 pt-2">
            <Button variant="ghost" className="flex-1" onClick={() => { setModalOpen(false); resetForm(); }}>Cancelar</Button>
            <Button className="flex-1" loading={saving} onClick={salvar}>Salvar</Button>
          </div>
        </div>
      </Modal>
    </PageLayout>
  );
}
