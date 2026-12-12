import { draftMode } from 'next/headers';
import { redirect } from 'next/navigation';
import { NextRequest, NextResponse } from 'next/server';

import { fetchLegalPage } from '../../../../cms/fetchLegalPage';
import {
  getLegalPageDraftModeSecret,
  getLegalPagePreviewSecret,
  getLegalPagePublicBasePath,
  isLegalPageDraftModeSecretValid,
} from '../../../../cms/legalPageStaticConfig';

export const dynamic = 'force-dynamic';
export const runtime = 'nodejs';

const normalizeSlug = (value: string | null) => {
  const slug = value?.trim();

  if (!slug || slug.includes('/') || slug.includes('?') || slug.includes('#')) {
    return undefined;
  }

  return slug;
};

export async function GET(request: NextRequest) {
  const searchParams = request.nextUrl.searchParams;
  const secret = searchParams.get('secret');
  const slug = normalizeSlug(searchParams.get('slug'));
  const draftModeSecret = getLegalPageDraftModeSecret();
  const previewSecret = getLegalPagePreviewSecret();

  if (!draftModeSecret || !previewSecret) {
    return NextResponse.json(
      { error: 'Legal Page draft mode is not configured.' },
      { status: 500 }
    );
  }

  if (!slug || !isLegalPageDraftModeSecretValid(secret)) {
    return NextResponse.json(
      { error: 'Invalid legal page draft mode request.' },
      { status: 401 }
    );
  }

  const legalPage = await fetchLegalPage({
    cache: 'no-store',
    previewSecret,
    slug,
  });

  if (!legalPage) {
    return NextResponse.json(
      { error: 'Invalid legal page preview slug.' },
      { status: 404 }
    );
  }

  const draft = await draftMode();
  draft.enable();

  redirect(
    `${getLegalPagePublicBasePath()}/preview/${encodeURIComponent(slug)}`
  );
}
