import { PromoBannerSection } from './block-data';
import { PromoConditionHeader } from './PromoConditionHeader';
import { RichText } from '../RichText/Component';
import { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical';
import styles from './Component.module.scss';

export const PromoHeader = (props: { block: PromoBannerSection }) => {
  const { block } = props;
  const { title, description } = block;
  const layout = (block.layout as PromoBannerSection[]) || [];
  return (
    <div>
      <header className={styles.header}>
        {title ? <h2 className={styles.title}>{title}</h2> : null}
        <div className={styles.description}>
          {layout.length ? (
            layout.map((item: PromoBannerSection) => {
              return <PromoConditionHeader key={item.id} block={item} />;
            })
          ) : (
            <RichText data={description as SerializedEditorState} />
          )}
        </div>
      </header>
    </div>
  );
};
