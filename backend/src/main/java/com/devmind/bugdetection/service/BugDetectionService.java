package com.devmind.bugdetection.service;

import com.devmind.bugdetection.dto.BugDetectionRequest;
import com.devmind.bugdetection.dto.BugDetectionResponse;

public interface BugDetectionService {

    BugDetectionResponse analyze(BugDetectionRequest request);
}
