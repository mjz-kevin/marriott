import type { CodegenConfig } from '@graphql-codegen/cli'
import { payloadCodegenMappers } from './generated/payload-codegen-mappers'

const config: CodegenConfig = {
  // Load base schema first, then query modules - order matters for type dependencies
  schema: [
    'src/federation/base-schema.ts',
    'src/federation/generated/payload-entity-typedefs.ts',
    'src/federation/queries/**/*.queries.ts',
  ],
  generates: {
    'src/federation/generated/resolvers-types.ts': {
      plugins: ['typescript', 'typescript-resolvers'],
      config: {
        // Required for Apollo Federation compatibility
        federation: true,
        useIndexSignature: true,

        // Context type: relative path from generated file to types.ts
        contextType: '../types#SubgraphContext',

        // CRITICAL: mappers link SDL types to Payload types for catching errors in subgraph Resolvers
        mappers: {
          ...payloadCodegenMappers,
        },

        // Custom scalar type mappings
        scalars: {
          DateTime: 'string',
        },

        // Keep naming as-is since SDL already follows Marriott conventions
        namingConvention: 'keep',

        // Use type imports for cleaner output
        useTypeImports: true,

        // Avoid index signature warnings

        // Kun: We can't use true here, that leads to CNCmsQuery queries
        // required to be defined in base-schema.ts, if we decide to drop cncms
        // namespace and expose all queries on top level directly, then we can
        // probably enable this and type base-schema#resolvers as
        // Partial<Resolvers>
        avoidOptionals: false,
      },
    },
  },
}

export default config
