package com.example.myApp.config;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.example.myApp.model.Bible;
import com.example.myApp.repository.BibleRepository;

import lombok.RequiredArgsConstructor;
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
	
	private final BibleRepository bibleRepository;
	private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
	private static final Map<Integer, String> bookMap = Map.ofEntries(
            Map.entry(1, "창세기"), Map.entry(2, "출애굽기"), Map.entry(3, "레위기"),
            Map.entry(4, "민수기"), Map.entry(5, "신명기"), Map.entry(6, "여호수아"),
            Map.entry(7, "사사기"), Map.entry(8, "룻기"), Map.entry(9, "사무엘상"),
            Map.entry(10, "사무엘하"), Map.entry(11, "열왕기상"), Map.entry(12, "열왕기하"),
            Map.entry(13, "역대상"), Map.entry(14, "역대하"), Map.entry(15, "에스라"),
            Map.entry(16, "느헤미야"), Map.entry(17, "에스더"), Map.entry(18, "욥기"),
            Map.entry(19, "시편"), Map.entry(20, "잠언"), Map.entry(21, "전도서"),
            Map.entry(22, "아가"), Map.entry(23, "이사야"), Map.entry(24, "예레미야"),
            Map.entry(25, "예레미야애가"), Map.entry(26, "에스겔"), Map.entry(27, "다니엘"),
            Map.entry(28, "호세아"), Map.entry(29, "요엘"), Map.entry(30, "아모스"),
            Map.entry(31, "오바댜"), Map.entry(32, "요나"), Map.entry(33, "미가"),
            Map.entry(34, "나훔"), Map.entry(35, "하박국"), Map.entry(36, "스바냐"),
            Map.entry(37, "학개"), Map.entry(38, "스가랴"), Map.entry(39, "말라기"),
            Map.entry(40, "마태복음"), Map.entry(41, "마가복음"), Map.entry(42, "누가복음"),
            Map.entry(43, "요한복음"), Map.entry(44, "사도행전"), Map.entry(45, "로마서"),
            Map.entry(46, "고린도전서"), Map.entry(47, "고린도후서"), Map.entry(48, "갈라디아서"),
            Map.entry(49, "에베소서"), Map.entry(50, "빌립보서"), Map.entry(51, "골로새서"),
            Map.entry(52, "데살로니가전서"), Map.entry(53, "데살로니가후서"), Map.entry(54, "디모데전서"),
            Map.entry(55, "디모데후서"), Map.entry(56, "디도서"), Map.entry(57, "빌레몬서"),
            Map.entry(58, "히브리서"), Map.entry(59, "야고보서"), Map.entry(60, "베드로전서"),
            Map.entry(61, "베드로후서"), Map.entry(62, "요한1서"), Map.entry(63, "요한2서"),
            Map.entry(64, "요한3서"), Map.entry(65, "유다서"), Map.entry(66, "요한계시록")
    );
	
	@Override
	public void run(String... args) throws Exception {
		// TODO Auto-generated method stub
		if(bibleRepository.count() > 0) {
			logger.info("성경 데이터가 이미 존재하므로 초기화를 건너뜁니다.");
			return;
		}
		
		ClassPathResource resource = new ClassPathResource("newVersionBible.csv");
		BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
		reader.readLine();
		String line;
		
		while((line =reader.readLine())!=null) {
			String [] data = line.split(";",-1);
			int bookId = Double.valueOf(data[0]).intValue();
			long chapter = Double.valueOf(data[1]).longValue();
			long verse = Double.valueOf(data[2]).longValue();
			String content = data[3].replace("\"", "");
			String bookName = bookMap.get(bookId);
			
			if(bookName !=null) {
				Bible bibleEntry = Bible.builder()
									.book(bookName)
									.chapter(chapter)
									.verse(verse)
									.content(content)
									.build();
				
				bibleRepository.save(bibleEntry);
			}
			
		}
		logger.info("성경 데이터 초기화 완료");
		reader.close();
	}
	
	
}
