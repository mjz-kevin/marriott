'use client';

import { Children, isValidElement, useEffect, type ReactNode } from 'react';

import { DotButton, useDotButton } from '../HeroCarousel/DotButton';
import styles from './PromoCarousel.module.scss';
import { DidiLevel } from '../../utils';
import useEmblaCarousel from 'embla-carousel-react';
import Autoplay from 'embla-carousel-autoplay';

export type PromoCarouselProps = {
  readonly children: ReactNode;
  /** Width / snap sizing for each slide (e.g. CSS module class from parent). */
  readonly slideClassName?: string;
  readonly 'aria-label'?: string;
  readonly activeLevel?: string;
  /** Whether to show dot indicators. Default: false */
  readonly options?: {
    autoPlay?: boolean;
    showDots?: boolean;
    autoPlayDelay?: number;
  };
};

const SlideOrder = ['7', '6', '5'];

/**
 * Horizontal layout slider using embla-carousel, with dot indicators.
 */
export function PromoCarousel({
  activeLevel,
  children,
  slideClassName,
  'aria-label': ariaLabel = 'Slides',
  options = {},
}: PromoCarouselProps) {
  const targetIndex = SlideOrder.indexOf(activeLevel || DidiLevel.v5);
  const slides = Children.toArray(children).filter(Boolean);
  const showDots = options.showDots ?? false;
  const count = slides.length;

  const autoPlayPlugin = options.autoPlay
    ? [
        Autoplay({
          delay: options.autoPlayDelay ?? 4000,
          stopOnInteraction: false,
          stopOnMouseEnter: true,
        }),
      ]
    : [];
  const [emblaRef, emblaApi] = useEmblaCarousel(
    { loop: options.autoPlay ?? false },
    autoPlayPlugin
  );
  const { selectedIndex, onDotButtonClick } = useDotButton(emblaApi);

  // Scroll to the active level slide on mount / when activeLevel changes.
  useEffect(() => {
    if (!emblaApi || targetIndex < 0) return;
    emblaApi.scrollTo(targetIndex, true); // jump without animation on init
  }, [emblaApi, targetIndex]);

  if (count === 0) return null;

  return (
    <div className={styles.root}>
      <div
        className={styles.embla__viewport}
        ref={emblaRef}
        aria-label={ariaLabel}
        data-carousel-track
      >
        <div className={styles.embla__container}>
          {slides.map((slide, i) => {
            const slideKey =
              isValidElement(slide) && slide.key != null
                ? String(slide.key)
                : `slide-${i}`;
            return (
              <div
                key={slideKey}
                className={`${styles.embla__slide}${
                  slideClassName ? ` ${slideClassName}` : ''
                }`}
                aria-roledescription="slide"
                aria-label={`${i + 1} / ${count}`}
              >
                {slide}
              </div>
            );
          })}
        </div>
      </div>

      {showDots && count > 1 ? (
        <div
          className={styles.dots}
          role="tablist"
          aria-label={`${ariaLabel} pagination`}
        >
          {slides.map((_, i) => (
            <DotButton
              key={i}
              onClick={() => onDotButtonClick(i)}
              className={[
                styles.dot,
                i === selectedIndex ? styles.dotActive : '',
              ]
                .filter(Boolean)
                .join(' ')}
            />
          ))}
        </div>
      ) : null}
    </div>
  );
}
