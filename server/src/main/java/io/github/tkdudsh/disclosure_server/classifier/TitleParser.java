package io.github.tkdudsh.disclosure_server.classifier;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Why: 제목 나누기 규칙을 한 곳에 모은다. 저장하는 값이 없어서 static 메서드로 둔다
public final class TitleParser {

    // Why: 제목 앞의 [기재정정][첨부추가] 같은 대괄호 묶음
    private static final Pattern PREFIX = Pattern.compile("^(\\s*\\[[^\\]]*\\])+");
    // Why: 제목 맨 끝의 괄호 하나 "(…)"
    private static final Pattern LAST_PAREN = Pattern.compile("\\(([^()]*)\\)\\s*$");
    // Why: 서식명이 아니라 덧붙은 정보. 공백·가운뎃점을 지운 모양으로 비교한다
    private static final List<String> TAGS = List.of(
            "자회사의주요경영사항", "종속회사의주요경영사항", "자율공시", "안내공시", "공정공시");

    private TitleParser() { }

    public static ParsedTitle parse(String reportNm) {
        String rest = reportNm == null ? "" : reportNm.trim();

        // 1) 접두어: 떼어 내고, "정정"이 있으면 표시
        boolean amended = false;
        Matcher prefix = PREFIX.matcher(rest);
        if (prefix.find()) {
            amended = prefix.group().contains("정정");
            rest = rest.substring(prefix.end()).trim();
        }

        // 2) 메모: DART는 제목 뒤에 공백을 여러 칸 두고 메모를 붙인다
        String memo = null;
        String[] parts = rest.split("\\s{2,}", 2);
        if (parts.length == 2) {
            rest = parts[0];
            memo = parts[1].trim();
        }

        // 3) 꼬리표: 끝 괄호가 알려진 꼬리표면 떼어 내고, 다음 끝 괄호도 확인한다
        boolean subsidiary = false;
        Matcher last = LAST_PAREN.matcher(rest);
        while (last.find()) {
            String tag = normalize(last.group(1));
            if (!TAGS.contains(tag)) {
                break;   // Why: (유상증자결정)처럼 서식명의 일부인 괄호는 남긴다
            }
            if (tag.contains("자회사") || tag.contains("종속회사")) {
                subsidiary = true;
            }
            rest = rest.substring(0, last.start()).trim();
            last = LAST_PAREN.matcher(rest);
        }

        // 4) 서식 키
        String formKey = normalize(rest);
        int paren = formKey.indexOf('(');
        String baseForm = paren < 0 ? formKey : formKey.substring(0, paren);

        return new ParsedTitle(formKey, baseForm, amended, subsidiary, memo);
    }

    // Why: "주식교환ㆍ이전"과 "주식교환 이전"을 같은 글자로 만든다
    static String normalize(String text) {
        return text.replaceAll("[\\sㆍ·]", "");
    }
}