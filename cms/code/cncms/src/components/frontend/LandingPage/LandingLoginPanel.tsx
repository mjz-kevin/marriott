'use client'

import { useEffect, useState } from 'react'

import { MarriottBonvoyLogo } from '@/components/MarriottBonvoyLogo'
import { MarriottSquiggleMark } from '@/components/MarriottSquiggleMark'
import { MARRIOTT_SSO_STRATEGY_NAME } from '@/plugins/sso/constants'
import { getSSOAuthorizeURL } from '@/plugins/sso/getSSOAuthorizeURL'
import { useBrowserI18nLabel } from '@/utilities/useBrowserI18nLabel'

import styles from './landing-page.module.css'

const ADMIN_PATH = '/admin'
const WELCOME_SUBTITLE = '欢迎开启今日内容管理工作'

const i18n = {
  title: { en: 'Marriott China CMS', zh: '万豪中国 CMS' },
  loggedOutMessage: {
    en: 'Access your content management platform and continue managing experiences.',
    zh: '访问内容管理平台，继续管理体验内容。',
  },
  loggedInMessage: {
    en: 'You are already signed in. Continue directly to the CMS dashboard.',
    zh: '你已登录，可直接进入 CMS 管理后台。',
  },
  loadingMessage: {
    en: 'Checking your sign-in status.',
    zh: '正在检查你的登录状态。',
  },
  loadingLabel: { en: 'Preparing sign in', zh: '正在准备登录' },
  loginLabel: { en: 'Login with Marriott', zh: '使用 Marriott 登录' },
  loggedInLabel: { en: 'Go to Dashboard', zh: '进入管理后台' },
}

type LoginPanelState =
  | { status: 'authenticated' }
  | { href: string; status: 'unauthenticated' }
  | { status: 'loading' }

type PayloadMeResponse = {
  user?: unknown
}

async function getCurrentUser(): Promise<unknown | null> {
  const response = await fetch('/api/users/me', { credentials: 'include' })
  if (!response.ok) return null

  const data = (await response.json()) as PayloadMeResponse
  return data.user ?? null
}

export function LandingLoginPanel() {
  const [state, setState] = useState<LoginPanelState>({ status: 'loading' })

  const t_title = useBrowserI18nLabel(i18n.title)
  const t_loggedOutMessage = useBrowserI18nLabel(i18n.loggedOutMessage)
  const t_loggedInMessage = useBrowserI18nLabel(i18n.loggedInMessage)
  const t_loadingMessage = useBrowserI18nLabel(i18n.loadingMessage)
  const t_loadingLabel = useBrowserI18nLabel(i18n.loadingLabel)
  const t_loginLabel = useBrowserI18nLabel(i18n.loginLabel)
  const t_loggedInLabel = useBrowserI18nLabel(i18n.loggedInLabel)

  useEffect(() => {
    let isMounted = true

    const loadLoginState = async () => {
      try {
        const user = await getCurrentUser()
        if (!isMounted) return

        if (user) {
          setState({ status: 'authenticated' })
          return
        }

        const authorizeURL = await getSSOAuthorizeURL({
          apiRoute: '/api',
          endpointSlug: MARRIOTT_SSO_STRATEGY_NAME,
          serverURL: window.location.origin,
          userSlug: 'users',
        })
        if (isMounted) {
          setState({ href: authorizeURL || ADMIN_PATH, status: 'unauthenticated' })
        }
      } catch {
        if (isMounted) {
          setState({ href: ADMIN_PATH, status: 'unauthenticated' })
        }
      }
    }

    void loadLoginState()

    return () => {
      isMounted = false
    }
  }, [])

  const isLoading = state.status === 'loading'
  const statusMessage =
    state.status === 'authenticated'
      ? t_loggedInMessage
      : isLoading
        ? t_loadingMessage
        : t_loggedOutMessage

  return (
    <div className={styles.loginPanel}>
      <header className={styles.loginPanelHeader}>
        <MarriottSquiggleMark aria-hidden className={styles.loginPanelSquiggle} />
        <MarriottBonvoyLogo aria-hidden className={styles.loginPanelBrand} />
      </header>

      <div className={styles.loginPanelBody}>
        <h1 id="login-landing-title">{t_title}</h1>
        <p className={styles.loginPanelWelcome}>{WELCOME_SUBTITLE}</p>
      </div>

      <div className={styles.loginPanelFooter}>
        <p aria-live="polite" className={styles.loginPanelStatus}>
          {statusMessage}
        </p>

        {isLoading ? (
          <span
            aria-busy="true"
            className={`${styles.loginPanelButton} ${styles.loginPanelLoading}`}
          >
            <span className={styles.loginPanelSpinner} />
            {t_loadingLabel}
          </span>
        ) : (
          <a
            className={styles.loginPanelButton}
            href={state.status === 'authenticated' ? ADMIN_PATH : state.href}
          >
            {state.status === 'authenticated' ? t_loggedInLabel : t_loginLabel}
          </a>
        )}
      </div>
    </div>
  )
}
