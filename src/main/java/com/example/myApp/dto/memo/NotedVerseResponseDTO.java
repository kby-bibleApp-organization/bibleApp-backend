// MadeNotedVerseResponseDTO.java 파일을 아래 내용으로 덮어쓰세요.

package com.example.myApp.dto.memo;

import com.example.myApp.model.Bible;
import com.example.myApp.model.NotedVerse;
import java.time.LocalDate;
import lombok.Getter;

@Getter
public class NotedVerseResponseDTO {
    
    private final Long id;
    private final String content;
    private final LocalDate notedDate;
    private final String writerName;
    private final String bibleAddress;

    // 2. 생성자에서 NotedVerse 엔티티를 받아 필요한 데이터만 '추출'합니다.
    public NotedVerseResponseDTO(NotedVerse verse) {
        this.id = verse.getId();
        this.content = verse.getContent();
        this.notedDate = verse.getNotedDate();
        
        // User 엔티티에서는 '이름'만 뽑아와서 writerName 필드에 저장합니다.
        this.writerName = verse.getUser().getName();
        
        // Bible 엔티티에서는 책, 장, 절 정보를 뽑아와서 bibleAddress 라는 하나의 문자열로 만듭니다.
        Bible bible = verse.getBible();
        this.bibleAddress = String.format("%s %d:%d", 
                                          bible.getBook(), 
                                          bible.getChapter(), 
                                          bible.getVerse());
    }
}