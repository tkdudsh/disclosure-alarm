import { StyleSheet } from 'react-native';

import { space } from '../theme';
import Txt from './Txt';

// Why: 불러오는 중·없음·오류를 모두 같은 회색 한 줄로 보여 준다
export default function StatusLine({ text }) {
  return (
    <Txt tone="sub" style={styles.line}>
      {text}
    </Txt>
  );
}

const styles = StyleSheet.create({
  line: { paddingVertical: space.lg },
});
