import RootLayout, { metadata } from '../src/app/layout';

describe('RootLayout', () => {
  it('defaults html lang to zh-CN and has no in-page language switcher', () => {
    const tree = RootLayout({ children: <div>child</div> });

    expect(tree.type).toBe('html');
    expect(tree.props.lang).toBe('zh-CN');
    expect(tree.props.children.type).toBe('body');
    expect(metadata.title).toBe('App Download');
    expect(JSON.stringify(tree)).not.toMatch(/language-switcher|EN\/ZH/);
  });
});
