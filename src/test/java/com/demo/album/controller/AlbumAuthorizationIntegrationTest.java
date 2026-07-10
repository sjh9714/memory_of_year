package com.demo.album.controller;

import com.demo.album.entity.Album;
import com.demo.album.entity.User;
import com.demo.album.repository.AlbumRepository;
import com.demo.album.repository.UserRepository;
import com.demo.album.util.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AlbumAuthorizationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtTokenProvider jwtTokenProvider;
    @Autowired private AlbumRepository albumRepository;
    @Autowired private UserRepository userRepository;

    private Album album;
    private String ownerToken;
    private String otherToken;

    @BeforeEach
    void setUp() {
        albumRepository.deleteAll();
        userRepository.deleteAll();

        User owner = userRepository.save(user("owner"));
        User other = userRepository.save(user("other"));
        album = albumRepository.save(Album.builder()
                .title("원래 제목")
                .albumColor("#ffffff")
                .visibility(true)
                .owner(owner)
                .build());
        ownerToken = jwtTokenProvider.createToken(owner.getUsername());
        otherToken = jwtTokenProvider.createToken(other.getUsername());
    }

    @Test
    @DisplayName("앨범 소유자는 자신의 앨범을 수정할 수 있다")
    void ownerCanUpdateAlbum() throws Exception {
        mockMvc.perform(put("/api/albums/{albumId}", album.getAlbumId())
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"새 제목\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertThat(albumRepository.findById(album.getAlbumId()).orElseThrow().getTitle()).isEqualTo("새 제목");
    }

    @Test
    @DisplayName("인증된 타 사용자는 앨범 ID를 알아도 수정할 수 없다")
    void otherUserCannotUpdateAlbum() throws Exception {
        mockMvc.perform(put("/api/albums/{albumId}", album.getAlbumId())
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"탈취된 제목\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("앨범 소유자만 수정할 수 있습니다."));

        assertThat(albumRepository.findById(album.getAlbumId()).orElseThrow().getTitle()).isEqualTo("원래 제목");
    }

    private User user(String prefix) {
        return User.builder()
                .username(prefix + "-user")
                .password("encoded-password")
                .nickname(prefix + "-nickname")
                .email(prefix + "@example.com")
                .role("USER")
                .build();
    }
}
