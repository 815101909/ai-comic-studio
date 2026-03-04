import type { Metadata } from 'next'
import { Inter, Noto_Sans_SC } from 'next/font/google'
import './globals.css'

const inter = Inter({ subsets: ['latin'], variable: '--font-inter' })
const notoSansSC = Noto_Sans_SC({ subsets: ['latin'], weight: ['400', '500', '600', '700'], variable: '--font-noto-sc' })

export const metadata: Metadata = {
  title: 'MangaAI - AI\u6f2b\u5267\u521b\u4f5c\u5e73\u53f0',
  description: '\u4f7f\u7528AI\u6280\u672f\u4e00\u952e\u751f\u6210\u6f2b\u5267\u6545\u4e8b\u3001\u89d2\u8272\u3001\u5206\u955c\u548c\u89c6\u9891\uff0c\u8ba9\u6bcf\u4e2a\u4eba\u90fd\u80fd\u6210\u4e3a\u6f2b\u5267\u521b\u4f5c\u8005',
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <html lang="zh-CN">
      <body className={`${inter.variable} ${notoSansSC.variable} font-sans antialiased`}>
        {children}
      </body>
    </html>
  )
}
