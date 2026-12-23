package com.aifitness.bff.client;

import com.aifitness.bff.dto.common.MessageResponse;
import com.aifitness.bff.dto.vision.VideoFrame;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Base64;

/** Calls the vision endpoints of {@code aifitness-service}. */
@Component
public class VisionClient {

    private static final Duration FRAME_INTERVAL = Duration.ofMillis(80); // ~12 fps

    private final RestClient serviceRestClient;
    private final WebClient streamClient;

    public VisionClient(RestClient serviceRestClient, @Value("${service.base-url}") String baseUrl) {
        this.serviceRestClient = serviceRestClient;
        this.streamClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    public MessageResponse reset() {
        return serviceRestClient.post()
                .uri("/vision/reset")
                .retrieve()
                .body(MessageResponse.class);
    }

    /**
     * Streams JPEG frames parsed from the service's MJPEG feed. Cancelling the
     * subscription cancels the upstream HTTP connection.
     */
    public Flux<VideoFrame> videoFrames() {
        return Flux.defer(() -> {
            JpegFrameSplitter splitter = new JpegFrameSplitter();
            return streamClient.get()
                    .uri("/vision/video-feed")
                    .retrieve()
                    .bodyToFlux(DataBuffer.class)
                    .map(buffer -> {
                        byte[] bytes = new byte[buffer.readableByteCount()];
                        buffer.read(bytes);
                        DataBufferUtils.release(buffer);
                        return bytes;
                    })
                    .concatMapIterable(splitter::feed)
                    .sample(FRAME_INTERVAL)
                    .map(frame -> new VideoFrame(Base64.getEncoder().encodeToString(frame)));
        });
    }
}

