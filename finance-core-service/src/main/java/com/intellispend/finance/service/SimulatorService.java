package com.intellispend.finance.service;

import com.intellispend.finance.dto.WhatIfSimulationRequest;
import com.intellispend.finance.dto.WhatIfSimulationRequest.WhatIfSimulationResponse;

public interface SimulatorService {

    WhatIfSimulationResponse simulate(Long userId, WhatIfSimulationRequest request);
}
