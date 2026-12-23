package uk.gov.hmcts.reform.hmc.api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import uk.gov.hmcts.reform.authorisation.generators.AuthTokenGenerator;
import uk.gov.hmcts.reform.hmc.api.config.IdamTokenGenerator;
import uk.gov.hmcts.reform.hmc.api.config.launchdarkly.LaunchDarklyClient;
import uk.gov.hmcts.reform.hmc.api.model.response.JudgeDetail;

@ExtendWith(SpringExtension.class)
@ActiveProfiles("test")
public class RefDataJudicialServiceTest {

    @InjectMocks private RefDataJudicialServiceImpl refDataJudicialService;

    @Mock private RefDataJudicialApi refDataJudicialApi;

    @Mock private AuthTokenGenerator authTokenGenerator;

    @Mock private IdamTokenGenerator idamTokenGenerator;

    @Mock
    LaunchDarklyClient launchDarklyClient;

    @Test
    void shouldFetchJudgeDetailsRefDataJudicialTestV1() {
        JudgeDetail judgeDetail = JudgeDetail.judgeDetailWith().hearingJudgeName("test").build();
        List<JudgeDetail> judgeDetailsList = new ArrayList<>();
        judgeDetailsList.add(judgeDetail);
        when(authTokenGenerator.generate()).thenReturn("MOCK_S2S_TOKEN");
        when(idamTokenGenerator.generateIdamTokenForRefData()).thenReturn("MOCK_AUTH_TOKEN");
        when(refDataJudicialApi.getJudgeDetails(anyString(), any(), any()))
                .thenReturn(judgeDetailsList);
        when(launchDarklyClient.isFeatureEnabled(anyString())).thenReturn(false);

        String judgeId = "4925644";
        JudgeDetail judgeDetailResp = refDataJudicialService.getJudgeDetails(judgeId);

        assertNotNull(judgeDetailResp);
        assertEquals("test", judgeDetailResp.getHearingJudgeName());
    }

    @Test
    void shouldFetchJudgeDetailsRefDataJudicialTestV2() {
        JudgeDetail judgeDetail = JudgeDetail.judgeDetailWith().hearingJudgeName("test").build();
        List<JudgeDetail> judgeDetailsList = new ArrayList<>();
        judgeDetailsList.add(judgeDetail);
        when(authTokenGenerator.generate()).thenReturn("MOCK_S2S_TOKEN");
        when(idamTokenGenerator.generateIdamTokenForRefData()).thenReturn("MOCK_AUTH_TOKEN");
        when(refDataJudicialApi.getJudgeDetailsV2(anyString(), any(), any()))
            .thenReturn(judgeDetailsList);
        when(launchDarklyClient.isFeatureEnabled(anyString())).thenReturn(true);

        String judgeId = "4925644";
        JudgeDetail judgeDetailResp = refDataJudicialService.getJudgeDetails(judgeId);
        assertNotNull(judgeDetailResp);
        assertEquals("test", judgeDetailResp.getHearingJudgeName());
    }

}
