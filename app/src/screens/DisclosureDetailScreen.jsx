import { useCallback } from 'react';
import { Linking, StyleSheet, View } from 'react-native';

import { getJson } from '../api/client';
import DocumentSection from '../components/DocumentSection';
import Header from '../components/Header';
import ListRow from '../components/ListRow';
import OutlineButton from '../components/OutlineButton';
import Screen from '../components/Screen';
import SectionHeader from '../components/SectionHeader';
import StatusLine from '../components/StatusLine';
import TextButton from '../components/TextButton';
import Txt from '../components/Txt';
import { useRequest } from '../hooks/useRequest';
import { space, urgentDays } from '../theme';
import { dDay, formatDDay, formatMonthDay } from '../utils/date';
import { detailTitle, formatDateRange, scheduleLabel } from '../utils/disclosure';

export default function DisclosureDetailScreen({ route, navigation }) {
  const { rceptNo } = route.params;
  const { data, error, retry } = useRequest(useCallback(() => getJson(`/api/disclosures/${rceptNo}`), [rceptNo]));

  return (
    <Screen bottomInset>
      <Header
        caption={data ? `${data.corpName} · 접수일 ${formatMonthDay(data.rceptDate)}` : undefined}
        title={detailTitle(data?.title)}
        onBack={() => navigation.goBack()}
      />
      {error ? (
        <>
          <StatusLine text={error.code === 'HTTP_404' ? '없는 공시예요' : error.message} />
          <TextButton label="다시 시도" onPress={retry} />
        </>
      ) : null}
      {!error && !data ? <StatusLine text="불러오는 중…" /> : null}
      {data ? <Detail data={data} rceptNo={rceptNo} /> : null}
    </Screen>
  );
}

function Detail({ data, rceptNo }) {
  return (
    <>
      <View style={styles.explanation}>
        <Txt variant="title">{data.summary}</Txt>
        <Txt>{data.action}</Txt>
        {data.caution ? (
          <Txt variant="caption" tone="sub">
            {data.caution}
          </Txt>
        ) : null}
        {data.deadline ? <DeadlineLine deadline={data.deadline} /> : null}
        {data.detailed ? null : (
          <Txt tone="sub">제목만 보고 만든 설명이에요. 정확한 내용은 아래 원문에서 확인하세요.</Txt>
        )}
      </View>

      {data.schedules.length > 0 ? (
        <View style={styles.section}>
          <SectionHeader title="일정" />
          {data.schedules.map((schedule) => (
            <ListRow
              key={schedule.kind}
              lead={<Txt>{scheduleLabel(schedule.kind)}</Txt>}
              right={
                <Txt num>
                  {formatDateRange(schedule.startDate, schedule.endDate)}
                  {schedule.computed ? <Txt tone="sub"> (예상)</Txt> : null}
                </Txt>
              }
            />
          ))}
        </View>
      ) : null}

      <View style={styles.section}>
        <DocumentSection rceptNo={rceptNo} />
      </View>

      {/* Why: 원문을 못 받아도 DART에서는 볼 수 있어야 해서 원문 결과와 상관없이 둔다 */}
      <OutlineButton
        label="DART에서 열기"
        icon="external-link"
        style={styles.section}
        onPress={() => Linking.openURL(data.dartUrl).catch(() => {})}
      />
    </>
  );
}

function DeadlineLine({ deadline }) {
  const days = dDay(deadline);
  if (days < 0) {
    return (
      <Txt tone="sub" num>
        {`마감 지남 ${formatMonthDay(deadline)}`}
      </Txt>
    );
  }
  return (
    <Txt variant="bodyStrong" num>
      {`마감 ${formatMonthDay(deadline)} · `}
      <Txt variant="bodyStrong" tone={days <= urgentDays ? 'accent' : 'text'} num>
        {formatDDay(days)}
      </Txt>
    </Txt>
  );
}

const styles = StyleSheet.create({
  explanation: { gap: space.sm },
  section: { marginTop: space.section },
});
