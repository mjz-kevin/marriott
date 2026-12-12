import React from 'react'

type PreviewImageProps = {
  alt: string
  src: string
}

/**
 * Preview-only image primitive for CMS media.
 *
 * Live preview can render draft or local upload URLs that are not always compatible with Next
 * image optimization configuration. This component centralizes the intentional native `<img>`
 * usage so block components do not need their own lint exceptions.
 */
export const PreviewImage = ({ alt, src }: PreviewImageProps) => {
  // eslint-disable-next-line @next/next/no-img-element
  return <img src={src} alt={alt} />
}
