import { type ReactElement } from 'react';
import styles from './Component.module.scss';
import { findBlock } from '../../utils';
import { extractPlainTextLinesFromLexicalPayload } from '../../utils';
import { getContentById } from '../../services/cms-page';
import { LinkageDrawer } from '../LinkageDrawer/Component';
import { ErrorSection } from '../PromoProgressBanner/ErrorHandler';
import { TrackingButton } from '../../atoms/Tracking/Component';

export interface PageFooterProps {
  readonly blockName?: string | null;
  readonly layout?: readonly {
    readonly id?: string;
    readonly blockType?: string;
    readonly layout?: readonly unknown[];
  }[];
}

export async function PageFooter({
  blockName,
  layout,
}: PageFooterProps): Promise<ReactElement | null> {
  const sections = layout ?? [];
  const declaration = findBlock(sections as any[], 'footer-declaration');
  const ctaItems = findBlock(sections as any[], 'cta');
  const qaItems = ctaItems?.layout ?? [];
  const logo = findBlock(sections as any[], 'brand-logo');
  const brandImage = (logo?.layout?.[0] as any) || null;
  const content = declaration?.layout?.[0];
  const declarationLines = extractPlainTextLinesFromLexicalPayload(
    content?.description ?? ''
  );

  const popupItems = await Promise.all(
    qaItems.map(async (item: any) => {
      const urlParams = new URLSearchParams(item.url ?? '');
      const id = urlParams.get('id') ?? '';
      const content = await getContentById(id);
      return { item, content };
    })
  );

  return (
    <>
      <ErrorSection />
      <footer className={styles.footer} aria-label={blockName ?? 'Footer'}>
        <div className={styles.content}>
          {declarationLines.length > 0 && (
            <div className={styles.declaration}>
              {declarationLines.map((line, index) => (
                <p key={index} className={styles.declarationText}>
                  {line}
                </p>
              ))}
            </div>
          )}
          <div className={styles.ctaSection}>
            {popupItems.map(({ item, content }: any) => (
              <LinkageDrawer
                key={item.id ?? ''}
                section={content}
                label={
                  <TrackingButton
                    tracking={item.tracking}
                    label={item.label}
                    className={styles.ctaButton}
                  >
                    {item.label}
                  </TrackingButton>
                }
              ></LinkageDrawer>
            ))}
          </div>
          <div className={styles.brandSection}>
            <img
              className={styles.brandImage}
              alt="品牌logo"
              src={brandImage?.image?.url ?? ''}
            />
          </div>
        </div>
      </footer>
    </>
  );
}

export default PageFooter;
