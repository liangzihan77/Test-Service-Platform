package com.zkzx.platform.common;

import java.util.List;

public record PageResult<T>(Long total, Long page, Long size, List<T> records) {
}
