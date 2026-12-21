package com.music.songservice.exception;

public class SongAlreadyExistException extends RuntimeException {

    public SongAlreadyExistException(Long id){
        super("Metadata for resource ID=%d already exists"
                .formatted(id));
    }

}
