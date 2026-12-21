package com.music.resourceservice.controller;

import com.music.resourceservice.dto.IdResponse;
import com.music.resourceservice.dto.IdsResponse;
import com.music.resourceservice.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resources")
@RequiredArgsConstructor
public class ResourceController {

    private static final MediaType AUDIO_MPEG =
            MediaType.parseMediaType("audio/mpeg");

    private final ResourceService resourceService;

    @PostMapping
    public ResponseEntity<IdResponse> uploadResource(
            @RequestBody(required = false) byte[] data,
            @RequestHeader(
                    value = HttpHeaders.CONTENT_TYPE,
                    required = false
            ) String contentType) {

        return ResponseEntity.ok(
                resourceService.uploadResource(data, contentType)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getResource(
            @PathVariable("id") String id) {

        return ResponseEntity.ok()
                .contentType(AUDIO_MPEG)
                .body(resourceService.getResource(id));
    }

    @DeleteMapping
    public ResponseEntity<IdsResponse> deleteResources(
            @RequestParam("id") String ids) {

        return ResponseEntity.ok(
                resourceService.deleteResources(ids)
        );
    }
}
