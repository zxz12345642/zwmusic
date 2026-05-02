package com.xzzixtt.zwmusic.entity.qq;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 极简版搜索结果：仅保留核心字段
 */
@Data
public class SearchResult {
    private List<Map<String, Object>> list;
}