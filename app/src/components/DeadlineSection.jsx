import DeadlineRow from './DeadlineRow';
import SectionHeader from './SectionHeader';
import StatusLine from './StatusLine';

// Why: items가 null이면 아직 못 받은 것, 빈 배열이면 받았는데 해당하는 마감이 없는 것이다
export default function DeadlineSection({ items, error, withinDays, onPressItem }) {
  return (
    <>
      <SectionHeader title="마감 임박" caption={`${withinDays}일 이내`} />
      {error ? <StatusLine text={error} /> : null}
      {!error && !items ? <StatusLine text="불러오는 중…" /> : null}
      {items?.length === 0 ? <StatusLine text={`${withinDays}일 안에 마감되는 일이 없어요`} /> : null}
      {items?.map((item) => (
        <DeadlineRow key={item.rceptNo} item={item} onPress={() => onPressItem(item.rceptNo)} />
      ))}
    </>
  );
}
