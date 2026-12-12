import type {
  ContentWithMedia as ContentWithMediaProps,
  Media,
} from '../payload-types';

type MediaBlockProps = ContentWithMediaProps & {
  media?: Media;
  id?: string | null;
  blockName?: string | null;
  blockType: string;
};

type Props = {
  className?: string;
} & MediaBlockProps;

export const ContentWithMedia: React.FC<Props> = (block) => {
  if (!block.media?.url) {
    return null;
  }
  return (
    <section style={{ padding: 14, overflow: 'hidden' }}>
      <img src={block.media.url || ``} alt={block.media.alt || ``} />
    </section>
  );
};
