package Project.Dalmoa.domain.subscribe;

import Project.Dalmoa.presentation.dto.subscribe.response.SubscribePresetResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 프리셋은 enum에 직접 하드코딩되어 있어서 가격/카테고리를 수정할 때 실수하기 쉽다.
 * 앱이 프리셋을 누르는 즉시 구독으로 등록하므로, 잘못된 값이 그대로 저장되지 않도록 데이터 자체를 검증한다.
 */
class SubscribePresetTest {

    @ParameterizedTest
    @EnumSource(SubscribePreset.class)
    void 모든_프리셋은_필수값이_채워져_있고_가격이_양수다(SubscribePreset preset) {
        assertThat(preset.getDisplayName()).isNotBlank();
        assertThat(preset.getPrice()).isNotNull().isPositive();
        assertThat(preset.getCurrency()).isNotNull();
        assertThat(preset.getTerm()).isNotNull();
        assertThat(preset.getSubCategory()).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(SubscribePreset.class)
    void 기타_카테고리만_세부_태그를_가진다(SubscribePreset preset) {
        if (preset.getSubCategory() == SubCategory.ETC) {
            assertThat(preset.getCustomCategoryTag()).isNotBlank();
        } else {
            assertThat(preset.getCustomCategoryTag()).isNull();
        }
    }

    @ParameterizedTest
    @EnumSource(value = SubscribePreset.class)
    void 원화_가격은_정수_단위다(SubscribePreset preset) {
        if (preset.getCurrency() == Currency.KRW) {
            assertThat(preset.getPrice() % 1).isZero();
        }
    }

    @Test
    void 표시_이름은_중복되지_않는다() {
        List<String> names = Arrays.stream(SubscribePreset.values())
                .map(SubscribePreset::getDisplayName)
                .toList();

        assertThat(names).doesNotHaveDuplicates();
    }

    @Test
    void 응답_DTO는_enum_이름을_코드로_쓰고_나머지_값을_그대로_옮긴다() {
        SubscribePresetResponse response = SubscribePresetResponse.from(SubscribePreset.CHATGPT_PLUS);

        assertThat(response.code()).isEqualTo("CHATGPT_PLUS");
        assertThat(response.name()).isEqualTo("ChatGPT Plus");
        assertThat(response.price()).isEqualTo(20.0);
        assertThat(response.currency()).isEqualTo(Currency.USD);
        assertThat(response.term()).isEqualTo(Term.MONTH);
        assertThat(response.subCategory()).isEqualTo(SubCategory.ETC);
        assertThat(response.customCategoryTag()).isEqualTo("AI");
    }
}
