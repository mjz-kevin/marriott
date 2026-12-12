import React from 'react'
import './styles.css'

export const metadata = {
  description: 'China CMS for Marriott',
  title: 'Marriott China CMS',
}

export default function RootLayout(props: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body>
        <main>{props.children}</main>
      </body>
    </html>
  )
}
