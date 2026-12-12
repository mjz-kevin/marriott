import { buildConsoleAssetURL } from '@/utilities/buildConsoleAssetURL'

import { LandingCarousel } from './LandingCarousel'
import { LandingLoginPanel } from './LandingLoginPanel'
import styles from './landing-page.module.css'

const carouselSlides = [
  buildConsoleAssetURL('/static/img/landing/landing-page-01.JPG'),
  buildConsoleAssetURL('/static/img/landing/landing-page-02.JPG'),
  buildConsoleAssetURL('/static/img/landing/landing-page-03.JPG'),
  buildConsoleAssetURL('/static/img/landing/landing-page-04.JPG'),
  buildConsoleAssetURL('/static/img/landing/landing-page-05.JPG'),
  buildConsoleAssetURL('/static/img/landing/landing-page-06.JPG'),
  buildConsoleAssetURL('/static/img/landing/landing-page-07.JPG'),
]

export function LandingPage() {
  return (
    <div className={styles.loginLanding}>
      <LandingCarousel slides={carouselSlides} />

      <section className={styles.panel} aria-labelledby="login-landing-title">
        <div className={styles.card}>
          <LandingLoginPanel />
        </div>
      </section>
    </div>
  )
}
