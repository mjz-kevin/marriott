import type { Metadata } from 'next';
import { notFound } from 'next/navigation';

import { fetchLegalPage } from '../../../cms/fetchLegalPage';
import { getLegalPageStaticParams } from '../../../cms/legalPageStaticConfig';
import { LegalPage } from '../../../components/LegalPage';

type PageProps = {
  params: Promise<{
    slug: string;
  }>;
};

export const dynamic = 'force-static';
export const dynamicParams = true;
export const revalidate = 31536000;

export function generateStaticParams() {
  return getLegalPageStaticParams();
}

export async function generateMetadata({
  params,
}: PageProps): Promise<Metadata> {
  const { slug: rawSlug } = await params;
  const slug = decodeURIComponent(rawSlug);
  const legalPage = await fetchLegalPage({ slug });

  if (!legalPage) {
    return {};
  }

  return {
    title: legalPage.title || 'Legal Page',
    description: legalPage.description || undefined,
  };
}

export default async function LegalPageRoute({ params }: PageProps) {
  const { slug: rawSlug } = await params;
  const slug = decodeURIComponent(rawSlug);
  const legalPage = await fetchLegalPage({ slug });

  if (!legalPage) {
    notFound();
  }

  return <LegalPage page={legalPage} />;
}
