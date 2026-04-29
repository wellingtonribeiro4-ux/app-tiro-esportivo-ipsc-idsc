'use client'

import { useEffect, useState } from "react";
import { Plus, Trash2, Users } from "lucide-react";
import PageLayout from "@/components/PageLayout";
import Button from "@/components/Button";
import Modal from "@/components/Modal";
import { Input, Select } from "@/components/FormFields";
import { supabase } from "@/lib/supabase";
import { AtletaIDSC, CompeticaoIDSC, DIVISOES_IDSC } from "@/lib/types";

export default function AtletasIDSCPage() {
  const [competicoes, setCompeticoes] = useState<CompeticaoIDSC[]>([]);
  const [atletas, setAtletas] = useState<AtletaIDSC[]>([]);
  const [compSel, setCompSel] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);

  const [nome, setNome] = useState("");
  const [telefone, setTelefone] = useState("");
  const [divisao, setDivisao] = useState(DIVISOES_IDSC[0]);
  const [calibre, setCalibre] = useState("");
  const [numeroArma, setNumeroArma] = useState("");
  const [modelo, setModelo] = useState("");
  const [fabricante, setFabricante] = useState("");
  const [fatorDeclarado, setFatorDeclarado] = useState("0");
  const [errors, setErrors] = useState<Record<string, string>>({});

  useEffect(() => {
    supabase.from("competicoes_idsc").select("*").order("nome").then(({ data }) => {
      setCompeticoes(data || []);
      if (data && data.length > 0) setCompSel(data[0].id);
    });
  }, []);

  useEffect(() => {
    if (!compSel) return;
    setLoading(true);
    supabase.from("atletas_idsc").select("*").eq("competicao_id", compSel).order("nome").then(({ data }) => {
      setAtletas(data || []);
      setLoading(false);
    });
  }, [compSel]);

  function resetForm() {
    setNome(""); setTelefone(""); setDivisao(DIVISOES_IDSC[0]); setCalibre("");
    setNumeroArma(""); setModelo(""); setFabricante(""); setFatorDeclarado("0"); setErrors({});
  }

  async function salvar() {
    const errs: Record<string, string> = {};
    if (!nome.trim()) errs.nome = "Nome é obrigatório";
    if (!calibre.trim()) errs.calibre = "Calibre é obrigatório";
    if (!compSel) errs.comp = "Selecione uma competição";
    if (Object.keys(errs).length > 0) { setErrors(errs); return; }

    setSaving(true);
    const { error } = await supabase.from("atletas_idsc").insert({
      nome: nome.trim(), telefone: telefone.trim(), divisao, calibre: calibre.trim(),
      numero_arma: numeroArma.trim(), modelo: modelo.trim(), fabricante: fabricante.trim(),
      fator_declarado: Number(fatorDeclarado), fator_verificado: 0,
      competicao_id: compSel,
    });
    setSaving(false);
    if (!error) {
      resetForm(); setModalOpen(false);
      supabase.from("atletas_idsc").select("*").eq("competicao_id", compSel!).order("nome").then(({ data }) => setAtletas(data || []));
    } else alert("Erro: " + error.message);
  }

  async function deletar(id: number) {
    if (!confirm("Excluir este atleta?")) return;
    await supabase.from("atletas_idsc").delete().eq("id", id);
    setAtletas((prev) => prev.filter((a) => a.id !== id));
  }

  const compOptions = competicoes.map((c) => ({ value: String(c.id), label: c.nome }));
  const divisaoOptions = DIVISOES_IDSC.map((d) => ({ value: d, label: d }));

  return (
    <PageLayout
      title="Atletas IDSC"
      backHref="/idsc"
      actions={
        <Button icon={<Plus size={16} />} onClick={() => setModalOpen(true)} disabled={!compSel}>Novo Atleta</Button>
      }
    >
      {competicoes.length > 0 && (
        <div className="mb-4">
          <Select label="Competição" options={compOptions} value={compSel ? String(compSel) : ""}
            onChange={(e) => setCompSel(Number(e.target.value))} />
        </div>
      )}

      {!compSel ? (
        <div className="text-center text-gray-500 py-20">
          <Users size={48} className="mx-auto mb-4 opacity-30" />
          <p>Nenhuma competição IDSC encontrada</p>
        </div>
      ) : loading ? (
        <div className="text-center text-gray-500 py-20">Carregando...</div>
      ) : atletas.length === 0 ? (
        <div className="text-center text-gray-500 py-20">
          <Users size={48} className="mx-auto mb-4 opacity-30" />
          <p>Nenhum atleta cadastrado</p>
        </div>
      ) : (
        <div className="grid gap-3">
          {atletas.map((a) => (
            <div key={a.id} className="bg-gray-900 border border-gray-700 rounded-xl p-4 flex items-center justify-between gap-3">
              <div>
                <p className="text-white font-medium">{a.nome}</p>
                <div className="flex flex-wrap gap-3 mt-1 text-xs text-gray-400">
                  <span className="bg-orange-600/20 text-orange-300 px-2 py-0.5 rounded-full">{a.divisao}</span>
                  {a.calibre && <span>Calibre: {a.calibre}</span>}
                  {a.modelo && <span>Arma: {a.modelo}</span>}
                  {a.fator_declarado > 0 && <span>Fator: {a.fator_declarado}</span>}
                </div>
              </div>
              <button onClick={() => deletar(a.id)} className="text-gray-600 hover:text-red-400 transition-colors shrink-0">
                <Trash2 size={16} />
              </button>
            </div>
          ))}
        </div>
      )}

      <Modal isOpen={modalOpen} onClose={() => { setModalOpen(false); resetForm(); }} title="Novo Atleta IDSC" size="md">
        <div className="flex flex-col gap-4">
          <Input label="Nome *" value={nome} onChange={(e) => setNome(e.target.value)} error={errors.nome} />
          <Input label="Telefone" value={telefone} onChange={(e) => setTelefone(e.target.value)} />
          <Select label="Divisão *" options={divisaoOptions} value={divisao} onChange={(e) => setDivisao(e.target.value)} />
          <Input label="Calibre *" value={calibre} onChange={(e) => setCalibre(e.target.value)} placeholder="Ex: 9mm, .40, .38" error={errors.calibre} />
          <div className="grid grid-cols-2 gap-3">
            <Input label="Nº Arma" value={numeroArma} onChange={(e) => setNumeroArma(e.target.value)} />
            <Input label="Modelo" value={modelo} onChange={(e) => setModelo(e.target.value)} />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <Input label="Fabricante" value={fabricante} onChange={(e) => setFabricante(e.target.value)} />
            <Input label="Fator Declarado" type="number" min="0" value={fatorDeclarado} onChange={(e) => setFatorDeclarado(e.target.value)} />
          </div>
          <div className="flex gap-3 pt-2">
            <Button variant="ghost" className="flex-1" onClick={() => { setModalOpen(false); resetForm(); }}>Cancelar</Button>
            <Button className="flex-1" loading={saving} onClick={salvar}>Salvar</Button>
          </div>
        </div>
      </Modal>
    </PageLayout>
  );
}
