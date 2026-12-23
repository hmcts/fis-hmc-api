package uk.gov.hmcts.reform.hmc.api.services;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import uk.gov.hmcts.reform.authorisation.generators.AuthTokenGenerator;
import uk.gov.hmcts.reform.hmc.api.config.IdamTokenGenerator;
import uk.gov.hmcts.reform.hmc.api.config.launchdarkly.LaunchDarklyClient;
import uk.gov.hmcts.reform.hmc.api.model.request.JudgeRequestDTO;
import uk.gov.hmcts.reform.hmc.api.model.response.JudgeDetail;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class RefDataJudicialServiceImpl implements RefDataJudicialService {

    @Autowired
    AuthTokenGenerator authTokenGenerator;

    @Autowired
    IdamTokenGenerator idamTokenGenerator;

    @Autowired
    RefDataJudicialApi refDataJudicialApi;

    @Autowired
    LaunchDarklyClient launchDarklyClient;

    /**
     * This method will get all the judge details of a particular judge(judgeId).
     *
     * @param judgeId data to get Judge details from refData-judicial.
     * @return courtDetail, particular Judge detail.
     */
    @Override
    @Retryable(retryFor = {FeignException.class}, recover = "getJudgeDetailsRecovery")
    public JudgeDetail getJudgeDetails(String judgeId) throws FeignException {
        JudgeDetail judgeDetail = null;
        log.info("Calling RefData Judicial getJudgeDetails for judgeId={}", judgeId);
        List<String> personalCodeList = new ArrayList<>();
        personalCodeList.add(judgeId);
        JudgeRequestDTO judgeRequestDto =
                JudgeRequestDTO.judgeRequestWith().personalCode(personalCodeList).build();
        List<JudgeDetail> judgeDetailList = null;
        if (launchDarklyClient.isFeatureEnabled("judicial-v2-change")) {
            log.info("Refdata Judicial API V2 called and LD flag is ON");
            judgeDetailList = refDataJudicialApi.getJudgeDetailsV2(
                idamTokenGenerator.generateIdamTokenForRefData(),
                authTokenGenerator.generate(),
                judgeRequestDto
            );
        } else {
            log.info("Refdata Judicial API V1 called and LD flag is OFF");
            judgeDetailList = refDataJudicialApi.getJudgeDetails(
                idamTokenGenerator.generateIdamTokenForRefData(),
                authTokenGenerator.generate(),
                judgeRequestDto
            );
        }

        log.info(
            "RefData Judicial call completed successfully for judgeId={}, resultCount={}",
            judgeId,
            judgeDetailList == null ? 0 : judgeDetailList.size()
        );

        if (judgeDetailList != null && !judgeDetailList.isEmpty()) {
            judgeDetail = judgeDetailList.getFirst();
            log.info(
                "Judge details found for judgeId={}",
                judgeId
            );
        } else {
            log.warn("No RefData Judicial details found for judgeId={}", judgeId);
        }
        return judgeDetail;
    }

    @Recover
    private JudgeDetail getJudgeDetailsRecovery(FeignException exception, String judgeId) {
        log.error("RefData JRD lookup failed for judgeId={}", judgeId, exception);
        throw exception;
    }
}
