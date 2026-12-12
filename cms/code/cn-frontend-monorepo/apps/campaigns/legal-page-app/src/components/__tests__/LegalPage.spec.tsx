import { renderToStaticMarkup } from 'react-dom/server';

import { LegalPage } from '../LegalPage';

describe('LegalPage', () => {
  it('renders only the CMS HTML content', () => {
    const html = renderToStaticMarkup(
      <LegalPage
        preview
        page={{
          backgroundImage: {
            alt: 'Decorative background',
            mimeType: 'image/png',
            url: 'https://example.com/background.png',
          },
          content: {
            root: {
              children: [
                {
                  children: [{ text: 'Only rendered content', type: 'text' }],
                  type: 'paragraph',
                },
              ],
              type: 'root',
            },
          },
          description: 'Decorative description',
          slug: 'privacy-policy',
          title: ' Privacy Policy ',
        }}
      />
    );

    expect(html).toContain(
      '<main data-legal-page="privacy-policy"><div><p>Only rendered content</p></div></main>'
    );
    expect(html).not.toContain('<h1>Privacy Policy</h1>');
    expect(html).not.toContain('class=');
    expect(html).not.toContain('Draft Preview');
    expect(html).not.toContain('Decorative description');
    expect(html).not.toContain('Decorative background');
    expect(html).not.toContain('background.png');
  });
});
