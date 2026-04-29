import Link from "next/link";
import { Target, Users, Trophy, ClipboardList, Plus } from "lucide-react";
import PageLayout from "@/components/PageLayout";

const cards = [
  {
    href: "/ipsc/competicoes",
    icon: <Trophy size={28} className="text-blue-400" />,
    title: "Competições",
    desc: "Criar e gerenciar competições IPSC",
    color: "hover:border-blue-500",
    bg: "bg-blue-600/10",
  },
  {
    href: "/ipsc/atletas",
    icon: <Users size={28} className="text-green-400" />,
    title: "Atletas",
    desc: "Cadastrar atletas por competição",
    color: "hover:border-green-500",
    bg: "bg-green-600/10",
  },
  {
    href: "/ipsc/pontuacao",
    icon: <ClipboardList size={28} className="text-yellow-400" />,
    title: "Pontuação",
    desc: "Registrar pontuações por pista",
    color: "hover:border-yellow-500",
    bg: "bg-yellow-600/10",
  },
  {
    href: "/ipsc/ranking",
    icon: <Target size={28} className="text-purple-400" />,
    title: "Ranking",
    desc: "Ver classificação geral e por divisão",
    color: "hover:border-purple-500",
    bg: "bg-purple-600/10",
  },
];

export default function IPSCPage() {
  return (
    <PageLayout title="IPSC" subtitle="International Practical Shooting Confederation" backHref="/">
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        {cards.map((c) => (
          <Link key={c.href} href={c.href} className="group block">
            <div className={`bg-gray-900 border border-gray-700 rounded-xl p-6 ${c.color} hover:bg-gray-800 transition-all duration-200`}>
              <div className={`w-12 h-12 ${c.bg} rounded-xl flex items-center justify-center mb-4`}>
                {c.icon}
              </div>
              <h3 className="text-lg font-semibold text-white mb-1">{c.title}</h3>
              <p className="text-gray-400 text-sm">{c.desc}</p>
            </div>
          </Link>
        ))}
      </div>
    </PageLayout>
  );
}
