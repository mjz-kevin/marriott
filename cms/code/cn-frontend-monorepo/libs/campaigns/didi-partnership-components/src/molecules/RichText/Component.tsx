import { RichText as RichTextConverter } from '@payloadcms/richtext-lexical/react';
import { SerializedEditorState } from '@payloadcms/richtext-lexical/lexical';
import clsx from 'clsx';
import { jsxConverter } from './Converters';
import styles from './Component.module.scss';

type Props = {
  data: SerializedEditorState;
} & React.HTMLAttributes<HTMLDivElement>;

export function RichText(props: Props) {
  const { className, ...rest } = props;

  return (
    <RichTextConverter
      {...rest}
      className={clsx(styles.richTextWrapper, className)}
      converters={jsxConverter}
    />
  );
}
