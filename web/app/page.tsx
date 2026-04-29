import Link from "next/link";
import { Target, Award } from "lucide-react";

export default function Home() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center bg-gray-950 p-6">
      <div className="text-center mb-12">
        <div className="flex items-center justify-center gap-3 mb-4">
          <Target size={40} className="text-blue-400" />
          <h1 className="text-4xl font-bold text-white">Tiro Esportivo</h1>
        </div>
        <p className="text-gray-400 text-lg">Sistema de gestão de competições</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6 w-full max-w-2xl">
        <Link href="/ipsc" className="group block">
          <div className="bg-gray-900 border border-gray-700 rounded-2xl p-8 hover:border-blue-500 hover:bg-gray-800 transition-all duration-200 text-center">
            <div className="w-16 h-16 bg-blue-600/20 rounded-2xl flex items-center justify-center mx-auto mb-4 group-hover:bg-blue-600/30 transition-colors">
              <Target size={32} className="text-blue-400" />
            </div>
            <h2 className="text-2xl font-bold text-white mb-2">IPSC</h2>
            <p className="text-gray-400 text-sm">International Practical Shooting Confederation</p>
            <p className="text-gray-500 text-xs mt-2">Pontuação por acertos e fator</p>
          </div>
        </Link>

        <Link href="/idsc" className="group block">
          <div className="bg-gray-900 border border-gray-700 rounded-2xl p-8 hover:border-orange-500 hover:bg-gray-800 transition-all duration-200 text-center">
            <div className="w-16 h-16 bg-orange-600/20 rounded-2xl flex items-center justify-center mx-auto mb-4 group-hover:bg-orange-600/30 transition-colors">
              <Award size={32} className="text-orange-400" />
            </div>
            <h2 className="text-2xl font-bold text-white mb-2">IDSC</h2>
            <p className="text-gray-400 text-sm">International Dynamic Shooting Confederation</p>
            <p className="text-gray-500 text-xs mt-2">Pontuação por tempo — menor tempo vence</p>
          </div>
        </Link>
      </div>

      <p className="text-gray-600 text-xs mt-12">Selecione a modalidade para começar</p>
    </main>
  );
}
