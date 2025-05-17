package ap.periskal.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.ftp.FTPSClient;
import org.apache.commons.net.PrintCommandListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ap.periskal.backend.exception.io.IOException;

import java.io.InputStream;
import java.io.PrintWriter;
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

    public List<String> listFilesOnFtpServer() {
        FTPSClient ftp = new FTPSClient("SSL", false);
        ftp.setAuthValue("SSL");
        ftp.addProtocolCommandListener(new PrintCommandListener(new PrintWriter(System.out)));

        try {
            ftp.connect(ftpHost, 9910);
            int reply = ftp.getReplyCode();
            if (!FTPReply.isPositiveCompletion(reply)) {
                ftp.disconnect();
                throw new IOException("Exception in connecting to FTP Server");
            }

            if (!ftp.login(ftpUser, ftpPass)) {
                throw new IOException("Could not login to FTP server");
            }

            ftp.setFileType(FTP.BINARY_FILE_TYPE);
            ftp.execPBSZ(0);
            ftp.execPROT("P");
            ftp.enterLocalPassiveMode();

            FTPFile[] files = ftp.listFiles();
            List<String> fileNames = Arrays.stream(files)
                    .map(FTPFile::getName)
                    .collect(Collectors.toList());

            ftp.logout();
            ftp.disconnect();
            return fileNames;

        } catch (java.io.IOException e) {
            log.error("FTP connection failed", e);
            throw new IOException("FTP Connection failed");
        }
    }

    public List<String> uploadVideo(String remoteFilename, InputStream videoStream) {
        FTPSClient ftp = new FTPSClient("SSL", false);
        ftp.setAuthValue("SSL");
        ftp.addProtocolCommandListener(new PrintCommandListener(new PrintWriter(System.out)));
        try {
            ftp.connect(ftpHost, 9910);
            if (!FTPReply.isPositiveCompletion(ftp.getReplyCode())) {
                ftp.disconnect();
                throw new IOException("Exception in connecting to FTP Server");
            }
            if (!ftp.login(ftpUser, ftpPass)) {
                throw new IOException("Could not login to FTP server");
            }

            ftp.setFileType(FTP.BINARY_FILE_TYPE);
            ftp.execPBSZ(0);
            ftp.execPROT("P");
            ftp.enterLocalPassiveMode();

            String dir = "groep9";
            if (!ftp.changeWorkingDirectory(dir)) {

                if (!ftp.makeDirectory(dir)) {
                    log.warn("Could not create remote directory '{}'", dir);
                }
                if (!ftp.changeWorkingDirectory(dir)) {
                    throw new IOException("Failed to change to remote directory: " + dir);
                }
            }

            boolean ok = ftp.storeFile(remoteFilename, videoStream);
            videoStream.close();

            FTPFile[] updatedFiles = ftp.listFiles();
            List<String> updatedNames = Arrays.stream(updatedFiles)
                    .map(FTPFile::getName)
                    .collect(Collectors.toList());
            log.info("Contents of '{}': {}", dir, updatedNames);

            ftp.logout();
            ftp.disconnect();

            return updatedNames;

        } catch (java.io.IOException e) {
            log.error("FTPS upload failed", e);
            throw new IOException("FTPS upload failed for " + remoteFilename);
        }
    }

}
