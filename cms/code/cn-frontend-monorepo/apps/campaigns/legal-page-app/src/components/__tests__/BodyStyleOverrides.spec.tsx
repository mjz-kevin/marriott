import { render } from '@testing-library/react';

import { BodyStyleOverrides } from '../BodyStyleOverrides';

describe('BodyStyleOverrides', () => {
  afterEach(() => {
    document.body.style.margin = '';
    document.body.style.padding = '';
    window.history.replaceState({}, '', '/');
  });

  it('applies one- and two-value pixel spacing overrides from the URL', () => {
    window.history.replaceState(
      {},
      '',
      '/terms?overrideMargin=10,16&overridePadding=8'
    );

    render(<BodyStyleOverrides />);

    expect(document.body.style.margin).toBe('10px 16px');
    expect(document.body.style.padding).toBe('8px');
  });

  it('ignores malformed spacing overrides', () => {
    document.body.style.margin = '4px';
    document.body.style.padding = '6px';
    window.history.replaceState(
      {},
      '',
      '/terms?overrideMargin=10,invalid&overridePadding=-2'
    );

    render(<BodyStyleOverrides />);

    expect(document.body.style.margin).toBe('4px');
    expect(document.body.style.padding).toBe('6px');
  });
});
