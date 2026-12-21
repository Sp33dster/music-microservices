package com.music.songservice.dto;

import java.util.List;

public record IdsResponse(List<Long> ids) {

    public IdsResponse{
        ids = List.copyOf(ids);
    }
}
