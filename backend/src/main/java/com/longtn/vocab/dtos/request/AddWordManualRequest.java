package com.longtn.vocab.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddWordManualRequest {
    private String word;
    private String vnMeaning;
    private String engDefinition;
    private String ipa;
    private String note;
    private String example;
    private String tag;
}
