# AI Translate Plugin (v1.0.0-beta.7)

A plugin for Payload to provide AI translation capabilities on documents.

## Requirements

- Payload version 3.15.0 or higher
- Install `ai` and the Vercel AI SDK adapter you want to use. E.g. `@ai-sdk/openai` for OpenAI.
- Configure adapter appropriately. An API key will typically be required.

## Installation

```bash
pnpm add @payloadcms/plugin-ai-translate ai @ai-sdk/openai
# OR
npm install @payloadcms/plugin-ai-translate ai @ai-sdk/openai
# OR
yarn add @payloadcms/plugin-ai-translate ai @ai-sdk/openai
```

## Basic Usage

In the `plugins` array of your Payload Config, call the plugin with options:

```ts
import { buildConfig } from 'payload'
import { aiTranslate } from '@payloadcms/plugin-ai-translate'
import { createOpenAI } from '@ai-sdk/openai'
import { Users } from './collections/Users'

const openai = createOpenAI({
  compatibility: 'strict',
  apiKey: process.env.OPENAI_API_KEY,
})

export default buildConfig({
  plugins: [
    aiTranslate({
      autoRunTranslateJobs: true, // Set this to true unless you want to manually handle running translate jobs
      adapters: {
        chat: openai('gpt-4o'),
      },
      collections: ['pages', 'posts', 'pages2'],
      globals: ['settings'],
    }),
  ],
  // The rest of your config goes here
})
```

## Options

This plugin is configurable to work across many different Payload collections. A `*` denotes that the property is required.

| Option | Description |
| --- | --- |
| `adapters` | The AI adapters. |
| `collections` | An array of collection slugs to enable AI translation for. |
| `globals` | An array of global slugs to enable AI translation for. |
