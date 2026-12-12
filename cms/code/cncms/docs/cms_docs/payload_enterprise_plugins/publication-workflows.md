# Publication Workflows Plugin (v1.2.1)

The purpose of this plugin is to add control to manage the release of content and builds directly on top of Payload's versioning and drafts open-source functionality. This plugin allows your Payload project to configure access control for the steps that are required to publishing of content. It also generates notifications to alert users when content is ready for review or ready to publish.

To configure the plugin, you will need to add the plugin to your project and configure the plugin settings. The available settings allow you to define the steps that are required to publish content.

Each collection and global you configure can have as many steps as are needed.

## Installation

To install the plugin, use npm, pnpm, or yarn to add the package to your Payload project:

```shell
npm install @payloadcms/plugin-publication-workflows
# OR
pnpm install @payloadcms/plugin-publication-workflows
# OR
yarn add @payloadcms/plugin-publication-workflows
```

In order to be able to access the package, you will need an `NPM_TOKEN` issued by the Payload team.

This token then needs to be added to your `.npmrc` file in the root of your project.

```shell
//registry.npmjs.org/:_authToken=${NPM_TOKEN}
```

## Configuration

First, make sure your `Users` collection has a `roles` field with `editor` and `admin` options:

```ts
const Users: CollectionConfig = {
  slug: 'users',
  // other config
  fields: [
    {
      name: 'roles',
      type: 'select',
      hasMany: true,
      defaultValue: ['editor'],
      options: ['editor', 'admin'],
    },
  ],
}
```

Then, in your `payload.config` file import the plugin and add it to the `plugins` array:

```ts
import { publicationWorkflowsPlugin } from '@payloadcms/plugin-publication-workflows'
import { reviewWorkflow } from './workflows'
// other imports

export default buildConfig({
  // other config
  collections: {
    // sample pages collection:
    {
      slug: 'pages',
      access: {
        create: changeDraftsOnly,
        update: changeDraftsOnly,
        read: {
          if (req.user) return true
          return {
            _status: {
              equals: 'published',
            },
          }
        },
        delete: {
          return isAdmin(req.user)
        },
        versions: {
          drafts: true,
        },
        fields: [
          /* Fields */
        ],
      },
    },
  },
  plugins: [
    publicationWorkflowsPlugin({
      collections: {
        // add each slug of the collection you want to add publication workflow to
        pages: reviewWorkflow,
        posts: reviewWorkflow,
      },
    }),
    // other plugins
  ],
})
```

Now, inside the collection with publications workflows you will see in the right sidebar an assembly line with the workflow steps:

![img-0.jpeg](img-0.jpeg)

Users with the `admin` role will see a new review collection in their dashboard where they can approve documents under review or request feedback.

![img-1.jpeg](img-1.jpeg)

This is an example of a `reviewWorkflow` configuration consisting of three steps: `businessReview`, `accuracyReview`, and `finalReview`. Each step is a `ReviewWorkflowStep` object that requires a `name` and `label`. The `reviewCollection` object is the collection that will be used to store the review data. The `access` object is used to control who can read the review data. The `access` object can be a function that returns a boolean or an object that is used to filter the data. As few or as many of these steps can be defined for your particular use.

```ts
import { Access } from 'payload'
import { ReviewWorkflowStep } from '@payloadcms/plugin-publication-workflows'

const access: Access = ({ req: { user } }) => {
  if (!user?.roles?.includes('admin')) return false
  return {
    status: {
      not_equals: 'awaitingRequest',
    },
  }
}

export const reviewWorkflow = {
  steps: [
    new ReviewWorkflowStep({
      name: 'businessReview',
      label: 'Business Review',
      reviewCollection: {
        access: {
          read: access,
        },
      },
    }),
    new ReviewWorkflowStep({
      name: 'accuracyReview',
      label: 'Accuracy Review',
      reviewCollection: {
        access: {
          read: access,
        },
      },
    }),
    new ReviewWorkflowStep({
      name: 'finalReview',
      label: 'Final Review',
      reviewCollection: {
        access: {
          read: access,
        },
      },
    }),
  ],
}
```

## Additional access control functions

You can extend the access control for who can publish content as is required in your own project. The following examples serve as a reference:

```ts
// changeDraftsOnly.ts
import { Access } from 'payload/config'
import { isEditor } from './isEditor'
import { isAdmin } from './isAdmin'
import { workflowIsReady } from './workflowIsReady'

export const changeDraftsOnly: Access = async ({ req, data, id }) => {
  if (!req.user) return false
  if (isAdmin(req.user)) return true
  if (isEditor(req.user) && data?._status === 'published') {
    if (id) {
      const hasCompletedWorkflow = await workflowIsReady({ payload: req.payload, id })
      if (hasCompletedWorkflow) return true
    }
    return false
  }
  return true
}
```

```ts
// workflowIsReady.ts
import { Payload } from 'payload'

type Args = {
  id: string | number
  payload: Payload
}

export const workflowIsReady = async ({ payload, id }: Args): Promise<boolean> => {
  const workflowQuery = await payload.find({
    collection: 'workflows',
    depth: 0,
    limit: 1,
    where: {
      'doc.value': {
        equals: id,
      },
    },
  })
  const workflow = workflowQuery.docs[0]
  if (workflow) {
    if (Array.isArray(workflow.steps)) {
      if (workflow.steps[workflow.steps.length - 1].complete) {
        return true
      }
    }
  }
  return false
}
```

## Questions

Please contact Payload with any questions about using this plugin.
