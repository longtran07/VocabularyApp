package com.longtn.vocab.dtos.response;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Data
public class SessionDetailResponse {

    private SessionInfo session;

    private List<AnnotationInfo> annotations;
}
