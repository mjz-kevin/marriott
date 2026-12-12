import fs from 'fs'
import path from 'path'
import ts from 'typescript'

const root = process.cwd()
const srcRoot = path.join(root, 'src')
const targets = ['collections', 'fields', 'blocks', 'plugins'].map(d => path.join(srcRoot, d))

function walk(dir, out = []) {
  for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
    if (ent.name.startsWith('.')) continue
    const p = path.join(dir, ent.name)
    if (ent.isDirectory()) walk(p, out)
    else if (ent.isFile() && p.endsWith('.ts')) out.push(p)
  }
  return out
}

function getKeyName(nameNode, sf) {
  if (!nameNode) return null
  const text = nameNode.getText(sf)
  return text.replace(/^['"]|['"]$/g, '')
}

// Convert field name to default display label (Payload auto-labels camelCase/kebab-case)
function nameToLabel(name) {
  if (!name) return ''
  return name
    .replace(/[-_]/g, ' ')
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/\b\w/g, c => c.toUpperCase())
    .trim()
}

// Mimic Payload's formatLabels(slug) — derives singular/plural from collection slug
function formatSlugLabels(slug) {
  const words = nameToLabel(slug)
  // Simple pluralization heuristic (matches Payload's use of `pluralize` library)
  // For the report's purposes, a basic approach suffices
  const lastWord = words.split(' ').at(-1) || ''
  const isAlreadyPlural = lastWord.endsWith('s') && !lastWord.endsWith('ss')
  if (isAlreadyPlural) {
    const singularWord = lastWord.replace(/ies$/, 'y').replace(/ses$/, 's').replace(/s$/, '')
    const singular = words.replace(new RegExp(lastWord.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '$'), singularWord)
    return { singular, plural: words }
  }
  const pluralWord = lastWord.endsWith('y') && !/[aeiou]y$/i.test(lastWord)
    ? lastWord.slice(0, -1) + 'ies'
    : lastWord.endsWith('s') || lastWord.endsWith('x') || lastWord.endsWith('ch') || lastWord.endsWith('sh')
      ? lastWord + 'es'
      : lastWord + 's'
  const plural = words.replace(new RegExp(lastWord.replace(/[.*+?^${}()|[\]\\]/g, '\\$&') + '$'), pluralWord)
  return { singular: words, plural }
}

function getProp(obj, name) {
  if (!obj || !ts.isObjectLiteralExpression(obj)) return null
  const sf = obj.getSourceFile()
  for (const prop of obj.properties) {
    if (ts.isPropertyAssignment(prop) || ts.isShorthandPropertyAssignment(prop)) {
      const key = getKeyName(prop.name, sf)
      if (key === name) return prop
    }
  }
  return null
}

function getPropValue(obj, name) {
  const prop = getProp(obj, name)
  if (!prop) return undefined
  if (ts.isPropertyAssignment(prop)) return prop.initializer
  if (ts.isShorthandPropertyAssignment(prop)) return prop.name
  return undefined
}

function unwrap(expr) {
  let cur = expr
  while (cur && (ts.isParenthesizedExpression(cur) || ts.isAsExpression(cur) || cur.kind === ts.SyntaxKind.SatisfiesExpression)) {
    cur = cur.expression
  }
  return cur
}

function literalString(expr) {
  const node = unwrap(expr)
  if (!node) return null
  if (ts.isStringLiteral(node) || ts.isNoSubstitutionTemplateLiteral(node)) return node.text
  return null
}

function parseLocalized(expr) {
  const node = unwrap(expr)
  if (!node) return { en: '', zh: '' }
  const str = literalString(node)
  if (str != null) return { en: str, zh: '' }
  if (ts.isObjectLiteralExpression(node)) {
    const en = literalString(getPropValue(node, 'en')) ?? ''
    const zh = literalString(getPropValue(node, 'zh')) ?? ''
    return { en, zh }
  }
  return { en: '', zh: '' }
}

function basenameGroup(relPath) {
  const parts = relPath.split(path.sep)
  const base = parts.at(-1).replace(/\.ts$/, '')
  if (base === 'index' && parts.length >= 2) return parts.at(-2)
  return base
}

function findFirstObjectInNode(node, predicate) {
  let found = null
  function visit(n) {
    if (found) return
    if (ts.isObjectLiteralExpression(n) && predicate(n)) {
      found = n
      return
    }
    ts.forEachChild(n, visit)
  }
  visit(node)
  return found
}

function detectGroupName(sf, relPath) {
  const slugObj = findFirstObjectInNode(sf, obj => {
    const slug = getPropValue(obj, 'slug')
    return !!literalString(slug)
  })
  if (slugObj) return literalString(getPropValue(slugObj, 'slug'))

  const labelObj = findFirstObjectInNode(sf, obj => {
    const labels = unwrap(getPropValue(obj, 'labels'))
    return !!labels && ts.isObjectLiteralExpression(labels) && !!literalString(getPropValue(labels, 'singular'))
  })
  if (labelObj) {
    const labels = unwrap(getPropValue(labelObj, 'labels'))
    return literalString(getPropValue(labels, 'singular'))
  }

  const nameObj = findFirstObjectInNode(sf, obj => !!literalString(getPropValue(obj, 'name')) && (
    !!getPropValue(obj, 'type') || !!getPropValue(obj, 'fields') || !!getPropValue(obj, 'tabs') || !!getPropValue(obj, 'blocks')
  ))
  if (nameObj) return literalString(getPropValue(nameObj, 'name'))

  for (const st of sf.statements) {
    if (ts.isVariableStatement(st) && st.modifiers?.some(m => m.kind === ts.SyntaxKind.ExportKeyword)) {
      const decl = st.declarationList.declarations[0]
      if (decl?.name && ts.isIdentifier(decl.name)) return decl.name.text
    }
    if (ts.isFunctionDeclaration(st) && st.modifiers?.some(m => m.kind === ts.SyntaxKind.ExportKeyword) && st.name) return st.name.text
  }

  return basenameGroup(relPath)
}

function fieldQualifies(obj) {
  const name = getPropValue(obj, 'name')
  if (!name) return false
  return !!(
    getPropValue(obj, 'type') ||
    getPropValue(obj, 'fields') ||
    getPropValue(obj, 'tabs') ||
    getPropValue(obj, 'blocks') ||
    getPropValue(obj, 'label') ||
    getPropValue(obj, 'admin')
  )
}

function getFieldName(obj) {
  const name = getPropValue(obj, 'name')
  return literalString(name) ?? ''
}

function getAdminDescription(obj) {
  const admin = unwrap(getPropValue(obj, 'admin'))
  if (!admin || !ts.isObjectLiteralExpression(admin)) return { en: '', zh: '' }
  return parseLocalized(getPropValue(admin, 'description'))
}

function getTabLabel(obj) {
  return parseLocalized(getPropValue(obj, 'label')).en || literalString(getPropValue(obj, 'name')) || ''
}

function getBlockSlug(obj) {
  return literalString(getPropValue(obj, 'slug')) || ''
}

function addField(fields, seen, ctx, obj) {
  const name = getFieldName(obj)
  if (!name) return
  const fieldPath = [...ctx, name].join(' > ')
  const label = parseLocalized(getPropValue(obj, 'label'))
  if (!label.en) label.en = nameToLabel(name)
  const desc = getAdminDescription(obj)
  const key = `${fieldPath}\u0000${label.en}\u0000${label.zh}\u0000${desc.en}\u0000${desc.zh}`
  if (seen.has(key)) return
  seen.add(key)
  fields.push({ path: fieldPath, label, desc, kind: 'field' })
}

function addTab(fields, seen, ctx, tabNode) {
  const label = parseLocalized(getPropValue(tabNode, 'label'))
  const tabName = label.en || label.zh || '(unnamed tab)'
  const tabPath = [...ctx, tabName].join(' > ')
  const desc = getAdminDescription(tabNode)
  const key = `tab\u0000${tabPath}\u0000${label.en}\u0000${label.zh}\u0000${desc.en}\u0000${desc.zh}`
  if (seen.has(key)) return
  seen.add(key)
  fields.push({ path: tabPath, label, desc, kind: 'tab' })
}

function processValue(node, fields, seen, ctx = []) {
  const cur = unwrap(node)
  if (!cur) return

  if (ts.isArrowFunction(cur) || ts.isFunctionExpression(cur) || ts.isFunctionDeclaration(cur)) {
    if (cur.body) {
      if (ts.isBlock(cur.body)) {
        for (const st of cur.body.statements) {
          if (ts.isReturnStatement(st) && st.expression) processValue(st.expression, fields, seen, ctx)
        }
      } else {
        processValue(cur.body, fields, seen, ctx)
      }
    }
    return
  }

  if (ts.isArrayLiteralExpression(cur)) {
    for (const el of cur.elements) {
      if (ts.isSpreadElement(el)) processValue(el.expression, fields, seen, ctx)
      else processValue(el, fields, seen, ctx)
    }
    return
  }

  if (ts.isCallExpression(cur)) {
    for (const arg of cur.arguments) processValue(arg, fields, seen, ctx)
    return
  }

  if (!ts.isObjectLiteralExpression(cur)) return

  let nextCtx = ctx
  if (fieldQualifies(cur)) {
    addField(fields, seen, ctx, cur)
    const fieldName = getFieldName(cur)
    if (fieldName) nextCtx = [...ctx, fieldName]
  }

  const fieldsVal = getPropValue(cur, 'fields')
  if (fieldsVal) processValue(fieldsVal, fields, seen, nextCtx)

  const extraFieldsVal = getPropValue(cur, 'extraFields')
  if (extraFieldsVal) processValue(extraFieldsVal, fields, seen, nextCtx)

  const baseFieldVal = getPropValue(cur, 'baseField')
  if (baseFieldVal) processValue(baseFieldVal, fields, seen, ctx)

  const tabsVal = unwrap(getPropValue(cur, 'tabs'))
  if (tabsVal && ts.isArrayLiteralExpression(tabsVal)) {
    for (const tabEl of tabsVal.elements) {
      const tabNode = ts.isSpreadElement(tabEl) ? unwrap(tabEl.expression) : unwrap(tabEl)
      if (!tabNode || !ts.isObjectLiteralExpression(tabNode)) {
        processValue(tabNode, fields, seen, ctx)
        continue
      }
      const tabLabel = getTabLabel(tabNode)
      const tabCtx = tabLabel ? [...ctx, `[tab:${tabLabel}]`] : ctx
      addTab(fields, seen, ctx, tabNode)
      const tabFields = getPropValue(tabNode, 'fields')
      if (tabFields) processValue(tabFields, fields, seen, tabCtx)
    }
  }

  const blocksVal = unwrap(getPropValue(cur, 'blocks'))
  if (blocksVal && ts.isArrayLiteralExpression(blocksVal)) {
    for (const blockEl of blocksVal.elements) {
      const blockNode = ts.isSpreadElement(blockEl) ? unwrap(blockEl.expression) : unwrap(blockEl)
      if (!blockNode || !ts.isObjectLiteralExpression(blockNode)) continue
      const slug = getBlockSlug(blockNode)
      const blockCtx = slug ? [...nextCtx, `[block:${slug}]`] : nextCtx
      const blockFields = getPropValue(blockNode, 'fields')
      if (blockFields) processValue(blockFields, fields, seen, blockCtx)
    }
  }
}

const files = targets.flatMap(d => walk(d)).sort()

// Collect all sections grouped by file
const allSections = []

for (const file of files) {
  const src = fs.readFileSync(file, 'utf8')
  const sf = ts.createSourceFile(file, src, ts.ScriptTarget.Latest, true, ts.ScriptKind.TS)
  const relPath = path.relative(srcRoot, file)
  const groupName = detectGroupName(sf, relPath)
  const fields = []
  const seen = new Set()

  let rootBlockSlug = ''
  const rootBlock = findFirstObjectInNode(sf, obj => !!literalString(getPropValue(obj, 'slug')) && !!getPropValue(obj, 'fields'))
  if (rootBlock && (relPath.includes(`${path.sep}blocks${path.sep}`) || relPath.startsWith(`blocks${path.sep}`))) {
    rootBlockSlug = literalString(getPropValue(rootBlock, 'slug')) || ''
  }
  const baseCtx = rootBlockSlug ? [`[block:${rootBlockSlug}]`] : []

  // Extract collection-level labels and admin.description
  const collectionMeta = []
  const collectionObj = findFirstObjectInNode(sf, obj => !!literalString(getPropValue(obj, 'slug')) && !!getPropValue(obj, 'fields') && (!!getPropValue(obj, 'admin') || !!getPropValue(obj, 'labels')))
  if (collectionObj) {
    const collSlug = literalString(getPropValue(collectionObj, 'slug')) || groupName
    const defaultLabels = formatSlugLabels(collSlug)
    const labelsNode = unwrap(getPropValue(collectionObj, 'labels'))
    const singular = labelsNode && ts.isObjectLiteralExpression(labelsNode) ? literalString(getPropValue(labelsNode, 'singular')) ?? '' : ''
    const plural = labelsNode && ts.isObjectLiteralExpression(labelsNode) ? literalString(getPropValue(labelsNode, 'plural')) ?? '' : ''
    collectionMeta.push({ property: 'labels.singular', en: defaultLabels.singular, zh: singular })
    collectionMeta.push({ property: 'labels.plural', en: defaultLabels.plural, zh: plural })

    const adminNode = unwrap(getPropValue(collectionObj, 'admin'))
    if (adminNode && ts.isObjectLiteralExpression(adminNode)) {
      const collDesc = parseLocalized(getPropValue(adminNode, 'description'))
      if (collDesc.en || collDesc.zh) {
        collectionMeta.push({ property: 'admin.description', en: collDesc.en, zh: collDesc.zh })
      }
    }
  }

  function visit(node) {
    if (ts.isVariableDeclaration(node) && node.initializer) processValue(node.initializer, fields, seen, baseCtx)
    if (ts.isFunctionDeclaration(node)) processValue(node, fields, seen, baseCtx)
    ts.forEachChild(node, visit)
  }
  visit(sf)

  if (fields.length === 0 && collectionMeta.length === 0) continue

  // Determine category from file path
  const relFile = relPath.split(path.sep).join('/')
  let category = 'other'
  if (relFile.startsWith('collections/')) category = 'collection'
  else if (relFile.startsWith('fields/')) category = 'field'
  else if (relFile.startsWith('blocks/')) category = 'block'
  else if (relFile.startsWith('plugins/')) category = 'plugin'

  allSections.push({ category, groupName, relFile, fields, collectionMeta })
}

// Generate markdown
function escMd(s) {
  return (s || '').replace(/\|/g, '\\|').replace(/\n/g, ' ').trim()
}

function renderSections(sections) {
  let out = ''
  for (const { groupName, relFile, fields, collectionMeta } of sections) {
    out += `### ${groupName}\n\n`
    out += `_Source: \`${relFile}\`_\n\n`

    if (collectionMeta && collectionMeta.length > 0) {
      out += '| Property | EN | ZH |\n'
      out += '| --- | --- | --- |\n'
      for (const m of collectionMeta) {
        out += `| \`${escMd(m.property)}\` | ${escMd(m.en)} | ${escMd(m.zh)} |\n`
      }
      out += '\n'
    }

    if (fields.length > 0) {
      out += '| Field Name | Label (EN) | Label (ZH) | Description (EN) | Description (ZH) |\n'
      out += '| --- | --- | --- | --- | --- |\n'
      for (const f of fields) {
        const prefix = f.kind === 'tab' ? '_(tab)_ ' : ''
        out += `| ${prefix}\`${escMd(f.path)}\` | ${escMd(f.label.en)} | ${escMd(f.label.zh)} | ${escMd(f.desc.en)} | ${escMd(f.desc.zh)} |\n`
      }
      out += '\n'
    }
  }
  return out
}

const collections = allSections.filter(s => s.category === 'collection')
const sharedFields = allSections.filter(s => s.category === 'field')
const blocks = allSections.filter(s => s.category === 'block')
const plugins = allSections.filter(s => s.category === 'plugin')

let md = '# CMS Field Labels and Descriptions\n\n'
md += '> Auto-generated from source code field definitions.\n'
md += '> Covers `src/collections/`, `src/fields/`, `src/blocks/`, and `src/plugins/`.\n'
md += '>\n'
md += '> Regenerate with: `node scripts/generate-field-report.mjs [output-path]`\n\n'
md += '---\n\n'

if (collections.length) {
  md += '## Collections\n\n'
  md += renderSections(collections)
}
if (sharedFields.length) {
  md += '## Shared Fields\n\n'
  md += renderSections(sharedFields)
}
if (blocks.length) {
  md += '## Blocks\n\n'
  md += renderSections(blocks)
}
if (plugins.length) {
  md += '## Plugins\n\n'
  md += renderSections(plugins)
}

const defaultOutPath = path.join(root, 'docs', 'cms_docs', 'field-labels-and-descriptions.md')
const outPath = process.argv[2] ? path.resolve(process.argv[2]) : defaultOutPath
fs.writeFileSync(outPath, md)

const relOut = path.relative(root, outPath)
const totalFields = allSections.reduce((n, s) => n + s.fields.filter(f => f.kind === 'field').length, 0)
const totalTabs = allSections.reduce((n, s) => n + s.fields.filter(f => f.kind === 'tab').length, 0)
console.log(`Wrote ${allSections.length} sections (${totalFields} fields, ${totalTabs} tabs) to ${relOut}`)
