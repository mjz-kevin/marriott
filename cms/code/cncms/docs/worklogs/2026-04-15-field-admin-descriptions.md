# Add Admin Field Descriptions to Campaign, Loyalty, and Marketing Collections

## Summary

Added `admin.description` to all fields across the Campaign, Loyalty, and Marketing collection definitions and their related blocks/shared fields. These descriptions appear as helper text in the Payload admin panel, improving editor UX.

## Changes

- **20 files** updated across collections, blocks, items, and shared field helpers.
- Descriptions added to every field that lacked one (fields like `HotelCard.hotelCode` already had a description and were left unchanged).
- Shared fields (`commonCollectionFields`, `TagField`, `CtaField`, `UrlField`, `MemberTierStyleField`) also received descriptions, benefiting all consumers.

## Notes

- No schema changes — `admin.description` is UI-only metadata, so no migration needed.
- Lint and TypeScript checks pass cleanly.
