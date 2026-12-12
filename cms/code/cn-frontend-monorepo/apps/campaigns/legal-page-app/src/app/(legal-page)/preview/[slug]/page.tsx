import { draftMode } from 'next/headers';
import { notFound } from 'next/navigation';

import { fetchLegalPage } from '../../../../cms/fetchLegalPage';
import { getLegalPagePreviewSecret } from '../../../../cms/legalPageStaticConfig';
import { LegalPage } from '../../../../components/LegalPage';

type PageProps = {
  params: Promise<{
    slug: string;
  }>;
};

export const dynamic = 'force-dynamic';
export const runtime = 'nodejs';

export default async function LegalPagePreviewRoute({ params }: PageProps) {
  const { slug: rawSlug } = await params;
  const slug = decodeURIComponent(rawSlug);
  const { isEnabled } = await draftMode();

  if (!isEnabled) {
    notFound();
  }

  const previewSecret = getLegalPagePreviewSecret();

  if (!previewSecret) {
    return <main>Missing preview secret for legal page draft preview.</main>;
  }

  try {
    const legalPage = await fetchLegalPage({
      cache: 'no-store',
      previewSecret,
      slug,
    });

    if (!legalPage) {
      notFound();
    }

    return <LegalPage page={legalPage} preview />;
  } catch (error) {
    return (
      <main>
        {error instanceof Error
          ? error.message
          : 'Legal Page draft preview request failed.'}
      </main>
    );
  }
}
