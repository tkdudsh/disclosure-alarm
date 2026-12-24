import { urgentDays } from '../theme';
import { formatDDay, formatMonthDay } from '../utils/date';
import ListRow from './ListRow';
import Txt from './Txt';

// Why: 홈과 종목 상세의 마감 줄이 똑같아야 해서 하나로 만든다. item은 upcomingDeadlines의 결과다
export default function DeadlineRow({ item, onPress }) {
  return (
    <ListRow
      onPress={onPress}
      lead={
        <Txt variant="bodyStrong" tone={item.days <= urgentDays ? 'accent' : 'text'} num>
          {formatDDay(item.days)}
        </Txt>
      }
      right={
        <Txt variant="caption" tone="sub" num>
          {formatMonthDay(item.deadline)}
        </Txt>
      }
    >
      <Txt variant="bodyStrong">{item.corpName}</Txt>
      <Txt variant="caption" tone="sub" num>
        {`${item.kind} · ${item.summary}`}
      </Txt>
    </ListRow>
  );
}
