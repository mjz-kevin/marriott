import { draftMode } from 'next/headers';
import { redirect } from 'next/navigation';
import { NextRequest, NextResponse } from 'next/server';
import { fetchMemberDayPage } from '../../../../cms/fetchMemberDayPage';
import {
  getMemberDayDraftModeSecret,
  getMemberDayPreviewSecret,
  getMemberDayPublicBasePath,
  getMemberDaySlug,
  isMemberDayDraftModeSecretValid,
} from '../../../../cms/memberDayStaticConfig';

export const dynamic = 'force-dynamic';
export const runtime = 'nodejs';

export async function GET(request: NextRequest) {
  const searchParams = request.nextUrl.searchParams;
  const secret = searchParams.get('secret');
  const draftModeSecret = getMemberDayDraftModeSecret();
  const previewSecret = getMemberDayPreviewSecret();

  if (!draftModeSecret || !previewSecret) {
    return NextResponse.json(
      { error: 'Member Day draft mode is not configured.' },
      { status: 500 }
    );
  }

  if (!isMemberDayDraftModeSecretValid(secret)) {
    return NextResponse.json(
      { error: 'Invalid member-day draft mode request.' },
      { status: 401 }
    );
  }

  const slug = getMemberDaySlug();
  const memberDayPage = await fetchMemberDayPage({
    cache: 'no-store',
    previewSecret,
    slug,
  });

  if (!memberDayPage) {
    return NextResponse.json(
      { error: 'Invalid member-day preview slug.' },
      { status: 404 }
    );
  }

  const draft = await draftMode();
  draft.enable();

  redirect(`${getMemberDayPublicBasePath()}/preview`);
}
