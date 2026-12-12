# Auto-Connect pgAdmin to Local Postgres in Dev Compose

## Summary

Pre-wired the dev `pgadmin` service in `docker-compose.yml` so it auto-registers
the local Postgres server, auto-authenticates via a pgpass file, and auto-shows
`cncms_db` in the Object Explorer — no manual setup on first boot.

## Problems and Solutions

1. **No server registered by default.** Added a `pgadmin_servers` Compose
   config mounted at `/pgadmin4/servers.json`. Uses inline `content:` with
   Compose env interpolation so values track `POSTGRES_*` vars.

2. **Password prompt on every connect.** Added a `pgadmin_pgpass` Compose
   config mounted at `/pgadmin4/pgpass` with `uid: '5050'`, `gid: '5050'`,
   `mode: 0600` — required so the `pgadmin` user inside the container can
   read it (default config mounts are root-owned and libpq rejects the
   passfile).

3. **pgAdmin silently ignored the passfile.** In server mode,
   `get_complete_file_path` sandboxes `PassFile` paths inside the user's
   storage dir — a bare absolute path fails resolution and falls back to
   prompting. Declared a `SHARED_STORAGE` entry named `passfiles` pointing
   at `/pgadmin4` and prefixed `PassFile` as `passfiles:/pgpass`, which
   routes through the shared-storage resolver and accepts the absolute
   path.

4. **`cncms_db` missing from Object Explorer.** The image's
   `POSTGRES_DB=cncms_db` env var creates the database during `initdb`, so
   it gets OID 13332 — below Postgres's `FirstNormalObjectId` (16384).
   pgAdmin classifies anything under that as a system object and hides it
   unless two separate toggles are on. Added a `pgadmin_preferences`
   config mounted at `/pgadmin4/preferences.json` (auto-applied by the
   dpage entrypoint via `setup.py set-prefs` on boot) setting both
   `browser:display:show_system_objects` and
   `browser:display:show_user_defined_templates` to `true`.

## Notes

- `DBRestriction` in `servers.json` was tried as a workaround for #4, but
  pgAdmin's `skip_db` filter runs after the SQL returns and re-applies the
  OID-based system-object check in Python. The preferences fix is the
  correct lever; DBRestriction was removed.
- Configs only import on first boot of a fresh `pgadmin_data` volume.
  After editing `servers.json` or `preferences.json`, run
  `docker compose down && docker volume rm cncms_pgadmin_data && docker compose up -d pgadmin`.
- Switched base image from `ghcr.io/anthochamp/pgadmin4:latest` to
  `dpage/pgadmin4:latest` because the preferences-file auto-apply in
  `/entrypoint.sh` is a dpage-specific feature.
