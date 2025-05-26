package ap.periskal.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.PrintCommandListener;
import org.apache.commons.net.ftp.*;
import org.mp4parser.Box;
import org.mp4parser.IsoFile;
import org.mp4parser.boxes.iso14496.part12.MovieBox;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ap.periskal.backend.exception.io.FtpConnectionException;
import ap.periskal.backend.exception.io.FtpStreamException;
import ap.periskal.backend.exception.io.IOException;
import java.util.concurrent.*;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.net.ssl.SSLException;

@Slf4j
@Service
public class FtpService {

    @Value("${ftp.connect}")
    private String ftpHost;

    @Value("${ftp.user}")
    private String ftpUser;

    @Value("${ftp.pass}")
    private String ftpPass;

    private static final int FTP_PORT = 9910;

    private static final int CONNECT_TIMEOUT = 120000;
    private static final int DATA_TIMEOUT = 600000;
    private static final int SOCKET_TIMEOUT = 1200000;

    public FTPSClient setupClient() throws IOException {
        FTPSClient ftp = new FTPSClient("SSL", false);
        ftp.setAuthValue("SSL");

        ftp.setConnectTimeout(CONNECT_TIMEOUT);
        ftp.setDataTimeout(DATA_TIMEOUT);
        ftp.setDefaultTimeout(SOCKET_TIMEOUT);
        ftp.setControlKeepAliveTimeout(1200);

        ftp.addProtocolCommandListener(new PrintCommandListener(new PrintWriter(System.out), true));

        try {
            log.debug("Connecting to FTP server {} on port {}", ftpHost, FTP_PORT);
            ftp.connect(ftpHost, FTP_PORT);
        } catch (java.io.IOException e) {
            throw new FtpConnectionException("Failed to connect to FTP server: " + e.getMessage());
        }

        int reply = ftp.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            safeDisconnect(ftp);
            throw new IOException("FTP refused connection, replyCode=" + reply);
        }

        try {
            if (!ftp.login(ftpUser, ftpPass)) {
                safeDisconnect(ftp);
                throw new IOException("Could not login to FTP server");
            }
        } catch (java.io.IOException e) {
            safeDisconnect(ftp);
            throw new FtpConnectionException("FTP login failed: " + e.getMessage());
        }

        try {
            ftp.setFileType(FTP.BINARY_FILE_TYPE);
            ftp.execPBSZ(0);
            ftp.execPROT("P");
            ftp.enterLocalPassiveMode();
            ftp.setControlKeepAliveTimeout(60);
        } catch (java.io.IOException e) {
            safeDisconnect(ftp);
            throw new IOException("Failed to set FTP file properties: " + e.getMessage());
        }

        return ftp;
    }

    public List<String> listFilesOnFtpServer() {
        FTPSClient ftp = null;
        try {
            ftp = setupClient();
            FTPFile[] files = ftp.listFiles();
            return Arrays.stream(files)
                    .map(FTPFile::getName)
                    .collect(Collectors.toList());
        } catch (java.io.IOException e) {
            throw new IOException("FTP listFiles failed");
        } finally {
            safeDisconnect(ftp);
        }
    }

    public List<String> uploadVideo(String remoteFilename, InputStream videoStream) {
        FTPSClient ftp = null;
        File tempFile = null;
        File processedFile = null;
        try {
            tempFile = File.createTempFile("video-upload-", ".mp4");
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = videoStream.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }

            processedFile = File.createTempFile("video-processed-", ".mp4");
            try (FileOutputStream fos = new FileOutputStream(processedFile);
                    FileChannel channel = fos.getChannel()) {
                IsoFile isoFile = new IsoFile(tempFile.getAbsolutePath());
                List<MovieBox> moovBoxes = isoFile.getBoxes(MovieBox.class);
                if (moovBoxes.isEmpty()) {
                    throw new IOException("No moov box found in the MP4 file");
                }

                log.info("Original MP4 box structure for '{}': {}", remoteFilename, isoFile.getBoxes().stream()
                        .map(box -> box.getType()).collect(Collectors.toList()));

                // Write ftyp first
                isoFile.getBoxes().stream()
                        .filter(box -> box.getType().equals("ftyp"))
                        .forEach(box -> {
                            try {
                                box.getBox(channel);
                            } catch (java.io.IOException e) {
                                log.error("Failed to write ftyp box", e);
                            }
                        });

                // Write moov box
                moovBoxes.get(0).getBox(channel);

                // Write remaining boxes (e.g., mdat)
                isoFile.getBoxes().stream()
                        .filter(box -> !box.getType().equals("ftyp") && !(box instanceof MovieBox))
                        .forEach(box -> {
                            try {
                                box.getBox(channel);
                            } catch (java.io.IOException e) {
                                log.error("Failed to write remaining boxes", e);
                            }
                        });

                isoFile.close();

                IsoFile processedIsoFile = new IsoFile(processedFile.getAbsolutePath());
                log.info("Processed MP4 box structure for '{}': {}", remoteFilename,
                        processedIsoFile.getBoxes().stream()
                                .map(box -> box.getType()).collect(Collectors.toList()));
                processedIsoFile.close();
            }

            ftp = setupClient();
            String dir = "groep9";

            if (!ftp.changeWorkingDirectory(dir)) {
                ftp.makeDirectory(dir);
                ftp.changeWorkingDirectory(dir);
            }

            try (FileInputStream fis = new FileInputStream(processedFile)) {
                boolean ok = ftp.storeFile(remoteFilename, fis);
                FTPFile[] updated = ftp.listFiles();
                List<String> names = Arrays.stream(updated)
                        .map(FTPFile::getName)
                        .collect(Collectors.toList());

                log.info("Upload of '{}' to '/{}/' with moov relocation {}", remoteFilename, dir,
                        ok ? "succeeded" : "failed");
                return names;
            }
        } catch (java.io.IOException e) {
            throw new IOException("MP4 processing or FTPS upload failed: " + e.getMessage());
        } finally {
            try {
                videoStream.close();
            } catch (java.io.IOException ignored) {
            }
            if (tempFile != null && tempFile.exists())
                tempFile.delete();
            if (processedFile != null && processedFile.exists())
                processedFile.delete();
            safeDisconnect(ftp);
        }
    }

    public boolean deleteFile(String remotePath) {
        FTPSClient ftp = null;
        try {
            ftp = setupClient();
            String[] parts = remotePath.split("/", 2);
            String dir = parts.length > 1 ? parts[0] : ".";
            String file = parts.length > 1 ? parts[1] : parts[0];

            ftp.changeWorkingDirectory(dir);
            boolean deleted = ftp.deleteFile(file);

            log.info("Deleted '{}' from '{}': {}", file, dir, deleted);
            return deleted;
        } catch (java.io.IOException e) {
            log.error("Failed to delete '{}'", remotePath, e);
            return false;
        } finally {
            safeDisconnect(ftp);
        }
    }

    public byte[] downloadFile(String remotePath) {
        FTPSClient ftp = null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ftp = setupClient();
            String[] parts = remotePath.split("/", 2);
            String dir = parts.length > 1 ? parts[0] : ".";
            String file = parts.length > 1 ? parts[1] : parts[0];

            ftp.changeWorkingDirectory(dir);
            if (!ftp.retrieveFile(file, out)) {
                log.warn("FTP download returned no data for {} at {}", file, remotePath);
                return null;
            }
            return out.toByteArray();
        } catch (java.io.IOException e) {
            log.error("Failed to download '{}'", remotePath, e);
            return null;
        } finally {
            try {
                out.close();
            } catch (java.io.IOException ignored) {
            }
            safeDisconnect(ftp);
        }
    }

    public long getFileSize(String remotePath) {
        FTPSClient ftp = null;
        try {
            ftp = setupClient();

            String[] parts = remotePath.split("/", 2);
            String dir = parts.length > 1 ? parts[0] : ".";
            String file = parts.length > 1 ? parts[1] : parts[0];

            if (!ftp.changeWorkingDirectory(dir)) {
                throw new IOException("Directory not found: " + dir);
            }

            FTPFile[] files = ftp.listFiles(file);
            if (files == null || files.length == 0 || !files[0].isFile()) {
                throw new IOException("File not found or invalid: " + remotePath);
            }

            long size = files[0].getSize();
            log.info("File size of '{}': {} bytes", remotePath, size);
            return size;
        } catch (java.io.IOException e) {
            throw new IOException("FTP file size retrieval error: " + e.getMessage());
        } finally {
            safeDisconnect(ftp);
        }
    }

    private FtpStream getFileStreamWithRetry(String remotePath, long offset, int retries) {
        long start = System.currentTimeMillis();
        for (int attempt = 0; attempt <= retries; attempt++) {
            FTPSClient ftp = new FTPSClient();
            try {
                ftp.setConnectTimeout(CONNECT_TIMEOUT);
                ftp.setDefaultTimeout(SOCKET_TIMEOUT);
                ftp.setDataTimeout(DATA_TIMEOUT);
                ftp.connect(ftpHost, FTP_PORT);
                ftp.login(ftpUser, ftpPass);
                ftp.execPBSZ(0);
                ftp.execPROT("P");
                ftp.enterLocalPassiveMode();
                ftp.setFileType(FTP.BINARY_FILE_TYPE);
                ftp.setControlKeepAliveTimeout(1200);
                ftp.setControlKeepAliveReplyTimeout(10000);

                Path path = Paths.get(remotePath);
                String folder = path.getParent().toString().replace("\\", "/");
                String fileName = path.getFileName().toString();

                ftp.changeWorkingDirectory(folder);
                ftp.setRestartOffset(offset);
                InputStream inputStream = ftp.retrieveFileStream(fileName);
                log.info("FTP stream setup took {} ms", System.currentTimeMillis() - start);
                if (inputStream == null) {
                    throw new FtpStreamException("Failed to retrieve file stream. Reply: " + ftp.getReplyString());
                }
                return new FtpStream(inputStream, ftp);
            } catch (Exception e) {
                log.warn("FTP attempt {}/{} failed: {}", attempt + 1, retries + 1, e.getMessage());
                safeDisconnect(ftp);
                if (attempt == retries) {
                    throw new FtpStreamException("Exhausted retries for FTP file stream");
                }
                try {
                    Thread.sleep(1000 * (attempt + 1)); // Exponential backoff
                } catch (InterruptedException ignored) {
                }
            }
        }
        throw new FtpStreamException("Unexpected FTP stream failure after retries");
    }

    public FtpStream getFileStream(String remotePath, long offset) {
        return getFileStreamWithRetry(remotePath, offset, 3); // 3 retries
    }

    private void safeDisconnect(FTPClient ftpClient) {
        try {
            if (ftpClient != null && ftpClient.isConnected()) {
                ftpClient.logout();
                ftpClient.disconnect();
            }
        } catch (java.io.IOException e) {
            log.warn("Error during safe disconnect", e);
        }
    }

}
