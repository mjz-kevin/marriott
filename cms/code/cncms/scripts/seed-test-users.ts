/**
 * Seed default test users for local preview.
 *
 * Creates one user per RBAC role (admin, editor, reviewer, publisher, viewer)
 * with stable email + password credentials so you can switch perspectives
 * in the browser without re-copying them every preview.
 *
 * Idempotent — re-running updates passwords/roles in place; it never deletes.
 *
 * Usage:
 *   pnpm payload run scripts/seed-test-users.ts
 *
 * Run against the active database. Apply pending migrations first if the DB
 * is fresh:
 *   pnpm payload migrate
 */
import configPromise from '@payload-config'
import { getPayload } from 'payload'

const PASSWORD = 'cncms_dev_password'

type TestUser = {
  email: string
  eid: string
  firstName: string
  lastName: string
  isAdmin: boolean
  roleSlugs: string[]
}

const TEST_USERS: TestUser[] = [
  {
    email: 'test_admin@cncms.local',
    eid: 'test_admin',
    firstName: 'Test',
    lastName: 'Admin',
    isAdmin: true,
    roleSlugs: [],
  },
  {
    email: 'test_editor@cncms.local',
    eid: 'test_editor',
    firstName: 'Test',
    lastName: 'Editor',
    isAdmin: false,
    roleSlugs: ['editor'],
  },
  {
    email: 'test_reviewer@cncms.local',
    eid: 'test_reviewer',
    firstName: 'Test',
    lastName: 'Reviewer',
    isAdmin: false,
    roleSlugs: ['reviewer'],
  },
  {
    email: 'test_publisher@cncms.local',
    eid: 'test_publisher',
    firstName: 'Test',
    lastName: 'Publisher',
    isAdmin: false,
    roleSlugs: ['publisher'],
  },
  {
    email: 'test_viewer@cncms.local',
    eid: 'test_viewer',
    firstName: 'Test',
    lastName: 'Viewer',
    isAdmin: false,
    roleSlugs: ['viewer'],
  },
  {
    // Holds every content role at once so you can switch the active role in the UI.
    email: 'test_editor_manager@cncms.local',
    eid: 'test_editor_manager',
    firstName: 'Test',
    lastName: 'Editor Manager',
    isAdmin: false,
    roleSlugs: ['editor', 'reviewer', 'publisher', 'viewer'],
  },
]

const payload = await getPayload({ config: configPromise })

const allSlugs = Array.from(new Set(TEST_USERS.flatMap((u) => u.roleSlugs)))
const roleDocs = await payload.find({
  collection: 'rbac-roles',
  where: { slug: { in: allSlugs } },
  limit: allSlugs.length,
  depth: 0,
  overrideAccess: true,
})
const roleIdBySlug = new Map<string, number>()
for (const doc of roleDocs.docs) {
  roleIdBySlug.set(doc.slug, doc.id)
}
const missing = allSlugs.filter((s) => !roleIdBySlug.has(s))
if (missing.length > 0) {
  throw new Error(
    `Missing RBAC roles: ${missing.join(', ')}. Run \`pnpm payload migrate\` to seed default roles, then retry.`,
  )
}

for (const u of TEST_USERS) {
  const roles = u.roleSlugs.map((s) => roleIdBySlug.get(s)!)
  const existing = await payload.find({
    collection: 'users',
    where: { email: { equals: u.email } },
    limit: 1,
    depth: 0,
    overrideAccess: true,
  })

  if (existing.docs.length > 0) {
    const id = existing.docs[0].id
    await payload.update({
      collection: 'users',
      id,
      data: {
        password: PASSWORD,
        roles,
        isAdmin: u.isAdmin,
        eid: u.eid,
        firstName: u.firstName,
        lastName: u.lastName,
      },
      overrideAccess: true,
    })
    process.stderr.write(`[seed] updated ${u.email}\n`)
  } else {
    await payload.create({
      collection: 'users',
      data: {
        email: u.email,
        password: PASSWORD,
        roles,
        isAdmin: u.isAdmin,
        eid: u.eid,
        firstName: u.firstName,
        lastName: u.lastName,
      },
      overrideAccess: true,
    })
    process.stderr.write(`[seed] created ${u.email}\n`)
  }
}

process.stdout.write('\n')
process.stdout.write('Test users ready. Credentials:\n')
process.stdout.write('\n')
process.stdout.write('  Email                          Password              Role\n')
process.stdout.write('  ─────────────────────────────  ────────────────────  ────────────────\n')
for (const u of TEST_USERS) {
  const role = u.isAdmin ? 'Admin (isAdmin)' : u.roleSlugs.join(', ')
  process.stdout.write(`  ${u.email.padEnd(30)} ${PASSWORD.padEnd(21)} ${role}\n`)
}
process.stdout.write('\n')

process.exit(0)
