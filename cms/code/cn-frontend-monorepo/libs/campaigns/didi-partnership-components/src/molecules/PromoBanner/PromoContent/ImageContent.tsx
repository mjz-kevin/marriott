import { PromoBannerSection, PromoImage } from '../block-data';

import Image from 'next/image';
import { isRecord } from '../../../utils';
import styles from './PromoContent.module.scss';

function isPromoImage(v: unknown): v is PromoImage {
  return isRecord(v) && typeof v.url === 'string';
}

function PromoImageView({ item }: { item: PromoBannerSection }) {
  if (!isRecord(item) || item.blockType !== 'promo-image') return null;
  const img = item.image;
  if (!isPromoImage(img)) return null;
  const url = img.url?.trim();
  if (!url) return null;
  const alt = img.alt?.trim() ?? '';
  return (
    <Image
      className={styles.promoImage}
      src={url}
      alt={alt}
      width={img.width ?? undefined}
      height={img.height ?? undefined}
      loading="lazy"
      decoding="async"
    />
  );
}

export const ImageContent = (props: { section: PromoBannerSection }) => {
  const { section } = props;
  if (section.blockType !== 'promo-image') {
    return null;
  }
  return (
    <div className={styles.stack}>
      <PromoImageView item={section} />
    </div>
  );
};
