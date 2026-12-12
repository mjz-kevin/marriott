import { renderLegalContentHTML } from '../legalRichTextHTML';

const text = (value: string, format?: number) => ({
  ...(format === undefined ? {} : { format }),
  text: value,
  type: 'text',
});

const numberedList = (value: unknown, label: string) => ({
  children: [
    {
      children: [text(label)],
      type: 'listitem',
      value,
    },
  ],
  listType: 'number',
  start: 1,
  type: 'list',
});

describe('renderLegalContentHTML', () => {
  it('preserves empty paragraphs used for CMS spacing', () => {
    const html = renderLegalContentHTML({
      children: [{ children: [], type: 'paragraph' }],
      type: 'root',
    });

    expect(html).toBe('<p><br /></p>');
  });

  it('renders subscript, superscript, horizontal rules, and tabs', () => {
    const html = renderLegalContentHTML({
      children: [
        text('x', 32),
        text('2', 64),
        { type: 'horizontalrule' },
        { type: 'tab' },
      ],
      type: 'root',
    });

    expect(html).toBe('<sub>x</sub><sup>2</sup><hr />\t');
  });

  it('preserves CMS text alignment and indentation on block nodes', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          children: [text('Aligned')],
          format: 'center',
          indent: 2,
          type: 'paragraph',
        },
      ],
      type: 'root',
    });

    expect(html).toBe(
      '<p style="text-align: center;padding-inline-start: 80px;">Aligned</p>'
    );
  });

  it('preserves CMS list-item values across separate numbered list blocks', () => {
    const html = renderLegalContentHTML({
      children: [
        numberedList(1, 'First'),
        numberedList(2, 'Second'),
        numberedList(3, 'Third'),
      ],
      type: 'root',
    });

    expect(html).toBe(
      '<ol><li value="1">First</li></ol>' +
        '<ol><li value="2">Second</li></ol>' +
        '<ol><li value="3">Third</li></ol>'
    );
  });

  it.each([undefined, 0, -1, 1.5, '2'])(
    'falls back to normal ordered-list numbering for invalid value %p',
    (value) => {
      const html = renderLegalContentHTML({
        children: [numberedList(value, 'Item')],
        type: 'root',
      });

      expect(html).toBe('<ol><li>Item</li></ol>');
    }
  );

  it('suppresses the marker on a list item that only wraps a nested list', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          children: [
            {
              children: [
                {
                  children: [text('Nested item')],
                  type: 'listitem',
                  value: 1,
                },
              ],
              listType: 'bullet',
              type: 'list',
            },
          ],
          listType: 'bullet',
          type: 'listitem',
          value: 3,
        },
      ],
      listType: 'bullet',
      type: 'list',
    });

    expect(html).toBe(
      '<ul><li value="3" style="list-style-type: none"><ul><li value="1">Nested item</li></ul></li></ul>'
    );
  });

  it('preserves checklist state and semantics', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          checked: true,
          children: [text('Completed')],
          type: 'listitem',
          value: 1,
        },
      ],
      listType: 'check',
      tag: 'ul',
      type: 'list',
    });

    expect(html).toBe(
      '<ul class="list-check"><li aria-checked="true" role="checkbox" style="list-style-type: none" tabindex="-1" value="1"><label><input checked disabled type="checkbox" />Completed</label></li></ul>'
    );
  });

  it('preserves table structure, spans, safe background colors, and empty cells', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          children: [
            {
              backgroundColor: '#f5f5f5',
              children: [{ children: [], type: 'paragraph' }],
              colSpan: 2,
              headerState: 1,
              rowSpan: 3,
              type: 'tablecell',
            },
          ],
          type: 'tablerow',
        },
      ],
      type: 'table',
    });

    expect(html).toBe(
      '<div class="lexical-table-container"><table class="lexical-table" style="border-collapse: collapse;"><tbody><tr class="lexical-table-row"><th class="lexical-table-cell lexical-table-cell-header-1" colspan="2" rowspan="3" style="border: 1px solid #ccc; padding: 8px; background-color: #f5f5f5;"><p><br /></p></th></tr></tbody></table></div>'
    );
  });

  it('does not emit unsafe table background styles', () => {
    const html = renderLegalContentHTML({
      children: [],
      backgroundColor: 'red; background-image: url(javascript:alert(1))',
      headerState: 0,
      type: 'tablecell',
    });

    expect(html).toBe(
      '<td class="lexical-table-cell lexical-table-cell-header-0" style="border: 1px solid #ccc; padding: 8px;"></td>'
    );
  });

  it('uses responsive CMS image sizes and intrinsic dimensions', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          relationTo: 'media',
          type: 'upload',
          value: {
            alt: 'Privacy illustration',
            height: 428,
            mimeType: 'image/png',
            sizes: {
              thumbnail: {
                height: 183,
                mimeType: 'image/png',
                url: 'https://example.com/privacy-320.png',
                width: 320,
              },
            },
            url: 'https://example.com/privacy.png',
            width: 750,
          },
        },
      ],
      type: 'root',
    });

    expect(html).toBe(
      '<picture><source media="(max-width: 320px)" srcset="https://example.com/privacy-320.png" type="image/png" /><img src="https://example.com/privacy.png" alt="Privacy illustration" width="750" height="428" /></picture>'
    );
  });

  it('renders only the formatted CMS label for a link', () => {
    const url = 'https://www.marriott.com.cn/about/marriottgroup.mi';
    const html = renderLegalContentHTML({
      children: [
        {
          children: [text('万豪集团', 1)],
          fields: { newTab: true, url },
          type: 'link',
        },
      ],
      type: 'root',
    });

    expect(html).toBe(
      `<a href="${url}" rel="noopener noreferrer" target="_blank"><strong>万豪集团</strong></a>`
    );
    expect(
      html?.match(new RegExp(url.replaceAll('.', '\\.'), 'g'))
    ).toHaveLength(1);
  });

  it('opens links in the same context unless requested by the CMS', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          children: [text('Privacy policy')],
          fields: { newTab: false, url: '/privacy-policy' },
          type: 'link',
        },
      ],
      type: 'root',
    });

    expect(html).toBe('<a href="/privacy-policy">Privacy policy</a>');
  });

  it('matches the CMS preview converter for internal link nodes', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          children: [text('Privacy policy', 1)],
          fields: {
            doc: {
              relationTo: 'legal-pages',
              value: { slug: 'privacy-policy' },
            },
            linkType: 'internal',
            newTab: false,
          },
          type: 'link',
        },
      ],
      type: 'root',
    });

    expect(html).toBe('<a href="#"><strong>Privacy policy</strong></a>');
  });

  it('leaves unsafe link labels unlinked', () => {
    const html = renderLegalContentHTML({
      children: [
        {
          children: [text('Unsafe link')],
          fields: { newTab: true, url: 'javascript:alert(1)' },
          type: 'link',
        },
      ],
      type: 'root',
    });

    expect(html).toBe('Unsafe link');
  });
});
