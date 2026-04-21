package edu.co.escuelaing.Twine.post.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "A media attachment (image, video, etc.)")
public class Media {

    @Schema(description = "Public URL of the media file", example = "https://cdn.example.com/img/abc123.jpg")
    private String url;

    @Schema(description = "MIME type or category of the media", example = "image/jpeg")
    private String type;
}
