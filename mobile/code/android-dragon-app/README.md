# Marriott Android App
This is the repo for the Marriott Bonvoy Android application. To build this project successfully, there are several instructions below that must be followed.

## Table of Contents
- [Getting Started](#getting-started)
- [Tools](#tools)
- [Contributing](#contributing)
- [Build Types](#build-types)
- [Build Distribution/CICD](#build-distribution)
- [Architecture Patterns](#architecture-patterns)
- [Code Organization](#code-organization)
- [GraphQL](#GraphQL)

## Getting Started
### Brand New?
Start with the [Onboarding Documentation](https://git.marriott.com/mobile/android_trinity/blob/feature/dev/app-24520-onboarding-docs/ONBOARDING.md) and come back to this readme as part of the onboarding checklist.
### Cloning The Repo
When Cloning the Marriott Bonvoy Android repository, it is important to do so using SSH and NOT https. The application has some custom gradle logic that relies on the presence of SSH and those sections of the logic would fail if cloned via HTTPS.

Please clone via SSH and this url: `git@git.marriott.com:mobile/android_trinity.git`

To Clone via SSH, SSH keys are required to be set up. For setup instructions of this SSH Key, please visit this [link](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329627424/How+to+Connect+Git+Through+SSH). Note, please use this Marriott Git URL for the SSH: ssh -T git@git.marriott.com

The Marriott Bonvoy Android team leverages the `dev` branch for primary feature development. It is suggested that upon cloning, you switch to this branch. See [Contributing](#contributing)

### Java & Android Home
To ensure ease of set up and running of the Android application, it is recommended that you set up your Java Home and Android Home.

**Java Home:** Android Studio comes packaged with a Java Runtime Environment (JRE) and it is recommended that this embedded JRE is used as your Java Home.

For Macs, this involves adding the following line to your .zshrc file:

```export JAVA_HOME=/applications/Android\ Studio.app/Contents/jbr/Contents/Home```

**AndroidHome:** Android Home setup is required to ensure you are able to run ADB Commands.

For Macs, this involves adding the following lines to your .zshrc file:

```
export ANDROID_HOME=$HOME/Library/Android/sdk
export PATH=$PATH:$ANDROID_HOME/emulator
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/tools
export PATH=$PATH:$ANDROID_HOME/tools/bin

```

Note, after modifying your .zshrc file, be sure to restart all Terminal windows to apply the changes. When in doubt, restart your machine.


### Secret Keys
There are many private keys that are used for authenticating the application into 3rd parties and within our own api calls. The build requires that these keys be manually downloaded into your local prior to running. **If you attempt to run a build without these keys, you will see compile time errors.**

These keys are stored in Vault which requires Marriott SSO to access. For instructions on accessing vault and downloading these private keys, please find instructions [here](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329614096/Vault+Integration+On+Android).

### Dependency Resolution (Certificate Path Errors) & Emulator Cert issues - Netskope

**Dependency Resolution & Java Setup:**

If you are experiencing issues resolving dependencies or syncing your code via gradle, you are likely being blocked by Netskope. To fix this issue you need to add some Marriott Certs to your Java Root. Run the following script in your local:
```console
android_trinity % ./configure_cli_tools/configure_tools.sh
```
When running this, you will be prompted for your machines password. Please provide it and press enter.

Next, you need to run the following:

```console
android_trinity % .github/scripts/add-jdk-certs.sh
```

Finally, restart Android Studio and any open Terminal windows and your issues should be resolved.

**Emulator Cert Issues:**
By Default Netskope will cause the emulators "wifi" to show as untrusted after they are first created and started. To fix this issue and to be able to access the internet on your device without issues perform the following steps:

1. Launch the Emulator you wish to use
2. Perform the following script via the terminal to load the cert you need on the device: ```./.github/scripts/load_adb_cert.sh```
3. Next, you need to install the cert on the device.
4. Navigate to the Settings app on the Emulator, search for `CA Certificate` and click it. Next, Click `CA Certificate` and then `Install Anyway`. This will launch your file finder. The cert you need to install will be in the "downloads" folder.

Note, you will need to do this for every emulator.

### Code Styles
The Marriott Bonvoy Code Styles leverage mostly the default styles provided by IntelliJ. However, some customizations have been made - such as the prevention of using * imports.

To ensure your code is leveraging the appropriate styles, please follow these instructions.

1. Open the Settings for Android Studio
2. In the left pane of the window, select the category "Code Styles"
3. In the window on the right, at the top there is a drop down labeled "Scheme", select "Project".
4. In the Settings dialog select "Apply" and close the dialog.


### Dev Sync
The Marriott Bonvoy Android team meets weekly as a group of developers to discuss new code updates and initiatives that others may find useful. This is a great time to share information about a new component that you built that could be re-used, a new utility, etc. Its also a time that Platform will share updates from leadership. Please be sure to reach out to your Tech Lead to get added to this meeting. If you would like to add an item to the agenda, please do so [here](https://git.marriott.com/mobile/android_trinity/projects/1).

### General Documentation
While this ReadMe is a great place for getting started information, detailed documentation is kept up to date [here](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329514549/Android+10.0+Technical+Documentation).

It is highly recommended you read the following sections:

- [Translations](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329588478/Translations+-+Adding+Updating+Removing)
- [Generic Adapter](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329606448/Generic+Adapter)

## Tools
### Android Studio
There is no specific version of Android Studio required for Marriott Bonvoy. However, it is recommended that you install the latest stable version found [here](https://developer.android.com/studio). You may choose to leverage alpha and beta versions, but do not upgrade gradle dependencies or update Code Styles as a result of those upgrades.

### Android Debug Menu
The Android Debug menu is a collection of tools that are created to enable custom actions for developers to aid their work. This includes controlling Feature Flags, displaying user tokens, overriding parameters sent to the CMS, enabling Virtualized Services, and the viewing of the Theme Demo.

The Debug Menu can be found on any build. For Production builds, the menu is hidden and must be enabled via hidden button & taps. For more information on the tools within the Debug Menu and how to enable it, please visit this [link](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329558797/Android+Debug+Menu).

### Feature Flags
Feature flags enable the remote enabling/disabling of features as well as A/B testing of some features as well. When the application ships, it ships with "default" states to each flag. These flags are then updated based on API calls that are made when the app is opened.

Feature flags are managed by each Product Domain, but can be overridden in the Developer Tools section so that you can test features in any state.

To learn how to manage the feature flags via the Android Debug Menu and for more info on how Feature Flags work, find the documentation [here](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329606230/Android+A+B+Feature+Flags).


### Virtualized Services
Virtualized Services enable you to continue working even when our primary services are down. Virtualized services can be considered pre-built stubs that return a hardcoded set of responses based on a URL pattern provided.

More information about Virtualized Services and how to enable them can be found [here](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329621460/Virtualized+Services).

### AppDome
AppDome is an application security tool used to provide an extra layer of protection around the Marriott Bonvoy application for both iOS and Android. AppDoming a build is done via a python script and is managed via GitHub Actions, note that this does NOT run by default on local builds.

AppDome uses what is called "Fusion Sets" which are a set of configurations that indicate what type of protections we are requesting AppDome to perform. On Android, there are two Fusion Sets that are used - Regression (everything not production) and Production (Production builds released to app stores). The primary difference between these two Fusion Sets is that the lower environment one, allows for builds to run on rooted devices - which is required for QA to use tools like Browser Stack.

For more information regarding Marriott's Fusion Sets, find detailed documentation [here](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329584995/AppDome+On+Android).

Note, ALL QA builds are AppDomed to help find issues prior to regression and release.

### Preload Property Data
The app ships with a preloaded property database (PreLoadDatabase.db) that's defined by the Room DB PreLoadDatabase.kt. This database is updated with the most recent property data from production as part of each release shortly after code cut.

Sometimes after updating this, some developers have experience the preload data not populating when using local app builds from Android Studio. We've discovered this is due to the Gradle cache holding on to an old version of the DB. To resolve this, follow the below steps:

1. Open a Finder/Explorer window
2. Ensure hidden folders are shown (On OSX, open a Finder window and press Command+Shift+.).
3. Navigate to {osx user}/.gradle/caches
4. Delete the "build-cache-1" folder here
5. Do a Clean in Android Studio and then build/deploy again

## Contributing
To contribute to Marriott Bonvoy Android, you must have write access to this repository. To do gain this access please reach out to your Tech Lead and request that you are added to the appropriate team on Marriott GitHub.

### Branches
The primary working branch for this respository is `dev` branch. This is the branch that receives daily updates from various teams and should be used for creating feature branches during normal sprint cycles.

Various branches enable different types of automated builds and are used for different phases of our release cycle - such as release branches used for distributing regression builds and production builds.

To learn more about these branches and how to use them, please visit this [link](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329589884/Android+Branching+Strategy).

### Code Owners
Where your place your code and how you name your files dictates the owners of the code as defined in the CODEOWNERS file. For the most part, placing features in their logical home will dictate what team owns it. By default Platform owns anything that does not fall within an existing ownership group. Note, that you should prefix the name of your xml files with your team name to ensure they are tagged with the appropriate ownership. Example: `look_my_activity.xml`

## Build Types
There are a host of various builds for Marriott's different environments and app stores. QA and most developers leverage `UAT2` builds during testing and development. The other environments such as `TST1` come in handy when `UAT2` is down.  QA uses the lower level environment (LLE) which matches closest to production environment - currently this is UAT2 and as such is used for regression testing.

### China Builds
Within the Build Variants, China Builds Variants contain "ZH and product app IDs with a suffix of "_cn". These builds disable various Google SDKs and exclude other features not permitted in China. Furthermore, they enable other various items at RunTime of the application that are required to comply with China Laws.

### Google Play Builds
Within the Build Variants, anything that does not contain "ZH"(China Country Code) is a build that has Google SDKs and would be targeted towards the Google Play Store. This is the default for our build environments.

## Build Creation & Distribution
The Marriott Bonvoy Application has a host of options to deliver builds for testing. Builds for regression and standard QA run nightly based upon tagged branches while Adhoc builds can be ran off custom branches to run specialized testing with QA.

All builds that are created via GitHub Actions are uploaded to [AppCenter](https://install.appcenter.ms/orgs/Marriott-International-1). Upon opening [AppCenter](https://install.appcenter.ms/orgs/Marriott-International-1), log in with your SSO. If you are are unable to see any applications, please reach out to your Tech Lead about being added to AppCenter distributions.

For more information about the various GitHub Actions that power our automated builds, please visit this [link](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329589884/Android+Branching+Strategy#:~:text=Prerelease%20GitHub%20Actions%3A).

## Architecture Patterns
The Marriott Bonvoy Android application leverages a largely MVVM architecture that produces state objects to update the UI from a ViewModel. This pattern along with information about our networking and persistence layers can be found in detail in our architecture documents found [here](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329518097/Networking+and+Persistence+Architecture).

## Code Organization
Once you pull in the code base and open the App module, you will see many directories. These directories correspond to different Build Environments that need custom keys and permissions to work. If you wish to find the primary code, open the directory labeled `main`.

Within Main, there are a few top-level packages. During a re-build of the application, the majority of the active code was placed under the `v10` package and is where all new code should be added.

Within `v10` you will see the following:

- `core`: contains Dependenc Injection, Repositories, and other items that are core to the use across the application
- `features`: Within Features are packages for each team on the app. Within those packages are their various features.
- `model`: This contains models used for Property Info only. Other models are placed within features or core.
- `ui`: A collection of generic app specific UI elements and Generic Adapter classes.


### Modules
There are a host of different Modules within the Marriott Bonvoy application. Below are their purpose and how to use:

- `app` - Main Application and core features
- `components` - A generic Custom UI components that are built in a generic fashion and could be potentially re-used by another Marriott application
- `core` - The a generic architecture module with classes to support MVVM Architecture. This could be re-used by another Marriott Application.
- `lockframework` - A module containing all the 3rd party SDKs to support Mobile Key.
- `bonvoy-china` - a module specific to Bonvoy containing frameworks intended to be used for CN builds only. This contains classes to support CN push notifications, Baidu mapping, and items such as that. This module is only compiled when a build variant of type `ZH` is chosen. When this occurs, the `bonvoy-google` module is not added.
- `bonvoy-google` - a module specific to Bonvoy containing frameworks intended to be used for Google Play builds only. This is kept seperately to ensure Google frameworks do not get pushed to CN builds where they are not allowed. This supports things such as push, Google maps, and more. This module is only compiled when a build variant NOT of type `ZH` is chosen. When this occurs, the `bonvoy-china` module is not added.
- `bonvoy-api` - a module specific to Bonvoy containing data classes and http/gql logic for making API calls.

## GraphQL
GraphQL is an API Querying framework that allows a client to send custom queries in a SQL-like syntax, which allows you to only receive back what you are requesting. The Marriott Bonvoy app leverages a framework called `Apollo` to manage making the queries based on our provided Schema.

There are a few tools that we have available to us that makes working with GraphQL a bit easier:

- `GraphQL Android Studio Plugin`: It is recommended that you install this plugin via Android Studio Plugins. Search GraphQL and find the top result from Jim Meyer. This plugin provides some syntax support so that as you are writing your queries, it auto completes based on the GraphQL Schema provided with the project.
- `Apollo Studio` This is a tool to help in creating and testing queries without having to fully integrate it with the application code. This is similar to a PostMan but for Marriott's specific instance of GraphQL.  You can find Apollo Studio here. Upon opening, please log in with your SSO. 


# China Team

### Git hooks
it should be install automatically when you sync.

install: ./gradlew installGitHooks
check: git config --local --get core.hooksPat

### Code style
Make sure you are using project code style: Settings->Editor->Code Style->Scheme
Or you can import it manually: .idea/codeStyles/Project.xml

### Detekt
It runs every time when you commit if you checked Run git hooks.
You can also run it manually: ./gradlew detekt
with autocorrect: ./gradlew detekt --auto-correct
generate baseline: ./gradlew detektBaseline
