package com.music.resourceservice.client;

import com.music.resourceservice.client.dto.DeletedSongResponse;
import com.music.resourceservice.client.dto.SongIdResponse;
import com.music.resourceservice.client.dto.SongRequest;
import com.music.resourceservice.config.SongServiceProperties;
import com.music.resourceservice.dto.Mp3Metadata;
import com.music.resourceservice.exception.SongServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
public class SongServiceClient {

    private final RestClient restClient;

    public SongServiceClient(RestClient.Builder builder, SongServiceProperties properties) {
        this.restClient = builder
                .baseUrl(properties.baseUrl())
                .build();
    }

    public Long createSong(Long resourceId, Mp3Metadata metadata) {
        SongRequest request = new SongRequest(
                resourceId,
                metadata.name(),
                metadata.artist(),
                metadata.album(),
                metadata.duration(),
                metadata.year()
        );

        try {
            ResponseEntity<SongIdResponse> response = restClient.post()
                    .uri("/songs")
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toEntity(SongIdResponse.class);

            SongIdResponse body = response.getBody();

            if (response.getStatusCode() != HttpStatus.OK || body == null
                        || !Objects.equals(resourceId, body.id())) {
                throw new SongServiceException("Invalid response from Song Service");
            }

            log.debug("Song Service created metadata for ID={}", resourceId);

            return body.id();
        } catch (RestClientResponseException exception) {
            throw new SongServiceException(
                    "Song Service rejected metadata creation",
                    exception.getStatusCode().value(),
                    exception
            );
        } catch (RestClientException exception) {
            throw new SongServiceException(
                    "Failed to communicate with Song Service",
                    null,
                    exception
            );
        }
    }

    public List<Long> deleteSongs(List<Long> resourceIds){

        if (resourceIds.isEmpty()) {
            return List.of();
        }

        String csv = resourceIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        try {
            ResponseEntity<DeletedSongResponse> response = restClient.delete()
                    .uri(builder -> builder
                            .path("/songs")
                            .queryParam("id", csv)
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .toEntity(DeletedSongResponse.class);

            DeletedSongResponse body = response.getBody();

            if (response.getStatusCode() != HttpStatus.OK || body == null
                                            || body.ids() == null
                                            || body.ids().stream().anyMatch(
                                                    id -> id == null || !resourceIds.contains(id))) {
                throw new SongServiceException("Invalid delete response from Song Service");
            }

            log.debug("Song Service deleted metadata for ID={}", body.ids());

            return List.copyOf(body.ids());

        } catch (RestClientResponseException exception) {
            throw new SongServiceException(
                    "Song Service rejected metadata deletion",
                    exception.getStatusCode().value(),
                    exception
            );
        } catch (RestClientException exception){
            throw new SongServiceException(
                    "Failed to communicate with Song Service",
                    null,
                    exception
            );
        }
    }
}
