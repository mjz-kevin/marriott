# Audit Logs Plugin (v2.0.1)

A plugin for Payload to track all changes made to collections and global documents. The audit logs are written to a new collection which can be customized through the plugin configuration options.

## Setup

This plugin can be installed by adding it to a Payload configuration's `plugins` array as follows:

```ts
import { buildConfig } from 'payload'
import { auditLogs } from '@payloadcms/plugin-audit-logs'

export default buildConfig({
  // etc...
  plugins: [
    auditLogs(
      // optional - you may pass an object to configure the plugin options
      {
        // The options can be specified here
      },
    ),
  ],
  // etc...
})
```

## Options

This plugin is configurable to be selective of what should and should not be logged.

| Option | Description |
| --- | --- |
| `enabled` | `true` by default, set to `false` to disable the plugin |
| `readAccess` | The `access.read` function to limit the users allowed to view the audit log collection. By default, any logged in user is only allowed to read logs of their own changes. Read more: Collection Access-Control |
| `group` | A text label for the `admin.group` property on the audit log collection. Read more: Collection Admin Options |
| `collections` | An array of collection slug strings to enable logging for; by default all collection document changes will be captured |
| `globals` | An array of global slug strings to enable logging for; by default all global document changes will be captured |
| `overrideCollection` | Takes a function that accepts the default `audit-logs` collection argument and returns the collection with any additional changes needed |

## Omitting certain fields

In some cases you might not wish to include sensitive data in a logging collection, such as fields you are encrypting.

## Audit Logs Collection

The `audit-logs` collection will have the following fields by default:

| Field | Description |
| --- | --- |
| `createdAt` | The date and time of the change |
| `user` | A relationship field for the user having made the change |
| `operation` | The request type that was made; can be `'create'`, `'update'`, `'delete'`, or `'login'` |
| `entity` | A text field having the slug of the collection, or for globals it will always be `globals` |
| `documentID` | A text field having either a collection's document id, or in the case of globals the slug |
| `data` | A JSON field containing the value of the collection or global object |
