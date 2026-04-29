'use client'

import { ReactNode } from 'react'
import Link from 'next/link'
import { ArrowLeft } from 'lucide-react'

interface PageLayoutProps {
  title: string
  subtitle?: string
  backHref?: string
  backLabel?: string
  children: ReactNode
  actions?: ReactNode
}

export default function PageLayout({
  title,
  subtitle,
  backHref,
  backLabel = 'Voltar',
  children,
  actions,
}: PageLayoutProps) {
  return (
    <div className="min-h-screen bg-gray-950 text-white">
      <div className="max-w-5xl mx-auto px-4 py-6">
        {/* Header */}
        <div className="mb-6">
          {backHref && (
            <Link
              href={backHref}
              className="inline-flex items-center gap-2 text-gray-400 hover:text-white transition-colors mb-4 text-sm"
            >
              <ArrowLeft size={16} />
              {backLabel}
            </Link>
          )}
          <div className="flex items-start justify-between gap-4">
            <div>
              <h1 className="text-2xl font-bold text-white">{title}</h1>
              {subtitle && (
                <p className="text-gray-400 mt-1 text-sm">{subtitle}</p>
              )}
            </div>
            {actions && <div className="flex gap-2 shrink-0">{actions}</div>}
          </div>
        </div>

        {/* Content */}
        {children}
      </div>
    </div>
  )
}
