'use client';

import { DidiRelationship } from '../../utils';
import { PromoBannerSection } from './block-data';
import { RichText } from '../RichText/Component';
import { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical';
import styles from './Component.module.scss';
import { useSession } from '../../atoms/Provider/Component';

export const PromoText = (props: { block: PromoBannerSection }) => {
  const { block } = props;
  const layout = (block.layout as PromoBannerSection[]) || [];
  return (
    <>
      {layout.map((item) => {
        return <PromoConditionText key={item.id} block={item} />;
      })}
    </>
  );
};

export const PromoConditionText = (props: { block: PromoBannerSection }) => {
  const { block } = props;
  const { condition, description } = block;
  const { data: session } = useSession();
  const { user } = session || {};
  const isLinked = user?.isLinked
    ? DidiRelationship.Linked
    : DidiRelationship.Unlinked;
  if (condition && condition !== isLinked) {
    return null;
  }
  return (
    <>
      <RichText
        data={description as SerializedEditorState}
        className={styles.richTextWrapper}
      />
    </>
  );
};
