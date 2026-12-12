type LexicalRecord = Record<string, unknown>;

const TEXT_FORMAT_BOLD = 1;
const TEXT_FORMAT_ITALIC = 2;
const TEXT_FORMAT_STRIKETHROUGH = 4;
const TEXT_FORMAT_UNDERLINE = 8;
const TEXT_FORMAT_CODE = 16;
const TEXT_FORMAT_SUBSCRIPT = 32;
const TEXT_FORMAT_SUPERSCRIPT = 64;

const TEXT_ALIGNMENTS: Record<string, string> = {
  center: 'center',
  end: 'right',
  justify: 'justify',
  right: 'right',
  start: 'left',
};

const isRecord = (value: unknown): value is LexicalRecord =>
  Boolean(value) && typeof value === 'object' && !Array.isArray(value);

const readString = (value: unknown) =>
  typeof value === 'string' ? value : undefined;

const readChildren = (node: LexicalRecord) =>
  Array.isArray(node.children) ? node.children : [];

const escapeHtml = (value: string) =>
  value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');

const escapeAttribute = escapeHtml;

const isSafeUrl = (url: string) =>
  /^(https?:|mailto:|tel:|\/(?!\/)|#)/i.test(url);

const isSafeMediaUrl = (url: string) => /^(https?:|\/(?!\/))/i.test(url);

const isSafeCssColor = (value: string) =>
  /^(?:#[\da-f]{3,8}|[a-z]+|(?:rgb|hsl)a?\([\d\s,.%+\-/]+\))$/i.test(
    value.trim()
  );

const readPositiveInteger = (value: unknown) =>
  typeof value === 'number' && Number.isInteger(value) && value > 0
    ? value
    : undefined;

const renderNodeCss = (node: LexicalRecord) => {
  const styles: string[] = [];
  const format = readString(node.format);
  const textAlign = format ? TEXT_ALIGNMENTS[format] : undefined;

  if (textAlign) {
    styles.push(`text-align: ${textAlign};`);
  }

  const indent = readPositiveInteger(node.indent);
  if (indent && node.type !== 'listitem') {
    styles.push(`padding-inline-start: ${indent * 40}px;`);
  }

  return styles.join('');
};

const renderStyleAttribute = (node: LexicalRecord) => {
  const css = renderNodeCss(node);
  return css ? ` style="${css}"` : '';
};

const renderChildren = (node: LexicalRecord) =>
  readChildren(node).map(renderNode).join('');

const renderText = (node: LexicalRecord) => {
  const text = readString(node.text);

  if (!text) {
    return '';
  }

  let html = escapeHtml(text);
  const format = typeof node.format === 'number' ? node.format : 0;

  if (format & TEXT_FORMAT_SUPERSCRIPT) {
    html = `<sup>${html}</sup>`;
  }
  if (format & TEXT_FORMAT_SUBSCRIPT) {
    html = `<sub>${html}</sub>`;
  }
  if (format & TEXT_FORMAT_CODE) {
    html = `<code>${html}</code>`;
  }
  if (format & TEXT_FORMAT_UNDERLINE) {
    html = `<u>${html}</u>`;
  }
  if (format & TEXT_FORMAT_STRIKETHROUGH) {
    html = `<s>${html}</s>`;
  }
  if (format & TEXT_FORMAT_ITALIC) {
    html = `<em>${html}</em>`;
  }
  if (format & TEXT_FORMAT_BOLD) {
    html = `<strong>${html}</strong>`;
  }

  return html;
};

const renderLink = (node: LexicalRecord) => {
  const fields = isRecord(node.fields) ? node.fields : {};
  const rawUrl =
    readString(node.url) ||
    readString(fields.url) ||
    (fields.linkType === 'internal' ? '#' : undefined);
  const children = renderChildren(node);

  if (!rawUrl || !isSafeUrl(rawUrl)) {
    return children;
  }

  const newTabAttributes =
    fields.newTab === true ? ' rel="noopener noreferrer" target="_blank"' : '';

  return `<a${renderStyleAttribute(node)} href="${escapeAttribute(
    rawUrl
  )}"${newTabAttributes}>${children}</a>`;
};

const renderUpload = (node: LexicalRecord) => {
  if (node.relationTo !== 'media' || !isRecord(node.value)) {
    return '';
  }

  const url = readString(node.value.url);

  if (!url || !isSafeMediaUrl(url)) {
    return '';
  }

  const mimeType = readString(node.value.mimeType) || '';
  const escapedUrl = escapeAttribute(url);
  const styleAttribute = renderStyleAttribute(node);

  if (mimeType.startsWith('video/')) {
    return `<video${styleAttribute} controls playsinline preload="metadata" src="${escapedUrl}"></video>`;
  }

  const fields = isRecord(node.fields) ? node.fields : {};
  const alt =
    readString(fields.alt) ||
    readString(node.value.alt) ||
    readString(node.value.filename) ||
    '';
  const filename = readString(node.value.filename) || '';

  if (!mimeType.startsWith('image/')) {
    return `<a${styleAttribute} href="${escapedUrl}" rel="noopener noreferrer">${escapeHtml(
      filename
    )}</a>`;
  }

  const width = readPositiveInteger(node.value.width);
  const height = readPositiveInteger(node.value.height);
  const dimensions = `${width ? ` width="${width}"` : ''}${
    height ? ` height="${height}"` : ''
  }`;
  const image = `<img src="${escapedUrl}" alt="${escapeAttribute(
    alt
  )}"${dimensions} />`;
  const sizes = isRecord(node.value.sizes) ? node.value.sizes : {};
  const sources = Object.values(sizes)
    .filter(isRecord)
    .map((size) => {
      const sizeUrl = readString(size.url);
      const sizeMimeType = readString(size.mimeType);
      const sizeWidth = readPositiveInteger(size.width);

      if (
        !sizeUrl ||
        !isSafeMediaUrl(sizeUrl) ||
        !sizeMimeType?.startsWith('image/') ||
        !sizeWidth
      ) {
        return '';
      }

      return `<source media="(max-width: ${sizeWidth}px)" srcset="${escapeAttribute(
        sizeUrl
      )}" type="${escapeAttribute(sizeMimeType)}" />`;
    })
    .join('');

  return sources
    ? `<picture${styleAttribute}>${sources}${image}</picture>`
    : image.replace('<img', `<img${styleAttribute}`);
};

const renderHeading = (node: LexicalRecord) => {
  const tag = readString(node.tag);
  const headingTag = /^h[1-6]$/.test(tag || '') ? tag : 'h1';
  const children = renderChildren(node);

  return children
    ? `<${headingTag}${renderStyleAttribute(node)}>${children}</${headingTag}>`
    : '';
};

const renderList = (node: LexicalRecord) => {
  const configuredTag = readString(node.tag);
  const tag =
    configuredTag === 'ol' || configuredTag === 'ul'
      ? configuredTag
      : node.listType === 'number'
      ? 'ol'
      : 'ul';
  const children = renderChildren(node);
  const checklistClass = node.listType === 'check' ? ' class="list-check"' : '';

  return children
    ? `<${tag}${renderStyleAttribute(
        node
      )}${checklistClass}>${children}</${tag}>`
    : '';
};

const renderListItem = (node: LexicalRecord) => {
  const value = node.value;
  const valueAttribute =
    typeof value === 'number' && Number.isInteger(value) && value > 0
      ? ` value="${value}"`
      : '';
  const hasNestedList = readChildren(node).some(
    (child) => isRecord(child) && child.type === 'list'
  );
  const nestedListStyle = hasNestedList ? ' style="list-style-type: none"' : '';
  const children = renderChildren(node);

  if (typeof node.checked === 'boolean') {
    const checked = node.checked;
    const checkbox = `<input${
      checked ? ' checked' : ''
    } disabled type="checkbox" />`;

    return `<li aria-checked="${checked}" role="checkbox" style="list-style-type: none" tabindex="-1"${valueAttribute}>${
      hasNestedList ? children : `<label>${checkbox}${children}</label>`
    }</li>`;
  }

  return `<li${valueAttribute}${nestedListStyle}>${children}</li>`;
};

const renderTableCell = (node: LexicalRecord) => {
  const headerState =
    typeof node.headerState === 'number' && Number.isInteger(node.headerState)
      ? node.headerState
      : 0;
  const tag = headerState > 0 ? 'th' : 'td';
  const colSpan = readPositiveInteger(node.colSpan);
  const rowSpan = readPositiveInteger(node.rowSpan);
  const backgroundColor = readString(node.backgroundColor);
  const style = `border: 1px solid #ccc; padding: 8px;${renderNodeCss(node)}${
    backgroundColor && isSafeCssColor(backgroundColor)
      ? ` background-color: ${backgroundColor.trim()};`
      : ''
  }`;

  return `<${tag} class="lexical-table-cell lexical-table-cell-header-${headerState}"${
    colSpan && colSpan > 1 ? ` colspan="${colSpan}"` : ''
  }${
    rowSpan && rowSpan > 1 ? ` rowspan="${rowSpan}"` : ''
  } style="${style}">${renderChildren(node)}</${tag}>`;
};

const renderNode = (node: unknown): string => {
  if (!isRecord(node)) {
    return '';
  }

  switch (node.type) {
    case 'root':
      return renderChildren(node);
    case 'text':
      return renderText(node);
    case 'linebreak':
      return '<br />';
    case 'horizontalrule':
      return '<hr />';
    case 'tab':
      return '\t';
    case 'paragraph': {
      const children = renderChildren(node);
      return `<p${renderStyleAttribute(node)}>${children || '<br />'}</p>`;
    }
    case 'heading':
      return renderHeading(node);
    case 'quote': {
      const children = renderChildren(node);
      return children
        ? `<blockquote${renderStyleAttribute(node)}>${children}</blockquote>`
        : '';
    }
    case 'list':
      return renderList(node);
    case 'listitem':
      return renderListItem(node);
    case 'link':
    case 'autolink':
      return renderLink(node);
    case 'upload':
      return renderUpload(node);
    case 'table':
      return `<div${renderStyleAttribute(
        node
      )} class="lexical-table-container"><table class="lexical-table" style="border-collapse: collapse;"><tbody>${renderChildren(
        node
      )}</tbody></table></div>`;
    case 'tablerow':
      return `<tr${renderStyleAttribute(
        node
      )} class="lexical-table-row">${renderChildren(node)}</tr>`;
    case 'tablecell':
      return renderTableCell(node);
    default:
      return renderChildren(node);
  }
};

export const renderLegalContentHTML = (content: unknown): string | null => {
  if (!isRecord(content)) {
    return null;
  }

  const root = isRecord(content.root) ? content.root : content;
  const html = renderNode(root);

  return html ? html : null;
};
