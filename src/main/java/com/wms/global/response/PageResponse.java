package com.wms.global.response;

import java.util.List;
import org.springframework.data.domain.Page;

/**
 * 목록 API의 data 칸 형식. 스프링의 Page를 그대로 내보내면 JSON 모양이 라이브러리 버전에 따라
 * 달라질 수 있어서, 화면과 약속한 값만 담는다. page는 0부터 시작한다.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
