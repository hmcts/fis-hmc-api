package uk.gov.hmcts.reform.hmc.api.services;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import uk.gov.hmcts.reform.ccd.client.model.CaseDetails;
import uk.gov.hmcts.reform.hmc.api.mapper.FisHmcObjectMapper;
import uk.gov.hmcts.reform.hmc.api.model.ccd.CaseData;
import uk.gov.hmcts.reform.hmc.api.model.ccd.CaseManagementLocation;
import uk.gov.hmcts.reform.hmc.api.model.ccd.Element;
import uk.gov.hmcts.reform.hmc.api.model.ccd.PartyDetails;
import uk.gov.hmcts.reform.hmc.api.model.response.ServiceHearingValues;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class HearingPhoneNumberMappingTest {

    @ParameterizedTest
    @ValueSource(strings = {"C100", "FL401"})
    void shouldNormalizeAllHearingPhonesWithoutChangingCaseData(String caseType) throws IOException {
        PartyDetails applicant = party("0161 123 1234 (+44)", "202 555 0123 (+1)");
        PartyDetails respondent = party("087 123 4567 (+353)", "+39 02 3661 8300");
        CaseData caseData = CaseData.caseDataBuilder()
            .caseTypeOfApplication(caseType)
            .caseManagementLocation(new CaseManagementLocation("7", "827534"))
            .applicants(List.of(element(applicant)))
            .respondents(List.of(element(respondent)))
            .applicantsFL401(applicant)
            .respondentsFL401(respondent)
            .build();
        Map<String, Object> data = FisHmcObjectMapper.getObjectMapper()
            .convertValue(caseData, new TypeReference<>() {});
        CaseDetails caseDetails = CaseDetails.builder().id(123L).caseTypeId("PRLAPPS").data(data).build();
        ServiceHearingValues hearingValues = ServiceHearingValues.hearingsDataWith().build();
        final String originalCaseData = FisHmcObjectMapper.getObjectMapper().writeValueAsString(data);

        new CaseFlagV2DataServiceImpl().setCaseFlagsV2Data(hearingValues, caseDetails);

        assertThat(hearingValues.getParties())
            .extracting(party -> party.getIndividualDetails().getHearingChannelPhone())
            .containsExactlyInAnyOrder(
                List.of("+441611231234"), List.of("+12025550123"),
                List.of("+353871234567"), List.of("+390236618300")
            );
        assertThat(applicant.getPhoneNumber()).isEqualTo("0161 123 1234 (+44)");
        assertThat(applicant.getSolicitorTelephone()).isEqualTo("202 555 0123 (+1)");
        assertThat(respondent.getPhoneNumber()).isEqualTo("087 123 4567 (+353)");
        assertThat(respondent.getSolicitorTelephone()).isEqualTo("+39 02 3661 8300");
        assertThat(FisHmcObjectMapper.getObjectMapper().writeValueAsString(caseDetails.getData()))
            .isEqualTo(originalCaseData);
    }

    private PartyDetails party(String phoneNumber, String solicitorPhoneNumber) {
        return PartyDetails.builder()
            .partyId(UUID.randomUUID())
            .firstName("Test")
            .lastName("Party")
            .phoneNumber(phoneNumber)
            .representativeFirstName("Test")
            .representativeLastName("Solicitor")
            .solicitorPartyId(UUID.randomUUID())
            .solicitorTelephone(solicitorPhoneNumber)
            .build();
    }

    private Element<PartyDetails> element(PartyDetails party) {
        return Element.<PartyDetails>builder().id(party.getPartyId()).value(party).build();
    }
}
