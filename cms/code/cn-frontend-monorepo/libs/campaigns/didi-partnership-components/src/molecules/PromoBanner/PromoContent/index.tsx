import { BenefitCardCarousel } from './Carousel';
import { ImageContent } from './ImageContent';
import { PromoBannerSection } from '../block-data';
import { SlideContent } from './Slide';

const ContentComponents = {
  carousel: BenefitCardCarousel,
  'promo-image': ImageContent,
  slides: SlideContent,
};

export default ({ section }: { section: PromoBannerSection }) => {
  const Component =
    ContentComponents[section.blockType as keyof typeof ContentComponents];
  if (!Component) {
    return null;
  }
  return <Component section={section} />;
};
