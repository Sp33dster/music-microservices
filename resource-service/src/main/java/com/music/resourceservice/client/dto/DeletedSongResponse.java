package com.music.resourceservice.client.dto;

import java.util.List;

public record DeletedSongResponse(List<Long> ids) {
}
