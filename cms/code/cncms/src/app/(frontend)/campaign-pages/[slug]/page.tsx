'use client'

/* cspell:ignore Ttls */

import { useEffect, useMemo, useState } from 'react'
import { useParams } from 'next/navigation'

import {
  campaignTemplateToViewModel,
  CampaignPageRenderer,
  type CampaignPageViewModel,
} from '@/components/frontend/CampaignPages/renderer'

type CampaignTemplateGraphQLResult = {
  cncms?: {
    campaignTemplate?: unknown | null
  } | null
}

type FetchState =
  | { page: CampaignPageViewModel; status: 'loaded' }
  | { message: string; status: 'error' }
  | { status: 'loading' }
  | { status: 'notFound' }

const campaignTemplateQuery = /* GraphQL */ `
  query CampaignTemplate($slug: String!) {
    cncms {
      campaignTemplate(slug: $slug) {
        id
        slug
        title
        backgroundColor
        backgroundImage {
          id
          alt
          filename
          url
        }
        pageSections {
          __typename
          ... on CNCmsHero {
            id
            blockType
            headline
            subHeadline
            images {
              image {
                id
                alt
                filename
                url
              }
            }
          }
          ... on CNCmsCampaignInfoBar {
            id
            blockType
            logo {
              id
              alt
              filename
              url
            }
            content {
              __typename
              ... on CNCmsCampInfoBarText {
                id
                blockType
                richText: text
              }
              ... on CNCmsCampInfoBarCta {
                id
                blockType
                text
                ctaType
                target
                disabled
              }
            }
          }
          ... on CNCmsNavigationBanner {
            id
            blockType
            title
            navItems {
              __typename
              ... on CNCmsNavigationItem {
                id
                blockType
                anchorId
                navItemElements {
                  __typename
                  ... on CNCmsNavItmIcn {
                    id
                    blockType
                    icon {
                      id
                      alt
                      filename
                      url
                    }
                  }
                  ... on CNCmsNavItmTtls {
                    id
                    blockType
                    titles {
                      __typename
                      ... on CNCmsNavItmMainTtl {
                        id
                        blockType
                        mainTitle
                      }
                      ... on CNCmsNavItmSubTtl {
                        id
                        blockType
                        subTitle
                      }
                    }
                  }
                  ... on CNCmsNavItmUrl {
                    id
                    blockType
                    url
                  }
                }
              }
            }
            footer {
              __typename
              ... on CNCmsCta {
                id
                blockType
                ctaBlocks {
                  __typename
                  ... on CNCmsCtaText {
                    id
                    blockType
                    text
                  }
                  ... on CNCmsCtaButton {
                    id
                    blockType
                    ctaText
                    url
                    icon {
                      id
                      alt
                      filename
                      url
                    }
                  }
                }
              }
              ... on CNCmsNavbarFtrNotes {
                id
                blockType
                notes
              }
            }
          }
          ... on CNCmsPromoBanner {
            id
            blockType
            promoBannerSections {
              __typename
              ... on CNCmsPromoHeader {
                id
                blockType
                backgroundImage {
                  id
                  alt
                  filename
                  url
                }
                titleBlocks {
                  __typename
                  ... on CNCmsPrmHdrTtl {
                    id
                    blockType
                    titleGroup {
                      title
                      icon {
                        id
                        alt
                        filename
                        url
                      }
                    }
                  }
                  ... on CNCmsPrmHdrSub {
                    id
                    blockType
                    subtitleGroup {
                      subtitle
                      icon {
                        id
                        alt
                        filename
                        url
                      }
                    }
                  }
                }
              }
              ... on CNCmsPromoContent {
                id
                blockType
                layoutType
                backgroundImage {
                  id
                  alt
                  filename
                  url
                }
                ctaGroup {
                  __typename
                  ... on CNCmsCtaGroup {
                    id
                    blockType
                    ctas {
                      id
                      text
                      ctaType
                      target
                      disabled
                    }
                  }
                }
                promoContentSections {
                  __typename
                  ... on CNCmsPromoCard {
                    id
                    blockType
                    variant
                    backgroundImage {
                      id
                      alt
                      filename
                      url
                    }
                    cardSections {
                      __typename
                      ... on CNCmsPrmCrdCnt {
                        id
                        blockType
                        title
                        description
                      }
                      ... on CNCmsPrmCrdImg {
                        id
                        blockType
                        image {
                          id
                          alt
                          filename
                          url
                        }
                      }
                    }
                  }
                  ... on CNCmsBenefitCard {
                    id
                    blockType
                    tag
                    header {
                      eyebrow
                      title
                      subtitle
                    }
                    body {
                      collapsible
                      defaultExpanded
                      content
                      bodySections {
                        __typename
                        ... on CNCmsBnftCrdIcon {
                          id
                          blockType
                          icon {
                            id
                            alt
                            filename
                            url
                          }
                        }
                      }
                      cta {
                        text
                        ctaType
                        target
                        disabled
                      }
                    }
                  }
                  ... on CNCmsPromoImage {
                    id
                    blockType
                    image {
                      id
                      alt
                      filename
                      url
                    }
                  }
                  ... on CNCmsPromoTabs {
                    id
                    blockType
                    tabs {
                      id
                      label
                      target
                      tabContainerSections {
                        __typename
                        ... on CNCmsTabCntTtls {
                          id
                          blockType
                          title
                          subtitle
                        }
                        ... on CNCmsBenefitCard {
                          id
                          blockType
                          header {
                            title
                            subtitle
                          }
                          body {
                            content
                          }
                        }
                        ... on CNCmsPromoCard {
                          id
                          blockType
                          variant
                          backgroundImage {
                            id
                            alt
                            filename
                            url
                          }
                          cardSections {
                            __typename
                            ... on CNCmsPrmCrdCnt {
                              id
                              blockType
                              title
                              description
                            }
                            ... on CNCmsPrmCrdImg {
                              id
                              blockType
                              image {
                                id
                                alt
                                filename
                                url
                              }
                            }
                          }
                        }
                        ... on CNCmsPrmTabsRtxt {
                          id
                          blockType
                          description
                        }
                        ... on CNCmsPrmTabsImg {
                          id
                          blockType
                          image {
                            id
                            alt
                            filename
                            url
                          }
                        }
                      }
                    }
                  }
                  ... on CNCmsCouponCard {
                    id
                    blockType
                    code
                    cta {
                      __typename
                      ... on CNCmsCtaGroup {
                        id
                        blockType
                        ctas {
                          id
                          text
                          ctaType
                          target
                          disabled
                        }
                      }
                    }
                    couponCardContent {
                      __typename
                      ... on CNCmsCpnCrdDesc {
                        id
                        blockType
                        description
                      }
                      ... on CNCmsCpnCrdAmt {
                        id
                        blockType
                        currency
                        amount
                        description
                      }
                      ... on CNCmsCpnCrdLbl {
                        id
                        blockType
                        label
                      }
                    }
                  }
                  ... on CNCmsDisclaimer {
                    id
                    blockType
                    heading
                    disclaimerBody: body
                    display
                    semanticRole
                    collapsible
                    defaultExpanded
                    anchorId
                    lastUpdated
                  }
                }
              }
              ... on CNCmsPromoFooter {
                id
                blockType
                promoFooterSections {
                  __typename
                  ... on CNCmsCtaGroup {
                    id
                    blockType
                    ctas {
                      id
                      text
                      ctaType
                      target
                      disabled
                    }
                  }
                  ... on CNCmsDisclaimer {
                    id
                    blockType
                    heading
                    disclaimerBody: body
                    display
                    semanticRole
                    collapsible
                    defaultExpanded
                    anchorId
                    lastUpdated
                  }
                }
              }
            }
          }
          ... on CNCmsFooter {
            id
            blockType
            footerSections {
              __typename
              ... on CNCmsFooterBackgroundImage {
                id
                blockType
                backgroundImage {
                  id
                  alt
                  filename
                  url
                }
              }
              ... on CNCmsFooterImage {
                id
                blockType
                image {
                  id
                  alt
                  filename
                  url
                }
              }
              ... on CNCmsFooterDisclaimerText {
                id
                blockType
                disclaimerText
              }
              ... on CNCmsCtaGroup {
                id
                blockType
                ctas {
                  id
                  text
                  ctaType
                  target
                  disabled
                }
              }
            }
          }
        }
      }
    }
  }
`

const readSlugParam = (value: string | string[] | undefined): string | null => {
  if (Array.isArray(value)) return value[0] ? decodeURIComponent(value[0]) : null
  return value ? decodeURIComponent(value) : null
}

export default function CampaignPage() {
  const params = useParams<{ slug?: string | string[] }>()
  const slug = readSlugParam(params.slug)
  const [state, setState] = useState<FetchState>({ status: 'loading' })

  useEffect(() => {
    if (!slug) {
      // eslint-disable-next-line react-hooks/set-state-in-effect -- guard branch of a data-fetch effect
      setState({ message: 'Missing campaign page slug.', status: 'error' })
      return
    }

    const controller = new AbortController()

    const fetchCampaignTemplate = async () => {
      setState({ status: 'loading' })

      try {
        const response = await fetch('/api/subgraph', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            query: campaignTemplateQuery,
            variables: { slug },
          }),
          signal: controller.signal,
        })

        if (!response.ok) {
          throw new Error(`Campaign page GraphQL request failed with status ${response.status}`)
        }

        const payload = (await response.json()) as {
          data?: CampaignTemplateGraphQLResult
          errors?: Array<{ message?: string }>
        }

        if (payload.errors?.length) {
          throw new Error(
            payload.errors.map((error) => error.message || 'Unknown GraphQL error').join('; '),
          )
        }

        const campaignTemplate = payload.data?.cncms?.campaignTemplate
        if (!campaignTemplate) {
          setState({ status: 'notFound' })
          return
        }

        setState({ page: campaignTemplateToViewModel(campaignTemplate), status: 'loaded' })
      } catch (error) {
        if (controller.signal.aborted) return

        setState({
          message: error instanceof Error ? error.message : 'Campaign page request failed.',
          status: 'error',
        })
      }
    }

    void fetchCampaignTemplate()

    return () => controller.abort()
  }, [slug])

  const content = useMemo(() => {
    if (state.status === 'loading') return <main>Loading...</main>
    if (state.status === 'error') return <main>{state.message}</main>
    if (state.status === 'notFound') return <main>Campaign page not found.</main>
    return <CampaignPageRenderer page={state.page} />
  }, [state])

  return content
}
