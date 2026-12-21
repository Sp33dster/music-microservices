package com.music.songservice.controller;

import com.music.songservice.dto.IdResponse;
import com.music.songservice.dto.IdsResponse;
import com.music.songservice.dto.SongRequest;
import com.music.songservice.dto.SongResponse;
import com.music.songservice.service.SongService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        value = "/songs",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IdResponse> createSong(
            @Valid @RequestBody SongRequest request
            ) {
        return ResponseEntity.ok(songService.createSong(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongResponse> getSong(
            @PathVariable("id") String id
    ) {
        return ResponseEntity.ok(songService.getSong(id));
    }

    @DeleteMapping
    public ResponseEntity<IdsResponse> deleteSongs(
            @RequestParam("id") String ids
    ) {
        return ResponseEntity.ok(songService.deleteSongs(ids));
    }
}
