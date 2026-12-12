import type { AppDownloadPage } from '../../cms/fetchAppDownloadPage';
import { DownloadCta } from './DownloadCta';
import { HtmlLang } from './HtmlLang';
import styles from './AppLauncherContent.module.scss';

type AppLauncherContentProps = {
  readonly page: AppDownloadPage;
};

export function AppLauncherContent({ page }: AppLauncherContentProps) {
  const campaignAlt = page.campaignImage.alt ?? page.pageTitle;
  const panelAlt = page.panelBackgroundImage.alt;

  return (
    <main className={styles.page} data-testid="app-launcher-page">
      <HtmlLang locale={page.locale} />
      <h1 className={styles.title}>{page.pageTitle}</h1>
      <img
        className={styles.campaignImage}
        src={page.campaignImage.url}
        alt={campaignAlt}
        data-testid="campaign-image"
      />
      <section
        className={styles.panel}
        style={{
          backgroundImage: `url(${JSON.stringify(
            page.panelBackgroundImage.url
          )})`,
        }}
        aria-label={panelAlt}
        data-testid="download-panel"
      >
        <p className={styles.benefitCopy}>{page.benefitCopy}</p>
        <DownloadCta label={page.primaryCtaLabel} />
        {page.supportingCopy ? (
          <p className={styles.supportingCopy}>{page.supportingCopy}</p>
        ) : null}
      </section>
    </main>
  );
}
