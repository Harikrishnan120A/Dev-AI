package com.devmind.optimization.service;

import com.devmind.optimization.dto.CodeOptimizationRequest;
import com.devmind.optimization.dto.CodeOptimizationResponse;

public interface CodeOptimizationService {

    CodeOptimizationResponse optimize(CodeOptimizationRequest request);
}
