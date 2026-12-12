import './global.css';

import { Noto_Sans_SC } from 'next/font/google';

import { BodyStyleOverrides } from '../components/BodyStyleOverrides';

const notoSansSC = Noto_Sans_SC({
  subsets: ['latin'],
  weight: ['300', '400', '500', '700'],
  variable: '--font-noto-sans-sc',
  display: 'swap',
});

export const metadata = {
  title: 'Legal Page',
  description: 'Marriott Legal Page',
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="zh-CN" className={notoSansSC.variable}>
      <body>
        <BodyStyleOverrides />
        {children}
      </body>
    </html>
  );
}
