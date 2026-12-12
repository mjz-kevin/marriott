import { MemberDayPage } from '@marriott/member-day-components';
import { notFound } from 'next/navigation';
import { fetchMemberDayPage } from '../cms/fetchMemberDayPage';
import { getMemberDaySlug } from '../cms/memberDayStaticConfig';

export const dynamic = 'force-static';
export const revalidate = 31536000;

export default async function Index() {
  const memberDayPage = await fetchMemberDayPage({
    slug: getMemberDaySlug(),
  });

  if (!memberDayPage) {
    notFound();
  }

  return <MemberDayPage memberDayTemplate={memberDayPage} />;
}
