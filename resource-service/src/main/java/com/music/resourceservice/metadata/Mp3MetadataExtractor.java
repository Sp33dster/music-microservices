package com.music.resourceservice.metadata;

import com.music.resourceservice.dto.Mp3Metadata;
import com.music.resourceservice.exception.InvalidResourceException;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.mime.MimeTypes;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.mp3.Mp3Parser;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

@Component
public class Mp3MetadataExtractor {

    private static final String MP3_MEDIA_TYPE = "audio/mpeg";

    public Mp3Metadata extract(byte[] data){

        if (data == null || data.length == 0){
            throw new InvalidResourceException("Mp3 file must not be empty");
        }

        try (ByteArrayInputStream input = new ByteArrayInputStream(data)) {
            validateFileType(input);

            Metadata metadata = new Metadata();

            Mp3Parser parser = new Mp3Parser();

            parser.parse(
                    input,
                    new DefaultHandler(),
                    metadata,
                    new ParseContext()
            );

            return new Mp3Metadata(
                    metadata.get(TikaCoreProperties.TITLE),
                    metadata.get(XMPDM.ARTIST),
                    metadata.get(XMPDM.ALBUM),
                    formatDuration(metadata.get(XMPDM.DURATION)),
                    metadata.get(XMPDM.RELEASE_DATE)
            );
        } catch (IOException | SAXException | TikaException exception){
            throw new InvalidResourceException("Invalid MP3 file", exception);
        }
    }

    private void validateFileType(ByteArrayInputStream input) throws IOException{
        String detectedType = MimeTypes.getDefaultMimeTypes()
                .detect(input, new Metadata())
                .toString();

        if (!MP3_MEDIA_TYPE.equals(detectedType)) {
            throw new InvalidResourceException("Invalid file format: " + detectedType + ". Only MP3 files are allowed");
        }
    }

    private String formatDuration(String rawDuration) {

        if (rawDuration == null) {
            throw new InvalidResourceException("MP3 duration could not be determined");
        }

        try {
            double duration = Double.parseDouble(rawDuration);

            if (!Double.isFinite(duration) || duration <= 0) {
                throw new InvalidResourceException("Invalid MP3 duration");
            }

            long totalSeconds = (long) duration;

            long minutes = totalSeconds / 60;
            long seconds = totalSeconds % 60;

            return String.format(
                    Locale.ROOT,
                    "%02d:%02d",
                    minutes,
                    seconds
            );
        } catch (NumberFormatException exception) {
            throw new InvalidResourceException("Invalid MP3 duration", exception);
        }
    }
}
