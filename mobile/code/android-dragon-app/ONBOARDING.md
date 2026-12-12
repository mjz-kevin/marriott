# Marriott Android Onboarding & Reference

Welcome to the team!  This guide is meant to serve as a resource to help ease the transition into your new Android developer role at Marriott - providing guidance on getting up and running with the codebase, team norms, links & resources you'll need, and more.

If you see something that needs tweaking, feel free to reach out to Ben Nowak or just open up a PR for the team to review!

## Table of Contents

- [Marriott Android Onboarding \& Reference](#marriott-android-onboarding--reference)
  - [Table of Contents](#table-of-contents)
  - [Onboarding Checklist](#onboarding-checklist)
  - [Setup Guides](#setup-guides)
    - [VPN Setup](#vpn-setup)
      - [Troubleshooting](#troubleshooting)
    - [2FA Setup](#2fa-setup)
    - [Charles Setup](#charles-setup)
  - [Resources](#resources)
    - [Quick Reference Documentation](#quick-reference-documentation)
      - [Team Docs](#team-docs)
      - [Architecture](#architecture)
      - [Technical Docs](#technical-docs)
      - [Acronyms \& Terms](#acronyms--terms)
    - [Helpful Bookmarks](#helpful-bookmarks)
      - [Deprecated](#deprecated)
    - [Helpful Apps \& Programs](#helpful-apps--programs)

## Onboarding Checklist

A great place to start when you're getting set up.  This checklist starts with the assumption that you have already received your Marriott laptop.

- [ ] Update your Marriott SSO password
  - You should receive an email from Marriott IT around when you receive your laptop prompting you to do this
  - This is also a good time to go through [2FA Setup](#2fa-setup) - you can receive 2FA codes via phone, email, or the Entrust Identity app
  - You may end up needing to call IT (240-632-6000) for assistance, and you might need to provide:
    - Your Date of Birth
      - This may differ from your actual birthdate if you are a contractor - check with your AM or onboarding partner
    - The name of your Marriott manager / sponsor
    - Your Perso Number 
      - This will come from your Marriott manager, likely Pauline Palat if you are a contractor for Marriott Mobile
  
- [ ] [Configure VPN access](#vpn-setup)
  - You will need to be on the VPN to access Github

- [ ] Head over to the [Android repository](https://git.marriott.com/mobile/android_trinity) and read the README, following instructions in the "Getting Started" section
  - If you do not have access to the above link, please reach out to Andrew Mykich, Priyanjan Chaurasia or Clinton Teegarden
  - Tasks to perform here will include [cloning the repository](https://git.marriott.com/mobile/android_trinity), installing [Android Studio](https://developer.android.com/studio?gad_source=1&gclid=EAIaIQobChMIgoKggYbHhQMV2V1HAR1T_AXtEAAYASAAEgIz_PD_BwE&gclsrc=aw.ds), and [configuring your secret keys](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329614096/Vault+Integration+On+Android)
    - If you need access to Vault to set up your secret keys, reach out to your tech lead(s) or Priyanjan Chaurasia
  - By this point you should be able to run the app within Android Studio
  - **Note**: You may need to disable the Netskope Client (from your Menu Bar) for your initial clone of the repo

- [ ] Jump down to [Helpful Bookmarks](#helpful-bookmarks) and start opening / bookmarking these links, requesting access from Andrew Mykich along the way if needed

- [ ] Visit [Helpful Apps & Programs](#helpful-apps--programs) to install [Android Studio](https://developer.android.com/studio?gad_source=1&gclid=EAIaIQobChMIgoKggYbHhQMV2V1HAR1T_AXtEAAYASAAEgIz_PD_BwE&gclsrc=aw.ds) if you have not already and configure other helpful tools like [Charles](https://www.charlesproxy.com) and [SourceTree](https://www.sourcetreeapp.com)

- [ ] Peruse and bookmark [Quick Reference Documentation](#quick-reference-documentation) links and read about our branching strategy and core components

- [ ] Ask questions - the team is here to help!

## Setup Guides

### VPN Setup

1. Open the Self-Service app (Workspace ONE Intelligent Hub)
2. Search for & install the "MI-Connector" app 
3. Launch the "AT&T Global Network Client" app (same as the MI-Connector app you just installed)
4. Click the green "Connect" button and provide the following configuration:
   1. Profile Name: `Marriott`
   2. Account: `AV1B3V`
   3. User ID: {Your EID}
   4. Select IPSec VPN Tunnel — Company Intranet
   5. Click "OK" and wait for prompt to enter 2FA code
5. Enter 2FA code

#### Troubleshooting

If (when) you find the VPN client not performing as expected, the best course of action is to fully quit the AT&T Global Network Client app, re-launch, and re-connect.

### 2FA Setup

1. Download and install [Entrust Identity for iOS](https://apps.apple.com/us/app/entrust-identity/id384717687) or [Entrust Identity for Android](https://play.google.com/store/apps/details?id=com.entrust.identityGuard.mobile&hl=en_US&gl=US)
2. Visit [Marriott Extranet](https://extranet.marriott.com/2factor/tfsurvey/Welcome) to get a serial # and activation code
   1. Recover -> Send Email -> Verify OTP
   2. Install the Entrust Identity app linked above
   3. Add Identity -> Manual -> Soft Token

### Charles Setup

Follow the [Charles Setup Guide](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329270673/Configuring+Charles+Proxy+Android+-+Step-by-step+guide), paying close attention to the URL's you should be recording.  Don't forget to disable the MacOS Proxy setting on Mac.

## Resources

### Quick Reference Documentation

#### Team Docs

* [Key Points of Contact and Mobile Tools List](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329485863/Key+Points+of+Contact+List+of+Mobile+Tools+and+Useful+Links+Across+Prod+Eng+Design+Tools+etc)
* [Further Technical & Onboarding References](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329549277/Technical+and+Onboarding+References)
* [Marriott Technical Team Pages](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329464068/Bonvoy+Mobile+Product+Team)
* [Outlook Best Practices](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329516954/Outlook+Best+Practices)
* [Network DevOps / SRE Onboarding Documentation](https://marriottcloud.atlassian.net/wiki/spaces/NTWK/pages/516109031/Employee+Onboarding)

#### Architecture

* [Marriott Android App Technical Documentation](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329514549/Android+10.0+Technical+Documentation)
* [Marriott Android App Architecture Overview](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329518097/Networking+and+Persistence+Architecture)
* [Android App UI Components Overview](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/591922494/Android+UI+Components)
* [Android App Architecture Slide Deck](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329518097/Networking+and+Persistence+Architecture?preview=/329518097/329595914/Android_10_Architecture_Overview.pptx)

#### Technical Docs

* [Smartling Translation Process Documentation](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329588478/Translations+-+Adding+Updating+Removing)
* [Charles Proxy Setup Guide](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329270673/Configuring+Charles+Proxy+Android+-+Step-by-step+guide)
* [Android App Branching Strategy](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329589884/Android+Release+Branching+Pull+Request+Strategy)
* [Unit Testing Documentation](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/584681413/Android+Unit+Testing)
* [Generic Adapter Documentation](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329606448/Generic+Adapter)
* [Android Vault Integration](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329614096/Vault+Integration+On+Android)
* [Marriott Android Debug Menu Documentation](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329558797/Android+Debug+Menu)

#### Acronyms & Terms

* `LAR` - Lowest Available Rate, search results for cheapest rates across up to 199 hotels
* `RLM` - Rate List Menu, choose the room and rate to book at a specific hotel
* `UXL` - Unified Experience Layer, team working on GraphQL implementations
* `eAPI` - Enterprise API, corresponding to existing REST endpoints
* `MARSHA` - Backend system that holds property data
* `ERS` - Enhanced Reservation System, has property data but often with more detail (ex. supports room filtering)
* `ACRS` - Amadeus Platform, the data storage solution we are moving to
* `MGP` - Marriott Growth Program, high level initiative for all of mobile with the modernization of the backend / web / app
* `MBOP` - Marriott Bonvoy Offers Program
* `FNA` - Free Night Award, can be used to cover points for a room during a redemption booking
* `NUA` - Nightly Upgrade Award, used to upgrade room in an existing reservation
* `ADA` - American Disability Act, mainly used in context when referring to app accessibility
  
### Helpful Bookmarks

*NOTE - Login notes that mention a "@marriott-sp.com" email address only apply to contractors.* 

* [AppCenter](https://appcenter.ms/apps?os=Android) - the home for mobile app test builds
  * Log in with SSO
* [Smartling](https://dashboard.smartling.com/app/accounts/079d22f8/account-overview/index.html) - translation management for mobile app string resources
  * Provide your "@marriott.com" email and continue with SSO password
  * Reference [translation process documentation](https://confluence.marriott.com/pages/viewpage.action?pageId=356229811) to learn how to use Smartling and our relevant GitHub actions
* [Embrace](https://dash.embrace.io/app) - app monitoring tool
  * Provide your "@marriott.com" email and a password of your choosing - this does not sync with SSO
* [Invision](https://marriott.invisionapp.com/homepage) - old home for UI designs (access through end of 2024), moving to Figma
  * Provide your "@marriott-sp.com" email, and use the password "3.0Bonvoy" if prompted for one
* [Figma](https://www.figma.com/) - new home for UI designs
* [Apollo Studio](https://studio.apollographql.com/graph/Unified-Presentation-Layer-UPL/variant/upl-test-blue/explorer) - configure & test GraphQL calls
* [Retrium](https://app.retrium.com/org/1d88f252-61fd-4f5f-8732-ef1af9f22748) - used for team retros
  * Provide your "@marriott.com" email and continue with SSO password

#### Deprecated 

* [Jenkins](https://trinity-jenkins.tools.marriott.com/login?from=%2Fjob%2FAndroid%2520Team%2F) - generates new mobile app test builds
  * Log in with EID & SSO password

### Helpful Apps & Programs

* [Android Studio](https://developer.android.com/studio?gad_source=1&gclid=EAIaIQobChMIgoKggYbHhQMV2V1HAR1T_AXtEAAYASAAEgIz_PD_BwE&gclsrc=aw.ds)
  * Download Flamingo or newer if you have a machine with Apple silicon
  * **Note**: You may need to disable the Netskope Client (from your Menu Bar) when downloading components
* [Xcode](https://developer.apple.com/xcode/)
  * Helpful for viewing iOS code when necessary, and provides the Git CLI out of the box
* [SourceTree](https://www.sourcetreeapp.com/)
  * Git graphical interface
* [Charles](https://www.charlesproxy.com)
  * Proxying tool to help you view, intercept, and modify network traffic
  * Configure via the [Charles Setup Guide](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329270673/Configuring+Charles+Proxy+Android+-+Step-by-step+guide)
* [GIPHY Capture](https://giphy.com/apps/giphycapture)
  * Capture GIFs for PR descriptions
* [Vysor](https://www.vysor.io/download/)
  * Live sharing of mobile device desplay for demos
* [Postman](https://www.postman.com)
  * Helpful for building & testing API's
