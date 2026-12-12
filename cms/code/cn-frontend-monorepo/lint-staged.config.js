module.exports = {
  '**.{html,md,json,yml,ts,tsx,js,jsx,cjs,mjs,css,scss}': (filenames) =>
    `prettier --write -- ${filenames.join(' ')}`,
};
