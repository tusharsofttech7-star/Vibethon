package com.stark.vibeathon.service;

import com.stark.vibeathon.dto.TestEchoRequest;
import com.stark.vibeathon.dto.TestResponse;

public interface TestService {

    TestResponse getTestInfo();

    TestResponse echoMessage(TestEchoRequest request);
}
