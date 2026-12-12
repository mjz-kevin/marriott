const redirects = async () => {
  const internetExplorerRedirect = {
    destination: '/static/ie-incompatible.html',
    has: [
      {
        type: 'header',
        key: 'user-agent',
        value: '.*(MSIE|Trident).*', // all ie browsers
      },
    ],
    permanent: false,
    source: '/:path((?!static/ie-incompatible.html$).*)', // all pages except the incompatibility page
  }

  const redirects = [internetExplorerRedirect]

  return redirects
}

export default redirects
