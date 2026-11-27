package Project.Dalmoa.domain.subscribe;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 자주 쓰는 구독 서비스 프리셋 (서비스별 대표 요금제 기준, 가격 변동 시 여기서 수정)
@Getter
@RequiredArgsConstructor
public enum SubscribePreset {
    // OTT
    NETFLIX("넷플릭스", 13500.0, Currency.KRW, Term.MONTH, SubCategory.OTT, null),
    YOUTUBE_PREMIUM("유튜브 프리미엄", 14900.0, Currency.KRW, Term.MONTH, SubCategory.OTT, null),
    TVING("티빙", 13500.0, Currency.KRW, Term.MONTH, SubCategory.OTT, null),
    WAVVE("웨이브", 10900.0, Currency.KRW, Term.MONTH, SubCategory.OTT, null),
    DISNEY_PLUS("디즈니+", 9900.0, Currency.KRW, Term.MONTH, SubCategory.OTT, null),
    WATCHA("왓챠", 7900.0, Currency.KRW, Term.MONTH, SubCategory.OTT, null),

    // 음악
    MELON("멜론", 10900.0, Currency.KRW, Term.MONTH, SubCategory.MUSIC, null),
    GENIE("지니뮤직", 10800.0, Currency.KRW, Term.MONTH, SubCategory.MUSIC, null),
    SPOTIFY("스포티파이", 11990.0, Currency.KRW, Term.MONTH, SubCategory.MUSIC, null),
    APPLE_MUSIC("애플 뮤직", 11000.0, Currency.KRW, Term.MONTH, SubCategory.MUSIC, null),

    // 게임
    PLAYSTATION_PLUS("플레이스테이션 플러스", 7500.0, Currency.KRW, Term.MONTH, SubCategory.GAME, null),
    NINTENDO_SWITCH_ONLINE("닌텐도 스위치 온라인", 19900.0, Currency.KRW, Term.YEAR, SubCategory.GAME, null),

    // 생활
    COUPANG_WOW("쿠팡 와우", 7890.0, Currency.KRW, Term.MONTH, SubCategory.LIFESTYLE, null),
    NAVER_PLUS("네이버플러스 멤버십", 4900.0, Currency.KRW, Term.MONTH, SubCategory.LIFESTYLE, null),
    BAEMIN_CLUB("배민클럽", 3990.0, Currency.KRW, Term.MONTH, SubCategory.LIFESTYLE, null),
    KURLY_MEMBERS("컬리멤버스", 1900.0, Currency.KRW, Term.MONTH, SubCategory.LIFESTYLE, null),

    // 기타 (customCategoryTag로 세부 분류 표시)
    CHATGPT_PLUS("ChatGPT Plus", 20.0, Currency.USD, Term.MONTH, SubCategory.ETC, "AI"),
    CLAUDE_PRO("Claude Pro", 20.0, Currency.USD, Term.MONTH, SubCategory.ETC, "AI"),
    GOOGLE_ONE("구글 원", 2400.0, Currency.KRW, Term.MONTH, SubCategory.ETC, "클라우드"),
    ICLOUD_PLUS("iCloud+", 1100.0, Currency.KRW, Term.MONTH, SubCategory.ETC, "클라우드");

    private final String displayName;
    private final Double price;
    private final Currency currency;
    private final Term term;
    private final SubCategory subCategory;
    private final String customCategoryTag;
}
