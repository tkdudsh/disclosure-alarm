import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { createNativeStackNavigator } from '@react-navigation/native-stack';

import TabBar from '../components/TabBar';
import AddStockScreen from '../screens/AddStockScreen';
import DisclosureDetailScreen from '../screens/DisclosureDetailScreen';
import HomeScreen from '../screens/HomeScreen';
import MyStocksScreen from '../screens/MyStocksScreen';
import SettingsScreen from '../screens/SettingsScreen';
import StockDetailScreen from '../screens/StockDetailScreen';

const Stack = createNativeStackNavigator();
const Tab = createBottomTabNavigator();

function Tabs() {
  return (
    // Why: tabBar에 우리 컴포넌트를 넘기면 기본 탭 바는 그려지지 않는다
    <Tab.Navigator tabBar={(props) => <TabBar {...props} />} screenOptions={{ headerShown: false }}>
      <Tab.Screen name="Home" component={HomeScreen} options={{ title: '홈' }} />
      <Tab.Screen name="MyStocks" component={MyStocksScreen} options={{ title: '내 종목' }} />
      <Tab.Screen name="Settings" component={SettingsScreen} options={{ title: '설정' }} />
    </Tab.Navigator>
  );
}

export default function RootNavigator() {
  return (
    // Why: 탭을 스택 안에 넣어 두면 나중에 상세 화면이 탭 바를 덮으며 위로 쌓일 수 있다
    <Stack.Navigator screenOptions={{ headerShown: false }}>
      <Stack.Screen name="Tabs" component={Tabs} />
      <Stack.Screen name="AddStock" component={AddStockScreen} />
      <Stack.Screen name="StockDetail" component={StockDetailScreen} />
      <Stack.Screen name="DisclosureDetail" component={DisclosureDetailScreen} />
    </Stack.Navigator>
  );
}
