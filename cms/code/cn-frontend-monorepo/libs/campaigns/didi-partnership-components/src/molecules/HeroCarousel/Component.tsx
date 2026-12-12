'use client';

import { DotButton, useDotButton } from './DotButton';

import Autoplay from 'embla-carousel-autoplay';
import type { CampaignInfoBarAudience } from '../../organisms/CampaignInfoBar/block-data';
import type { CmsPageRenderingContext } from '@marriott/shared-cms-renderer';
import type { HeroBannerCarouselBlock } from './block-data';
import MediaImage from '../../atoms/MediaImage';
import { audienceMatches } from '../../organisms/CampaignInfoBar/audience';
import styles from './Component.module.scss';
import { useEffect } from 'react';
import useEmblaCarousel from 'embla-carousel-react';

export default function HeroCarouselBlock({
  slides,
  audience,
  pageContext,
}: HeroBannerCarouselBlock & { pageContext?: CmsPageRenderingContext }) {
  if (
    !audienceMatches(
      audience as CampaignInfoBarAudience | undefined,
      pageContext
    )
  ) {
    return null;
  }

  const [emblaRef, emblaApi] = useEmblaCarousel({ loop: true }, [
    Autoplay({
      delay: 4000,
      stopOnInteraction: false,
      stopOnMouseEnter: true,
    }),
  ]);

  const { selectedIndex, scrollSnaps, onDotButtonClick } =
    useDotButton(emblaApi);
  const fill = true; // TODO read from slides

  useEffect(() => {
    if (!emblaApi) return;

    const autoplay = emblaApi.plugins().autoplay as
      | { play: () => void; stop: () => void }
      | undefined;
    if (!autoplay) return;

    autoplay.play();
    return () => {
      autoplay.stop();
    };
  }, [emblaApi]);
  return (
    <div className="container">
      <section className={styles.embla}>
        <div className={styles.embla__viewport} ref={emblaRef}>
          <div className={styles.embla__container}>
            {slides &&
              slides.map((slide, index) => (
                <div className={styles.embla__slide} key={index}>
                  <div className={styles.embla__slide__number}>
                    <MediaImage
                      alt={slide.alt ?? ''}
                      src={slide.url ?? ''}
                      fill={fill}
                      width={slide.width}
                      height={slide.height}
                    />
                  </div>
                </div>
              ))}
          </div>
        </div>

        <div className={styles.embla__controls}>
          <div className={styles.embla__dots}>
            {scrollSnaps.map((_, index) => (
              <DotButton
                key={index}
                onClick={() => onDotButtonClick(index)}
                className={[
                  styles.embla__dot,
                  index === selectedIndex ? styles['embla__dot--selected'] : '',
                ]
                  .filter(Boolean)
                  .join(' ')}
              />
            ))}
          </div>
        </div>
      </section>
    </div>
  );
}
