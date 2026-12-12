import type { Metadata } from 'next';
import { notFound } from 'next/navigation';
import Script from 'next/script';
import {
  decodeCampaignSlug,
  fetchAppDownloadPage,
} from '../../../cms/fetchAppDownloadPage';
import { AppLauncherContent } from '../../Components/AppLauncherContent';

export const ONELINK_SDK_SRC =
  'https://o.alicdn.com/um-f2e/onelink-sdk-stable/onelink-sdk.umd.min.js';

export const dynamicParams = true;

type AppLauncherPageProps = {
  params: Promise<{ campaign: string }>;
};

async function loadPage({ params }: AppLauncherPageProps) {
  const { campaign } = await params;
  const slug = decodeCampaignSlug(campaign);

  if (!slug) {
    notFound();
  }

  const page = await fetchAppDownloadPage({ slug });

  if (!page) {
    notFound();
  }

  return page;
}

export async function generateMetadata(
  props: AppLauncherPageProps
): Promise<Metadata> {
  const page = await loadPage(props);

  return {
    title: page.pageTitle,
  };
}

export default async function AppLauncherPage(props: AppLauncherPageProps) {
  const page = await loadPage(props);

  return (
    <>
      <Script async src={ONELINK_SDK_SRC} strategy="afterInteractive" />
      <AppLauncherContent page={page} />
    </>
  );
}
