package com.counselor.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResultTest {
    @Test
    void okShouldUseUnifiedSuccessShape() {
        Result<String> result = Result.ok("ready");

        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMsg());
        assertEquals("ready", result.getData());
    }

    @Test
    void failShouldUseUnifiedErrorShape() {
        Result<Void> result = Result.fail(429, "请求过于频繁");

        assertEquals(429, result.getCode());
        assertEquals("请求过于频繁", result.getMsg());
        assertNull(result.getData());
    }
}
