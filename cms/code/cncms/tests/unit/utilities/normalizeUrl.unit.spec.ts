import { describe, expect, it } from 'vitest'

import { normalizeUrl } from '@/utilities/normalizeUrl'

describe('normalizeUrl', () => {
  it('encodes spaces in query values', () => {
    expect(normalizeUrl('marriottcn://mobile?fid=sr&ct=Shang hai')).toBe(
      'marriottcn://mobile?fid=sr&ct=Shang%20hai',
    )
  })

  it('encodes Chinese characters in query values', () => {
    expect(normalizeUrl('https://example.com/path?q=你好')).toBe(
      'https://example.com/path?q=%E4%BD%A0%E5%A5%BD',
    )
  })

  it('encodes spaces in path segments', () => {
    expect(normalizeUrl('https://example.com/path with spaces')).toBe(
      'https://example.com/path%20with%20spaces',
    )
  })

  it('does not double-encode already-encoded values', () => {
    expect(normalizeUrl('marriottcn://mobile?fid=sr&ct=Shang%20hai')).toBe(
      'marriottcn://mobile?fid=sr&ct=Shang%20hai',
    )
  })

  it('trims leading and trailing whitespace', () => {
    expect(normalizeUrl('  https://example.com  ')).toBe('https://example.com/')
  })

  it('preserves custom schemes', () => {
    expect(normalizeUrl('marriottcn://mobile')).toBe('marriottcn://mobile')
  })

  it('preserves encoded structural characters in query values', () => {
    // %26 is an encoded "&" in the value — should NOT be decoded to a separator
    expect(normalizeUrl('marriottcn://mobile?terms=a%26b&fid=sr')).toBe(
      'marriottcn://mobile?terms=a%26b&fid=sr',
    )
  })

  it('returns trimmed value for invalid URLs', () => {
    expect(normalizeUrl('  not a url  ')).toBe('not a url')
  })

  it('returns empty string for whitespace-only input', () => {
    expect(normalizeUrl('   ')).toBe('')
  })

  it('handles URLs with fragments', () => {
    expect(normalizeUrl('https://example.com/page#section one')).toBe(
      'https://example.com/page#section%20one',
    )
  })
})
