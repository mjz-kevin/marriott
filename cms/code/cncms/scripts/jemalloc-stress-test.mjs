/**
 * jemalloc-stress-test.mjs
 *
 * Simulates what Payload CMS does when processing media uploads: for each
 * "upload" it generates 6 resized variants matching the imageSizes config in
 * src/collections/Media/index.ts. This is the exact workload that causes
 * memory fragmentation with glibc malloc.
 *
 * Usage (inside the Docker container):
 *   # With jemalloc (default — LD_PRELOAD set in Dockerfile):
 *   node scripts/tmp/jemalloc-stress-test.mjs
 *
 *   # Without jemalloc (override LD_PRELOAD to compare):
 *   LD_PRELOAD= node scripts/tmp/jemalloc-stress-test.mjs
 *
 * The script prints RSS at each upload cycle and a summary at the end.
 * Stable RSS = jemalloc working. Monotonically rising RSS = fragmentation.
 */

import sharp from 'sharp'

// Mirror the exact imageSizes from src/collections/Media/index.ts
const IMAGE_SIZES = [
  { name: 'thumbnail', width: 300, height: undefined },
  { name: 'Wide Horizontal', width: 4000, height: 2250 },
  { name: 'Wide Vertical', width: 2250, height: 4000 },
  { name: 'Classic Horizontal', width: 4000, height: 2667 },
  { name: 'Classic Vertical', width: 2667, height: 4000 },
  { name: 'Square', width: 4000, height: 4000 },
]

// Simulate a realistic high-res camera upload (5472×3648 ≈ 20MP, common DSLR)
const SOURCE_WIDTH = 5472
const SOURCE_HEIGHT = 3648
const CHANNELS = 3

// Number of "uploads" to simulate — each generates all 6 variants
const TOTAL_UPLOADS = parseInt(process.env.UPLOADS || '50', 10)

// Interval between progress logs
const LOG_EVERY = 5

function getRSS() {
  return process.memoryUsage().rss / 1024 / 1024
}

function formatMB(mb) {
  return mb.toFixed(1) + ' MB'
}

/**
 * Generate a random source image buffer (raw pixel data).
 * Each call creates a fresh buffer to simulate distinct uploads — mimics the
 * real pattern where buffers are allocated, processed, then GC'd.
 */
function generateSourceImage() {
  const size = SOURCE_WIDTH * SOURCE_HEIGHT * CHANNELS
  const buf = Buffer.allocUnsafe(size)
  // Fill with pseudo-random data (fast, non-compressible — realistic for photos)
  for (let i = 0; i < size; i += 4096) {
    buf[i] = Math.random() * 255
  }
  return buf
}

/**
 * Process one "upload": decode source → generate all 6 resized variants as JPEG.
 * This mirrors Payload's sharp pipeline per upload.
 */
async function processUpload() {
  const source = generateSourceImage()

  const results = await Promise.all(
    IMAGE_SIZES.map(async (sizeConfig) => {
      const pipeline = sharp(source, {
        raw: { width: SOURCE_WIDTH, height: SOURCE_HEIGHT, channels: CHANNELS },
      })

      // Payload uses 'cover' fit with focal-point cropping
      const resizeOpts = { width: sizeConfig.width, fit: 'cover' }
      if (sizeConfig.height) {
        resizeOpts.height = sizeConfig.height
      }

      const output = await pipeline.resize(resizeOpts).jpeg({ quality: 80 }).toBuffer()

      return { name: sizeConfig.name, bytes: output.length }
    }),
  )

  return results
}

async function main() {
  console.log('=== Jemalloc Stress Test (Media Upload Simulation) ===')
  console.log(
    `Source image: ${SOURCE_WIDTH}×${SOURCE_HEIGHT} (${CHANNELS}ch, ~${((SOURCE_WIDTH * SOURCE_HEIGHT * CHANNELS) / 1024 / 1024).toFixed(1)} MB raw)`,
  )
  console.log(`Image sizes: ${IMAGE_SIZES.length} variants per upload`)
  console.log(`Total uploads to simulate: ${TOTAL_UPLOADS}`)
  console.log(`Sharp concurrency: ${sharp.concurrency()}`)
  console.log(`LD_PRELOAD: ${process.env.LD_PRELOAD || '(not set)'}`)
  console.log('')

  const rssStart = getRSS()
  console.log(`[start] RSS: ${formatMB(rssStart)}`)
  console.log('')

  const rssHistory = [rssStart]
  const startTime = Date.now()

  for (let i = 1; i <= TOTAL_UPLOADS; i++) {
    await processUpload(i)

    const currentRSS = getRSS()
    rssHistory.push(currentRSS)

    if (i % LOG_EVERY === 0 || i === TOTAL_UPLOADS) {
      const elapsed = ((Date.now() - startTime) / 1000).toFixed(1)
      console.log(
        `[upload ${String(i).padStart(3)}/${TOTAL_UPLOADS}] RSS: ${formatMB(currentRSS)} | Δ from start: ${formatMB(currentRSS - rssStart)} | elapsed: ${elapsed}s`,
      )
    }
  }

  // Force GC if available (run with --expose-gc to enable)
  if (global.gc) {
    global.gc()
    await new Promise((r) => setTimeout(r, 1000))
    console.log(`\n[after GC] RSS: ${formatMB(getRSS())}`)
  }

  // Summary
  const rssEnd = getRSS()
  const rssMax = Math.max(...rssHistory)
  const rssMin = Math.min(...rssHistory)
  const totalTime = ((Date.now() - startTime) / 1000).toFixed(1)

  console.log('\n=== Summary ===')
  console.log(`Total time:    ${totalTime}s`)
  console.log(`Uploads/sec:   ${(TOTAL_UPLOADS / totalTime).toFixed(2)}`)
  console.log(`RSS start:     ${formatMB(rssStart)}`)
  console.log(`RSS end:       ${formatMB(rssEnd)}`)
  console.log(`RSS peak:      ${formatMB(rssMax)}`)
  console.log(`RSS min:       ${formatMB(rssMin)}`)
  console.log(
    `RSS growth:    ${formatMB(rssEnd - rssStart)} (${((rssEnd / rssStart - 1) * 100).toFixed(1)}%)`,
  )
  console.log('')

  if (rssEnd - rssStart > rssStart * 0.5) {
    console.log('⚠️  RSS grew >50% — likely memory fragmentation (glibc malloc).')
    console.log('   Try running with: LD_PRELOAD=/usr/local/lib/libjemalloc.so.2')
  } else {
    console.log('✅ RSS stayed stable — memory allocator is handling fragmentation well.')
  }
}

main().catch((err) => {
  console.error('Fatal error:', err)
  process.exit(1)
})
