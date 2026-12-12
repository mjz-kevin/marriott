# Worklog: Federation typedef duplication and canonical import strategy

Date: 2026-03-04

## Problem

As more collections and subgraph query modules are added, generated native typedef bundles repeated shared types (for example `Media`) across multiple imports. When multiple bundles were composed together, Apollo subgraph schema build could fail with duplicate type definition errors (for example: "There can be only one type named ...").

Resolver generation also repeated equivalent `__resolveReference` function bodies across multiple generated import objects, increasing output noise and making lint/type issues harder to reason about.

## Solution

Implemented a canonical generation model and shared resolver wiring:

1. Generate canonical SDL once per GraphQL type in `payload-entity-typedefs.ts`.
2. Generate per-entity full bundles as arrays of canonical `DocumentNode` references (for example `pageLayoutFullTypeDefs`) instead of re-emitting duplicated SDL text.
3. Update federation import typing so `FedEntityImportDefinition.typeDefs` is `readonly DocumentNode[]`.
4. Flatten and dedupe imported typedef nodes in `src/federation/queries/index.ts` before schema assembly.
5. Reuse typed entity reference resolvers from `payload-reference-resolvers.ts` inside `payload-native-types.ts` (single canonical resolver per entity type, referenced where needed).
6. Refactor generator implementation into `src/federation/scripts/generator-tools/` with focused renderer/schema utility modules and function-level JSDoc examples.

Result: shared entity types (including `Media` and other collection root types) are defined once, reused safely across imports, and resolver generation is centralized and non-duplicative.
