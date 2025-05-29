package ap.periskal.backend.model;

import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

public class VideoStream {
    public final StreamingResponseBody body;
    public final long contentLength;
    public final long rangeStart, rangeEnd, fileLength;
    public final MediaType mediaType;

    public VideoStream(StreamingResponseBody body,
            long contentLength,
            long rangeStart,
            long rangeEnd,
            long fileLength,
            MediaType mediaType) {
        this.body = body;
        this.contentLength = contentLength;
        this.rangeStart = rangeStart;
        this.rangeEnd = rangeEnd;
        this.fileLength = fileLength;
        this.mediaType = mediaType;
    }
}
