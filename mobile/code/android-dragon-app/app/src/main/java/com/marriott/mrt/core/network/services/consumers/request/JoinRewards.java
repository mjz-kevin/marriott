package com.marriott.mrt.core.network.services.consumers.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.features.join.model.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by sbagu369 on 11/13/17.
 */

public class JoinRewards extends GsonObject {
    private static final String ENROLLMENT_SOURCE_MARRIOTT = "MRMB";
    private static final String CURRENCY_CODE = "HP";

    @SerializedName("enrollmentSource")
    private String enrollmentSource;

    @SerializedName("currency")
    private Type currency;

    @SerializedName("program")
    private List<JoinProgram> program = new ArrayList<>();

    public JoinRewards() {
        JoinProgram programItem = new JoinProgram();
        program.add(programItem);
        currency = new Type(CURRENCY_CODE);
        enrollmentSource = ENROLLMENT_SOURCE_MARRIOTT;
    }

    public Type getCurrency() {
        return currency;
    }

    public void setCurrency(Type currency) {
        this.currency = currency;
    }

    public List<JoinProgram> getProgram() {
        return program;
    }

    public void setProgram(List<JoinProgram> program) {
        this.program = program;
    }

    public String getEnrollmentSource() {
        return enrollmentSource;
    }

    public void setEnrollmentSource(String enrollmentSource) {
        this.enrollmentSource = enrollmentSource;
    }
}
