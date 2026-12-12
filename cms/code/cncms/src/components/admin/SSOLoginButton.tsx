'use client'

import { useConfig } from '@payloadcms/ui'
import { useSearchParams } from 'next/navigation.js'
import React, { useEffect, useState } from 'react'

import { getSSOAuthorizeURL } from '@/plugins/sso/getSSOAuthorizeURL'

import { useI18nLabel } from './hooks/useI18nLabel'
import './SSOLoginButton.scss'

/**
 * Custom SSO login button for the Payload admin login page.
 * Replaces the default @payloadcms/plugin-oauth2 LoginButton to allow
 * configurable button text via the `buttonText` client prop.
 *
 * Props `disabled` and `endpointSlug` are injected automatically by the plugin.
 *
 * Implementation references: node_modules/@payloadcms/plugin-oauth2/dist/components/LoginButton/index.js
 */
export const SSOLoginButton: React.FC<{
  buttonText?: Record<string, string> | string
  disabled?: boolean
  endpointSlug: string
}> = ({
  buttonText = { en: 'Log in with Marriott SSO', zh: 'Marriott SSO 登录' },
  disabled,
  endpointSlug,
}) => {
  const label = useI18nLabel(buttonText)
  const loadingLabel = useI18nLabel({ en: 'Loading Marriott SSO', zh: 'Marriott SSO 加载中…' })
  const {
    config: {
      admin: { user: userSlug },
      routes: { api },
    },
  } = useConfig()
  const [authorizeURL, setAuthorizeURL] = useState('')
  const searchParams = useSearchParams()
  const payloadRedirect = searchParams.get('redirect')

  // Persist the original redirect destination in a cookie so the OAuth
  // callback can navigate the user back after authentication.
  // Validate that the redirect is a safe relative path to prevent cookie injection.
  useEffect(() => {
    if (payloadRedirect && !disabled) {
      const isRelativePath = payloadRedirect.startsWith('/') && !payloadRedirect.startsWith('//')
      const hasCookieInjectionChars = /[;\r\n]/.test(payloadRedirect)
      if (isRelativePath && !hasCookieInjectionChars) {
        document.cookie = `payloadRedirect=${encodeURIComponent(payloadRedirect)}; path=/`
      }
    }
  }, [payloadRedirect, disabled])

  // Same-origin fetch so it works on any host the admin is reached through
  // (multi-domain deployment, reverse proxies, dev tunnels).
  useEffect(() => {
    const getAuthorizeURL = async () => {
      const authorizeURL = await getSSOAuthorizeURL({
        apiRoute: api,
        endpointSlug,
        serverURL: window.location.origin,
        userSlug,
      })
      if (!disabled) {
        setAuthorizeURL(authorizeURL ?? '')
      }
    }
    void getAuthorizeURL()
  }, [api, userSlug, disabled, endpointSlug])

  // Plugin passes disabled=true when SSO is turned off — render nothing.
  if (disabled) {
    return null
  }

  // Until the authorize URL resolves, render the button disabled — an <a> with
  // an empty href navigates to the current page (a "blink"), not the IdP.
  const isReady = Boolean(authorizeURL)

  return (
    <div className="sso-login">
      {/* Using a plain <a> instead of Payload's <Button> for full control over Marriott brand styling */}
      <a
        aria-disabled={!isReady}
        className={`sso-login__btn${isReady ? '' : ' sso-login__btn--disabled'}`}
        href={isReady ? authorizeURL : undefined}
      >
        {isReady ? label : loadingLabel}
      </a>
    </div>
  )
}
