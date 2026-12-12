'use client';

import { useRef, useState } from 'react';

import { BlockBase } from '@marriott/shared-cms-renderer';
import { CtaTexts } from './CtaTexts';
import { NavBannerItemRender } from './NavCardItemRender';
import type { NavigationBannerItem } from './utils';
import { PopupContentBlock } from '../PopupContent/block-data';
import { RichText } from '../RichText/Component';
import { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical';
import { StickyNavBannerItemRender } from './NavTabItemRender';
import clsx from 'clsx';
import styles from './Component.module.scss';
import { useStickyObserver } from './StickyInHeader';

const TAB_NAV_HEIGHT = 50;
export type NavBannerBlockProps = {
  title: BlockBase & { description: SerializedEditorState };
  links: NavigationBannerItem[];
  blockName?: string;
  ctaTexts: NavigationBannerItem[];
  popupContents?: PopupContentBlock[];
};
/** Renders CMS `navigation-banner` (intro copy + pill nav links). */
export function NavBannerBlock({
  title,
  links,
  blockName,
  ctaTexts,
  popupContents,
}: NavBannerBlockProps) {
  const [activeBanner, setActiveBanner] = useState<NavigationBannerItem | null>(
    null
  );
  const bannerRef = useRef<HTMLElement>(null);

  const { isSticky } = useStickyObserver({
    sentinelRef: bannerRef,
    offset: 0,
  });
  const onActive = (item: NavigationBannerItem) => {
    setActiveBanner(item);
  };
  const scrollOffset = -TAB_NAV_HEIGHT;

  return (
    <section
      ref={bannerRef}
      className={styles.banner}
      data-block="navigation-banner"
      aria-label={blockName ?? 'Page navigation'}
    >
      {/* Always rendered to preserve document height so react-scroll positions stay accurate */}
      <div
        className={clsx(styles.navCard, { [styles.navCardHidden]: isSticky })}
      >
        {title ? (
          <RichText className={styles.title} data={title.description} />
        ) : null}
        {links.length > 0 ? (
          <nav
            className={styles.nav}
            aria-label={blockName ? `${blockName} links` : 'Section links'}
          >
            <ul className={styles.list}>
              {links.map((item) => (
                <NavBannerItemRender
                  key={item.id ?? item.label}
                  item={item}
                  offset={scrollOffset}
                  onActive={onActive}
                />
              ))}
            </ul>
          </nav>
        ) : null}
        <CtaTexts items={ctaTexts} popupContents={popupContents} />
      </div>
      {/* Fixed overlay when sticky — replaces the original position:sticky approach */}
      <div
        className={clsx(styles.stickyBanner, {
          [styles.stickyBannerVisible]: isSticky,
        })}
      >
        {links.map((item) => (
          <StickyNavBannerItemRender
            key={item.id ?? item.label}
            item={item}
            offset={scrollOffset}
            onActive={() => onActive(item)}
            isActive={activeBanner?.label === item.label}
          />
        ))}
      </div>
    </section>
  );
}
