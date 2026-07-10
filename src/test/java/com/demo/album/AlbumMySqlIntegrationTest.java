package com.demo.album;

import com.demo.album.dto.AlbumResponseDto;
import com.demo.album.entity.Album;
import com.demo.album.entity.Letter;
import com.demo.album.entity.User;
import com.demo.album.repository.AlbumRepository;
import com.demo.album.repository.LetterRepository;
import com.demo.album.repository.UserRepository;
import com.demo.album.service.AlbumService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AlbumMySqlIntegrationTest {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("memory_of_year_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void mysqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.MySQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired private AlbumService albumService;
    @Autowired private AlbumRepository albumRepository;
    @Autowired private LetterRepository letterRepository;
    @Autowired private UserRepository userRepository;

    private User owner;
    private User other;
    private Album album;

    @BeforeEach
    void setUp() {
        letterRepository.deleteAll();
        albumRepository.deleteAll();
        userRepository.deleteAll();

        owner = userRepository.save(user("owner"));
        other = userRepository.save(user("other"));
        album = albumRepository.save(Album.builder()
                .title("MySQL 앨범")
                .albumColor("#ffffff")
                .visibility(true)
                .owner(owner)
                .build());
    }

    @Test
    @DisplayName("MySQL에서도 소유자 수정만 허용하고 타인 수정은 영속화하지 않는다")
    void ownershipBoundaryPersistsOnMySql() {
        albumService.updateAlbum(album.getAlbumId(), owner.getUserId(), Map.of("title", "소유자 수정"));

        assertThatThrownBy(() -> albumService.updateAlbum(
                album.getAlbumId(), other.getUserId(), Map.of("title", "타인 수정")))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(albumRepository.findById(album.getAlbumId()).orElseThrow().getTitle())
                .isEqualTo("소유자 수정");
    }

    @Test
    @DisplayName("MySQL entity graph로 owner와 letters를 함께 조회해 letterCount를 계산한다")
    void albumSummaryLoadsOwnerAndLettersOnMySql() {
        letterRepository.save(Letter.builder()
                .letterTitle("첫 편지")
                .author("작성자")
                .content("내용")
                .isAnonymous(false)
                .letterColor("#eeeeee")
                .album(album)
                .build());

        AlbumResponseDto response = albumService.getAlbumWithOwnership(album.getAlbumId(), owner.getUserId());

        assertThat(response.isOwnAlbum()).isTrue();
        assertThat(response.getLetterCount()).isEqualTo(1);
    }

    private User user(String prefix) {
        return User.builder()
                .username(prefix + "-mysql-user")
                .password("encoded-password")
                .nickname(prefix + "-mysql-nickname")
                .email(prefix + "-mysql@example.com")
                .role("USER")
                .build();
    }
}
