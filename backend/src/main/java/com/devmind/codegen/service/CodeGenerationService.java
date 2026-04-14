package com.devmind.codegen.service;

import com.devmind.codegen.dto.CodeGenerationRequest;
import com.devmind.codegen.dto.CodeGenerationResponse;

public interface CodeGenerationService {

    CodeGenerationResponse generateCode(CodeGenerationRequest request);
}
