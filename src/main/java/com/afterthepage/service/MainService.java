package com.afterthepage.service;

import com.afterthepage.dto.BookListDTO;
import com.afterthepage.dto.PublicReadingDTO;
import com.afterthepage.dto.TagDTO;
import com.afterthepage.mapper.BookMapper;
import com.afterthepage.mapper.ReadingPublicMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MainService {

    private final BookMapper bookMapper;
    private final ReadingPublicMapper readingPublicMapper;

    // 최근 독서 기록이 등록된 도서
    public List<BookListDTO> findRecommendedBooks() {
        return bookMapper.findRecommendedBooks();
    }

    // 현재 회원들이 많이 읽고 있는 도서
    public List<BookListDTO> findPopularBooks() {
        return bookMapper.findPopularBooks();
    }

    // 최근 공개된 독서 감상
    public List<PublicReadingDTO> findRecentPublicRecords() {
        return readingPublicMapper.findRecentPublicRecords(3);
    }

    // 독서 기록이 있는 도서에 연결된 인기 태그
    public List<TagDTO> findPopularTags() {
        return bookMapper.findPopularTags();
    }
}
