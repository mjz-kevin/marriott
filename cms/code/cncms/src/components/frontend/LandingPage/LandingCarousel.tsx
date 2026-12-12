'use client'

import Link from 'next/link'
import { useEffect, useState } from 'react'

import { MarriottBonvoyLogo } from '@/components/MarriottBonvoyLogo'

import styles from './landing-page.module.css'

const SLIDE_DURATION_MS = 4000
// Advance anyway if the next image hasn't decoded by now, so a stalled or failed
// image never freezes the carousel.
const MAX_WAIT_MS = 8000

const wait = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms))

/**
 * Login background carousel and its overlay (brand + pager).
 *
 * The first slide is server-rendered (it is the initial paint / LCP). After
 * hydration this component starts fetching the next image immediately — giving a
 * full slide duration of headroom for >1MB photos — and only advances once that image has
 * decoded (or MAX_WAIT_MS elapses). On a slow network it therefore lingers on the
 * current, fully-loaded slide instead of switching to an empty one. The outgoing
 * slide stays opaque beneath the incoming one as it fades in, so coverage never
 * drops and there is no black flash between loaded images.
 */
export function LandingCarousel({ slides }: { slides: string[] }) {
  const count = slides.length
  const [step, setStep] = useState(0)

  const active = step % count
  const previous = step === 0 ? -1 : (step - 1) % count
  // A slide renders its background only once it has been shown. On the server
  // step is 0, so the initial HTML carries just the first slide's image.
  const hasShown = (index: number) => step >= count - 1 || index <= step

  useEffect(() => {
    if (count <= 1) return
    if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return

    let cancelled = false
    const next = (active + 1) % count
    const image = new Image()
    image.src = slides[next]
    const decoded = image.decode().catch(() => undefined)

    Promise.race([Promise.all([wait(SLIDE_DURATION_MS), decoded]), wait(MAX_WAIT_MS)]).then(() => {
      if (!cancelled) setStep((current) => current + 1)
    })

    return () => {
      cancelled = true
    }
  }, [step, active, count, slides])

  return (
    <>
      <div className={styles.slides} aria-hidden="true">
        {slides.map((url, index) => {
          const className = [
            styles.slide,
            index === active ? styles.active : '',
            index === previous ? styles.prev : '',
          ]
            .filter(Boolean)
            .join(' ')
          return (
            <div
              key={url}
              className={className}
              style={
                hasShown(index) ? { backgroundImage: `url(${JSON.stringify(url)})` } : undefined
              }
            />
          )
        })}
      </div>

      <section className={styles.story} aria-label="Marriott Bonvoy">
        <Link className={styles.brand} href="/" aria-label="Marriott Bonvoy home">
          <MarriottBonvoyLogo className={styles.brandMark} />
        </Link>

        <div className={styles.carouselControls} aria-hidden="true">
          <div className={styles.pager}>
            {slides.map((_, index) => (
              <span key={index} className={styles.pagerItem}>
                {index < active && <span className={styles.pagerFillFull} />}
                {index === active && (
                  <span
                    key={step}
                    className={styles.pagerFill}
                    style={{ animationDuration: `${SLIDE_DURATION_MS}ms` }}
                  />
                )}
              </span>
            ))}
          </div>
        </div>
      </section>
    </>
  )
}
