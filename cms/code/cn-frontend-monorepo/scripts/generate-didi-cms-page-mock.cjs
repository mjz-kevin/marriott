const { mkdir, writeFile } = require('node:fs/promises');
const { dirname, resolve } = require('node:path');

require('@swc-node/register');

const {
  getCmsPageMock,
} = require('../libs/campaigns/didi-partnership-components/src/services/cms-page.ts');

const outputPath = resolve(
  process.cwd(),
  'apps/campaigns/didi-partnership-app/public/config/cms-page.mock.json'
);

async function main() {
  const cmsPageMock = await getCmsPageMock();

  await mkdir(dirname(outputPath), { recursive: true });
  await writeFile(
    outputPath,
    `${JSON.stringify(cmsPageMock, null, 2)}\n`,
    'utf8'
  );

  console.log(`Wrote CMS page mock JSON to ${outputPath}`);
}

main().catch((error) => {
  console.error('Failed to generate CMS page mock JSON');
  console.error(error);
  process.exitCode = 1;
});
