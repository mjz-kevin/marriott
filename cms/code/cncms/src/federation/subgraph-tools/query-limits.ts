import {
  getNamedType,
  GraphQLError,
  Kind,
  type ASTVisitor,
  type FragmentDefinitionNode,
  type OperationDefinitionNode,
  type SelectionSetNode,
  type ValidationContext,
  type ValidationRule,
} from 'graphql'

/**
 * The public subgraph is unauthenticated, so it needs query-shape guards against
 * deeply-nested and alias-amplified queries that would exhaust CPU/memory. Introspection stays
 * enabled (the Apollo Router needs the SDL), so these limits — not schema-hiding — are the DoS
 * backstop. Generous enough not to reject real content reads; tight enough to stop abuse.
 */
export const MAX_QUERY_DEPTH = 15
export const MAX_QUERY_FIELDS = 2000
/**
 * Each root resolver field (a content query on the `cncms` namespace, e.g. `loyaltyPage`)
 * is a cache/DB read, so alias-amplifying them is the real cost vector — the field-count
 * limit above is too coarse to catch it (500 aliased reads is only ~1000 fields). A page
 * render needs only a handful of root reads; 50 is far above legitimate use and well below abuse.
 */
export const MAX_ROOT_RESOLVER_FIELDS = 50

function selectionSetDepth(
  selectionSet: SelectionSetNode,
  fragments: Record<string, FragmentDefinitionNode>,
  visitedFragments: Set<string>,
): number {
  let maxDepth = 0
  for (const selection of selectionSet.selections) {
    if (selection.kind === Kind.FIELD) {
      const childDepth = selection.selectionSet
        ? 1 + selectionSetDepth(selection.selectionSet, fragments, visitedFragments)
        : 1
      maxDepth = Math.max(maxDepth, childDepth)
    } else if (selection.kind === Kind.INLINE_FRAGMENT) {
      // Inline fragments are transparent — they do not add a nesting level.
      if (selection.selectionSet) {
        maxDepth = Math.max(
          maxDepth,
          selectionSetDepth(selection.selectionSet, fragments, visitedFragments),
        )
      }
    } else if (selection.kind === Kind.FRAGMENT_SPREAD) {
      const name = selection.name.value
      if (visitedFragments.has(name)) continue // guard against fragment cycles
      const fragment = fragments[name]
      if (fragment) {
        visitedFragments.add(name)
        maxDepth = Math.max(
          maxDepth,
          selectionSetDepth(fragment.selectionSet, fragments, visitedFragments),
        )
        visitedFragments.delete(name)
      }
    }
  }
  return maxDepth
}

/** Rejects operations whose selection nesting exceeds `maxDepth` (fragment spreads resolved). */
export function createDepthLimitRule(maxDepth: number): ValidationRule {
  return (context: ValidationContext): ASTVisitor => {
    const fragments: Record<string, FragmentDefinitionNode> = {}
    for (const definition of context.getDocument().definitions) {
      if (definition.kind === Kind.FRAGMENT_DEFINITION) {
        fragments[definition.name.value] = definition
      }
    }

    return {
      OperationDefinition(node: OperationDefinitionNode) {
        const depth = selectionSetDepth(node.selectionSet, fragments, new Set())
        if (depth > maxDepth) {
          context.reportError(
            new GraphQLError(`Query exceeds the maximum allowed depth of ${maxDepth}.`, {
              nodes: [node],
              extensions: { code: 'QUERY_TOO_DEEP' },
            }),
          )
        }
      },
    }
  }
}

/** Rejects documents with more than `maxFields` field selections (guards alias amplification). */
export function createFieldCountLimitRule(maxFields: number): ValidationRule {
  return (context: ValidationContext): ASTVisitor => {
    let fieldCount = 0
    return {
      Field(node) {
        fieldCount += 1
        if (fieldCount === maxFields + 1) {
          context.reportError(
            new GraphQLError(`Query exceeds the maximum of ${maxFields} fields.`, {
              nodes: [node],
              extensions: { code: 'QUERY_TOO_LARGE' },
            }),
          )
        }
      },
    }
  }
}

/**
 * Rejects documents that select more than `maxRootFields` resolver-bearing root fields.
 * "Root" = the query type itself plus the `cncms` namespace type it points to; each such
 * field triggers a backend read, so this — not the raw field count — bounds amplification.
 */
export function createRootResolverLimitRule(maxRootFields: number): ValidationRule {
  return (context: ValidationContext): ASTVisitor => {
    const queryType = context.getSchema().getQueryType()
    const namespaceField = queryType?.getFields()['cncms']
    const namespaceTypeName = namespaceField ? getNamedType(namespaceField.type).name : undefined
    const rootTypeNames = new Set(
      [queryType?.name, namespaceTypeName].filter((n): n is string => Boolean(n)),
    )

    let rootFieldCount = 0
    return {
      Field(node) {
        const parentType = context.getParentType()
        if (!parentType || !rootTypeNames.has(parentType.name)) return
        rootFieldCount += 1
        if (rootFieldCount === maxRootFields + 1) {
          context.reportError(
            new GraphQLError(
              `Query exceeds the maximum of ${maxRootFields} root resolver fields.`,
              { nodes: [node], extensions: { code: 'QUERY_TOO_COMPLEX' } },
            ),
          )
        }
      },
    }
  }
}

/** Validation rules applied to every public subgraph request, in addition to the GraphQL defaults. */
export const subgraphValidationRules: ValidationRule[] = [
  createDepthLimitRule(MAX_QUERY_DEPTH),
  createFieldCountLimitRule(MAX_QUERY_FIELDS),
  createRootResolverLimitRule(MAX_ROOT_RESOLVER_FIELDS),
]
