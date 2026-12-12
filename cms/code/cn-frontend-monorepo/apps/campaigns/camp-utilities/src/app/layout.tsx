import type { ReactNode } from 'react';
import './global.css';

export const metadata = {
  title: 'App Download',
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="zh-CN">
      <body>{children}</body>
    </html>
  );
}
