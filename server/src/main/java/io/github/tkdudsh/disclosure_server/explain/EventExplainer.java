package io.github.tkdudsh.disclosure_server.explain;

import io.github.tkdudsh.disclosure_server.calendar.DeadlineRules;
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.springframework.beans.factory.annotation.Autowired;   // 2-7b
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// 2-8: 저장된 사건·일정 → 사용자가 읽을 문장. 시장 등락 이야기는 쓰지 않는다
// Why: 내용은 사실만 짧게, 할 일은 "날짜까지 + 행동해야 + 결과"로 쓴다
@Component
public class EventExplainer {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final String NOTHING_TO_DO = "할 일 없음";

    private final DeadlineRules deadlines;   // 2-7b: 휴장일 표를 읽는 마감일 계산기
    private final Clock clock;

    // Why: 서버에서는 한국 시간으로 오늘을 정한다
    // 2-7b: 생성자가 두 개라 Spring이 쓸 쪽을 @Autowired로 알려 준다
    @Autowired
    public EventExplainer(DeadlineRules deadlines) {
        this(deadlines, Clock.system(SEOUL));
    }

    // Why: 테스트에서 오늘 날짜와 휴장일을 고정한다
    EventExplainer(DeadlineRules deadlines, Clock clock) {
        this.deadlines = deadlines;
        this.clock = clock;
    }

    // Why: 할 일 한 줄과 그 마감일을 같이 다룬다
    private record Action(String text, LocalDate deadline) {
    }

    public Explanation explain(String companyName, CorporateEvent event, List<EventSchedule> schedules) {
        LocalDate today = LocalDate.now(clock);
        // Why: 2-6e부터 같은 종류의 일정은 사건마다 하나뿐이다
        Map<ScheduleKind, EventSchedule> byKind = new EnumMap<>(ScheduleKind.class);
        for (EventSchedule s : schedules) {
            byKind.put(s.getKind(), s);
        }

        // Why: default를 두지 않는다. EventType이 늘면 컴파일 오류로 문장 빠뜨린 걸 바로 안다
        return switch (event.getType()) {
            case DIVIDEND -> dividend(companyName, event, byKind, today);
            case BONUS_ISSUE -> bonusIssue(companyName, event, byKind, today);
            case RIGHTS_OFFERING -> rightsOffering(companyName, event, byKind, today);
            case CAPITAL_REDUCTION -> capitalReduction(companyName, event, byKind, today);
            case MERGER, SPLIT, STOCK_EXCHANGE, BUSINESS_TRANSFER -> restructuring(companyName, event, byKind, today);
            case TENDER_OFFER -> tenderOffer(companyName, event, byKind, today);
            case CONVERTIBLE_BOND, EXCHANGEABLE_BOND -> bond(companyName, event, byKind, today);
        };
    }

    /** 상세 처리가 실패(FAILED)해도 제목만으로 알린다 */
    public Explanation fallback(String companyName, String reportName) {
        return new Explanation(title(companyName, "공시"), "'" + reportName + "' 공시",
                "자세한 내용은 원문에서 확인하세요", null, null);
    }

    // ---------- 종류별 ----------

    private Explanation dividend(String name, CorporateEvent e, Map<ScheduleKind, EventSchedule> s, LocalDate today) {
        Action a = byRecordDate(s.get(ScheduleKind.RECORD_DATE), today, "배당을 받을 수 있어요", "받을 수 있어요");
        if (e.getUnitPrice() != null) {
            return new Explanation(title(name, "현금배당"), "1주당 " + won(e.getUnitPrice()), a.text(), null, a.deadline());
        }
        if (e.getRatio() != null) {
            return new Explanation(title(name, "주식배당"), "1주당 " + plain(e.getRatio()) + "주" + per100(e.getRatio()),
                    a.text(), null, a.deadline());
        }
        return new Explanation(title(name, "배당"), "배당 내용은 원문에서 확인하세요", a.text(), null, a.deadline());
    }

    private Explanation bonusIssue(String name, CorporateEvent e, Map<ScheduleKind, EventSchedule> s, LocalDate today) {
        Action a = byRecordDate(s.get(ScheduleKind.RECORD_DATE), today, "받을 수 있어요", "받을 수 있어요");
        String summary = e.getRatio() != null
                ? "1주당 " + plain(e.getRatio()) + "주 무상 지급" + per100(e.getRatio())
                : "새 주식 무상 지급";
        return new Explanation(title(name, "무상증자"), summary, a.text(), null, a.deadline());
    }

    private Explanation rightsOffering(String name, CorporateEvent e, Map<ScheduleKind, EventSchedule> s, LocalDate today) {
        String title = title(name, "유상증자");
        // Why: 제3자배정·일반공모는 기존 주주가 할 일이 없다. 주식 수만 늘어난다
        if (e.getGrade() != Grade.DECISION) {
            String pct = percent(e.getNewShares(), e.getPrevShares());
            return new Explanation(title, "신주 발행" + (pct == null ? "" : " (주식 수 " + pct + "% 증가)"),
                    NOTHING_TO_DO, "주식 수가 늘어 지분 비율이 줄어들어요", null);
        }
        String summary = e.getUnitPrice() != null
                ? "1주당 " + won(e.getUnitPrice()) + "에 새 주식 청약 가능"
                : "새 주식 청약 가능 (발행가 미정)";
        Action a = byRecordDate(s.get(ScheduleKind.RECORD_DATE), today, "청약 권리가 생겨요", "청약 권리가 있어요");
        // Why: 매수 마감이 지났으면 다음 할 일은 청약이다
        EventSchedule sub = s.get(ScheduleKind.SUBSCRIPTION);
        if (a.deadline() == null && sub != null && !today.isAfter(end(sub))) {
            a = new Action(period(sub) + " 증권사에서 청약하세요", end(sub));
        }
        return new Explanation(title, summary, a.text(), "청약하지 않으면 지분 비율이 줄어들어요", a.deadline());
    }

    private Explanation capitalReduction(String name, CorporateEvent e, Map<ScheduleKind, EventSchedule> s, LocalDate today) {
        String summary = e.getRatio() != null ? "주식 수 " + rounded(e.getRatio()) + "% 감소" : "주식 수 감소";
        Action a = tradingHalt(s.get(ScheduleKind.TRADING_HALT), today);
        // Why: 유상·무상 감자를 규칙으로 가를 수 없다(2-5). 원문 확인을 권한다
        return new Explanation(title(name, "감자"), summary, a.text(),
                "감자 방식에 따라 영향이 달라요. 원문을 꼭 확인하세요", a.deadline());
    }

    private Explanation restructuring(String name, CorporateEvent e, Map<ScheduleKind, EventSchedule> s, LocalDate today) {
        String title = title(name, label(e.getType()));
        EventSchedule appraisal = s.get(ScheduleKind.APPRAISAL_RIGHT);
        // Why: 매수청구 가격과 기간이 있으면 반대하고 되팔 수 있다
        if (appraisal != null && e.getUnitPrice() != null) {
            String summary = "반대 주주는 1주당 " + won(e.getUnitPrice()) + "에 매수청구 가능";
            LocalDate end = end(appraisal);
            if (today.isAfter(end)) {
                return new Explanation(title, summary, "매수청구 기간이 끝났어요", null, null);
            }
            LocalDate broker = deadlines.brokerAppraisalDeadline(end);   // 2-7b
            LocalDate deadline = broker != null ? broker : end;
            EventSchedule meeting = s.get(ScheduleKind.MEETING);
            // Why: 주총 전에 반대 의사를 알린 주주만 매수청구할 수 있다
            String action = meeting != null && today.isAfter(meeting.getStartDate())
                    ? "주총 전 반대 의사를 알린 경우에만 " + day(deadline) + "까지 증권사에서 매수청구할 수 있어요"
                    : "주총 전 반대 의사를 알리고, " + day(deadline) + "까지 증권사에서 매수청구하세요";
            String caution = appraisal.isComputed()
                    ? "날짜는 예상이에요. 증권사마다 마감이 다를 수 있어요"
                    : "증권사마다 마감이 다를 수 있어요";
            return new Explanation(title, summary, action, caution, deadline);
        }
        Action a = tradingHalt(s.get(ScheduleKind.TRADING_HALT), today);
        return new Explanation(title, plainSummary(e.getType()), a.text(), null, a.deadline());
    }

    private Explanation tenderOffer(String name, CorporateEvent e, Map<ScheduleKind, EventSchedule> s, LocalDate today) {
        String title = title(name, "공개매수");
        String summary = e.getUnitPrice() != null ? "1주당 " + won(e.getUnitPrice()) + "에 공개매수" : "공개매수";
        EventSchedule period = s.get(ScheduleKind.TENDER_PERIOD);
        if (period == null) {
            return new Explanation(title, summary, "응모 기간은 원문에서 확인하세요", null, null);
        }
        LocalDate end = end(period);
        if (today.isAfter(end)) {
            return new Explanation(title, summary, "응모 기간이 끝났어요", null, null);
        }
        // Why: 응모 마감 시각은 증권사마다 달라 계산하지 않는다(2-7). 대신 주의로 알린다
        return new Explanation(title, summary, "팔려면 " + day(end) + "까지 증권사에서 응모하세요",
                "증권사마다 마감 시각이 달라요", end);
    }

    private Explanation bond(String name, CorporateEvent e, Map<ScheduleKind, EventSchedule> s, LocalDate today) {
        String kind = e.getType() == EventType.CONVERTIBLE_BOND ? "전환사채" : "교환사채";
        String title = title(name, kind);
        // Why: 공모·주주배정이면 나도 청약할 수 있다
        if (e.getGrade() == Grade.DECISION) {
            EventSchedule sub = s.get(ScheduleKind.SUBSCRIPTION);
            Action a = sub != null && !today.isAfter(end(sub))
                    ? new Action(period(sub) + " 증권사에서 청약하세요", end(sub))
                    : new Action(NOTHING_TO_DO, null);
            return new Explanation(title, kind + " 공모 청약 가능", a.text(), null, a.deadline());
        }
        if (e.getType() == EventType.EXCHANGEABLE_BOND) {
            return new Explanation(title, "교환사채 발행 (회사 보유 주식으로 교환)", NOTHING_TO_DO, null, null);
        }
        String pct = e.getRatio() == null ? "" : ". 모두 전환되면 주식 수 " + rounded(e.getRatio()) + "% 증가";
        String caution = e.getGrade() == Grade.RISK ? "새 주식이 많이 생기면 지분 비율이 줄어들어요" : null;
        return new Explanation(title, "전환사채 발행" + pct, NOTHING_TO_DO, caution, null);
    }

    // ---------- 공통 규칙 ----------

    // Why: 배당·무상증자·유상증자 공통. 기준일이 아니라 2-7의 매수 마감일로 알린다
    private Action byRecordDate(EventSchedule record, LocalDate today, String gain, String pastGain) {
        if (record == null) {
            return new Action("기준일은 원문에서 확인하세요", null);
        }
        LocalDate recordDate = record.getStartDate();
        LocalDate lastBuy = deadlines.lastBuyDay(recordDate);   // 2-7b
        if (lastBuy == null) {
            // Why: 휴장일 목록 밖이면 마감일을 지어내지 않는다
            if (today.isAfter(recordDate)) {
                return new Action("기준일(" + shortDay(recordDate) + ")이 지났어요", null);
            }
            return new Action("기준일은 " + day(recordDate) + "이에요. 매수 마감일은 증권사에서 확인하세요", recordDate);
        }
        if (today.isAfter(lastBuy)) {
            return new Action("매수 마감(" + shortDay(lastBuy) + ")이 지났어요. 그 전에 매수한 주식만 " + pastGain, null);
        }
        return new Action(day(lastBuy) + "까지 매수해야 " + gain, lastBuy);
    }

    // Why: 거래정지 기간에는 팔 수 없다. 끝났으면 할 일이 없다
    private Action tradingHalt(EventSchedule halt, LocalDate today) {
        if (halt == null || today.isAfter(end(halt))) {
            return new Action(NOTHING_TO_DO, null);
        }
        return new Action(period(halt) + " 거래정지. 이 기간에는 팔 수 없어요", halt.getStartDate());
    }

    private static String title(String companyName, String kind) {
        return companyName + " · " + kind;
    }

    private static String label(EventType type) {
        return switch (type) {
            case MERGER -> "합병";
            case SPLIT -> "분할";
            case STOCK_EXCHANGE -> "주식교환";
            case BUSINESS_TRANSFER -> "영업양도";
            default -> throw new IllegalArgumentException("구조 변경이 아님: " + type);
        };
    }

    private static String plainSummary(EventType type) {
        return switch (type) {
            case MERGER -> "다른 회사와 합병";
            case SPLIT -> "회사 분할";
            case STOCK_EXCHANGE -> "다른 회사 주식으로 교환";
            case BUSINESS_TRANSFER -> "사업 일부 양도";
            default -> throw new IllegalArgumentException("구조 변경이 아님: " + type);
        };
    }

    // ---------- 글자 모양 ----------

    private static LocalDate end(EventSchedule s) {
        return s.getEndDate() != null ? s.getEndDate() : s.getStartDate();
    }

    private static String period(EventSchedule s) {
        return s.getEndDate() == null ? day(s.getStartDate()) : day(s.getStartDate()) + "~" + day(s.getEndDate());
    }

    /** 2026-12-28 → "12월 28일(월)" */
    static String day(LocalDate d) {
        return shortDay(d) + "(" + d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.KOREAN) + ")";
    }

    /** 2026-12-28 → "12월 28일" */
    static String shortDay(LocalDate d) {
        return d.getMonthValue() + "월 " + d.getDayOfMonth() + "일";
    }

    /** 5500 → "5,500원" */
    static String won(long value) {
        return String.format("%,d원", value);
    }

    /** 0.0300000 → "0.03" */
    static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    /** 38.87386 → "38.9" */
    static String rounded(BigDecimal value) {
        return value.setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    // Why: "0.03주"는 감이 안 온다. 100주 기준으로 바꿔 보여 준다
    private static String per100(BigDecimal ratio) {
        return " (100주 보유 시 " + plain(ratio.multiply(BigDecimal.valueOf(100))) + "주)";
    }

    private static String percent(Long part, Long whole) {
        if (part == null || whole == null || whole == 0) {
            return null;
        }
        return rounded(BigDecimal.valueOf(part * 100).divide(BigDecimal.valueOf(whole), 1, RoundingMode.HALF_UP));
    }
}