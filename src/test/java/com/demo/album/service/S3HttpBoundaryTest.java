package com.demo.album.service;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class S3HttpBoundaryTest {

    private MockWebServer server;
    private S3Client s3Client;
    private S3Service s3Service;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        s3Client = S3Client.builder()
                .endpointOverride(server.url("/").uri())
                .region(Region.AP_NORTHEAST_2)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test-access", "test-secret")))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
        s3Service = new S3Service(s3Client);
        ReflectionTestUtils.setField(s3Service, "bucketName", "test-bucket");
        ReflectionTestUtils.setField(s3Service, "region", "ap-northeast-2");
    }

    @AfterEach
    void tearDown() throws IOException {
        s3Client.close();
        server.shutdown();
    }

    @Test
    @DisplayName("실제 AWS SDK HTTP 경계에서 bucket, object key, body를 전송한다")
    void uploadUsesExpectedHttpBoundary() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200));
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg", "image-bytes".getBytes());

        String url = s3Service.uploadFile(file);
        RecordedRequest request = server.takeRequest();

        assertThat(request.getMethod()).isEqualTo("PUT");
        assertThat(request.getPath()).startsWith("/test-bucket/").endsWith("_photo.jpg");
        // AWS SDK는 SigV4 streaming chunk framing을 더할 수 있으므로 payload 포함 여부를 검증한다.
        assertThat(request.getBody().readUtf8()).contains("image-bytes");
        assertThat(url).startsWith("https://test-bucket.s3.amazonaws.com/").endsWith("_photo.jpg");
    }

    @Test
    @DisplayName("실제 AWS SDK HTTP 응답의 object key를 서비스 URL 목록으로 변환한다")
    void listParsesS3XmlResponse() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/xml")
                .setBody("""
                        <?xml version="1.0" encoding="UTF-8"?>
                        <ListBucketResult xmlns="http://s3.amazonaws.com/doc/2006-03-01/">
                          <Name>test-bucket</Name>
                          <Prefix>stickers/</Prefix>
                          <KeyCount>2</KeyCount>
                          <MaxKeys>1000</MaxKeys>
                          <IsTruncated>false</IsTruncated>
                          <Contents><Key>stickers/a.png</Key><Size>1</Size></Contents>
                          <Contents><Key>stickers/b.png</Key><Size>1</Size></Contents>
                        </ListBucketResult>
                        """));

        var urls = s3Service.listFilesInFolder("stickers/");
        RecordedRequest request = server.takeRequest();

        assertThat(request.getMethod()).isEqualTo("GET");
        assertThat(request.getPath()).contains("list-type=2").contains("prefix=stickers");
        assertThat(urls).containsExactly(
                "https://test-bucket.s3.ap-northeast-2.amazonaws.com/stickers/a.png",
                "https://test-bucket.s3.ap-northeast-2.amazonaws.com/stickers/b.png");
    }
}
