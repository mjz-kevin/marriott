#!/usr/bin/env node
// 1. Downloads from https://payloadcms.com/llms-full.txt
// 2. Saves it to docs/llms-full.txt
// 3. Splits content by \n\n#  iteratively - each page starts with #
// 4. Writes each page as No.title.md (e.g., 1.payload-documentation.md)

import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const DOCS_DIR = path.join(__dirname, '..', 'docs')
const SOURCE_URL = 'https://payloadcms.com/llms-full.txt'
const OUTPUT_DIR = path.join(DOCS_DIR, 'payload_docs')
const OUTPUT_FILE = path.join(DOCS_DIR, 'llms-full.txt')

// Sanitize filename - replace invalid characters with hyphen
function sanitizeFilename(name) {
  return name
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '')
}

async function downloadFile() {
  console.log(`Downloading ${SOURCE_URL}...`)
  const response = await fetch(SOURCE_URL)
  if (!response.ok) {
    throw new Error(`Failed to download: ${response.statusText}`)
  }
  const content = await response.text()
  fs.writeFileSync(OUTPUT_FILE, content, 'utf-8')
  console.log(`Downloaded to ${OUTPUT_FILE}`)
  return content
}

function splitIntoPages(content) {
  const pages = []
  let remaining = content

  while (remaining.length > 0) {
    remaining = remaining.trim()
    const sepIndex = remaining.search('\n\n\n#[^#\n]+\n\n')

    if (sepIndex === -1) {
      // No more separators - rest is the last page
      pages.push(remaining)
      break
    }

    // Cut content up until (but not including) the separator
    pages.push(remaining.slice(0, sepIndex))
    remaining = remaining.slice(sepIndex)
  }

  return pages
}

function extractTitle(page) {
  // Extract first line starting with #
  const match = page.match(/^#\s+(.+)$/m)
  if (match) {
    return match[1].trim()
  }
  return 'untitled'
}

async function main() {
  try {
    // Download the file
    const content = await downloadFile()

    // Split into pages
    console.log('Splitting into pages...')
    const pages = splitIntoPages(content)
    console.log(`Found ${pages.length} pages`)

    // Ensure output directory exists
    if (!fs.existsSync(OUTPUT_DIR)) {
      fs.mkdirSync(OUTPUT_DIR, { recursive: true })
    }
    // Delete all files under OUTPUT_DIR
    const existingFiles = fs.readdirSync(OUTPUT_DIR)
    for (const file of existingFiles) {
      fs.unlinkSync(path.join(OUTPUT_DIR, file))
    }
    console.log(`Cleaned ${OUTPUT_DIR}`)

    console.log(`Writing pages to ${OUTPUT_DIR}...`)

    // Write each page to a separate file
    for (let i = 0; i < pages.length; i++) {
      const page = pages[i]
      const title = extractTitle(page)
      const filename = `${i + 1}.${sanitizeFilename(title)}.md`
      const filepath = path.join(OUTPUT_DIR, filename)

      fs.writeFileSync(filepath, page, 'utf-8')
      // console.log(`  ${filename}: ${title}`)
    }

    // Delete the downloaded file after splitting
    fs.unlinkSync(OUTPUT_FILE)
    console.log(`Deleted ${OUTPUT_FILE}`)

    console.log('\nDone!')
  } catch (error) {
    console.error('Error:', error.message)
    process.exit(1)
  }
}

main()
