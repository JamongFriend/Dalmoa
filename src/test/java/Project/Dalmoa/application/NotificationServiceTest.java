package Project.Dalmoa.application;

import Project.Dalmoa.domain.member.Member;
import Project.Dalmoa.domain.notification.Notification;
import Project.Dalmoa.domain.notification.NotificationRepository;
import Project.Dalmoa.domain.subscribe.SubscribeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private NotificationService notificationService;

    @Mock
    private SubscribeRepository subscribeRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(subscribeRepository, notificationRepository);
    }

    @Test
    void markAsRead_본인알림_읽음처리_성공() {
        // given
        Long notificationId = 1L;
        Long memberId = 1L;
        Member member = Member.create("test@test.com", "테스터", "encodedPassword", LocalDate.of(1990, 1, 1));
        ReflectionTestUtils.setField(member, "id", memberId);
        Notification notification = Notification.builder().member(member).message("알림").build();
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(notification));

        // when
        notificationService.markAsRead(notificationId, memberId);

        // then
        assertThat(notification.isRead()).isTrue();
    }

    @Test
    void markAsRead_타인알림_권한없음_예외() {
        // given
        Long notificationId = 1L;
        Long ownerId = 1L;
        Long requesterId = 2L;
        Member owner = Member.create("owner@test.com", "주인", "encodedPassword", LocalDate.of(1990, 1, 1));
        ReflectionTestUtils.setField(owner, "id", ownerId);
        Notification notification = Notification.builder().member(owner).message("알림").build();
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(notification));

        // when & then
        assertThatThrownBy(() -> notificationService.markAsRead(notificationId, requesterId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("읽음 처리 권한이 없습니다.");
        assertThat(notification.isRead()).isFalse();
    }

    @Test
    void markAsRead_존재하지않는알림_예외() {
        // given
        when(notificationRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> notificationService.markAsRead(999L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("해당 알림이 없습니다.");
    }
}
