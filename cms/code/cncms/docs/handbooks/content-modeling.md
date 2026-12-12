# Content Modeling Handbook (WIP)

Also available at [this confluence page](https://).

This handbook aims to set some baseline understanding of the concepts for doing content authoring and engineering in a right way, which should be acquired before creating any content or writing any line of code to build content.

## Introduction

## Core Concepts

### What is Content Modeling?

Content modeling is the process of **defining the structure, relationships and rules of content** stored in the CMS. It's a collaborative process done together by content owners (POs, BAs and/or business teams) and dev teams. TODO Content operations?

Content owners should first define the content metadata, e.g. definition of campaigns, promotions or configurations, etc., followed by which the experiences, i.e. pages or components can also be defined.

Only then will the dev teams make the actual changes to the data schema which will be made available in the Admin console on which the content owner can readily operate on the newly engineered content as building blocks.

#### Metadata vs. Experience

Not all content are at the same level. They serve different purposes and should be consumed in different ways.

Roughly speaking, content can be categorized into *metadata* and *experience*.

Content metadata is a collection of data fields/properties that define some domain object/concept, say, a campaign, promotion, app configuration, payment rules, etc.

Though not fully dependent on the metadata, experiences should be defined

### What is Content Operation?

### Core Principles

#### Principle 1: Model Contents, Not Pages



#### Principle 2: Make *Structured* Content Whenever Possible

#### Principle 3: Make Content Reusable. Avoid Duplications

#### Principle 4: Separate Content from Configuration

#### Principle 5: Design for Multiple Channels

### Content Types

## How-to

### How is a Page defined

## Review Checklist

A page is a set of slots/rows

Each row has a retrieval strategy

Each row returns ranked candidates

The system assembles the page for the user

Payload should remain the **system of record for content definitions**.

Payload should store:

- structured content
- taxonomies
- relationships
- audience definitions
- slot definitions
- lifecycle dates
- editorial settings

## Governance models

### Use domains

Every content item belongs to a certain domain. This keeps ownership and semantics clear.

### Use slots as contracts

A slot defines what can appear there. This prevents random content from being used everywhere.

### Use experience templates

Instead of each team inventing pages, define reusable page/experience blueprints.

This makes the system scale oraganizationally, not just technically.
