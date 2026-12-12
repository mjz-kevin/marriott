'use client';

import { DidiRelationship } from '../../utils';
import { PromoBannerSection } from './block-data';
import { RichText } from '@payloadcms/richtext-lexical/react';
import { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical';
import { useSession } from '../../atoms/Provider/Component';

export const PromoConditionHeader = (props: { block: PromoBannerSection }) => {
  const { block } = props;
  const { condition, description } = block;
  const { data: session } = useSession();
  const { user } = session || {};
  const linkedStatus = user?.isLinked
    ? DidiRelationship.Linked
    : DidiRelationship.Unlinked;
  if (condition && condition !== linkedStatus) {
    return null;
  }
  return (
    <>
      <RichText data={description as SerializedEditorState} />
    </>
  );
};
