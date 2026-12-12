import { MemberDayPage } from '@marriott/member-day-components';
import { draftMode } from 'next/headers';
import { notFound } from 'next/navigation';
import { fetchMemberDayPage } from '../../cms/fetchMemberDayPage';
import {
  getMemberDayPreviewSecret,
  getMemberDaySlug,
} from '../../cms/memberDayStaticConfig';

export const dynamic = 'force-dynamic';
export const runtime = 'nodejs';

export default async function MemberDayPreviewRoute() {
  const { isEnabled } = await draftMode();

  if (!isEnabled) {
    notFound();
  }

  const previewSecret = getMemberDayPreviewSecret();

  if (!previewSecret) {
    return <main>Missing preview secret for member-day draft preview.</main>;
  }

  try {
    const memberDayPage = await fetchMemberDayPage({
      cache: 'no-store',
      slug: getMemberDaySlug(),
      previewSecret,
    });

    if (!memberDayPage) {
      notFound();
    }

    return <MemberDayPage memberDayTemplate={memberDayPage} />;
  } catch (error) {
    return (
      <main>
        {error instanceof Error
          ? error.message
          : 'Member Day draft preview request failed.'}
      </main>
    );
  }
}
