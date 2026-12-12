import { JSXConverters } from '@payloadcms/richtext-lexical/react';
import { SerializedUploadNode } from '@payloadcms/richtext-lexical';

export const UploadJSXConverter: JSXConverters<SerializedUploadNode> = {
  upload: ({ node }) => {
    const uploadNode = node as any;
    if (typeof uploadNode.value !== 'object') {
      return null;
    }

    const uploadDoc = uploadNode.value;

    const alt =
      (uploadNode.fields?.alt as string) ||
      (uploadDoc as { alt?: string })?.alt ||
      '';
    const url = uploadDoc.url;
    if (!uploadDoc.mimeType.startsWith('image')) {
      return (
        <a href={url} rel="noopener noreferrer">
          {uploadDoc.filename}
        </a>
      );
    }

    return (
      <picture>
        <img alt={alt} key={'image'} src={url} />
      </picture>
    );
  },
};
