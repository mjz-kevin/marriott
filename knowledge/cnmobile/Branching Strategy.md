# Branching Strategy

This article introduces the team's **Git Flow-based Branching Strategy**.

# About Git Flow

## Git Flow Common Branch Explanation

| **Branch Name** | **Description** |
| --- | --- |
| main | Can only accept merges from other branches and cannot be modified directly. |
| release-1.2.0 | Created from the **dev** branch. After the release is completed, it is merged into the **dev** and **main** branches, and a tag of version number is created on **main**.Will created after code cut off. |
| dev | Contains all code intended for the next release. This branch primarily merges changes from other branches. |
| CNAPP-0000-Xxx-Xxx | Feature Branch Created from the **dev** branch or **epic** branch for developing new features. Once development is complete, it is merged back into the **dev** branch.And will delete immediately |
| epic/CNAPP-0000-Xxx-Xxx | **epic** Branch Created from the **dev** branch for developing new features that may cross over more than one sprint. |
| hotfix/CNAPP-0000-Xxx-Xxx | Created from the **main** branch to fix a live bug. Once the fix is complete, it is merged into both the **dev** and **main** branches, and a tag of version number is created on is created on **main**. |

## Introduction to Branches in Git Flow

The core of Git Flow revolves around branches. By performing different operations (including but not limited to creating, merging, rebasing, etc.) on branches at various stages of a project, it enables a complete and highly efficient workflow.

The Git Flow model defines two categories of branches: **main branches** and **supporting branches**.

- **Main branches** include **main** and **dev**, which organize activities related to software development and deployment.
- **Supporting branches** include **feature**, **release**, and **hotfix**, which are used for specific development tasks.

Unlike main branches, these supporting branches always have a limited lifespan, as they are eventually removed.

### main Branch

**main branch** store the most stable official releases, and the code on this branche should always be production-ready. When a version is fully developed and produces a new stable, releasable codebase, the **main** **branch** must be updated accordingly. Each update should also be tagged with the corresponding version number on the main branches.

**Direct commits to the main branch are prohibited**—only merges from other branches are allowed. In principle, the code on the main branches must come from pre-release branches that have undergone multiple rounds of testing and have been running stably in production for some time.

The **main branch** exclusively stores the source code of historical **release versions**. In other words, it holds publicly released versions, ensuring that any code retrieved from this branch is a stable, officially published version. Each version is marked with a **tag**

### **dev Branch**

The **dev branch** serves as the main development branch, with its code always reflecting the new features to be delivered in the next release. When the **dev** branch reaches a stable state and is ready for release, a **release branch** should be created from this point.

The **dev branch** accepts merges from supporting branches, most commonly **feature branches**. When developing a new feature, a new feature branch is created and then merged back into the **dev** branch after completion. It's important to note that any branch merged into **dev** must be feature-complete and must not disrupt the normal operation of the **dev** branch.

### feature Branch

The **feature branch** is typically named in the format **CNAPP-0000**, and is used to develop new features or specifications for upcoming or future releases.

A feature branch can created from the **dev branch** and **epic branch**. After development is completed, it will either be merged back into the **dev** branch or discarded entirely if the new feature proves unsatisfactory.

Each feature must be developed in its own dedicated branch, which is always branched from the **dev branch**. Feature branches never interact directly with the **main branch**.

### epic Branch


The** epic** Branch Created from the **dev** branch for developing new features that may cross over more than one sprint. Developers can create several **feature branch **from a **epic** branch and merge back into **epic** branch if the feature is done.

### release Branch

The **release branch** is typically named in the format **release-1.2.0**. This branch is specifically created for testing and preparing a new release version, allowing minor bug fixes and the preparation of release metadata (such as version numbers). By establishing a **release branch**, the **dev branch** remains free to accept merges of new **feature branches** for the next development cycle.

The creation of a **release branch** triggers the CI/CD pipeline to generate a **Release Candidate (RC)**test build. This build is then handed over to QA engineers for regression testing, and developers can fix bugs from this build.

Key rules for **release branch**:

- Must be created from the **dev branch** only.
- Must be merged back into both **dev** and **main** branches.
- It is **deleted** after the official release.

This branch is dedicated exclusively to release-related activities, such as:

- Packaging builds for QA regression testing.
- Fixing bugs identified during testing.
- **No new features** are ever added to this branch.

Once all release tasks are completed, the **release branch** is merged into **dev** (to synchronize changes) and **main** (to finalize the release version).

After that we can trigger the release pipeline to final build the production build to each store.

The release pipeline should use **master** to build the production build.  

**Advantage of a dedicated release branch**:  
It enables parallel workflows—release preparation can proceed uninterrupted while development continues on the **dev branch** for the next version. This ensures smooth iteration cycles without blocking progress.

### hotfix Branch

The **hotfix branch** is typically named in the format **hotfix/1.2.1** (where the suffix represents the patched version number). It is created when critical bugs are discovered in the production code that require immediate fixes. This branch is created from **main branch** only. hotfix branch act as a release branch it drives a hotfix release, but most of the time we don't need to do a fully regression test on it. The change on this branch should not too much, it only focus on the P0 bug and we need to use the simplest and safest way to modify it immediately. There's no need another release branch to do a fully release proccess.

**Key characteristics of hotfix branches**:

- **Isolation**: Enables emergency fixes without disrupting ongoing development on the **dev branch**, allowing feature development and bug resolution to proceed in parallel.
- **Source**: Must be created from the **main branch**.
- **Destination**: After testing, merges back into both **main** and **dev**.

**Why hotfixes bypass develop?**  
Post-release bugs shouldn’t be fixed directly on **dev** because:

1. **dev** contains untested features that may introduce instability.
2. Users may not need or want the unreleased features in **dev**.
3. **dev** isn’t release-ready, while clients demand urgent bug patches.

**Workflow example**:

1. A critical bug is found in production version **1.2.0**.
2. Create **hotfix/1.2.1** on **main**.
3. Fix the bug, test, then merge to **main** and tag as **1.2.1**.
4. Merge the hotfix into **dev** to propagate the fix to future releases.

**Outcome**:

- Production receives a timely patch (**1.2.1**).
- **dev** inherits the fix without waiting for the next release cycle.
- Feature development continues uninterrupted.

This approach balances stability with agility, ensuring rapid response to production issues while maintaining development momentum.

# GitFlow Workflow

# GitFlow Simulation

The following example demonstrates how the Gitflow workflow can be used to manage a product release. Assume you have already created a central repository and have both the **release** and **dev** in place.

## Jimmy and Billy start developing a new feature

Our story begins with Jimmy and Billy each starting to develop new features. They both create their own **feature** branches. Note that when creating their branches, they must not choose **main** as the parent branch but instead select **dev**.

## Jimmy finishes his feature development

After committing code several times, Jimmy feels that his feature is complete. At this point, he can create a **Pull Request (PR)**. After clearly describing the current feature in the PR, he can send it to other engineers for review . Once the review is approved, the PR will be merged into the **dev** branch, and the **feature** branch will be automatically deleted.

## Billy begins preparing a release

While Jimmy is still busy developing his feature, Billy can begin preparing the official release for this sprint. Similar to feature development, he creates a new branch specifically for release preparation(release/1.2.0). At this stage, the initial version number for the release is also determined.

This branch is dedicated to pre-release tasks, including regression testing, and any other necessary preparations. It resembles a **feature** branch but is tailored specifically for product releases.

Once Billy creates this branch and pushes it to **main**, the feature set for this release is locked in. Any features still under development will have to wait for the next release cycle.

## Billy completes the release


Once everything is ready, Billy will merge the release branch into both the **main** and **dev**, then delete the release branch.

**master** branch will trigger a production build to each store.

## Users Found a bug in live

After a release is completed, Billy returns to working with Jimmy on other features. But after a few days, a user reports a critical bug in the current version. To fix this, Billy (or Jimmy) creates a **hotfix** branch based on **main**. They fix the bug in this branch, then after testing and PR review, merge the changes into **main**.

Just like with the **release** branch, it’s crucial to also merge the hotfix changes into **dev**! This ensures the fix is included in future development. Finally, they can safely delete the **hotfix** branch.

# Recommended GUI Tools

Although most Git commands can be easily executed in the local terminal, using a GUI tool provides a more convenient and intuitive way to observe branch status.

↓ Below is a recommended GUI tool for Mac: Sourcetree

https://www.sourcetreeapp.com/
