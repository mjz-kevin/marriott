'use client';

import React from 'react';

import { isWebLink, openDeepLink, openWeb } from '../../../services/h5-bridge';
import { trackMemberDayClick } from '../model/tracking';
import { useMemberDayTrackingPageName } from '../components/MemberDayTrackingProvider';

import type { MemberDayTracking } from '../model/types';

type DeepLinkTarget = {
  appLink: string;
  cnWebLink?: string;
};

type MemberDayLinkProps = Omit<
  React.AnchorHTMLAttributes<HTMLAnchorElement>,
  'href'
> & {
  disabled?: boolean | null;
  href?: string | null;
  tracking?: MemberDayTracking | null;
};

const deepLinkAction = 'marriott-deep-link';

export const parseMemberDayDeepLinkTarget = (
  target?: string | null
): DeepLinkTarget | null => {
  if (!target) return null;

  if (target.startsWith('marriottcn://') || target.startsWith('weixin://')) {
    return { appLink: target };
  }

  const queryIndex = target.indexOf('?');
  const queryString =
    target.startsWith('?') || target.startsWith('#')
      ? target.slice(1)
      : queryIndex >= 0
      ? target.slice(queryIndex + 1)
      : '';

  if (!queryString) return null;

  const params = new URLSearchParams(queryString);
  const action = params.get('action');
  const appLink = params.get('appLink');

  if (action !== deepLinkAction || !appLink) return null;

  return {
    appLink,
    cnWebLink: params.get('cnWebLink') ?? undefined,
  };
};

export const MemberDayLink: React.FC<MemberDayLinkProps> = ({
  children,
  disabled = false,
  href,
  onClick,
  tracking,
  ...anchorProps
}) => {
  const deepLinkTarget = parseMemberDayDeepLinkTarget(href);
  const pageName = useMemberDayTrackingPageName();

  const handleClick = (event: React.MouseEvent<HTMLAnchorElement>) => {
    onClick?.(event);

    if (event.defaultPrevented || disabled) return;

    trackMemberDayClick(tracking, pageName);

    if (href?.startsWith('#')) {
      event.preventDefault();
      const id = decodeURIComponent(href.slice(1));
      const element = document.getElementById(id);
      if (element) {
        window.requestAnimationFrame(() => {
          const scrollRoot =
            document.scrollingElement ?? document.documentElement;
          const top =
            element.getBoundingClientRect().top +
            (scrollRoot.scrollTop || window.pageYOffset);
          scrollRoot.scrollTo({ top, behavior: 'smooth' });
        });
      }
      return;
    }

    if (isWebLink(href)) {
      event.preventDefault();
      openWeb(href);
      return;
    }

    if (!deepLinkTarget) return;

    event.preventDefault();
    if (deepLinkTarget.cnWebLink) {
      openDeepLink(deepLinkTarget.appLink, deepLinkTarget.cnWebLink);
      return;
    }

    openDeepLink(deepLinkTarget.appLink);
  };

  return (
    <a
      {...anchorProps}
      aria-disabled={disabled ? 'true' : anchorProps['aria-disabled']}
      href={disabled ? undefined : href ?? '#'}
      onClick={handleClick}
    >
      {children}
    </a>
  );
};
