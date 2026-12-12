'use client';
import { useCallback, type ReactNode } from 'react';
import { Link } from 'react-scroll';
import AccountIcon from '../../atoms/AccountIcon';
import ArrowDown from '../../atoms/ArrowDown';
import BuyPointsIcon from '../../atoms/BuyPoints';
import CarRentalIcon from '../../atoms/CarRentalIcon';
import { extractPlainTextLinesFromLexicalPayload } from '../../utils';
import { parseBannerBlackItemAnchor, type NavigationBannerItem } from './utils';
import styles from './Component.module.scss';
import { HouseIcon } from '../../atoms/Icons/House';
import { pushTrackingBlock } from '../../atoms/Tracking/Component';

function navigationItemIcon(label: string): ReactNode {
  switch (label) {
    case '出行礼遇':
      return <CarRentalIcon />;
    case '出行赚分':
      return <BuyPointsIcon />;
    case '会籍直通':
      return <AccountIcon />;
    case '住享升阶':
      return <HouseIcon width={24} height={24} />;
    default:
      return null;
  }
}

export const NavBannerItemRender = (payload: {
  item: NavigationBannerItem;
  offset: number;
  onActive?: (item: NavigationBannerItem) => void;
}) => {
  const { item, offset, onActive } = payload;
  const anchorItem = parseBannerBlackItemAnchor(item);
  if (!anchorItem) return null;
  const { label, anchorUrl } = anchorItem;
  const descriptionLines = extractPlainTextLinesFromLexicalPayload(
    item.description
  )
    .map((s) => s.trim())
    .filter(Boolean);
  const icon = navigationItemIcon(label);
  const itemBody = (
    <div className={styles.itemBody}>
      {icon && <span className={styles.iconWrap}>{icon}</span>}
      <span className={styles.itemLabel}>{label}</span>
      {descriptionLines.length > 0 && (
        <span className={styles.itemDescription}>
          {descriptionLines.map((line, i) => (
            <span
              key={`${item.id ?? label}-desc-${i}`}
              className={styles.descriptionLine}
            >
              {line}
            </span>
          ))}
        </span>
      )}
      <span className={styles.arrowWrap} aria-hidden>
        <ArrowDown fill="rgba(255, 141, 107, 1)" />
      </span>
    </div>
  );
  const onAnchorClick = useCallback(() => {
    if (item.tracking) {
      pushTrackingBlock({ ...item.tracking, label });
    }
  }, [item, label]);
  return (
    <li key={item.id ?? label} className={styles.item}>
      {anchorUrl ? (
        <Link
          className={styles.link}
          to={anchorUrl}
          offset={offset}
          smooth={true}
          duration={200}
          spy={true}
          onClick={onAnchorClick}
          onSetActive={() => onActive?.(item)}
        >
          {itemBody}
        </Link>
      ) : (
        <span className={styles.itemInactive}>{itemBody}</span>
      )}
    </li>
  );
};
