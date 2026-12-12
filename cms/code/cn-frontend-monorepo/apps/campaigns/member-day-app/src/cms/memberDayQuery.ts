const memberDayTrackingFields = /* GraphQL */ `
  enabled
  scope
  eventName
  trackImpression
  trackClick
  trackingId
  additionalMetadata
`;

export const memberDayQuery = /* GraphQL */ `
  query MemberDay($slug: String!, $previewSecret: String) {
    cncms {
      # cncms schema field; local code treats the result as a Member Day page.
      campaignTemplate(slug: $slug, previewSecret: $previewSecret) {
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
        tracking {
          ${memberDayTrackingFields}
        }
        pageSections {
          __typename
          ... on CNCmsHero {
            id
            blockType
            headline
            subHeadline
            tracking {
              ${memberDayTrackingFields}
            }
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
                tracking {
                  ${memberDayTrackingFields}
                }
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
                tracking {
                  ${memberDayTrackingFields}
                }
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
          }
          ... on CNCmsPromoBanner {
            id
            blockType
            tracking {
              ${memberDayTrackingFields}
            }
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
                      tracking {
                        ${memberDayTrackingFields}
                      }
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
                        tracking {
                          ${memberDayTrackingFields}
                        }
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
                      tracking {
                        ${memberDayTrackingFields}
                      }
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
                          tracking {
                            ${memberDayTrackingFields}
                          }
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
                      tracking {
                        ${memberDayTrackingFields}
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
                  tracking {
                    ${memberDayTrackingFields}
                  }
                }
              }
            }
          }
        }
      }
    }
  }
`;
