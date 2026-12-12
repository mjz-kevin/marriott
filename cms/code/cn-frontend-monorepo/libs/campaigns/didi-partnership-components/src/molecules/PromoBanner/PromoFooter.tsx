import {
  CtaItemProps,
  CtaTextItem,
  PromoCta,
  RenderItemItem,
} from './PromoCta';

import { getContentById } from '../../services';
import styles from './PromoFooter.module.scss';

export const PromoFooter = async ({
  ctaText,
  ctaButton,
}: {
  ctaText?: CtaTextItem[];
  ctaButton?: CtaItemProps[];
}) => {
  const footNoteItems = await Promise.all(
    ctaText?.map(async (item) => {
      const urlParams = new URLSearchParams(item.url || '');
      const content = await getContentById(urlParams.get('id') || '');
      return {
        ...item,
        content,
      };
    }) || []
  );
  const hasFootnotes = footNoteItems.length > 0;
  const hasButtons = (ctaButton?.length ?? 0) > 0;
  if (!hasFootnotes && !hasButtons) {
    return null;
  }
  return (
    <footer className={styles.footer}>
      {hasFootnotes && (
        <div className={styles.footnote}>
          {footNoteItems.map((line) => (
            <RenderItemItem key={line.text.join('')} item={line} />
          ))}
        </div>
      )}
      {hasButtons && (
        <div className={styles.ctaBtn}>
          {ctaButton?.map((item) => (
            <PromoCta
              key={item.url}
              label={item.label || ''}
              url={item.url || ''}
              content={item.content}
              condition={item.condition}
              tracking={item.tracking}
              hideCondition={item.hideCondition}
            />
          ))}
        </div>
      )}
    </footer>
  );
};
