package edu.co.escuelaing.Twine;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@SpringBootTest(properties = {
		"AUTH0_ISSUER_URI=https://test.auth0.com/",
		"MONGO_URI=mongodb://localhost:27017/test"
})
class TwineApplicationTests {

	@MockBean
	JwtDecoder jwtDecoder;

	@Test
	void contextLoads() {
	}

}
