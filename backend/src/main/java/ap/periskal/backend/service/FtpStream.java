package ap.periskal.backend.service;

import java.io.InputStream;

import org.apache.commons.net.ftp.FTPSClient;

public class FtpStream {
    public final InputStream inputStream;
    public final FTPSClient client;

    public FtpStream(InputStream inputStream, FTPSClient client) {
        this.inputStream = inputStream;
        this.client = client;
    }
}
