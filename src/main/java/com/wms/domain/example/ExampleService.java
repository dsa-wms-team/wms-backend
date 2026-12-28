package com.wms.domain.example;

// [운영 전 삭제] 예시 코드. 배포 전에 이 파일을 지운다

import com.wms.global.error.BusinessException;
import com.wms.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * [서비스] 업무 규칙과 트랜잭션을 담당하는 곳.
 *
 * <p>트랜잭션: 여러 DB 작업을 "전부 성공 아니면 전부 취소"로 묶는 것.
 * 메서드 안에서 BusinessException이 나면 그 안에서 저장한 것이 모두 되돌려진다(롤백).
 *
 * <p>클래스에는 읽기 전용(readOnly = true)을 걸고, 값을 바꾸는 메서드에만 @Transactional을 다시 붙인다.
 * 빠뜨리면 저장이나 수정이 DB에 반영되지 않거나 오류가 난다.
 */
@Service                        // 스프링이 객체를 만들어 관리한다
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExampleService {

    private final ExampleRepository exampleRepository;

    public ExampleDto.Response find(Long id) {
        return exampleRepository.findById(id)        // 결과가 없을 수 있어서 Optional로 온다
                .map(ExampleDto.Response::from)      // 있으면 DTO로 바꾸고
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "예시를 찾을 수 없습니다")); // 없으면 404
    }

    @Transactional // 저장하므로 읽기 전용을 해제한다
    public ExampleDto.Response create(ExampleDto.CreateRequest request) {
        Example saved = exampleRepository.save(new Example(request.name(), request.qty()));
        return ExampleDto.Response.from(saved); // 저장 후에는 id가 채워져 있다
    }
}
