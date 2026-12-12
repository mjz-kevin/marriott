export const appDownloadQuery = /* GraphQL */ `
  query AppDownloadPage($slug: String!) {
    cncms {
      appDownloadPage(slug: $slug) {
        pageTitle
        locale
        campaignImage {
          url
          alt
        }
        panelBackgroundImage {
          url
          alt
        }
        benefitCopy
        primaryCtaLabel
        supportingCopy
        ctaDestination
      }
    }
  }
`;
