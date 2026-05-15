package com.liveclassassignment.domain.waitlist.service;

import com.liveclassassignment.domain.classes.repository.ClassRepository;
import com.liveclassassignment.domain.classmate.repository.ClassmateRepository;
import com.liveclassassignment.domain.waitlist.dto.WaitlistCancelResponse;
import com.liveclassassignment.domain.waitlist.dto.WaitlistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WaitlistService {

    private static final String WAITLIST_KEY_FORMAT = "waitlist:class:%d";

    private final StringRedisTemplate redisTemplate;
    private final ClassRepository classRepository;
    private final ClassmateRepository classmateRepository;

    public WaitlistResponse join(Long classId, Long classmateId) {
        validateClassAndClassmate(classId, classmateId);

        String key = waitlistKey(classId);
        String member = classmateId.toString();
        Double currentScore = redisTemplate.opsForZSet().score(key, member);
        if (currentScore == null) {
            redisTemplate.opsForZSet().add(key, member, System.currentTimeMillis());
        }

        return getMyWaitlist(classId, classmateId);
    }

    public WaitlistResponse getMyWaitlist(Long classId, Long classmateId) {
        validateClassAndClassmate(classId, classmateId);

        Long rank = redisTemplate.opsForZSet().rank(waitlistKey(classId), classmateId.toString());
        if (rank == null) {
            throw new IllegalArgumentException("Classmate is not in waitlist.");
        }

        return new WaitlistResponse(classId, classmateId, rank + 1);
    }

    public WaitlistCancelResponse cancel(Long classId, Long classmateId) {
        validateClassAndClassmate(classId, classmateId);

        Long removedCount = redisTemplate.opsForZSet().remove(waitlistKey(classId), classmateId.toString());
        if (removedCount == null || removedCount == 0) {
            throw new IllegalArgumentException("Classmate is not in waitlist.");
        }

        return new WaitlistCancelResponse(classId, classmateId, true);
    }

    private void validateClassAndClassmate(Long classId, Long classmateId) {
        if (!classRepository.existsById(classId)) {
            throw new IllegalArgumentException("Class not found: " + classId);
        }
        if (!classmateRepository.existsById(classmateId)) {
            throw new IllegalArgumentException("Classmate not found: " + classmateId);
        }
    }

    private String waitlistKey(Long classId) {
        return WAITLIST_KEY_FORMAT.formatted(classId);
    }
}
