package Project.Dalmoa.presentation.controller;

import Project.Dalmoa.application.SubscribeService;
import Project.Dalmoa.domain.subscribe.SubscribePreset;
import Project.Dalmoa.presentation.dto.subscribe.request.SubscribeRequest;
import Project.Dalmoa.presentation.dto.subscribe.response.DashboardResponse;
import Project.Dalmoa.presentation.dto.subscribe.response.SubscribeDetailResponse;
import Project.Dalmoa.presentation.dto.subscribe.response.SubscribeListResponse;
import Project.Dalmoa.presentation.dto.subscribe.response.SubscribePresetResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/subscribe")
@RequiredArgsConstructor
public class SubscribeController {
    private final SubscribeService subscribeService;

    @PostMapping
    public ResponseEntity<SubscribeDetailResponse> createSubscribe(@Valid @RequestBody SubscribeRequest request,
                                                                  @AuthenticationPrincipal Long memberId) {
        return ResponseEntity.ok(SubscribeDetailResponse.from(subscribeService.createSubscribe(request, memberId)));
    }

    @PutMapping("/{subscribeId}")
    public ResponseEntity<SubscribeDetailResponse> editSubscribe(@Valid @RequestBody SubscribeRequest request,
                                                                @PathVariable Long subscribeId,
                                                                @AuthenticationPrincipal Long memberId) {
        return ResponseEntity.ok(SubscribeDetailResponse.from(subscribeService.editSubscribe(request, subscribeId, memberId)));
    }

    @GetMapping("/list")
    public ResponseEntity<List<SubscribeListResponse>> getList(@AuthenticationPrincipal Long memberId,
                                                                 @RequestParam(required = false) Integer year,
                                                                 @RequestParam(required = false) Integer month) {
        List<SubscribeListResponse> response = subscribeService.subscribeList(memberId, resolveTargetMonth(year, month));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{subscribeId}")
    public ResponseEntity<Void> deleteSubscribe(@PathVariable Long subscribeId, @AuthenticationPrincipal Long memberId) {
        subscribeService.deleteSubscribe(subscribeId, memberId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(@AuthenticationPrincipal Long memberId,
                                                            @RequestParam(required = false) Integer year,
                                                            @RequestParam(required = false) Integer month) {
        return ResponseEntity.ok(subscribeService.getDashboard(memberId, resolveTargetMonth(year, month)));
    }

    @GetMapping("/presets")
    public ResponseEntity<List<SubscribePresetResponse>> getPresets() {
        return ResponseEntity.ok(Arrays.stream(SubscribePreset.values())
                .map(SubscribePresetResponse::from)
                .toList());
    }

    // year, month가 둘 다 주어지면 해당 달을, 아니면 이번 달을 기준으로 사용
    private YearMonth resolveTargetMonth(Integer year, Integer month) {
        if (year == null || month == null) {
            return YearMonth.now();
        }
        return YearMonth.of(year, month);
    }
}
