package com.music.songservice.mapper;

import com.music.songservice.dto.SongResponse;
import com.music.songservice.entity.Song;
import org.springframework.stereotype.Component;

@Component
public class SongMapper {

    public SongResponse toResponse(Song song){
        return new SongResponse(
                song.getId(),
                song.getName(),
                song.getArtist(),
                song.getAlbum(),
                song.getDuration(),
                song.getYear()
        );
    }
}
