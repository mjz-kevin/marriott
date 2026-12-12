import {
  getMemberDayDraftModeSecret,
  getMemberDayPreviewSecret,
  getMemberDayPublicBasePath,
  getMemberDaySlug,
  isMemberDayDraftModeSecretValid,
} from '../memberDayStaticConfig';
import {
  getMemberDayRevalidatePath,
  getMemberDayRevalidateSecret,
  isMemberDayRevalidateSecretValid,
} from '../memberDayRevalidateConfig';

describe('memberDayStaticConfig', () => {
  const originalStaticSlugs = process.env.MEMBER_DAY_STATIC_SLUGS;
  const originalPreviewSecret = process.env.MEMBER_DAY_PREVIEW_SECRET;
  const originalDraftModeSecret = process.env.MEMBER_DAY_DRAFT_MODE_SECRET;
  const originalPublicBasePath = process.env.MEMBER_DAY_PUBLIC_BASE_PATH;
  const originalRevalidateSecret = process.env.MEMBER_DAY_REVALIDATE_SECRET;

  afterEach(() => {
    if (originalStaticSlugs === undefined) {
      delete process.env.MEMBER_DAY_STATIC_SLUGS;
    } else {
      process.env.MEMBER_DAY_STATIC_SLUGS = originalStaticSlugs;
    }

    if (originalPreviewSecret === undefined) {
      delete process.env.MEMBER_DAY_PREVIEW_SECRET;
    } else {
      process.env.MEMBER_DAY_PREVIEW_SECRET = originalPreviewSecret;
    }

    if (originalDraftModeSecret === undefined) {
      delete process.env.MEMBER_DAY_DRAFT_MODE_SECRET;
    } else {
      process.env.MEMBER_DAY_DRAFT_MODE_SECRET = originalDraftModeSecret;
    }

    if (originalPublicBasePath === undefined) {
      delete process.env.MEMBER_DAY_PUBLIC_BASE_PATH;
    } else {
      process.env.MEMBER_DAY_PUBLIC_BASE_PATH = originalPublicBasePath;
    }

    if (originalRevalidateSecret === undefined) {
      delete process.env.MEMBER_DAY_REVALIDATE_SECRET;
    } else {
      process.env.MEMBER_DAY_REVALIDATE_SECRET = originalRevalidateSecret;
    }
  });

  it('reads the configured static slug from env config', () => {
    process.env.MEMBER_DAY_STATIC_SLUGS = 'member-day1';

    expect(getMemberDaySlug()).toBe('member-day1');
  });

  it('trims the configured static slug', () => {
    process.env.MEMBER_DAY_STATIC_SLUGS = ' member-day1 ';

    expect(getMemberDaySlug()).toBe('member-day1');
  });

  it('throws a readable config error when the static slug is missing', () => {
    delete process.env.MEMBER_DAY_STATIC_SLUGS;

    expect(() => getMemberDaySlug()).toThrow(
      'MEMBER_DAY_STATIC_SLUGS is required for static generation'
    );
  });

  it('rejects multiple configured slugs for the default route', () => {
    process.env.MEMBER_DAY_STATIC_SLUGS = 'member-day1, member-day2';

    expect(() => getMemberDaySlug()).toThrow(
      'MEMBER_DAY_STATIC_SLUGS must contain exactly one slug'
    );
  });

  it('reads the optional preview secret from env config', () => {
    process.env.MEMBER_DAY_PREVIEW_SECRET = 'cncms_pk_test';

    expect(getMemberDayPreviewSecret()).toBe('cncms_pk_test');
  });

  it('reads the member-day draft mode secret from env config', () => {
    process.env.MEMBER_DAY_DRAFT_MODE_SECRET = 'draft_entry_secret';

    expect(getMemberDayDraftModeSecret()).toBe('draft_entry_secret');
  });

  it('validates the member-day draft mode secret without accepting blanks', () => {
    process.env.MEMBER_DAY_DRAFT_MODE_SECRET = 'draft_entry_secret';

    expect(isMemberDayDraftModeSecretValid('draft_entry_secret')).toBe(true);
    expect(isMemberDayDraftModeSecretValid('wrong_secret')).toBe(false);
    expect(isMemberDayDraftModeSecretValid(undefined)).toBe(false);
    expect(isMemberDayDraftModeSecretValid('')).toBe(false);
  });

  it('normalizes the member-day public base path for browser redirects', () => {
    delete process.env.MEMBER_DAY_PUBLIC_BASE_PATH;

    expect(getMemberDayPublicBasePath()).toBe('');

    process.env.MEMBER_DAY_PUBLIC_BASE_PATH = ' member-day/ ';

    expect(getMemberDayPublicBasePath()).toBe('/member-day');
  });

  it('reads the member-day revalidate secret from env config', () => {
    process.env.MEMBER_DAY_REVALIDATE_SECRET = 'revalidate_test_secret';

    expect(getMemberDayRevalidateSecret()).toBe('revalidate_test_secret');
  });

  it('validates the member-day revalidate secret without accepting blanks', () => {
    process.env.MEMBER_DAY_REVALIDATE_SECRET = 'revalidate_test_secret';

    expect(isMemberDayRevalidateSecretValid('revalidate_test_secret')).toBe(
      true
    );
    expect(isMemberDayRevalidateSecretValid('wrong_secret')).toBe(false);
    expect(isMemberDayRevalidateSecretValid(undefined)).toBe(false);
    expect(isMemberDayRevalidateSecretValid('')).toBe(false);
  });

  it('builds the public and preview revalidate paths', () => {
    process.env.MEMBER_DAY_STATIC_SLUGS = 'member-day1';

    expect(getMemberDayRevalidatePath()).toBe('/');
    expect(getMemberDayRevalidatePath({ preview: true })).toBe('/preview');
  });
});
