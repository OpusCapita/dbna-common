package com.opuscapita.dbna.common.eventing.jsd;

import org.apache.commons.lang3.StringEscapeUtils;

public class JsdEntity {

    private String shortDescription;
    private String detailedDescription;

    public JsdEntity(String shortDescription, String detailedDescription, String customerId) {
        this.shortDescription = shortDescription;
        this.detailedDescription = detailedDescription;
    }

    public String getShortDescription() {
        return this.shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDetailedDescription() {
        return this.detailedDescription;
    }

    public void setDetailedDescription(String detailedDescription) {
        this.detailedDescription = detailedDescription;
    }

    public String escape(String in) {
        return StringEscapeUtils.escapeJson(in);
    }

    public String getAsJSON() {

        String summary;
        String shortDesc;
        String json;
        String newline = "\n";

        shortDesc = this.escape(this.getShortDescription());
        summary = shortDesc.substring(0, Math.min(shortDesc.length(), 254));

        json =
                "{" + newline +
                        "  \"fields\": {" + newline +
                        "    \"project\": {" + newline +
                        "      \"id\": \"10800\"" + newline +
                        "    }," + newline +
                        "    \"issuetype\": {" + newline +
                        "      \"id\": \"10202\"" + newline +
                        "    }," + newline +
                        "    \"summary\": \"" + summary + "\"," + newline +
                        "    \"description\": \"" + this.escape(this.getDetailedDescription()) + "\"" + newline +
                        "  }" + newline +
                        "}" + newline;


        return json;

    }
}

