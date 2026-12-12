# OAuth2 Plugin (v4.11.4)

A plugin for Payload CMS to easily add any OAuth 2.0 authentication strategy to extend all Payload auth-related mechanisms straight to your OAuth 2.0 provider automatically.

## Requirements

- At least `payload@3.0.0` or later

## Installation

```bash
yarn add @payloadcms/plugin-oauth2
# OR
npm install @payloadcms/plugin-oauth2
# OR
pnpm add @payloadcms/plugin-oauth2
```

## Basic Usage

In the `plugins` array of your Payload config, call the plugin with options:

```ts
import { buildConfig } from 'payload'
import { Users } from './collections/Users'
import { oAuth2Plugin } from '@payloadcms/plugin-oauth2'

export default buildConfig({
  serverURL: 'http://localhost:3000', // optional
  plugins: [
    oAuth2Plugin({
      disabled: false, // optional - when set to true the plugin will not mount endpoints and UI components
      strategyName: 'my-oauth', // optional - defaults to 'oauth'
      redirectServerURL: 'https://my-payload-admin.com', // optional, but required if your config doesn't have 'serverURL' set
      collections: [
        {
          slug: 'users', // required
          identityMetadata: process.env.PAYLOAD_OAUTH_IDENTITY_METADATA, // required
          clientID: process.env.PAYLOAD_OAUTH_CLIENT_ID, // required
          clientSecret: process.env.PAYLOAD_OAUTH_CLIENT_SECRET, // optional, depending on configuration
        },
      ],
    }),
  ],
  // The rest of your config goes here
})
```

## Features

### Payload-wide OAuth 2.0 authentication via token in HTTP-only cookie

Behind the scenes, our own Passport strategy is used to automatically identify users with an Access Token contained within an HTTP-only cookie. Users can authenticate across all of Payload's admin and API using this pattern.

### Login Button

A "Login" button is automatically injected into the Payload Admin UI, which, when clicked, sends the user to your OAuth 2.0 provider to authenticate. Once the user authenticates, the user is redirected back to Payload, which then sets an HTTP-only cookie containing the authenticated user's `access_token` as well as a `refresh_token`. You can customize this login button by providing your own, which accepts a url to link to as a prop and the disabled state of the plugin. You can also set the `LoginButton` to `false` to disable the login button from appearing in the admin UI.

### Log out of Payload

The plugin extends Payload's built-in logout operation to remove any present auth cookies that the user may have. The Admin UI logout button works as expected.

### Local user storage

When Payload recognizes a valid `access_token`, it will first try and find a matching user document via the token's `preferred_username` property. If a user document is found, it will be returned and bound to `req.user`, passing to the rest of Payload's access control stack seamlessly. By default, if a user is not found, it will be created automatically — however, the built-in `verify` function can be easily overridden to perform your own business logic.

### Automatic, silent token renewal

If a user is logged in with Payload, the plugin will automatically renew tokens as the user traverses the Payload Admin UI so as to not let their session expire during their work. This happens in the background, securely. It leverages the user's `refresh_token` and refreshes in one of two ways:

1. Automatically, upon authorization, if the `access_token` is expired, but the `refresh_token` is not expired
2. Manually, by the user performing Payload's refresh operation

## Options

This plugin is configurable to work across many different Payload collections. A `*` denotes that the property is required.

| Option | Description |
| --- | --- |
| `strategyName` | Override the strategy name used for this plugin. Defaults to `oauth`. |
| `redirectServerURL` | Optional, but required if your configuration does not have a `config.serverURL`. Used to redirect to Payload upon successful authentication. |
| `cookieName` | Override the built-in HTTP-only cookie name. Defaults to `payload-oauth-token`. |
| `collections` * | Array of collection-specific options to enable the plugin for. |

### Collection-specific options

| Option | Description |
| --- | --- |
| `slug` * | The collection slug to extend. |
| `identityMetadata` * | The metadata endpoint provided by your OAuth 2.0 provider that supplies the keys and other important information at runtime. |
| `clientID` * | The client ID of your application. |
| `clientSecret` | The client secret associated with your OAuth 2.0 client. Optional, depending on your configuration. |
| `disableLocalStrategy` | Disable the local strategy for this collection. Defaults to `true`. |
| `authorizeURLParams` | Override any URL params within the generated authorize URLs used to log in or renew tokens. |
| `LoginButton` | Customize the login button that is appended to the login screen by providing your own React component. |
| `usernameField` | The field to use as the username field for the user. When a text is used, the plugin will find the collection field with the name provided. Alternatively define the entire field to use. |

## Using in Production

To use this plugin in production and make full use of its features, including automatic silent token renewal, you need to set your auth collection cookie options to `sameSite: 'none'`, and `secure: true`.

## Configuring your OAuth 2.0 Provider

You need to perform a variety of steps to configure your OAuth 2.0 provider to work with this plugin, including configuring a `redirect_uri`. It is:

1. `${yourServerURL}${yourAPIRoute}/${yourAuthCollectionSlug}/sso/login`

NOTE: The plugin can be configured multiple times for the same slug, but you must provide a unique `strategyName` for each configuration. This endpoint would then be `/${strategyName}/login` and would then need to be configured properly in your SSO provider.

This is what an OKTA application will look like:

![OKTA application example](img-0.jpeg)

Each provider will have their own interface and slight differences. In addition to the above, you must also enable the scopes which should match the scopes you define or the `defaultScopes` which are read access of: `['openid', 'profile', 'email']`.

## Retrieving the Login URL

The Payload Admin UI login screen will include a button that links out to your SSO provider, properly configuring all of the parameters to use for logging in via SSO.

It uses a link that can be retrieved from your SSO-enabled collection. For example, on a Users collection, the link would be able to be retrieved from this URL by default:

```
${serverURL}/api/users/sso/meta
```

This endpoint will respond with JSON that contains an `authorizeURL` already configured for Payload.

If you would like to use Payload's SSO plugin from your own frontend(s), you may retrieve the login URL from that endpoint from your own frontends.

By default, this link will be set up to redirect back to the Payload admin UI upon successful login, however, you can control both successful and failed login attempt redirects via specifying `redirect` and `failedRedirect` query parameters.

For example, to redirect to Payload's website on success, and Google on failure, you'd request that endpoint as follows:

```
${serverURL}/api/users/sso/meta?redirect=https://payloadcms.com&failedRedirect=https://google.com
```

## Meta Endpoint

The meta endpoint is a special endpoint that is mounted at `${yourServerURL}${yourAPIRoute}/${yourAuthCollectionSlug}/sso/meta`. This endpoint is used to retrieve the authorize URL for the OAuth 2.0 provider.

This endpoint also can optionally accept the following query parameters in order to customize the authorize URL:

- `redirect` — Redirect to use after the login is successful.
- `failedRedirect` — Redirect to use if login fails.
- `serverURL` — The URL that will be used for Payload. If not provided, `pluginOptions.redirectServerURL` or `config.serverURL` will be used. Note that this will be used as a base for `redirect` and `failedRedirect` if they are not provided.

## Logout Endpoint

The plugin also provides a logout endpoint that can be used to log the user out of the OAuth 2.0 provider. This endpoint is mounted at `${yourServerURL}${yourAPIRoute}/${yourAuthCollectionSlug}/sso/logout`. Sending your user to this endpoint will either log them out automatically or the IDP will show the redirect screen.

This endpoint also can optionally accept a `redirect` query parameter to dictate where to send the user upon successful logout. This value will default to a sane value based off of `pluginOptions.redirectServerURL` or `config.serverURL` if not provided.

Note: be sure to whitelist any redirect URLs used on your OAuth provider.

## Login Redirect Endpoint

A route is mounted at `${yourServerURL}${yourAPIRoute}/${yourAuthCollectionSlug}/sso/login` with a method of `GET` that can be used to redirect the user to the IDP's login page. This is useful if you want to send your users there first to login and then be redirected to the Payload admin UI.

## endOAuthSessionOnLogout

If you set the `endOAuthSessionOnLogout` option to `true`, the logout button in the Payload admin UI will send the user to the OAuth provider's `end_session_endpoint` with appropriate redirect.

## Custom Verify Function

You can provide a custom `verify` function to the plugin to perform custom logic when a user is authenticated. This function is called with the `access_token` from the OAuth 2.0 provider. The function should return a user object or `null` if the user is not found.

Below is how you can pass a custom verify function to the plugin:

```ts
oAuth2Plugin({
  collections: [
    {
      slug: 'users', // required
      identityMetadata: process.env.PAYLOAD_OAUTH_IDENTITY_METADATA, // required
      clientID: process.env.PAYLOAD_OAUTH_CLIENT_ID, // required
      clientSecret: process.env.PAYLOAD_OAUTH_CLIENT_SECRET, // optional, depending on configuration

      // Pass in a custom verify function
      verify: customVerify,
    },
  ],
})
```

The following is an example of a custom verify function that can be passed into the config:

```ts
// customVerify.ts
import type { VerifyFunction } from '@payloadcms/plugin-oauth2/types'
import type { TypedUser, User } from 'payload'

type OAuthUser = {
  _strategy?: string
  exp?: number
} & TypedUser

export const customVerify: VerifyFunction = async ({ payload, token }) => {
  // Store a variable of your username field
  const tokenUsername = 'email'

  // If no username present in token, return no user
  if (!token[tokenUsername]) {
    return {
      user: null,
    }
  }

  let user: null | OAuthUser = null

  try {
    const results = await payload.find({
      collection: 'users',
      depth: 0,
      limit: 1,
      pagination: false,
      where: {
        [tokenUsername]: { equals: token[tokenUsername] },
      },
    })

    if (results.docs.length > 0) {
      user = results.docs[0] as TypedUser
      // Update user with new token data
      if (hasUserTokenPropsChanged(user, token)) {
        user = (await payload.update({
          id: user.id,
          collection: 'users',
          data: {
            ...(token as Record<string, unknown>),
          },
          depth: 0,
        })) as TypedUser
      }
    } else {
      const newUser = {
        [tokenUsername]: token[tokenUsername],
        ...token,
      }

      // If you need to still support Payload's local auth strategy, uncomment the below line
      // newUser.password = Math.random().toString(36).slice(-8)

      user = (await payload.create({
        collection: 'users',
        data: newUser,
        depth: 0,
      })) as TypedUser
    }
  } catch (err: unknown) {
    payload.logger.error({
      err,
      msg: 'Error verifying user.',
    })
    return {
      user: null,
    }
  }

  if (user) {
    user.collection = 'users'
    user._strategy = 'oauth'
    user.exp = token.exp
    return {
      user: user as User,
    }
  }

  return {
    user: null,
  }
}

export const hasUserTokenPropsChanged = (
  user: OAuthUser,
  token: Record<string, unknown>,
): boolean => {
  /**
   * Check each property of the user
   * If prop exists in both and is different, return true
   */
  for (const key in user) {
    if (user[key] && token[key]) {
      if (compareValues(user[key], token[key])) {
        return true
      }
    }
  }
  return false
}

function compareValues(userVal: unknown, tokenVal: unknown): boolean {
  if (Array.isArray(userVal) && Array.isArray(tokenVal)) {
    return (
      userVal.some((val) => !tokenVal.includes(val)) ||
      tokenVal.some((val) => !userVal.includes(val))
    )
  }
  return userVal !== tokenVal
}
```

## 3.0 Breaking Changes

1. If you have a `verify` function defined, you will now accept the `access_token` instead of the `id_token` to receive more information about the roles / metadata of the user who is authenticated. Typically, the `access_token` has all the properties that `id_token` contains, but you should verify your custom verify function's logic to be certain.
2. The default strategy name is now `oauth` instead of `oauth2`. This should not affect you unless you are using the `strategyName` somewhere in your custom verify logic.
3. You may now need to provide a client secret to the plugin configuration if you have it configured within your identity provider.
4. Previously, this plugin used to require that your base Payload config has a `serverURL` set. But now, you don't have to have a base `serverURL` if you pass the plugin a `redirectServerURL`. We need one or the other, because your SSO provider needs a URL to redirect to upon a successful authentication.
5. The default `cookieName` has changed from `'payload-oauth2-token'` to `'payload-oauth-token'`.

## Local sandbox & plugin development

This repository includes a local development environment for local testing and development of this plugin. To run the local sandbox, follow the instructions below.

1. Make sure you have Node and a MongoDB to work with
2. Clone the repo
3. `yarn` in both the root folder of the repo, and the `./demo` folder
4. `cd` into `./demo` and run `cp .env.example .env` to create an `.env` file
5. Open your newly created `./demo/.env` file and completely fill out each property
6. Run `yarn dev` within the `/demo` folder
7. Open [http://localhost:3000/admin](http://localhost:3000/admin) in your browser

## Questions

Please contact Payload with any questions about using this plugin.
