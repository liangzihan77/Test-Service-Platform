package com.zkzx.platform.dto;

import java.util.List;

public record IdsRequest(List<Long> referenceIds, List<Long> toolIds, List<Long> testItemIds) {
}
