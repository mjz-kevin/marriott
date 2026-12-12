# Cherry-pick conflict · 2026-11-30T11:40:00+0800

Checked out `feat-ai/GCD-302-Mby-Audio` from `origin/feat-ai/GCD-302-Mby-Audio` @ 89fc04a (DEV: remote_then_cherry).
`git cherry-pick 44a4a2b` conflicted. `git cherry-pick --abort` run. HEAD remains 89fc04a, working tree clean. 86ab0cf not attempted.

Conflicted paths (not applied):
- apps/campaigns/mby-app/src/app/page.tsx
- libs/campaigns/mby-components/src/mby/adapters/mbyTemplateToViewModel.spec.ts
- libs/campaigns/mby-components/src/mby/adapters/mbyTemplateToViewModel.ts
- libs/campaigns/mby-components/src/mby/model/types.ts
- libs/campaigns/mby-components/src/organisms/MbyHeroCarousel/Component.module.scss
- libs/campaigns/mby-components/src/organisms/MbyHeroCarousel/Component.spec.tsx
- libs/campaigns/mby-components/src/organisms/MbyHeroCarousel/Component.tsx

Overlap: remote 89fc04a already adds carousel CTA via CtaButton / h5-bridge; local 44a4a2b is the prior AC2 Hero-image-navigable implementation on 50e7658.
