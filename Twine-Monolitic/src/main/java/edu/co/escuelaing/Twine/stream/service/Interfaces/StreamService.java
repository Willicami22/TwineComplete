package edu.co.escuelaing.Twine.stream.service.Interfaces;

import edu.co.escuelaing.Twine.stream.dto.Response.StreamResponse;
import org.springframework.data.domain.Page;

public interface StreamService {
    Page<StreamResponse> getStreamFeed(int page, int size);
}
