package com.afterthepage.service;

import com.afterthepage.dto.ReadingBookGroupDTO;
import com.afterthepage.dto.ReadingSessionDTO;
import com.afterthepage.mapper.ReadingSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReadingSessionService {

    private final ReadingSessionMapper readingSessionMapper;

    // 회원별 독서 세션 목록 조회
    public List<ReadingSessionDTO> findReadingSessionsByMemberId(Long memberId) {
        return readingSessionMapper.findReadingSessionsByMemberId(memberId);
    }

    // 독서 세션 상세 조회
    public ReadingSessionDTO findReadingSessionById(Long readingId, Long memberId) {
        return readingSessionMapper.findReadingSessionById(readingId, memberId);
    }

    // 독서 세션 생성
    @Transactional
    public boolean createReadingSession(ReadingSessionDTO readingSession) {
        // 동일 판본을 이미 읽고 있는지 확인
        ReadingSessionDTO activeSession = readingSessionMapper.findActiveReadingSession(
                readingSession.getMemberId(), readingSession.getEditionId());
        // 이미 읽는 중인 세션이 있다면 생성하지 않음
        if (activeSession != null) {
            return false;
        }

        return readingSessionMapper.insertReadingSession(readingSession) > 0;
    }

    // 독서 완료 처리
    @Transactional
    public boolean completeReadingSession(Long readingId, Long memberId) {
        return readingSessionMapper.completeReadingSession(readingId, memberId, LocalDate.now()) > 0;
    }
    //독서 중단 처리
    @Transactional
    public boolean stopReadingSession(Long readingId, Long memberId) {
        return readingSessionMapper.stopReadingSession(readingId, memberId, LocalDate.now()) > 0;
    }

    public List<ReadingBookGroupDTO> findReadingBookGroupsByMemberId(Long memberId) {
        // 회원의 전체 독서 기록 조회
        List<ReadingSessionDTO> readingSessions = readingSessionMapper.findReadingSessionsByMemberId(memberId);
        // 도서별 독서 기록 그룹화
        Map<Long, ReadingBookGroupDTO> bookGroupMap = new LinkedHashMap<>();
        for (ReadingSessionDTO session : readingSessions) {
            ReadingBookGroupDTO bookGroup = bookGroupMap.get(session.getBookId());
            // 해당 도서 그룹이 아직 없으면 생성
            if (bookGroup == null) {
                bookGroup = new ReadingBookGroupDTO();
                bookGroup.setBookId(session.getBookId());
                bookGroup.setTitle(session.getTitle());
                bookGroup.setAuthors(session.getAuthors());
                bookGroupMap.put(session.getBookId(), bookGroup);
            }
            // 해당 도서 그룹에 독서 기록 추가
            bookGroup.getSessions().add(session);
        }
        return new ArrayList<>(bookGroupMap.values());
    }

}
