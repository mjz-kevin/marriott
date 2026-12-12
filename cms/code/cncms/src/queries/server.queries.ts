import type { GraphQLFieldConfig } from 'graphql'
import type graphql from 'graphql'
import packageJson from '../../package.json' assert { type: 'json' }

/**
 * Server metadata query — returns runtime info for the admin panel.
 * Registered in src/queries/index.ts customQueries.
 */
export function serverMetaQuery(GraphQL: typeof graphql): GraphQLFieldConfig<unknown, unknown> {
  const ServerMetaType = new GraphQL.GraphQLObjectType({
    name: 'ServerMeta',
    fields: {
      version: { type: new GraphQL.GraphQLNonNull(GraphQL.GraphQLString) },
      environment: { type: new GraphQL.GraphQLNonNull(GraphQL.GraphQLString) },
      nodeVersion: { type: new GraphQL.GraphQLNonNull(GraphQL.GraphQLString) },
      platform: { type: new GraphQL.GraphQLNonNull(GraphQL.GraphQLString) },
      uptime: { type: new GraphQL.GraphQLNonNull(GraphQL.GraphQLFloat) },
      buildTime: { type: GraphQL.GraphQLString },
      gitCommit: { type: GraphQL.GraphQLString },
    },
  })

  return {
    type: new GraphQL.GraphQLNonNull(ServerMetaType),
    resolve: async () => {
      return {
        version: packageJson.version || '1.0.0',
        environment: process.env.NODE_ENV || 'unknown',
        nodeVersion: process.version,
        platform: process.platform,
        uptime: process.uptime(),
        buildTime: process.env.BUILD_TIME || null,
        gitCommit: process.env.GIT_COMMIT || null,
      }
    },
  }
}
