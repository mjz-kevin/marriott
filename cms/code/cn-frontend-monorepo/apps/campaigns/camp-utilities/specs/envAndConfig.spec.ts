import { readFileSync } from 'node:fs';

describe('camp-utilities config', () => {
  it('publishes the app at /camp-utilities with standalone output', () => {
    const source = readFileSync('next.config.js', 'utf8');

    expect(source).toContain("basePath: '/camp-utilities'");
    expect(source).toContain("output: 'standalone'");
    expect(source).not.toContain("output: 'export'");
  });

  it('documents Umeng placeholders as empty and has no committed keys', () => {
    const envExample = readFileSync('.env.example', 'utf8');

    expect(envExample).toContain('NEXT_PUBLIC_UMENG_APP_KEY=');
    expect(envExample).toContain('NEXT_PUBLIC_UMENG_CHANNEL=');
    expect(envExample).toContain('NEXT_PUBLIC_UMENG_LINK_ID=');
    expect(envExample).toContain('CN_CMS_SUBGRAPH_URL=');
    expect(envExample).not.toMatch(/NEXT_PUBLIC_UMENG_[A-Z_]+=.+/);
    expect(envExample).not.toContain('cncms_pk_');
  });

  it('sizes the campaign image at 100% width without cropping', () => {
    const source = readFileSync(
      'src/app/Components/AppLauncherContent.module.scss',
      'utf8'
    );

    expect(source).toMatch(/\.campaignImage[\s\S]*width:\s*100%/);
    expect(source).toMatch(/\.campaignImage[\s\S]*height:\s*auto/);
    expect(source).toMatch(/\.campaignImage[\s\S]*object-fit:\s*contain/);
    expect(source).toMatch(/\.page[\s\S]*overflow-y:\s*auto/);
  });

  it('builds with a dedicated Dockerfile like other campaign apps', () => {
    const dockerfile = readFileSync(
      '../../../Dockerfile.camp-utilities',
      'utf8'
    );

    expect(dockerfile).toContain('ARG BUILD_TARGET=camp-utilities');
    expect(dockerfile).toContain('ARG TARGET_APP_FOLDER=camp-utilities');
    expect(dockerfile).toContain('ARG CN_CMS_SUBGRAPH_URL');
  });
});
