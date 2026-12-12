'use server';

import { PromoBannerSection } from './block-data';
import PromoContent from './PromoContent';

export async function PromoContentBody({
  section,
}: {
  section: PromoBannerSection;
}) {
  const layout = (section.layout as PromoBannerSection[]) ?? [];
  return layout.map((item) => <PromoContent key={item.id} section={item} />);
}
