import { useMemo, useState } from 'react';
import { Linking, StyleSheet } from 'react-native';
import { WebView } from 'react-native-webview';

import { BASE_URL } from '../api/client';
import { size } from '../theme';
import { isExternalLink } from '../utils/disclosure';

// Why: 원문 내용의 높이를 재서 앱에 알려 준다. 내용이나 폭이 바뀌면 다시 보낸다
// Why: 좌우 여백은 화면이 이미 갖고 있어서 원문 쪽 여백은 없앤다
const MEASURE = `
(function () {
  var style = document.createElement('style');
  style.textContent = 'body { padding-left: 0; padding-right: 0; }';
  document.head.appendChild(style);
  function send() {
    window.ReactNativeWebView.postMessage(String(Math.ceil(document.body.getBoundingClientRect().height)));
  }
  if (window.ResizeObserver) { new ResizeObserver(send).observe(document.body); }
  window.addEventListener('load', send);
  window.addEventListener('resize', send);
  send();
})();
true;
`;

export default function DocumentView({ html }) {
  const [height, setHeight] = useState(size.touch);
  // Why: 높이가 바뀌어 다시 그릴 때마다 새 객체를 넘기면 원문을 처음부터 다시 읽을 수 있다
  const source = useMemo(() => ({ html, baseUrl: BASE_URL }), [html]);

  const onShouldStartLoad = ({ url }) => {
    if (!isExternalLink(url, BASE_URL)) return true;
    Linking.openURL(url).catch(() => {}); // Why: 열 수 있는 앱이 없어도 앱이 죽지 않게 한다
    return false;
  };

  return (
    <WebView
      style={[styles.web, { height }]}
      source={source}
      injectedJavaScript={MEASURE}
      onMessage={(e) => {
        const next = Number(e.nativeEvent.data);
        if (next > 0) setHeight(next);
      }}
      // Why: 모든 주소를 아래 함수가 판단하게 해서 WebView 안에서 다른 곳으로 이동하지 않게 한다
      originWhitelist={['*']}
      onShouldStartLoadWithRequest={onShouldStartLoad}
      setSupportMultipleWindows={false}
      // Why: 위아래 스크롤은 화면 전체가 하고, 넓은 표의 가로 스크롤만 원문 안에서 한다
      scrollEnabled={false}
      nestedScrollEnabled
      showsVerticalScrollIndicator={false}
    />
  );
}

const styles = StyleSheet.create({
  // Why: 높이를 직접 정하므로 flex로 늘어나지 않게 한다
  web: { flex: 0 },
});
