import { render, waitFor } from '@testing-library/react';
import { HtmlLang } from '../src/app/Components/HtmlLang';

describe('HtmlLang', () => {
  const originalLang = document.documentElement.lang;

  afterEach(() => {
    document.documentElement.lang = originalLang;
  });

  it('sets the document language from CMS locale', async () => {
    render(<HtmlLang locale="en-US" />);

    await waitFor(() => {
      expect(document.documentElement.lang).toBe('en-US');
    });
  });
});
