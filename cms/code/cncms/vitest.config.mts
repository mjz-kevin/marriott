// Vitest config: test runner settings, aliases, and the setup/global-setup wiring.
import path from 'node:path'
import { defineConfig } from 'vitest/config'
import tsconfigPaths from 'vite-tsconfig-paths'

export default defineConfig({
  plugins: [tsconfigPaths()],
  resolve: {
    // Force all graphql imports through the same CJS entry point.
    // Without this, Vite loads graphql's ESM build (pkg.module) while
    // Node.js loads the CJS build for externalized deps like @apollo/subgraph.
    // Two different constructors → instanceof GraphQLSchema fails across the boundary.
    alias: {
      graphql: path.resolve('./node_modules/graphql/index.js'),
    },
  },
  test: {
    environment: 'node',
    globalSetup: ['./vitest.global-setup.ts'],
    setupFiles: ['./vitest.setup.ts'],
    include: ['tests/int/**/*.int.spec.ts'],
    pool: 'forks',
  },
})
