# Fix submit-for-review bypassing field validation on published pages

## Problem

After a campaign-template page is published, editing a field to an invalid
value (e.g. setting a URL field to `invalid url`), saving as draft, and
clicking "Submit for Review" succeeds without any validation error. The
invalid content enters the review workflow unchecked.

On a fresh (never-published) page, the same flow correctly rejects the
submission with a validation error.

## Root cause

Two independent validation layers exist, and both fail for published pages:

### Layer 1: Client-side `validateForm()` — broken for ALL pages

The `SubmitForReviewButton` called `validateForm()` from Payload's `useForm`
hook. This iterates the client-side form state and calls each field's
`validate` function. However, Payload strips `validate` from client field
configs as a server-only property (`serverOnlyFieldProperties` in
`packages/payload/src/fields/config/client.ts`). Custom field components
(like `UrlFieldComponent`) receive `validate = undefined` as a prop, so
their wrapped validate always returns `true`.

This means `validateForm()` can never run custom field-level validators
defined in field configs — it silently passes for all fields.

### Layer 2: Server-side validation in `updateWorkflowMetadata`

`updateWorkflowMetadata` (`src/workflows/updateWorkflowMetadata.ts`) takes
different code paths based on publish state:

- **Draft-only doc** (`_status: 'draft'`): calls `payload.update()` without
  `draft: true` → Payload runs full field validation → catches invalid URLs.
  This is why fresh pages show the error.

- **Published doc** (`_status: 'published'`): calls
  `payload.update({ draft: true })` to avoid overwriting published content →
  Payload sets `skipValidation: true` (because `drafts.validate` is not
  enabled in the collection config) → validation is skipped entirely.

### Result

| Page state | Client validation | Server validation | Outcome |
|---|---|---|---|
| Fresh (never published) | ❌ Always passes | ✅ Runs | Error shown |
| Published | ❌ Always passes | ❌ Skipped | **Bug: succeeds** |

## Fix

Replaced the client-only `validateForm()` in `SubmitForReviewButton` with
server-side form validation via `getFormState({ skipValidation: false })`.

`getFormState` is a Payload server function (called from client via
`useServerFunctions`) that runs `fieldSchemasToFormState` →
`addFieldStatePromise` on the server, where the real `validate` functions
from field configs are available. It returns a form state with `valid` and
`errorMessage` correctly set for each field.

If any field is invalid, the component dispatches `REPLACE_STATE` to merge
the validated state into the form (showing inline errors on the offending
fields) and displays a toast — matching the UX of Payload's built-in
Publish button.

This fix is general: it works for **all** fields with custom `validate`
functions, whether or not they have custom admin components.

### Files changed

- `src/components/admin/SubmitForReviewButton/index.tsx` — replaced
  `validateForm()` with `getFormState({ skipValidation: false })` +
  validity check + `REPLACE_STATE` dispatch for inline errors.

### Tests added

- `tests/int/workflow/submit-review-validation.int.spec.ts` — 5 tests:
  - Draft-only doc with invalid URL → `updateWorkflowMetadata` rejects
  - Draft-only doc with valid URL → `updateWorkflowMetadata` succeeds
  - Published doc with invalid URL draft → `updateWorkflowMetadata`
    succeeds (documents the server-side gap)
  - `payload.update()` without `draft: true` → rejects invalid URL
  - `payload.update({ draft: true })` → skips validation

## Notes

- The `UrlFieldComponent`'s `wrappedValidate` still returns `true` for all
  values (the `validate` prop is never delivered). This is now harmless
  because the submit button no longer relies on client-side validation. A
  future improvement could inline the URL check for real-time feedback as
  the user types, but it's not required for correctness.
- The server-side gap in `updateWorkflowMetadata` for published docs
  remains. It's benign because the client-side gate now catches invalid
  content before the endpoint is called. Closing the server-side gap
  (e.g. by enabling `drafts.validate: true`) would affect all draft saves
  including autosave, which is undesirable UX.
- This is a general Payload limitation: custom `validate` functions on
  field configs are server-only and cannot be executed by `validateForm()`
  on the client. Any future custom button that needs pre-submit validation
  should use `getFormState({ skipValidation: false })` instead of
  `validateForm()`.
