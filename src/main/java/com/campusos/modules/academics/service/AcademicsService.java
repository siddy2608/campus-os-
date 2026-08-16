package com.campusos.modules.academics.service;

import com.campusos.common.exception.ResourceNotFoundException;
import com.campusos.modules.academics.mysql.entity.AcademicProgram;
import com.campusos.modules.academics.mysql.repository.AcademicProgramRepository;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AcademicsService {

    private static final Duration PROGRAM_CACHE_TTL = Duration.ofMinutes(15);

    private final AcademicProgramRepository academicProgramRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Demonstrates Redis caching for relatively stable academic catalog data.
     * TODO: add explicit cache invalidation when program definitions are edited.
     */
    public AcademicProgram getProgramByCode(String code) {
        String cacheKey = "academics:program:" + code;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof AcademicProgram program) {
            return program;
        }

        AcademicProgram program = academicProgramRepository.findByCode(code)
                .orElseThrow(() -> ResourceNotFoundException.of("Academic program", code));
        redisTemplate.opsForValue().set(cacheKey, program, PROGRAM_CACHE_TTL);
        return program;
    }

    public List<AcademicProgram> listPrograms() {
        return academicProgramRepository.findAll();
    }
}
