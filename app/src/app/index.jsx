import {useEffect, useState} from 'react';
import {Text, View} from 'react-native';

// Why: 폰에서는 localhost가 폰 자신이라, PC의 내부 IP로 서버를 부른다
// Why: 지금은 연결 확인용이라 직접 적고, 2단계에서 환경설정으로 옮긴다
const API_URL= 'http://192.168.0.92:8080';

export default function HomeScreen(){
  //why: 서버 응답을 받기 전에도 화면에 뭔가 보여야해서 초기값을 둔다
  const [status, setStatus] = useState('확인 중...');

  //why: 화면이 처음 뜨는 순간 한 번만 서버에 물어본다.(빈 배열[])

  useEffect(()=>{

    const checkHealth= async ()=>{
      try{
        const res= await fetch(`${API_URL}/api/health`);
        const data=await res.json();
        setStatus(data.status)
      }
      catch(err){
        setStatus('연결 실패' + err.message);
      }
    };
    checkHealth();
  },[]);

  return (
      <View style={{flex:1,justifyContent: 'center', alignItems: 'center'}}>
        <Text>서버 상태: {status}</Text>

      </View>
  );

}