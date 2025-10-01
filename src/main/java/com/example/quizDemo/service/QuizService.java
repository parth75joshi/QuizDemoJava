package com.example.quizDemo.service;

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.quizDemo.dao.QuestionDao;
import com.example.quizDemo.dao.QuizDao;
import com.example.quizDemo.model.Question;
import com.example.quizDemo.model.QuestionWrapper;
import com.example.quizDemo.model.Quiz;
import com.example.quizDemo.model.Response;

@Service
public class QuizService {

	@Autowired
	QuizDao quizDao;

	@Autowired
	QuestionDao questionDao;

	public ResponseEntity<String> createQuiz(String category, int numQ, String title) {

		List<Question> questions = questionDao.findRandomQuestionByCategory(category, numQ);

		Quiz quiz = new Quiz();
		quiz.setTitle(title);
		quiz.setQuestions(questions);

		quizDao.save(quiz);
		return new ResponseEntity<>("Created!", HttpStatus.CREATED);
	}

	public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(int id) {
//		Optional<Quiz> quiz = quizDao.findById(id);
//		List<Question> quizQuestions = quiz.get().questions;
//		List<QuestionWrapper> userQuestions = new ArrayList<QuestionWrapper>();
//
//		for (Question q : quizQuestions) {
//			QuestionWrapper questionWrapper = new QuestionWrapper(q.getId(), q.getQuestionTitle(), q.getOption1(),
//					q.getOption2(), q.getOption3(), q.getOption4());
//			userQuestions.add(questionWrapper);
//		}
//		
//		if(userQuestions == null)
//			return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
//		else
//			return new ResponseEntity<>(userQuestions, HttpStatus.OK);

		// Fetch quiz or return 404 if not found
		Quiz quiz = quizDao.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found with id: " + id));

		// Map questions to QuestionWrapper using streams
		List<QuestionWrapper> userQuestions = quiz.getQuestions().stream().map(q -> new QuestionWrapper(q.getId(),
				q.getQuestionTitle(), q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4())).toList();

		return ResponseEntity.ok(userQuestions);
	}

	public ResponseEntity<Integer> calculateResult(int id, List<Response> response) {
//		int correctAnswerCount = 0;
//		Optional<Quiz> q = quizDao.findById(id); 
//		List<Question> que = q.get().getQuestions();
//		
//		int i = 0;
//		for(Response r : response) {
//			if(r.getResponse().equals(que.get(i).getRightAnswer()))
//				correctAnswerCount++;
//			
//			i++;
//		}
//		
//		return new ResponseEntity<>(correctAnswerCount, HttpStatus.OK);

		// Fetch quiz or throw exception if not found
		Quiz quiz = quizDao.findById(id).orElseThrow(() -> new RuntimeException("Quiz not found with id: " + id));

		List<Question> questions = quiz.getQuestions();

		// Compare responses with correct answers
		int correctAnswerCount = (int) IntStream.range(0, Math.min(response.size(), questions.size()))
				.filter(i -> response.get(i).getResponse().equals(questions.get(i).getRightAnswer())).count();

		return ResponseEntity.ok(correctAnswerCount);
	}

}
