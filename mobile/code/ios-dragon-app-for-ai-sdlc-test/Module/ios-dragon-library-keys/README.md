# Dragon Library - Keys 

## Introduction

The purpose of this library is to provide a means of more securely passing sensitive keys and other secrets to a client.  Based on [this NSHipster article](https://nshipster.com/secrets/).

## Generating keys

Key generation is handled by the script provided in [DevOps Build Utils](https://git.marriott.com/cnexperience/devops-dragon-build-utils). See the README there for key generation instructions.

## Use

By default, the Tst1Keys() struct will be returned when using the getDefaultKeys() function, provided that:

1. The DEBUG=1 preprocessor macro is set for the current build configuration.
2. An EnvironmentOverride file does not exist with a different set of env keys.

