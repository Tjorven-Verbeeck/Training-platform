package ap.periskal.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.ftp.FTPSClient;
import org.apache.commons.net.PrintCommandListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ap.periskal.backend.exception.io.FTPConnectionException;
import ap.periskal.backend.exception.io.IOException;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.SocketException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FtpService {

    @Value("${ftp.connect}")
    private String ftpHost;

    @Value("${ftp.user}")
    private String ftpUser;

    @Value("${ftp.pass}")
    private String ftpPass;

    FTPSClient setupClient() throws IOException {
        FTPSClient ftp = new FTPSClient("SSL", false);
        ftp.setAuthValue("SSL");
        ftp.addProtocolCommandListener(new PrintCommandListener(new PrintWriter(System.out)));
        try {
            ftp.connect(ftpHost, 9910);
        } catch (SocketException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (java.io.IOException e) {
            throw new FTPConnectionException("failed to connect to the ftp server");
        }
        int reply = ftp.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            try {
                ftp.disconnect();
            } catch (java.io.IOException e) {

                throw new FTPConnectionException("failed to disconnect to the ftp server");
            }
            throw new IOException("Exception in connecting to FTP Server");
        }
        try {
            if (!ftp.login(ftpUser, ftpPass)) {
                ftp.disconnect();
                throw new IOException("Could not login to FTP server");
            }
        } catch (java.io.IOException e) {

            throw new FTPConnectionException("failed to connect to the ftp server");
        }
        try {
            ftp.setFileType(FTP.BINARY_FILE_TYPE);
            ftp.execPBSZ(0);
            ftp.execPROT("P");
        } catch (java.io.IOException e) {

            throw new IOException("failed to setting up file properties");
        }

        ftp.enterLocalPassiveMode();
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
            log.error("FTP connection failed", e);
            throw new IOException("FTP Connection failed");
        } finally {
            if (ftp != null && ftp.isConnected()) {
                try {
                    ftp.logout();
                    ftp.disconnect();
                } catch (java.io.IOException e) {
                    log.warn("Something went wrong with logging out");
                }

            }
        }
    }

    public List<String> uploadVideo(String remoteFilename, InputStream videoStream) {
        FTPSClient ftp = null;
        try {
            ftp = setupClient();
            String dir = "groep9";
            if (!ftp.changeWorkingDirectory(dir)) {
                ftp.makeDirectory(dir);
                ftp.changeWorkingDirectory(dir);
            }
            boolean ok = ftp.storeFile(remoteFilename, videoStream);

            FTPFile[] updatedFiles = ftp.listFiles();
            List<String> updatedNames = Arrays.stream(updatedFiles)
                    .map(FTPFile::getName)
                    .collect(Collectors.toList());
            log.info("Upload of '{}' to '/{}/' {}", remoteFilename, dir, ok ? "succeeded" : "failed");
            log.info("Contents of '{}': {}", dir, updatedNames);
            return updatedNames;
        } catch (java.io.IOException e) {
            log.error("FTPS upload failed", e);
            throw new IOException("FTPS upload failed for " + remoteFilename);
        } finally {
            if (ftp != null && ftp.isConnected()) {
                try {
                    ftp.logout();
                    ftp.disconnect();
                } catch (java.io.IOException e) {
                    log.warn("Something went wrong with logging out");
                }
            }
            try {
                videoStream.close();
            } catch (java.io.IOException e) {
                log.warn("Something went wrong with closing videostream");
            }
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
            if (ftp != null && ftp.isConnected()) {
                try {
                    ftp.logout();
                    ftp.disconnect();
                } catch (java.io.IOException e) {
                    log.warn("Something went wrong with logging out");
                }
            }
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
            boolean success = ftp.retrieveFile(file, out);
            if (!success) {
                log.warn("FTP download returned no data for {} at {}", file, remotePath);
                return null;
            }
            return out.toByteArray();
        } catch (java.io.IOException e) {
            log.error("Failed to download '{}'", remotePath, e);
            return null;
        } finally {
            if (ftp != null && ftp.isConnected()) {
                try {
                    ftp.logout();
                    ftp.disconnect();
                } catch (java.io.IOException e) {
                    log.warn("Something went wrong with logging out");
                }
            }
            try {
                out.close();
            } catch (java.io.IOException e) {
                log.warn("Something went wrong with closing out");
            }
        }
    }

    protected FTPSClient createClient() throws java.io.IOException {
        return setupClient();
    }

}
