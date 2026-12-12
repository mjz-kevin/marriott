# Update dev main domain to dxp-dev.marriott.com.cn

## Problem

The dev env still used the temporary domain `dxp-dev.mar.riott.com.cn` as its
main domain. The production dev domain `dxp-dev.marriott.com.cn` is now live and
should be the primary.

## Solution

In `env/dev/.../cnexp-cncms-dev/cncms.yaml`:

- `NEXT_PUBLIC_SERVER_URL`: `https://dxp-dev.mar.riott.com.cn` →
  `https://dxp-dev.marriott.com.cn`.
- `CORS_ALLOWED_HOSTS`: kept the temporary domain alongside the new one during
  cutover — `https://dxp-dev.marriott.com.cn,https://dxp-dev.mar.riott.com.cn,https://studio.apollographql.com`.

## Notes

- Now matches the other envs, which use `https://dxp-<env>.marriott.com.cn`.
- Remove the temporary domain from CORS once the cutover is complete.
