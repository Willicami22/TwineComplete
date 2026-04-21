package edu.co.escuelaing.TwineStream.stream.service;

import edu.co.escuelaing.TwineStream.stream.dto.PageWrapper;
import edu.co.escuelaing.TwineStream.stream.dto.StreamResponse;

public interface StreamService {
    PageWrapper<StreamResponse> getStreamFeed(int page, int size);
}
