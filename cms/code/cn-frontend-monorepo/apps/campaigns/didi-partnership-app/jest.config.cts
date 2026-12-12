const nextJest = require('next/jest.js');

const createJestConfig = nextJest({
  dir: './',
});

const config = {
  displayName: '@org/didi-partnership',
  preset: '../../../jest.preset.js',
  transform: {
    '^(?!.*\\.(js|jsx|ts|tsx|css|json)$)': '@nx/react/plugins/jest',
  },
  moduleFileExtensions: ['ts', 'tsx', 'js', 'jsx'],
  coverageDirectory: '../../../coverage/apps/campaigns/didi-partnership',
  testEnvironment: 'jsdom',
  testMatch: [
  "**/src/__tests__/**/*.(spec|test).[jt]s?(x)",
  "**/src/*/**/__tests__/**/*.(spec|test).[jt]s?(x)"
]
};

module.exports = createJestConfig(config);
