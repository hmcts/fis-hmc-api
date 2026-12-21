package uk.gov.hmcts.reform.hmc.api.utils;

import uk.gov.hmcts.reform.hmc.api.model.ccd.CaseData;

public class CaseUtils {

    private CaseUtils() {

    }

    public static String getCaseTypeOfApplication(CaseData caseData) {
        return caseData.getCaseTypeOfApplication() != null
            ? caseData.getCaseTypeOfApplication() : caseData.getSelectedCaseTypeID();
    }
}
