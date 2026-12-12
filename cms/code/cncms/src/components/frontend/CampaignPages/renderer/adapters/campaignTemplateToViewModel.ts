import type {
  CampaignBenefitCardBlock,
  CampaignCouponCardBlock,
  CampaignCta,
  CampaignDisclaimerBlock,
  CampaignImage,
  CampaignPageSection,
  CampaignPageViewModel,
  CampaignPromoBannerBlock,
  CampaignPromoCardBlock,
  CampaignPromoContentBlock,
  CampaignPromoContentChildBlock,
  CampaignPromoFooterBlock,
  CampaignPromoHeaderBlock,
  CampaignPromoImageBlock,
  CampaignPromoTabsBlock,
  MappingDiagnostic,
  UnsupportedCampaignSection,
} from '../model/types'

type UnknownRecord = Record<string, unknown>

const isRecord = (value: unknown): value is UnknownRecord =>
  Boolean(value) && typeof value === 'object' && !Array.isArray(value)

const readString = (value: unknown): string | null =>
  typeof value === 'string' && value.trim() ? value.trim() : null

const readText = (value: unknown): string | null => {
  const plain = readString(value)
  if (plain) return plain
  if (typeof value === 'number') return String(value)
  if (Array.isArray(value)) {
    const text = value.map(readText).filter(Boolean).join(' ').trim()
    return text || null
  }
  if (!isRecord(value)) return null

  const nodeText = readString(value.text)
  const root = isRecord(value.root) ? value.root : null
  const children = Array.isArray(value.children)
    ? value.children
    : Array.isArray(root?.children)
      ? root.children
      : []

  const childText = children.map(readText).filter(Boolean).join(' ').trim()
  return [nodeText, childText].filter(Boolean).join(' ').trim() || null
}

const readId = (value: unknown, fallback: string): string => {
  if (typeof value === 'number') return String(value)
  const fromString = readString(value)
  return fromString ?? fallback
}

const readBlockType = (block: UnknownRecord): string => {
  const blockType = readString(block.blockType)
  if (blockType) return blockType

  const typename = readString(block.__typename)
  return typename?.replace(/([a-z0-9])([A-Z])/g, '$1-$2').toLowerCase() ?? 'unknown'
}

const readBlocks = (block: UnknownRecord, keys: string[]): unknown[] => {
  for (const key of keys) {
    const value = block[key]
    if (Array.isArray(value)) return value
  }
  return []
}

const readMedia = (value: unknown): CampaignImage | null => {
  if (typeof value === 'string') return { alt: null, src: value }
  if (!isRecord(value)) return null
  const src = readString(value.url) ?? readString(value.src)
  if (!src) return null

  return {
    src,
    alt: readString(value.alt) ?? readString(value.filename),
  }
}

const currencySymbols: Record<string, string> = {
  AUD: '$',
  CAD: '$',
  CHF: 'CHF',
  CNY: '¥',
  EUR: '€',
  GBP: '£',
  JPY: '¥',
  USD: '$',
}

const diagnostic = (
  diagnostics: MappingDiagnostic[],
  code: MappingDiagnostic['code'],
  message: string,
  path: Array<number | string>,
) => {
  diagnostics.push({ code, message, path })
}

const unsupportedSection = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
): UnsupportedCampaignSection => {
  const sourceBlockType = readBlockType(block)
  diagnostic(
    diagnostics,
    'unsupported-section',
    `Unsupported Campaign Template block: ${sourceBlockType}`,
    ['pageSections', index],
  )

  return {
    id: readId(block.id, `unsupported-${index}`),
    kind: 'unsupported',
    sourceBlockType,
  }
}

const mapHero = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
): CampaignPageSection => {
  const headline = readString(block.headline)
  if (!headline) {
    diagnostic(diagnostics, 'missing-content', 'Hero is missing headline.', ['pageSections', index])
  }

  const images = readBlocks(block, ['images'])
  const firstImage = images.find(isRecord)

  return {
    id: readId(block.id, `hero-${index}`),
    kind: 'hero',
    headline: headline ?? '',
    subtitle: readString(block.subHeadline),
    backgroundImage: firstImage ? readMedia(firstImage.image) : null,
  }
}

const mapNavigationBanner = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
): CampaignPageSection => {
  const navItems = readBlocks(block, ['navItems']).filter(isRecord)
  if (navItems.length === 0) {
    diagnostic(diagnostics, 'missing-content', 'Navigation banner has no configured nav items.', [
      'pageSections',
      index,
      'navItems',
    ])
  }

  return {
    id: readId(block.id, `quick-nav-${index}`),
    kind: 'navigation-banner',
    items: navItems.map((item, itemIndex) => {
      const elements = readBlocks(item, ['navItemElements']).filter(isRecord)
      const titleElement = elements.find((element) => readBlockType(element) === 'nav-itm-ttls')
      const iconElement = elements.find((element) => readBlockType(element) === 'nav-itm-icn')
      const urlElement = elements.find((element) => readBlockType(element) === 'nav-itm-url')
      const titles = titleElement ? readBlocks(titleElement, ['titles']).filter(isRecord) : []
      const mainTitle =
        titles
          .map((title) => readText(title.mainTitle) ?? readText(title.subTitle))
          .find(Boolean) ?? null
      const anchorId = readString(item.anchorId)
      const url = urlElement ? readString(urlElement.url) : null
      const label = mainTitle ?? readText(item.label) ?? readText(item.name) ?? ''

      if (!label) {
        diagnostic(diagnostics, 'missing-content', 'Navigation item is missing label text.', [
          'pageSections',
          index,
          'navItems',
          itemIndex,
        ])
      }

      return {
        icon: iconElement ? readMedia(iconElement.icon) : null,
        id: readId(item.id, `nav-${index}-${itemIndex}`),
        label,
        target: url ?? (anchorId ? `#${anchorId}` : null),
      }
    }),
  }
}

const mapCta = (
  block: UnknownRecord,
  fallbackId: string,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignCta[] => {
  const blockType = readBlockType(block)

  if (blockType === 'cta-group') {
    return readBlocks(block, ['ctas'])
      .filter(isRecord)
      .map((cta, index) => {
        const label = readString(cta.text) ?? ''
        if (!label) {
          diagnostic(diagnostics, 'missing-content', 'CTA is missing label text.', [...path, index])
        }

        return {
          disabled: Boolean(cta.disabled),
          id: readId(cta.id, `${fallbackId}-cta-${index}`),
          label,
          target: readString(cta.target),
          variant: readString(cta.ctaType) === 'link' ? 'text' : 'primary',
        }
      })
  }

  if (blockType === 'cta') {
    return readBlocks(block, ['ctaBlocks'])
      .filter(isRecord)
      .flatMap((ctaBlock, index) => {
        if (readBlockType(ctaBlock) !== 'cta-button') return []
        const label = readString(ctaBlock.ctaText) ?? ''
        if (!label) {
          diagnostic(diagnostics, 'missing-content', 'CTA button is missing label text.', [
            ...path,
            'ctaBlocks',
            index,
          ])
        }

        return [
          {
            id: readId(ctaBlock.id, `${fallbackId}-button-${index}`),
            label,
            target: readString(ctaBlock.url),
            variant: 'primary' as const,
          },
        ]
      })
  }

  return []
}

const mapPromoCard = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignPromoCardBlock => {
  const cardSections = readBlocks(block, ['cardSections', 'CardSections', 'Card Sections']).filter(
    isRecord,
  )
  const content = cardSections.find((section) => readBlockType(section) === 'prm-crd-cnt')
  const media = cardSections.find((section) => readBlockType(section) === 'prm-crd-img')
  const ctas = cardSections.flatMap((section, sectionIndex) =>
    mapCta(section, `promo-card-${index}`, diagnostics, [...path, 'cardSections', sectionIndex]),
  )
  const title = content ? readString(content.title) : null

  if (!title) {
    diagnostic(diagnostics, 'missing-content', 'Promo card is missing title.', path)
  }

  return {
    ctas,
    description: content ? readText(content.description) : null,
    id: readId(block.id, `promo-card-${index}`),
    image: media ? readMedia(media.image) : readMedia(block.backgroundImage),
    kind: 'promo-card',
    title: title ?? `Promo card ${index + 1}`,
  }
}

const mapBenefitCard = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignBenefitCardBlock => {
  const header = isRecord(block.header) ? block.header : {}
  const body = isRecord(block.body) ? block.body : {}
  const bodySections = readBlocks(body, ['bodySections']).filter(isRecord)
  const icon = bodySections.find((section) => readBlockType(section) === 'bnft-crd-icon')
  const cta = isRecord(body.cta)
    ? mapCta(
        { ...body.cta, blockType: 'cta-group', ctas: [body.cta] },
        `benefit-${index}`,
        diagnostics,
        [...path, 'body', 'cta'],
      )
    : []
  const title = readText(header.title)

  if (!title) {
    diagnostic(diagnostics, 'missing-content', 'Benefit card is missing title.', path)
  }

  return {
    ctas: cta,
    description: readText(body.content),
    id: readId(block.id, `benefit-card-${index}`),
    image: icon ? readMedia(icon.icon) : null,
    kind: 'benefit-card',
    subtitle: readText(header.subtitle) ?? readText(header.eyebrow),
    title: title ?? `Benefit card ${index + 1}`,
  }
}

const mapCouponCard = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignCouponCardBlock => {
  const content = readBlocks(block, ['couponCardContent']).filter(isRecord)
  const amountBlock = content.find((section) => readBlockType(section) === 'cpn-crd-amt')
  const labelBlock = content.find((section) => readBlockType(section) === 'cpn-crd-lbl')
  const descriptionBlock = content.find((section) => readBlockType(section) === 'cpn-crd-desc')
  const amount = amountBlock ? readString(amountBlock.amount) : null

  if (!amount) {
    diagnostic(diagnostics, 'missing-content', 'Coupon card is missing amount.', path)
  }

  const currency = amountBlock ? readString(amountBlock.currency) : null

  return {
    amount: amount ?? '',
    currencySymbol: currency ? (currencySymbols[currency] ?? currency) : null,
    id: readId(block.id, `coupon-${index}`),
    kind: 'coupon-card',
    label: labelBlock ? readText(labelBlock.label) : null,
    threshold: amountBlock
      ? readText(amountBlock.description)
      : readText(descriptionBlock?.description),
  }
}

const mapPromoHeader = (
  header: UnknownRecord | undefined,
  index: number,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignPromoHeaderBlock => {
  const titleBlocks = header ? readBlocks(header, ['titleBlocks']).filter(isRecord) : []
  const titleBlock = titleBlocks.find((block) => readBlockType(block) === 'prm-hdr-ttl')
  const subtitleBlock = titleBlocks.find((block) => readBlockType(block) === 'prm-hdr-sub')
  const titleGroup = titleBlock && isRecord(titleBlock.titleGroup) ? titleBlock.titleGroup : null
  const subtitleGroup =
    subtitleBlock && isRecord(subtitleBlock.subtitleGroup) ? subtitleBlock.subtitleGroup : null
  const title = titleGroup ? readString(titleGroup.title) : null

  if (!title) {
    diagnostic(diagnostics, 'missing-content', 'Promo header is missing title.', path)
  }

  return {
    backgroundImage: header ? readMedia(header.backgroundImage) : null,
    id: header ? readId(header.id, `promo-header-${index}`) : `promo-header-${index}`,
    icon: titleGroup ? readMedia(titleGroup.icon) : null,
    kind: 'promo-header',
    subtitle: subtitleGroup ? readString(subtitleGroup.subtitle) : null,
    title: title ?? `Campaign offer ${index + 1}`,
  }
}

const mapDisclaimer = (block: UnknownRecord, index: number): CampaignDisclaimerBlock => ({
  id: readId(block.id, `disclaimer-${index}`),
  kind: 'disclaimer',
  heading: readString(block.heading),
  body: readText(block.body) ?? readText(block.disclaimerBody),
})

const mapPromoImage = (block: UnknownRecord, index: number): CampaignPromoImageBlock => ({
  id: readId(block.id, `promo-image-${index}`),
  kind: 'promo-image',
  image: readMedia(block.image),
})

const mapPromoTabs = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignPromoTabsBlock => {
  const tabs = readBlocks(block, ['tabs']).filter(isRecord)
  const firstTab = tabs[0]
  const tabSections = firstTab
    ? readBlocks(firstTab, [
        'tabContainerSections',
        'Tabcontainersections',
        'Tab container sections',
      ]).filter(isRecord)
    : []
  const titleBlock = tabSections.find((section) => readBlockType(section) === 'tab-cnt-ttls')
  const mapTabCards = (tab: UnknownRecord, tabIndex: number): CampaignPromoCardBlock[] => {
    const sections = readBlocks(tab, [
      'tabContainerSections',
      'Tabcontainersections',
      'Tab container sections',
    ]).filter(isRecord)
    const titleBlocks = sections.filter((section) => readBlockType(section) === 'tab-cnt-ttls')
    const imageBlocks = sections.filter((section) => readBlockType(section) === 'prm-tabs-img')
    const imageCards = imageBlocks.map((imageBlock, imageIndex): CampaignPromoCardBlock => {
      const pairedTitle = titleBlocks[imageIndex] ?? titleBlocks[0]
      const title = pairedTitle ? readString(pairedTitle.title) : null

      if (!title) {
        diagnostic(diagnostics, 'missing-content', 'Promo tab image is missing title content.', [
          ...path,
          'tabs',
          tabIndex,
          'tabContainerSections',
          imageIndex,
        ])
      }

      return {
        id: readId(imageBlock.id, `promo-tabs-image-${index}-${tabIndex}-${imageIndex}`),
        kind: 'promo-card',
        title: title ?? `Promo tab card ${imageIndex + 1}`,
        description: pairedTitle ? readText(pairedTitle.subtitle) : null,
        image: readMedia(imageBlock.image),
      }
    })
    const promoCards = sections.flatMap((section, sectionIndex) =>
      readBlockType(section) === 'promo-card'
        ? [
            mapPromoCard(section, sectionIndex, diagnostics, [
              ...path,
              'tabs',
              tabIndex,
              'tabContainerSections',
              sectionIndex,
            ]),
          ]
        : [],
    )

    return [...imageCards, ...promoCards]
  }
  const tabModels = tabs.map((tab, tabIndex) => ({
    id: readId(tab.id, `tab-${index}-${tabIndex}`),
    label: readString(tab.label) ?? `Tab ${tabIndex + 1}`,
    target: readString(tab.target),
    cards: mapTabCards(tab, tabIndex),
  }))

  return {
    id: readId(block.id, `promo-tabs-${index}`),
    kind: 'promo-tabs',
    title: titleBlock ? readString(titleBlock.title) : null,
    tabs: tabModels,
    cards: tabModels[0]?.cards ?? [],
  }
}

const inferPromoContentLayout = (
  sections: CampaignPromoContentChildBlock[],
  ctas: CampaignCta[],
): CampaignPromoContentBlock['layout'] => {
  if (sections.some((section) => section.kind === 'promo-tabs')) return 'destination-guide'
  const couponCount = sections.filter((section) => section.kind === 'coupon-card').length
  const hasPromoImage = sections.some((section) => section.kind === 'promo-image')

  if ((hasPromoImage && couponCount > 0) || (couponCount === 1 && ctas.length > 0)) {
    return 'feature'
  }
  if (couponCount > 0) return 'coupon-grid'
  if (
    sections.some((section) => section.kind === 'promo-card') ||
    sections.some((section) => section.kind === 'benefit-card')
  ) {
    return 'offer-stack'
  }

  return 'auto'
}

const mapPromoContent = (
  block: UnknownRecord,
  contentIndex: number,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignPromoContentBlock => {
  const rawSections = readBlocks(block, [
    'promoContentSections',
    'PromoContentSections',
    'Promo Content Sections',
  ]).filter(isRecord)
  const sections = rawSections.flatMap(
    (section, sectionIndex): CampaignPromoContentChildBlock[] => {
      switch (readBlockType(section)) {
        case 'benefit-card':
          return [mapBenefitCard(section, sectionIndex, diagnostics, [...path, sectionIndex])]
        case 'coupon-card':
          return [mapCouponCard(section, sectionIndex, diagnostics, [...path, sectionIndex])]
        case 'disclaimer':
          return [mapDisclaimer(section, sectionIndex)]
        case 'promo-card':
          return [mapPromoCard(section, sectionIndex, diagnostics, [...path, sectionIndex])]
        case 'promo-image':
          return [mapPromoImage(section, sectionIndex)]
        case 'promo-tabs':
          return [mapPromoTabs(section, sectionIndex, diagnostics, [...path, sectionIndex])]
        default:
          return []
      }
    },
  )
  const ctas = readBlocks(block, ['ctaGroup']).flatMap((ctaBlock, ctaIndex) =>
    isRecord(ctaBlock)
      ? mapCta(ctaBlock, `promo-content-${contentIndex}`, diagnostics, [
          ...path,
          'ctaGroup',
          ctaIndex,
        ])
      : [],
  )

  return {
    id: readId(block.id, `promo-content-${contentIndex}`),
    kind: 'promo-content',
    backgroundImage: readMedia(block.backgroundImage),
    ctas,
    layout: inferPromoContentLayout(sections, ctas),
    sections,
  }
}

const mapPromoFooter = (
  block: UnknownRecord,
  footerIndex: number,
  diagnostics: MappingDiagnostic[],
  path: Array<number | string>,
): CampaignPromoFooterBlock => {
  const rawSections = readBlocks(block, ['promoFooterSections']).filter(isRecord)
  const disclaimers = rawSections.filter((section) => readBlockType(section) === 'disclaimer')
  const ctas = rawSections.flatMap((section, sectionIndex) =>
    mapCta(section, `promo-footer-${footerIndex}`, diagnostics, [...path, sectionIndex]),
  )

  return {
    id: readId(block.id, `promo-footer-${footerIndex}`),
    kind: 'promo-footer',
    ctas,
    note:
      disclaimers
        .map((section) => readText(section.body) ?? readString(section.heading))
        .find(Boolean) ?? null,
  }
}

const hasPromoFooterContent = (footer: CampaignPromoFooterBlock): boolean =>
  Boolean(footer.note || footer.ctas?.length)

const mapPromoBanner = (
  block: UnknownRecord,
  index: number,
  diagnostics: MappingDiagnostic[],
): CampaignPageSection => {
  const sections = readBlocks(block, [
    'promoBannerSections',
    'PromoBannerSections',
    'Promo Banner Sections',
  ])
  const sectionBlocks = sections.filter(isRecord)
  const mappedSections: CampaignPromoBannerBlock['sections'] = sectionBlocks.flatMap(
    (section, sectionIndex): CampaignPromoBannerBlock['sections'] => {
      switch (readBlockType(section)) {
        case 'promo-content':
          return [
            mapPromoContent(section, sectionIndex, diagnostics, [
              'pageSections',
              index,
              'promoBannerSections',
              sectionIndex,
              'promoContentSections',
            ]),
          ]
        case 'promo-footer': {
          const footer = mapPromoFooter(section, sectionIndex, diagnostics, [
            'pageSections',
            index,
            'promoBannerSections',
            sectionIndex,
            'promoFooterSections',
          ])

          return hasPromoFooterContent(footer) ? [footer] : []
        }
        case 'promo-header':
          return [
            mapPromoHeader(section, index, diagnostics, [
              'pageSections',
              index,
              'promoBannerSections',
              sectionIndex,
            ]),
          ]
        default:
          return []
      }
    },
  )

  if (!mappedSections.some((section) => section.kind === 'promo-content')) {
    diagnostic(
      diagnostics,
      'unsupported-shape',
      'Promo banner has no supported promo content block yet.',
      ['pageSections', index],
    )
  }

  return {
    id: readId(block.id, `promo-banner-${index}`),
    kind: 'promo-banner',
    sections: mappedSections,
  }
}

const mapFooter = (block: UnknownRecord, index: number): CampaignPageSection => {
  const footerSections = readBlocks(block, ['footerSections']).filter(isRecord)
  const logoSection = footerSections.find((section) => readBlockType(section) === 'footer-image')
  const markSection = footerSections.find(
    (section) => readBlockType(section) === 'footer-background-image',
  )

  return {
    id: readId(block.id, `footer-${index}`),
    kind: 'footer',
    logo: logoSection ? readMedia(logoSection.image) : null,
    mark: markSection ? readMedia(markSection.backgroundImage) : null,
  }
}

export const campaignTemplateToViewModel = (source: unknown): CampaignPageViewModel => {
  const doc = isRecord(source) ? source : {}
  const diagnostics: MappingDiagnostic[] = []
  const sections = readBlocks(doc, ['pageSections'])

  const mappedSections: CampaignPageSection[] = sections.filter(isRecord).map((block, index) => {
    switch (readBlockType(block)) {
      case 'hero':
        return mapHero(block, index, diagnostics)
      case 'navigation-banner':
        return mapNavigationBanner(block, index, diagnostics)
      case 'promo-banner':
        return mapPromoBanner(block, index, diagnostics)
      case 'footer':
        return mapFooter(block, index)
      default:
        return unsupportedSection(block, index, diagnostics)
    }
  })

  return {
    id: readId(doc.id, 'campaign-template'),
    slug: readString(doc.slug) ?? '',
    title: readString(doc.title) ?? '',
    theme: {
      pageBackgroundColor: readString(doc.backgroundColor),
    },
    assets: {
      primaryLogo: null,
      footerLogo: null,
      footerMark: null,
    },
    sections: mappedSections,
    diagnostics: diagnostics.length ? diagnostics : undefined,
  }
}
