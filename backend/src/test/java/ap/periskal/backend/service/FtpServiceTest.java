package ap.periskal.backend.service;

import ap.periskal.backend.exception.io.FtpConnectionExceptions;
import ap.periskal.backend.exception.io.FtpStreamException;
import ap.periskal.backend.exception.io.IOException;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class FtpServiceTest {

    private FtpService ftpService;

    @BeforeEach
    void setUp() {
        ftpService = new FtpService();

        ftpService.getClass().getDeclaredFields();
        injectField(ftpService, "ftpHost", "localhost");
        injectField(ftpService, "ftpUser", "user");
        injectField(ftpService, "ftpPass", "pass");
    }

    private void injectField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void listFilesOnFtpServer_shouldReturnFileNames() throws Exception {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.isConnected()).thenReturn(true);
                    when(mockClient.login(any(), any())).thenReturn(true);
                    when(mockClient.getReplyCode()).thenReturn(200);
                    when(mockClient.listFiles()).thenReturn(new FTPFile[] {
                            makeFile("file1.txt"), makeFile("file2.mp4")
                    });
                })) {

            List<String> files = ftpService.listFilesOnFtpServer();
            assertEquals(List.of("file1.txt", "file2.mp4"), files);
        }
    }

    @Test
    void uploadVideo_shouldUploadAndReturnFileList() throws Exception {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.isConnected()).thenReturn(true);
                    when(mockClient.login(any(), any())).thenReturn(true);
                    when(mockClient.getReplyCode()).thenReturn(200);
                    when(mockClient.changeWorkingDirectory("groep9")).thenReturn(true);
                    when(mockClient.storeFile(eq("test.mp4"), any())).thenReturn(true);
                    when(mockClient.listFiles()).thenReturn(new FTPFile[] {
                            makeFile("test.mp4")
                    });
                })) {

            InputStream testStream = new ByteArrayInputStream("fake-video-content".getBytes());
            List<String> uploaded = ftpService.uploadVideo("test.mp4", testStream);
            assertTrue(uploaded.contains("test.mp4"));
        }
    }

    @Test
    void deleteFile_shouldReturnTrueWhenDeleted() throws Exception {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.isConnected()).thenReturn(true);
                    when(mockClient.login(any(), any())).thenReturn(true);
                    when(mockClient.changeWorkingDirectory(any())).thenReturn(true);
                    when(mockClient.deleteFile(any())).thenReturn(true);
                    when(mockClient.getReplyCode()).thenReturn(200);
                })) {

            boolean result = ftpService.deleteFile("groep9/file.txt");
            assertTrue(result);
        }
    }

    @Test
    void getFileSize_shouldReturnCorrectSize() throws Exception {
        FTPFile file = makeFile("file.mp4");
        file.setSize(1024L);

        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.isConnected()).thenReturn(true);
                    when(mockClient.login(any(), any())).thenReturn(true);
                    when(mockClient.getReplyCode()).thenReturn(200);
                    when(mockClient.changeWorkingDirectory("groep9")).thenReturn(true);
                    when(mockClient.listFiles("file.mp4")).thenReturn(new FTPFile[] { file });
                })) {

            long size = ftpService.getFileSize("groep9/file.mp4");
            assertEquals(1024L, size);
        }
    }

    @Test
    void getFileStream_shouldThrowAfterRetries() {
        assertThrows(FtpStreamException.class, () -> {
            ftpService.getFileStream("groep9/missing.mp4", 0);
        });
    }

    @Test
    void setupClient_shouldThrowFtpConnectionExceptionOnConnectFailure() {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.getReplyCode()).thenReturn(530);
                    doThrow(new java.io.IOException("Connection refused"))
                            .when(mockClient).connect(anyString(), anyInt());
                })) {
            assertThrows(FtpConnectionExceptions.class, () -> ftpService.listFilesOnFtpServer());
        }
    }

    @Test
    void uploadVideo_shouldFailIfStoreFileFails() {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.isConnected()).thenReturn(true);
                    when(mockClient.login(any(), any())).thenReturn(true);
                    when(mockClient.getReplyCode()).thenReturn(200);
                    when(mockClient.changeWorkingDirectory("groep9")).thenReturn(false);
                    when(mockClient.makeDirectory("groep9")).thenReturn(true);
                    when(mockClient.changeWorkingDirectory("groep9")).thenReturn(true);
                    when(mockClient.storeFile(eq("test.mp4"), any())).thenReturn(false);
                    when(mockClient.listFiles()).thenReturn(new FTPFile[0]);
                })) {

            InputStream testStream = new ByteArrayInputStream("content".getBytes());
            List<String> files = ftpService.uploadVideo("test.mp4", testStream);
            assertTrue(files.isEmpty());
        }
    }

    @Test
    void getFileSize_shouldThrowIfFileDoesNotExist() {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.isConnected()).thenReturn(true);
                    when(mockClient.login(any(), any())).thenReturn(true);
                    when(mockClient.getReplyCode()).thenReturn(200);
                    when(mockClient.changeWorkingDirectory("groep9")).thenReturn(true);
                    when(mockClient.listFiles("file.mp4")).thenReturn(new FTPFile[0]);
                })) {

            assertThrows(IOException.class, () -> ftpService.getFileSize("groep9/file.mp4"));
        }
    }

    @Test
    void setupClient_shouldThrowIfReplyNotPositive() {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.getReplyCode()).thenReturn(500);
                    when(mockClient.isConnected()).thenReturn(true);
                })) {
            IOException ex = assertThrows(IOException.class, () -> ftpService.setupClient());
            assertTrue(ex.getMessage().contains("refused connection"));
        }
    }

    @Test
    void uploadVideo_shouldUploadSuccessfully() throws Exception {
        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class,
                (mockClient, context) -> {
                    when(mockClient.isConnected()).thenReturn(true);
                    when(mockClient.login(any(), any())).thenReturn(true);
                    when(mockClient.getReplyCode()).thenReturn(200);
                    when(mockClient.changeWorkingDirectory("groep9")).thenReturn(false).thenReturn(true);
                    when(mockClient.makeDirectory("groep9")).thenReturn(true);
                    when(mockClient.storeFile(eq("video.mp4"), any(InputStream.class))).thenReturn(true);
                    FTPFile file = new FTPFile();
                    file.setName("video.mp4");
                    when(mockClient.listFiles()).thenReturn(new FTPFile[] { file });
                })) {

            byte[] content = "video-content".getBytes();
            InputStream videoStream = new ByteArrayInputStream(content);

            List<String> files = ftpService.uploadVideo("video.mp4", videoStream);

            assertTrue(files.contains("video.mp4"));
        }
    }

    @Test
    void getFileStream_shouldRetryAndSucceed() throws java.io.IOException {
        FTPSClient mockClient = mock(FTPSClient.class);
        AtomicInteger attempts = new AtomicInteger();

        try (MockedConstruction<FTPSClient> mock = mockConstruction(FTPSClient.class, (ftp, context) -> {
            int currentAttempt = attempts.getAndIncrement();

            when(ftp.getReplyCode()).thenReturn(200);
            when(ftp.login(any(), any())).thenReturn(true);
            when(ftp.setFileType(anyInt())).thenReturn(true);
            when(ftp.changeWorkingDirectory(any())).thenReturn(true);

            if (currentAttempt < 2) {
                when(ftp.retrieveFileStream(any())).thenReturn(null);
            } else {
                when(ftp.retrieveFileStream(any())).thenReturn(new ByteArrayInputStream("ok".getBytes()));
            }
        })) {

            FtpStream result = ftpService.getFileStream("folder/file.txt", 0);

            assertNotNull(result);
            assertTrue(result.inputStream.read() > -1);
        } catch (IOException e) {
            fail("Stream should have succeeded after retries");
        }
    }

    private FTPFile makeFile(String name) {
        FTPFile file = new FTPFile();
        file.setName(name);
        file.setType(FTPFile.FILE_TYPE);
        return file;
    }
}
