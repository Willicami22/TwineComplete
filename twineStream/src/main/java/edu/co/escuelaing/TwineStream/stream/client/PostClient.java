package edu.co.escuelaing.TwineStream.stream.client;

import edu.co.escuelaing.TwineStream.stream.dto.PageWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class PostClient {

    private final RestTemplate restTemplate;
    private final String postServiceUrl;

    public PostClient(RestTemplate restTemplate,
                      @Value("${post.service.url}") String postServiceUrl) {
        this.restTemplate = restTemplate;
        this.postServiceUrl = postServiceUrl;
    }

    public PageWrapper<PostClientResponse> getPostsFeed(int page, int size) {
        String url = postServiceUrl + "/api/posts/feed?page=" + page + "&size=" + size;
        ParameterizedTypeReference<PageWrapper<PostClientResponse>> typeRef =
                new ParameterizedTypeReference<>() {};
        return restTemplate.exchange(url, HttpMethod.GET, null, typeRef).getBody();
    }
}
