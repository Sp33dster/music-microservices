package com.music.resourceservice.repository;

import com.music.resourceservice.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    @Query(value = """
            SELECT id 
            FROM resources
            WHERE id IN (:ids)
            ORDER BY id 
            FOR UPDATE""",
            nativeQuery = true)
    List<Long> findExistingIdsForUpdate(@Param("ids")Collection<Long> ids);

    List<Resource> data(byte[] data);

    List<Resource> id(Long id);
}
