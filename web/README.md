# Tiro Esportivo IPSC/IDSC — Web

Sistema de gestão de competições de tiro esportivo, com suporte às modalidades **IPSC** e **IDSC**.

## Stack
- **Next.js 15** (App Router) + TypeScript
- **Tailwind CSS** para estilos
- **Supabase** (PostgreSQL) como banco de dados
- **Vercel** para deploy

## Configuração Rápida

### 1. Supabase
1. Acesse [supabase.com](https://supabase.com) e crie um projeto gratuito
2. Vá em **SQL Editor → New query**, cole o conteúdo de `supabase/schema.sql` e execute
3. Copie a **Project URL** e a **anon key** em *Project Settings → API*

### 2. Variáveis de ambiente
Crie `web/.env.local`:
```env
NEXT_PUBLIC_SUPABASE_URL=https://SEU_PROJETO.supabase.co
NEXT_PUBLIC_SUPABASE_ANON_KEY=sua_chave_anon_aqui
```

### 3. Executar localmente
```bash
cd web
npm install
npm run dev
```

## Deploy Vercel
1. Importe o repositório no [vercel.com](https://vercel.com)
2. Configure **Root Directory** como `web`
3. Adicione as variáveis de ambiente
4. Deploy automático a cada push no GitHub!

## Getting Started

First, run the development server:

```bash
npm run dev
# or
yarn dev
# or
pnpm dev
# or
bun dev
```

Open [http://localhost:3000](http://localhost:3000) with your browser to see the result.

You can start editing the page by modifying `app/page.tsx`. The page auto-updates as you edit the file.

This project uses [`next/font`](https://nextjs.org/docs/app/building-your-application/optimizing/fonts) to automatically optimize and load [Geist](https://vercel.com/font), a new font family for Vercel.

## Learn More

To learn more about Next.js, take a look at the following resources:

- [Next.js Documentation](https://nextjs.org/docs) - learn about Next.js features and API.
- [Learn Next.js](https://nextjs.org/learn) - an interactive Next.js tutorial.

You can check out [the Next.js GitHub repository](https://github.com/vercel/next.js) - your feedback and contributions are welcome!

## Deploy on Vercel

The easiest way to deploy your Next.js app is to use the [Vercel Platform](https://vercel.com/new?utm_medium=default-template&filter=next.js&utm_source=create-next-app&utm_campaign=create-next-app-readme) from the creators of Next.js.

Check out our [Next.js deployment documentation](https://nextjs.org/docs/app/building-your-application/deploying) for more details.
