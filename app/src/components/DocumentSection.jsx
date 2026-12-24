import { useCallback } from 'react';

import { getText } from '../api/client';
import { useRequest } from '../hooks/useRequest';
import { documentErrorMessage } from '../utils/disclosure';
import DocumentView from './DocumentView';
import SectionHeader from './SectionHeader';
import StatusLine from './StatusLine';
import TextButton from './TextButton';

// Why: WebView가 주소를 직접 열면 오류 code를 알 수 없어서, 앱이 먼저 받아 html로 넣는다
export default function DocumentSection({ rceptNo }) {
  const original = useRequest(useCallback(() => getText(`/api/disclosures/${rceptNo}/document`), [rceptNo]));
  const failure = original.error ? documentErrorMessage(original.error.code) : null;

  return (
    <>
      <SectionHeader title="공시 원문" />
      {failure ? <StatusLine text={failure.text} /> : null}
      {failure?.retry ? <TextButton label="다시 시도" onPress={original.retry} /> : null}
      {!failure && !original.data ? <StatusLine text="원문 불러오는 중…" /> : null}
      {original.data ? <DocumentView html={original.data} /> : null}
    </>
  );
}
