package Project.Dalmoa.integration;

import Project.Dalmoa.domain.auth.JwtTokenProvider;
import Project.Dalmoa.domain.member.Member;
import Project.Dalmoa.domain.member.MemberRepository;
import Project.Dalmoa.domain.subscribe.SubscribePreset;
import Project.Dalmoa.presentation.dto.subscribe.response.SubscribePresetResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 앱의 프리셋 팝업 흐름(프리셋 목록 조회 -> 프리셋 값 그대로 구독 등록)을 API 기준으로 검증한다.
 * 로그인 API는 Rate Limiter(분당 10회)가 걸려 있어, 회원은 직접 저장하고 토큰도 직접 발급한다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SubscribePresetFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String accessToken;

    @BeforeEach
    void setUp() {
        Member member = memberRepository.save(
                Member.create("preset-test@dalmoa.com", "프리셋테스트", "encoded-password", LocalDate.of(2000, 1, 1))
        );
        accessToken = jwtTokenProvider.createAccessToken(member.getId(), member.getEmail());
    }

    @Test
    void 토큰_없이_프리셋을_조회하면_401() throws Exception {
        mockMvc.perform(get("/api/subscribe/presets"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 프리셋_목록은_enum_전체를_순서대로_반환한다() throws Exception {
        List<SubscribePresetResponse> presets = fetchPresets();

        assertThat(presets).hasSize(SubscribePreset.values().length);
        assertThat(presets).extracting(SubscribePresetResponse::code)
                .containsExactly(java.util.Arrays.stream(SubscribePreset.values()).map(Enum::name).toArray(String[]::new));
    }

    @Test
    void 프리셋_응답의_JSON_필드명은_앱_모델과_일치한다() throws Exception {
        // 안드로이드 SubscribePreset(code, name, price, currency, term, subCategory, customCategoryTag)과 키가 같아야 Gson이 매핑한다
        mockMvc.perform(get("/api/subscribe/presets").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("NETFLIX"))
                .andExpect(jsonPath("$[0].name").value("넷플릭스"))
                .andExpect(jsonPath("$[0].price").value(13500.0))
                .andExpect(jsonPath("$[0].currency").value("KRW"))
                .andExpect(jsonPath("$[0].term").value("MONTH"))
                .andExpect(jsonPath("$[0].subCategory").value("OTT"))
                .andExpect(jsonPath("$[0].customCategoryTag").doesNotExist());
    }

    @Test
    void 모든_프리셋은_앱이_보내는_형태_그대로_구독_등록에_성공한다() throws Exception {
        String today = LocalDate.now().toString();

        for (SubscribePresetResponse preset : fetchPresets()) {
            // SubscribePresetDialogFragment.addPreset()이 만드는 요청 본문과 동일한 형태
            Map<String, Object> request = new LinkedHashMap<>();
            request.put("name", preset.name());
            request.put("price", preset.price());
            request.put("currency", preset.currency());
            request.put("date", today);
            request.put("subCategory", preset.subCategory());
            request.put("customCategoryTag", preset.customCategoryTag());
            request.put("term", preset.term());

            mockMvc.perform(post("/api/subscribe")
                            .header("Authorization", "Bearer " + accessToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value(preset.name()))
                    .andExpect(jsonPath("$.price").value(preset.price()))
                    .andExpect(jsonPath("$.currency").value(preset.currency().name()))
                    .andExpect(jsonPath("$.term").value(preset.term().name()))
                    .andExpect(jsonPath("$.category").value(preset.subCategory().name()))
                    .andExpect(jsonPath("$.date").value(today + "T00:00:00"));
        }

        mockMvc.perform(get("/api/subscribe/list").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(SubscribePreset.values().length));
    }

    private List<SubscribePresetResponse> fetchPresets() throws Exception {
        String body = mockMvc.perform(get("/api/subscribe/presets").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(body, new TypeReference<>() {});
    }
}
