package io.github.tkdudsh.disclosure_server.classifier;

// Why: 공시 제목을 조각으로 나눈 결과. 사전 조회와 등급 보정에 필요한 것만 담는다
public record ParsedTitle(
        String formKey,      // 사전 조회 키: 꼬리표·메모를 떼고 공백·가운뎃점을 지운 서식명
        String baseForm,     // formKey의 첫 괄호 앞부분 (2차 조회용)
        boolean amended,     // 접두어에 "정정"이 있음
        boolean subsidiary,  // 자회사·종속회사 공시
        String memo          // 공백 2칸 이상 뒤에 붙은 메모. 없으면 null
) { }