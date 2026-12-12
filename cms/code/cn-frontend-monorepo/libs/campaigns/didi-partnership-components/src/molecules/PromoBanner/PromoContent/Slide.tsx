'use client';

import Image from 'next/image';
import { PromoBannerSection } from '../block-data';
import { PromoCarousel } from '../PromoCarousel';
import { ReactElement } from 'react';
import { TrackingEvent } from '../../../types';
import { openDeepLink } from '../../../services/h5-bridge';
import { pushTrackingBlock } from '../../../atoms/Tracking/Component';
import styles from './PromoContent.module.scss';

type HotelPromoImage = {
  readonly id?: number;
  readonly alt?: string;
  readonly url?: string;
  readonly thumbnailURL?: string | null;
  readonly filename?: string;
  readonly mimeType?: string;
  readonly filesize?: number;
  readonly width?: number;
  readonly height?: number;
  readonly focalX?: number;
  readonly focalY?: number;
};

type ImageBlock = PromoBannerSection & {
  readonly image: HotelPromoImage;
  readonly url?: string;
  readonly tracking?: TrackingEvent;
};
function ImageSlide({ item }: { item: ImageBlock }): ReactElement | null {
  const image = item.image;
  const url = image.url?.trim();
  if (!url) return null;
  const urlParams = new URLSearchParams(item?.url || '');

  const onClick = () => {
    const appLink = urlParams.get('appLink');
    const action = urlParams.get('action');
    if (item.tracking) {
      pushTrackingBlock({ ...item.tracking, label: item.blockName ?? '' });
    }
    if (action === 'marriott-deep-link' && appLink) {
      openDeepLink(appLink || '', urlParams.get('cnWebLink') || '');
    }
  };
  return (
    <div className={styles.imageContainer} onClick={onClick}>
      <Image
        className={styles.slideImage}
        src={url}
        alt={image.alt?.trim() ?? ''}
        width={image.width ?? undefined}
        height={image.height ?? undefined}
        loading="lazy"
        decoding="async"
      />
    </div>
  );
}

export const SlideContent = (props: { section: PromoBannerSection }) => {
  const { section } = props;
  const slides = (section.slides as ImageBlock[]) ?? [];
  const options = { autoPlay: section.autoPlay, showDots: false };
  return (
    <>
      {slides.length > 0 ? (
        <div className={styles.slideBox}>
          <PromoCarousel
            slideClassName={styles.slideItem}
            aria-label="Hotel promotional images"
            options={options}
          >
            {slides.map((slide, index) => (
              <ImageSlide key={slide.id ?? index} item={slide} />
            ))}
          </PromoCarousel>
        </div>
      ) : null}
    </>
  );
};
