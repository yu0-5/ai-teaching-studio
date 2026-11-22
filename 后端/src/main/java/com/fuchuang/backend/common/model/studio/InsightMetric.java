package com.fuchuang.backend.common.model.studio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsightMetric {
    private String label;
    private String value;
    private String detail;
}
