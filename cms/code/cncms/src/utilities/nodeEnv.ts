export function isDevelopment(): boolean {
  return process.env.NODE_ENV === 'development'
}

export function isProduction(): boolean {
  // when explicitly set to production
  return process.env.NODE_ENV === 'production'
}
