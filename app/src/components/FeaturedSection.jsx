import { Pressable, StyleSheet } from 'react-native';

import { size } from '../theme';
import { formatMonthDay } from '../utils/date';
import ListRow from './ListRow';
import SectionHeader from './SectionHeader';
import StatusLine from './StatusLine';
import Txt from './Txt';

export default function FeaturedSection({ items, error, moreError, hasNext, loadingMore, onMore, onPressItem }) {
  return (
    <>
      <SectionHeader title="주요 기업 공시" />
      {error ? <StatusLine text={error} /> : null}
      {!error && !items ? <StatusLine text="불러오는 중…" /> : null}
      {items?.length === 0 ? <StatusLine text="표시할 공시가 없어요" /> : null}
      {items?.map((item) => (
        <ListRow
          key={item.rceptNo}
          onPress={() => onPressItem(item.rceptNo)}
          lead={
            <Txt variant="caption" tone="sub" num>
              {formatMonthDay(item.rceptDate)}
            </Txt>
          }
        >
          {/* Why: 글자 안에 글자를 넣으면 회사 이름과 보고서명이 한 문단처럼 이어져 줄바꿈된다 */}
          <Txt numberOfLines={2}>
            {item.corpName} <Txt tone="sub">{item.reportName}</Txt>
          </Txt>
        </ListRow>
      ))}
      {moreError ? <StatusLine text={moreError} /> : null}
      {hasNext ? (
        <Pressable style={styles.more} onPress={onMore} disabled={loadingMore} accessibilityRole="button">
          <Txt variant="caption" tone="sub">
            {loadingMore ? '불러오는 중…' : '더 보기'}
          </Txt>
        </Pressable>
      ) : null}
    </>
  );
}

const styles = StyleSheet.create({
  more: { minHeight: size.touch, alignItems: 'center', justifyContent: 'center' },
});
