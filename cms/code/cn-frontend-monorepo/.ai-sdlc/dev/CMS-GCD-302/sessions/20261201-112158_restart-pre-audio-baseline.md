# GCD-302 restart · DEV instruction (verbatim intent)

User confirmed: 重新开发 GCD-302（MBY Audio H5）：以「尚未合入 Audio」的 commit 为基线，新拉分支（不复用现有 feat-ai/GCD-302-Mby-Audio）。

- Baseline locked: 3894b99d608f594621be7f3593a931b14919ee79 (`fix: add missing tsconfig ref`, parent of `6559d4d feat: mby audio page draft`)
- Existing local `feat-ai/GCD-302-Mby-Audio` @ 89fc04a archived as `feat-ai/GCD-302-Mby-Audio-prev` (not deleted, not force-pushed)
- New working branch: `feat-ai/GCD-302-Mby-Audio` created from the locked SHA
- Remote `origin/feat-ai/GCD-302-Mby-Audio` left untouched; no push this step
- Clarification C1–C6 remain released; implementation is Story-AC-driven from this older tree (no audio components yet)
