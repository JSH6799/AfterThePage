package com.afterthepage.service;

import com.afterthepage.dto.ReactionDTO;
import com.afterthepage.dto.PublicReadingDTO;
import com.afterthepage.dto.ReadingRecordDTO;
import com.afterthepage.mapper.NoteReactionMapper;
import com.afterthepage.mapper.RecordReactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReactionService {

    private final NoteReactionMapper noteReactionMapper;
    private final RecordReactionMapper recordReactionMapper;
    private final ReadingPublicService readingPublicService;

    @Transactional
    public void toggleNoteReaction(Long noteId, Long memberId, String emojiCode, Long readingId) {

        PublicReadingDTO reading = readingPublicService.findPublicReadingDetail(readingId);

        // 기록이 없거나 작성자 본인이거나 해당 기록의 감상이 아닌 경우 차단
        if (reading == null
                || Objects.equals(reading.getMemberId(), memberId)
                || !Objects.equals(reading.getNoteId(), noteId)) {
            return;
        }

        ReactionDTO existing = noteReactionMapper.findByMember(noteId, memberId);

        ReactionDTO reaction = new ReactionDTO();
        reaction.setNoteId(noteId);
        reaction.setMemberId(memberId);
        reaction.setEmojiCode(emojiCode);

        if (existing == null) {
            // 기존 공감이 없으면 등록
            noteReactionMapper.insertReaction(reaction);
        } else if (Objects.equals(existing.getEmojiCode(), emojiCode)) {
            // 같은 이모지를 다시 선택하면 취소
            noteReactionMapper.deleteReaction(noteId, memberId);
        } else {
            // 다른 이모지를 선택하면 변경
            noteReactionMapper.updateReaction(reaction);
        }
    }

    // 개별 장면 공감 등록 / 변경 / 취소
    @Transactional
    public void toggleRecordReaction(Long recordId, Long memberId, String emojiCode, Long readingId) {

        PublicReadingDTO reading = readingPublicService.findPublicReadingDetail(readingId);

        // 기록이 없거나 작성자 본인인 경우 차단
        if (reading == null || Objects.equals(reading.getMemberId(), memberId)) {
            return;
        }

        // 해당 장면이 전달받은 독서 기록에 속하는지 확인
        List<ReadingRecordDTO> records = readingPublicService.findPublicRecords(readingId);

        boolean validRecord = records.stream().anyMatch(record -> Objects.equals(record.getRecordId(), recordId));

        if (!validRecord) {
            return;
        }

        ReactionDTO existing = recordReactionMapper.findByMember(recordId, memberId);

        ReactionDTO reaction = new ReactionDTO();
        reaction.setRecordId(recordId);
        reaction.setMemberId(memberId);
        reaction.setEmojiCode(emojiCode);

        if (existing == null) {
            // 기존 공감이 없으면 등록
            recordReactionMapper.insertReaction(reaction);
        } else if (Objects.equals(existing.getEmojiCode(), emojiCode)) {
            // 같은 이모지를 다시 선택하면 취소
            recordReactionMapper.deleteReaction(recordId, memberId);
        } else {
            // 다른 이모지를 선택하면 변경
            recordReactionMapper.updateReaction(reaction);
        }
    }
}
