package com.marriott.mrt.core.network.request;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Sergio R. Angeles on 1/26/16.
 */
public class IncludeParam {

    private List<String> paramList;

    public List<String> getParamList() {
        return paramList;
    }


    private IncludeParam(List<String> paramList) {
        this.paramList = paramList;
    }

    public static class Builder {
        private List<String> includeParamList;

        public Builder() {
            this.includeParamList = new ArrayList<>();
        }

        public Builder setIncludeParam(String param) {
            if (!StringUtils.isEmpty(param)) {
                this.includeParamList.add(param);
            }
            return this;
        }

        public Builder setIncludeParamList(List<String> paramList) {
            if (paramList != null && !paramList.isEmpty()) {
                for (String param : paramList) {
                    this.includeParamList.add(param);
                }

            }
            return this;
        }

        public IncludeParam build() {
            return new IncludeParam(includeParamList);
        }
    }

    public String getIncludeParamaters() {
        String params = null;
        if (paramList != null && !paramList.isEmpty()) {
            params = StringUtils.join(paramList, ",");
        }
        return params;
    }
}
