// import getPageByPath from '@marriott/shared-cms-utils';
import {
  DidiCmsCampaignPage,
  SessionProvider,
  TrackingPage,
} from '@marriott/didi-partnership-components';
import {
  auth,
  getCmsPageData,
} from '@marriott/didi-partnership-components/services';

// import getPageByPath from '@marriott/shared-cms-utils';
import { AppendUser } from '@marriott/didi-partnership-components';
import { Session } from '@marriott/shared-cms-renderer';
import { redirect } from 'next/navigation';
import styles from './page.module.scss';

// const CMS_PAGE_SLUG = 'marriott-didi-partnership-campaigns';

export default async function Index({
  params: _params,
}: {
  params: Promise<{ slug?: string[] }>;
}) {
  const session = await auth();
  if (!session) {
    redirect('/auth-error');
  }
  const cmsData = await getCmsPageData();
  const tracking = {
    eventName: 'activity_page',
    trackImpression: true,
    enabled: true,
    trackingId: '',
    scope: 'page',
    additionMetaData: {
      activity_name: '2026Partnership_DIDI',
      activity_id: 'DIDI 2026',
    },
  };

  return (
    <main className={styles.page}>
      <div className={styles.pageContent}>
        <SessionProvider session={session}>
          <AppendUser />
          <TrackingPage tracking={tracking} />
          {/* <DidiCmsCampaignPage cmsPage={cmsPage} /> */}
          <DidiCmsCampaignPage
            cmsPage={cmsData}
            pageContext={{
              session: session as Session,
            }}
          />
        </SessionProvider>
      </div>
    </main>
  );
}
