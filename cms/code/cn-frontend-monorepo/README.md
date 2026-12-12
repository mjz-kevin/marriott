# CN Frontend MonoRepo

## Dependencies

```sh
pnpm install
```

## Run tasks

To build the didi campaign page app:

```sh
npx nx build:didi
```

To run the didi campaign page app as dev mode:

```sh
cp .env.exmaple .env # update the env vars
npx nx dev:didi
```

The didi campaing page now is protected with auth layer,
Use the following url for test, providing any code and specify the tier for easy test before we integrate with upstream backend member apis.

`http://localhost:3000/api/auth/callback/didi?code=xxx&tier=gold`

To run any task with Nx use:

```sh
npx nx <target> <project-name>
```

These targets are either [inferred automatically](https://nx.dev/concepts/inferred-tasks?utm_source=nx_project&utm_medium=readme&utm_campaign=nx_projects) or defined in the `project.json` or `package.json` files.

## CMS mock data json file

Run this to create or update `apps/campaigns/didi-partnership-app/public/config/cms-page.mock.json`

```sh
pnpm generate:didi-cms-page-mock
```

# UI

[didi figma](https://www.figma.com/design/ZQp2l5VoHPhkFX1IIZNmIR/D-Working-File?node-id=76-3537&t=XHrqmUXYFGk1UCZH-0)
