package com.aifitness.bff.controller;

import com.aifitness.bff.client.VisionClient;
import com.aifitness.bff.dto.vision.VideoFrame;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;

@Controller
public class VisionGraphQlController {

    private final VisionClient visionClient;

    public VisionGraphQlController(VisionClient visionClient) {
        this.visionClient = visionClient;
    }

    @MutationMapping
    public boolean resetVision() {
        visionClient.reset();
        return true;
    }

    @SubscriptionMapping
    public Flux<VideoFrame> videoFrame() {
        return visionClient.videoFrames();
    }
}

