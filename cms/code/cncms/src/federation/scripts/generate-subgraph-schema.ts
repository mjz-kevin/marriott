import { writeFileSync } from 'node:fs'
import { resolve, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'
import { printSubgraphSchema } from '@apollo/subgraph'
import { getSubgraphSchema } from '../subgraph'

const out = resolve(dirname(fileURLToPath(import.meta.url)), '..', 'generated', 'subgraph.graphql')
writeFileSync(out, printSubgraphSchema(getSubgraphSchema()) + '\n')
console.log(`Wrote ${out}`)
