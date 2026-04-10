package com.opuscapita.dbna.common.container.metadata;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AccessPointInfoTest {

    @Test
    void shouldReturnNullForBlankCommonName() {
        assertNull(AccessPointInfo.parseFromCommonName(null));
        assertNull(AccessPointInfo.parseFromCommonName(" "));
    }

    @Test
    void shouldTreatSinglePartCommonNameAsId() {
        AccessPointInfo apInfo = AccessPointInfo.parseFromCommonName("PNO000104");

        assertEquals("PNO000104", apInfo.getId());
        assertEquals("PNO000104", apInfo.getName());
        assertEquals("PNO000104", apInfo.getSubject());
        assertNull(apInfo.getCountry());
    }

    @Test
    void shouldParseDistinguishedNameAndExposeFields() {
        AccessPointInfo apInfo = AccessPointInfo.parseFromCommonName("C=FI, O=OpusCapita, OU=PEPPOL AP, CN=PNO000104");

        assertEquals("PNO000104", apInfo.getId());
        assertEquals("OpusCapita", apInfo.getName());
        assertEquals("PEPPOL AP", apInfo.getSubject());
        assertEquals("FI", apInfo.getCountry());
        assertEquals("C=FI, O=OpusCapita, OU=PEPPOL AP, CN=PNO000104", apInfo.toString());
    }

    @Test
    void shouldHandleMissingValuesAsEmptyStrings() {
        AccessPointInfo apInfo = AccessPointInfo.parseFromCommonName("C=, O=, OU=Unit, CN=");

        assertEquals("", apInfo.getId());
        assertEquals("", apInfo.getName());
        assertEquals("Unit", apInfo.getSubject());
        assertEquals("", apInfo.getCountry());
    }
}

