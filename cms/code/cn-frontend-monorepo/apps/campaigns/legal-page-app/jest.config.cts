const nextJest = require('next/jest.js');

const createJestConfig = nextJest({
  dir: './',
});

const config = {
  displayName: '@marriott/legal-page-app',
  preset: '../../../jest.preset.js',
  transform: {
    '^(?!.*\\.(js|jsx|ts|tsx|css|json)$)': '@nx/react/plugins/jest',
  },
  moduleFileExtensions: ['ts', 'tsx', 'js', 'jsx'],
  coverageDirectory: '../../../coverage/apps/campaigns/legal-page-app',
  testEnvironment: 'jsdom',
  testMatch: [
    '**/src/__tests__/**/*.(spec|test).[jt]s?(x)',
    '**/src/*/**/__tests__/**/*.(spec|test).[jt]s?(x)',
  ],
};

module.exports = createJestConfig(config);
