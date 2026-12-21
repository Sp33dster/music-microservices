package com.music.resourceservice.service;

import com.music.resourceservice.client.SongServiceClient;
import com.music.resourceservice.dto.IdResponse;
import com.music.resourceservice.dto.IdsResponse;
import com.music.resourceservice.dto.Mp3Metadata;
import com.music.resourceservice.entity.Resource;
import com.music.resourceservice.exception.ResourceNotFoundException;
import com.music.resourceservice.metadata.Mp3MetadataExtractor;
import com.music.resourceservice.repository.ResourceRepository;
import com.music.resourceservice.validation.IdValidator;
import com.music.resourceservice.validation.ResourceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final Mp3MetadataExtractor metadataExtractor;
    private final SongServiceClient songServiceClient;
    private final ResourceValidator resourceValidator;
    private final IdValidator idValidator;

    @Transactional
    public IdResponse uploadResource(byte[] data, String contentType) {
        resourceValidator.validateContentType(contentType);

        Mp3Metadata metadata = metadataExtractor.extract(data);

        Resource resource = resourceRepository.save(new Resource(data));

        Long resourceId = resource.getId();

        songServiceClient.createSong(resourceId, metadata);

        return new IdResponse(resourceId);
    }

    @Transactional(readOnly = true)
    public byte[] getResource(String rawId) {

        Long id = idValidator.validateId(rawId);

        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(id))
                .getData();
    }

    @Transactional
    public IdsResponse deleteResources(String rawIds) {

        List<Long> ids = idValidator.validateIds(rawIds);

        List<Long> existingIds = resourceRepository.findExistingIdsForUpdate(ids);

        if (existingIds.isEmpty()) {
            return new IdsResponse(List.of());
        }

        resourceRepository.deleteAllByIdInBatch(existingIds);

        songServiceClient.deleteSongs(existingIds);

        return new IdsResponse(existingIds);
    }
}
