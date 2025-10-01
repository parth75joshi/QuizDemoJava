package com.example.quizDemo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.quizDemo.dao.QuestionDao;
import com.example.quizDemo.model.Question;

@Service
public class QuestionService {

	@Autowired
	QuestionDao dao;

	public ResponseEntity<List<Question>> getAllQuestions() {
//		try{
//			return new ResponseEntity<>(dao.findAll(), HttpStatus.OK);
//		}catch(Exception e) {
//			e.printStackTrace();
//		}
//		return new ResponseEntity<>(new ArrayList(), HttpStatus.BAD_REQUEST);
		
		List<Question> questions = dao.findAll();

		if (questions.isEmpty()) {
			return ResponseEntity.noContent().build(); // 204 No Content
		}

		return ResponseEntity.ok(questions); // 200 OK
	}

	public ResponseEntity<List<Question>> getQuestionByCategory(String category) {
		List<Question> questions = dao.findByCategory(category);

		if (questions.isEmpty())
			return ResponseEntity.status(HttpStatus.NO_CONTENT).body(questions);

		return ResponseEntity.ok(questions);
	}

	public ResponseEntity<String> addQuestion(Question question) {
//		dao.save(question);
//		return new ResponseEntity("sucess!", HttpStatus.CREATED);

		try {
			dao.save(question);
			return ResponseEntity.status(HttpStatus.CREATED).body("success!");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to add question: " + e.getMessage());
		}
	}

	public ResponseEntity<String> deleteQuestion(int id) {
		try {
			dao.deleteById(id);
			return new ResponseEntity<>("Success", HttpStatus.OK);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>("Fail", HttpStatus.BAD_REQUEST);
	}

}
