package ap.periskal.backend.service;

import ap.periskal.backend.exception.io.IOException;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPSClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FtpServiceTest {

    private FtpService ftpService;
    private FTPSClient mockClient;

    @BeforeEach
    void setup() throws java.io.IOException {
        ftpService = Mockito.spy(new FtpService());
        mockClient = Mockito.mock(FTPSClient.class);
        doReturn(mockClient).when(ftpService).setupClient();
    }

    @Test
    void givenFilesExist_whenListFilesOnFtpServer_thenReturnsFileNames() throws Exception {
        FTPFile file1 = new FTPFile();
        file1.setName("video1.mp4");
        FTPFile file2 = new FTPFile();
        file2.setName("video2.mp4");

        when(mockClient.listFiles()).thenReturn(new FTPFile[] { file1, file2 });
        when(mockClient.isConnected()).thenReturn(true);

        List<String> result = ftpService.listFilesOnFtpServer();

        assertEquals(List.of("video1.mp4", "video2.mp4"), result);
        verify(mockClient).logout();
        verify(mockClient).disconnect();
    }

    @Test
    void givenFtpSetupFails_whenListFilesOnFtpServer_thenThrowsIOException() throws Exception {
        doThrow(new IOException("fail")).when(ftpService).setupClient();

        IOException thrown = assertThrows(IOException.class, () -> ftpService.listFilesOnFtpServer());
        assertEquals("fail", thrown.getMessage());
    }

    @Test
    void givenNoFiles_whenListFilesOnFtpServer_thenReturnsEmptyList() throws Exception {
        when(mockClient.listFiles()).thenReturn(new FTPFile[0]);
        when(mockClient.isConnected()).thenReturn(true);

        List<String> result = ftpService.listFilesOnFtpServer();

        assertTrue(result.isEmpty());
    }

    @Test
    void givenValidInput_whenUploadVideo_thenReturnsUploadedFileName() throws Exception {
        InputStream inputStream = new ByteArrayInputStream("dummy".getBytes());

        when(mockClient.changeWorkingDirectory("groep9")).thenReturn(false).thenReturn(true);
        when(mockClient.makeDirectory("groep9")).thenReturn(true);
        when(mockClient.storeFile(anyString(), any(InputStream.class))).thenReturn(true);

        FTPFile uploadedFile = new FTPFile();
        uploadedFile.setName("newVideo.mp4");
        when(mockClient.listFiles()).thenReturn(new FTPFile[] { uploadedFile });
        when(mockClient.isConnected()).thenReturn(true);

        List<String> result = ftpService.uploadVideo("newVideo.mp4", inputStream);

        assertTrue(result.contains("newVideo.mp4"));
        verify(mockClient).storeFile(eq("newVideo.mp4"), any(InputStream.class));
    }

    @Test
    void givenSetupFails_whenUploadVideo_thenThrowsIOException() throws Exception {
        InputStream inputStream = new ByteArrayInputStream("dummy".getBytes());
        doThrow(new IOException("upload failed")).when(ftpService).setupClient();

        IOException thrown = assertThrows(IOException.class, () -> ftpService.uploadVideo("file.mp4", inputStream));
        assertEquals("upload failed", thrown.getMessage());
    }

    @Test
    void givenValidPath_whenDeleteFile_thenReturnsTrue() throws Exception {
        when(mockClient.changeWorkingDirectory("dir")).thenReturn(true);
        when(mockClient.deleteFile("file.mp4")).thenReturn(true);
        when(mockClient.isConnected()).thenReturn(true);

        boolean result = ftpService.deleteFile("dir/file.mp4");

        assertTrue(result);
    }

    @Test
    void givenFileDeletionFails_whenDeleteFile_thenReturnsFalse() throws Exception {
        when(mockClient.changeWorkingDirectory("dir")).thenReturn(true);
        when(mockClient.deleteFile("file.mp4")).thenReturn(false);
        when(mockClient.isConnected()).thenReturn(true);

        boolean result = ftpService.deleteFile("dir/file.mp4");

        assertFalse(result);
    }

    @Test
    void givenValidPath_whenDownloadFile_thenReturnsFileContent() throws Exception {
        when(mockClient.changeWorkingDirectory("dir")).thenReturn(true);
        when(mockClient.retrieveFile(eq("file.mp4"), any(ByteArrayOutputStream.class))).thenAnswer(invocation -> {
            ByteArrayOutputStream out = invocation.getArgument(1);
            out.write("video-data".getBytes());
            return true;
        });
        when(mockClient.isConnected()).thenReturn(true);

        byte[] result = ftpService.downloadFile("dir/file.mp4");

        assertNotNull(result);
        assertEquals("video-data", new String(result));
    }

    @Test
    void givenFtpRetrieveFails_whenDownloadFile_thenReturnsNull() throws Exception {
        when(mockClient.changeWorkingDirectory("dir")).thenReturn(true);
        when(mockClient.retrieveFile(anyString(), any(ByteArrayOutputStream.class))).thenReturn(false);
        when(mockClient.isConnected()).thenReturn(true);

        byte[] result = ftpService.downloadFile("dir/file.mp4");

        assertNull(result);
    }

    @Test
    void givenFileWithoutPathSeparator_whenDeleteFile_thenDeletesFromRootOrCurrentDirectory() throws Exception {
        when(mockClient.changeWorkingDirectory(".")).thenReturn(true);
        when(mockClient.deleteFile("file.mp4")).thenReturn(true);
        when(mockClient.isConnected()).thenReturn(true);

        boolean result = ftpService.deleteFile("file.mp4");

        assertTrue(result);
    }
}
