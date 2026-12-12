export const legalPageQuery = /* GraphQL */ `
  query LegalPage($slug: String!, $previewSecret: String) {
    cncms {
      legalPage(slug: $slug, previewSecret: $previewSecret) {
        id
        title
        description
        slug
        content
        backgroundImage {
          id
          alt
          filename
          url
          mimeType
        }
      }
    }
  }
`;
