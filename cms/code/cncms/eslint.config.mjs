import { defineConfig, globalIgnores } from 'eslint/config'
import { readFileSync } from 'node:fs'
import cspellPlugin from '@cspell/eslint-plugin'
import nextPlugin from '@next/eslint-plugin-next'
import reactHooks from 'eslint-plugin-react-hooks'
import tseslint from 'typescript-eslint'

/** importing from vscode spell words, which is jsonc, use this to strip comments */
function parseJsonc(rawText) {
  return JSON.parse(
    rawText
      .replace(/\/\*[\s\S]*?\*\//g, '')
      .replace(/^\s*\/\/.*$/gm, '')
      .replace(/,\s*([}\]])/g, '$1'),
  )
}

const vscodeSettings = parseJsonc(
  readFileSync(new URL('./.vscode/settings.json', import.meta.url), 'utf8'),
)
const cspellWorkspaceWords = Array.isArray(vscodeSettings['cSpell.words'])
  ? vscodeSettings['cSpell.words']
  : []

// defineConfig is the recommended modern approach introduced in ESLint 9
const eslintConfig = defineConfig([
  ...tseslint.configs.recommended, // TypeScript-specific linting rules and custom rules
  nextPlugin.configs.recommended,
  nextPlugin.configs['core-web-vitals'],
  reactHooks.configs.flat['recommended-latest'],
  {
    // Anchor typescript-eslint at this config's directory. Without it, IDE
    // language servers walking up from a file find both the worktree's
    // tsconfig.json AND the main repo's (since worktrees live inside it),
    // and the parser errors out asking which root to use.
    languageOptions: {
      parserOptions: {
        tsconfigRootDir: import.meta.dirname,
      },
    },
    plugins: {
      '@cspell': cspellPlugin,
    },
    rules: {
      '@typescript-eslint/ban-ts-comment': 'warn',
      '@typescript-eslint/no-empty-object-type': 'warn',
      '@typescript-eslint/no-explicit-any': 'warn',
      '@typescript-eslint/no-unused-vars': [
        'warn',
        {
          vars: 'all',
          args: 'after-used',
          ignoreRestSiblings: false,
          argsIgnorePattern: '^_',
          varsIgnorePattern: '^_',
          destructuredArrayIgnorePattern: '^_',
          caughtErrorsIgnorePattern: '^(_|ignore)',
        },
      ],
      '@cspell/spellchecker': [
        'warn',
        {
          cspell: {
            words: cspellWorkspaceWords,
          },
        },
      ],
    },
  },
  {
    // path specific overrides
    files: ['src/migrations/**/*.ts'],
    rules: { '@typescript-eslint/no-unused-vars': 'off' },
  },
  {
    files: ['src/federation/generated/**/*.ts'],
    rules: { '@typescript-eslint/no-unused-vars': 'off' },
  },
  globalIgnores([
    '.next/**',
    'out/**',
    'build/**',
    'docs/**',
    'worktrees/**',
    'next-env.d.ts',
    'src/generated/payload-types.ts',
    'src/generated/payload-generated-schema.ts',
    'src/federation/generated/resolvers-types.ts',
  ]),
])

export default eslintConfig
