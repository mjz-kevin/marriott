# AI Embeddings Plugin (v1.0.0)

Package: `@payloadcms/plugin-ai-embeddings`

This plugin adds capabilities for automatic vector embedding generation on content in your Payload project.

## Requirements

- Payload version 3.15.0 or higher
- Install `ai` and the Vercel AI SDK adapter you want to use. E.g. `@ai-sdk/openai` for OpenAI.
- Configure adapter appropriately. An API key will typically be required.

## Installation

To install the plugin, use `npm`, `pnpm`, or `yarn` to add the package to your Payload project:

```bash
pnpm add @payloadcms/plugin-ai-embeddings ai @ai-sdk/openai
# or
npm install @payloadcms/plugin-ai-embeddings ai @ai-sdk/openai
# or
yarn add @payloadcms/plugin-ai-embeddings ai @ai-sdk/openai
```

This plugin requires access to the private npmjs repository using the npm token issued for your organization.

Similarity Search example: [http://localhost:3000/api/content-embeddings/similarity-search?text=%22Banana%22](http://localhost:3000/api/content-embeddings/similarity-search?text=%22Banana%22)

## Configuration

In your env, set `OPENAI_API_KEY` to your OpenAI key.

In your `payload.config` file, import the plugin and add it to the `plugins` array:

```ts
import {
  aiEmbeddings,
  similaritySearchAdapterAtlas,
  // similaritySearchAdapterLocal,
} from '@payloadcms/plugin-ai-embeddings'
import { createOpenAI } from '@ai-sdk/openai'

const openai = createOpenAI({
  compatibility: 'strict',
  apiKey: process.env.OPENAI_API_KEY,
})

export default buildConfig({
  // other config
  collections: [Pages, Posts],
  plugins: [
    aiEmbeddings({
      // Optional: Set this to enable global search
      adminSearch: {
        vectorCollection: 'content-embeddings',
      },
      adapters: {
        textEmbeddings: {
          adapter: openai.embedding('text-embedding-3-large'),
          dimensions: 3072,
        },
        db: {
          similaritySearch: similaritySearchAdapterAtlas(),
          // similaritySearch: similaritySearchAdapterLocal(),
        },
      },
      vectorCollections: {
        content: {
          // Will generate a content-embeddings collection
          sourceData: {
            collections: {
              pages: {
                createText: async ({ doc, req, locale }) => {
                  const { payload } = req
                  const { content } = doc
                  return {
                    output: {
                      text: JSON.stringify(content),
                      locale,
                    },
                  }
                },
              },
            },
          },
        },
      },
    }),
  ],
})
```

## MongoDB Atlas Indexes

If you pass the `similaritySearchAdapterAtlas` adapter to `adapters.db.similaritySearch`, you will have to ensure that the vector indexes are created on the MongoDB Atlas cluster.

To do that, you can create and run a migration:

Run `pnpm payload migrate:create --file @payloadcms/plugin-ai-embeddings/migrations/createAtlasIndexes`. Then, run `pnpm payload migrate`.

## Additional Plugin Config

Here are additional ways to configure the plugin.

### Collection Overrides

Modify the collection that will be used to store vector embeddings.

```ts
export default buildConfig({
  plugins: [
    aiEmbeddings({
      adapters: {
        // ...
      },
      vectorCollections: {
        content: {
          // Vector Space Collection Overrides
          collectionOverrides: ({ collection }) => {
            collection.fields = [
              {
                name: 'OverrideField',
                type: 'text',
                admin: {
                  description: 'This field was added using a collection override',
                },
              },
              ...(collection.fields || []),
            ]
            return collection
          },
          sourceData: {
            // ...
          },
        },
      },
    }),
  ],
})
```

### Add Vector Collection Hooks

Modify the collection that will be used to store embeddings by adding collection hooks.

```ts
export default buildConfig({
  plugins: [
    aiEmbeddings({
      adapters: {
        // ...
      },
      vectorCollections: {
        content: {
          // Vector Space Collection Hooks
          hooks: {
            afterRead: [
              ({ doc, req }) => {
                const { payload } = req
                const { sourceText } = doc
                // ...
              },
            ],
          },
          sourceData: {
            // ...
          },
        },
      },
    }),
  ],
})
```

## After Vectorization

After content is vectorized you can run a special hook.

```ts
export default buildConfig({
  plugins: [
    aiEmbeddings({
      adapters: {
        // ...
      },
      vectorCollections: {
        content: {
          sourceData: {
            collections: {
              pages: {
                // After Vectorization
                afterVectorization: [
                  ({ input, req }) => {
                    const { docs } = input
                    const { payload } = req

                    // ...

                    return { output: { state: 'succeeded' } }
                  },
                ],
                createText: async ({ doc, req, locale }) => {
                  const { payload } = req
                  const { content } = doc

                  // ...

                  return { output: { text: JSON.stringify(content), locale } }
                },
              },
            },
          },
        },
      },
    }),
  ],
})
```

## Questions

Please contact Payload with any questions about using this plugin.
