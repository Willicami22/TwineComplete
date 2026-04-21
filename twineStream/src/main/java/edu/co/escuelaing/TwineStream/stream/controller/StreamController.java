package edu.co.escuelaing.TwineStream.stream.controller;

import edu.co.escuelaing.TwineStream.stream.dto.PageWrapper;
import edu.co.escuelaing.TwineStream.stream.dto.StreamResponse;
import edu.co.escuelaing.TwineStream.stream.service.StreamService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stream")
@AllArgsConstructor
public class StreamController {

    private final StreamService streamService;

    @GetMapping
    public ResponseEntity<PageWrapper<StreamResponse>> getStream(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(streamService.getStreamFeed(page, size));
    }
}
