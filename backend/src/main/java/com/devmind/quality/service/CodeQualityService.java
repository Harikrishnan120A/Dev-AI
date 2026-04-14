package com.devmind.quality.service;

import com.devmind.quality.dto.CodeQualityRequest;
import com.devmind.quality.dto.CodeQualityResponse;

public interface CodeQualityService {

    CodeQualityResponse analyze(CodeQualityRequest request);
}
