package com.music.songservice.repository;

import com.music.songservice.entity.Song;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SongRepository extends JpaRepository<Song, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO songs (id, name, artist, album, duration, year)
                        VALUES (:id, :name, :artist, :album, :duration, :year)
                                    ON CONFLICT (id) DO NOTHING """,
            nativeQuery = true)
    int insert(
            @Param("id") Long id,
            @Param("name") String name,
            @Param("artist") String artist,
            @Param("album") String album,
            @Param("duration") String duration,
            @Param("year") String year
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM Song s 
            WHERE s.id IN :ids
            ORDER BY s.id""")
    List<Song> findAllByIdsForUpdate(
            @Param("ids")Collection<Long> ids
            );

    List<Song> id(Long id);
}
