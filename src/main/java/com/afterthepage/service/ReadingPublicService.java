
package com.afterthepage.service;

import com.afterthepage.dto.PublicReadingDTO;
import com.afterthepage.dto.ReadingQuoteDTO;
import com.afterthepage.dto.ReadingRecordDTO;
import com.afterthepage.dto.ReadingRecordImageDTO;
import com.afterthepage.dto.ReactionDTO;
import com.afterthepage.mapper.NoteReactionMapper;
import com.afterthepage.mapper.RecordReactionMapper;
import com.afterthepage.mapper.ReadingPublicMapper;
import com.afterthepage.mapper.ReadingQuoteMapper;
import com.afterthepage.mapper.ReadingRecordMapper;
import com.afterthepage.mapper.ReadingRecordImageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ReadingPublicService {

    private final ReadingPublicMapper readingPublicMapper;
    private final ReadingQuoteMapper readingQuoteMapper;
    private final ReadingRecordMapper readingRecordMapper;
    private final ReadingRecordImageMapper readingRecordImageMapper;
    private final NoteReactionMapper noteReactionMapper;
    private final RecordReactionMapper recordReactionMapper;

    // 공개 독서 기록 목록 조회
    public List<PublicReadingDTO> findPublicReadings(String keyword, int offset, int pageSize) {
        return readingPublicMapper.findPublicReadings(keyword, offset, pageSize);
    }

    // 공개 독서 기록 전체 개수
    public int countPublicReadings(String keyword) {
        return readingPublicMapper.countPublicReadings(keyword);
    }

    // 공개 독서 기록 상세 조회
    public PublicReadingDTO findPublicReadingDetail(Long readingId) {
        return readingPublicMapper.findPublicReadingDetail(readingId);
    }

    // 공개된 최종 감상의 인상 깊은 문장 조회
    public List<ReadingQuoteDTO> findPublicQuotes(Long noteId) {
        return readingQuoteMapper.findByNoteId(noteId);
    }

    // 공개된 독서 장면과 첨부 사진 조회
    public List<ReadingRecordDTO> findPublicRecords(Long readingId) {

        // 공개된 장면만 조회
        List<ReadingRecordDTO> records = readingRecordMapper.findPublicRecordsByReadingId(readingId);

        // 공개된 장면에 연결된 사진 조회
        List<ReadingRecordImageDTO> images = readingRecordImageMapper.findPublicImagesByReadingId(readingId);

        // 각 장면에 해당하는 사진 연결
        for (ReadingRecordDTO record : records) {
            List<ReadingRecordImageDTO> recordImages = images.stream()
                    .filter(image -> Objects.equals(image.getRecordId(), record.getRecordId()))
                    .toList();
            record.setImages(recordImages);
        }
        return records;
    }

    // 독서 감상의 공감 목록 조회
    public List<ReactionDTO> findNoteReactions(Long noteId) {
        return noteReactionMapper.findByNoteId(noteId);
    }

    // 개별 독서 장면의 공감 목록 조회
    public List<ReactionDTO> findRecordReactions(Long recordId) {
        return recordReactionMapper.findByRecordId(recordId);
    }

}
