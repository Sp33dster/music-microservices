package com.music.songservice.service;

import com.music.songservice.dto.IdResponse;
import com.music.songservice.dto.IdsResponse;
import com.music.songservice.dto.SongRequest;
import com.music.songservice.dto.SongResponse;
import com.music.songservice.entity.Song;
import com.music.songservice.exception.SongAlreadyExistException;
import com.music.songservice.exception.SongNotFoundException;
import com.music.songservice.mapper.SongMapper;
import com.music.songservice.repository.SongRepository;
import com.music.songservice.validation.IdValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SongService {

    private final SongRepository songRepository;
    private final SongMapper songMapper;
    private final IdValidator idValidator;

    @Transactional
    public IdResponse createSong(SongRequest request){

        int insertedRows = songRepository.insert(
                request.id(),
                request.name(),
                request.artist(),
                request.album(),
                request.duration(),
                request.year()
        );

        if (insertedRows == 0){
            throw new SongAlreadyExistException(request.id());
        }

        log.debug("Inserted song meatdata for ID={}", request.id());

        return new IdResponse(request.id());
    }

    @Transactional(readOnly = true)
    public SongResponse getSong(String rawId){

        Long id = idValidator.validateId(rawId);

        Song song = songRepository.findById(id)
                .orElseThrow(() -> new SongNotFoundException(id));

        return songMapper.toResponse(song);
    }

    @Transactional
    public IdsResponse deleteSongs(String rawIds) {
        List<Long> ids = idValidator.validateIds(rawIds);

        List<Song> existingSongs = songRepository.findAllByIdsForUpdate(ids);

        List<Long> deletedIds = existingSongs.stream()
                .map(Song::getId)
                .toList();

        if (!deletedIds.isEmpty()){
            songRepository.deleteAllByIdInBatch(deletedIds);
        }

        log.debug("Deleted song metadata for IDs={}", deletedIds);

        return new IdsResponse(deletedIds);
    }
}
