import { sql } from '@payloadcms/db-postgres/drizzle'
import { NextResponse } from 'next/server'

import getCMS from '@/utilities/getCMS'

export const dynamic = 'force-dynamic'

export async function GET() {
  try {
    const payload = await getCMS()
    await payload.db.drizzle.execute(sql`select 1`)
    return NextResponse.json({ status: 'ok' }, { status: 200 })
  } catch (err) {
    return NextResponse.json(
      { status: 'error', error: err instanceof Error ? err.message : 'unknown' },
      { status: 503 },
    )
  }
}
