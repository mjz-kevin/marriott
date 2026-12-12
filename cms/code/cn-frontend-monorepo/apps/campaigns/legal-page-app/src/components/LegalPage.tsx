import type { LegalPageDocument } from '../cms/fetchLegalPage';
import { renderLegalContentHTML } from './legalRichTextHTML';

export type LegalPageProps = {
  readonly page: LegalPageDocument;
  readonly preview?: boolean;
};

export function LegalPage({ page }: LegalPageProps) {
  const contentHTML = renderLegalContentHTML(page.content);

  return (
    <main data-legal-page={page.slug || ''}>
      {contentHTML ? (
        <div dangerouslySetInnerHTML={{ __html: contentHTML }} />
      ) : null}
    </main>
  );
}
