package uk.gov.hmcts.reform.hmc.api.services;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import uk.gov.hmcts.reform.authorisation.generators.AuthTokenGenerator;
import uk.gov.hmcts.reform.hmc.api.config.IdamTokenGenerator;
import uk.gov.hmcts.reform.hmc.api.config.launchdarkly.LaunchDarklyClient;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@SpringBootTest(classes = {RefDataJudicialServiceImpl.class})
@EnableRetry
class RefDataJudicialServiceRetryIntegrationTest {

    @Autowired
    private RefDataJudicialService refDataJudicialService;

    @MockitoBean
    private RefDataJudicialApi refDataJudicialApi;

    @MockitoBean
    private AuthTokenGenerator authTokenGenerator;

    @MockitoBean
    private IdamTokenGenerator idamTokenGenerator;

    @MockitoBean
    private LaunchDarklyClient launchDarklyClient;

    @Test
    void shouldInvokeRecoveryAndRethrowFeignException() {
        when(authTokenGenerator.generate()).thenReturn("MOCK_S2S_TOKEN");
        when(idamTokenGenerator.generateIdamTokenForRefData()).thenReturn("MOCK_AUTH_TOKEN");
        when(launchDarklyClient.isFeatureEnabled(anyString())).thenReturn(false);

        Request request = Request.create(
            Request.HttpMethod.POST,
            "/refdata/judicial/judges",
            Map.of(),
            new byte[0],
            StandardCharsets.UTF_8,
            new RequestTemplate()
        );
        FeignException feignException = new FeignException.BadRequest(
            "bad request",
            request,
            null,
            Map.of()
        );

        when(refDataJudicialApi.getJudgeDetails(anyString(), any(), any()))
            .thenThrow(feignException);

        FeignException thrown = assertThrows(
            FeignException.class,
            () -> refDataJudicialService.getJudgeDetails("4925644")
        );

        // Confirms final exception is the same one rethrown from recovery path
        assertSame(feignException, thrown);
    }
}
