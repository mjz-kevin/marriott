import { parse, print, visit, type NameNode } from 'graphql'

// Prefix for every GraphQL type our subgraph defines, so they don't collide with
// other services' types in the UXL China Router. Defined in this leaf module (not
// subgraph.ts) so build-time generators can import it without pulling in the
// runtime query graph; subgraph.ts re-exports it as the subgraph-level surface.
export const NAMESPACE_PREFIX = 'CNCms'

/**
 * Exact whole-string prefix for discrete type-name sites (resolver-map keys,
 * codegen-mapper keys, reference-resolver keys, block-union map values,
 * PayloadNativeTypes outer keys). Inputs are always one of our own type names.
 */
export function namespaceType(name: string): string {
  if (name.startsWith(NAMESPACE_PREFIX)) return name
  return `${NAMESPACE_PREFIX}${name}`
}

/**
 * Renames type-definition names and NamedType references in a printed SDL block,
 * but only for names in `ourTypeNames` (our object/enum/union/input/interface
 * types from the live Payload schema). Field names, argument names, enum values,
 * and descriptions live in other AST positions and are never visited, so they
 * cannot be corrupted; scalars are absent from `ourTypeNames` and left alone.
 */
export function namespaceTypesInSDL(sdl: string, ourTypeNames: ReadonlySet<string>): string {
  const rename = (node: NameNode): NameNode =>
    ourTypeNames.has(node.value) ? { ...node, value: namespaceType(node.value) } : node
  const renameDef = <T extends { name: NameNode }>(node: T): T => ({
    ...node,
    name: rename(node.name),
  })

  const ast = visit(parse(sdl), {
    ObjectTypeDefinition: renameDef,
    InterfaceTypeDefinition: renameDef,
    UnionTypeDefinition: renameDef,
    EnumTypeDefinition: renameDef,
    InputObjectTypeDefinition: renameDef,
    ScalarTypeDefinition: renameDef,
    ObjectTypeExtension: renameDef,
    NamedType: renameDef,
  })

  return print(ast)
}
